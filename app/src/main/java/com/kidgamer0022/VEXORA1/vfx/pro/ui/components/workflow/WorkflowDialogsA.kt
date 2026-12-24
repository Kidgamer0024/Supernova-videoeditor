package com.kidgamer0022.VEXORA1.vfx.pro.ui.components.workflow

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectTemplatesCatalog
import com.kidgamer0022.VEXORA1.vfx.pro.model.ExportResolution
import com.kidgamer0022.VEXORA1.vfx.pro.model.FrameRate
import com.kidgamer0022.VEXORA1.vfx.pro.model.Project
import com.kidgamer0022.VEXORA1.vfx.pro.model.ProjectTemplateSpec
import com.kidgamer0022.VEXORA1.vfx.pro.model.ProjectVersionSnapshot
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.FocusedToolDialogShell
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSelectableChip
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// ────────────────────────── 25. PROJECT VERSION HISTORY ──────────────────────────

@Composable
fun VersionHistoryDialog(
    projectTitle: String,
    snapshots: List<ProjectVersionSnapshot>,
    onCreateSnapshot: (String) -> Unit,
    onRestoreSnapshot: (ProjectVersionSnapshot) -> Unit,
    onDeleteSnapshot: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    var label by remember { mutableStateOf("") }
    val fmt = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    FocusedToolDialogShell(
        title = "Project Version History",
        subtitle = "$projectTitle • Protect against accidental changes",
        icon = Icons.Default.History,
        testTag = "version_history_dialog",
        onDismiss = onDismiss
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = label,
                onValueChange = { label = it },
                label = { Text("Checkpoint label") },
                singleLine = true,
                modifier = Modifier.weight(1f).testTag("version_label_input")
            )
            Button(
                onClick = {
                    onCreateSnapshot(label.trim().ifEmpty { "Manual Checkpoint" })
                    label = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                modifier = Modifier.heightIn(min = 48.dp).testTag("version_save_button")
            ) {
                Text("Save", fontWeight = FontWeight.Bold)
            }
        }
        HorizontalDivider(color = palette.divider)
        if (snapshots.isEmpty()) {
            Text("No saved versions yet. Create a checkpoint before making major edits.", color = palette.textMuted, fontSize = 11.sp)
        } else {
            snapshots.forEach { snap ->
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
                            Text(snap.label, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Text(
                                "${fmt.format(Date(snap.timestampMs))} • ${snap.clipCount} clips • ${snap.trackCount} tracks",
                                color = palette.textSecondary,
                                fontSize = 10.sp
                            )
                        }
                        IconButton(onClick = {
                            onRestoreSnapshot(snap)
                            onDismiss()
                        }) {
                            Icon(Icons.Default.Restore, contentDescription = "Restore ${snap.label}", tint = palette.accentPrimary)
                        }
                        IconButton(onClick = { onDeleteSnapshot(snap.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete ${snap.label}", tint = palette.danger, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
        Text("Restoring automatically creates a safety backup of your current timeline.", color = palette.textMuted, fontSize = 10.sp)
    }
}

// ────────────────────────── 26. PROJECT TEMPLATES ──────────────────────────

@Composable
fun ProjectTemplatesDialog(
    onCreateFromTemplate: (ProjectTemplateSpec) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    var category by remember { mutableStateOf("All") }
    val categories = remember { listOf("All") + ProjectTemplatesCatalog.templates.map { it.category }.distinct() }
    val filtered = remember(category) {
        if (category == "All") ProjectTemplatesCatalog.templates
        else ProjectTemplatesCatalog.templates.filter { it.category == category }
    }

    FocusedToolDialogShell(
        title = "Project Templates",
        subtitle = "Start from preconfigured editing timelines",
        icon = Icons.Default.DashboardCustomize,
        testTag = "project_templates_dialog",
        onDismiss = onDismiss
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            items(categories) { c ->
                ToolSelectableChip(c, c == category, { category = c })
            }
        }
        filtered.forEach { tpl ->
            Surface(
                color = palette.cardBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(tpl.accentColorHex).copy(alpha = 0.55f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        onCreateFromTemplate(tpl)
                        onDismiss()
                    }
                    .testTag("template_${tpl.id}")
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(tpl.accentColorHex).copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(tpl.aspectRatio.ratioText, color = Color(tpl.accentColorHex), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tpl.title, color = palette.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Text(tpl.description, color = palette.textSecondary, fontSize = 10.sp)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text("${tpl.category} • ${tpl.resolution.label} • ${tpl.frameRate.fps}fps", color = Color(tpl.accentColorHex), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }
}

// ────────────────────────── 27. BATCH EXPORT ──────────────────────────

@Composable
fun BatchExportDialog(
    projects: List<Project>,
    currentProjectId: String,
    onEnqueueBatch: (selectedProjectIds: List<String>, resolution: ExportResolution, frameRate: FrameRate, bitrateMbps: Float) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val selectedIds = remember { mutableStateListOf(currentProjectId) }
    var resolution by remember { mutableStateOf(ExportResolution.FHD_1080P) }
    var frameRate by remember { mutableStateOf(FrameRate.FPS_30) }

    FocusedToolDialogShell(
        title = "Batch Export",
        subtitle = "Select multiple projects or versions to queue together",
        icon = Icons.Default.VideoLibrary,
        testTag = "batch_export_dialog",
        onDismiss = onDismiss
    ) {
        Text("Resolution", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ExportResolution.entries, key = { it.name }) { r ->
                ToolSelectableChip(r.label, r == resolution, { resolution = r })
            }
        }
        Text("Frame Rate", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FrameRate.entries.forEach { fr ->
                ToolSelectableChip("${fr.fps} fps", fr == frameRate, { frameRate = fr })
            }
        }
        HorizontalDivider(color = palette.divider)
        Text("Select Projects (${selectedIds.size} selected)", color = palette.textSecondary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        projects.forEach { proj ->
            val checked = proj.id in selectedIds
            Surface(
                color = if (checked) palette.accentPrimary.copy(alpha = 0.12f) else palette.cardBg,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, if (checked) palette.accentPrimary else palette.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        if (checked) selectedIds.remove(proj.id) else selectedIds.add(proj.id)
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = checked,
                        onCheckedChange = { isChk ->
                            if (isChk) {
                                if (proj.id !in selectedIds) selectedIds.add(proj.id)
                            } else selectedIds.remove(proj.id)
                        }
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(proj.title, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Text("${proj.aspectRatio.ratioText} • ${proj.tracks.sumOf { it.clips.size }} clips", color = palette.textSecondary, fontSize = 10.sp)
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = {
                    if (selectedIds.size == projects.size) selectedIds.clear()
                    else {
                        selectedIds.clear()
                        selectedIds.addAll(projects.map { it.id })
                    }
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp)
            ) {
                Text(if (selectedIds.size == projects.size) "Clear All" else "Select All", fontSize = 11.sp)
            }
            Button(
                onClick = {
                    onEnqueueBatch(selectedIds.toList(), resolution, frameRate, resolution.bitrateMbps)
                    onDismiss()
                },
                enabled = selectedIds.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                modifier = Modifier.weight(1.4f).heightIn(min = 48.dp).testTag("batch_queue_button")
            ) {
                Text("Queue ${selectedIds.size} Export(s)", fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }
        }
    }
}
