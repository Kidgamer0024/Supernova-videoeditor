package com.kidgamer0022.VEXORA1.vfx.pro.engine

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.kidgamer0022.VEXORA1.vfx.pro.data.DeviceMediaScanner
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.RandomAccessFile
import java.util.Locale
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

data class TtsVoiceOption(
    val id: String,
    val label: String,
    val localeTag: String,
    val qualityLabel: String,
    val isDefaultFallback: Boolean = false
)

data class SynthesizedSpeechResult(
    val file: File,
    val uriString: String,
    val durationMs: Long,
    val title: String,
    val scriptText: String,
    val waveformSamples: List<Float>
)

class NativeTextToSpeechEngine {
    private val initMutex = Mutex()
    @Volatile
    private var tts: TextToSpeech? = null
    @Volatile
    private var isReady: Boolean = false
    private val pendingUtterances = ConcurrentHashMap<String, CompletableDeferred<Result<Unit>>>()

    private val _isSpeakingPreview = MutableStateFlow(false)
    val isSpeakingPreview: StateFlow<Boolean> = _isSpeakingPreview.asStateFlow()

    private suspend fun ensureInitialized(context: Context): TextToSpeech? {
        if (isReady && tts != null) return tts
        return initMutex.withLock {
            if (isReady && tts != null) return@withLock tts
            val readyDeferred = CompletableDeferred<Boolean>()
            val created = withContext(Dispatchers.Main) {
                var instance: TextToSpeech? = null
                instance = TextToSpeech(context.applicationContext) { status ->
                    readyDeferred.complete(status == TextToSpeech.SUCCESS)
                }
                instance
            }
            val success = withTimeoutOrNull(8_000L) { readyDeferred.await() } ?: false
            if (!success) {
                withContext(Dispatchers.Main) {
                    runCatching { created.shutdown() }
                }
                tts = null
                isReady = false
                return@withLock null
            }

            created.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                override fun onStart(utteranceId: String?) {
                    if (utteranceId?.startsWith("preview_") == true) {
                        _isSpeakingPreview.value = true
                    }
                }

                override fun onDone(utteranceId: String?) {
                    if (utteranceId?.startsWith("preview_") == true) {
                        _isSpeakingPreview.value = false
                    }
                    if (utteranceId != null) {
                        pendingUtterances.remove(utteranceId)?.complete(Result.success(Unit))
                    }
                }

                @Deprecated("Deprecated in Java")
                override fun onError(utteranceId: String?) {
                    if (utteranceId?.startsWith("preview_") == true) {
                        _isSpeakingPreview.value = false
                    }
                    if (utteranceId != null) {
                        pendingUtterances.remove(utteranceId)?.complete(
                            Result.failure(IllegalStateException("Speech synthesis failed on device engine."))
                        )
                    }
                }

                override fun onError(utteranceId: String?, errorCode: Int) {
                    if (utteranceId?.startsWith("preview_") == true) {
                        _isSpeakingPreview.value = false
                    }
                    if (utteranceId != null) {
                        pendingUtterances.remove(utteranceId)?.complete(
                            Result.failure(IllegalStateException("Speech synthesis error (code $errorCode)."))
                        )
                    }
                }

                override fun onStop(utteranceId: String?, interrupted: Boolean) {
                    if (utteranceId?.startsWith("preview_") == true) {
                        _isSpeakingPreview.value = false
                    }
                    if (utteranceId != null) {
                        pendingUtterances.remove(utteranceId)?.complete(
                            Result.failure(IllegalStateException("Speech synthesis stopped."))
                        )
                    }
                }
            })

