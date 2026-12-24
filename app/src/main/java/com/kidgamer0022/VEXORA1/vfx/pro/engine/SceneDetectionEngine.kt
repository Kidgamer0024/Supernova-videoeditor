package com.kidgamer0022.VEXORA1.vfx.pro.engine

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

data class SceneCutCandidate(
    val sourceTimeMs: Long,
    val timelineTimeMs: Long,
    val changeScore: Float
)

object SceneDetectionEngine {

    /**
     * Scans frames along a video clip's duration using luminance histogram + coarse pixel-grid deltas
     * to locate genuine scene transitions.
     */
    suspend fun detectScenes(
        context: Context,
        mediaUri: String?,
        clipStartMs: Long,
        clipDurationMs: Long,
        clipSpeed: Float = 1.0f,
        sensitivity: Float = 0.55f,
        minSceneGapMs: Long = 800L
    ): List<SceneCutCandidate> = withContext(Dispatchers.IO) {
        if (mediaUri.isNullOrBlank() || clipDurationMs < 1000L) return@withContext emptyList()
        val retriever = MediaMetadataRetriever()
        try {
            val uri = Uri.parse(mediaUri)
            if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
                retriever.setDataSource(uri.path)
            } else {
                retriever.setDataSource(context, uri)
            }
            val sourceDurMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()?.coerceAtLeast(500L) ?: clipDurationMs
            val effectiveSpanMs = minOf(sourceDurMs, (clipDurationMs * clipSpeed.coerceIn(0.1f, 8f)).toLong())
            val sampleStepMs = (effectiveSpanMs / 44L).coerceIn(180L, 450L)
            val threshold = (0.42f - sensitivity.coerceIn(0.1f, 0.95f) * 0.30f).coerceIn(0.08f, 0.38f)

            var prevSig: FloatArray? = null
            var prevHist: FloatArray? = null
            var lastCutTimelineMs = -minSceneGapMs
            val cuts = mutableListOf<SceneCutCandidate>()

            var srcMs = sampleStepMs
            while (srcMs < effectiveSpanMs - 200L) {
                val frame = runCatching {
                    retriever.getFrameAtTime(srcMs * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                }.getOrNull()
                if (frame != null) {
                    val (sig, hist) = computeSignatureAndHistogram(frame)
                    if (!frame.isRecycled) frame.recycle()
                    val pSig = prevSig
                    val pHist = prevHist
                    if (pSig != null && pHist != null) {
                        var gridDiff = 0f
                        for (i in sig.indices) {
                            gridDiff += abs(sig[i] - pSig[i])
                        }
                        gridDiff /= sig.size.toFloat()

                        var histDiff = 0f
                        for (i in hist.indices) {
                            histDiff += abs(hist[i] - pHist[i])
                        }
                        histDiff *= 0.5f

                        val combined = (gridDiff * 0.55f + histDiff * 0.45f).coerceIn(0f, 1f)
                        val timelineMs = clipStartMs + (srcMs / clipSpeed.coerceIn(0.1f, 8f)).toLong()
                        if (combined >= threshold && (timelineMs - lastCutTimelineMs) >= minSceneGapMs) {
                            cuts += SceneCutCandidate(
                                sourceTimeMs = srcMs,
                                timelineTimeMs = timelineMs,
                                changeScore = combined
                            )
                            lastCutTimelineMs = timelineMs
                        }
                    }
                    prevSig = sig
                    prevHist = hist
                }
                srcMs += sampleStepMs
            }
            cuts
        } catch (_: Throwable) {
            emptyList()
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun computeSignatureAndHistogram(bmp: Bitmap): Pair<FloatArray, FloatArray> {
        val w = 16
        val h = 16
        val scaled = Bitmap.createScaledBitmap(bmp, w, h, true)
        val pixels = IntArray(w * h)
        scaled.getPixels(pixels, 0, w, 0, 0, w, h)
        if (scaled !== bmp && !scaled.isRecycled) scaled.recycle()

        val lumaGrid = FloatArray(w * h)
        val hist = FloatArray(16)
        for (i in pixels.indices) {
            val c = pixels[i]
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            val luma = ((0.299f * r + 0.587f * g + 0.114f * b) / 255f).coerceIn(0f, 1f)
            lumaGrid[i] = luma
            val bin = (luma * 15.99f).toInt().coerceIn(0, 15)
            hist[bin] += 1f / pixels.size.toFloat()
        }
        return lumaGrid to hist
    }
}
