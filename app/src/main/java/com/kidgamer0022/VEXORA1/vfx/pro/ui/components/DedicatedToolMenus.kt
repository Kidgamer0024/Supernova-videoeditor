package com.kidgamer0022.VEXORA1.vfx.pro.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kidgamer0022.VEXORA1.vfx.pro.engine.AudioDspEngine
import com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectAssetScanner
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType
import com.kidgamer0022.VEXORA1.vfx.pro.model.Studio3DSceneObject
import com.kidgamer0022.VEXORA1.vfx.pro.ui.EditorViewModel
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.audio.AudioDuckingDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.audio.AudioEnvelopeDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.audio.AudioEqualizerDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.audio.AudioNoiseGateDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.audio.AudioPanningDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.audio.AudioPitchShiftDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.audio.AudioReverbEchoDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.audio.BeatVisualizerDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.studio3d.CameraDof3DDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.studio3d.EnvironmentMap3DDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.studio3d.ModelLod3DDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.studio3d.RigControls3DDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.studio3d.SceneHierarchySearchDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.studio3d.Skeleton3DEditorDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.video.ChromaKeyDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.video.ClipMarkersDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.video.ComparisonModeDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.video.FreezeFrameDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.video.MultiCameraDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.video.NestedCompositionDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.video.ReverseClipDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.video.SceneDetectionDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.video.SeamlessLoopDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.video.StabilizationDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.workflow.BatchExportDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.workflow.MissingAssetRelinkDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.workflow.ProjectAssetManagerDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.workflow.ProjectTemplatesDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.workflow.RenderQueueDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.workflow.VersionHistoryDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import java.io.File

enum class ActiveFocusedTool {
    // Video Editing (10)
    STABILIZATION,
    MULTI_CAMERA,
    SEAMLESS_LOOP,
    CHROMA_KEY,
    COMPARISON_MODE,
    CLIP_MARKERS,
    FREEZE_FRAME,
    REVERSE_CLIP,
    NESTED_COMP,
    SCENE_DETECTION,
    // Audio Editing (8)
    AUDIO_EQ,
    AUDIO_DUCKING,
    AUDIO_REVERB_ECHO,
    AUDIO_PANNING,
    AUDIO_NOISE_GATE,
    AUDIO_PITCH_SHIFT,
    AUDIO_ENVELOPE,
    BEAT_VISUALIZER,
    // 3D Studio (6)
    SKELETON_3D,
    RIG_CONTROLS_3D,
    HIERARCHY_SEARCH_3D,
    ENV_MAP_3D,
    CAMERA_DOF_3D,
    MODEL_LOD_3D,
    // Workflow (6)
    VERSION_HISTORY,
    PROJECT_TEMPLATES,
    BATCH_EXPORT,
    RENDER_QUEUE,
    ASSET_MANAGER,
    RELINK_MISSING
}

/**
 * Four separate categorized dropdown menus (Video, Audio, 3D Pro, Workflow).
 * Selecting any item opens ONLY that single tool's dedicated focused dialog.
 */
