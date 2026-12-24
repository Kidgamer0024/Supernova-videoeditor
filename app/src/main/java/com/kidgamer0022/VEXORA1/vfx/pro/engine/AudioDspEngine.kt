package com.kidgamer0022.VEXORA1.vfx.pro.engine

import android.content.Context
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import com.kidgamer0022.VEXORA1.vfx.pro.model.AudioProcessingConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType
import com.kidgamer0022.VEXORA1.vfx.pro.model.Project
import com.kidgamer0022.VEXORA1.vfx.pro.model.TrackType
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tan

object AudioDspEngine {

    const val EXPORT_SAMPLE_RATE = 44_100
    const val EXPORT_CHANNELS = 2

    fun evaluateEnvelopeGain(cfg: AudioProcessingConfig, clipFraction: Float): Float {
        val pts = cfg.volumeEnvelope
        if (pts.isEmpty()) return 1.0f
        val sorted = pts.sortedBy { it.timeFraction }
        val f = clipFraction.coerceIn(0f, 1f)
        if (f <= sorted.first().timeFraction) return sorted.first().gain.coerceIn(0f, 2f)
        if (f >= sorted.last().timeFraction) return sorted.last().gain.coerceIn(0f, 2f)
        for (i in 0 until sorted.lastIndex) {
            val a = sorted[i]
            val b = sorted[i + 1]
            if (f in a.timeFraction..b.timeFraction) {
                val span = (b.timeFraction - a.timeFraction).coerceAtLeast(1e-4f)
                val t = ((f - a.timeFraction) / span).coerceIn(0f, 1f)
                return (a.gain + (b.gain - a.gain) * t).coerceIn(0f, 2f)
            }
        }
        return 1.0f
    }

    fun isClipVoiceTrigger(clip: ClipItem): Boolean {
        if (clip.audioProcessing.isSpeechTrigger) return true
        val lower = (clip.title + " " + (clip.mediaUri ?: "")).lowercase()
        return lower.contains("voice") || lower.contains("tts") || lower.contains("speech") || lower.contains("vocal")
    }

    fun computeDuckingGain(
        clip: ClipItem,
        project: Project,
        timelineTimeMs: Long
    ): Float {
        val cfg = clip.audioProcessing
        if (!cfg.duckingEnabled) return 1.0f
        val triggers = project.tracks
            .filter { !it.isMuted && (it.type == TrackType.AUDIO || it.isVisible) }
            .flatMap { it.clips }
            .filter { other ->
                other.id != clip.id &&
                    other.volume > 0.01f &&
                    !other.mediaUri.isNullOrBlank() &&
                    isClipVoiceTrigger(other)
            }
        if (triggers.isEmpty()) return 1.0f
        val activeTrigger = triggers.any { tr ->
            timelineTimeMs in (tr.startTimeMs - 80L)..(tr.endTimeMs + 120L)
        }
        if (!activeTrigger) return 1.0f
        val reductionDb = cfg.duckingReductionDb.coerceIn(-36f, 0f)
        return 10.0.pow(reductionDb / 20.0).toFloat().coerceIn(0.02f, 1.0f)
    }

