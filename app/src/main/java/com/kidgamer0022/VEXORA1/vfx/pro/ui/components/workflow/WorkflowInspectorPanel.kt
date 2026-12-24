package com.kidgamer0022.VEXORA1.vfx.pro.ui.components.workflow

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Queue
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectAssetCategory
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectAssetScanner
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectTemplatesCatalog
import com.kidgamer0022.VEXORA1.vfx.pro.model.Project
import com.kidgamer0022.VEXORA1.vfx.pro.ui.EditorViewModel
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ActiveFocusedTool
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioUiConfig
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Full laid-out Workflow dashboard living inside the Inspector's dedicated Workflow tab.
 * Presents live metrics, inline quick actions, and dialog expansion triggers for all 6 systems.
 */
@Composable
fun WorkflowInspectorPanel(
    viewModel: EditorViewModel,
    project: Project,
    allProjects: List<Project>,
    onOpenFocusedTool: (ActiveFocusedTool) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = studioPalette()
    val uiConfig = studioUiConfig()
    val versions by viewModel.projectVersions.collectAsStateWithLifecycle()
    val queueJobs by viewModel.batchExportQueue.collectAsStateWithLifecycle()
    val isQueueRunning by viewModel.isBatchExporting.collectAsStateWithLifecycle()
    val relinkReport by viewModel.lastRelinkReport.collectAsStateWithLifecycle()

    LaunchedEffect(project.id) {
        viewModel.refreshProjectVersions(context)
    }

    val scannedAssets = remember(project) { ProjectAssetScanner.scanProject(context, project) }
    val missingCount = remember(scannedAssets) { scannedAssets.count { it.isMissing } }
    val videoCount = remember(scannedAssets) { scannedAssets.count { it.category == ProjectAssetCategory.VIDEO } }
    val imageCount = remember(scannedAssets) { scannedAssets.count { it.category == ProjectAssetCategory.IMAGE } }
    val audioCount = remember(scannedAssets) { scannedAssets.count { it.category == ProjectAssetCategory.AUDIO } }
    val model3dCount = remember(scannedAssets) { scannedAssets.count { it.category == ProjectAssetCategory.MODEL_3D } }

    val queuedCount = remember(queueJobs) { queueJobs.count { it.status == "Queued" } }
    val activeJob = remember(queueJobs) { queueJobs.firstOrNull { it.status == "Rendering" } }
    val completedCount = remember(queueJobs) { queueJobs.count { it.status == "Completed" } }
    val failedCount = remember(queueJobs) { queueJobs.count { it.status == "Failed" } }

    val timeFmt = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 10.dp, vertical = 10.dp)
            .testTag("workflow_inspector_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Header strip
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Project Workflow",
                    color = palette.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = project.title.ifBlank { "Untitled Project" },
                    color = palette.textSecondary,
                    fontSize = 10.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            WorkflowBadge(
                text = if (missingCount > 0) "$missingCount Missing" else "Healthy",
                accent = if (missingCount > 0) palette.danger else palette.success
            )
        }

        // 1. Version History
        WorkflowSectionCard(
            title = "Version History",
            icon = Icons.Default.History,
            accent = palette.accentPrimary,
            badgeText = "${versions.size} saved",
            testTag = "workflow_card_versions"
        ) {
            val latest = versions.firstOrNull()
            Text(
                text = if (latest != null) {
                    "Latest: ${latest.label} • ${timeFmt.format(Date(latest.timestampMs))}"
                } else {
                    "No checkpoints yet. Save one before major edits."
                },
                color = palette.textSecondary,
                fontSize = 10.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = { viewModel.saveProjectVersionSnapshot(context, "Quick Checkpoint") },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentPrimary,
                        contentColor = palette.onAccentPrimary
                    ),
                    shape = uiConfig.buttonShape,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("workflow_quick_checkpoint_btn")
                ) {
                    Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Checkpoint", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onOpenFocusedTool(ActiveFocusedTool.VERSION_HISTORY) },
                    shape = uiConfig.buttonShape,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("workflow_open_history_btn")
                ) {
                    Text("History", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }

        // 2. Project Templates
        WorkflowSectionCard(
            title = "Project Templates",
            icon = Icons.Default.DashboardCustomize,
            accent = palette.accentSecondary,
            badgeText = "${ProjectTemplatesCatalog.templates.size} presets",
            testTag = "workflow_card_templates"
        ) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ProjectTemplatesCatalog.templates, key = { it.id }) { tpl ->
                    val tplAccent = Color(tpl.accentColorHex)
                    Surface(
                        color = palette.surfaceVariant,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, tplAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .width(122.dp)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { viewModel.createFromTemplateSpec(tpl) }
                            .testTag("workflow_tpl_${tpl.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(tplAccent)
                                )
                                Text(
                                    text = tpl.category,
                                    color = tplAccent,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                            Text(
                                text = tpl.title,
                                color = palette.textPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${tpl.aspectRatio.ratioText} • ${tpl.frameRate.fps}fps",
                                color = palette.textMuted,
                                fontSize = 8.sp,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = { onOpenFocusedTool(ActiveFocusedTool.PROJECT_TEMPLATES) },
                shape = uiConfig.buttonShape,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("workflow_open_templates_btn")
            ) {
                Text("Browse All Templates", fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // 3. Batch Export
        WorkflowSectionCard(
            title = "Batch Export",
            icon = Icons.Default.VideoLibrary,
            accent = palette.accentTertiary,
            badgeText = "${allProjects.size.coerceAtLeast(1)} projects",
            testTag = "workflow_card_batch"
        ) {
            Text(
                text = "Queue multiple projects or export versions in one pass.",
                color = palette.textSecondary,
                fontSize = 10.sp
            )
            OutlinedButton(
                onClick = { onOpenFocusedTool(ActiveFocusedTool.BATCH_EXPORT) },
                shape = uiConfig.buttonShape,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("workflow_open_batch_btn")
            ) {
                Icon(Icons.Default.VideoLibrary, contentDescription = null, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text("Select & Queue Projects", fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }

        // 4. Render Queue
        WorkflowSectionCard(
            title = "Render Queue",
            icon = Icons.Default.Queue,
            accent = palette.accentPrimary,
            badgeText = if (isQueueRunning) "Rendering" else "${queueJobs.size} jobs",
            testTag = "workflow_card_queue"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                WorkflowMiniStat("Queued", "$queuedCount", palette.accentPrimary, Modifier.weight(1f))
                WorkflowMiniStat("Done", "$completedCount", palette.success, Modifier.weight(1f))
                WorkflowMiniStat("Failed", "$failedCount", if (failedCount > 0) palette.danger else palette.textMuted, Modifier.weight(1f))
            }
            if (activeJob != null) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Rendering: ${activeJob.projectTitle} (${(activeJob.progress * 100).toInt()}%)",
                        color = palette.textPrimary,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    LinearProgressIndicator(
                        progress = { activeJob.progress.coerceIn(0f, 1f) },
                        color = palette.accentPrimary,
                        trackColor = palette.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isQueueRunning) {
                    Button(
                        onClick = { viewModel.pauseBatchExportQueue() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentTertiary,
                            contentColor = palette.onAccentPrimary
                        ),
                        shape = uiConfig.buttonShape,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("workflow_pause_queue_btn")
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pause", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = { viewModel.runBatchExportQueue(context) },
                        enabled = queuedCount > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = palette.accentPrimary,
                            contentColor = palette.onAccentPrimary
                        ),
                        shape = uiConfig.buttonShape,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 40.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("workflow_start_queue_btn")
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Start Queue", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                OutlinedButton(
                    onClick = { onOpenFocusedTool(ActiveFocusedTool.RENDER_QUEUE) },
                    shape = uiConfig.buttonShape,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("workflow_open_queue_btn")
                ) {
                    Text("Open Queue", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }

        // 5. Project Asset Manager
        WorkflowSectionCard(
            title = "Asset Manager",
            icon = Icons.Default.FolderOpen,
            accent = palette.accentSecondary,
            badgeText = "${scannedAssets.size} files",
            testTag = "workflow_card_assets"
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                WorkflowMiniStat("Vid", "$videoCount", palette.accentPrimary, Modifier.weight(1f))
                WorkflowMiniStat("Img", "$imageCount", palette.accentSecondary, Modifier.weight(1f))
                WorkflowMiniStat("Aud", "$audioCount", palette.accentTertiary, Modifier.weight(1f))
                WorkflowMiniStat("3D", "$model3dCount", Color(0xFF40C4FFL), Modifier.weight(1f))
            }
            OutlinedButton(
                onClick = { onOpenFocusedTool(ActiveFocusedTool.ASSET_MANAGER) },
                shape = uiConfig.buttonShape,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 40.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("workflow_open_assets_btn")
            ) {
                Text("Manage Project Assets", fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // 6. Missing Asset Relinking
        val relinkAccent = if (missingCount > 0) palette.danger else palette.success
        WorkflowSectionCard(
            title = "Missing Asset Relink",
            icon = if (missingCount > 0) Icons.Default.BrokenImage else Icons.Default.CheckCircle,
            accent = relinkAccent,
            badgeText = if (missingCount > 0) "$missingCount broken" else "All linked",
            testTag = "workflow_card_relink"
        ) {
            Text(
                text = relinkReport ?: if (missingCount > 0) {
                    "$missingCount media reference(s) could not be resolved on disk."
                } else {
                    "Every referenced media file in this project is connected."
                },
                color = palette.textSecondary,
                fontSize = 10.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Button(
                    onClick = { viewModel.autoRelinkMissingAssets(context) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (missingCount > 0) palette.danger else palette.accentPrimary,
                        contentColor = Color.White
                    ),
                    shape = uiConfig.buttonShape,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("workflow_auto_relink_btn")
                ) {
                    Icon(Icons.Default.Link, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Auto-Relink", fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onOpenFocusedTool(ActiveFocusedTool.RELINK_MISSING) },
                    shape = uiConfig.buttonShape,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 40.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("workflow_pick_relink_btn")
                ) {
                    Text("Pick File", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun WorkflowSectionCard(
    title: String,
    icon: ImageVector,
    accent: Color,
    badgeText: String,
    testTag: String,
    content: @Composable () -> Unit
) {
    val palette = studioPalette()
    val uiConfig = studioUiConfig()
    Surface(
        color = palette.cardBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(uiConfig.uiStyle.borderWidthDp.dp, palette.border),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(9.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = title,
                        color = palette.textPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                WorkflowBadge(text = badgeText, accent = accent)
            }
            content()
        }
    }
}

@Composable
private fun WorkflowBadge(
    text: String,
    accent: Color
) {
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
    ) {
        Text(
            text = text,
            color = accent,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun WorkflowMiniStat(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    val palette = studioPalette()
    Surface(
        color = palette.surfaceVariant,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 4.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                color = accent,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
            Text(
                text = label,
                color = palette.textMuted,
                fontSize = 8.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
