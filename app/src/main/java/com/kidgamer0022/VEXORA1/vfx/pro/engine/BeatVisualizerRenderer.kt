package com.kidgamer0022.VEXORA1.vfx.pro.engine

import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.kidgamer0022.VEXORA1.vfx.pro.model.BeatVisualizerConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.BeatVisualizerStyle
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType
import com.kidgamer0022.VEXORA1.vfx.pro.model.Project
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

object BeatVisualizerRenderer {

    /**
     * Resolves an array of normalized bar amplitudes [0..1] synchronized to active timeline audio
     * waveformSamples & beatMarkersMs (or procedural beat pulse synced to timeline playhead).
     */
    fun computeBandEnergies(
        project: Project,
        visualizerClip: ClipItem,
        currentTimeMs: Long
    ): FloatArray {
        val cfg = visualizerClip.beatVisualizerConfig ?: BeatVisualizerConfig()
        val count = cfg.barCount.coerceIn(8, 64)
        val audioClips = project.tracks
            .filter { !it.isMuted }
            .flatMap { it.clips }
            .filter { it.type == ClipType.AUDIO || (it.type == ClipType.VIDEO_SAMPLE && it.volume > 0.05f) }

        val targetAudio = cfg.sourceAudioClipId?.let { id ->
            audioClips.find { it.id == id }
        } ?: audioClips.firstOrNull { currentTimeMs in it.startTimeMs..it.endTimeMs }
            ?: audioClips.firstOrNull()

        val sens = cfg.sensitivity.coerceIn(0.15f, 1.8f)
        val out = FloatArray(count)
        if (targetAudio != null && targetAudio.waveformSamples.isNotEmpty() && currentTimeMs in targetAudio.startTimeMs..targetAudio.endTimeMs) {
            val samples = targetAudio.waveformSamples
            val relFrac = ((currentTimeMs - targetAudio.startTimeMs).toFloat() / targetAudio.durationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
            val centerIdx = (relFrac * (samples.size - 1)).roundToInt().coerceIn(0, samples.lastIndex)
            val baseEnergy = samples[centerIdx].coerceIn(0.05f, 1f)

            // Boost on nearby beat markers
            val nearestBeat = targetAudio.beatMarkersMs.minOfOrNull { abs(it - currentTimeMs) } ?: 9999L
            val beatBoost = if (nearestBeat < 140L) (1f - nearestBeat / 140f) * 0.55f else 0f

            for (i in 0 until count) {
                val sampleOffset = (i - count / 2)
                val idx = (centerIdx + sampleOffset).coerceIn(0, samples.lastIndex)
                val harmonic = abs(sin((currentTimeMs / 180f) + i * 0.42f)) * 0.28f
                val envelope = (samples[idx] * 0.72f + baseEnergy * 0.28f + harmonic + beatBoost) * sens
                out[i] = envelope.coerceIn(0.06f, 1.0f)
            }
        } else {
            val sec = currentTimeMs / 1000f
            val pulse = 0.45f + 0.45f * abs(sin(sec * PI.toFloat() * 2f))
            for (i in 0 until count) {
                val wave = abs(sin(sec * 5.2f + i * 0.45f)) * 0.5f + abs(cos(sec * 3.1f - i * 0.22f)) * 0.35f
                out[i] = ((wave * 0.65f + pulse * 0.35f) * sens * 0.7f).coerceIn(0.06f, 1.0f)
            }
        }
        return out
    }

    fun DrawScope.drawBeatVisualizerCompose(
        project: Project,
        clip: ClipItem,
        currentTimeMs: Long,
        canvasW: Float,
        canvasH: Float,
        alpha: Float
    ) {
        val cfg = clip.beatVisualizerConfig ?: BeatVisualizerConfig()
        val bands = computeBandEnergies(project, clip, currentTimeMs)
        val primary = Color(cfg.primaryColorHex).copy(alpha = alpha.coerceIn(0f, 1f))
        val secondary = Color(cfg.secondaryColorHex).copy(alpha = alpha.coerceIn(0f, 1f))
        val glow = cfg.glowIntensity.coerceIn(0f, 1f)

        when (cfg.style) {
            BeatVisualizerStyle.SPECTRUM_BARS -> {
                val spanW = canvasW * 0.82f
                val maxBarH = canvasH * 0.32f
                val step = spanW / bands.size.toFloat()
                val barW = (step * 0.62f).coerceAtLeast(3f)
                val startX = -spanW / 2f + (step - barW) * 0.5f
                val brush = Brush.verticalGradient(listOf(secondary, primary))
                bands.forEachIndexed { idx, amp ->
                    val h = (maxBarH * amp).coerceAtLeast(6f)
                    val x = startX + idx * step
                    if (glow > 0.1f) {
                        drawRoundRect(
                            color = primary.copy(alpha = (alpha * glow * 0.25f).coerceIn(0f, 1f)),
                            topLeft = Offset(x - 3f, -h / 2f - 4f),
                            size = Size(barW + 6f, h + 8f),
                            cornerRadius = CornerRadius(barW, barW)
                        )
                    }
                    drawRoundRect(
                        brush = brush,
                        topLeft = Offset(x, -h / 2f),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(barW * 0.5f, barW * 0.5f)
                    )
                }
            }
            BeatVisualizerStyle.RADIAL_PULSE -> {
                val baseR = minOf(canvasW, canvasH) * 0.18f
                val maxSpike = minOf(canvasW, canvasH) * 0.16f
                bands.forEachIndexed { idx, amp ->
                    val angle = (idx.toFloat() / bands.size.toFloat()) * 2f * PI.toFloat() - PI.toFloat() / 2f
                    val r0 = baseR
                    val r1 = baseR + maxSpike * amp
                    val p0 = Offset(cos(angle) * r0, sin(angle) * r0)
                    val p1 = Offset(cos(angle) * r1, sin(angle) * r1)
                    val t = idx.toFloat() / bands.size.coerceAtLeast(1).toFloat()
                    val strokeColor = androidx.compose.ui.graphics.lerp(primary, secondary, t)
                    drawLine(
                        color = strokeColor,
                        start = p0,
                        end = p1,
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                }
                val avg = bands.average().toFloat()
                drawCircle(
                    brush = Brush.radialGradient(listOf(secondary.copy(alpha = alpha * 0.45f), Color.Transparent)),
                    radius = baseR * (0.85f + avg * 0.45f),
                    center = Offset.Zero
                )
            }
            BeatVisualizerStyle.WAVEFORM_RIBBON -> {
                val spanW = canvasW * 0.86f
                val maxAmp = canvasH * 0.22f
                val path = androidx.compose.ui.graphics.Path()
                val stepX = spanW / (bands.size - 1).coerceAtLeast(1)
                bands.forEachIndexed { i, amp ->
                    val x = -spanW / 2f + i * stepX
                    val y = (if (i % 2 == 0) -1f else 1f) * amp * maxAmp
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                if (glow > 0.1f) {
                    drawPath(
                        path = path,
                        color = secondary.copy(alpha = alpha * glow * 0.35f),
                        style = Stroke(width = 14f, cap = StrokeCap.Round)
                    )
                }
                drawPath(
                    path = path,
                    brush = Brush.horizontalGradient(listOf(primary, secondary, primary)),
                    style = Stroke(width = 5f, cap = StrokeCap.Round)
                )
            }
            BeatVisualizerStyle.NEON_RING -> {
                val avg = bands.average().toFloat()
                val baseR = minOf(canvasW, canvasH) * (0.20f + avg * 0.08f)
                if (glow > 0.1f) {
                    drawCircle(
                        brush = Brush.sweepGradient(listOf(primary, secondary, primary)),
                        radius = baseR,
                        center = Offset.Zero,
                        style = Stroke(width = 18f * glow + 4f),
                        alpha = (alpha * 0.35f).coerceIn(0f, 1f)
                    )
                }
                drawCircle(
                    brush = Brush.sweepGradient(listOf(primary, secondary, primary)),
                    radius = baseR,
                    center = Offset.Zero,
                    style = Stroke(width = 6f)
                )
            }
        }
    }

    fun drawBeatVisualizerAndroidCanvas(
        canvas: Canvas,
        project: Project,
        clip: ClipItem,
        currentTimeMs: Long,
        canvasW: Float,
        canvasH: Float,
        alpha: Float
    ) {
        val cfg = clip.beatVisualizerConfig ?: BeatVisualizerConfig()
        val bands = computeBandEnergies(project, clip, currentTimeMs)
        val aInt = (alpha.coerceIn(0f, 1f) * 255).roundToInt().coerceIn(0, 255)
        val pColor = applyAlpha(cfg.primaryColorHex.toInt(), aInt)
        val sColor = applyAlpha(cfg.secondaryColorHex.toInt(), aInt)

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        when (cfg.style) {
            BeatVisualizerStyle.SPECTRUM_BARS -> {
                val spanW = canvasW * 0.82f
                val maxBarH = canvasH * 0.32f
                val step = spanW / bands.size.toFloat()
                val barW = (step * 0.62f).coerceAtLeast(3f)
                val startX = -spanW / 2f + (step - barW) * 0.5f
                paint.shader = LinearGradient(0f, -maxBarH / 2f, 0f, maxBarH / 2f, sColor, pColor, Shader.TileMode.CLAMP)
                bands.forEachIndexed { idx, amp ->
                    val h = (maxBarH * amp).coerceAtLeast(6f)
                    val x = startX + idx * step
                    canvas.drawRoundRect(x, -h / 2f, x + barW, h / 2f, barW * 0.5f, barW * 0.5f, paint)
                }
            }
            BeatVisualizerStyle.RADIAL_PULSE -> {
                paint.strokeCap = Paint.Cap.ROUND
                paint.strokeWidth = 5f
                val baseR = minOf(canvasW, canvasH) * 0.18f
                val maxSpike = minOf(canvasW, canvasH) * 0.16f
                bands.forEachIndexed { idx, amp ->
                    val angle = (idx.toFloat() / bands.size.toFloat()) * 2f * PI.toFloat() - PI.toFloat() / 2f
                    val r1 = baseR + maxSpike * amp
                    paint.color = if (idx % 2 == 0) pColor else sColor
                    canvas.drawLine(cos(angle) * baseR, sin(angle) * baseR, cos(angle) * r1, sin(angle) * r1, paint)
                }
            }
            BeatVisualizerStyle.WAVEFORM_RIBBON -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 6f
                paint.strokeCap = Paint.Cap.ROUND
                paint.shader = LinearGradient(-canvasW * 0.4f, 0f, canvasW * 0.4f, 0f, pColor, sColor, Shader.TileMode.CLAMP)
                val spanW = canvasW * 0.86f
                val maxAmp = canvasH * 0.22f
                val stepX = spanW / (bands.size - 1).coerceAtLeast(1)
                val path = Path()
                bands.forEachIndexed { i, amp ->
                    val x = -spanW / 2f + i * stepX
                    val y = (if (i % 2 == 0) -1f else 1f) * amp * maxAmp
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                canvas.drawPath(path, paint)
            }
            BeatVisualizerStyle.NEON_RING -> {
                val avg = bands.average().toFloat()
                val baseR = minOf(canvasW, canvasH) * (0.20f + avg * 0.08f)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 8f
                paint.color = pColor
                canvas.drawCircle(0f, 0f, baseR, paint)
                paint.strokeWidth = 4f
                paint.color = sColor
                canvas.drawCircle(0f, 0f, baseR * 0.86f, paint)
            }
        }
    }

    private fun applyAlpha(color: Int, alpha: Int): Int {
        val baseAlpha = (color ushr 24) and 0xFF
        val combined = ((baseAlpha * alpha) / 255f).roundToInt().coerceIn(0, 255)
        return (color and 0x00FFFFFF) or (combined shl 24)
    }
}