@Composable
fun DedicatedToolMenuStrip(
    onOpenTool: (ActiveFocusedTool) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = studioPalette()
    var openCategory by remember { mutableStateOf<String?>(null) }

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item {
            CategoryMenuButton(
                label = "Video Tools",
                icon = Icons.Default.AutoFixHigh,
                accent = palette.accentPrimary,
                expanded = openCategory == "video",
                testTag = "menu_cat_video",
                onToggle = { openCategory = if (openCategory == "video") null else "video" },
                onDismiss = { if (openCategory == "video") openCategory = null },
                items = listOf(
                    "Video Stabilization" to ActiveFocusedTool.STABILIZATION,
                    "Multi-Camera Sync" to ActiveFocusedTool.MULTI_CAMERA,
                    "Seamless Loop Creator" to ActiveFocusedTool.SEAMLESS_LOOP,
                    "Advanced Chroma Key" to ActiveFocusedTool.CHROMA_KEY,
                    "Video Comparison Mode" to ActiveFocusedTool.COMPARISON_MODE,
                    "Clip Markers" to ActiveFocusedTool.CLIP_MARKERS,
                    "Freeze Frame" to ActiveFocusedTool.FREEZE_FRAME,
                    "Reverse Video" to ActiveFocusedTool.REVERSE_CLIP,
                    "Nested Compositions" to ActiveFocusedTool.NESTED_COMP,
                    "Scene Detection" to ActiveFocusedTool.SCENE_DETECTION
                ),
                onPick = {
                    openCategory = null
                    onOpenTool(it)
                }
            )
        }
        item {
            CategoryMenuButton(
                label = "Audio FX",
                icon = Icons.Default.Equalizer,
                accent = palette.accentSecondary,
                expanded = openCategory == "audio",
                testTag = "menu_cat_audio",
                onToggle = { openCategory = if (openCategory == "audio") null else "audio" },
                onDismiss = { if (openCategory == "audio") openCategory = null },
                items = listOf(
                    "Audio Equalizer" to ActiveFocusedTool.AUDIO_EQ,
                    "Audio Ducking" to ActiveFocusedTool.AUDIO_DUCKING,
                    "Reverb & Echo" to ActiveFocusedTool.AUDIO_REVERB_ECHO,
                    "Audio Panning" to ActiveFocusedTool.AUDIO_PANNING,
                    "Noise Gate" to ActiveFocusedTool.AUDIO_NOISE_GATE,
                    "Pitch Shifting" to ActiveFocusedTool.AUDIO_PITCH_SHIFT,
                    "Volume Envelope" to ActiveFocusedTool.AUDIO_ENVELOPE,
                    "Beat Visualizer" to ActiveFocusedTool.BEAT_VISUALIZER
                ),
                onPick = {
                    openCategory = null
                    onOpenTool(it)
                }
            )
        }
        item {
            CategoryMenuButton(
                label = "3D Pro",
                icon = Icons.Default.ViewInAr,
                accent = Color(0xFF40C4FFL),
                expanded = openCategory == "3d",
                testTag = "menu_cat_3d",
                onToggle = { openCategory = if (openCategory == "3d") null else "3d" },
                onDismiss = { if (openCategory == "3d") openCategory = null },
                items = listOf(
                    "Skeleton Editor" to ActiveFocusedTool.SKELETON_3D,
                    "Rig & IK Controls" to ActiveFocusedTool.RIG_CONTROLS_3D,
                    "Scene Hierarchy Search" to ActiveFocusedTool.HIERARCHY_SEARCH_3D,
                    "Environment Maps (HDR)" to ActiveFocusedTool.ENV_MAP_3D,
                    "Camera Depth of Field" to ActiveFocusedTool.CAMERA_DOF_3D,
                    "Model LOD System" to ActiveFocusedTool.MODEL_LOD_3D
                ),
                onPick = {
                    openCategory = null
                    onOpenTool(it)
                }
            )
        }
        item {
            CategoryMenuButton(
                label = "Workflow",
                icon = Icons.Default.FolderOpen,
                accent = palette.accentTertiary,
                expanded = openCategory == "workflow",
                testTag = "menu_cat_workflow",
                onToggle = { openCategory = if (openCategory == "workflow") null else "workflow" },
                onDismiss = { if (openCategory == "workflow") openCategory = null },
                items = listOf(
                    "Version History" to ActiveFocusedTool.VERSION_HISTORY,
                    "Project Templates" to ActiveFocusedTool.PROJECT_TEMPLATES,
                    "Batch Export" to ActiveFocusedTool.BATCH_EXPORT,
                    "Render Queue" to ActiveFocusedTool.RENDER_QUEUE,
                    "Project Asset Manager" to ActiveFocusedTool.ASSET_MANAGER,
                    "Relink Missing Assets" to ActiveFocusedTool.RELINK_MISSING
                ),
                onPick = {
                    openCategory = null
                    onOpenTool(it)
                }
            )
        }
    }
}

@Composable
private fun CategoryMenuButton(
    label: String,
    icon: ImageVector,
    accent: Color,
    expanded: Boolean,
    testTag: String,
    onToggle: () -> Unit,
    onDismiss: () -> Unit,
    items: List<Pair<String, ActiveFocusedTool>>,
    onPick: (ActiveFocusedTool) -> Unit
) {
    val palette = studioPalette()
    Box {
        Surface(
            color = if (expanded) accent.copy(alpha = 0.18f) else palette.cardBg,
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, if (expanded) accent else palette.border),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onToggle)
                .testTag(testTag)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(icon, contentDescription = label, tint = accent, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(5.dp))
                Text(label, color = palette.textPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = palette.textSecondary, modifier = Modifier.size(16.dp))
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = onDismiss,
            modifier = Modifier.background(palette.surface)
        ) {
            items.forEach { (itemLabel, tool) ->
                DropdownMenuItem(
                    text = {
                        Text(itemLabel, color = palette.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    },
                    onClick = { onPick(tool) },
                    modifier = Modifier.testTag("tool_item_${tool.name.lowercase()}")
                )
            }
        }
    }
}

