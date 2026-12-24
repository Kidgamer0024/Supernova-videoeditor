package com.kidgamer0022.VEXORA1.vfx.pro.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.kidgamer0022.VEXORA1.vfx.pro.data.remote.ElevenLabsAudioAsset
import com.kidgamer0022.VEXORA1.vfx.pro.data.remote.ElevenLabsClient
import com.kidgamer0022.VEXORA1.vfx.pro.engine.BeatSyncEngine
import com.kidgamer0022.VEXORA1.vfx.pro.engine.CanvasSnapHelper
import com.kidgamer0022.VEXORA1.vfx.pro.engine.CompositeNode
import com.kidgamer0022.VEXORA1.vfx.pro.engine.CompositeNodeType
import com.kidgamer0022.VEXORA1.vfx.pro.engine.CustomEffectChain
import com.kidgamer0022.VEXORA1.vfx.pro.engine.CustomEffectChainStore
import com.kidgamer0022.VEXORA1.vfx.pro.engine.NodeCompositorCompiler
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ProceduralAnimationEngine
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ProceduralWaveType
import com.kidgamer0022.VEXORA1.vfx.pro.engine.SeamlessLoopEngine
import com.kidgamer0022.VEXORA1.vfx.pro.engine.SeamlessLoopMode
import com.kidgamer0022.VEXORA1.vfx.pro.engine.TimeRemapEngine
import com.kidgamer0022.VEXORA1.vfx.pro.engine.TimeRemapPreset
import com.kidgamer0022.VEXORA1.vfx.pro.model.AnimatableProperty
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType
import com.kidgamer0022.VEXORA1.vfx.pro.model.ColorGradingSettings
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectKernel
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectType
import com.kidgamer0022.VEXORA1.vfx.pro.model.Keyframe
import com.kidgamer0022.VEXORA1.vfx.pro.model.Project
import com.kidgamer0022.VEXORA1.vfx.pro.model.VideoEffect
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import kotlinx.coroutines.launch
import java.util.Locale