    fun computeLiveNoiseGateGain(clip: ClipItem, relTimeMs: Long): Float {
        val cfg = clip.audioProcessing
        if (cfg.noiseGateThresholdDb <= -59f || clip.waveformSamples.isEmpty()) return 1.0f
        val frac = (relTimeMs.toFloat() / clip.durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
        val idx = (frac * (clip.waveformSamples.size - 1)).roundToInt().coerceIn(0, clip.waveformSamples.lastIndex)
        val sampleAmp = clip.waveformSamples[idx].coerceIn(0f, 1f)
        val threshLinear = 10.0.pow(cfg.noiseGateThresholdDb.coerceIn(-60f, -3f) / 20.0).toFloat()
        return if (sampleAmp < threshLinear) {
            (1f - cfg.noiseGateReduction.coerceIn(0f, 1f)).coerceIn(0.02f, 1f)
        } else {
            1.0f
        }
    }

    fun computeStereoGains(masterGain: Float, pan: Float): Pair<Float, Float> {
        val p = pan.coerceIn(-1f, 1f)
        val angle = (p + 1f) * (PI.toFloat() * 0.25f)
        val left = (masterGain * cos(angle) * 1.414f).coerceIn(0f, 2f)
        val right = (masterGain * sin(angle) * 1.414f).coerceIn(0f, 2f)
        return left to right
    }

    fun hasAudibleTimelineAudio(project: Project): Boolean {
        return project.tracks.any { track ->
            !track.isMuted && (track.type == TrackType.AUDIO || track.isVisible) &&
                track.clips.any { clip ->
                    !clip.mediaUri.isNullOrBlank() &&
                        clip.volume > 0.005f &&
                        (clip.type == ClipType.AUDIO || clip.type == ClipType.VIDEO_SAMPLE)
                }
        }
    }

    /**
     * Renders and mixes all audible timeline clips into stereo 44.1 kHz PCM and muxes it with
     * [videoOnlyFile] into [outMp4File]. Returns true if audio mux succeeded cleanly.
     */
    fun muxTimelineAudioWithVideo(
        context: Context,
        project: Project,
        videoOnlyFile: File,
        outMp4File: File
    ): Boolean {
        val audioClips = project.tracks
            .filter { !it.isMuted && (it.type == TrackType.AUDIO || it.isVisible) }
            .flatMap { it.clips }
            .filter { clip ->
                !clip.mediaUri.isNullOrBlank() &&
                    clip.volume > 0.005f &&
                    (clip.type == ClipType.AUDIO || clip.type == ClipType.VIDEO_SAMPLE)
            }
        if (audioClips.isEmpty()) return false

        val durationMs = project.durationMs.coerceAtLeast(500L)
        val totalFrames = ((durationMs / 1000.0) * EXPORT_SAMPLE_RATE).roundToInt().coerceAtLeast(1024)
        val mixL = FloatArray(totalFrames)
        val mixR = FloatArray(totalFrames)
        var anyDecoded = false

        for (clip in audioClips) {
            val uriStr = clip.mediaUri ?: continue
            val decoded = decodeAudioToStereo44k(context, Uri.parse(uriStr), maxDurationMs = clip.durationMs * 4L + 4000L)
                ?: continue
            if (decoded.left.isEmpty()) continue
            anyDecoded = true

            var left = decoded.left
            var right = decoded.right
            if (clip.isReversed) {
                left = left.reversedArray()
                right = right.reversedArray()
            }

            val cfg = clip.audioProcessing
            val eqEnabled = abs(cfg.eqLowDb) > 0.25f || abs(cfg.eqMidDb) > 0.25f || abs(cfg.eqHighDb) > 0.25f
            if (eqEnabled) {
                left = apply3BandEq(left, EXPORT_SAMPLE_RATE, cfg.eqLowDb, cfg.eqMidDb, cfg.eqHighDb)
                right = apply3BandEq(right, EXPORT_SAMPLE_RATE, cfg.eqLowDb, cfg.eqMidDb, cfg.eqHighDb)
            }

            if (cfg.noiseGateThresholdDb > -59f) {
                applyNoiseGateInPlace(left, right, cfg.noiseGateThresholdDb, cfg.noiseGateReduction)
            }

            val semitones = cfg.pitchSemitones
            if (abs(semitones) > 0.2f) {
                val factor = 2.0.pow(semitones / 12.0).toFloat().coerceIn(0.5f, 2.0f)
                left = pitchShiftWsola(left, factor)
                right = pitchShiftWsola(right, factor)
            }

            if (cfg.reverbMix > 0.02f || cfg.echoDelayMs > 10L) {
                applyReverbAndEchoInPlace(left, right, EXPORT_SAMPLE_RATE, cfg)
            }

            val startSample = ((clip.startTimeMs / 1000.0) * EXPORT_SAMPLE_RATE).roundToInt().coerceIn(0, totalFrames - 1)
            val clipSampleLen = ((clip.durationMs / 1000.0) * EXPORT_SAMPLE_RATE).roundToInt().coerceAtLeast(1)
            val endSample = (startSample + clipSampleLen).coerceAtMost(totalFrames)
            val speed = clip.speed.coerceIn(0.1f, 8.0f)

            for (dstIdx in startSample until endSample) {
                val localIdx = dstIdx - startSample
                val srcIdxFloat = localIdx * speed
                val src0 = srcIdxFloat.toInt()
                if (src0 !in left.indices) break
                val src1 = min(src0 + 1, left.lastIndex)
                val frac = srcIdxFloat - src0
                val sL = left[src0] * (1f - frac) + left[src1] * frac
                val sR = right[src0] * (1f - frac) + right[src1] * frac

                val clipFrac = (localIdx.toFloat() / clipSampleLen.toFloat()).coerceIn(0f, 1f)
                val timelineMs = ((dstIdx.toLong() * 1000L) / EXPORT_SAMPLE_RATE)
                val envGain = evaluateEnvelopeGain(cfg, clipFrac)
                val duckGain = computeDuckingGain(clip, project, timelineMs)
                val totalVol = (clip.volume * envGain * duckGain).coerceIn(0f, 2.0f)
                val (gainL, gainR) = computeStereoGains(totalVol, cfg.pan)
                mixL[dstIdx] += sL * gainL
                mixR[dstIdx] += sR * gainR
            }
        }

        if (!anyDecoded) return false

        val pcmInterleaved = ShortArray(totalFrames * 2)
        for (i in 0 until totalFrames) {
            val l = (mixL[i].coerceIn(-1f, 1f) * 32767f).roundToInt().toShort()
            val r = (mixR[i].coerceIn(-1f, 1f) * 32767f).roundToInt().toShort()
            pcmInterleaved[i * 2] = l
            pcmInterleaved[i * 2 + 1] = r
        }

        val tempAacFile = File(outMp4File.parentFile, "audio_tmp_${System.currentTimeMillis()}.mp4")
        return try {
            val aacOk = encodeStereoPcmToAacMp4(pcmInterleaved, EXPORT_SAMPLE_RATE, tempAacFile)
            if (!aacOk) return false
            muxVideoAndAudioMp4(videoOnlyFile, tempAacFile, outMp4File)
            true
        } catch (_: Throwable) {
            false
        } finally {
            tempAacFile.delete()
        }
    }

    private data class DecodedStereo(val left: FloatArray, val right: FloatArray)

    private fun decodeAudioToStereo44k(
        context: Context,
        uri: Uri,
        maxDurationMs: Long
    ): DecodedStereo? {
        val extractor = MediaExtractor()
        var decoder: MediaCodec? = null
        return try {
            if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
                extractor.setDataSource(uri.path!!)
            } else {
                extractor.setDataSource(context, uri, null)
            }
            var audioTrackIndex = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    format = f
                    break
                }
            }
            if (audioTrackIndex < 0 || format == null) return null
            extractor.selectTrack(audioTrackIndex)