@Composable
fun DedicatedToolDialogHost(
    activeTool: ActiveFocusedTool?,
    viewModel: EditorViewModel,
    onSelectTool: (ActiveFocusedTool?) -> Unit
) {
    if (activeTool == null) return
    val context = LocalContext.current
    val project by viewModel.currentProject.collectAsStateWithLifecycle()
    val allProjects by viewModel.allProjects.collectAsStateWithLifecycle()
    val selectedClipId by viewModel.selectedClipId.collectAsStateWithLifecycle()
    val playheadMs by viewModel.playbackEngine.currentTimeMs.collectAsStateWithLifecycle()
    val comparisonMode by viewModel.comparisonMode.collectAsStateWithLifecycle()
    val comparisonSplit by viewModel.comparisonSplitFraction.collectAsStateWithLifecycle()
    val batchQueue by viewModel.batchExportQueue.collectAsStateWithLifecycle()
    val isBatchRunning by viewModel.isBatchExporting.collectAsStateWithLifecycle()
    val versions by viewModel.projectVersions.collectAsStateWithLifecycle()
    val relinkReport by viewModel.lastRelinkReport.collectAsStateWithLifecycle()

    val dismiss = { onSelectTool(null) }
    val allClips = remember(project) { project.tracks.flatMap { it.clips } }
    val selectedClip = remember(project, selectedClipId) {
        selectedClipId?.let { project.findClip(it) }
    }
    val videoTarget = selectedClip ?: allClips.firstOrNull { it.type == ClipType.VIDEO_SAMPLE } ?: allClips.firstOrNull()
    val audioTarget = selectedClip?.takeIf { it.type == ClipType.AUDIO || !it.mediaUri.isNullOrBlank() }
        ?: allClips.firstOrNull { it.type == ClipType.AUDIO }
        ?: allClips.firstOrNull { it.type == ClipType.VIDEO_SAMPLE }
    val model3dTarget = selectedClip?.takeIf { it.type == ClipType.MODEL_3D }
        ?: allClips.firstOrNull { it.type == ClipType.MODEL_3D }

    LaunchedEffect(activeTool, project.id) {
        if (activeTool == ActiveFocusedTool.VERSION_HISTORY) {
            viewModel.refreshProjectVersions(context)
        }
    }

    when (activeTool) {
        // ── Video Tools ──
        ActiveFocusedTool.STABILIZATION -> if (videoTarget != null) {
            StabilizationDialog(
                clip = videoTarget,
                onApply = { viewModel.updateClipStabilization(videoTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.MULTI_CAMERA -> if (videoTarget != null) {
            MultiCameraDialog(
                clip = videoTarget,
                onUpdateMultiCam = { viewModel.updateClipMultiCam(videoTarget.id, it) },
                onCutToAngleAtPlayhead = { idx -> viewModel.cutMultiCamAtPlayhead(videoTarget.id, idx) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.SEAMLESS_LOOP -> if (videoTarget != null) {
            SeamlessLoopDialog(
                clip = videoTarget,
                onCreateLoop = { xfade, bounce, cycles ->
                    viewModel.createSeamlessLoopForClip(videoTarget.id, xfade, bounce, cycles)
                },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.CHROMA_KEY -> if (videoTarget != null) {
            ChromaKeyDialog(
                clip = videoTarget,
                onApply = { viewModel.updateClipChromaKey(videoTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.COMPARISON_MODE -> {
            ComparisonModeDialog(
                currentMode = comparisonMode,
                splitFraction = comparisonSplit,
                onChangeMode = viewModel::setComparisonMode,
                onChangeSplit = viewModel::setComparisonSplitFraction,
                onDismiss = dismiss
            )
        }

        ActiveFocusedTool.CLIP_MARKERS -> if (videoTarget != null) {
            ClipMarkersDialog(
                clip = videoTarget,
                playheadMs = playheadMs,
                onUpdateMarkers = { viewModel.updateClipMarkers(videoTarget.id, it) },
                onJumpToMs = { viewModel.playbackEngine.seek(it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.FREEZE_FRAME -> if (videoTarget != null) {
            FreezeFrameDialog(
                clip = videoTarget,
                playheadMs = playheadMs,
                onInsertFreezeFrame = { dur -> viewModel.insertFreezeFrameForClip(videoTarget.id, dur) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.REVERSE_CLIP -> if (videoTarget != null) {
            ReverseClipDialog(
                clip = videoTarget,
                onToggleReverse = { rev -> viewModel.setClipReversed(videoTarget.id, rev) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.NESTED_COMP -> {
            NestedCompositionDialog(
                currentProject = project,
                allProjects = allProjects,
                onInsertProjectAsNestedComp = { viewModel.insertNestedComposition(it) },
                onSaveCurrentAsNestedComp = { viewModel.saveCurrentAsNestedComposition(it) },
                onDismiss = dismiss
            )
        }

        ActiveFocusedTool.SCENE_DETECTION -> if (videoTarget != null) {
            SceneDetectionDialog(
                clip = videoTarget,
                onSplitAtTimestamps = { cuts -> viewModel.splitClipAtTimestamps(videoTarget.id, cuts) },
                onDismiss = dismiss
            )
        } else dismiss()

        // ── Audio Tools ──
        ActiveFocusedTool.AUDIO_EQ -> if (audioTarget != null) {
            AudioEqualizerDialog(
                clip = audioTarget,
                onApply = { viewModel.updateClipAudioProcessing(audioTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.AUDIO_DUCKING -> if (audioTarget != null) {
            val triggerCount = allClips.count { AudioDspEngine.isClipVoiceTrigger(it) }
            AudioDuckingDialog(
                clip = audioTarget,
                voiceTriggerCount = triggerCount,
                onApply = { viewModel.updateClipAudioProcessing(audioTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.AUDIO_REVERB_ECHO -> if (audioTarget != null) {
            AudioReverbEchoDialog(
                clip = audioTarget,
                onApply = { viewModel.updateClipAudioProcessing(audioTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.AUDIO_PANNING -> if (audioTarget != null) {
            AudioPanningDialog(
                clip = audioTarget,
                onApply = { viewModel.updateClipAudioProcessing(audioTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.AUDIO_NOISE_GATE -> if (audioTarget != null) {
            AudioNoiseGateDialog(
                clip = audioTarget,
                onApply = { viewModel.updateClipAudioProcessing(audioTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.AUDIO_PITCH_SHIFT -> if (audioTarget != null) {
            AudioPitchShiftDialog(
                clip = audioTarget,
                onApply = { viewModel.updateClipAudioProcessing(audioTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.AUDIO_ENVELOPE -> if (audioTarget != null) {
            AudioEnvelopeDialog(
                clip = audioTarget,
                onApply = { viewModel.updateClipAudioProcessing(audioTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.BEAT_VISUALIZER -> {
            val existingBeat = selectedClip?.takeIf { it.type == ClipType.BEAT_VISUALIZER }
            val audioClips = allClips.filter { it.type == ClipType.AUDIO }
            BeatVisualizerDialog(
                initialConfig = existingBeat?.beatVisualizerConfig,
                audioClips = audioClips,
                onApply = { viewModel.addOrUpdateBeatVisualizer(it, existingBeat?.id) },
                onDismiss = dismiss
            )
        }

        // ── 3D Studio Tools ──
        ActiveFocusedTool.SKELETON_3D -> if (model3dTarget != null) {
            Skeleton3DEditorDialog(
                initialBones = model3dTarget.model3dConfig?.skeleton.orEmpty(),
                onApply = { viewModel.updateClipSkeleton(model3dTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.RIG_CONTROLS_3D -> if (model3dTarget != null) {
            RigControls3DDialog(
                initialBones = model3dTarget.model3dConfig?.skeleton.orEmpty(),
                onApplyPose = { viewModel.updateClipSkeleton(model3dTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.HIERARCHY_SEARCH_3D -> {
            val sceneObjs = remember(allClips) {
                allClips.filter { it.type == ClipType.MODEL_3D }.map { c ->
                    Studio3DSceneObject(
                        id = c.id,
                        name = c.title,
                        config = c.model3dConfig ?: com.kidgamer0022.VEXORA1.vfx.pro.model.Model3DConfig(),
                        isVisible = true
                    )
                }
            }
            SceneHierarchySearchDialog(
                objects = sceneObjs,
                selectedObjectId = selectedClipId,
                onSelectObject = { viewModel.selectClip(it) },
                onToggleVisibility = { /* timeline tracks control visibility */ },
                onDismiss = dismiss
            )
        }

        ActiveFocusedTool.ENV_MAP_3D -> if (model3dTarget != null) {
            EnvironmentMap3DDialog(
                initialConfig = model3dTarget.model3dConfig?.envMap,
                onApply = { viewModel.updateClipEnvMap(model3dTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.CAMERA_DOF_3D -> if (model3dTarget != null) {
            CameraDof3DDialog(
                initialConfig = model3dTarget.model3dConfig?.cameraDof,
                onApply = { viewModel.updateClipCameraDof(model3dTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        ActiveFocusedTool.MODEL_LOD_3D -> if (model3dTarget != null) {
            val faces = remember(model3dTarget.model3dConfig) {
                val cfg = model3dTarget.model3dConfig
                if (cfg != null) {
                    when (cfg.source) {
                        com.kidgamer0022.VEXORA1.vfx.pro.model.Model3DSource.LIBRARY_MODEL ->
                            com.kidgamer0022.VEXORA1.vfx.pro.engine.Mesh3DParser.buildLibraryMesh(cfg.libraryModel, cfg.extrusionDepth).faces.size
                        com.kidgamer0022.VEXORA1.vfx.pro.model.Model3DSource.IMAGE_PLANE ->
                            com.kidgamer0022.VEXORA1.vfx.pro.engine.Mesh3DParser.buildImagePlaneMesh(cfg.extrusionDepth).faces.size
                        else ->
                            com.kidgamer0022.VEXORA1.vfx.pro.engine.Mesh3DParser.buildPrimitiveMesh(cfg.primitiveShape, cfg.extrusionDepth).faces.size
                    }
                } else 24
            }
            ModelLod3DDialog(
                initialConfig = model3dTarget.model3dConfig?.lodSystem,
                originalFaceCount = faces,
                onApply = { viewModel.updateClipLodSystem(model3dTarget.id, it) },
                onDismiss = dismiss
            )
        } else dismiss()

        // ── Workflow Tools ──
        ActiveFocusedTool.VERSION_HISTORY -> {
            VersionHistoryDialog(
                projectTitle = project.title,
                snapshots = versions,
                onCreateSnapshot = { lbl -> viewModel.saveProjectVersionSnapshot(context, lbl) },
                onRestoreSnapshot = { snap -> viewModel.restoreProjectVersionSnapshot(context, snap) },
                onDeleteSnapshot = { id -> viewModel.deleteProjectVersionSnapshot(context, id) },
                onDismiss = dismiss
            )
        }

        ActiveFocusedTool.PROJECT_TEMPLATES -> {
            ProjectTemplatesDialog(
                onCreateFromTemplate = { viewModel.createFromTemplateSpec(it) },
                onDismiss = dismiss
            )
        }

        ActiveFocusedTool.BATCH_EXPORT -> {
            BatchExportDialog(
                projects = allProjects.ifEmpty { listOf(project) },
                currentProjectId = project.id,
                onEnqueueBatch = { ids, res, fr, br ->
                    viewModel.enqueueBatchProjects(ids, res, fr, br)
                    onSelectTool(ActiveFocusedTool.RENDER_QUEUE)
                },
                onDismiss = dismiss
            )
        }

        ActiveFocusedTool.RENDER_QUEUE -> {
            RenderQueueDialog(
                jobs = batchQueue,
                isRunning = isBatchRunning,
                onStartQueue = { viewModel.runBatchExportQueue(context) },
                onPauseQueue = { viewModel.pauseBatchExportQueue() },
                onRetryFailed = { viewModel.retryFailedBatchJobs() },
                onRemoveJob = { viewModel.removeBatchJob(it) },
                onClearCompleted = { viewModel.clearCompletedBatchJobs() },
                onShareOutput = { path ->
                    runCatching {
                        val file = File(path)
                        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "video/mp4"
                            putExtra(Intent.EXTRA_STREAM, uri)
                            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                        }
                        context.startActivity(Intent.createChooser(intent, "Share Exported Video"))
                    }
                },
                onOpenBatchExport = { onSelectTool(ActiveFocusedTool.BATCH_EXPORT) },
                onDismiss = dismiss
            )
        }

        ActiveFocusedTool.ASSET_MANAGER -> {
            val scanned = remember(project) { ProjectAssetScanner.scanProject(context, project) }
            ProjectAssetManagerDialog(
                assets = scanned,
                onJumpToClip = { viewModel.selectClip(it) },
                onOpenRelinker = { onSelectTool(ActiveFocusedTool.RELINK_MISSING) },
                onDismiss = dismiss
            )
        }

        ActiveFocusedTool.RELINK_MISSING -> {
            val missing = remember(project) { ProjectAssetScanner.scanProject(context, project).filter { it.isMissing } }
            MissingAssetRelinkDialog(
                missingAssets = missing,
                lastReportText = relinkReport,
                onAutoRelinkAll = { viewModel.autoRelinkMissingAssets(context) },
                onManualRelink = { old, new -> viewModel.relinkSingleAsset(old, new) },
                onDismiss = dismiss
            )
        }
    }
}
