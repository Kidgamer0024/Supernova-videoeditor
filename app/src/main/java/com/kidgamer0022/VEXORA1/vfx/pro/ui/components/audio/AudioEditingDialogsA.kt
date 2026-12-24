package com.kidgamer0022.VEXORA1.vfx.pro.ui.components.audio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.VolumeDown
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidgamer0022.VEXORA1.vfx.pro.model.AudioProcessingConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.FocusedToolDialogShell
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSelectableChip
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSliderRow
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSwitchRow
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import java.util.Locale

// ────────────────────────── 11. AUDIO EQUALIZER ──────────────────────────

@Composable
fun AudioEqualizerDialog(
    clip: ClipItem,
    onApply: (AudioProcessingConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val cfg = clip.audioProcessing
    var lowDb by remember(clip.id) { mutableFloatStateOf(cfg.eqLowDb) }
    var midDb by remember(clip.id) { mutableFloatStateOf(cfg.eqMidDb) }
    var highDb by remember(clip.id) { mutableFloatStateOf(cfg.eqHighDb) }

    val presets = listOf(
        Triple("Flat", 0f to 0f, 0f),
        Triple("Bass Boost", 6f to 0.5f, -1f),
        Triple("Vocal Crisp", -2f to 3.5f, 4f),
        Triple("Podcast", -3f to 4f, 2f),
        Triple("Cinema", 4.5f to -1f, 3.5f)
    )

    FocusedToolDialogShell(
        title = "Audio Equalizer",
        subtitle = clip.title,
        icon = Icons.Default.Equalizer,
        testTag = "audio_eq_dialog",
        onDismiss = onDismiss
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(palette.cardBg)
                .border(1.dp, palette.border, RoundedCornerShape(10.dp))
        ) {
            val midY = size.height * 0.5f
            drawLine(palette.divider, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 1.dp.toPx())
            fun dbToY(db: Float) = (midY - (db / 14f) * (size.height * 0.4f)).coerceIn(8f, size.height - 8f)
            val yL = dbToY(lowDb)
            val yM = dbToY(midDb)
            val yH = dbToY(highDb)
            val path = Path().apply {
                moveTo(0f, yL)
                cubicTo(size.width * 0.25f, yL, size.width * 0.35f, yM, size.width * 0.5f, yM)
                cubicTo(size.width * 0.65f, yM, size.width * 0.75f, yH, size.width, yH)
            }
            drawPath(path, palette.accentPrimary, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(palette.accentPrimary, 5.dp.toPx(), Offset(size.width * 0.14f, yL))
            drawCircle(palette.accentPrimary, 5.dp.toPx(), Offset(size.width * 0.5f, yM))
            drawCircle(palette.accentPrimary, 5.dp.toPx(), Offset(size.width * 0.86f, yH))
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(presets) { (name, lm, h) ->
                ToolSelectableChip(
                    label = name,
                    selected = lowDb == lm.first && midDb == lm.second && highDb == h,
                    onClick = {
                        lowDb = lm.first; midDb = lm.second; highDb = h
                    }
                )
            }
        }

        ToolSliderRow("Bass (130Hz)", lowDb, -12f..12f, String.format(Locale.US, "%+.1fdB", lowDb), "eq_low_slider") { lowDb = it }
        ToolSliderRow("Mids (1kHz)", midDb, -12f..12f, String.format(Locale.US, "%+.1fdB", midDb), "eq_mid_slider") { midDb = it }
        ToolSliderRow("Treble (5.5k)", highDb, -12f..12f, String.format(Locale.US, "%+.1fdB", highDb), "eq_high_slider") { highDb = it }

        Button(
            onClick = {
                onApply(cfg.copy(eqLowDb = lowDb, eqMidDb = midDb, eqHighDb = highDb))
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("eq_apply_button")
        ) {
            Text("Apply EQ", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 12. AUDIO DUCKING ──────────────────────────

@Composable
fun AudioDuckingDialog(
    clip: ClipItem,
    voiceTriggerCount: Int,
    onApply: (AudioProcessingConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val cfg = clip.audioProcessing
    var duckingEnabled by remember(clip.id) { mutableStateOf(cfg.duckingEnabled) }
    var reductionDb by remember(clip.id) { mutableFloatStateOf(cfg.duckingReductionDb) }
    var isSpeechTrigger by remember(clip.id) { mutableStateOf(cfg.isSpeechTrigger) }

    FocusedToolDialogShell(
        title = "Audio Ducking",
        subtitle = clip.title,
        icon = Icons.Default.VolumeDown,
        testTag = "audio_ducking_dialog",
        onDismiss = onDismiss
    ) {
        ToolSwitchRow(
            label = "Auto-Duck This Music Track",
            description = "Automatically lowers volume whenever a voiceover or speech clip overlaps",
            checked = duckingEnabled,
            testTag = "duck_enable_switch",
            onCheckedChange = { duckingEnabled = it }
        )
        ToolSliderRow(
            label = "Duck Depth",
            value = reductionDb,
            range = -24f..-2f,
            display = String.format(Locale.US, "%.0fdB", reductionDb),
            testTag = "duck_depth_slider"
        ) { reductionDb = it }
        ToolSwitchRow(
            label = "Mark Clip as Voiceover Trigger",
            description = "Tells other music tracks to duck automatically while this clip plays",
            checked = isSpeechTrigger,
            testTag = "duck_trigger_switch",
            onCheckedChange = { isSpeechTrigger = it }
        )
        Surface(
            color = palette.cardBg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Detected $voiceTriggerCount active voiceover / speech trigger clip(s) on this timeline.",
                color = palette.textSecondary,
                fontSize = 11.sp,
                modifier = Modifier.padding(10.dp)
            )
        }
        Button(
            onClick = {
                onApply(
                    cfg.copy(
                        duckingEnabled = duckingEnabled,
                        duckingReductionDb = reductionDb,
                        isSpeechTrigger = isSpeechTrigger
                    )
                )
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("duck_apply_button")
        ) {
            Text("Save Ducking Settings", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 13. REVERB & ECHO CONTROLS ──────────────────────────

@Composable
fun AudioReverbEchoDialog(
    clip: ClipItem,
    onApply: (AudioProcessingConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val cfg = clip.audioProcessing
    var reverbMix by remember(clip.id) { mutableFloatStateOf(cfg.reverbMix) }
    var roomSize by remember(clip.id) { mutableFloatStateOf(cfg.reverbRoomSize) }
    var echoDelay by remember(clip.id) { mutableFloatStateOf(cfg.echoDelayMs.toFloat()) }
    var echoFeedback by remember(clip.id) { mutableFloatStateOf(cfg.echoFeedback) }

    val roomPresets = listOf("Dry" to 0f, "Booth" to 0.25f, "Studio" to 0.5f, "Hall" to 0.8f, "Cathedral" to 1.0f)

    FocusedToolDialogShell(
        title = "Reverb & Echo",
        subtitle = clip.title,
        icon = Icons.Default.SurroundSound,
        testTag = "audio_reverb_dialog",
        onDismiss = onDismiss
    ) {
        Text("Space Presets", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(roomPresets) { (label, sz) ->
                ToolSelectableChip(
                    label = label,
                    selected = if (sz == 0f) reverbMix == 0f else kotlin.math.abs(roomSize - sz) < 0.05f && reverbMix > 0f,
                    onClick = {
                        if (sz == 0f) reverbMix = 0f else {
                            roomSize = sz
                            if (reverbMix < 0.15f) reverbMix = 0.35f
                        }
                    }
                )
            }
        }
        ToolSliderRow("Reverb Mix", reverbMix, 0f..1f, "${(reverbMix * 100).toInt()}%", "reverb_mix_slider") { reverbMix = it }
        ToolSliderRow("Room Size", roomSize, 0.1f..1f, "${(roomSize * 100).toInt()}%", "reverb_room_slider") { roomSize = it }
        ToolSliderRow("Echo Delay", echoDelay, 0f..800f, "${echoDelay.toInt()}ms", "echo_delay_slider") { echoDelay = it }
        ToolSliderRow("Echo Feedback", echoFeedback, 0f..0.85f, "${(echoFeedback * 100).toInt()}%", "echo_feedback_slider") { echoFeedback = it }

        Button(
            onClick = {
                onApply(
                    cfg.copy(
                        reverbMix = reverbMix,
                        reverbRoomSize = roomSize,
                        echoDelayMs = echoDelay.toLong(),
                        echoFeedback = echoFeedback
                    )
                )
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("reverb_apply_button")
        ) {
            Text("Apply Spatial FX", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 14. AUDIO PANNING ──────────────────────────

@Composable
fun AudioPanningDialog(
    clip: ClipItem,
    onApply: (AudioProcessingConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val cfg = clip.audioProcessing
    var pan by remember(clip.id) { mutableFloatStateOf(cfg.pan) }

    val panLabel = when {
        pan < -0.05f -> "L ${(kotlin.math.abs(pan) * 100).toInt()}%"
        pan > 0.05f -> "R ${(pan * 100).toInt()}%"
        else -> "Center"
    }

    FocusedToolDialogShell(
        title = "Audio Panning",
        subtitle = clip.title,
        icon = Icons.Default.GraphicEq,
        testTag = "audio_pan_dialog",
        onDismiss = onDismiss
    ) {
        Text("Position audio between left and right stereo channels.", color = palette.textSecondary, fontSize = 11.sp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ToolSelectableChip("Hard Left", pan <= -0.95f, { pan = -1f })
            ToolSelectableChip("Center", kotlin.math.abs(pan) < 0.05f, { pan = 0f })
            ToolSelectableChip("Hard Right", pan >= 0.95f, { pan = 1f })
        }
        ToolSliderRow("Stereo Pan", pan, -1f..1f, panLabel, "pan_slider") { pan = it }
        Button(
            onClick = {
                onApply(cfg.copy(pan = pan))
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("pan_apply_button")
        ) {
            Text("Apply Panning", fontWeight = FontWeight.Bold)
        }
    }
}
