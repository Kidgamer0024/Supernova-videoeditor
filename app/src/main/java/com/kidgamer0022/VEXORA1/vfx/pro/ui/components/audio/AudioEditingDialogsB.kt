package com.kidgamer0022.VEXORA1.vfx.pro.ui.components.audio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.HearingDisabled
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidgamer0022.VEXORA1.vfx.pro.model.AudioEnvelopePoint
import com.kidgamer0022.VEXORA1.vfx.pro.model.AudioProcessingConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.BeatVisualizerConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.BeatVisualizerStyle
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.FocusedToolDialogShell
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSelectableChip
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSliderRow
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import java.util.Locale

// ────────────────────────── 15. NOISE GATE ──────────────────────────

@Composable
fun AudioNoiseGateDialog(
    clip: ClipItem,
    onApply: (AudioProcessingConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val cfg = clip.audioProcessing
    var thresholdDb by remember(clip.id) { mutableFloatStateOf(cfg.noiseGateThresholdDb) }
    var reduction by remember(clip.id) { mutableFloatStateOf(cfg.noiseGateReduction) }

    FocusedToolDialogShell(
        title = "Noise Gate",
        subtitle = clip.title,
        icon = Icons.Default.HearingDisabled,
        testTag = "audio_noise_gate_dialog",
        onDismiss = onDismiss
    ) {
        Text("Automatically attenuates room hiss and background hum whenever audio drops below the threshold.", color = palette.textSecondary, fontSize = 11.sp)
        // Simple waveform threshold preview
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(74.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(palette.cardBg)
                .border(1.dp, palette.border, RoundedCornerShape(10.dp))
        ) {
            val midY = size.height / 2f
            val normThresh = ((thresholdDb + 60f) / 50f).coerceIn(0f, 1f)
            val gateOffset = normThresh * (size.height * 0.42f)
            val bars = 40
            for (i in 0 until bars) {
                val sample = if (clip.waveformSamples.isNotEmpty()) {
                    clip.waveformSamples[(i * clip.waveformSamples.size) / bars].coerceIn(0.05f, 1f)
                } else {
                    (0.15f + 0.75f * kotlin.math.abs(kotlin.math.sin(i * 0.48f))).coerceIn(0.05f, 1f)
                }
                val h = sample * (size.height * 0.42f)
                val muted = sample < normThresh
                drawLine(
                    color = if (muted) palette.textMuted.copy(alpha = 0.45f) else palette.accentPrimary,
                    start = Offset(i * (size.width / bars) + 4f, midY - h),
                    end = Offset(i * (size.width / bars) + 4f, midY + h),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            drawLine(palette.danger, Offset(0f, midY - gateOffset), Offset(size.width, midY - gateOffset), strokeWidth = 1.5.dp.toPx())
            drawLine(palette.danger, Offset(0f, midY + gateOffset), Offset(size.width, midY + gateOffset), strokeWidth = 1.5.dp.toPx())
        }

        ToolSliderRow("Threshold", thresholdDb, -60f..-10f, String.format(Locale.US, "%.0fdB", thresholdDb), "gate_thresh_slider") { thresholdDb = it }
        ToolSliderRow("Reduction", reduction, 0f..1f, "${(reduction * 100).toInt()}%", "gate_reduction_slider") { reduction = it }
        Button(
            onClick = {
                onApply(cfg.copy(noiseGateThresholdDb = thresholdDb, noiseGateReduction = reduction))
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("gate_apply_button")
        ) {
            Text("Apply Noise Gate", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 16. PITCH SHIFTING ──────────────────────────

@Composable
fun AudioPitchShiftDialog(
    clip: ClipItem,
    onApply: (AudioProcessingConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val cfg = clip.audioProcessing
    var semitones by remember(clip.id) { mutableFloatStateOf(cfg.pitchSemitones) }

    val presets = listOf("Deep -5" to -5f, "Low -2" to -2f, "Natural" to 0f, "High +2" to 2f, "Chipmunk +7" to 7f)

    FocusedToolDialogShell(
        title = "Pitch Shifting",
        subtitle = "${clip.title} • Duration-preserving",
        icon = Icons.Default.MusicNote,
        testTag = "audio_pitch_dialog",
        onDismiss = onDismiss
    ) {
        Text("Shift pitch up or down in semitones without altering clip speed or duration (WSOLA engine on export).", color = palette.textSecondary, fontSize = 11.sp)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(presets) { (label, valSt) ->
                ToolSelectableChip(label, kotlin.math.abs(semitones - valSt) < 0.1f, { semitones = valSt })
            }
        }
        ToolSliderRow(
            label = "Semitones",
            value = semitones,
            range = -12f..12f,
            display = String.format(Locale.US, "%+.1f st", semitones),
            testTag = "pitch_slider"
        ) { semitones = it }
        Button(
            onClick = {
                onApply(cfg.copy(pitchSemitones = semitones))
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("pitch_apply_button")
        ) {
            Text("Apply Pitch Shift", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 17. AUDIO ENVELOPE EDITOR ──────────────────────────

@Composable
fun AudioEnvelopeDialog(
    clip: ClipItem,
    onApply: (AudioProcessingConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val cfg = clip.audioProcessing
    var points by remember(clip.id) {
        mutableStateOf(
            cfg.volumeEnvelope.ifEmpty {
                listOf(AudioEnvelopePoint(0f, 1f), AudioEnvelopePoint(1f, 1f))
            }
        )
    }

    FocusedToolDialogShell(
        title = "Audio Volume Envelope",
        subtitle = "${clip.title} • Tap graph to add or shape points",
        icon = Icons.Default.Timeline,
        testTag = "audio_envelope_dialog",
        onDismiss = onDismiss
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(palette.cardBg)
                .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                .pointerInput(points) {
                    detectTapGestures { offset ->
                        val frac = (offset.x / size.width).coerceIn(0f, 1f)
                        val gain = (1.5f * (1f - (offset.y / size.height))).coerceIn(0f, 1.5f)
                        val filtered = points.filterNot { kotlin.math.abs(it.timeFraction - frac) < 0.04f }
                        points = (filtered + AudioEnvelopePoint(frac, gain)).sortedBy { it.timeFraction }
                    }
                }
                .testTag("envelope_canvas")
        ) {
            val oneLineY = size.height * (1f - 1f / 1.5f)
            drawLine(palette.divider, Offset(0f, oneLineY), Offset(size.width, oneLineY), strokeWidth = 1.dp.toPx())
            val sorted = points.sortedBy { it.timeFraction }
            if (sorted.size >= 2) {
                val path = Path()
                sorted.forEachIndexed { idx, pt ->
                    val x = pt.timeFraction * size.width
                    val y = size.height * (1f - (pt.gain.coerceIn(0f, 1.5f) / 1.5f))
                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, palette.accentPrimary, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            }
            sorted.forEach { pt ->
                val x = pt.timeFraction * size.width
                val y = size.height * (1f - (pt.gain.coerceIn(0f, 1.5f) / 1.5f))
                drawCircle(palette.accentPrimary, 6.dp.toPx(), Offset(x, y))
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                ToolSelectableChip("Flat 100%", false, {
                    points = listOf(AudioEnvelopePoint(0f, 1f), AudioEnvelopePoint(1f, 1f))
                })
            }
            item {
                ToolSelectableChip("Fade In", false, {
                    points = listOf(AudioEnvelopePoint(0f, 0f), AudioEnvelopePoint(0.28f, 1f), AudioEnvelopePoint(1f, 1f))
                })
            }
            item {
                ToolSelectableChip("Fade Out", false, {
                    points = listOf(AudioEnvelopePoint(0f, 1f), AudioEnvelopePoint(0.72f, 1f), AudioEnvelopePoint(1f, 0f))
                })
            }
            item {
                ToolSelectableChip("Fade Both", false, {
                    points = listOf(
                        AudioEnvelopePoint(0f, 0f),
                        AudioEnvelopePoint(0.18f, 1f),
                        AudioEnvelopePoint(0.82f, 1f),
                        AudioEnvelopePoint(1f, 0f)
                    )
                })
            }
            item {
                ToolSelectableChip("Mid Dip", false, {
                    points = listOf(
                        AudioEnvelopePoint(0f, 1f),
                        AudioEnvelopePoint(0.35f, 0.35f),
                        AudioEnvelopePoint(0.65f, 0.35f),
                        AudioEnvelopePoint(1f, 1f)
                    )
                })
            }
        }

        Button(
            onClick = {
                onApply(cfg.copy(volumeEnvelope = points.sortedBy { it.timeFraction }))
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("envelope_apply_button")
        ) {
            Text("Save Volume Envelope (${points.size} pts)", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 18. BEAT VISUALIZER ──────────────────────────

@Composable
fun BeatVisualizerDialog(
    initialConfig: BeatVisualizerConfig?,
    audioClips: List<ClipItem>,
    onApply: (BeatVisualizerConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val startCfg = initialConfig ?: BeatVisualizerConfig()
    var style by remember { mutableStateOf(startCfg.style) }
    var primaryHex by remember { mutableStateOf(startCfg.primaryColorHex) }
    var secondaryHex by remember { mutableStateOf(startCfg.secondaryColorHex) }
    var barCount by remember { mutableFloatStateOf(startCfg.barCount.toFloat()) }
    var sensitivity by remember { mutableFloatStateOf(startCfg.sensitivity) }
    var sourceId by remember { mutableStateOf(startCfg.sourceAudioClipId ?: audioClips.firstOrNull()?.id) }

    val colorChoices = listOf(0xFF00E5FFL, 0xFFFF2E93L, 0xFF7C4DFFL, 0xFF00E676L, 0xFFFFB300L, 0xFFFFFFFFL)

    FocusedToolDialogShell(
        title = "Beat Visualizer",
        subtitle = "Generate audio-reactive visual animations synced to music",
        icon = Icons.Default.GraphicEq,
        testTag = "beat_visualizer_dialog",
        onDismiss = onDismiss
    ) {
        Text("Visualizer Style", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(BeatVisualizerStyle.entries, key = { it.name }) { s ->
                ToolSelectableChip(s.label, s == style, { style = s }, testTag = "beat_style_${s.name.lowercase()}")
            }
        }
        Text("Primary Color", color = palette.textSecondary, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            colorChoices.forEach { hex ->
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(if (primaryHex == hex) 2.5.dp else 1.dp, if (primaryHex == hex) palette.textPrimary else palette.border, CircleShape)
                        .clickable { primaryHex = hex }
                )
            }
        }
        Text("Secondary Color", color = palette.textSecondary, fontSize = 11.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            colorChoices.forEach { hex ->
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(if (secondaryHex == hex) 2.5.dp else 1.dp, if (secondaryHex == hex) palette.textPrimary else palette.border, CircleShape)
                        .clickable { secondaryHex = hex }
                )
            }
        }
        ToolSliderRow("Bar Count", barCount, 8f..64f, "${barCount.toInt()}", "beat_bars_slider") { barCount = it }
        ToolSliderRow("Sensitivity", sensitivity, 0.2f..1.5f, "${(sensitivity * 100).toInt()}%", "beat_sens_slider") { sensitivity = it }

        if (audioClips.isNotEmpty()) {
            Text("Sync Source Audio", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(audioClips, key = { it.id }) { a ->
                    ToolSelectableChip(a.title.take(18), a.id == sourceId, { sourceId = a.id })
                }
            }
        }

        Button(
            onClick = {
                onApply(
                    startCfg.copy(
                        style = style,
                        primaryColorHex = primaryHex,
                        secondaryColorHex = secondaryHex,
                        barCount = barCount.toInt(),
                        sensitivity = sensitivity,
                        sourceAudioClipId = sourceId
                    )
                )
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("beat_apply_button")
        ) {
            Text(if (initialConfig == null) "Add Beat Visualizer Layer" else "Update Visualizer", fontWeight = FontWeight.Bold)
        }
    }
}