            tts = created
            isReady = true
            created
        }
    }

    suspend fun loadVoices(context: Context): List<TtsVoiceOption> {
        val engine = ensureInitialized(context) ?: return emptyList()
        return withContext(Dispatchers.Default) {
            val defaultVoice = runCatching { engine.defaultVoice }.getOrNull()
            val allVoices = runCatching { engine.voices?.toList().orEmpty() }.getOrDefault(emptyList())
            val deviceLang = Locale.getDefault().language

            val options = allVoices
                .filter { !it.isNetworkConnectionRequired || it.name == defaultVoice?.name }
                .ifEmpty { allVoices }
                .sortedWith(
                    compareByDescending<android.speech.tts.Voice> { it.name == defaultVoice?.name }
                        .thenByDescending { it.locale.language == deviceLang }
                        .thenByDescending { it.locale.language == "en" }
                        .thenByDescending { !it.isNetworkConnectionRequired }
                        .thenByDescending { it.quality }
                        .thenBy { it.locale.displayName }
                )
                .distinctBy { it.name }
                .take(32)
                .mapIndexed { idx, voice ->
                    val langLabel = voice.locale.displayLanguage.ifBlank { voice.locale.toLanguageTag() }
                    val country = voice.locale.country.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
                    val tagSuffix = extractFriendlyVoiceSuffix(voice.name, idx + 1)
                    val quality = if (voice.isNetworkConnectionRequired) "Online" else "Device"
                    TtsVoiceOption(
                        id = voice.name,
                        label = "$langLabel$country · $tagSuffix",
                        localeTag = voice.locale.toLanguageTag(),
                        qualityLabel = quality
                    )
                }

            options.ifEmpty {
                val loc = Locale.getDefault()
                listOf(
                    TtsVoiceOption(
                        id = defaultVoice?.name ?: "system_default",
                        label = "${loc.displayLanguage.ifBlank { "System" }} · Default Voice",
                        localeTag = loc.toLanguageTag(),
                        qualityLabel = "Device",
                        isDefaultFallback = true
                    )
                )
            }
        }
    }

    suspend fun previewSpeech(
        context: Context,
        text: String,
        voiceId: String?,
        pitch: Float,
        speechRate: Float
    ): Result<Unit> {
        val cleanText = text.trim()
        if (cleanText.isBlank()) return Result.failure(IllegalArgumentException("Enter text to speak."))
        val engine = ensureInitialized(context)
            ?: return Result.failure(IllegalStateException("Device Text-to-Speech engine is unavailable."))

        return withContext(Dispatchers.Main) {
            runCatching {
                applyVoiceAndTuning(engine, voiceId, pitch, speechRate)
                val utteranceId = "preview_${UUID.randomUUID()}"
                _isSpeakingPreview.value = true
                val res = engine.speak(cleanText, TextToSpeech.QUEUE_FLUSH, null, utteranceId)
                if (res != TextToSpeech.SUCCESS) {
                    _isSpeakingPreview.value = false
                    throw IllegalStateException("Could not start speech preview.")
                }
            }
        }
    }

    fun stopPreview() {
        _isSpeakingPreview.value = false
        runCatching { tts?.stop() }
    }

    suspend fun synthesizeToWavFile(
        context: Context,
        text: String,
        voiceId: String?,
        pitch: Float,
        speechRate: Float
    ): Result<SynthesizedSpeechResult> {
        val cleanText = text.trim()
        if (cleanText.isBlank()) {
            return Result.failure(IllegalArgumentException("Please enter text to synthesize."))
        }
        val engine = ensureInitialized(context)
            ?: return Result.failure(IllegalStateException("Device Text-to-Speech engine is unavailable."))

        val appCtx = context.applicationContext
        val dir = File(appCtx.filesDir, "tts_audio").apply { mkdirs() }
        val outFile = File(dir, "tts_${System.currentTimeMillis()}.wav")
        val utteranceId = "synth_${UUID.randomUUID()}"
        val doneDeferred = CompletableDeferred<Result<Unit>>()
        pendingUtterances[utteranceId] = doneDeferred

        val started = withContext(Dispatchers.Main) {
            runCatching {
                engine.stop()
                _isSpeakingPreview.value = false
                applyVoiceAndTuning(engine, voiceId, pitch, speechRate)
                val params = Bundle()
                engine.synthesizeToFile(cleanText, params, outFile, utteranceId) == TextToSpeech.SUCCESS
            }.getOrDefault(false)
        }

        if (!started) {
            pendingUtterances.remove(utteranceId)
            runCatching { outFile.delete() }
            return Result.failure(IllegalStateException("Device TTS failed to start audio file export."))
        }

        val synthResult = withTimeoutOrNull(30_000L) { doneDeferred.await() }
        if (synthResult == null) {
            pendingUtterances.remove(utteranceId)
            runCatching { outFile.delete() }
            return Result.failure(IllegalStateException("Text-to-speech timed out while generating audio."))
        }
        if (synthResult.isFailure) {
            runCatching { outFile.delete() }
            return Result.failure(synthResult.exceptionOrNull() ?: IllegalStateException("TTS synthesis failed."))
        }

        if (!outFile.exists() || outFile.length() <= 44L) {
            runCatching { outFile.delete() }
            return Result.failure(IllegalStateException("Generated audio file was empty. Check device TTS voice data."))
        }

        return withContext(Dispatchers.IO) {
            val durationMs = readAudioDurationMs(outFile, cleanText, speechRate)
            val waveform = readWavWaveform(outFile, sampleCount = 28)
            val snippet = cleanText.replace('\n', ' ').take(24).trim()
            val clipTitle = if (snippet.isNotBlank()) "TTS: $snippet" else "Text to Speech"
            DeviceMediaScanner.registerExternalFileInStudioLibrary(
                context = appCtx,
                file = outFile,
                mimeType = "audio/wav",
                title = clipTitle
            )
            Result.success(
                SynthesizedSpeechResult(
                    file = outFile,
                    uriString = Uri.fromFile(outFile).toString(),
                    durationMs = durationMs,
                    title = clipTitle,
                    scriptText = cleanText,
                    waveformSamples = waveform
                )
            )
        }
    }

    fun shutdown() {
        _isSpeakingPreview.value = false
        pendingUtterances.clear()
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
        tts = null
        isReady = false
    }

    private fun applyVoiceAndTuning(
        engine: TextToSpeech,
        voiceId: String?,
        pitch: Float,
        speechRate: Float
    ) {
        engine.setPitch(pitch.coerceIn(0.5f, 2.0f))
        engine.setSpeechRate(speechRate.coerceIn(0.5f, 2.2f))
        if (!voiceId.isNullOrBlank() && voiceId != "system_default") {
            val match = runCatching {
                engine.voices?.firstOrNull { it.name == voiceId }
            }.getOrNull()
            if (match != null) {
                runCatching { engine.voice = match }
            }
        }
    }

    private fun extractFriendlyVoiceSuffix(rawName: String, fallbackIndex: Int): String {
        val tokens = rawName.split('-', '_').filter { it.isNotBlank() }
        val candidate = tokens.lastOrNull {
            it !in setOf("local", "network", "x") && it.length in 2..8
        }
        return if (!candidate.isNullOrBlank()) {
            candidate.uppercase(Locale.US)
        } else {
            "Voice $fallbackIndex"
        }
    }

    private fun readAudioDurationMs(file: File, text: String, speechRate: Float): Long {
        val retriever = MediaMetadataRetriever()
        val measured = try {
            retriever.setDataSource(file.absolutePath)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull()
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
        if (measured != null && measured >= 400L) return measured
        val estimated = ((text.length * 68f) / speechRate.coerceIn(0.5f, 2.2f)).toLong()
        return estimated.coerceIn(1200L, 120_000L)
    }

    private fun readWavWaveform(file: File, sampleCount: Int): List<Float> {
        return runCatching {
            val dataOffset = 44L
            val totalDataBytes = (file.length() - dataOffset).coerceAtLeast(0L)
            if (totalDataBytes < sampleCount * 2L) {
                return List(sampleCount) { idx -> if (idx % 2 == 0) 0.55f else 0.3f }
            }
            val bars = MutableList(sampleCount) { 0.2f }
            RandomAccessFile(file, "r").use { raf ->
                val chunkBytes = (totalDataBytes / sampleCount).coerceAtLeast(2L)
                val probe = ByteArray(minOf(chunkBytes.toInt(), 512))
                for (i in 0 until sampleCount) {
                    val pos = dataOffset + i * chunkBytes
                    if (pos + 2 >= file.length()) break
                    raf.seek(pos)
                    val read = raf.read(probe)
                    if (read >= 2) {
                        var peak = 0
                        var j = 0
                        while (j + 1 < read) {
                            val lo = probe[j].toInt() and 0xFF
                            val hi = probe[j + 1].toInt()
                            val sample = (hi shl 8) or lo
                            peak = maxOf(peak, abs(sample))
                            j += 2
                        }
                        bars[i] = (peak / 32768f).coerceIn(0.15f, 1.0f)
                    }
                }
            }
            bars
        }.getOrElse {
            List(sampleCount) { idx -> 0.25f + ((idx * 17) % 60) / 100f }
        }
    }
}
