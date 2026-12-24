package com.kidgamer0022.VEXORA1.vfx.pro.engine

import android.graphics.Bitmap
import android.graphics.Color
import com.kidgamer0022.VEXORA1.vfx.pro.model.ColorGradingSettings
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectKernel
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectType
import com.kidgamer0022.VEXORA1.vfx.pro.model.LutPreset
import com.kidgamer0022.VEXORA1.vfx.pro.model.VideoEffect
import java.util.UUID
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

// ────────────────────────── OPTICAL FLOW INTERPOLATION ──────────────────────────

object VideoVfxProEngine {

    /**
     * Real block-matching motion-compensated frame interpolator for smoother slow motion.
     * Downscales internally if needed for fast mobile responsiveness.
     */
    fun interpolateFramesOpticalFlow(
        prev: Bitmap,
        next: Bitmap,
        alpha: Float,
        blockSize: Int = 8,
        searchRadius: Int = 4
    ): Bitmap {
        val t = alpha.coerceIn(0f, 1f)
        val w = min(prev.width, next.width).coerceAtLeast(1)
        val h = min(prev.height, next.height).coerceAtLeast(1)
        val srcA = if (prev.width != w || prev.height != h) Bitmap.createScaledBitmap(prev, w, h, true) else prev
        val srcB = if (next.width != w || next.height != h) Bitmap.createScaledBitmap(next, w, h, true) else next

        val pxA = IntArray(w * h)
        val pxB = IntArray(w * h)
        srcA.getPixels(pxA, 0, w, 0, 0, w, h)
        srcB.getPixels(pxB, 0, w, 0, 0, w, h)

        val lumaA = FloatArray(w * h) { i -> luminance(pxA[i]) }
        val lumaB = FloatArray(w * h) { i -> luminance(pxB[i]) }
        val out = IntArray(w * h)

        val bs = blockSize.coerceIn(4, 24)
        val sr = searchRadius.coerceIn(1, 10)

        var by = 0
        while (by < h) {
            val bh = min(bs, h - by)
            var bx = 0
            while (bx < w) {
                val bw = min(bs, w - bx)
                var bestDx = 0
                var bestDy = 0
                var bestErr = Float.MAX_VALUE

                for (dy in -sr..sr step 2) {
                    for (dx in -sr..sr step 2) {
                        var err = 0f
                        var samples = 0
                        var y = 0
                        while (y < bh) {
                            val ay = by + y
                            val my = (ay + dy).coerceIn(0, h - 1)
                            var x = 0
                            while (x < bw) {
                                val ax = bx + x
                                val mx = (ax + dx).coerceIn(0, w - 1)
                                err += abs(lumaA[ay * w + ax] - lumaB[my * w + mx])
                                samples++
                                x += 2
                            }
                            y += 2
                        }
                        if (samples > 0) err /= samples
                        if (err < bestErr) {
                            bestErr = err
                            bestDx = dx
                            bestDy = dy
                        }
                    }
                }

                for (y in 0 until bh) {
                    val py = by + y
                    for (x in 0 until bw) {
                        val px = bx + x
                        val ax = (px - (bestDx * t).roundToInt()).coerceIn(0, w - 1)
                        val ay = (py - (bestDy * t).roundToInt()).coerceIn(0, h - 1)
                        val cx = (px + (bestDx * (1f - t)).roundToInt()).coerceIn(0, w - 1)
                        val cy = (py + (bestDy * (1f - t)).roundToInt()).coerceIn(0, h - 1)
                        out[py * w + px] = lerpArgb(pxA[ay * w + ax], pxB[cy * w + cx], t)
                    }
                }
                bx += bs
            }
            by += bs
        }

        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
    }

    // ────────────────────────── VIDEO STABILIZATION ──────────────────────────

    data class StabilizationOffset(
        val timeMs: Long,
        val shiftX: Float,
        val shiftY: Float
    )

    /**
     * Computes damped moving-average stabilization correction offsets from frame-to-frame
     * luminance projection shifts.
     */
    fun computeStabilizationPlan(
        frames: List<Pair<Long, Bitmap>>,
        smoothingStrength: Float = 0.7f
    ): List<StabilizationOffset> {
        if (frames.size < 2) return emptyList()
        val cumX = FloatArray(frames.size)
        val cumY = FloatArray(frames.size)

        for (i in 1 until frames.size) {
            val (dx, dy) = estimateGlobalShift(frames[i - 1].second, frames[i].second)
            cumX[i] = cumX[i - 1] + dx
            cumY[i] = cumY[i - 1] + dy
        }

        val radius = (1 + (smoothingStrength.coerceIn(0f, 1f) * 5f).roundToInt()).coerceIn(1, 6)
        return frames.mapIndexed { idx, (timeMs, _) ->
            val start = (idx - radius).coerceAtLeast(0)
            val end = (idx + radius).coerceAtMost(frames.lastIndex)
            var sx = 0f
            var sy = 0f
            for (j in start..end) {
                sx += cumX[j]
                sy += cumY[j]
            }
            val count = (end - start + 1).toFloat()
            val smoothX = sx / count
            val smoothY = sy / count
            StabilizationOffset(
                timeMs = timeMs,
                shiftX = (smoothX - cumX[idx]).coerceIn(-60f, 60f),
                shiftY = (smoothY - cumY[idx]).coerceIn(-60f, 60f)
            )
        }
    }