            val mime = format.getString(MediaFormat.KEY_MIME) ?: return null
            var srcRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            var srcChannels = if (format.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) format.getInteger(MediaFormat.KEY_CHANNEL_COUNT) else 1

            decoder = MediaCodec.createDecoderByType(mime)
            decoder.configure(format, null, null, 0)
            decoder.start()

            val leftList = ArrayList<Float>(EXPORT_SAMPLE_RATE * 4)
            val rightList = ArrayList<Float>(EXPORT_SAMPLE_RATE * 4)
            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            val maxSamples = ((maxDurationMs / 1000.0) * srcRate).roundToInt().coerceAtLeast(srcRate)

            while (!outputDone && leftList.size < maxSamples) {
                if (!inputDone) {
                    val inIdx = decoder.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val buf = decoder.getInputBuffer(inIdx)!!
                        val sampleSize = extractor.readSampleData(buf, 0)
                        if (sampleSize < 0) {
                            decoder.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            decoder.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }

                val outIdx = decoder.dequeueOutputBuffer(info, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val nf = decoder.outputFormat
                        if (nf.containsKey(MediaFormat.KEY_SAMPLE_RATE)) srcRate = nf.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                        if (nf.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) srcChannels = nf.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
                    }
                    outIdx >= 0 -> {
                        val outBuf = decoder.getOutputBuffer(outIdx)
                        if (outBuf != null && info.size > 0) {
                            outBuf.position(info.offset)
                            outBuf.limit(info.offset + info.size)
                            val shortBuf = outBuf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                            val count = shortBuf.remaining()
                            val ch = srcChannels.coerceAtLeast(1)
                            var i = 0
                            while (i + ch - 1 < count) {
                                val sL = shortBuf.get(i) / 32768f
                                val sR = if (ch > 1) shortBuf.get(i + 1) / 32768f else sL
                                leftList.add(sL)
                                rightList.add(sR)
                                i += ch
                            }
                        }
                        decoder.releaseOutputBuffer(outIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            outputDone = true
                        }
                    }
                }
            }

