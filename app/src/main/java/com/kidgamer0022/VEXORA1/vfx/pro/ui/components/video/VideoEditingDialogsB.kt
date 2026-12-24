package com.kidgamer0022.VEXORA1.vfx.pro.ui.components.video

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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidgamer0022.VEXORA1.vfx.pro.engine.SceneCutCandidate
import com.kidgamer0022.VEXORA1.vfx.pro.engine.SceneDetectionEngine
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipMarker
import com.kidgamer0022.VEXORA1.vfx.pro.model.Project
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.FocusedToolDialogShell
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSelectableChip
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSliderRow
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSwitchRow
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.formatMsShort
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import kotlinx.coroutines.launch
import java.util.UUID

// ────────────────────────── 6. CLIP MARKERS ──────────────────────────

@Composable
fun ClipMarkersDialog(
    clip: ClipItem,
    playheadMs: Long,
    onUpdateMarkers: (List<ClipMarker>) -> Unit,
    onJumpToMs: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val localPlayhead = (playheadMs - clip.startTimeMs).coerceIn(0L, clip.durationMs)
    var markerName by remember { mutableStateOf("") }
    var markerColor by remember { mutableStateOf(0xFF00E5FFL) }
    val swatches = listOf(0xFF00E5FFL, 0xFFFFB300L, 0xFFFF4081L, 0xFF00E676L, 0xFF7C4DFFL, 0xFFFFFFFFL)

    FocusedToolDialogShell(
        title = "Clip Markers",
        subtitle = "${clip.title} • ${clip.markers.size} marker(s)",
        icon = Icons.Default.Bookmark,
        testTag = "clip_markers_dialog",
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = markerName,
            onValueChange = { markerName = it },
            label = { Text("Marker name at ${formatMsShort(localPlayhead)}") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("marker_name_input")
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Color", color = palette.textSecondary, fontSize = 11.sp)
            swatches.forEach { hex ->
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(if (markerColor == hex) 2.5.dp else 1.dp, if (markerColor == hex) palette.textPrimary else palette.border, CircleShape)
                        .clickable { markerColor = hex }
                )
            }
        }
        Button(
            onClick = {
                val newMarker = ClipMarker(
                    id = UUID.randomUUID().toString(),
                    timeMs = localPlayhead,
                    name = markerName.trim().ifEmpty { "Marker ${clip.markers.size + 1}" },
                    colorHex = markerColor
                )
                onUpdateMarkers((clip.markers + newMarker).sortedBy { it.timeMs })
                markerName = ""
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("marker_add_button")
        ) {
            Text("Add Marker at ${formatMsShort(localPlayhead)}", fontWeight = FontWeight.Bold)
        }

        HorizontalDivider(color = palette.divider)
        if (clip.markers.isEmpty()) {
            Text("No named markers yet. Add markers to flag beats, cues, or edit points.", color = palette.textMuted, fontSize = 11.sp)
        } else {
            clip.markers.sortedBy { it.timeMs }.forEach { m ->
                Surface(
                    color = palette.cardBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(12.dp).clip(CircleShape).background(Color(m.colorHex)))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.name, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(formatMsShort(m.timeMs), color = palette.textSecondary, fontSize = 10.sp)
                        }
                        IconButton(onClick = { onJumpToMs(clip.startTimeMs + m.timeMs) }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Jump to ${m.name}", tint = palette.accentPrimary)
                        }
                        IconButton(onClick = { onUpdateMarkers(clip.markers.filterNot { it.id == m.id }) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete ${m.name}", tint = palette.danger, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
    }
}

// ────────────────────────── 7. FREEZE FRAME ──────────────────────────

@Composable
fun FreezeFrameDialog(
    clip: ClipItem,
    playheadMs: Long,
    onInsertFreezeFrame: (durationMs: Long) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    var durationSec by remember { mutableFloatStateOf(2.0f) }
    val presets = listOf(1.0f, 2.0f, 3.0f, 5.0f)

    FocusedToolDialogShell(
        title = "Freeze Frame",
        subtitle = "${clip.title} at ${formatMsShort(playheadMs)}",
        icon = Icons.Default.PauseCircle,
        testTag = "freeze_frame_dialog",
        onDismiss = onDismiss
    ) {
        Text(
            "Captures the exact frame at the playhead and holds it on the timeline for your chosen duration.",
            color = palette.textSecondary,
            fontSize = 11.sp
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(presets) { p ->
                ToolSelectableChip(
                    label = "${p.toInt()}s Hold",
                    selected = kotlin.math.abs(durationSec - p) < 0.05f,
                    onClick = { durationSec = p },
                    testTag = "freeze_preset_${p.toInt()}s"
                )
            }
        }
        ToolSliderRow(
            label = "Hold Duration",
            value = durationSec,
            range = 0.3f..10.0f,
            display = String.format(java.util.Locale.US, "%.1fs", durationSec),
            testTag = "freeze_duration_slider"
        ) { durationSec = it }

        Button(
            onClick = {
                onInsertFreezeFrame((durationSec * 1000L).toLong())
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("freeze_apply_button")
        ) {
            Text("Insert Freeze Frame", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 8. REVERSE VIDEO ──────────────────────────

@Composable
fun ReverseClipDialog(
    clip: ClipItem,
    onToggleReverse: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    var reversed by remember(clip.id) { mutableStateOf(clip.isReversed) }

    FocusedToolDialogShell(
        title = "Reverse Video & Audio",
        subtitle = clip.title,
        icon = Icons.Default.FastRewind,
        testTag = "reverse_clip_dialog",
        onDismiss = onDismiss
    ) {
        ToolSwitchRow(
            label = "Play Clip Backward",
            description = "Reverses both video frame order and embedded PCM audio during preview and MP4 export",
            checked = reversed,
            testTag = "reverse_toggle_switch",
            onCheckedChange = { reversed = it }
        )
        Surface(
            color = palette.cardBg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (reversed) "Status: REVERSED (${formatMsShort(clip.durationMs)} clip plays from tail to head)."
                else "Status: Normal forward playback.",
                color = if (reversed) palette.accentPrimary else palette.textSecondary,
                fontSize = 11.sp,
                modifier = Modifier.padding(10.dp)
            )
        }
        Button(
            onClick = {
                onToggleReverse(reversed)
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("reverse_apply_button")
        ) {
            Text(if (reversed) "Apply Reverse" else "Set Forward Playback", fontWeight = FontWeight.Bold)
        }
    }
}

// ────────────────────────── 9. NESTED COMPOSITIONS ──────────────────────────

@Composable
fun NestedCompositionDialog(
    currentProject: Project,
    allProjects: List<Project>,
    onInsertProjectAsNestedComp: (Project) -> Unit,
    onSaveCurrentAsNestedComp: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    var compName by remember { mutableStateOf("${currentProject.title} Comp") }
    val candidates = remember(allProjects, currentProject.id) {
        allProjects.filter { it.id != currentProject.id }
    }

    FocusedToolDialogShell(
        title = "Nested Compositions",
        subtitle = "Embed & reuse full editing sequences inside this timeline",
        icon = Icons.Default.Layers,
        testTag = "nested_comp_dialog",
        onDismiss = onDismiss
    ) {
        Text("Save Current Sequence as Reusable Comp", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = compName,
            onValueChange = { compName = it },
            label = { Text("Composition Name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("nested_comp_name_input")
        )
        Button(
            onClick = {
                onSaveCurrentAsNestedComp(compName.trim().ifEmpty { "Nested Sequence" })
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = palette.accentSecondary, contentColor = palette.onAccentPrimary),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("nested_comp_save_current")
        ) {
            Text("Save Current Timeline as Comp", fontWeight = FontWeight.Bold)
        }

        HorizontalDivider(color = palette.divider)
        Text("Insert Existing Project as Nested Layer", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        if (candidates.isEmpty()) {
            Text("No other saved projects yet. Save the current sequence or create another project first.", color = palette.textMuted, fontSize = 11.sp)
        } else {
            candidates.forEach { proj ->
                Surface(
                    color = palette.cardBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(proj.title, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "${proj.aspectRatio.ratioText} • ${formatMsShort(proj.durationMs)} • ${proj.tracks.sumOf { it.clips.size }} clips",
                                color = palette.textSecondary,
                                fontSize = 10.sp
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onInsertProjectAsNestedComp(proj)
                                onDismiss()
                            },
                            modifier = Modifier.heightIn(min = 48.dp).testTag("nested_insert_${proj.id.take(6)}")
                        ) {
                            Text("Insert", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ────────────────────────── 10. SCENE DETECTION ──────────────────────────

@Composable
fun SceneDetectionDialog(
    clip: ClipItem,
    onSplitAtTimestamps: (List<Long>) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sensitivity by remember { mutableFloatStateOf(0.55f) }
    var scanning by remember { mutableStateOf(false) }
    var cuts by remember { mutableStateOf<List<SceneCutCandidate>>(emptyList()) }
    var statusText by remember { mutableStateOf("Scan clip frames to detect real visual scene changes and auto-split.") }

    FocusedToolDialogShell(
        title = "Scene Detection",
        subtitle = clip.title,
        icon = Icons.Default.ContentCut,
        testTag = "scene_detection_dialog",
        onDismiss = onDismiss
    ) {
        ToolSliderRow(
            label = "Sensitivity",
            value = sensitivity,
            range = 0.15f..0.95f,
            display = "${(sensitivity * 100).toInt()}%",
            testTag = "scene_sensitivity_slider"
        ) { sensitivity = it }

        Surface(
            color = palette.cardBg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, palette.border),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(statusText, color = palette.textSecondary, fontSize = 11.sp, modifier = Modifier.padding(10.dp))
        }

        if (cuts.isNotEmpty()) {
            Text("Detected Cuts (${cuts.size})", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(cuts) { c ->
                    Surface(
                        color = palette.accentPrimary.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.6f))
                    ) {
                        Text(
                            formatMsShort(c.timelineTimeMs),
                            color = palette.accentPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    val uri = clip.mediaUri
                    if (uri.isNullOrBlank()) {
                        statusText = "This clip does not reference a local video file."
                        return@OutlinedButton
                    }
                    scanning = true
                    statusText = "Analyzing luminance histograms & frame deltas..."
                    scope.launch {
                        val found = SceneDetectionEngine.detectScenes(
                            context = context,
                            mediaUri = uri,
                            clipStartMs = clip.startTimeMs,
                            clipDurationMs = clip.durationMs,
                            clipSpeed = clip.speed,
                            sensitivity = sensitivity
                        )
                        scanning = false
                        cuts = found
                        statusText = if (found.isEmpty()) "No major scene cuts detected. Try raising sensitivity."
                        else "Found ${found.size} scene change(s). Tap Split All Cuts to divide the clip."
                    }
                },
                enabled = !scanning,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("scene_scan_button")
            ) {
                if (scanning) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(if (scanning) "Scanning..." else "Scan Video", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = {
                    onSplitAtTimestamps(cuts.map { it.timelineTimeMs })
                    onDismiss()
                },
                enabled = cuts.isNotEmpty() && !scanning,
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("scene_split_all_button")
            ) {
                Text("Split All Cuts", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