    private fun estimateGlobalShift(prev: Bitmap, curr: Bitmap): Pair<Float, Float> {
        val w = 48
        val h = 48
        val a = Bitmap.createScaledBitmap(prev, w, h, true)
        val b = Bitmap.createScaledBitmap(curr, w, h, true)
        val pxA = IntArray(w * h)
        val pxB = IntArray(w * h)
        a.getPixels(pxA, 0, w, 0, 0, w, h)
        b.getPixels(pxB, 0, w, 0, 0, w, h)
        val rowA = FloatArray(h)
        val rowB = FloatArray(h)
        val colA = FloatArray(w)
        val colB = FloatArray(w)
        for (y in 0 until h) {
            for (x in 0 until w) {
                val la = luminance(pxA[y * w + x])
                val lb = luminance(pxB[y * w + x])
                rowA[y] += la
                rowB[y] += lb
                colA[x] += la
                colB[x] += lb
            }
        }
        val bestDx = best1DShift(colA, colB, maxShift = 8)
        val bestDy = best1DShift(rowA, rowB, maxShift = 8)
        return bestDx.toFloat() to bestDy.toFloat()
    }

    private fun best1DShift(a: FloatArray, b: FloatArray, maxShift: Int): Int {
        var bestS = 0
        var bestErr = Float.MAX_VALUE
        for (s in -maxShift..maxShift) {
            var err = 0f
            var count = 0
            for (i in a.indices) {
                val j = i + s
                if (j in b.indices) {
                    err += abs(a[i] - b[j])
                    count++
                }
            }
            if (count > 0 && err / count < bestErr) {
                bestErr = err / count
                bestS = s
            }
        }
        return bestS
    }

    // ────────────────────────── ADVANCED CHROMA KEY ──────────────────────────

    /**
     * Removes a target screen color (e.g. green or blue) with similarity tolerance,
     * edge feather softness, and green/blue spill suppression.
     */
    fun applyChromaKey(
        source: Bitmap,
        keyColorHex: Long = 0xFF00B140L,
        similarity: Float = 0.34f,
        softness: Float = 0.16f,
        spillSuppression: Float = 0.65f
    ): Bitmap {
        val w = source.width
        val h = source.height
        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)

        val kr = ((keyColorHex shr 16) and 0xFF).toFloat()
        val kg = ((keyColorHex shr 8) and 0xFF).toFloat()
        val kb = (keyColorHex and 0xFF).toFloat()
        val simDist = (similarity.coerceIn(0.05f, 0.9f) * 260f)
        val feather = (softness.coerceIn(0.01f, 0.5f) * 180f)
        val spill = spillSuppression.coerceIn(0f, 1f)
        val greenDominant = kg >= kr && kg >= kb

