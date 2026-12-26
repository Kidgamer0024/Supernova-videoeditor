package com.kidgamer0022.VEXORA1.vfx.pro.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.kidgamer0022.VEXORA1.vfx.pro.data.EditorUiMode
import com.kidgamer0022.VEXORA1.vfx.pro.data.StudioSettingsManager
import com.kidgamer0022.VEXORA1.vfx.pro.engine.TimelineAudioPlayer
import com.kidgamer0022.VEXORA1.vfx.pro.model.AnimatableProperty
import com.kidgamer0022.VEXORA1.vfx.pro.model.AspectRatio
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType
import com.kidgamer0022.VEXORA1.vfx.pro.model.ColorGradingSettings
import com.kidgamer0022.VEXORA1.vfx.pro.model.ExportResolution
import com.kidgamer0022.VEXORA1.vfx.pro.model.TrackType
import com.kidgamer0022.VEXORA1.vfx.pro.ui.EditorToolTab
import com.kidgamer0022.VEXORA1.vfx.pro.ui.EditorViewModel
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ActiveFocusedTool
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.Add3DModelDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.AddLayerDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.AddLayerTab
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.AddSidePanelTool
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.AdjustmentLayerEditDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.AiColorizeDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.AiCreatorSuiteDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.AiSuiteTab
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.CameraTrackerPanel
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ClipAnimationsDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ClipOutlineDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ClipSpeedPanel
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ClipVolumeDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ColorGradingMainPanel
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.EditorBottomBar
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.EditorDockOption
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.EffectLibraryDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ExportRenderDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.AnimatedBgLayerEditDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.CameraRigEditDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.GradientLayerEditDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.KeyframeGraphEditor
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.LayoutConfigDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.LightStudioEditDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.MaskingToolEditor
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.NullObjectEditDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ShapeLayerEditDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.isQuickEditableLayer
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.Model3DEditorPanel
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.MoveTransformPanel
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.OpticalFiltersDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ProHubTab
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ProStudioHubDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ProfessionalTopWorkstationBar
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ProfessionalWorkspace
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ProjectVideoSettingsDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.RigOptionsPanel
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ScopesVisualizer
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.SettingsDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.SplitIntoPartsDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TextEditorPanel
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TextToSpeechSheet
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ThemePickerDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TimelineView
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TransitionsPanelDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.UpscaleResolutionDialog
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.VideoLibrarySheet
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.VideoMonitorCanvas
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.VoiceOverRecordSheet
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.StudioWallpaperBackdrop
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.ThemeManager
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette
import com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioUiConfig

@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    modifier: Modifier = Modifier,
    onNavigateToLanding: (() -> Unit)? = null
) {
    if (onNavigateToLanding != null) {
        androidx.activity.compose.BackHandler {
            onNavigateToLanding()
        }
    }
    val project by viewModel.currentProject.collectAsState()
    val allProjects by viewModel.allProjects.collectAsState()
    val isPlaying by viewModel.playbackEngine.isPlaying.collectAsState()

    val selectedClipId by viewModel.selectedClipId.collectAsState()
    val selectedEffectId by viewModel.selectedEffectId.collectAsState()
    val selectedMaskId by viewModel.selectedMaskId.collectAsState()
    val isMaskCanvasDragEnabled by viewModel.isMaskCanvasDragEnabled.collectAsState()
    val activeToolTab by viewModel.activeToolTab.collectAsState()
    val activeProperty by viewModel.activeProperty.collectAsState()
    val isEffectsAndElementsSelected by viewModel.isEffectsAndElementsKeyframeSelected.collectAsState()

    val showScopes by viewModel.showScopes.collectAsState()
    val selectedScope by viewModel.selectedScope.collectAsState()
    val showExportDialog by viewModel.showExportDialog.collectAsState()
    val comparisonMode by viewModel.comparisonMode.collectAsState()
    val comparisonSplitFraction by viewModel.comparisonSplitFraction.collectAsState()
    var activeFocusedTool by remember { mutableStateOf<com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ActiveFocusedTool?>(null) }
    val showAddLayerDialog by viewModel.showAddLayerDialog.collectAsState()
    val initialAddLayerTab by viewModel.initialAddLayerTab.collectAsState()
    val initialAddSideTool by viewModel.initialAddSideTool.collectAsState()
    val isScalePositionLocked by viewModel.isScalePositionLocked.collectAsState()
    val isZPositionLocked by viewModel.isZPositionLocked.collectAsState()
    val isRotatePositionLocked by viewModel.isRotatePositionLocked.collectAsState()
    val lightStudioEditingClipId by viewModel.lightStudioEditingClipId.collectAsState()
    val giphyStickers by viewModel.giphyStickers.collectAsState()
    val isGiphyStickersLoading by viewModel.isGiphyStickersLoading.collectAsState()
    val giphyStickersError by viewModel.giphyStickersError.collectAsState()
    val giphyGifs by viewModel.giphyGifs.collectAsState()
    val isGiphyGifsLoading by viewModel.isGiphyGifsLoading.collectAsState()
    val giphyGifsError by viewModel.giphyGifsError.collectAsState()
    val giphyDownloadingIds by viewModel.giphyDownloadingIds.collectAsState()
    val showProjectPicker by viewModel.showProjectPicker.collectAsState()

    val isPlayingMusicPreview by viewModel.audioSynthesizerEngine.isPlayingPreview.collectAsState()
    val currentMusicPreviewTrackId by viewModel.audioSynthesizerEngine.currentTrackId.collectAsState()

    val isAiProcessing by viewModel.isAiProcessing.collectAsState()
    val aiStatusMessage by viewModel.aiStatusMessage.collectAsState()
    val aiSuccessFeedback by viewModel.aiSuccessFeedback.collectAsState()
    val showAiColorizeDialog by viewModel.showAiColorizeDialog.collectAsState()

    val showEffectLibrarySheet by viewModel.showEffectLibrarySheet.collectAsState()
    val initialEffectCategory by viewModel.initialEffectCategory.collectAsState()
    val favoriteEffectIds by viewModel.favoriteEffectIds.collectAsState()
    val showLayoutDialog by viewModel.showLayoutDialog.collectAsState()
    val showSplitPartsDialog by viewModel.showSplitPartsDialog.collectAsState()
    val showUpscaleDialog by viewModel.showUpscaleDialog.collectAsState()
    val showVolumeDialog by viewModel.showVolumeDialog.collectAsState()
    val showAnimationsDialog by viewModel.showAnimationsDialog.collectAsState()
    val showFiltersDialog by viewModel.showFiltersDialog.collectAsState()
    val newgroundsTracks by viewModel.newgroundsTracks.collectAsState()
    val isNewgroundsLoading by viewModel.isNewgroundsLoading.collectAsState()
    val newgroundsError by viewModel.newgroundsError.collectAsState()
    val newgroundsDownloadingProgress by viewModel.newgroundsDownloadingProgress.collectAsState()
    val downloadedNewgroundsUris by viewModel.downloadedNewgroundsUris.collectAsState()

    var showAdd3DModelDialog by remember { mutableStateOf(false) }
    var showThemePicker by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }
    var showVideoSettingsDialog by remember { mutableStateOf(false) }
    var showOutlineDialog by remember { mutableStateOf(false) }
    var showVideoLibrarySheet by remember { mutableStateOf(false) }
    var activeProHubTab by remember { mutableStateOf<ProHubTab?>(null) }
    var activeAiSuiteTab by remember { mutableStateOf<AiSuiteTab?>(null) }
    var editingLayerClipId by remember { mutableStateOf<String?>(null) }
    var showInlineFxOptions by remember { mutableStateOf(false) }

    val openLayerEditDialog: (String) -> Unit = { clipId ->
        val target = project.findClip(clipId)
        if (target != null) {
            viewModel.selectClip(target.id)
            when {
                target.type == ClipType.LIGHT -> viewModel.openLightStudioForClip(target.id)
                target.type == ClipType.NULL_OBJECT ||
                    target.type == ClipType.CAMERA ||
                    target.type == ClipType.SHAPE ||
                    target.type == ClipType.ADJUSTMENT ||
                    target.type == ClipType.GRADIENT ||
                    target.isAnimatedBackgroundClip() -> editingLayerClipId = target.id
                else -> Unit
            }
        }
    }

    val showVoiceOverSheet by viewModel.showVoiceOverSheet.collectAsState()
    val showTextToSpeechSheet by viewModel.showTextToSpeechSheet.collectAsState()
    val studioSettings by StudioSettingsManager.settings.collectAsStateWithLifecycle()
    val isSimpleUi = studioSettings.editorUiMode == EditorUiMode.SIMPLE
    val isProfessionalUi = studioSettings.editorUiMode == EditorUiMode.PROFESSIONAL
    val visibleToolTabs = remember(isSimpleUi) {
        if (isSimpleUi) {
            listOf(
                EditorToolTab.TIMELINE,
                EditorToolTab.TRANSFORM,
                EditorToolTab.MASKING,
                EditorToolTab.SPEED,
                EditorToolTab.COLOR_GRADING
            )
        } else {
            EditorToolTab.entries.toList()
        }
    }
    LaunchedEffect(isSimpleUi, activeToolTab) {
        if (isSimpleUi && activeToolTab !in visibleToolTabs) {
            viewModel.setToolTab(EditorToolTab.TIMELINE)
        }
    }
    val currentTheme by ThemeManager.currentTheme.collectAsStateWithLifecycle()
    val activeThemeName by ThemeManager.activeThemeName.collectAsStateWithLifecycle()
    val palette = studioPalette()
    val uiConfig = studioUiConfig()

    val canUndo by viewModel.canUndo.collectAsState()
    val canRedo by viewModel.canRedo.collectAsState()
    val lastUndoDesc by viewModel.lastUndoDescription.collectAsState()
    val lastRedoDesc by viewModel.lastRedoDescription.collectAsState()
    val undoToastMessage by viewModel.undoToastMessage.collectAsState()

    val playbackSpeed by viewModel.playbackEngine.playbackSpeed.collectAsState()
    val isCameraTracking by viewModel.isCameraTracking.collectAsState()
    val cameraTrackingStatus by viewModel.cameraTrackingStatus.collectAsState()
    val isMagneticSnapEnabled by viewModel.isMagneticSnapEnabled.collectAsState()
    val ramPreviewEnabled by viewModel.ramPreviewEnabled.collectAsState()
    val ramCacheProgress by viewModel.ramCacheProgress.collectAsState()
    val useProxies by viewModel.useProxies.collectAsState()
    val transitionEditingClipId by viewModel.transitionEditingClipId.collectAsState()
    val exportPresets by viewModel.exportPresets.collectAsState()
    val batchExportQueue by viewModel.batchExportQueue.collectAsState()
    val isBatchExporting by viewModel.isBatchExporting.collectAsState()
    val hardwareAccelerationEnabled by viewModel.hardwareAccelerationEnabled.collectAsState()
    val previewRenderScale by viewModel.previewRenderScale.collectAsState()
    val pipelineTelemetry by viewModel.pipelineTelemetry.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current

    DisposableEffect(isProfessionalUi, context) {
        val activity = context.findEditorActivity()
        activity?.requestedOrientation = if (isProfessionalUi) {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    val timelineAudioPlayer = remember(context) { TimelineAudioPlayer(context) }
    DisposableEffect(timelineAudioPlayer) {
        onDispose {
            timelineAudioPlayer.shutdown()
        }
    }
    LaunchedEffect(timelineAudioPlayer, isPlaying, project, playbackSpeed) {
        if (isPlaying) {
            while (true) {
                timelineAudioPlayer.syncAsync(
                    project = project,
                    isPlaying = true,
                    currentTimeMs = viewModel.playbackEngine.currentTimeMs.value,
                    globalSpeed = playbackSpeed
                )
                kotlinx.coroutines.delay(90L)
            }
        } else {
            viewModel.playbackEngine.currentTimeMs.collect { pausedTimeMs ->
                timelineAudioPlayer.syncAsync(
                    project = project,
                    isPlaying = false,
                    currentTimeMs = pausedTimeMs,
                    globalSpeed = playbackSpeed
                )
            }
        }
    }

    val resolvedTargetClipId = viewModel.resolveTargetClipId()
    val resolvedTargetClip = resolvedTargetClipId?.let { project.findClip(it) }
    val selectedClip = selectedClipId?.let { project.findClip(it) }

    LaunchedEffect(undoToastMessage) {
        val currentMsg = undoToastMessage
        if (currentMsg != null) {
            val isErr = currentMsg.contains("failed", ignoreCase = true) ||
                currentMsg.contains("error", ignoreCase = true)
            kotlinx.coroutines.delay(if (isErr) 4500L else 2200L)
            viewModel.clearUndoToast()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        StudioWallpaperBackdrop()
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color.Transparent,
            bottomBar = {
                val showBottomDock = !isProfessionalUi || selectedClip != null || selectedEffectId != null
                AnimatedVisibility(visible = showBottomDock) {
                    val dockClipLocalMs = selectedClip?.let {
                        (viewModel.playbackEngine.currentTimeMs.value - it.startTimeMs).coerceIn(0L, it.durationMs.coerceAtLeast(1L))
                    } ?: 0L
                    EditorBottomBar(
                        hasSelectedClip = selectedClip != null,
                        selectedClipType = selectedClip?.type,
                        selectedClipIsQuickEditable = selectedClip?.isQuickEditableLayer() == true,
                        activeClipEffects = selectedClip?.effects.orEmpty(),
                        selectedEffectId = selectedEffectId,
                        clipLocalMs = dockClipLocalMs,
                        showInlineFxOptions = showInlineFxOptions,
                        onToggleInlineFxOptions = { showInlineFxOptions = it },
                        onSelectEffect = { fxId ->
                            selectedClip?.let { viewModel.selectEffect(it.id, fxId) }
                        },
                        onUpdateEffect = { viewModel.updateEffect(it) },
                        onToggleEffectOptionKeyframe = { fxId, key ->
                            selectedClip?.let { viewModel.toggleEffectOptionKeyframe(it.id, fxId, key) }
                        },
                        onToggleAllEffectKeyframes = { fxId ->
                            selectedClip?.let { viewModel.toggleAllEffectKeyframes(it.id, fxId) }
                        },
                        isSelectedClipLinked = resolvedTargetClip?.isLocked == true,
                        isSelectedClipReversed = selectedClip?.isReversed == true,
                        isTransformActive = activeToolTab == EditorToolTab.TRANSFORM,
                        isMaskActive = activeToolTab == EditorToolTab.MASKING,
                        isOutlineActive = selectedClip?.outlineConfig?.enabled == true,
                        is4kUpscaled = project.resolution == ExportResolution.UHD_4K,
                        isAiProcessing = isAiProcessing,
                        isSimpleMode = isSimpleUi,
                        includeAddButton = !isProfessionalUi,
                        onOptionClick = { option ->
                            when (option) {
                                EditorDockOption.ADD -> viewModel.openAddLayerOnTab(AddLayerTab.MEDIA)
                                EditorDockOption.CLIP_EDIT -> selectedClip?.let { openLayerEditDialog(it.id) }
                                EditorDockOption.CLIP_FX_OPTIONS -> showInlineFxOptions = !showInlineFxOptions
                                EditorDockOption.LINK -> viewModel.toggleSelectedClipLink()
                                EditorDockOption.LAYOUT -> viewModel.setShowLayoutDialog(true)
                                EditorDockOption.REMOVE_BG -> viewModel.applyQuickRemoveBg(context)
                                EditorDockOption.SPLIT_PARTS -> viewModel.setShowSplitPartsDialog(true)
                                EditorDockOption.UPSCALE -> viewModel.setShowUpscaleDialog(true)
                                EditorDockOption.COLORIZE -> viewModel.setToolTab(EditorToolTab.COLOR_GRADING)
                                EditorDockOption.DEPTH_CLOUD -> viewModel.applyCloudDepthPass(context)
                                EditorDockOption.EDIT -> viewModel.setToolTab(EditorToolTab.TIMELINE)
                                EditorDockOption.TEXT -> viewModel.openAddLayerWithSideTool(AddSidePanelTool.TEXT)
                                EditorDockOption.AUDIO -> viewModel.openAddLayerOnTab(AddLayerTab.AUDIO)
                                EditorDockOption.STICKERS -> viewModel.openAddLayerOnTab(AddLayerTab.STICKERS)
                                EditorDockOption.EFFECTS -> viewModel.openEffectLibraryCategory("All")
                                EditorDockOption.CAPTIONS -> viewModel.autoCaptionFromAudioTracks(context = context)
                                EditorDockOption.FILTERS -> viewModel.setShowFiltersDialog(true)

                                // Clip-selected dock actions
                                EditorDockOption.CLIP_SPLIT -> viewModel.splitActiveClipAtPlayhead()
                                EditorDockOption.CLIP_TRANSFORM -> viewModel.setToolTab(EditorToolTab.TRANSFORM)
                                EditorDockOption.CLIP_LAYER_UP -> viewModel.moveSelectedClipLayerUp()
                                EditorDockOption.CLIP_VOLUME -> viewModel.setShowVolumeDialog(true)
                                EditorDockOption.CLIP_ANIMATIONS -> viewModel.setShowAnimationsDialog(true)
                                EditorDockOption.CLIP_EFFECTS -> viewModel.openEffectLibraryCategory("All")
                                EditorDockOption.CLIP_DELETE -> viewModel.deleteSelectedClip()
                                EditorDockOption.CLIP_SPEED -> viewModel.setToolTab(EditorToolTab.SPEED)
                                EditorDockOption.CLIP_CROP -> viewModel.setShowLayoutDialog(true)
                                EditorDockOption.CLIP_MASK -> viewModel.setToolTab(EditorToolTab.MASKING)
                                EditorDockOption.CLIP_OUTLINE -> {
                                    if (selectedClip != null) showOutlineDialog = true
                                }
                                EditorDockOption.CLIP_DUPLICATE -> viewModel.duplicateSelectedClip()
                                EditorDockOption.CLIP_REPLACE -> viewModel.openReplaceClipPicker()
                                EditorDockOption.CLIP_FREEZE -> activeFocusedTool = ActiveFocusedTool.FREEZE_FRAME
                                EditorDockOption.CLIP_REVERSE -> activeFocusedTool = ActiveFocusedTool.REVERSE_CLIP
                                EditorDockOption.CLIP_UNLINK -> viewModel.unlinkSelectedClip()

                                // Video Tools (same single row as Add)
                                EditorDockOption.VIDEO_STABILIZE -> activeFocusedTool = ActiveFocusedTool.STABILIZATION
                                EditorDockOption.VIDEO_MULTICAM -> activeFocusedTool = ActiveFocusedTool.MULTI_CAMERA
                                EditorDockOption.VIDEO_LOOP -> activeFocusedTool = ActiveFocusedTool.SEAMLESS_LOOP
                                EditorDockOption.VIDEO_CHROMA_KEY -> activeFocusedTool = ActiveFocusedTool.CHROMA_KEY
                                EditorDockOption.VIDEO_COMPARE -> activeFocusedTool = ActiveFocusedTool.COMPARISON_MODE
                                EditorDockOption.VIDEO_MARKERS -> activeFocusedTool = ActiveFocusedTool.CLIP_MARKERS
                                EditorDockOption.VIDEO_NESTED_COMP -> activeFocusedTool = ActiveFocusedTool.NESTED_COMP
                                EditorDockOption.VIDEO_SCENE_DETECT -> activeFocusedTool = ActiveFocusedTool.SCENE_DETECTION

                                // Audio FX (same single row as Add when audio clip selected)
                                EditorDockOption.AUDIO_EQ -> activeFocusedTool = ActiveFocusedTool.AUDIO_EQ
                                EditorDockOption.AUDIO_DUCKING -> activeFocusedTool = ActiveFocusedTool.AUDIO_DUCKING
                                EditorDockOption.AUDIO_REVERB -> activeFocusedTool = ActiveFocusedTool.AUDIO_REVERB_ECHO
                                EditorDockOption.AUDIO_PAN -> activeFocusedTool = ActiveFocusedTool.AUDIO_PANNING
                                EditorDockOption.AUDIO_GATE -> activeFocusedTool = ActiveFocusedTool.AUDIO_NOISE_GATE
                                EditorDockOption.AUDIO_PITCH -> activeFocusedTool = ActiveFocusedTool.AUDIO_PITCH_SHIFT
                                EditorDockOption.AUDIO_ENVELOPE -> activeFocusedTool = ActiveFocusedTool.AUDIO_ENVELOPE
                                EditorDockOption.AUDIO_BEAT_VIZ -> activeFocusedTool = ActiveFocusedTool.BEAT_VISUALIZER
                            }
                        }
                    )
                }
            }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(
                    if (isProfessionalUi) {
                        Modifier.windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Horizontal))
                    } else {
                        Modifier
                    }
                )
        ) {
            Column(
                modifier = Modifier.fillMaxSize()
            ) {
            // 1. Studio Top Navigation Bar (Professional obsidian-violet header or Standard studio bar)
            if (isProfessionalUi) {
                ProfessionalTopWorkstationBar(
                    project = project,
                    canUndo = canUndo,
                    canRedo = canRedo,
                    lastUndoDesc = lastUndoDesc,
                    lastRedoDesc = lastRedoDesc,
                    onNavigateToLanding = onNavigateToLanding,
                    onOpenProjectPicker = { viewModel.setShowProjectPicker(true) },
                    onSelectResolution = { viewModel.setProjectResolution(it) },
                    onSelectFrameRate = { viewModel.setProjectFrameRate(it) },
                    onUndo = { viewModel.undo() },
                    onRedo = { viewModel.redo() },
                    onOpenThemes = { showThemePicker = true },
                    onOpenMediaLibrary = { showVideoLibrarySheet = true },
                    onOpenSettings = { showSettingsDialog = true },
                    onOpenVideoSettings = { showVideoSettingsDialog = true },
                    onExportClick = { viewModel.setShowExport(true) }
                )
            } else {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = palette.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, palette.border)
            ) {
                Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left: Projects Back + Truncatable Project Selector
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (onNavigateToLanding != null) {
                                Surface(
                                    color = palette.surfaceVariant,
                                    shape = RoundedCornerShape(8.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
                                    modifier = Modifier
                                        .clickable { onNavigateToLanding() }
                                        .testTag("back_to_landing_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Folder,
                                            contentDescription = "Back to Projects",
                                            tint = palette.accentPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Projects",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                            Surface(
                                color = palette.surfaceVariant,
                                shape = RoundedCornerShape(8.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .clickable { viewModel.setShowProjectPicker(true) }
                                    .testTag("project_picker_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = project.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontSize = 11.sp,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Icon(
                                        imageVector = Icons.Default.KeyboardArrowDown,
                                        contentDescription = "Select Project",
                                        tint = palette.textSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }

                        // Right: Undo / Redo + Always-Visible Export Button
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Surface(
                                color = if (canUndo) palette.surfaceVariant else Color.Transparent,
                                shape = RoundedCornerShape(6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (canUndo) palette.border else Color.Transparent),
                                modifier = Modifier
                                    .clickable(enabled = canUndo) { viewModel.undo() }
                                    .testTag("global_undo_button")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Undo,
                                        contentDescription = lastUndoDesc?.let { "Undo $it" } ?: "Undo",
                                        tint = if (canUndo) palette.textPrimary else palette.textMuted.copy(alpha = 0.4f),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }

                            Surface(
                                color = if (canRedo) palette.surfaceVariant else Color.Transparent,
                                shape = RoundedCornerShape(6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, if (canRedo) palette.border else Color.Transparent),
                                modifier = Modifier
                                    .clickable(enabled = canRedo) { viewModel.redo() }
                                    .testTag("global_redo_button")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Redo,
                                        contentDescription = lastRedoDesc?.let { "Redo $it" } ?: "Redo",
                                        tint = if (canRedo) palette.textPrimary else palette.textMuted.copy(alpha = 0.4f),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }

                            if (!isSimpleUi) {
                                Surface(
                                    color = palette.surfaceVariant,
                                    shape = RoundedCornerShape(6.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
                                    modifier = Modifier
                                        .clickable { showThemePicker = true }
                                        .testTag("editor_theme_button")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Palette,
                                            contentDescription = "App Theme: $activeThemeName",
                                            tint = palette.accentPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }

                                Surface(
                                    color = palette.surfaceVariant,
                                    shape = RoundedCornerShape(6.dp),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
                                    modifier = Modifier
                                        .clickable { showVideoLibrarySheet = true }
                                        .testTag("editor_video_library_button")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.VideoLibrary,
                                            contentDescription = "Video Library",
                                            tint = palette.accentPrimary,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }

                            val modeActiveHighlight = isProfessionalUi || isSimpleUi
                            Surface(
                                color = if (modeActiveHighlight) palette.accentContainer else palette.surfaceVariant,
                                shape = RoundedCornerShape(6.dp),
                                border = androidx.compose.foundation.BorderStroke(
                                    width = 1.dp,
                                    color = if (modeActiveHighlight) palette.accentPrimary else palette.border
                                ),
                                modifier = Modifier
                                    .clickable {
                                        val nextMode = when (studioSettings.editorUiMode) {
                                            EditorUiMode.SIMPLE -> EditorUiMode.STANDARD
                                            EditorUiMode.STANDARD -> EditorUiMode.PROFESSIONAL
                                            EditorUiMode.PROFESSIONAL -> EditorUiMode.SIMPLE
                                        }
                                        StudioSettingsManager.setEditorUiMode(nextMode, context)
                                    }
                                    .testTag("editor_toggle_ui_mode_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isSimpleUi) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = null,
                                            tint = palette.accentPrimary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                    val modeLabel = when (studioSettings.editorUiMode) {
                                        EditorUiMode.SIMPLE -> "Simple"
                                        EditorUiMode.STANDARD -> "Standard"
                                        EditorUiMode.PROFESSIONAL -> "Pro"
                                    }
                                    Text(
                                        text = modeLabel,
                                        color = if (modeActiveHighlight) palette.onAccentContainer else palette.textSecondary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }

                            Surface(
                                color = palette.surfaceVariant,
                                shape = RoundedCornerShape(6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
                                modifier = Modifier
                                    .clickable { showVideoSettingsDialog = true }
                                    .testTag("editor_video_settings_button")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = "Video Settings",
                                        tint = palette.accentPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }

                            Surface(
                                color = palette.surfaceVariant,
                                shape = RoundedCornerShape(6.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, palette.border),
                                modifier = Modifier
                                    .clickable { showSettingsDialog = true }
                                    .testTag("editor_settings_button")
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = "Studio Settings",
                                        tint = palette.textPrimary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = { viewModel.setShowExport(true) },
                                modifier = Modifier
                                    .height(34.dp)
                                    .testTag("open_export_dialog_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.accentPrimary,
                                    contentColor = palette.onAccentPrimary
                                ),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 0.dp)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = "Export Video", modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Export", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, maxLines = 1, softWrap = false)
                            }
                        }
                    }
            }
            }

            if (isProfessionalUi) {
                ProfessionalWorkspace(
                    viewModel = viewModel,
                    project = project,
                    selectedClipId = selectedClipId,
                    selectedClip = selectedClip,
                    resolvedTargetClip = resolvedTargetClip,
                    activeToolTab = activeToolTab,
                    activeProperty = activeProperty,
                    isPlaying = isPlaying,
                    showScopes = showScopes,
                    selectedScope = selectedScope,
                    canUndo = canUndo,
                    canRedo = canRedo,
                    isMagneticSnapEnabled = isMagneticSnapEnabled,
                    ramPreviewEnabled = ramPreviewEnabled,
                    ramCacheProgress = ramCacheProgress,
                    useProxies = useProxies,
                    hardwareAccelerationEnabled = hardwareAccelerationEnabled,
                    previewRenderScale = previewRenderScale,
                    playbackSpeed = playbackSpeed,
                    isCameraTracking = isCameraTracking,
                    cameraTrackingStatus = cameraTrackingStatus,
                    onOpenAdd3DModal = { showAdd3DModelDialog = true },
                    onEditLayerClip = openLayerEditDialog,
                    onOpenFocusedTool = { activeFocusedTool = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            } else {
                // 2. Video Monitor Canvas (Preview Monitor with Direct Manipulation & Masks)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.05f)
                ) {
                    VideoMonitorCanvas(
                        project = project,
                        currentTimeMsFlow = viewModel.playbackEngine.currentTimeMs,
                        selectedClipId = selectedClipId,
                        isPlaying = isPlaying,
                        showScopes = showScopes,
                        onTogglePlay = { viewModel.togglePlay() },
                        onStepFrame = { forward -> viewModel.stepFrame(forward) },
                        onToggleScopes = { viewModel.toggleScopes() },
                        onUpdateClipTransform = { clipId, panX, panY, zoom, rot ->
                            viewModel.updateClipTransform(clipId, panX, panY, zoom, rot)
                        },
                        useProxies = useProxies,
                        ramPreviewEnabled = ramPreviewEnabled,
                        renderPipeline = viewModel.renderPipeline,
                        hardwareAccelerationEnabled = hardwareAccelerationEnabled,
                        previewRenderScale = previewRenderScale,
                        playbackSpeed = playbackSpeed,
                        ramTransformLookup = { timeMs, clipId -> viewModel.getCachedRamTransform(timeMs, clipId) },
                        onCyclePreviewScale = { viewModel.cyclePreviewRenderScale() },
                        showOverlayHud = !isSimpleUi,
                        isScalePositionLocked = isScalePositionLocked,
                        isRotatePositionLocked = isRotatePositionLocked,
                        isMaskEditMode = activeToolTab == EditorToolTab.MASKING && isMaskCanvasDragEnabled,
                        selectedMaskId = selectedMaskId,
                        onUpdateMaskTransformDelta = { clipId, maskId, dx, dy, zoom, rot ->
                            viewModel.updateMaskTransformByDelta(clipId, maskId, dx, dy, zoom, rot)
                        },
                        comparisonMode = comparisonMode,
                        comparisonSplitFraction = comparisonSplitFraction,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Pro Scopes floating HUD overlay
                    if (showScopes && !isSimpleUi) {
                        val activeGrading = selectedClip?.colorGrading ?: project.masterColorGrading
                        ScopesVisualizer(
                            colorGradingSettings = activeGrading,
                            selectedScope = selectedScope,
                            onSelectScope = { viewModel.setScopeMode(it) },
                            onClose = { viewModel.toggleScopes() },
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp)
                        )
                    }
                }

                // 3. Mode Switcher Tabs (In Simple mode, hidden during timeline editing; shows clean [Done] bar in secondary tools)
                if (isSimpleUi) {
                    if (activeToolTab != EditorToolTab.TIMELINE) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp),
                            color = palette.surface,
                            border = androidx.compose.foundation.BorderStroke(1.dp, palette.border)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = activeToolTab.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = palette.accentPrimary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "• Simple Mode",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = palette.textSecondary,
                                        fontSize = 10.sp
                                    )
                                }
                                Surface(
                                    color = palette.accentPrimary,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .clickable { viewModel.setToolTab(EditorToolTab.TIMELINE) }
                                        .testTag("simple_mode_done_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Done",
                                            tint = palette.onAccentPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Done",
                                            color = palette.onAccentPrimary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        color = palette.surface,
                        border = androidx.compose.foundation.BorderStroke(1.dp, palette.border)
                    ) {
                        val selectedVisibleTabIdx = visibleToolTabs.indexOf(activeToolTab).coerceAtLeast(0)
                        ScrollableTabRow(
                            selectedTabIndex = selectedVisibleTabIdx,
                            containerColor = palette.surface,
                            contentColor = palette.accentPrimary,
                            edgePadding = 8.dp,
                            indicator = { tabPositions ->
                                if (selectedVisibleTabIdx in tabPositions.indices) {
                                    TabRowDefaults.SecondaryIndicator(
                                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedVisibleTabIdx]),
                                        color = palette.accentPrimary,
                                        height = 2.dp
                                    )
                                }
                            },
                            divider = {}
                        ) {
                            visibleToolTabs.forEach { tab ->
                                val isSelected = tab == activeToolTab
                                Tab(
                                    selected = isSelected,
                                    onClick = { viewModel.setToolTab(tab) },
                                    modifier = Modifier.testTag("tab_${tab.name.lowercase()}"),
                                    text = {
                                        Text(
                                            text = tab.label,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = if (isSelected) palette.accentPrimary else palette.textSecondary
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                // 4. Mode Content Workspace
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.15f)
                        .background(palette.darkBg.copy(alpha = if (uiConfig.backgroundImageUri != null) 0.58f else 1f))
                ) {
                    when (activeToolTab) {
                        EditorToolTab.TIMELINE -> {
                            TimelineView(
                                project = project,
                                currentTimeMsFlow = viewModel.playbackEngine.currentTimeMs,
                                selectedClipId = selectedClipId,
                                activeProperty = activeProperty,
                                isPlaying = isPlaying,
                                onTogglePlay = { viewModel.togglePlay() },
                                canUndo = canUndo,
                                canRedo = canRedo,
                                onUndo = { viewModel.undo() },
                                onRedo = { viewModel.redo() },
                                onSeek = { viewModel.seek(it) },
                                onSelectClip = { viewModel.selectClip(it) },
                                onSelectProperty = { viewModel.setActiveProperty(it) },
                                onSplitClip = { id, time -> viewModel.splitClip(id, time) },
                                onDuplicateClip = { id -> viewModel.duplicateClip(id) },
                                onDeleteClip = { id -> viewModel.deleteClip(id) },
                                onToggleKeyframe = {
                                    if (activeProperty == AnimatableProperty.POSITION_X || activeProperty == AnimatableProperty.POSITION_Y) {
                                        viewModel.toggleMoveKeyframe()
                                    } else if (activeProperty == AnimatableProperty.PIVOT_X || activeProperty == AnimatableProperty.PIVOT_Y) {
                                        viewModel.togglePivotKeyframe()
                                    } else {
                                        viewModel.toggleKeyframeOnSelectedClip()
                                    }
                                },
                                onAddClipRequested = { viewModel.setShowAddLayer(true) },
                                onRecordVoiceOverRequested = { viewModel.setShowVoiceOverSheet(true) },
                                isMagneticSnapEnabled = isMagneticSnapEnabled,
                                onToggleMagneticSnap = { viewModel.toggleMagneticSnap() },
                                ramPreviewEnabled = ramPreviewEnabled,
                                ramCacheProgress = ramCacheProgress,
                                onToggleRamPreview = { viewModel.toggleRamPreview() },
                                onMoveClip = { id, newStartMs -> viewModel.moveClipWithMagneticSnap(id, newStartMs) },
                                onMoveClipToTrack = { id, targetTrackId, newStartMs ->
                                    viewModel.moveClipToTrackWithMagneticSnap(id, targetTrackId, newStartMs)
                                },
                                onOpenTransitionEditor = { id -> viewModel.openTransitionEditor(id) },
                                onEditLayerClip = openLayerEditDialog,
                                onMoveTrackUp = { id -> viewModel.moveTrackUp(id) },
                                onMoveTrackDown = { id -> viewModel.moveTrackDown(id) },
                                onMoveClipLayerUp = { id -> viewModel.moveClipLayerUp(id) },
                                onMoveClipLayerDown = { id -> viewModel.moveClipLayerDown(id) },
                                onRenameTrack = { id, newName -> viewModel.renameTrack(id, newName) },
                                onDeleteTrack = { id -> viewModel.deleteTrack(id) },
                                onAddTrack = { type, name -> viewModel.addTrack(type, name) },
                                onMoveClipTiming = { id, s, d -> viewModel.moveClipTimingFromOptions(id, s, d) },
                                onMoveEffectWindow = { clipId, fxId, s, d -> viewModel.moveEffectWindow(clipId, fxId, s, d) },
                                selectedEffectId = selectedEffectId,
                                onSelectEffect = { clipId, fxId -> viewModel.selectEffect(clipId, fxId) },
                                onToggleEffectKeyframe = { clipId, fxId, tMs -> viewModel.toggleEffectKeyframe(clipId, fxId, tMs) },
                                onToggleEffectsAndElementsKeyframe = { clipId -> viewModel.toggleEffectsAndElementsKeyframe(clipId) },
                                isEffectsAndElementsSelected = isEffectsAndElementsSelected,
                                onSelectEffectsAndElements = { viewModel.selectEffectsAndElementsKeyframe() },
                                showAssistBar = !isSimpleUi,
                                showKeyframeControls = !isSimpleUi,
                                showLiveRamToggle = !isSimpleUi,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        EditorToolTab.TRANSFORM -> {
                            val transformTimeMs by viewModel.playbackEngine.currentTimeMs.collectAsState()
                            MoveTransformPanel(
                                selectedClip = selectedClip ?: resolvedTargetClip,
                                currentTimeMs = transformTimeMs,
                                onSetMoveValues = { x, y, z -> viewModel.setMovePosition(x, y, z, respectZPositionLock = true) },
                                onSetRotationValue = { deg -> viewModel.setRotationValue(deg) },
                                onSetScaleValues = { sx, sy -> viewModel.setScaleValues(sx, sy) },
                                onSetSkewValues = { sx, sy -> viewModel.setSkewValues(sx, sy) },
                                onToggleKeyframe = { mode -> viewModel.toggleTransformPadKeyframe(mode) },
                                onResetMode = { mode -> viewModel.resetTransformPadMode(mode) },
                                onOpenTimeline = { viewModel.setToolTab(EditorToolTab.TIMELINE) },
                                modifier = Modifier.fillMaxSize(),
                                isScalePositionLocked = isScalePositionLocked,
                                onToggleScalePositionLock = { viewModel.toggleScalePositionLock() },
                                isZPositionLocked = isZPositionLocked,
                                onToggleZPositionLock = { viewModel.toggleZPositionLock() },
                                isRotatePositionLocked = isRotatePositionLocked,
                                onToggleRotatePositionLock = { viewModel.toggleRotatePositionLock() },
                                onAdjustMoveDelta = { dx, dy, dz -> viewModel.adjustMoveDelta(dx, dy, dz, respectZPositionLock = true) },
                                onAdjustRotationDelta = { deltaDeg -> viewModel.adjustRotationDelta(deltaDeg) },
                                onAdjustScaleFactor = { fx, fy, linked -> viewModel.adjustScaleFactor(fx, fy, linked) },
                                onAdjustSkewDelta = { dSkewX, dSkewY -> viewModel.adjustSkewDelta(dSkewX, dSkewY) }
                            )
                        }
                        EditorToolTab.MASKING -> {
                            val maskTimeMs by viewModel.playbackEngine.currentTimeMs.collectAsState()
                            val maskTargetClip = selectedClip ?: resolvedTargetClip
                            MaskingToolEditor(
                                clip = maskTargetClip,
                                currentTimeMs = maskTimeMs,
                                selectedMaskId = selectedMaskId,
                                isMaskCanvasDragEnabled = isMaskCanvasDragEnabled,
                                onSelectMask = { viewModel.selectMask(it) },
                                onToggleCanvasDragMode = { viewModel.setMaskCanvasDragEnabled(it) },
                                onAddMask = { mask -> viewModel.addMaskToSelectedClip(mask) },
                                onUpdateMask = { mask -> viewModel.updateMaskOnSelectedClip(mask) },
                                onDeleteMask = { maskId -> viewModel.deleteMaskFromSelectedClip(maskId) },
                                onToggleMaskKeyframe = { maskId -> viewModel.toggleMaskKeyframeOnSelectedClip(maskId) },
                                onOpenTimeline = { viewModel.setToolTab(EditorToolTab.TIMELINE) },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        EditorToolTab.KEYFRAMES -> {
                            if (selectedClip != null) {
                                val kfTimeMs by viewModel.playbackEngine.currentTimeMs.collectAsState()
                                KeyframeGraphEditor(
                                    clip = selectedClip,
                                    currentTimeMs = kfTimeMs,
                                    selectedProperty = activeProperty,
                                    onSelectProperty = { viewModel.setActiveProperty(it) },
                                    onToggleKeyframe = { viewModel.toggleKeyframeOnSelectedClip() },
                                    onDeleteKeyframe = { prop, kfId -> viewModel.deleteKeyframe(prop, kfId) },
                                    onClearTrack = { prop -> viewModel.clearKeyframesForProperty(prop) },
                                    onJumpToKeyframe = { next -> viewModel.jumpToAdjacentKeyframe(next) },
                                    onSeekInClip = { timeMs -> viewModel.seek(timeMs) },
                                    onUpdateEasing = { prop, kfId, easing ->
                                        viewModel.updateKeyframeEasing(prop, kfId, easing)
                                    },
                                    onUpdateValue = { prop, newVal ->
                                        viewModel.updatePropertyValue(prop, newVal)
                                    },
                                    onToggleMoveKeyframe = { viewModel.toggleMoveKeyframe() },
                                    onDeleteMoveKeyframeAtTime = { targetTimeMs ->
                                        viewModel.seek(targetTimeMs)
                                        viewModel.deleteMoveKeyframeAtPlayhead()
                                    },
                                    onClearMoveKeyframes = { viewModel.clearMoveKeyframes() },
                                    onUpdateMoveEasing = { relTimeMs, easing ->
                                        viewModel.updateMoveKeyframeEasing(relTimeMs, easing)
                                    },
                                    onUpdateMoveValues = { x, y ->
                                        viewModel.setMovePosition(x, y)
                                    },
                                    onTogglePivotKeyframe = { viewModel.togglePivotKeyframe() },
                                    onDeletePivotKeyframeAtTime = { targetTimeMs ->
                                        viewModel.seek(targetTimeMs)
                                        viewModel.deletePivotKeyframeAtPlayhead()
                                    },
                                    onClearPivotKeyframes = { viewModel.clearPivotKeyframes() },
                                    onUpdatePivotEasing = { relTimeMs, easing ->
                                        viewModel.updatePivotKeyframeEasing(relTimeMs, easing)
                                    },
                                    onUpdatePivotValues = { px, py ->
                                        viewModel.setPivotPosition(px, py)
                                    },
                                    onToggleEffectsAndElementsKeyframe = {
                                        viewModel.toggleEffectsAndElementsKeyframe(selectedClip.id)
                                    },
                                    onClearEffectsAndElementsKeyframes = {
                                        viewModel.clearEffectsAndElementsKeyframes(selectedClip.id)
                                    },
                                    onJumpToEffectsAndElementsKeyframe = { next ->
                                        viewModel.jumpToEffectsAndElementsKeyframe(selectedClip.id, next)
                                    },
                                    isEffectsAndElementsSelected = isEffectsAndElementsSelected,
                                    onSelectEffectsAndElements = { viewModel.selectEffectsAndElementsKeyframe() },
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Select a clip on the timeline to edit keyframe curves",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = palette.textMuted
                                    )
                                }
                            }
                        }
                        EditorToolTab.SPEED -> {
                            val activeTargetClip = selectedClip ?: resolvedTargetClip
                            ClipSpeedPanel(
                                selectedClip = activeTargetClip,
                                onApplySpeed = { speed, preservePitch, reversed, adjustDur ->
                                    viewModel.updateClipSpeed(speed, preservePitch, reversed, adjustDur)
                                },
                                onApplySpeedRamp = { points -> viewModel.updateClipSpeedRamp(points) },
                                onUpdateClipTiming = { startMs, durMs ->
                                    if (activeTargetClip != null) {
                                        viewModel.moveClipTimingFromOptions(activeTargetClip.id, startMs, durMs)
                                    }
                                },
                                onOpenSpeedCurvesAndLoop = { activeProHubTab = ProHubTab.SPEED },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        EditorToolTab.CAMERA_TRACK -> {
                            CameraTrackerPanel(
                                project = project,
                                selectedClip = selectedClip ?: resolvedTargetClip,
                                isTracking = isCameraTracking,
                                statusMessage = cameraTrackingStatus,
                                onRunTracking = { srcId, tgtId, rx, ry, applyPos, applyScale, stabilize ->
                                    viewModel.runCameraTracking(
                                        context = context,
                                        sourceClipId = srcId,
                                        targetClipId = tgtId,
                                        roiNormX = rx,
                                        roiNormY = ry,
                                        applyTranslation = applyPos,
                                        applyScale = applyScale,
                                        stabilizeMode = stabilize
                                    )
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        EditorToolTab.COLOR_GRADING -> {
                            val gradeTimeMs by viewModel.playbackEngine.currentTimeMs.collectAsState()
                            val activeGrading = selectedClip?.colorGrading ?: project.masterColorGrading
                            ColorGradingMainPanel(
                                settings = activeGrading,
                                onUpdateSettings = { viewModel.updateColorGrading(it) },
                                onOpenAiColorist = { viewModel.setShowAiColorizeDialog(true) },
                                onOpenAiRelight = { activeAiSuiteTab = AiSuiteTab.RELIGHT },
                                selectedClip = selectedClip,
                                currentTimeMs = gradeTimeMs,
                                onToggleKeyframe = { viewModel.toggleKeyframeForProperty(it) },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        EditorToolTab.MODEL_3D -> {
                            val modelTimeMs by viewModel.playbackEngine.currentTimeMs.collectAsState()
                            Model3DEditorPanel(
                                selectedClip = selectedClip,
                                currentTimeMs = modelTimeMs,
                                onUpdateModel3D = { clipId, cfg -> viewModel.updateClipModel3D(clipId, cfg) },
                                onUpdateKeyframeProperty = { prop, newVal -> viewModel.updatePropertyValue(prop, newVal) },
                                onToggleKeyframeProperty = { prop -> viewModel.toggleKeyframeForProperty(prop) },
                                onOpenAdd3DModal = { showAdd3DModelDialog = true },
                                onCreate3DClip = { clip3d -> viewModel.addClip(clip3d) },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        EditorToolTab.INSPECTOR -> {
                            val activeClip = selectedClip ?: resolvedTargetClip
                            val isTextClip = activeClip?.type == ClipType.TEXT
                            // 0 = Text & Fonts (only for text), 1 = Blend & Rig, 2 = Workflow
                            var inspectorSubTab by remember(activeClip?.id, isTextClip) {
                                mutableStateOf(if (isTextClip) 0 else 1)
                            }
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(palette.surfaceVariant)
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    if (isTextClip) {
                                        Surface(
                                            color = if (inspectorSubTab == 0) palette.accentContainer else palette.cardBg,
                                            shape = RoundedCornerShape(8.dp),
                                            border = androidx.compose.foundation.BorderStroke(
                                                1.dp,
                                                if (inspectorSubTab == 0) palette.accentPrimary else palette.border
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { inspectorSubTab = 0 }
                                                .testTag("inspector_subtab_text")
                                        ) {
                                            Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                                Text(
                                                    "Text & Fonts",
                                                    color = if (inspectorSubTab == 0) palette.onAccentContainer else palette.textSecondary,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                    Surface(
                                        color = if (inspectorSubTab == 1) palette.accentContainer else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (inspectorSubTab == 1) palette.accentPrimary else palette.border
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { inspectorSubTab = 1 }
                                            .testTag("inspector_subtab_rig")
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                            Text(
                                                "Blend & Rig",
                                                color = if (inspectorSubTab == 1) palette.onAccentContainer else palette.textSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    Surface(
                                        color = if (inspectorSubTab == 2) palette.accentContainer else palette.cardBg,
                                        shape = RoundedCornerShape(8.dp),
                                        border = androidx.compose.foundation.BorderStroke(
                                            1.dp,
                                            if (inspectorSubTab == 2) palette.accentPrimary else palette.border
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { inspectorSubTab = 2 }
                                            .testTag("inspector_subtab_workflow")
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                                            Text(
                                                "Workflow",
                                                color = if (inspectorSubTab == 2) palette.onAccentContainer else palette.textSecondary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                when (inspectorSubTab) {
                                    0 -> if (activeClip != null && isTextClip) {
                                        TextEditorPanel(
                                            selectedClip = activeClip,
                                            onUpdateTextConfig = { cfg -> viewModel.updateClipTextConfig(cfg) },
                                            onOpenAddTextModal = { viewModel.openAddLayerWithSideTool(AddSidePanelTool.TEXT) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .weight(1f)
                                        )
                                    }
                                    2 -> com.kidgamer0022.VEXORA1.vfx.pro.ui.components.workflow.WorkflowInspectorPanel(
                                        viewModel = viewModel,
                                        project = project,
                                        allProjects = allProjects,
                                        onOpenFocusedTool = { activeFocusedTool = it },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                    )
                                    else -> RigOptionsPanel(
                                        project = project,
                                        selectedClip = activeClip,
                                        onLinkParent = { cid, pid -> viewModel.linkClipToParent(cid, pid) },
                                        onUpdateNullConfig = { cid, cfg -> viewModel.updateNullConfig(cid, cfg) },
                                        onUpdateCameraConfig = { cid, cfg -> viewModel.updateCameraConfig(cid, cfg) },
                                        onUpdateShapeConfig = { cid, cfg -> viewModel.updateShapeConfig(cid, cfg) },
                                        onUpdateLightConfig = { cid, cfg -> viewModel.updateLightConfig(cid, cfg) },
                                        onUpdateBlendMode = { cid, mode -> viewModel.updateClipBlendMode(cid, mode) },
                                        onOpenLightStudio = { cid -> viewModel.openLightStudioForClip(cid) },
                                        onUpdateMotionBlur = { cid, mb -> viewModel.updateClipMotionBlur(cid, mb) },
                                        onGenerateProxy = { cid -> viewModel.generateProxyForClip(context, cid) },
                                        useProxies = useProxies,
                                        onToggleUseProxies = { viewModel.toggleUseProxies() },
                                        onOpenTransitions = { cid -> viewModel.openTransitionEditor(cid) },
                                        onResetTransform = { cid -> viewModel.resetClipTransform(cid) },
                                        onCreateQuickNull = { viewModel.createQuickNullClip() },
                                        onCreateQuickCamera = { viewModel.createQuickCameraClip() },
                                        onCreateQuickLight = { viewModel.createQuickLightClip() },
                                        hardwareAccelerationEnabled = hardwareAccelerationEnabled,
                                        previewRenderScale = previewRenderScale,
                                        pipelineTelemetry = pipelineTelemetry,
                                        onToggleHardwareAcceleration = { viewModel.toggleHardwareAcceleration() },
                                        onSelectPreviewRenderScale = { scale -> viewModel.setPreviewRenderScale(scale) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Floating Undo / Redo Toast HUD
        AnimatedVisibility(
                visible = undoToastMessage != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -20 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -20 }),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 54.dp)
            ) {
                if (undoToastMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = palette.cardBg.copy(alpha = 0.95f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, palette.accentPrimary.copy(alpha = 0.6f)),
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                .clickable { viewModel.clearUndoToast() },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (undoToastMessage!!.startsWith("Undone")) Icons.AutoMirrored.Filled.Undo else Icons.AutoMirrored.Filled.Redo,
                                contentDescription = null,
                                tint = palette.accentPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = undoToastMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }

            // Floating Processing HUD (Remove BG & Depth Cloud)
            AnimatedVisibility(
                visible = isAiProcessing && !showUpscaleDialog && !showAiColorizeDialog,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -20 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -20 }),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 92.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = palette.cardBg.copy(alpha = 0.96f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, palette.accentSecondary),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(14.dp),
                            strokeWidth = 2.dp,
                            color = palette.accentPrimary
                        )
                        Text(
                            text = aiStatusMessage ?: "Processing effect...",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Dialogs & Sheets
        if (showExportDialog) {
            ExportRenderDialog(
                project = project,
                allProjects = allProjects,
                customPresets = exportPresets,
                batchQueue = batchExportQueue,
                isBatchExporting = isBatchExporting,
                onSaveExportPreset = { name, res, fps, mbps ->
                    viewModel.saveExportPreset(name, res, fps, mbps)
                },
                onAddBatchJob = { proj, res, fps, mbps ->
                    viewModel.addProjectToBatchQueue(proj, res, fps, mbps)
                },
                onRemoveBatchJob = { jobId -> viewModel.removeBatchJob(jobId) },
                onRunBatchExport = { ctx -> viewModel.runBatchExportQueue(ctx) },
                onDismiss = { viewModel.setShowExport(false) }
            )
        }

        com.kidgamer0022.VEXORA1.vfx.pro.ui.components.DedicatedToolDialogHost(
            activeTool = activeFocusedTool,
            viewModel = viewModel,
            onSelectTool = { activeFocusedTool = it }
        )

        if (showAddLayerDialog) {
            AddLayerDialog(
                currentTimeMs = viewModel.playbackEngine.currentTimeMs.value,
                initialTab = initialAddLayerTab,
                initialSideTool = initialAddSideTool,
                onAddClip = { clip ->
                    viewModel.onAddLayerClipConfirmed(clip)
                },
                onAddClipsBatch = { clips ->
                    viewModel.onAddLayerClipsConfirmed(clips)
                },
                onDismiss = {
                    viewModel.stopMusicPreview()
                    viewModel.setShowAddLayer(false)
                },
                audioSynthesizerEngine = viewModel.audioSynthesizerEngine,
                isPlayingPreview = isPlayingMusicPreview,
                currentPreviewTrackId = currentMusicPreviewTrackId,
                onOpenVoiceRecorder = {
                    viewModel.setShowAddLayer(false)
                    viewModel.setShowVoiceOverSheet(true)
                },
                onOpenTextToSpeech = {
                    viewModel.setShowAddLayer(false)
                    viewModel.setShowTextToSpeechSheet(true)
                },
                onAutoCaptionAudio = {
                    viewModel.setShowAddLayer(false)
                    viewModel.autoCaptionFromAudioTracks(context = context)
                },
                newgroundsTracks = newgroundsTracks,
                isNewgroundsLoading = isNewgroundsLoading,
                newgroundsError = newgroundsError,
                newgroundsDownloadingProgress = newgroundsDownloadingProgress,
                downloadedNewgroundsUris = downloadedNewgroundsUris,
                onSearchNewgrounds = { q -> viewModel.searchNewgroundsAudio(q) },
                onPreviewNewgrounds = { track -> viewModel.previewNewgroundsTrack(context, track) },
                onDownloadNewgrounds = { track, importToTimeline ->
                    viewModel.downloadAndImportNewgroundsTrack(context, track, importToTimeline)
                },
                onDownloadNewgroundsById = { songId, onSuccess ->
                    viewModel.downloadAndUseNewgroundsSongId(
                        context = context,
                        rawSongId = songId,
                        onSuccessImported = onSuccess
                    )
                },
                onClearNewgroundsError = { viewModel.clearNewgroundsError() },
                giphyStickers = giphyStickers,
                isGiphyStickersLoading = isGiphyStickersLoading,
                giphyStickersError = giphyStickersError,
                giphyGifs = giphyGifs,
                isGiphyGifsLoading = isGiphyGifsLoading,
                giphyGifsError = giphyGifsError,
                giphyDownloadingIds = giphyDownloadingIds,
                isGiphyKeyConfigured = viewModel.isGiphyKeyConfigured(),
                onSearchGiphyStickers = { q -> viewModel.searchGiphyStickers(q) },
                onSearchGiphyGifs = { q -> viewModel.searchGiphyGifs(q) },
                onSelectGiphyMedia = { item ->
                    viewModel.downloadAndImportGiphyMedia(
                        context = context,
                        item = item,
                        onComplete = { viewModel.setShowAddLayer(false) }
                    )
                }
            )
        }

        if (showProjectPicker) {
            ProjectListDialog(
                projects = allProjects,
                currentProjectId = project.id,
                onSelectProject = { viewModel.selectProject(it) },
                onCreateProject = { title, ratio -> viewModel.createProject(title, ratio) },
                onDismiss = { viewModel.setShowProjectPicker(false) }
            )
        }

        if (showEffectLibrarySheet) {
            val fxTarget = selectedClip ?: resolvedTargetClip
            val fxPlayheadOffsetMs = fxTarget?.let {
                (viewModel.playbackEngine.currentTimeMs.value - it.startTimeMs).coerceIn(0L, it.durationMs)
            } ?: 0L
            EffectLibraryDialog(
                favoriteIds = favoriteEffectIds,
                initialCategory = initialEffectCategory,
                activeEffects = fxTarget?.effects.orEmpty(),
                selectedClipTitle = fxTarget?.title,
                clipDurationMs = fxTarget?.durationMs ?: 5000L,
                clipPlayheadOffsetMs = fxPlayheadOffsetMs,
                onUpdateEffect = { viewModel.updateEffect(it) },
                onDeleteEffect = { viewModel.deleteEffect(it) },
                onToggleFavorite = { viewModel.toggleFavoriteEffect(it) },
                onSelectEffect = { preset ->
                    viewModel.addEffectPreset(preset)
                },
                onMoveEffectOrder = { fxId, up -> viewModel.reorderEffect(fxId, up) },
                onMoveEffectWindow = { fxId, startMs, durMs -> viewModel.moveEffectWindow(fxId, startMs, durMs) },
                onOpenVfxLab = {
                    viewModel.setShowEffectLibrary(false)
                    activeProHubTab = ProHubTab.VFX
                },
                onOpenNodeCompositor = {
                    viewModel.setShowEffectLibrary(false)
                    activeProHubTab = ProHubTab.NODES
                },
                onOpenAiEffect = {
                    viewModel.setShowEffectLibrary(false)
                    activeAiSuiteTab = AiSuiteTab.EFFECT
                },
                onToggleEffectOptionKeyframe = { fxId, key ->
                    fxTarget?.let { viewModel.toggleEffectOptionKeyframe(it.id, fxId, key) }
                },
                onToggleAllEffectKeyframes = { fxId ->
                    fxTarget?.let { viewModel.toggleAllEffectKeyframes(it.id, fxId) }
                },
                onDismiss = { viewModel.setShowEffectLibrary(false) }
            )
        }

        if (showFiltersDialog) {
            val filterTarget = selectedClip ?: resolvedTargetClip
            val currentGrading = filterTarget?.colorGrading ?: project.masterColorGrading
            OpticalFiltersDialog(
                currentSettings = currentGrading,
                targetClipTitle = filterTarget?.title,
                onApplyFilter = { settings, label ->
                    viewModel.applyOpticalFilterPreset(settings, label)
                },
                onDismiss = { viewModel.setShowFiltersDialog(false) }
            )
        }

        if (showThemePicker) {
            ThemePickerDialog(
                currentTheme = currentTheme,
                onSelectTheme = { showThemePicker = false },
                onDismiss = { showThemePicker = false }
            )
        }

        if (showSettingsDialog) {
            SettingsDialog(
                viewModel = viewModel,
                onOpenThemePicker = {
                    showSettingsDialog = false
                    showThemePicker = true
                },
                onOpenVideoLibrary = {
                    showSettingsDialog = false
                    showVideoLibrarySheet = true
                },
                onAddVideoToLibrary = {
                    showSettingsDialog = false
                    showVideoLibrarySheet = true
                },
                onOpenVideoSettings = {
                    showSettingsDialog = false
                    showVideoSettingsDialog = true
                },
                onOpenAiAssistant = {
                    showSettingsDialog = false
                    activeAiSuiteTab = AiSuiteTab.ASSISTANT
                },
                onDismiss = { showSettingsDialog = false }
            )
        }

        if (showVideoSettingsDialog) {
            ProjectVideoSettingsDialog(
                project = project,
                onApply = { resolution, frameRate, aspectRatio, bgColorHex ->
                    viewModel.updateProjectVideoSettings(
                        resolution = resolution,
                        frameRate = frameRate,
                        aspectRatio = aspectRatio,
                        previewBgColorHex = bgColorHex
                    )
                },
                onDismiss = { showVideoSettingsDialog = false }
            )
        }

        val outlineTarget = selectedClip
        if (showOutlineDialog && outlineTarget != null) {
            ClipOutlineDialog(
                clip = outlineTarget,
                onApply = { outline ->
                    viewModel.updateClipOutline(outlineTarget.id, outline)
                },
                onDismiss = { showOutlineDialog = false }
            )
        }

        if (showVideoLibrarySheet) {
            VideoLibrarySheet(
                viewModel = viewModel,
                onDismiss = { showVideoLibrarySheet = false },
                onImportClipToProject = { clip, localUri ->
                    viewModel.importDownloadedVideoClipToTimeline(clip, localUri)
                    showVideoLibrarySheet = false
                }
            )
        }

        if (showAdd3DModelDialog) {
            Add3DModelDialog(
                currentTimeMs = viewModel.playbackEngine.currentTimeMs.value,
                onCreate3DClip = { clip3d ->
                    viewModel.addClip(clip3d)
                    showAdd3DModelDialog = false
                },
                onDismiss = { showAdd3DModelDialog = false }
            )
        }

        activeProHubTab?.let { tab ->
            ProStudioHubDialog(
                project = project,
                selectedClip = resolvedTargetClip,
                isCenterSnapEnabled = isMagneticSnapEnabled,
                initialTab = tab,
                singleTabMode = true,
                onToggleCenterSnap = { viewModel.toggleMagneticSnap() },
                onSelectBackgroundColor = { colorHex -> viewModel.updatePreviewBackgroundColor(colorHex) },
                onApplySpeedMultiplier = { id, spd -> viewModel.applyClipSpeedById(id, spd) },
                onApplyLoopPlan = { id, mode, fadeMs -> viewModel.applySeamlessLoop(id, mode, fadeMs) },
                onAddAudioClip = { asset, isSfx -> viewModel.addGeneratedAudioClip(asset, isSfx) },
                onApplyEffectsToClip = { id, fx, grade -> viewModel.applyEffectsAndGradingToClip(id, fx, grade) },
                onApplyKeyframesToClip = { id, prop, kfs -> viewModel.replaceKeyframesOnClip(id, prop, kfs) },
                onSelectClip = { id -> viewModel.selectClip(id) },
                onCopyMotionFromClip = { fromId, toId -> viewModel.copyMotionKeyframes(fromId, toId) },
                onSnapClipToBeatMs = { id, beatMs -> viewModel.snapClipStartToTime(id, beatMs) },
                onOpenBuiltInTts = { viewModel.setShowTextToSpeechSheet(true) },
                onDismiss = { activeProHubTab = null }
            )
        }

        activeAiSuiteTab?.let { tab ->
            AiCreatorSuiteDialog(
                project = project,
                selectedClip = resolvedTargetClip,
                initialTab = tab,
                singleTabMode = true,
                onAddImageClip = { asset, title -> viewModel.addGeneratedImageClip(asset, title) },
                onApplyEffects = { id, fx -> viewModel.applyEffectsAndGradingToClip(id, fx, null) },
                onApplyKeyframes = { id, prop, kfs -> viewModel.replaceKeyframesOnClip(id, prop, kfs) },
                onDismiss = { activeAiSuiteTab = null }
            )
        }

        if (showLayoutDialog) {
            LayoutConfigDialog(
                currentAspectRatio = project.aspectRatio,
                selectedClipTitle = resolvedTargetClip?.title,
                onApplyLayout = { ratio, preset, scale, offX, offY ->
                    viewModel.applyProjectLayout(ratio, preset, scale, offX, offY)
                },
                onOpenCanvasOptions = {
                    viewModel.setShowLayoutDialog(false)
                    activeProHubTab = ProHubTab.CANVAS
                },
                onDismiss = { viewModel.setShowLayoutDialog(false) }
            )
        }

        if (showSplitPartsDialog) {
            SplitIntoPartsDialog(
                targetClipTitle = resolvedTargetClip?.title,
                targetClipDurationMs = resolvedTargetClip?.durationMs,
                onSplitAtPlayhead = { viewModel.splitActiveClipAtPlayhead() },
                onSplitIntoParts = { parts -> viewModel.splitActiveClipIntoParts(parts) },
                onDismiss = { viewModel.setShowSplitPartsDialog(false) }
            )
        }

        if (showUpscaleDialog) {
            UpscaleResolutionDialog(
                currentResolution = project.resolution,
                isProcessing = isAiProcessing,
                statusMessage = aiStatusMessage,
                onApplyUpscale = { targetRes -> viewModel.applyAiUpscale(targetRes, context) },
                onDismiss = { viewModel.setShowUpscaleDialog(false) }
            )
        }

        if (showAiColorizeDialog) {
            val colorTarget = selectedClip ?: resolvedTargetClip
            AiColorizeDialog(
                selectedClipTitle = colorTarget?.title,
                isProcessing = isAiProcessing,
                statusMessage = aiStatusMessage,
                successFeedback = aiSuccessFeedback,
                onApplyColorGrade = { moodPrompt ->
                    viewModel.applyAiColorGrade(colorTarget?.id, moodPrompt, context)
                },
                onDismiss = { viewModel.setShowAiColorizeDialog(false) }
            )
        }

        if (showVoiceOverSheet) {
            VoiceOverRecordSheet(
                recorderEngine = viewModel.voiceOverRecorderEngine,
                playheadTimeMs = viewModel.playbackEngine.currentTimeMs.value,
                onImportVoiceOver = { voiceOver ->
                    viewModel.importRecordedVoiceOverToTimeline(voiceOver)
                },
                onDismiss = { viewModel.setShowVoiceOverSheet(false) },
                audioSynthesizerEngine = viewModel.audioSynthesizerEngine
            )
        }

        if (showTextToSpeechSheet) {
            TextToSpeechSheet(
                ttsEngine = viewModel.nativeTextToSpeechEngine,
                playheadTimeMs = viewModel.playbackEngine.currentTimeMs.value,
                onSynthesizedToTimeline = { result ->
                    viewModel.importSynthesizedTtsToTimeline(result)
                },
                onDismiss = { viewModel.setShowTextToSpeechSheet(false) }
            )
        }

        if (showVolumeDialog) {
            val volTarget = selectedClip ?: resolvedTargetClip
            if (volTarget != null) {
                ClipVolumeDialog(
                    clip = volTarget,
                    onApplyVolume = { vol -> viewModel.updateSelectedClipVolume(vol) },
                    onOpenAudioStudio = {
                        viewModel.setShowVolumeDialog(false)
                        activeProHubTab = ProHubTab.AUDIO
                    },
                    onOpenAiLipSync = {
                        viewModel.setShowVolumeDialog(false)
                        activeAiSuiteTab = AiSuiteTab.LIP_SYNC
                    },
                    onDismiss = { viewModel.setShowVolumeDialog(false) }
                )
            } else {
                viewModel.setShowVolumeDialog(false)
            }
        }

        if (showAnimationsDialog) {
            val animTarget = selectedClip ?: resolvedTargetClip
            if (animTarget != null) {
                ClipAnimationsDialog(
                    clip = animTarget,
                    onApplyAnimation = { animId, label -> viewModel.applySelectedClipAnimation(animId, label) },
                    onUpdateMotionBlur = { mb -> viewModel.updateClipMotionBlur(animTarget.id, mb) },
                    onDismiss = { viewModel.setShowAnimationsDialog(false) }
                )
            } else {
                viewModel.setShowAnimationsDialog(false)
            }
        }

        val transitionTarget = transitionEditingClipId?.let { project.findClip(it) }
        if (transitionTarget != null) {
            TransitionsPanelDialog(
                clip = transitionTarget,
                onApplyTransition = { trans ->
                    viewModel.setClipTransition(transitionTarget.id, trans)
                },
                onDismiss = { viewModel.dismissTransitionEditor() }
            )
        }

        val lightStudioTarget = lightStudioEditingClipId?.let { project.findClip(it) }
        if (lightStudioTarget != null && lightStudioTarget.type == ClipType.LIGHT) {
            val lightPlayheadMs by viewModel.playbackEngine.currentTimeMs.collectAsState()
            val lightLocalMs = (lightPlayheadMs - lightStudioTarget.startTimeMs)
                .coerceIn(0L, lightStudioTarget.durationMs.coerceAtLeast(1L))
            val evaluatedLight = lightStudioTarget.evaluateLightAt(lightPlayheadMs)
                ?: lightStudioTarget.lightConfig
                ?: com.kidgamer0022.VEXORA1.vfx.pro.model.LightConfig()
            LightStudioEditDialog(
                initialConfig = evaluatedLight,
                initialBlendMode = lightStudioTarget.blendMode,
                elementParamKeyframes = lightStudioTarget.elementParamKeyframes,
                clipLocalMs = lightLocalMs,
                onToggleParamKeyframe = { key, value ->
                    viewModel.toggleElementParamKeyframe(lightStudioTarget.id, key, value)
                },
                onConfirm = { updatedLightCfg, updatedBlend ->
                    viewModel.updateLightConfig(lightStudioTarget.id, updatedLightCfg)
                    viewModel.updateClipBlendMode(lightStudioTarget.id, updatedBlend)
                    viewModel.closeLightStudio()
                },
                onDismiss = { viewModel.closeLightStudio() }
            )
        }

        val editLayerTarget = editingLayerClipId?.let { project.findClip(it) }
        if (editLayerTarget != null) {
            val dialogPlayheadMs by viewModel.playbackEngine.currentTimeMs.collectAsState()
            val editLocalMs = (dialogPlayheadMs - editLayerTarget.startTimeMs)
                .coerceIn(0L, editLayerTarget.durationMs.coerceAtLeast(1L))
            when (editLayerTarget.type) {
                ClipType.NULL_OBJECT -> {
                    NullObjectEditDialog(
                        clip = editLayerTarget,
                        project = project,
                        onUpdateNullConfig = { cfg -> viewModel.updateNullConfig(editLayerTarget.id, cfg) },
                        onLinkParent = { childId, parentId -> viewModel.linkClipToParent(childId, parentId) },
                        onResetTransform = { viewModel.resetClipTransform(editLayerTarget.id) },
                        clipLocalMs = editLocalMs,
                        onToggleParamKeyframe = { key, value ->
                            viewModel.toggleElementParamKeyframe(editLayerTarget.id, key, value)
                        },
                        onDismiss = { editingLayerClipId = null }
                    )
                }
                ClipType.CAMERA -> {
                    CameraRigEditDialog(
                        clip = editLayerTarget,
                        onUpdateCameraConfig = { cfg -> viewModel.updateCameraConfig(editLayerTarget.id, cfg) },
                        clipLocalMs = editLocalMs,
                        onToggleParamKeyframe = { key, value ->
                            viewModel.toggleElementParamKeyframe(editLayerTarget.id, key, value)
                        },
                        onDismiss = { editingLayerClipId = null }
                    )
                }
                ClipType.SHAPE -> {
                    ShapeLayerEditDialog(
                        clip = editLayerTarget,
                        onUpdateShapeConfig = { cfg -> viewModel.updateShapeConfig(editLayerTarget.id, cfg) },
                        onUpdateBlendMode = { mode -> viewModel.updateClipBlendMode(editLayerTarget.id, mode) },
                        clipLocalMs = editLocalMs,
                        onToggleParamKeyframe = { key, value ->
                            viewModel.toggleElementParamKeyframe(editLayerTarget.id, key, value)
                        },
                        onDismiss = { editingLayerClipId = null }
                    )
                }
                ClipType.GRADIENT -> {
                    GradientLayerEditDialog(
                        clip = editLayerTarget,
                        onUpdateGradientConfig = { cfg -> viewModel.updateGradientConfig(editLayerTarget.id, cfg) },
                        onUpdateBlendMode = { mode -> viewModel.updateClipBlendMode(editLayerTarget.id, mode) },
                        clipLocalMs = editLocalMs,
                        onToggleParamKeyframe = { key, value ->
                            viewModel.toggleElementParamKeyframe(editLayerTarget.id, key, value)
                        },
                        onDismiss = { editingLayerClipId = null }
                    )
                }
                ClipType.ADJUSTMENT -> {
                    AdjustmentLayerEditDialog(
                        clip = editLayerTarget,
                        onUpdateColorGrading = { grading -> viewModel.updateClipColorGradingById(editLayerTarget.id, grading) },
                        onUpdateEffects = { fx -> viewModel.updateClipEffectsById(editLayerTarget.id, fx) },
                        onUpdateBlendMode = { mode -> viewModel.updateClipBlendMode(editLayerTarget.id, mode) },
                        onUpdateOpacity = { op -> viewModel.updateClipOpacityById(editLayerTarget.id, op) },
                        onUpdateColorHex = { col -> viewModel.updateClipColorHexById(editLayerTarget.id, col) },
                        onOpenFullColorGrading = {
                            viewModel.selectClip(editLayerTarget.id)
                            viewModel.setToolTab(EditorToolTab.COLOR_GRADING)
                        },
                        onOpenEffectsLibrary = {
                            viewModel.selectClip(editLayerTarget.id)
                            viewModel.setShowEffectLibrary(true)
                        },
                        clipLocalMs = editLocalMs,
                        onToggleEffectOptionKeyframe = { fxId, key ->
                            viewModel.toggleEffectOptionKeyframe(editLayerTarget.id, fxId, key)
                        },
                        onToggleAllEffectKeyframes = { fxId ->
                            viewModel.toggleAllEffectKeyframes(editLayerTarget.id, fxId)
                        },
                        onDismiss = { editingLayerClipId = null }
                    )
                }
                else -> {
                    if (editLayerTarget.isAnimatedBackgroundClip()) {
                        AnimatedBgLayerEditDialog(
                            clip = editLayerTarget,
                            onSaveAnimatedBg = { updated -> viewModel.updateAnimatedBgClip(updated) },
                            onDismiss = { editingLayerClipId = null }
                        )
                    } else {
                        editingLayerClipId = null
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun ProjectListDialog(
    projects: List<com.kidgamer0022.VEXORA1.vfx.pro.model.Project>,
    currentProjectId: String,
    onSelectProject: (String) -> Unit,
    onCreateProject: (String, AspectRatio) -> Unit,
    onDismiss: () -> Unit
) {
    val palette = com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioPalette()
    val uiConfig = com.kidgamer0022.VEXORA1.vfx.pro.ui.theme.studioUiConfig()
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(uiConfig.cardShape)
                .border(uiConfig.uiStyle.borderWidthDp.dp, palette.border, uiConfig.cardShape),
            color = palette.surface.copy(alpha = 1f),
            shape = uiConfig.cardShape
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "VEXORA Projects",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))

                if (projects.isEmpty()) {
                    Text(
                        text = "No saved projects yet. Create one below to start editing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textMuted,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        projects.forEach { proj ->
                            val isSel = proj.id == currentProjectId
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clip(uiConfig.buttonShape)
                                    .border(
                                        uiConfig.uiStyle.borderWidthDp.dp,
                                        if (isSel) palette.accentPrimary else palette.border,
                                        uiConfig.buttonShape
                                    )
                                    .clickable { onSelectProject(proj.id) },
                                color = if (isSel) palette.accentPrimary.copy(alpha = 0.2f) else palette.surfaceVariant,
                                shape = uiConfig.buttonShape
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = proj.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSel) palette.accentPrimary else palette.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "${proj.aspectRatio.ratioText} • ${proj.durationMs / 1000}s • ${proj.tracks.size} Tracks",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textMuted,
                                            fontSize = 10.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        onCreateProject(
                            "New Cinematic Edit",
                            com.kidgamer0022.VEXORA1.vfx.pro.data.StudioSettingsManager.settings.value.defaultAspectRatio
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(uiConfig.scaledDp(42f)),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accentPrimary,
                        contentColor = palette.onAccentPrimary
                    ),
                    shape = uiConfig.buttonShape
                ) {
                    Text("+ Create New Project", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private tailrec fun Context.findEditorActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findEditorActivity()
    else -> null
}
