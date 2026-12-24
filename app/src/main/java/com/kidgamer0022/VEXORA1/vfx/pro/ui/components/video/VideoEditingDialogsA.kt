package com.kidgamer0022.VEXORA1.vfx.pro.ui.components.video

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Loop
import androidx.compose.material.icons.filled.VideoCameraBack
import androidx.compose.material.icons.filled.VideoStable
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidgamer0022.VEXORA1.vfx.pro.engine.VideoVfxProEngine
import com.kidgamer0022.VEXORA1.vfx.pro.model.ChromaKeyConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.MultiCamAngle
import com.kidgamer0022.VEXORA1.vfx.pro.model.MultiCamConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.StabilizationConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.StabilizationOffsetPoint
import com.kidgamer0022.VEXORA1.vfx.pro.model.VideoComparisonMode
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.FocusedToolDialogShell
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSelectableChip
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSliderRow
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSwitchRow
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

// ────────────────────────── 1. VIDEO STABILIZATION ──────────────────────────

@Composable
fun StabilizationDialog(
    clip: ClipItem,
    onApply: (StabilizationConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val current = clip.stabilizationConfig ?: StabilizationConfig()

    var enabled by remember(clip.id) { mutableStateOf(current.enabled) }
    var strength by remember(clip.id) { mutableFloatStateOf(current.strength) }
    var cropZoom by remember(clip.id) { mutableFloatStateOf(current.cropZoom) }
    var horizonLock by remember(clip.id) { mutableStateOf(current.horizonLock) }
    var offsets by remember(clip.id) { mutableStateOf(current.offsets) }
    var analyzing by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf(if (current.offsets.isNotEmpty()) "${current.offsets.size} tracked frames ready." else "Analyze footage to smooth handheld camera shake.") }

    FocusedToolDialogShell(
        title = "Video Stabilization",
        subtitle = clip.title,
        icon = Icons.Default.VideoStable,
        testTag = "stabilization_dialog",
        onDismiss = onDismiss
    ) {
        ToolSwitchRow(
            label = "Enable Stabilization",
            description = "Applies smoothed frame offsets and border crop zoom",
            checked = enabled,
            testTag = "stab_enable_switch",
            onCheckedChange = { enabled = it }
        )
        ToolSliderRow(
            label = "Smoothing",
            value = strength,
            range = 0.1f..1.0f,
            display = "${(strength * 100).toInt()}%",
            testTag = "stab_strength_slider"
        ) { strength = it }
        ToolSliderRow(
            label = "Crop Zoom",
            value = cropZoom,
            range = 1.0f..1.35f,
            display = String.format(Locale.US, "%.2fx", cropZoom),
            testTag = "stab_crop_slider"
        ) { cropZoom = it }
        ToolSwitchRow(
            label = "Horizon Lock",
            description = "Damps roll drift during panning shots",
            checked = horizonLock,
            onCheckedChange = { horizonLock = it }
        )

        Surface(
            color = palette.cardBg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = statusText,
                color = palette.textSecondary,
                fontSize = 11.sp,
                modifier = Modifier.padding(10.dp)
            )
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val uriStr = clip.mediaUri
                    if (uriStr.isNullOrBlank()) {
                        statusText = "This clip has no linked video file to analyze."
                        return@OutlinedButton
                    }
                    analyzing = true
                    statusText = "Sampling frames & computing optical motion..."
                    scope.launch {
                        val computed = withContext(Dispatchers.IO) {
                            runCatching {
                                val retriever = MediaMetadataRetriever()
                                val parsed = Uri.parse(uriStr)
                                if (parsed.scheme == "file" && !parsed.path.isNullOrBlank()) {
                                    retriever.setDataSource(parsed.path)
                                } else {
                                    retriever.setDataSource(context, parsed)
                                }
                                val dur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                                    ?.toLongOrNull()?.coerceAtLeast(500L) ?: clip.durationMs
                                val sampleCount = 16
                                val span = minOf(dur, clip.durationMs.coerceAtLeast(500L))
                                val frames = mutableListOf<Pair<Long, Bitmap>>()
                                for (i in 0 until sampleCount) {
                                    val t = (span * i) / (sampleCount - 1)
                                    val bmp = retriever.getFrameAtTime(t * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                                    if (bmp != null) {
                                        val scaled = Bitmap.createScaledBitmap(bmp, 96, 54, true)
                                        if (scaled != bmp) bmp.recycle()
                                        frames.add(t to scaled)
                                    }
                                }
                                retriever.release()
                                val plan = VideoVfxProEngine.computeStabilizationPlan(frames, strength)
                                frames.forEach { it.second.recycle() }
                                plan.map { StabilizationOffsetPoint(it.timeMs, it.shiftX, it.shiftY) }
                            }.getOrNull()
                        }
                        analyzing = false
                        if (computed.isNullOrEmpty()) {
                            statusText = "Could not extract enough frames for stabilization analysis."
                        } else {
                            offsets = computed
                            enabled = true
                            statusText = "Analyzed ${computed.size} anchor frames. Tap Apply to save."
                        }
                    }
                },
                enabled = !analyzing,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("stab_analyze_button")
            ) {
                if (analyzing) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(if (analyzing) "Analyzing..." else "Analyze Motion", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = {
                    onApply(StabilizationConfig(enabled, strength, cropZoom, horizonLock, offsets))
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("stab_apply_button")
            ) {
                Text("Apply", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ────────────────────────── 2. MULTI-CAMERA EDITING ──────────────────────────

@Composable
fun MultiCameraDialog(
    clip: ClipItem,
    onUpdateMultiCam: (MultiCamConfig) -> Unit,
    onCutToAngleAtPlayhead: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val existing = clip.multiCamConfig ?: MultiCamConfig(
        angles = listOf(MultiCamAngle("Cam A", clip.mediaUri, clip.assetResId, clip.colorHex, 0L))
    )
    var angles by remember(clip.id) { mutableStateOf(existing.angles) }
    var activeIdx by remember(clip.id) { mutableIntStateOf(existing.activeAngleIndex.coerceIn(0, (existing.angles.size - 1).coerceAtLeast(0))) }

    val anglePicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null && angles.size < 4) {
            val label = "Cam ${('A' + angles.size)}"
            angles = angles + MultiCamAngle(label = label, mediaUri = uri.toString(), syncOffsetMs = 0L)
        }
    }

    FocusedToolDialogShell(
        title = "Multi-Camera Sync",
        subtitle = "${angles.size} angle(s) • ${clip.title}",
        icon = Icons.Default.VideoCameraBack,
        testTag = "multicam_dialog",
        onDismiss = onDismiss
    ) {
        Text("Tap an angle to preview or adjust its sync offset relative to Cam A.", color = palette.textSecondary, fontSize = 11.sp)

        angles.forEachIndexed { idx, angle ->
            val isActive = idx == activeIdx
            Surface(
                color = if (isActive) palette.accentPrimary.copy(alpha = 0.14f) else palette.cardBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isActive) palette.accentPrimary else palette.border),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ToolSelectableChip(
                            label = if (isActive) "${angle.label} (Live)" else angle.label,
                            selected = isActive,
                            onClick = {
                                activeIdx = idx
                                onUpdateMultiCam(existing.copy(activeAngleIndex = idx, angles = angles))
                            },
                            testTag = "multicam_angle_$idx"
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        if (angles.size > 1 && idx > 0) {
                            IconButton(
                                onClick = {
                                    angles = angles.filterIndexed { i, _ -> i != idx }
                                    activeIdx = activeIdx.coerceIn(0, angles.lastIndex)
                                }
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove ${angle.label}", tint = palette.danger, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    ToolSliderRow(
                        label = "Sync Offset",
                        value = angle.syncOffsetMs.toFloat(),
                        range = -3000f..3000f,
                        display = "${angle.syncOffsetMs}ms"
                    ) { v ->
                        angles = angles.mapIndexed { i, a -> if (i == idx) a.copy(syncOffsetMs = v.toLong()) else a }
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { anglePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)) },
                enabled = angles.size < 4,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("multicam_add_angle")
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add Angle", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
                onClick = {
                    onUpdateMultiCam(existing.copy(activeAngleIndex = activeIdx, angles = angles))
                    onCutToAngleAtPlayhead(activeIdx)
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("multicam_cut_playhead")
            ) {
                Text("Cut @ Playhead", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Button(
            onClick = {
                onUpdateMultiCam(existing.copy(activeAngleIndex = activeIdx, angles = angles))
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("multicam_save_button")
        ) {
            Text("Save Multi-Cam Sync", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 3. SEAMLESS LOOP CREATOR ──────────────────────────

@Composable
fun SeamlessLoopDialog(
    clip: ClipItem,
    onCreateLoop: (crossfadeMs: Long, bouncePingPong: Boolean, repeatCount: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    var crossfadeMs by remember { mutableFloatStateOf(400f) }
    var bounce by remember { mutableStateOf(false) }
    var repeatCount by remember { mutableFloatStateOf(2f) }

    FocusedToolDialogShell(
        title = "Seamless Loop Creator",
        subtitle = clip.title,
        icon = Icons.Default.Loop,
        testTag = "seamless_loop_dialog",
        onDismiss = onDismiss
    ) {
        Text(
            "Eliminates visible jump cuts by crossfading the tail into the head or creating a smooth ping-pong bounce loop.",
            color = palette.textSecondary,
            fontSize = 11.sp
        )
        ToolSwitchRow(
            label = "Ping-Pong (Bounce) Loop",
            description = "Duplicates clip reversed after itself for fluid forward-back motion",
            checked = bounce,
            testTag = "loop_bounce_switch",
            onCheckedChange = { bounce = it }
        )
        if (!bounce) {
            ToolSliderRow(
                label = "Crossfade",
                value = crossfadeMs,
                range = 100f..1500f,
                display = "${crossfadeMs.toInt()}ms",
                testTag = "loop_crossfade_slider"
            ) { crossfadeMs = it }
        }
        ToolSliderRow(
            label = "Loop Cycles",
            value = repeatCount,
            range = 1f..5f,
            display = "${repeatCount.toInt()}x",
            testTag = "loop_cycles_slider"
        ) { repeatCount = it }

        Button(
            onClick = {
                onCreateLoop(crossfadeMs.toLong(), bounce, repeatCount.toInt())
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("loop_apply_button")
        ) {
            Text("Generate Seamless Loop", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 4. ADVANCED CHROMA KEY ──────────────────────────

@Composable
fun ChromaKeyDialog(
    clip: ClipItem,
    onApply: (ChromaKeyConfig) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val current = clip.chromaKey ?: ChromaKeyConfig()
    var enabled by remember(clip.id) { mutableStateOf(current.enabled) }
    var keyColorHex by remember(clip.id) { mutableStateOf(current.keyColorHex) }
    var similarity by remember(clip.id) { mutableFloatStateOf(current.similarity) }
    var softness by remember(clip.id) { mutableFloatStateOf(current.softness) }
    var spill by remember(clip.id) { mutableFloatStateOf(current.spillSuppression) }

    val presets = listOf(
        "Green" to 0xFF00B140L,
        "Bright Green" to 0xFF00FF00L,
        "Blue Screen" to 0xFF0047BBL,
        "Magenta" to 0xFFFF00FFL,
        "Black" to 0xFF000000L
    )

    FocusedToolDialogShell(
        title = "Advanced Chroma Key",
        subtitle = clip.title,
        icon = Icons.Default.AutoFixHigh,
        testTag = "chroma_key_dialog",
        onDismiss = onDismiss
    ) {
        ToolSwitchRow(
            label = "Enable Keying",
            description = "Removes selected backdrop color with edge feathering and spill control",
            checked = enabled,
            testTag = "chroma_enable_switch",
            onCheckedChange = { enabled = it }
        )
        Text("Key Screen Color", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(presets, key = { it.first }) { (label, hex) ->
                val sel = hex == keyColorHex
                Surface(
                    color = if (sel) palette.accentPrimary.copy(alpha = 0.2f) else palette.cardBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) palette.accentPrimary else palette.border),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { keyColorHex = hex }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(Color(hex)).border(1.dp, palette.border, CircleShape))
                        Text(label, color = palette.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        ToolSliderRow("Similarity", similarity, 0.05f..0.85f, "${(similarity * 100).toInt()}%", "chroma_sim_slider") { similarity = it }
        ToolSliderRow("Edge Softness", softness, 0.0f..0.5f, "${(softness * 100).toInt()}%", "chroma_soft_slider") { softness = it }
        ToolSliderRow("Spill Suppress", spill, 0.0f..1.0f, "${(spill * 100).toInt()}%", "chroma_spill_slider") { spill = it }

        Button(
            onClick = {
                onApply(ChromaKeyConfig(enabled, keyColorHex, similarity, softness, spill))
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("chroma_apply_button")
        ) {
            Text("Apply Chroma Key", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 5. VIDEO COMPARISON MODE ──────────────────────────

@Composable
fun ComparisonModeDialog(
    currentMode: VideoComparisonMode,
    splitFraction: Float,
    onChangeMode: (VideoComparisonMode) -> Unit,
    onChangeSplit: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    FocusedToolDialogShell(
        title = "Before / After Comparison",
        subtitle = "Compare original footage against graded & effected output",
        icon = Icons.Default.Compare,
        testTag = "comparison_mode_dialog",
        onDismiss = onDismiss
    ) {
        Text("Comparison Layout", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            VideoComparisonMode.entries.forEach { mode ->
                ToolSelectableChip(
                    label = mode.label,
                    selected = mode == currentMode,
                    onClick = { onChangeMode(mode) },
                    testTag = "compare_mode_${mode.name.lowercase()}"
                )
            }
        }
        if (currentMode == VideoComparisonMode.SPLIT_WIPE) {
            Spacer(modifier = Modifier.height(4.dp))
            ToolSliderRow(
                label = "Wipe Line",
                value = splitFraction,
                range = 0.05f..0.95f,
                display = "${(splitFraction * 100).toInt()}%",
                testTag = "compare_split_slider",
                onValueChange = onChangeSplit
            )
        }
        HorizontalDivider(color = palette.divider)
        Text(
            "Left/Top shows raw ungraded footage. Right/Bottom shows active LUTs, adjustment layers, effects, and grading.",
            color = palette.textSecondary,
            fontSize = 11.sp
        )
        Button(
            onClick = onDismiss,
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
        ) {
            Text("Done", fontWeight = FontWeight.Bold)
        }
    }
}
