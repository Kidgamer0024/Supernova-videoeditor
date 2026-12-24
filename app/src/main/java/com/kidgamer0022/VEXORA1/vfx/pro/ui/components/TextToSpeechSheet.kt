package com.kidgamer0022.VEXORA1.vfx.pro.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kidgamer0022.VEXORA1.vfx.pro.engine.NativeTextToSpeechEngine
import com.kidgamer0022.VEXORA1.vfx.pro.engine.SynthesizedSpeechResult
import com.kidgamer0022.VEXORA1.vfx.pro.engine.TtsVoiceOption
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

private val TTS_STARTER_PHRASES = listOf(
    "Watch until the very end!",
    "Welcome back to the studio.",
    "Wait for the drop right here!",
    "Three quick tips you need to know."
)

@Composable
fun TextToSpeechSheet(
    ttsEngine: NativeTextToSpeechEngine,
    playheadTimeMs: Long,
    onSynthesizedToTimeline: (SynthesizedSpeechResult) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val palette = studioPalette()
    val scope = rememberCoroutineScope()

    val isPreviewSpeaking by ttsEngine.isSpeakingPreview.collectAsState()

    var scriptText by remember { mutableStateOf("Watch until the very end!") }
    var voices by remember { mutableStateOf<List<TtsVoiceOption>>(emptyList()) }
    var isLoadingVoices by remember { mutableStateOf(true) }
    var selectedVoiceId by remember { mutableStateOf<String?>(null) }
    var pitch by remember { mutableFloatStateOf(1.0f) }
    var speechRate by remember { mutableFloatStateOf(1.0f) }
    var isSynthesizing by remember { mutableStateOf(false) }
    var statusError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        isLoadingVoices = true
        val loaded = ttsEngine.loadVoices(context)
        voices = loaded
        if (selectedVoiceId == null && loaded.isNotEmpty()) {
            selectedVoiceId = loaded.first().id
        }
        if (loaded.isEmpty()) {
            statusError = "Device TTS engine not initialized. Check Android Text-to-Speech settings."
        }
        isLoadingVoices = false
    }

    DisposableEffect(Unit) {
        onDispose {
            ttsEngine.stopPreview()
        }
    }
    Dialog(
        onDismissRequest = {
            ttsEngine.stopPreview()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 640.dp)
                .testTag("tts_studio_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = palette.darkBg,
            border = BorderStroke(1.dp, palette.border)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RecordVoiceOver,
                            contentDescription = "Text to Speech",
                            tint = palette.accentPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Text to Speech Studio",
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Insert at ${playheadTimeMs / 1000f}s · Saves WAV audio to timeline",
                                color = palette.textMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                    IconButton(
                        onClick = {
                            ttsEngine.stopPreview()
                            onDismiss()
                        },
                        modifier = Modifier.testTag("tts_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.textSecondary)
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = scriptText,
                        onValueChange = {
                            if (it.length <= 500) {
                                scriptText = it
                                statusError = null
                            }
                        },
                        label = { Text("Narration Script", fontSize = 12.sp) },
                        placeholder = { Text("Type text to convert into voiceover audio...", fontSize = 12.sp) },
                        minLines = 3,
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accentPrimary,
                            unfocusedBorderColor = palette.border,
                            focusedTextColor = palette.textPrimary,
                            unfocusedTextColor = palette.textPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tts_script_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Quick Prompts",
                            color = palette.textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${scriptText.length}/500",
                            color = palette.textMuted,
                            fontSize = 11.sp
                        )
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(TTS_STARTER_PHRASES) { phrase ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.cardBg,
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        scriptText = phrase
                                        statusError = null
                                    }
                            ) {
                                Text(
                                    text = phrase,
                                    color = palette.textSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }

                    // Voices
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Voice (${voices.size} available)",
                            color = palette.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = palette.surfaceVariant,
                            border = BorderStroke(1.dp, palette.border),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    pitch = 1.0f
                                    speechRate = 1.0f
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reset tuning", tint = palette.accentPrimary, modifier = Modifier.size(14.dp))
                                Text("Reset Tone", color = palette.accentPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    if (isLoadingVoices) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 6.dp)
                        ) {
                            CircularProgressIndicator(
                                color = palette.accentPrimary,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Text("Loading device voices...", color = palette.textMuted, fontSize = 12.sp)
                        }
                    } else if (voices.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(vertical = 2.dp)
                        ) {
                            items(voices, key = { it.id }) { voice ->
                                val isSelected = voice.id == selectedVoiceId
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) palette.accentContainer else palette.cardBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) palette.accentPrimary else palette.border
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { selectedVoiceId = voice.id }
                                        .testTag("tts_voice_${voice.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = voice.label,
                                            color = if (isSelected) palette.onAccentContainer else palette.textPrimary,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${voice.localeTag} · ${voice.qualityLabel}",
                                            color = if (isSelected) palette.onAccentContainer.copy(alpha = 0.8f) else palette.textMuted,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Pitch & Speed Sliders
                    TtsSliderControl(
                        label = "Pitch",
                        valueLabel = "${String.format(Locale.US, "%.2f", pitch)}x",
                        value = pitch,
                        range = 0.5f..1.8f,
                        onValueChange = { pitch = it },
                        testTag = "tts_pitch_slider"
                    )

                    TtsSliderControl(
                        label = "Speed",
                        valueLabel = "${String.format(Locale.US, "%.2f", speechRate)}x",
                        value = speechRate,
                        range = 0.5f..2.0f,
                        onValueChange = { speechRate = it },
                        testTag = "tts_speed_slider"
                    )

                    if (statusError != null) {
                        Surface(
                            color = palette.danger.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.6f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = statusError ?: "",
                                color = palette.danger,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                // Bottom Action Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            if (isPreviewSpeaking) {
                                ttsEngine.stopPreview()
                            } else {
                                statusError = null
                                scope.launch {
                                    val res = ttsEngine.previewSpeech(
                                        context = context,
                                        text = scriptText,
                                        voiceId = selectedVoiceId,
                                        pitch = pitch,
                                        speechRate = speechRate
                                    )
                                    res.onFailure { err ->
                                        statusError = err.localizedMessage ?: "Preview failed."
                                    }
                                }
                            }
                        },
                        enabled = !isSynthesizing && scriptText.isNotBlank(),
                        border = BorderStroke(1.dp, palette.accentSecondary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tts_preview_button")
                    ) {
                        Icon(
                            imageVector = if (isPreviewSpeaking) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = if (isPreviewSpeaking) "Stop preview" else "Preview speech",
                            tint = palette.accentSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isPreviewSpeaking) "Stop" else "Preview",
                            color = palette.accentSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = {
                            if (isSynthesizing) return@Button
                            if (scriptText.isBlank()) {
                                statusError = "Enter text to convert to speech."
                                return@Button
                            }
                            statusError = null
                            isSynthesizing = true
                            scope.launch {
                                val result = ttsEngine.synthesizeToWavFile(
                                    context = context,
                                    text = scriptText,
                                    voiceId = selectedVoiceId,
                                    pitch = pitch,
                                    speechRate = speechRate
                                )
                                isSynthesizing = false
                                result.onSuccess { speech ->
                                    onSynthesizedToTimeline(speech)
                                }.onFailure { err ->
                                    statusError = err.localizedMessage ?: "Failed to generate speech audio."
                                }
                            }
                        },
                        enabled = !isSynthesizing && scriptText.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentPrimary,
                            contentColor = palette.onAccentPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("tts_generate_button")
                    ) {
                        if (isSynthesizing) {
                            CircularProgressIndicator(
                                color = palette.onAccentPrimary,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Generating...", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        } else {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Add speech to timeline",
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add to Timeline", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TtsSliderControl(
    label: String,
    valueLabel: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    val palette = studioPalette()
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = palette.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text(valueLabel, color = palette.accentPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = { onValueChange((it * 20f).roundToInt() / 20f) },
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = palette.accentPrimary,
                activeTrackColor = palette.accentPrimary,
                inactiveTrackColor = palette.border
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag(testTag)
        )
    }
}