        for (i in pixels.indices) {
            val c = pixels[i]
            val a = (c ushr 24) and 0xFF
            var r = ((c shr 16) and 0xFF).toFloat()
            var g = ((c shr 8) and 0xFF).toFloat()
            var b = (c and 0xFF).toFloat()

            val dr = r - kr
            val dg = g - kg
            val db = b - kb
            val dist = sqrt(dr * dr + dg * dg + db * db)

            val alphaMult = when {
                dist <= simDist -> 0f
                dist >= simDist + feather -> 1f
                else -> (dist - simDist) / feather
            }

            // Spill suppression along semi-transparent edges
            if (alphaMult < 1f && spill > 0f) {
                if (greenDominant) {
                    val neutral = (r + b) * 0.5f
                    if (g > neutral) {
                        g -= (g - neutral) * spill * (1f - alphaMult * 0.6f)
                    }
                } else {
                    val neutral = (r + g) * 0.5f
                    if (b > neutral) {
                        b -= (b - neutral) * spill * (1f - alphaMult * 0.6f)
                    }
                }
            }

            val outA = (a * alphaMult).roundToInt().coerceIn(0, 255)
            pixels[i] = Color.argb(
                outA,
                r.roundToInt().coerceIn(0, 255),
                g.roundToInt().coerceIn(0, 255),
                b.roundToInt().coerceIn(0, 255)
            )
        }
        return Bitmap.createBitmap(pixels, w, h, Bitmap.Config.ARGB_8888)
    }

    // ────────────────────────── DEPTH MAP EDITOR ──────────────────────────

    /**
     * Generates a pseudo-depth map combining luminance, vertical perspective gradient,
     * and local edge sharpness to separate Foreground / Midground / Background layers.
     */
    fun generateDepthMap(
        source: Bitmap,
        focalDepth: Float = 0.55f,
        depthSpread: Float = 0.35f,
        invert: Boolean = false
    ): Bitmap {
        val w = source.width
        val h = source.height
        val pixels = IntArray(w * h)
        source.getPixels(pixels, 0, w, 0, 0, w, h)
        val out = IntArray(w * h)

        val luma = FloatArray(w * h) { luminance(pixels[it]) / 255f }
        for (y in 0 until h) {
            val vertPersp = y.toFloat() / max(1, h - 1)
            for (x in 0 until w) {
                val idx = y * w + x
                val gx = if (x in 1 until w - 1) abs(luma[idx + 1] - luma[idx - 1]) else 0f
                val gy = if (y in 1 until h - 1) abs(luma[idx + w] - luma[idx - w]) else 0f
                val edge = (gx + gy).coerceIn(0f, 1f)
                var depth = (0.45f * vertPersp + 0.35f * luma[idx] + 0.20f * edge).coerceIn(0f, 1f)
                if (invert) depth = 1f - depth

                // Apply focal plane separation curve
                val distFromFocus = abs(depth - focalDepth.coerceIn(0f, 1f))
                val planeBand = (1f - (distFromFocus / depthSpread.coerceAtLeast(0.05f))).coerceIn(0f, 1f)
                val shade = ((depth * 0.65f + planeBand * 0.35f) * 255f).roundToInt().coerceIn(0, 255)
                out[idx] = Color.argb(255, shade, (shade * 0.92f).roundToInt().coerceIn(0, 255), min(255, shade + 24))
            }
        }
        return Bitmap.createBitmap(out, w, h, Bitmap.Config.ARGB_8888)
    }

    // ────────────────────────── VOICE ISOLATION DSP ──────────────────────────

    /**
     * On-device speech-band filter (high-pass ~220Hz + low-pass ~3600Hz) with adaptive RMS
     * noise gate to reduce rumble, hiss, and quiet background noise in 16-bit PCM audio.
     */
    fun isolateSpeechPcm(
        samples: ShortArray,
        sampleRateHz: Int = 44100,
        isolationStrength: Float = 0.7f
    ): ShortArray {
        if (samples.isEmpty()) return samples
        val s = isolationStrength.coerceIn(0f, 1f)
        val dt = 1f / sampleRateHz.coerceAtLeast(8000).toFloat()

        val rcHp = 1f / (2f * PI.toFloat() * (180f + s * 140f))
        val aHp = rcHp / (rcHp + dt)
        val rcLp = 1f / (2f * PI.toFloat() * (4200f - s * 1000f))
        val aLp = dt / (rcLp + dt)

        val filtered = FloatArray(samples.size)
        var prevX = 0f
        var prevHp = 0f
        var prevLp = 0f
        var energySum = 0.0
        for (i in samples.indices) {
            val x = samples[i] / 32768f
            val hp = aHp * (prevHp + x - prevX)
            val lp = prevLp + aLp * (hp - prevLp)
            prevX = x
            prevHp = hp
            prevLp = lp
            filtered[i] = lp
            energySum += (lp * lp)
        }
        val rms = sqrt((energySum / samples.size).toFloat().coerceAtLeast(1e-8f))
        val gateThresh = rms * (0.20f + s * 0.45f)
        val out = ShortArray(samples.size)
        for (i in samples.indices) {
            val v = filtered[i]
            val gain = if (abs(v) < gateThresh) (1f - s * 0.85f) else 1.0f + s * 0.15f
            val blended = (samples[i] / 32768f) * (1f - s) + (v * gain) * s
            out[i] = (blended.coerceIn(-1f, 1f) * 32767f).roundToInt().toShort()
        }
        return out
    }

    private fun luminance(argb: Int): Float {
        val r = (argb shr 16) and 0xFF
        val g = (argb shr 8) and 0xFF
        val b = argb and 0xFF
        return 0.299f * r + 0.587f * g + 0.114f * b
    }

    private fun lerpArgb(a: Int, b: Int, t: Float): Int {
        val inv = 1f - t
        val aa = (((a ushr 24) and 0xFF) * inv + ((b ushr 24) and 0xFF) * t).roundToInt().coerceIn(0, 255)
        val ar = (((a shr 16) and 0xFF) * inv + ((b shr 16) and 0xFF) * t).roundToInt().coerceIn(0, 255)
        val ag = (((a shr 8) and 0xFF) * inv + ((b shr 8) and 0xFF) * t).roundToInt().coerceIn(0, 255)
        val ab = ((a and 0xFF) * inv + (b and 0xFF) * t).roundToInt().coerceIn(0, 255)
        return Color.argb(aa, ar, ag, ab)
    }
}

