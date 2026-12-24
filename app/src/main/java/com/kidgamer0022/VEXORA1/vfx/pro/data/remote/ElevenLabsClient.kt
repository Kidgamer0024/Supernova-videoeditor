package com.kidgamer0022.VEXORA1.vfx.pro.data.remote

import android.content.Context
import android.net.Uri
import com.kidgamer0022.VEXORA1.vfx.pro.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.concurrent.TimeUnit

data class ElevenLabsVoicePreset(
    val id: String,
    val name: String,
    val style: String
)

data class ElevenLabsAudioAsset(
    val file: File,
    val uriString: String,
    val title: String,
    val fileSizeBytes: Long
)

/**
 * REST client for ElevenLabs:
 * - Text-to-Speech voiceovers (`/v1/text-to-speech/{voiceId}`)
 * - AI Sound Effects (`/v1/sound-generation`)
 * - Audio Voice Isolation (`/v1/audio-isolation`)
 *
 * Reads `ELEVENLABS_API_KEY` from BuildConfig (configured in the AI Studio Secrets panel).
 */
class ElevenLabsClient(
    private val httpClient: OkHttpClient = defaultHttpClient(),
    private val apiKeyProvider: () -> String = { BuildConfig.ELEVENLABS_API_KEY },
    private val baseUrl: String = DEFAULT_BASE_URL
) {
    fun isApiKeyConfigured(): Boolean {
        val k = apiKeyProvider().trim()
        return k.isNotEmpty() &&
            k != "ELEVENLABS_API_KEY_DEFAULT_VALUE" &&
            k != "YOUR_ELEVENLABS_API_KEY"
    }

    suspend fun synthesizeSpeech(
        context: Context,
        text: String,
        voiceId: String = DEFAULT_VOICES.first().id,
        voiceName: String = DEFAULT_VOICES.first().name
    ): Result<ElevenLabsAudioAsset> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = text.trim()
            require(clean.isNotEmpty()) { "Enter script text for your voiceover." }
            require(isApiKeyConfigured()) { MISSING_KEY_MESSAGE }
            val safeVoice = voiceId.replace(Regex("[^a-zA-Z0-9]"), "").ifBlank { DEFAULT_VOICES.first().id }
            val payload = JSONObject().apply {
                put("text", clean.take(2500))
                put("model_id", "eleven_multilingual_v2")
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/v1/text-to-speech/$safeVoice")
                .header("xi-api-key", apiKeyProvider().trim())
                .header("Accept", "audio/mpeg")
                .post(payload.toRequestBody(JSON_MEDIA))
                .build()
            downloadMp3(context, req, "tts_${sanitizeName(clean)}", "Voiceover ($voiceName)")
        }
    }

    suspend fun generateSoundEffect(
        context: Context,
        description: String,
        durationSeconds: Float = 3.0f
    ): Result<ElevenLabsAudioAsset> = withContext(Dispatchers.IO) {
        runCatching {
            val clean = description.trim()
            require(clean.isNotEmpty()) { "Describe the sound effect you want to generate." }
            require(isApiKeyConfigured()) { MISSING_KEY_MESSAGE }
            val payload = JSONObject().apply {
                put("text", clean.take(500))
                put("duration_seconds", durationSeconds.coerceIn(0.5f, 22f).toDouble())
            }.toString()
            val req = Request.Builder()
                .url("$baseUrl/v1/sound-generation")
                .header("xi-api-key", apiKeyProvider().trim())
                .header("Accept", "audio/mpeg")
                .post(payload.toRequestBody(JSON_MEDIA))
                .build()
            downloadMp3(context, req, "sfx_${sanitizeName(clean)}", "SFX: ${clean.take(28)}")
        }
    }

    suspend fun isolateVoice(
        context: Context,
        audioFile: File
    ): Result<ElevenLabsAudioAsset> = withContext(Dispatchers.IO) {
        runCatching {
            require(audioFile.exists() && audioFile.length() > 0L) { "Audio source file is missing." }
            require(isApiKeyConfigured()) { MISSING_KEY_MESSAGE }
            val body = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(
                    "audio",
                    audioFile.name,
                    audioFile.asRequestBody("audio/*".toMediaType())
                )
                .build()
            val req = Request.Builder()
                .url("$baseUrl/v1/audio-isolation")
                .header("xi-api-key", apiKeyProvider().trim())
                .post(body)
                .build()
            downloadMp3(context, req, "iso_${sanitizeName(audioFile.nameWithoutExtension)}", "Isolated Voice")
        }
    }

    private fun downloadMp3(
        context: Context,
        request: Request,
        prefix: String,
        title: String
    ): ElevenLabsAudioAsset {
        val dir = File(context.applicationContext.filesDir, AUDIO_DIR_NAME).apply { mkdirs() }
        val fileName = "${prefix}_${UUID.randomUUID().toString().replace("-", "").take(8)}.mp3"
        val baseCanonical = dir.canonicalFile
        val outFile = File(baseCanonical, fileName).canonicalFile
        require(outFile.path.startsWith(baseCanonical.path + File.separator)) { "Unsafe output path." }

        httpClient.newCall(request).execute().use { resp ->
            if (!resp.isSuccessful) {
                val msg = when (resp.code) {
                    401, 403 -> "ElevenLabs rejected the key (HTTP ${resp.code}). Verify ELEVENLABS_API_KEY in AI Studio Secrets."
                    429 -> "ElevenLabs rate limit reached (HTTP 429). Retry shortly."
                    else -> "ElevenLabs request failed (HTTP ${resp.code})."
                }
                throw IllegalStateException(msg)
            }
            val body = resp.body ?: throw IllegalStateException("Empty audio response from ElevenLabs.")
            body.byteStream().use { input ->
                FileOutputStream(outFile).use { output ->
                    val buf = ByteArray(16 * 1024)
                    var total = 0L
                    while (true) {
                        val read = input.read(buf)
                        if (read <= 0) break
                        total += read
                        if (total > MAX_AUDIO_BYTES) {
                            outFile.delete()
                            throw IllegalStateException("Audio response exceeded safety size limit.")
                        }
                        output.write(buf, 0, read)
                    }
                    output.flush()
                }
            }
        }
        return ElevenLabsAudioAsset(
            file = outFile,
            uriString = Uri.fromFile(outFile).toString(),
            title = title,
            fileSizeBytes = outFile.length()
        )
    }

    private fun sanitizeName(raw: String): String =
        raw.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(24).ifBlank { "audio" }

    companion object {
        const val DEFAULT_BASE_URL = "https://api.elevenlabs.io"
        const val AUDIO_DIR_NAME = "elevenlabs_audio"
        private const val MAX_AUDIO_BYTES = 25L * 1024L * 1024L
        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
        const val MISSING_KEY_MESSAGE =
            "ElevenLabs requires ELEVENLABS_API_KEY in the AI Studio Secrets panel."

        val DEFAULT_VOICES = listOf(
            ElevenLabsVoicePreset("21m00Tcm4TlvDq8ikWAM", "Rachel", "Warm Narrative"),
            ElevenLabsVoicePreset("ErXwobaYiN019PkySvjV", "Antoni", "Studio Male"),
            ElevenLabsVoicePreset("EXAVITQu4vr4xnSDxMaL", "Bella", "Crisp Friendly"),
            ElevenLabsVoicePreset("TxGEqnHWrfWFTfGW9XjX", "Josh", "Deep Trailer")
        )

        private fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .followRedirects(false)
            .build()
    }
}
