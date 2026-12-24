package com.kidgamer0022.VEXORA1.vfx.pro.ui.components.workflow

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Queue
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectAssetCategory
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectAssetRecord
import com.kidgamer0022.VEXORA1.vfx.pro.model.BatchExportJob
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.FocusedToolDialogShell
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ToolSelectableChip
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette

// ────────────────────────── 28. RENDER QUEUE ──────────────────────────

@Composable
fun RenderQueueDialog(
    jobs: List<BatchExportJob>,
    isRunning: Boolean,
    onStartQueue: () -> Unit,
    onPauseQueue: () -> Unit,
    onRetryFailed: () -> Unit,
    onRemoveJob: (String) -> Unit,
    onClearCompleted: () -> Unit,
    onShareOutput: (String) -> Unit,
    onOpenBatchExport: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    val hasQueued = jobs.any { it.status == "Queued" }
    val hasFailed = jobs.any { it.status == "Failed" }
    val hasDone = jobs.any { it.status == "Completed" }

    FocusedToolDialogShell(
        title = "Render Queue",
        subtitle = "${jobs.size} job(s) • Sequential MP4 export pipeline",
        icon = Icons.Default.Queue,
        testTag = "render_queue_dialog",
        onDismiss = onDismiss
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (isRunning) {
                Button(
                    onClick = onPauseQueue,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentTertiary, contentColor = palette.onAccentPrimary),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("queue_pause_button")
                ) {
                    Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Pause", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            } else {
                Button(
                    onClick = onStartQueue,
                    enabled = hasQueued,
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("queue_start_button")
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Start Queue", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
            OutlinedButton(
                onClick = onOpenBatchExport,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("queue_add_batch_button")
            ) {
                Text("+ Add Batch", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        if (hasFailed || hasDone) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (hasFailed) {
                    OutlinedButton(onClick = onRetryFailed, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Retry Failed", fontSize = 11.sp)
                    }
                }
                if (hasDone) {
                    OutlinedButton(onClick = onClearCompleted, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text("Clear Done", fontSize = 11.sp)
                    }
                }
            }
        }

        HorizontalDivider(color = palette.divider)
        if (jobs.isEmpty()) {
            Text("Render queue is empty. Queue exports from Export Video or Batch Export to render multiple videos in sequence.", color = palette.textMuted, fontSize = 11.sp)
        } else {
            jobs.forEach { job ->
                val statusColor = when (job.status) {
                    "Completed" -> palette.success
                    "Failed" -> palette.danger
                    "Rendering" -> palette.accentPrimary
                    else -> palette.textSecondary
                }
                Surface(
                    color = palette.cardBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(job.projectTitle, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${job.resolution.label} • ${job.frameRate.fps}fps • ${job.status}", color = statusColor, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                            }
                            if (job.status == "Completed" && !job.outputPath.isNullOrBlank()) {
                                IconButton(onClick = { onShareOutput(job.outputPath) }) {
                                    Icon(Icons.Default.Share, contentDescription = "Share exported video", tint = palette.accentPrimary)
                                }
                            }
                            IconButton(onClick = { onRemoveJob(job.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Remove job", tint = palette.danger, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (job.status == "Rendering" || job.progress > 0f && job.status != "Completed") {
                            LinearProgressIndicator(
                                progress = { job.progress.coerceIn(0f, 1f) },
                                color = palette.accentPrimary,
                                trackColor = palette.border,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        if (!job.errorMessage.isNullOrBlank()) {
                            Text(job.errorMessage, color = palette.danger, fontSize = 10.sp)
                        }
                    }
                }
            }
        }
    }
}

// ────────────────────────── 29. PROJECT ASSET MANAGER ──────────────────────────

@Composable
fun ProjectAssetManagerDialog(
    assets: List<ProjectAssetRecord>,
    onJumpToClip: (String) -> Unit,
    onOpenRelinker: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    var filterCat by remember { mutableStateOf<ProjectAssetCategory?>(null) }
    val missingCount = assets.count { it.isMissing }
    val filtered = remember(assets, filterCat) {
        if (filterCat == null) assets else assets.filter { it.category == filterCat }
    }

    FocusedToolDialogShell(
        title = "Project Asset Manager",
        subtitle = "${assets.size} asset(s) • $missingCount missing",
        icon = Icons.Default.FolderOpen,
        testTag = "asset_manager_dialog",
        onDismiss = onDismiss
    ) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            item { ToolSelectableChip("All (${assets.size})", filterCat == null, { filterCat = null }) }
            items(ProjectAssetCategory.entries) { cat ->
                val count = assets.count { it.category == cat }
                ToolSelectableChip("${cat.label} ($count)", filterCat == cat, { filterCat = cat })
            }
        }

        if (missingCount > 0) {
            Button(
                onClick = {
                    onDismiss()
                    onOpenRelinker()
                },
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentTertiary, contentColor = palette.onAccentPrimary),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("asset_open_relinker")
            ) {
                Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Relink $missingCount Missing Asset(s)", fontWeight = FontWeight.Bold)
            }
        }

        HorizontalDivider(color = palette.divider)
        if (filtered.isEmpty()) {
            Text("No external media assets referenced in this category yet.", color = palette.textMuted, fontSize = 11.sp)
        } else {
            filtered.forEach { a ->
                Surface(
                    color = palette.cardBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, if (a.isMissing) palette.danger.copy(alpha = 0.7f) else palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(a.displayName, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            val sizeLabel = a.sizeBytes?.let { "${it / 1024} KB • " } ?: ""
                            Text(
                                "${a.category.label} • $sizeLabel${a.clipIds.size} clip(s)" + if (a.isMissing) " • MISSING" else "",
                                color = if (a.isMissing) palette.danger else palette.textSecondary,
                                fontSize = 10.sp,
                                fontWeight = if (a.isMissing) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        if (a.clipIds.isNotEmpty()) {
                            OutlinedButton(
                                onClick = {
                                    onJumpToClip(a.clipIds.first())
                                    onDismiss()
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Locate", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ────────────────────────── 30. MISSING ASSET RELINKING ──────────────────────────

@Composable
fun MissingAssetRelinkDialog(
    missingAssets: List<ProjectAssetRecord>,
    lastReportText: String?,
    onAutoRelinkAll: () -> Unit,
    onManualRelink: (oldUri: String, newUri: String) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = studioPalette()
    var pendingOldUri by remember { mutableStateOf<String?>(null) }

    val filePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val old = pendingOldUri
        if (uri != null && !old.isNullOrBlank()) {
            onManualRelink(old, uri.toString())
        }
        pendingOldUri = null
    }

    FocusedToolDialogShell(
        title = "Missing Asset Relinking",
        subtitle = "${missingAssets.size} broken file reference(s)",
        icon = Icons.Default.BrokenImage,
        testTag = "relink_assets_dialog",
        onDismiss = onDismiss
    ) {
        if (!lastReportText.isNullOrBlank()) {
            Surface(
                color = palette.accentPrimary.copy(alpha = 0.14f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(lastReportText, color = palette.textPrimary, fontSize = 11.sp, modifier = Modifier.padding(10.dp))
            }
        }

        if (missingAssets.isEmpty()) {
            Text("All project media assets are linked and accessible!", color = palette.success, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        } else {
            Button(
                onClick = onAutoRelinkAll,
                colors = ButtonDefaults.buttonColors(containerColor = palette.accentPrimary, contentColor = palette.onAccentPrimary),
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).testTag("relink_auto_button")
            ) {
                Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Auto-Locate Missing Files", fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(2.dp))
            missingAssets.forEach { asset ->
                Surface(
                    color = palette.cardBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, palette.danger.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(asset.displayName, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("Used by: ${asset.clipNames.joinToString(", ")}", color = palette.textSecondary, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = {
                                pendingOldUri = asset.uri
                                filePicker.launch(arrayOf("*/*"))
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Pick File", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