// ────────────────────────── NODE-BASED COMPOSITING GRAPH ──────────────────────────

enum class CompositeNodeType(val label: String, val accentHex: Long, val isTerminal: Boolean = false) {
    SOURCE("Media Source", 0xFF4CC9F0L, true),
    CHROMA_KEY("Chroma Key", 0xFF00C853L),
    COLOR_GRADE("Color Grade", 0xFFFFB703L),
    BLUR_GLOW("Blur / Glow", 0xFF9B5DE5L),
    SHARPEN("Crisp Sharpen", 0xFF00E5FFL),
    CHROMATIC("RGB Split", 0xFFFF4FD8L),
    VIGNETTE("Vignette", 0xFF8D99AEL),
    TRANSFORM_FX("Wave / Mirror", 0xFF48CAE4L),
    OUTPUT("Final Composite", 0xFFFF006EL, true)
}

data class CompositeNode(
    val id: String = UUID.randomUUID().toString(),
    val type: CompositeNodeType,
    val title: String = type.label,
    val amount: Float = 0.6f,
    val enabled: Boolean = true,
    val colorHex: Long = 0xFF00E5FFL
)

data class CompiledCompositeResult(
    val effects: List<VideoEffect>,
    val gradingOverride: ColorGradingSettings?
)

object NodeCompositorCompiler {
    fun defaultGraph(): List<CompositeNode> = listOf(
        CompositeNode(id = "node_src", type = CompositeNodeType.SOURCE, amount = 1f),
        CompositeNode(id = "node_grade", type = CompositeNodeType.COLOR_GRADE, amount = 0.55f),
        CompositeNode(id = "node_glow", type = CompositeNodeType.BLUR_GLOW, amount = 0.45f),
        CompositeNode(id = "node_out", type = CompositeNodeType.OUTPUT, amount = 1f)
    )

    fun compile(nodes: List<CompositeNode>, baseGrading: ColorGradingSettings): CompiledCompositeResult {
        val effects = mutableListOf<VideoEffect>()
        var grading: ColorGradingSettings? = null
        nodes.filter { it.enabled }.forEach { node ->
            when (node.type) {
                CompositeNodeType.SOURCE, CompositeNodeType.OUTPUT -> Unit
                CompositeNodeType.CHROMA_KEY -> effects += VideoEffect(
                    type = EffectType.SCANLINES,
                    kernel = EffectKernel.NEON_EDGES,
                    intensity = node.amount.coerceIn(0f, 1f),
                    colorHex = 0xFF00B140L,
                    customName = "Node Chroma Refine"
                )
                CompositeNodeType.COLOR_GRADE -> {
                    val amt = node.amount.coerceIn(0f, 1f)
                    grading = baseGrading.copy(
                        contrast = (1f + amt * 0.45f).coerceIn(0.8f, 1.8f),
                        saturation = (1f + amt * 0.35f).coerceIn(0.5f, 1.8f),
                        lutPreset = if (amt > 0.65f) LutPreset.TEAL_AND_ORANGE else baseGrading.lutPreset
                    )
                }
                CompositeNodeType.BLUR_GLOW -> effects += VideoEffect(
                    type = EffectType.GLOW,
                    kernel = EffectKernel.GLOW,
                    intensity = node.amount.coerceIn(0f, 1f),
                    colorHex = node.colorHex,
                    customName = "Node Glow"
                )
                CompositeNodeType.SHARPEN -> effects += VideoEffect(
                    type = EffectType.FILM_GRAIN,
                    kernel = EffectKernel.SHARPEN_CLARITY,
                    intensity = node.amount.coerceIn(0f, 1f),
                    customName = "Node Sharpen"
                )
                CompositeNodeType.CHROMATIC -> effects += VideoEffect(
                    type = EffectType.CHROMATIC_ABERRATION,
                    kernel = EffectKernel.CHROMATIC_ABERRATION,
                    intensity = node.amount.coerceIn(0f, 1f),
                    customName = "Node RGB Split"
                )
                CompositeNodeType.VIGNETTE -> effects += VideoEffect(
                    type = EffectType.FILM_GRAIN,
                    kernel = EffectKernel.VIGNETTE,
                    intensity = node.amount.coerceIn(0f, 1f),
                    customName = "Node Vignette"
                )
                CompositeNodeType.TRANSFORM_FX -> effects += VideoEffect(
                    type = EffectType.WAVE_WARP,
                    kernel = EffectKernel.WAVE_WARP,
                    intensity = node.amount.coerceIn(0f, 1f),
                    customName = "Node Wave Warp"
                )
            }
        }
        return CompiledCompositeResult(effects, grading)
    }
}