            if (leftList.isEmpty()) return null
            if (srcRate == EXPORT_SAMPLE_RATE) {
                DecodedStereo(leftList.toFloatArray(), rightList.toFloatArray())
            } else {
                val resampL = resampleLinear(leftList.toFloatArray(), srcRate, EXPORT_SAMPLE_RATE)
                val resampR = resampleLinear(rightList.toFloatArray(), srcRate, EXPORT_SAMPLE_RATE)
                DecodedStereo(resampL, resampR)
            }
        } catch (_: Throwable) {
            null
        } finally {
            runCatching { decoder?.stop() }
            runCatching { decoder?.release() }
            runCatching { extractor.release() }
        }
    }

    private fun resampleLinear(input: FloatArray, srcRate: Int, dstRate: Int): FloatArray {
        if (input.size < 2 || srcRate <= 0 || srcRate == dstRate) return input
        val ratio = srcRate.toDouble() / dstRate.toDouble()
        val outLen = (input.size / ratio).roundToInt().coerceAtLeast(1)
        val out = FloatArray(outLen)
        for (i in 0 until outLen) {
            val pos = i * ratio
            val i0 = pos.toInt().coerceIn(0, input.lastIndex)
            val i1 = min(i0 + 1, input.lastIndex)
            val frac = (pos - i0).toFloat()
            out[i] = input[i0] * (1f - frac) + input[i1] * frac
        }
        return out
    }

    private fun apply3BandEq(
        samples: FloatArray,
        sampleRate: Int,
        lowDb: Float,
        midDb: Float,
        highDb: Float
    ): FloatArray {
        var out = samples.copyOf()
        if (abs(lowDb) > 0.25f) {
            out = applyBiquadLowShelf(out, sampleRate, 130f, lowDb.coerceIn(-12f, 12f))
        }
        if (abs(midDb) > 0.25f) {
            out = applyBiquadPeaking(out, sampleRate, 1000f, 1.0f, midDb.coerceIn(-12f, 12f))
        }
        if (abs(highDb) > 0.25f) {
            out = applyBiquadHighShelf(out, sampleRate, 5500f, highDb.coerceIn(-12f, 12f))
        }
        return out
    }

    private fun applyBiquadLowShelf(x: FloatArray, sr: Int, freq: Float, db: Float): FloatArray {
        val a = 10.0.pow(db / 40.0)
        val w0 = 2.0 * PI * freq / sr
        val alpha = sin(w0) / 2.0 * kotlin.math.sqrt(2.0)
        val cosW0 = cos(w0)
        val sqrtA = kotlin.math.sqrt(a)
        val b0 = a * ((a + 1) - (a - 1) * cosW0 + 2 * sqrtA * alpha)
        val b1 = 2 * a * ((a - 1) - (a + 1) * cosW0)
        val b2 = a * ((a + 1) - (a - 1) * cosW0 - 2 * sqrtA * alpha)
        val a0 = (a + 1) + (a - 1) * cosW0 + 2 * sqrtA * alpha
        val a1 = -2 * ((a - 1) + (a + 1) * cosW0)
        val a2 = (a + 1) + (a - 1) * cosW0 - 2 * sqrtA * alpha
        return runBiquad(x, b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0)
    }

    private fun applyBiquadHighShelf(x: FloatArray, sr: Int, freq: Float, db: Float): FloatArray {
        val a = 10.0.pow(db / 40.0)
        val w0 = 2.0 * PI * freq / sr
        val alpha = sin(w0) / 2.0 * kotlin.math.sqrt(2.0)
        val cosW0 = cos(w0)
        val sqrtA = kotlin.math.sqrt(a)
        val b0 = a * ((a + 1) + (a - 1) * cosW0 + 2 * sqrtA * alpha)
        val b1 = -2 * a * ((a - 1) + (a + 1) * cosW0)
        val b2 = a * ((a + 1) + (a - 1) * cosW0 - 2 * sqrtA * alpha)
        val a0 = (a + 1) - (a - 1) * cosW0 + 2 * sqrtA * alpha
        val a1 = 2 * ((a - 1) - (a + 1) * cosW0)
        val a2 = (a + 1) - (a - 1) * cosW0 - 2 * sqrtA * alpha
        return runBiquad(x, b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0)
    }

    private fun applyBiquadPeaking(x: FloatArray, sr: Int, freq: Float, q: Float, db: Float): FloatArray {
        val a = 10.0.pow(db / 40.0)
        val w0 = 2.0 * PI * freq / sr
        val alpha = sin(w0) / (2.0 * q)
        val cosW0 = cos(w0)
        val b0 = 1 + alpha * a
        val b1 = -2 * cosW0
        val b2 = 1 - alpha * a
        val a0 = 1 + alpha / a
        val a1 = -2 * cosW0
        val a2 = 1 - alpha / a
        return runBiquad(x, b0 / a0, b1 / a0, b2 / a0, a1 / a0, a2 / a0)
    }

    private fun runBiquad(x: FloatArray, b0: Double, b1: Double, b2: Double, a1: Double, a2: Double): FloatArray {
        val out = FloatArray(x.size)
        var x1 = 0.0; var x2 = 0.0
        var y1 = 0.0; var y2 = 0.0
        for (i in x.indices) {
            val xi = x[i].toDouble()
            val yi = b0 * xi + b1 * x1 + b2 * x2 - a1 * y1 - a2 * y2
            x2 = x1; x1 = xi
            y2 = y1; y1 = yi
            out[i] = yi.toFloat()
        }
        return out
    }

    private fun applyNoiseGateInPlace(
        left: FloatArray,
        right: FloatArray,
        thresholdDb: Float,
        reduction: Float
    ) {
        val thresh = 10.0.pow(thresholdDb.coerceIn(-60f, -2f) / 20.0).toFloat()
        val floorGain = (1f - reduction.coerceIn(0f, 1f)).coerceIn(0.01f, 1f)
        var env = 0f
        var gain = 1f
        for (i in left.indices) {
            val peak = maxOf(abs(left[i]), abs(right[i]))
            env = if (peak > env) env * 0.85f + peak * 0.15f else env * 0.996f + peak * 0.004f
            val targetGain = if (env < thresh) floorGain else 1.0f
            gain = gain * 0.985f + targetGain * 0.015f
            left[i] *= gain
            right[i] *= gain
        }
    }

    private fun pitchShiftWsola(input: FloatArray, pitchRatio: Float): FloatArray {
        if (input.size < 1024 || abs(pitchRatio - 1f) < 0.01f) return input
        val winSize = 1024
        val halfWin = winSize / 2
        val out = FloatArray(input.size)
        val norm = FloatArray(input.size)
        var outPos = 0
        while (outPos + winSize < input.size) {
            val centerSrc = (outPos.toFloat() / halfWin.toFloat()) * (halfWin * 1.0f)
            val grainStart = centerSrc.roundToInt().coerceIn(0, input.size - (winSize * pitchRatio).roundToInt().coerceAtLeast(1) - 1)
            for (k in 0 until winSize) {
                val srcPos = grainStart + k * pitchRatio
                val i0 = srcPos.toInt().coerceIn(0, input.lastIndex)
                val i1 = min(i0 + 1, input.lastIndex)
                val frac = srcPos - i0
                val hann = 0.5f * (1f - cos(2f * PI.toFloat() * k / winSize))
                val sample = input[i0] * (1f - frac) + input[i1] * frac
                out[outPos + k] += sample * hann
                norm[outPos + k] += hann
            }
            outPos += halfWin
        }
        for (i in out.indices) {
            out[i] = if (norm[i] > 0.01f) out[i] / norm[i] else input[i]
        }
        return out
    }

    private fun applyReverbAndEchoInPlace(
        left: FloatArray,
        right: FloatArray,
        sr: Int,
        cfg: AudioProcessingConfig
    ) {
        val n = left.size
        val reverbMix = cfg.reverbMix.coerceIn(0f, 1f)
        if (reverbMix > 0.02f) {
            val room = cfg.reverbRoomSize.coerceIn(0.15f, 1.0f)
            val d1 = (0.0297f * room * sr).roundToInt().coerceAtLeast(64)
            val d2 = (0.0371f * room * sr).roundToInt().coerceAtLeast(64)
            val feedback = (0.45f + room * 0.35f).coerceIn(0.2f, 0.82f)
            val bufL = FloatArray(n)
            val bufR = FloatArray(n)
            for (i in 0 until n) {
                val tap1L = if (i >= d1) bufL[i - d1] else 0f
                val tap2L = if (i >= d2) bufL[i - d2] else 0f
                val tap1R = if (i >= d1) bufR[i - d1] else 0f
                val tap2R = if (i >= d2) bufR[i - d2] else 0f
                bufL[i] = left[i] + ((tap1L + tap2L) * 0.5f) * feedback
                bufR[i] = right[i] + ((tap1R + tap2R) * 0.5f) * feedback
            }
            for (i in 0 until n) {
                left[i] = left[i] * (1f - reverbMix * 0.55f) + bufL[i] * (reverbMix * 0.6f)
                right[i] = right[i] * (1f - reverbMix * 0.55f) + bufR[i] * (reverbMix * 0.6f)
            }
        }
        val echoSamples = ((cfg.echoDelayMs.coerceIn(0L, 1200L) / 1000.0) * sr).roundToInt()
        val echoFb = cfg.echoFeedback.coerceIn(0f, 0.85f)
        if (echoSamples > 32 && echoFb > 0.02f) {
            for (i in echoSamples until n) {
                left[i] = (left[i] + left[i - echoSamples] * echoFb).coerceIn(-1.2f, 1.2f)
                right[i] = (right[i] + right[i - echoSamples] * echoFb).coerceIn(-1.2f, 1.2f)
            }
        }
    }

    private fun encodeStereoPcmToAacMp4(pcm: ShortArray, sampleRate: Int, outFile: File): Boolean {
        val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, 2).apply {
            setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            setInteger(MediaFormat.KEY_BIT_RATE, 192_000)
            setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
        }
        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        codec.start()

        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var trackIndex = -1
        var muxerStarted = false
        val info = MediaCodec.BufferInfo()
        var sampleCursor = 0
        val totalFrames = pcm.size / 2
        var inputDone = false
        var outputDone = false

        try {
            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val buf = codec.getInputBuffer(inIdx)!!
                        buf.clear()
                        if (sampleCursor >= totalFrames) {
                            codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            val framesRemaining = totalFrames - sampleCursor
                            val maxFrames = buf.capacity() / 4
                            val framesToWrite = min(framesRemaining, maxFrames)
                            buf.order(ByteOrder.LITTLE_ENDIAN)
                            val base = sampleCursor * 2
                            for (i in 0 until framesToWrite * 2) {
                                buf.putShort(pcm[base + i])
                            }
                            val ptsUs = (sampleCursor.toLong() * 1_000_000L) / sampleRate.toLong()
                            codec.queueInputBuffer(inIdx, 0, framesToWrite * 4, ptsUs, 0)
                            sampleCursor += framesToWrite
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        if (!muxerStarted) {
                            trackIndex = muxer.addTrack(codec.outputFormat)
                            muxer.start()
                            muxerStarted = true
                        }
                    }
                    outIdx >= 0 -> {
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null) {
                            if ((info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) info.size = 0
                            if (info.size > 0 && muxerStarted) {
                                outBuf.position(info.offset)
                                outBuf.limit(info.offset + info.size)
                                muxer.writeSampleData(trackIndex, outBuf, info)
                            }
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            outputDone = true
                        }
                    }
                }
            }
            return muxerStarted
        } finally {
            runCatching { codec.stop() }
            runCatching { codec.release() }
            if (muxerStarted) runCatching { muxer.stop() }
            runCatching { muxer.release() }
        }
    }

    private fun muxVideoAndAudioMp4(videoFile: File, audioFile: File, outFile: File) {
        val vExt = MediaExtractor()
        val aExt = MediaExtractor()
        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var started = false
        try {
            vExt.setDataSource(videoFile.absolutePath)
            aExt.setDataSource(audioFile.absolutePath)
            var vTrackIdx = -1
            var vFmt: MediaFormat? = null
            for (i in 0 until vExt.trackCount) {
                val f = vExt.getTrackFormat(i)
                if (f.getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true) {
                    vTrackIdx = i; vFmt = f; break
                }
            }
            var aTrackIdx = -1
            var aFmt: MediaFormat? = null
            for (i in 0 until aExt.trackCount) {
                val f = aExt.getTrackFormat(i)
                if (f.getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true) {
                    aTrackIdx = i; aFmt = f; break
                }
            }
            if (vTrackIdx < 0 || vFmt == null) throw IllegalStateException("Missing video track")
            vExt.selectTrack(vTrackIdx)
            val muxVideoTrack = muxer.addTrack(vFmt)
            val muxAudioTrack = if (aTrackIdx >= 0 && aFmt != null) {
                aExt.selectTrack(aTrackIdx)
                muxer.addTrack(aFmt)
            } else -1
            muxer.start()
            started = true

            val buf = ByteBuffer.allocate(512 * 1024)
            val info = MediaCodec.BufferInfo()
            while (true) {
                val size = vExt.readSampleData(buf, 0)
                if (size < 0) break
                info.offset = 0
                info.size = size
                info.presentationTimeUs = vExt.sampleTime
                info.flags = if ((vExt.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) MediaCodec.BUFFER_FLAG_KEY_FRAME else 0
                muxer.writeSampleData(muxVideoTrack, buf, info)
                vExt.advance()
            }
            if (muxAudioTrack >= 0) {
                while (true) {
                    val size = aExt.readSampleData(buf, 0)
                    if (size < 0) break
                    info.offset = 0
                    info.size = size
                    info.presentationTimeUs = aExt.sampleTime
                    info.flags = if ((aExt.sampleFlags and MediaExtractor.SAMPLE_FLAG_SYNC) != 0) MediaCodec.BUFFER_FLAG_KEY_FRAME else 0
                    muxer.writeSampleData(muxAudioTrack, buf, info)
                    aExt.advance()
                }
            }
        } finally {
            runCatching { vExt.release() }
            runCatching { aExt.release() }
            if (started) runCatching { muxer.stop() }
            runCatching { muxer.release() }
        }
    }
}