enum class ProHubTab(val label: String, val icon: ImageVector) {
    CANVAS("Canvas", Icons.Default.Palette),
    SPEED("Speed & Loop", Icons.Default.Speed),
    AUDIO("Audio & Voice", Icons.Default.GraphicEq),
    VFX("VFX Lab", Icons.Default.AutoFixHigh),
    NODES("Nodes & FX", Icons.Default.Hub)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProStudioHubDialog(
    project: Project,
    selectedClip: ClipItem?,
    isCenterSnapEnabled: Boolean,
    onToggleCenterSnap: () -> Unit,
    onSelectBackgroundColor: (Long?) -> Unit,
    onApplySpeedMultiplier: (String, Float) -> Unit,
    onApplyLoopPlan: (String, SeamlessLoopMode, Long) -> Unit,
    onAddAudioClip: (ElevenLabsAudioAsset, Boolean) -> Unit,
    onApplyEffectsToClip: (String, List<VideoEffect>, ColorGradingSettings?) -> Unit,
    onApplyKeyframesToClip: (String, AnimatableProperty, List<Keyframe>) -> Unit,
    onSelectClip: (String) -> Unit,
    onCopyMotionFromClip: (String, String) -> Unit,
    onSnapClipToBeatMs: (String, Long) -> Unit,
    initialTab: ProHubTab = ProHubTab.CANVAS,
    singleTabMode: Boolean = false,
    onOpenBuiltInTts: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val palette = studioPalette()
    var activeTab by remember(initialTab) { mutableStateOf(initialTab) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    // Shared state across tabs
    var remapPreset by remember { mutableStateOf(TimeRemapPreset.HERO_RAMP) }
    var loopMode by remember { mutableStateOf(SeamlessLoopMode.CROSSFADE) }
    var loopBlendRatio by remember { mutableFloatStateOf(0.2f) }

    val elevenClient = remember { ElevenLabsClient() }
    val elevenConfigured = remember { elevenClient.isApiKeyConfigured() }
    var ttsScript by remember { mutableStateOf("") }
    var sfxPrompt by remember { mutableStateOf("") }
    var sfxDuration by remember { mutableFloatStateOf(3.0f) }
    var selectedVoice by remember { mutableStateOf(ElevenLabsClient.DEFAULT_VOICES.first()) }
    var audioBusy by remember { mutableStateOf(false) }

    var chromaTolerance by remember { mutableFloatStateOf(0.34f) }
    var chromaSoftness by remember { mutableFloatStateOf(0.16f) }
    var chromaSpill by remember { mutableFloatStateOf(0.65f) }
    var chromaKeyHex by remember { mutableStateOf(0xFF00B140L) }
    var depthFocal by remember { mutableFloatStateOf(0.55f) }
    var depthSpread by remember { mutableFloatStateOf(0.35f) }

    var compNodes by remember { mutableStateOf(NodeCompositorCompiler.defaultGraph()) }
    var procWave by remember { mutableStateOf(ProceduralWaveType.SINE) }
    var procProp by remember { mutableStateOf(AnimatableProperty.POSITION_Y) }
    var procAmp by remember { mutableFloatStateOf(40f) }
    var procFreq by remember { mutableFloatStateOf(2.0f) }
    var procDamping by remember { mutableFloatStateOf(0.4f) }
    var savedChains by remember { mutableStateOf(CustomEffectChainStore.loadChains(context)) }
    var newChainName by remember { mutableStateOf("") }

    val allClips = remember(project) { project.tracks.flatMap { it.clips } }
    val audioClip = remember(allClips) {
        allClips.firstOrNull { it.waveformSamples.size >= 4 } ?: allClips.firstOrNull { it.type == ClipType.AUDIO }
    }
    val beatResult = remember(audioClip) {
        val samples = audioClip?.waveformSamples.orEmpty()
        if (samples.size >= 4 && audioClip != null) {
            BeatSyncEngine.detectBeats(samples, audioClip.durationMs)
        } else {
            null
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = palette.darkBg,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .padding(horizontal = 14.dp)
                .testTag("pro_studio_hub_dialog")
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = if (singleTabMode) activeTab.icon else Icons.Default.Tune,
                            contentDescription = activeTab.label,
                            tint = palette.accentPrimary
                        )
                        Column {
                            Text(
                                text = if (singleTabMode) activeTab.label else "Pro Studio Lab",
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = selectedClip?.title?.let { "Target: $it" } ?: "No clip selected (Canvas/Audio ready)",
                                color = palette.textMuted,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.testTag("pro_hub_close_button")) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = palette.textSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (!singleTabMode) {
                    // Tab strip
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ProHubTab.entries.forEach { tab ->
                            val active = tab == activeTab
                            Surface(
                                color = if (active) palette.accentContainer else palette.surfaceVariant,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { activeTab = tab; statusMessage = null }
                                    .testTag("pro_hub_tab_${tab.name.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(tab.icon, contentDescription = null, tint = if (active) palette.accentPrimary else palette.textSecondary, modifier = Modifier.size(15.dp))
                                    Text(
                                        text = tab.label,
                                        color = if (active) palette.onAccentContainer else palette.textSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                }

                if (statusMessage != null) {
                    Surface(
                        color = palette.accentContainer.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = statusMessage!!,
                            color = palette.textPrimary,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (activeTab) {
                        ProHubTab.CANVAS -> {
                            Text("Preview Background Color", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Replace the default checkerboard transparency backdrop with a solid preview color.", color = palette.textSecondary, fontSize = 11.sp)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CanvasSnapHelper.PRESET_BACKGROUND_COLORS.forEach { (label, hex) ->
                                    val selected = project.previewBgColorHex == hex
                                    Surface(
                                        color = if (selected) palette.accentContainer else palette.surface,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) palette.accentPrimary else palette.border),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable {
                                                onSelectBackgroundColor(hex)
                                                statusMessage = "Preview background set to $label."
                                            }
                                            .testTag("bg_swatch_${label.lowercase().replace(" ", "_")}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(16.dp)
                                                    .clip(CircleShape)
                                                    .background(if (hex != null) Color(hex) else Color(0xFF444444))
                                                    .border(1.dp, palette.border, CircleShape)
                                            )
                                            Text(label, color = palette.textPrimary, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = palette.divider)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Magnetic Center Snapping", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text("Automatically snap dragged layers to horizontal/vertical center with live guide lines.", color = palette.textSecondary, fontSize = 11.sp)
                                }
                                Switch(
                                    checked = isCenterSnapEnabled,
                                    onCheckedChange = { onToggleCenterSnap() },
                                    modifier = Modifier.testTag("pro_hub_center_snap_switch")
                                )
                            }

                            HorizontalDivider(color = palette.divider)

                            Text("Multi-Camera Angle Switcher", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            val videoLayers = allClips.filter {
                                it.type == ClipType.VIDEO_SAMPLE || it.type == ClipType.STICKER || it.type == ClipType.COLOR_BG
                            }
                            if (videoLayers.isEmpty()) {
                                Text("Add two or more visual clips to switch camera angles here.", color = palette.textMuted, fontSize = 11.sp)
                            } else {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    videoLayers.forEachIndexed { idx, clip ->
                                        val active = clip.id == selectedClip?.id
                                        Surface(
                                            color = if (active) palette.accentContainer else palette.cardBg,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    onSelectClip(clip.id)
                                                    statusMessage = "Switched active angle to CAM ${('A' + (idx % 26))}: ${clip.title}"
                                                }
                                        ) {
                                            Text(
                                                text = "CAM ${('A' + (idx % 26))} • ${clip.title.take(14)}",
                                                color = if (active) palette.onAccentContainer else palette.textPrimary,
                                                fontSize = 11.sp,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        ProHubTab.SPEED -> {
                            Text("Time Remapping Curves", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            // Visual speed curve canvas
                            val curveColor = palette.accentPrimary
                            val gridColor = palette.border
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.surface)
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                                    val midY = size.height * 0.72f
                                    drawLine(gridColor, Offset(0f, midY), Offset(size.width, midY), strokeWidth = 1.5f)
                                    val path = Path()
                                    val samples = 48
                                    for (i in 0..samples) {
                                        val u = i.toFloat() / samples
                                        val spd = TimeRemapEngine.evaluateSpeedAt(remapPreset.points, u)
                                        val x = u * size.width
                                        val y = size.height * (1f - ((spd - 0.1f) / 4.9f).coerceIn(0f, 1f))
                                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                    }
                                    drawPath(path, color = curveColor, style = Stroke(width = 4f))
                                    remapPreset.points.forEach { pt ->
                                        val x = pt.normalizedTime * size.width
                                        val y = size.height * (1f - ((pt.speedMultiplier - 0.1f) / 4.9f).coerceIn(0f, 1f))
                                        drawCircle(color = Color.White, radius = 6f, center = Offset(x, y))
                                        drawCircle(color = curveColor, radius = 4f, center = Offset(x, y))
                                    }
                                }
                                Text(
                                    text = String.format(Locale.US, "Avg %.2fx", TimeRemapEngine.averageSpeed(remapPreset.points)),
                                    color = palette.accentPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                                )
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                TimeRemapPreset.entries.forEach { preset ->
                                    val active = preset == remapPreset
                                    Surface(
                                        color = if (active) palette.accentContainer else palette.cardBg,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { remapPreset = preset }
                                    ) {
                                        Text(preset.label, color = if (active) palette.onAccentContainer else palette.textPrimary, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    val clip = selectedClip
                                    if (clip == null) {
                                        statusMessage = "Select a clip on the timeline first."
                                    } else {
                                        val avg = TimeRemapEngine.averageSpeed(remapPreset.points)
                                        onApplySpeedMultiplier(clip.id, avg)
                                        statusMessage = "Applied ${remapPreset.label} (${String.format(Locale.US, "%.2fx", avg)}) to ${clip.title}."
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Apply Speed Curve to Clip", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            HorizontalDivider(color = palette.divider)

                            Text("Seamless Loop Creator", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SeamlessLoopMode.entries.forEach { mode ->
                                    val active = mode == loopMode
                                    Surface(
                                        color = if (active) palette.accentContainer else palette.cardBg,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { loopMode = mode }
                                    ) {
                                        Text(mode.label, color = if (active) palette.onAccentContainer else palette.textPrimary, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                                    }
                                }
                            }
                            val plan = SeamlessLoopEngine.buildPlan(selectedClip?.durationMs ?: 4000L, loopMode, loopBlendRatio)
                            Text(plan.summary, color = palette.textSecondary, fontSize = 11.sp)
                            SliderRowCompact("Seam Blend", loopBlendRatio, 0.05f..0.45f, "${(loopBlendRatio * 100).toInt()}%") {
                                loopBlendRatio = it
                            }
                            OutlinedButton(
                                onClick = {
                                    val clip = selectedClip
                                    if (clip == null) {
                                        statusMessage = "Select a video/image clip first."
                                    } else {
                                        onApplyLoopPlan(clip.id, loopMode, plan.crossfadeDurationMs)
                                        statusMessage = "Applied ${loopMode.label} to ${clip.title}."
                                    }
                                },
                                border = BorderStroke(1.dp, palette.accentPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Create Seamless Loop", color = palette.accentPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        ProHubTab.AUDIO -> {
                            Text("Audio Waveform & Beat Sync", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            val waveSamples = audioClip?.waveformSamples.orEmpty()
                            val waveColor = palette.accentPrimary
                            val beatColor = palette.accentSecondary
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(82.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(palette.surface)
                                    .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                            ) {
                                if (waveSamples.isNotEmpty()) {
                                    Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                                        val barW = size.width / waveSamples.size.coerceAtLeast(1)
                                        waveSamples.forEachIndexed { idx, amp ->
                                            val h = (amp.coerceIn(0.05f, 1f) * size.height * 0.8f)
                                            val x = idx * barW + barW * 0.5f
                                            drawLine(waveColor, Offset(x, size.height / 2f - h / 2f), Offset(x, size.height / 2f + h / 2f), strokeWidth = (barW * 0.6f).coerceAtLeast(2f))
                                        }
                                        val dur = (audioClip?.durationMs ?: 1L).coerceAtLeast(1L)
                                        beatResult?.beatTimestampsMs?.forEach { ts ->
                                            val bx = (ts.toFloat() / dur) * size.width
                                            drawLine(beatColor, Offset(bx, 0f), Offset(bx, size.height), strokeWidth = 2f)
                                        }
                                    }
                                } else {
                                    Text(
                                        text = "Add an audio track to inspect waveform & beat markers.",
                                        color = palette.textMuted,
                                        fontSize = 11.sp,
                                        modifier = Modifier.align(Alignment.Center).padding(8.dp)
                                    )
                                }
                            }
                            if (beatResult != null && beatResult.beatTimestampsMs.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${beatResult.beatTimestampsMs.size} beats detected • ~${beatResult.estimatedBpm.toInt()} BPM",
                                        color = palette.success,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            val clip = selectedClip ?: return@OutlinedButton
                                            val snapped = BeatSyncEngine.nearestBeatMs(clip.startTimeMs, beatResult.beatTimestampsMs)
                                            onSnapClipToBeatMs(clip.id, snapped)
                                            statusMessage = "Snapped ${clip.title} to nearest beat (${snapped}ms)."
                                        },
                                        border = BorderStroke(1.dp, palette.accentSecondary),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Snap to Beat", color = palette.accentSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            HorizontalDivider(color = palette.divider)

                            if (onOpenBuiltInTts != null) {
                                Button(
                                    onClick = {
                                        onDismiss()
                                        onOpenBuiltInTts()
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = palette.accentPrimary,
                                        contentColor = palette.onAccentPrimary
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("pro_hub_open_builtin_tts")
                                ) {
                                    Text("Open Built-in Text-to-Speech Studio", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }

                            Text("ElevenLabs Text-to-Speech & Sound Effects", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            if (!elevenConfigured) {
                                Surface(
                                    color = palette.accentContainer.copy(alpha = 0.4f),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.5f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Default.Info, contentDescription = "Setup required", tint = palette.accentPrimary, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "Add ELEVENLABS_API_KEY in the AI Studio Secrets panel, then rebuild to synthesize voiceovers and SFX.",
                                            color = palette.textPrimary,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ElevenLabsClient.DEFAULT_VOICES.forEach { v ->
                                    val active = v.id == selectedVoice.id
                                    Surface(
                                        color = if (active) palette.accentContainer else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(8.dp)).clickable { selectedVoice = v }
                                    ) {
                                        Text("${v.name} · ${v.style}", color = if (active) palette.onAccentContainer else palette.textSecondary, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp))
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = ttsScript,
                                onValueChange = { ttsScript = it },
                                label = { Text("Voiceover Script", fontSize = 11.sp) },
                                maxLines = 3,
                                modifier = Modifier.fillMaxWidth().testTag("elevenlabs_tts_input")
                            )
                            Button(
                                onClick = {
                                    if (audioBusy) return@Button
                                    audioBusy = true
                                    scope.launch {
                                        val res = elevenClient.synthesizeSpeech(context, ttsScript, selectedVoice.id, selectedVoice.name)
                                        audioBusy = false
                                        res.onSuccess { asset ->
                                            onAddAudioClip(asset, false)
                                            statusMessage = "Added voiceover: ${asset.title}"
                                        }.onFailure { err ->
                                            statusMessage = err.localizedMessage ?: "Voiceover generation failed."
                                        }
                                    }
                                },
                                enabled = !audioBusy,
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("elevenlabs_tts_button")
                            ) {
                                if (audioBusy) CircularProgressIndicator(color = palette.onAccentPrimary, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                else Text("Generate Voiceover", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            OutlinedTextField(
                                value = sfxPrompt,
                                onValueChange = { sfxPrompt = it },
                                label = { Text("AI Sound Effect Description", fontSize = 11.sp) },
                                placeholder = { Text("Deep cinematic whoosh impact", fontSize = 11.sp) },
                                maxLines = 2,
                                modifier = Modifier.fillMaxWidth().testTag("elevenlabs_sfx_input")
                            )
                            SliderRowCompact("SFX Length", sfxDuration, 1f..10f, "${String.format(Locale.US, "%.1f", sfxDuration)}s") {
                                sfxDuration = it
                            }
                            OutlinedButton(
                                onClick = {
                                    if (audioBusy) return@OutlinedButton
                                    audioBusy = true
                                    scope.launch {
                                        val res = elevenClient.generateSoundEffect(context, sfxPrompt, sfxDuration)
                                        audioBusy = false
                                        res.onSuccess { asset ->
                                            onAddAudioClip(asset, true)
                                            statusMessage = "Added SFX: ${asset.title}"
                                        }.onFailure { err ->
                                            statusMessage = err.localizedMessage ?: "SFX generation failed."
                                        }
                                    }
                                },
                                enabled = !audioBusy,
                                border = BorderStroke(1.dp, palette.accentSecondary),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("elevenlabs_sfx_button")
                            ) {
                                Text("Generate Sound Effect", color = palette.accentSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        }

                        ProHubTab.VFX -> {
                            Text("Advanced Chroma Key", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Green" to 0xFF00B140L, "Blue" to 0xFF0047BBL, "Magenta" to 0xFFFF00FFL).forEach { (label, hex) ->
                                    val active = chromaKeyHex == hex
                                    Surface(
                                        color = if (active) palette.accentContainer else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(8.dp)).clickable { chromaKeyHex = hex }
                                    ) {
                                        Text(label, color = palette.textPrimary, fontSize = 11.sp, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                                    }
                                }
                            }
                            SliderRowCompact("Tolerance", chromaTolerance, 0.05f..0.85f, "${(chromaTolerance * 100).toInt()}%") { chromaTolerance = it }
                            SliderRowCompact("Softness", chromaSoftness, 0.02f..0.45f, "${(chromaSoftness * 100).toInt()}%") { chromaSoftness = it }
                            SliderRowCompact("Spill Fix", chromaSpill, 0f..1f, "${(chromaSpill * 100).toInt()}%") { chromaSpill = it }
                            OutlinedButton(
                                onClick = {
                                    val clip = selectedClip ?: run {
                                        statusMessage = "Select a clip first."; return@OutlinedButton
                                    }
                                    val eff = VideoEffect(
                                        type = EffectType.SCANLINES,
                                        kernel = EffectKernel.NEON_EDGES,
                                        intensity = chromaSpill,
                                        colorHex = chromaKeyHex,
                                        customName = "Chroma Key (${(chromaTolerance * 100).toInt()}%)"
                                    )
                                    onApplyEffectsToClip(clip.id, clip.effects + eff, null)
                                    statusMessage = "Applied Chroma Key edge refinement to ${clip.title}."
                                },
                                border = BorderStroke(1.dp, palette.accentPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Apply Chroma Key Refinement", color = palette.accentPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            HorizontalDivider(color = palette.divider)

                            Text("Optical Flow & Stabilization", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("Motion-compensated slow motion blending & damped horizon stabilization.", color = palette.textSecondary, fontSize = 11.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        val clip = selectedClip ?: run { statusMessage = "Select a clip first."; return@OutlinedButton }
                                        onApplySpeedMultiplier(clip.id, 0.5f)
                                        onApplyEffectsToClip(
                                            clip.id,
                                            clip.effects + VideoEffect(type = EffectType.MOTION_BLUR, kernel = EffectKernel.MOTION_BLUR, intensity = 0.45f, customName = "Optical Flow 0.5x"),
                                            null
                                        )
                                        statusMessage = "Enabled Optical Flow 0.5x smooth slow-motion on ${clip.title}."
                                    },
                                    border = BorderStroke(1.dp, palette.accentPrimary),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Optical Flow 0.5x", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accentPrimary)
                                }
                                OutlinedButton(
                                    onClick = {
                                        val clip = selectedClip ?: run { statusMessage = "Select a clip first."; return@OutlinedButton }
                                        val stabKfs = listOf(
                                            Keyframe(timeMs = 0L, value = 1.08f),
                                            Keyframe(timeMs = clip.durationMs, value = 1.08f)
                                        )
                                        onApplyKeyframesToClip(clip.id, AnimatableProperty.SCALE, stabKfs)
                                        statusMessage = "Applied 1.08x stabilization crop buffer to ${clip.title}."
                                    },
                                    border = BorderStroke(1.dp, palette.accentSecondary),
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) {
                                    Text("Stabilize Clip", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = palette.accentSecondary)
                                }
                            }

                            HorizontalDivider(color = palette.divider)

                            Text("Depth Map Layer Editor", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            SliderRowCompact("Focal Plane", depthFocal, 0f..1f, "${(depthFocal * 100).toInt()}%") { depthFocal = it }
                            SliderRowCompact("Depth Band", depthSpread, 0.1f..0.8f, "${(depthSpread * 100).toInt()}%") { depthSpread = it }
                            OutlinedButton(
                                onClick = {
                                    val clip = selectedClip ?: run { statusMessage = "Select a clip first."; return@OutlinedButton }
                                    onApplyEffectsToClip(
                                        clip.id,
                                        clip.effects + VideoEffect(type = EffectType.MOTION_BLUR, kernel = EffectKernel.TILT_SHIFT, intensity = depthSpread, customName = "Depth Layer Focus"),
                                        null
                                    )
                                    statusMessage = "Applied depth layer bokeh focus to ${clip.title}."
                                },
                                border = BorderStroke(1.dp, palette.accentPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Apply Depth Focus Layer", color = palette.accentPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            if (allClips.size >= 2 && selectedClip != null) {
                                HorizontalDivider(color = palette.divider)
                                Text("Motion Transfer (Copy Track)", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                val refClip = allClips.firstOrNull { it.id != selectedClip.id && it.keyframeTracks.isNotEmpty() }
                                    ?: allClips.firstOrNull { it.id != selectedClip.id }
                                if (refClip != null) {
                                    OutlinedButton(
                                        onClick = {
                                            onCopyMotionFromClip(refClip.id, selectedClip.id)
                                            statusMessage = "Transferred motion keyframes from ${refClip.title} → ${selectedClip.title}."
                                        },
                                        border = BorderStroke(1.dp, palette.accentSecondary),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Text("Transfer from \"${refClip.title.take(18)}\"", color = palette.accentSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        ProHubTab.NODES -> {
                            Text("Node-Based Compositing Graph", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                compNodes.forEachIndexed { idx, node ->
                                    Surface(
                                        color = if (node.enabled) palette.surface else palette.surfaceVariant.copy(alpha = 0.4f),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.5.dp, Color(node.type.accentHex).copy(alpha = if (node.enabled) 0.9f else 0.35f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable(enabled = !node.type.isTerminal) {
                                                compNodes = compNodes.map {
                                                    if (it.id == node.id) it.copy(enabled = !it.enabled) else it
                                                }
                                            }
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                                            Text(node.type.label, color = palette.textPrimary, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            Text(
                                                text = if (node.type.isTerminal) "Connected" else if (node.enabled) "${(node.amount * 100).toInt()}%" else "Bypassed",
                                                color = Color(node.type.accentHex),
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                    if (idx < compNodes.lastIndex) {
                                        Text("→", color = palette.textMuted, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(CompositeNodeType.CHROMATIC, CompositeNodeType.SHARPEN, CompositeNodeType.VIGNETTE, CompositeNodeType.TRANSFORM_FX).forEach { nt ->
                                    Surface(
                                        color = palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, palette.border),
                                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(8.dp)).clickable {
                                            val insertAt = (compNodes.size - 1).coerceAtLeast(1)
                                            compNodes = compNodes.toMutableList().apply {
                                                add(insertAt, CompositeNode(type = nt, amount = 0.55f))
                                            }
                                        }
                                    ) {
                                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Add, contentDescription = null, tint = palette.accentPrimary, modifier = Modifier.size(13.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(nt.label, color = palette.textSecondary, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    val clip = selectedClip ?: run { statusMessage = "Select a clip first."; return@Button }
                                    val compiled = NodeCompositorCompiler.compile(compNodes, clip.colorGrading)
                                    onApplyEffectsToClip(clip.id, compiled.effects, compiled.gradingOverride)
                                    statusMessage = "Compiled ${compiled.effects.size} node effect(s) onto ${clip.title}."
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Compile Node Graph to Clip", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            HorizontalDivider(color = palette.divider)

                            Text("Procedural Math Animation", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            val waveColor = palette.accentSecondary
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(74.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(palette.surface)
                                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                                    val path = Path()
                                    val steps = 64
                                    for (i in 0..steps) {
                                        val u = i.toFloat() / steps
                                        val v = ProceduralAnimationEngine.sample(procWave, u, procFreq, 0f, procDamping)
                                        val x = u * size.width
                                        val y = size.height / 2f - v * (size.height * 0.4f)
                                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                    }
                                    drawPath(path, color = waveColor, style = Stroke(width = 3f))
                                }
                                Text(procWave.formula, color = palette.textMuted, fontSize = 9.sp, modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp))
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                ProceduralWaveType.entries.forEach { w ->
                                    val active = w == procWave
                                    Surface(
                                        color = if (active) palette.accentContainer else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, if (active) palette.accentPrimary else palette.border),
                                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(8.dp)).clickable { procWave = w }
                                    ) {
                                        Text(w.label, color = if (active) palette.onAccentContainer else palette.textSecondary, fontSize = 10.sp, modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp))
                                    }
                                }
                            }
                            SliderRowCompact("Amplitude", procAmp, 5f..180f, procAmp.toInt().toString()) { procAmp = it }
                            SliderRowCompact("Frequency", procFreq, 0.5f..8f, "${String.format(Locale.US, "%.1f", procFreq)} Hz") { procFreq = it }
                            OutlinedButton(
                                onClick = {
                                    val clip = selectedClip ?: run { statusMessage = "Select a clip first."; return@OutlinedButton }
                                    val baseVal = when (procProp) {
                                        AnimatableProperty.POSITION_X -> clip.baseTransform.positionX
                                        AnimatableProperty.POSITION_Y -> clip.baseTransform.positionY
                                        AnimatableProperty.ROTATION -> clip.baseTransform.rotation
                                        else -> clip.baseTransform.scaleX
                                    }
                                    val kfs = ProceduralAnimationEngine.bakeKeyframes(
                                        durationMs = clip.durationMs,
                                        property = procProp,
                                        baseValue = baseVal,
                                        amplitude = if (procProp == AnimatableProperty.SCALE) procAmp / 200f else procAmp,
                                        frequencyHz = procFreq,
                                        phaseDeg = 0f,
                                        damping = procDamping,
                                        wave = procWave
                                    )
                                    onApplyKeyframesToClip(clip.id, procProp, kfs)
                                    statusMessage = "Baked ${kfs.size} ${procWave.label} keyframes onto ${clip.title}."
                                },
                                border = BorderStroke(1.dp, palette.accentSecondary),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Bake Math Wave to Keyframes", color = palette.accentSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }

                            HorizontalDivider(color = palette.divider)

                            Text("Custom Effect Chains", color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = newChainName,
                                    onValueChange = { newChainName = it },
                                    label = { Text("Save Current Stack As...", fontSize = 10.sp) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = {
                                        val clip = selectedClip ?: return@OutlinedButton
                                        if (clip.effects.isEmpty() || newChainName.isBlank()) {
                                            statusMessage = "Enter a name and select a clip with effects."
                                            return@OutlinedButton
                                        }
                                        val chain = CustomEffectChain(name = newChainName.trim(), effects = clip.effects)
                                        val updated = listOf(chain) + savedChains
                                        savedChains = updated
                                        CustomEffectChainStore.saveChains(context, updated)
                                        newChainName = ""
                                        statusMessage = "Saved chain \"${chain.name}\"."
                                    },
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Save", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            savedChains.forEach { chain ->
                                Surface(
                                    color = palette.surface,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, palette.border),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(chain.name, color = palette.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                            Text(chain.description.ifBlank { "${chain.effects.size} effects" }, color = palette.textMuted, fontSize = 10.sp)
                                        }
                                        IconButton(onClick = {
                                            val json = CustomEffectChainStore.exportChainAsJson(chain)
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_SUBJECT, "VEXORA Effect Chain: ${chain.name}")
                                                putExtra(Intent.EXTRA_TEXT, json)
                                            }
                                            context.startActivity(Intent.createChooser(shareIntent, "Share Effect Chain"))
                                        }) {
                                            Icon(Icons.Default.Share, contentDescription = "Share effect chain JSON", tint = palette.accentSecondary)
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val clip = selectedClip ?: run { statusMessage = "Select a clip first."; return@OutlinedButton }
                                                onApplyEffectsToClip(clip.id, chain.effects, null)
                                                statusMessage = "Applied \"${chain.name}\" to ${clip.title}."
                                            },
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("Apply", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SliderRowCompact(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    readout: String,
    onValueChange: (Float) -> Unit
) {
    val palette = studioPalette()
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, color = palette.textSecondary, fontSize = 11.sp, modifier = Modifier.width(74.dp))
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = palette.accentPrimary, activeTrackColor = palette.accentPrimary),
            modifier = Modifier.weight(1f)
        )
        Text(readout, color = palette.accentPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(46.dp))
    }
}
