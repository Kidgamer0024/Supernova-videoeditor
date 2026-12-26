package com.kidgamer0022.VEXORA1.vfx.pro.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kidgamer0022.VEXORA1.vfx.pro.data.DeviceMediaScanner
import com.kidgamer0022.VEXORA1.vfx.pro.data.ProjectRepository
import com.kidgamer0022.VEXORA1.vfx.pro.data.StudioSettingsManager
import com.kidgamer0022.VEXORA1.vfx.pro.data.VideoLibraryAdminManager
import com.kidgamer0022.VEXORA1.vfx.pro.data.VideoLibraryDownloadStore
import com.kidgamer0022.VEXORA1.vfx.pro.data.local.ProjectEntity
import com.kidgamer0022.VEXORA1.vfx.pro.data.remote.FirestoreProjectRepository
import com.kidgamer0022.VEXORA1.vfx.pro.data.remote.FirestoreVideoLibraryRepository
import com.kidgamer0022.VEXORA1.vfx.pro.data.remote.GiphyClient
import com.kidgamer0022.VEXORA1.vfx.pro.data.remote.GiphyMediaItem
import com.kidgamer0022.VEXORA1.vfx.pro.data.remote.NewgroundsAudioClient
import com.kidgamer0022.VEXORA1.vfx.pro.data.remote.NewgroundsTrack
import com.kidgamer0022.VEXORA1.vfx.pro.data.remote.ElevenLabsAudioAsset
import com.kidgamer0022.VEXORA1.vfx.pro.engine.AiGeneratedImageAsset
import com.kidgamer0022.VEXORA1.vfx.pro.engine.AiVideoToolsManager
import com.kidgamer0022.VEXORA1.vfx.pro.engine.AudioExtractor
import com.kidgamer0022.VEXORA1.vfx.pro.engine.AudioSynthesizerEngine
import com.kidgamer0022.VEXORA1.vfx.pro.engine.AutoBackgroundRemover
import com.kidgamer0022.VEXORA1.vfx.pro.engine.CameraTracker
import com.kidgamer0022.VEXORA1.vfx.pro.engine.KeyframeEvaluator
import com.kidgamer0022.VEXORA1.vfx.pro.engine.PlaybackEngine
import com.kidgamer0022.VEXORA1.vfx.pro.engine.SeamlessLoopMode
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType
import com.kidgamer0022.VEXORA1.vfx.pro.model.TransitionType
import com.kidgamer0022.VEXORA1.vfx.pro.engine.NativeTextToSpeechEngine
import com.kidgamer0022.VEXORA1.vfx.pro.engine.RecordedVoiceOver
import com.kidgamer0022.VEXORA1.vfx.pro.engine.SynthesizedSpeechResult
import com.kidgamer0022.VEXORA1.vfx.pro.engine.VideoExporter
import com.kidgamer0022.VEXORA1.vfx.pro.engine.VoiceOverRecorderEngine
import com.kidgamer0022.VEXORA1.vfx.pro.engine.gpu.HardwareRenderPipeline
import com.kidgamer0022.VEXORA1.vfx.pro.engine.gpu.PipelineTelemetry
import com.kidgamer0022.VEXORA1.vfx.pro.engine.gpu.PreviewRenderScale
import com.kidgamer0022.VEXORA1.vfx.pro.model.AnimatableProperty
import com.kidgamer0022.VEXORA1.vfx.pro.model.AspectRatio
import com.kidgamer0022.VEXORA1.vfx.pro.model.BatchExportJob
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipBlendMode
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipOutlineConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipTransition
import com.kidgamer0022.VEXORA1.vfx.pro.model.CloudProject
import com.kidgamer0022.VEXORA1.vfx.pro.model.ColorGradingSettings
import com.kidgamer0022.VEXORA1.vfx.pro.model.EasingType
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectPreset
import com.kidgamer0022.VEXORA1.vfx.pro.model.EffectType
import com.kidgamer0022.VEXORA1.vfx.pro.model.ExportPreset
import com.kidgamer0022.VEXORA1.vfx.pro.model.ExportResolution
import com.kidgamer0022.VEXORA1.vfx.pro.model.FrameRate
import com.kidgamer0022.VEXORA1.vfx.pro.model.Keyframe
import com.kidgamer0022.VEXORA1.vfx.pro.model.Keyframe3DEntry
import com.kidgamer0022.VEXORA1.vfx.pro.model.KeyframeTrack
import com.kidgamer0022.VEXORA1.vfx.pro.model.LibraryMediaKind
import com.kidgamer0022.VEXORA1.vfx.pro.model.MarketplaceCategory
import com.kidgamer0022.VEXORA1.vfx.pro.model.MarketplaceItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.MaskConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.MaskShapeType
import com.kidgamer0022.VEXORA1.vfx.pro.model.Model3DConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.MotionBlurConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.MusicTrack
import com.kidgamer0022.VEXORA1.vfx.pro.model.Project
import com.kidgamer0022.VEXORA1.vfx.pro.model.ProxyStatus
import com.kidgamer0022.VEXORA1.vfx.pro.model.ReviewItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.SpeedRampPoint
import com.kidgamer0022.VEXORA1.vfx.pro.model.TextConfig
import com.kidgamer0022.VEXORA1.vfx.pro.model.Track
import com.kidgamer0022.VEXORA1.vfx.pro.model.TrackType
import com.kidgamer0022.VEXORA1.vfx.pro.model.TransformState
import com.kidgamer0022.VEXORA1.vfx.pro.model.VideoEffect
import com.kidgamer0022.VEXORA1.vfx.pro.model.VideoLibraryCategory
import com.kidgamer0022.VEXORA1.vfx.pro.model.VideoLibraryClip
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.AddLayerTab
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.AddSidePanelTool
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.ScopeMode
import com.kidgamer0022.VEXORA1.vfx.pro.ui.components.computeMagneticSnapTime
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Collections
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max
import kotlin.math.roundToInt

enum class EditorToolTab(val label: String) {
    TIMELINE("Timeline"),
    TRANSFORM("Transform"),
    MASKING("Mask"),
    KEYFRAMES("Keyframe Graph"),
    SPEED("Speed"),
    CAMERA_TRACK("Tracker"),
    COLOR_GRADING("Color Grading"),
    MODEL_3D("3D Studio"),
    INSPECTOR("Inspector")
}

enum class ProjectSortMode(val label: String) {
    RECENT("Recently Edited"),
    NAME("Name A-Z"),
    DURATION("Duration")
}

sealed interface CloudSyncState {
    data object LocalOnly : CloudSyncState
    data object Syncing : CloudSyncState
    data class Synced(val count: Int, val lastSyncedAtMs: Long = System.currentTimeMillis()) : CloudSyncState
    data class Error(val message: String) : CloudSyncState
}

class EditorViewModel(
    val repository: ProjectRepository,
    private val firestoreRepository: FirestoreProjectRepository? = null,
    val currentUserId: String? = null,
    val currentUserDisplayName: String? = null,
    val currentUserPhotoUrl: String? = null,
    val aiToolsManager: AiVideoToolsManager = AiVideoToolsManager(),
    private val videoLibraryRepository: FirestoreVideoLibraryRepository? = null
) : ViewModel() {

    val playbackEngine = PlaybackEngine(viewModelScope)
    val audioSynthesizerEngine = AudioSynthesizerEngine(viewModelScope)
    val voiceOverRecorderEngine = VoiceOverRecorderEngine(viewModelScope)
    val nativeTextToSpeechEngine = NativeTextToSpeechEngine()
    val renderPipeline = HardwareRenderPipeline()

    val hardwareAccelerationEnabled: StateFlow<Boolean> = renderPipeline.hardwareAccelerationEnabled
    val previewRenderScale: StateFlow<PreviewRenderScale> = renderPipeline.previewRenderScale
    val pipelineTelemetry: StateFlow<PipelineTelemetry> = renderPipeline.telemetry

    val currentProject: StateFlow<Project> = repository.currentProject
    val allProjects: StateFlow<List<Project>> = repository.projects

    // Room Database Flow of saved video projects for the landing view
    val savedProjects: StateFlow<List<ProjectEntity>> = repository.savedProjectEntities
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _initialSeedFinished = MutableStateFlow(false)
    private val _cloudSyncRetryTrigger = MutableStateFlow(0)
    private val uploadedVersionKeys = Collections.synchronizedSet(mutableSetOf<String>())

    // Real-time Firestore listener with two-tier Flow error handling and manual retry trigger
    @OptIn(ExperimentalCoroutinesApi::class)
    val cloudSyncState: StateFlow<CloudSyncState> = if (firestoreRepository != null && currentUserId != null) {
        _cloudSyncRetryTrigger
            .flatMapLatest {
                firestoreRepository.observeCloudProjects(currentUserId)
                    .onEach { cloudProjects ->
                        val userCreatedProjects = cloudProjects.filterNot {
                            it.id in com.kidgamer0022.VEXORA1.vfx.pro.data.SampleProjects.SEEDED_SAMPLE_IDS
                        }
                        val localToUpload = repository.mergeFromCloud(userCreatedProjects.map { it.toRoomEntity() })
                        if (_initialSeedFinished.value && localToUpload.isNotEmpty()) {
                            viewModelScope.launch {
                                localToUpload.forEach { localProj ->
                                    val key = "${localProj.id}:${localProj.updatedAt}"
                                    if (uploadedVersionKeys.add(key)) {
                                        val res = firestoreRepository.upsertCloudProject(localProj)
                                        if (res.isSuccess) {
                                            repository.markProjectSyncedToCloud(localProj.id, localProj.updatedAt)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    .map<List<CloudProject>, CloudSyncState> { cloudProjects ->
                        val userCount = cloudProjects.count {
                            it.id !in com.kidgamer0022.VEXORA1.vfx.pro.data.SampleProjects.SEEDED_SAMPLE_IDS
                        }
                        CloudSyncState.Synced(count = userCount)
                    }
                    .catch { error ->
                        val firestoreError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (firestoreError == null && error is CancellationException) throw error
                        val rootError = firestoreError ?: error
                        Log.w(TAG, "Error observing cloud projects", rootError)
                        emit(CloudSyncState.Error(rootError.localizedMessage ?: "Failed to sync cloud projects"))
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = CloudSyncState.Syncing
            )
    } else {
        flowOf(CloudSyncState.LocalOnly).stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = CloudSyncState.LocalOnly
        )
    }

    val isCloudVideoLibraryAvailable: Boolean
        get() = videoLibraryRepository != null && currentUserId != null

    private val _videoLibraryLoading = MutableStateFlow(false)
    val videoLibraryLoading: StateFlow<Boolean> = _videoLibraryLoading.asStateFlow()

    private val _videoLibraryError = MutableStateFlow<String?>(null)
    val videoLibraryError: StateFlow<String?> = _videoLibraryError.asStateFlow()

    private val _videoLibraryRetryTrigger = MutableStateFlow(0)
    private val _localVideoLibraryClips = MutableStateFlow<List<VideoLibraryClip>>(emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val videoLibraryClips: StateFlow<List<VideoLibraryClip>> =
        if (videoLibraryRepository != null && currentUserId != null) {
            _videoLibraryRetryTrigger
                .flatMapLatest {
                    _videoLibraryLoading.value = true
                    _videoLibraryError.value = null
                    videoLibraryRepository.observePublicClips()
                        .onEach {
                            _videoLibraryLoading.value = false
                            _videoLibraryError.value = null
                        }
                        .catch { error ->
                            val firestoreError = generateSequence(error) { it.cause }
                                .filterIsInstance<FirebaseFirestoreException>()
                                .firstOrNull()
                            if (firestoreError == null && error is CancellationException) throw error
                            val rootError = firestoreError ?: error
                            Log.w(TAG, "Error observing video library clips", rootError)
                            _videoLibraryLoading.value = false
                            _videoLibraryError.value = rootError.localizedMessage
                                ?: "Failed to load shared video library"
                            emit(emptyList())
                        }
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = emptyList()
                )
        } else {
            _localVideoLibraryClips.asStateFlow()
        }

    private val _localAdminUnlocked = MutableStateFlow(false)
    val videoLibraryAdminUnlocked: StateFlow<Boolean> =
        if (videoLibraryRepository != null && currentUserId != null) {
            videoLibraryRepository.observeIsAdmin(currentUserId)
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(5000L),
                    initialValue = false
                )
        } else {
            _localAdminUnlocked.asStateFlow()
        }

    private val _downloadingClipProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val downloadingClipProgress: StateFlow<Map<String, Float>> = _downloadingClipProgress.asStateFlow()

    private val _downloadedClipUris = MutableStateFlow<Map<String, String>>(emptyMap())
    val downloadedClipUris: StateFlow<Map<String, String>> = _downloadedClipUris.asStateFlow()

    private val _isVideoLibraryBusy = MutableStateFlow(false)
    val isVideoLibraryBusy: StateFlow<Boolean> = _isVideoLibraryBusy.asStateFlow()

    // Landing View search & sorting state
    private val _projectSearchQuery = MutableStateFlow("")
    val projectSearchQuery: StateFlow<String> = _projectSearchQuery.asStateFlow()

    private val _projectSortMode = MutableStateFlow(ProjectSortMode.RECENT)
    val projectSortMode: StateFlow<ProjectSortMode> = _projectSortMode.asStateFlow()

    val filteredProjects: StateFlow<List<ProjectEntity>> = combine(
        savedProjects,
        _projectSearchQuery,
        _projectSortMode
    ) { list, query, sort ->
        val filtered = if (query.isBlank()) {
            list
        } else {
            list.filter { it.title.contains(query, ignoreCase = true) }
        }
        when (sort) {
            ProjectSortMode.RECENT -> filtered.sortedByDescending { it.updatedAt }
            ProjectSortMode.NAME -> filtered.sortedBy { it.title.lowercase() }
            ProjectSortMode.DURATION -> filtered.sortedByDescending { it.durationMs }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val marketplaceItems: StateFlow<List<MarketplaceItem>> = repository.marketplaceItems
    val musicTracks: StateFlow<List<MusicTrack>> = repository.musicTracks

    private val _selectedClipId = MutableStateFlow<String?>(null)
    val selectedClipId: StateFlow<String?> = _selectedClipId.asStateFlow()

    private val _selectedEffectId = MutableStateFlow<String?>(null)
    val selectedEffectId: StateFlow<String?> = _selectedEffectId.asStateFlow()

    private val _selectedMaskId = MutableStateFlow<String?>(null)
    val selectedMaskId: StateFlow<String?> = _selectedMaskId.asStateFlow()

    private val _isMaskCanvasDragEnabled = MutableStateFlow(true)
    val isMaskCanvasDragEnabled: StateFlow<Boolean> = _isMaskCanvasDragEnabled.asStateFlow()

    private val _activeToolTab = MutableStateFlow(EditorToolTab.TIMELINE)
    val activeToolTab: StateFlow<EditorToolTab> = _activeToolTab.asStateFlow()

    private val _activeProperty = MutableStateFlow(AnimatableProperty.SCALE)
    val activeProperty: StateFlow<AnimatableProperty> = _activeProperty.asStateFlow()

    private val _isEffectsAndElementsKeyframeSelected = MutableStateFlow(false)
    val isEffectsAndElementsKeyframeSelected: StateFlow<Boolean> =
        _isEffectsAndElementsKeyframeSelected.asStateFlow()

    private val _showScopes = MutableStateFlow(false)
    val showScopes: StateFlow<Boolean> = _showScopes.asStateFlow()

    private val _selectedScope = MutableStateFlow(ScopeMode.WAVEFORM)
    val selectedScope: StateFlow<ScopeMode> = _selectedScope.asStateFlow()

    private val _showExportDialog = MutableStateFlow(false)
    val showExportDialog: StateFlow<Boolean> = _showExportDialog.asStateFlow()

    private val _showAddLayerDialog = MutableStateFlow(false)
    val showAddLayerDialog: StateFlow<Boolean> = _showAddLayerDialog.asStateFlow()

    private val _initialAddLayerTab = MutableStateFlow(AddLayerTab.MEDIA)
    val initialAddLayerTab: StateFlow<AddLayerTab> = _initialAddLayerTab.asStateFlow()

    private val _initialAddSideTool = MutableStateFlow(AddSidePanelTool.NONE)
    val initialAddSideTool: StateFlow<AddSidePanelTool> = _initialAddSideTool.asStateFlow()

    private val _replacingClipId = MutableStateFlow<String?>(null)
    val replacingClipId: StateFlow<String?> = _replacingClipId.asStateFlow()

    private val _showProjectPicker = MutableStateFlow(false)
    val showProjectPicker: StateFlow<Boolean> = _showProjectPicker.asStateFlow()

    // Transform Lock States (1: Scale Position Lock, 2: Z-Depth Position XY Lock, 3: Rotate Position Lock)
    private val _isScalePositionLocked = MutableStateFlow(false)
    val isScalePositionLocked: StateFlow<Boolean> = _isScalePositionLocked.asStateFlow()

    private val _isZPositionLocked = MutableStateFlow(true)
    val isZPositionLocked: StateFlow<Boolean> = _isZPositionLocked.asStateFlow()

    private val _isRotatePositionLocked = MutableStateFlow(false)
    val isRotatePositionLocked: StateFlow<Boolean> = _isRotatePositionLocked.asStateFlow()

    // Studio Light Editor Modal State
    private val _lightStudioEditingClipId = MutableStateFlow<String?>(null)
    val lightStudioEditingClipId: StateFlow<String?> = _lightStudioEditingClipId.asStateFlow()

    // Marketplace & Music Library sheets
    private val _showMarketplaceSheet = MutableStateFlow(false)
    val showMarketplaceSheet: StateFlow<Boolean> = _showMarketplaceSheet.asStateFlow()

    private val _showMusicLibrarySheet = MutableStateFlow(false)
    val showMusicLibrarySheet: StateFlow<Boolean> = _showMusicLibrarySheet.asStateFlow()

    // Voice-over Sheet State
    private val _showVoiceOverSheet = MutableStateFlow(false)
    val showVoiceOverSheet: StateFlow<Boolean> = _showVoiceOverSheet.asStateFlow()

    // Text-to-Speech Sheet State
    private val _showTextToSpeechSheet = MutableStateFlow(false)
    val showTextToSpeechSheet: StateFlow<Boolean> = _showTextToSpeechSheet.asStateFlow()

    // Bottom Editing Dock & FX Browser Sheet/Dialog States
    private val _showLibraryHubSheet = MutableStateFlow(false)
    val showLibraryHubSheet: StateFlow<Boolean> = _showLibraryHubSheet.asStateFlow()

    private val _showEffectLibrarySheet = MutableStateFlow(false)
    val showEffectLibrarySheet: StateFlow<Boolean> = _showEffectLibrarySheet.asStateFlow()

    private val _initialEffectCategory = MutableStateFlow("All")
    val initialEffectCategory: StateFlow<String> = _initialEffectCategory.asStateFlow()

    private val _showVolumeDialog = MutableStateFlow(false)
    val showVolumeDialog: StateFlow<Boolean> = _showVolumeDialog.asStateFlow()

    private val _showAnimationsDialog = MutableStateFlow(false)
    val showAnimationsDialog: StateFlow<Boolean> = _showAnimationsDialog.asStateFlow()

    private val _favoriteEffectIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteEffectIds: StateFlow<Set<String>> = _favoriteEffectIds.asStateFlow()

    private val _showLayoutDialog = MutableStateFlow(false)
    val showLayoutDialog: StateFlow<Boolean> = _showLayoutDialog.asStateFlow()

    private val _showSplitPartsDialog = MutableStateFlow(false)
    val showSplitPartsDialog: StateFlow<Boolean> = _showSplitPartsDialog.asStateFlow()

    private val _showUpscaleDialog = MutableStateFlow(false)
    val showUpscaleDialog: StateFlow<Boolean> = _showUpscaleDialog.asStateFlow()

    private val _showFiltersDialog = MutableStateFlow(false)
    val showFiltersDialog: StateFlow<Boolean> = _showFiltersDialog.asStateFlow()

    private val newgroundsClient = NewgroundsAudioClient()
    private val _newgroundsTracks = MutableStateFlow<List<NewgroundsTrack>>(emptyList())
    val newgroundsTracks: StateFlow<List<NewgroundsTrack>> = _newgroundsTracks.asStateFlow()

    private val _isNewgroundsLoading = MutableStateFlow(false)
    val isNewgroundsLoading: StateFlow<Boolean> = _isNewgroundsLoading.asStateFlow()

    private val _newgroundsError = MutableStateFlow<String?>(null)
    val newgroundsError: StateFlow<String?> = _newgroundsError.asStateFlow()

    private val _newgroundsDownloadingProgress = MutableStateFlow<Map<String, Float>>(emptyMap())
    val newgroundsDownloadingProgress: StateFlow<Map<String, Float>> = _newgroundsDownloadingProgress.asStateFlow()

    private val _downloadedNewgroundsUris = MutableStateFlow<Map<String, String>>(emptyMap())
    val downloadedNewgroundsUris: StateFlow<Map<String, String>> = _downloadedNewgroundsUris.asStateFlow()

    // Giphy Stickers & GIFs Client State
    private val giphyClient = GiphyClient()
    private val _giphyStickers = MutableStateFlow<List<GiphyMediaItem>>(emptyList())
    val giphyStickers: StateFlow<List<GiphyMediaItem>> = _giphyStickers.asStateFlow()

    private val _isGiphyStickersLoading = MutableStateFlow(false)
    val isGiphyStickersLoading: StateFlow<Boolean> = _isGiphyStickersLoading.asStateFlow()

    private val _giphyStickersError = MutableStateFlow<String?>(null)
    val giphyStickersError: StateFlow<String?> = _giphyStickersError.asStateFlow()

    private val _giphyGifs = MutableStateFlow<List<GiphyMediaItem>>(emptyList())
    val giphyGifs: StateFlow<List<GiphyMediaItem>> = _giphyGifs.asStateFlow()

    private val _isGiphyGifsLoading = MutableStateFlow(false)
    val isGiphyGifsLoading: StateFlow<Boolean> = _isGiphyGifsLoading.asStateFlow()

    private val _giphyGifsError = MutableStateFlow<String?>(null)
    val giphyGifsError: StateFlow<String?> = _giphyGifsError.asStateFlow()

    private val _giphyDownloadingIds = MutableStateFlow<Set<String>>(emptySet())
    val giphyDownloadingIds: StateFlow<Set<String>> = _giphyDownloadingIds.asStateFlow()

    // AI Colorize Dialog State
    private val _showAiColorizeDialog = MutableStateFlow(false)
    val showAiColorizeDialog: StateFlow<Boolean> = _showAiColorizeDialog.asStateFlow()

    private val _isAiProcessing = MutableStateFlow(false)
    val isAiProcessing: StateFlow<Boolean> = _isAiProcessing.asStateFlow()

    private val _aiStatusMessage = MutableStateFlow<String?>(null)
    val aiStatusMessage: StateFlow<String?> = _aiStatusMessage.asStateFlow()

    private val _aiSuccessFeedback = MutableStateFlow<String?>(null)
    val aiSuccessFeedback: StateFlow<String?> = _aiSuccessFeedback.asStateFlow()

    // Global Undo & Redo Action Stack State
    val canUndo: StateFlow<Boolean> = repository.canUndo
    val canRedo: StateFlow<Boolean> = repository.canRedo
    val lastUndoDescription: StateFlow<String?> = repository.lastUndoDescription
    val lastRedoDescription: StateFlow<String?> = repository.lastRedoDescription

    private val _undoToastMessage = MutableStateFlow<String?>(null)
    val undoToastMessage: StateFlow<String?> = _undoToastMessage.asStateFlow()

    private val _isCameraTracking = MutableStateFlow(false)
    val isCameraTracking: StateFlow<Boolean> = _isCameraTracking.asStateFlow()

    private val _cameraTrackingStatus = MutableStateFlow<String?>(null)
    val cameraTrackingStatus: StateFlow<String?> = _cameraTrackingStatus.asStateFlow()

    // Pro Timeline & Editing Feature States
    private val _isMagneticSnapEnabled = MutableStateFlow(StudioSettingsManager.settings.value.defaultMagneticSnap)
    val isMagneticSnapEnabled: StateFlow<Boolean> = _isMagneticSnapEnabled.asStateFlow()

    private val _ramPreviewEnabled = MutableStateFlow(false)
    val ramPreviewEnabled: StateFlow<Boolean> = _ramPreviewEnabled.asStateFlow()

    private val _ramCacheProgress = MutableStateFlow(0f)
    val ramCacheProgress: StateFlow<Float> = _ramCacheProgress.asStateFlow()

    private var ramCacheJob: Job? = null
    private val cachedRamTransforms = ConcurrentHashMap<Long, Map<String, TransformState>>()

    private val _useProxies = MutableStateFlow(StudioSettingsManager.settings.value.defaultUseProxies)
    val useProxies: StateFlow<Boolean> = _useProxies.asStateFlow()

    private val _transitionEditingClipId = MutableStateFlow<String?>(null)
    val transitionEditingClipId: StateFlow<String?> = _transitionEditingClipId.asStateFlow()

    private val _exportPresets = MutableStateFlow(
        listOf(
            ExportPreset("ig_reels", "Reels 1080p", ExportResolution.FHD_1080P, FrameRate.FPS_60, 16f, isBuiltIn = true),
            ExportPreset("yt_standard", "YouTube HD", ExportResolution.FHD_1080P, FrameRate.FPS_30, 12f, isBuiltIn = true),
            ExportPreset("cinema_4k", "Cinema 4K", ExportResolution.UHD_4K, FrameRate.FPS_24, 35f, isBuiltIn = true)
        )
    )
    val exportPresets: StateFlow<List<ExportPreset>> = _exportPresets.asStateFlow()

    private val _batchExportQueue = MutableStateFlow<List<BatchExportJob>>(emptyList())
    val batchExportQueue: StateFlow<List<BatchExportJob>> = _batchExportQueue.asStateFlow()

    private val _isBatchExporting = MutableStateFlow(false)
    val isBatchExporting: StateFlow<Boolean> = _isBatchExporting.asStateFlow()

    private val _comparisonMode = MutableStateFlow(com.kidgamer0022.VEXORA1.vfx.pro.model.VideoComparisonMode.OFF)
    val comparisonMode: StateFlow<com.kidgamer0022.VEXORA1.vfx.pro.model.VideoComparisonMode> = _comparisonMode.asStateFlow()

    private val _comparisonSplitFraction = MutableStateFlow(0.5f)
    val comparisonSplitFraction: StateFlow<Float> = _comparisonSplitFraction.asStateFlow()

    private val _projectVersions = MutableStateFlow<List<com.kidgamer0022.VEXORA1.vfx.pro.model.ProjectVersionSnapshot>>(emptyList())
    val projectVersions: StateFlow<List<com.kidgamer0022.VEXORA1.vfx.pro.model.ProjectVersionSnapshot>> = _projectVersions.asStateFlow()

    private val _lastRelinkReport = MutableStateFlow<String?>(null)
    val lastRelinkReport: StateFlow<String?> = _lastRelinkReport.asStateFlow()

    private var batchQueueJob: kotlinx.coroutines.Job? = null

    init {
        val studioDefaults = StudioSettingsManager.settings.value
        renderPipeline.setHardwareAccelerationEnabled(studioDefaults.defaultHardwareAcceleration)
        renderPipeline.setPreviewRenderScale(studioDefaults.defaultPreviewScale)
        playbackEngine.setDuration(currentProject.value.durationMs)
        viewModelScope.launch {
            allProjects.collect { list ->
                com.kidgamer0022.VEXORA1.vfx.pro.engine.NestedCompositionRegistry.registerAll(list)
            }
        }
        viewModelScope.launch {
            currentProject.collect { proj ->
                com.kidgamer0022.VEXORA1.vfx.pro.engine.NestedCompositionRegistry.register(proj)
            }
        }
        if (firestoreRepository != null && currentUserId != null) {
            viewModelScope.launch {
                firestoreRepository.ensureUserProfile(
                    displayName = currentUserDisplayName ?: "NovaCut Creator",
                    photoUrl = currentUserPhotoUrl
                )
                com.kidgamer0022.VEXORA1.vfx.pro.data.SampleProjects.SEEDED_SAMPLE_IDS.forEach { sampleId ->
                    firestoreRepository.deleteCloudProject(sampleId)
                }
                _initialSeedFinished.value = true

                val initialCloud = firestoreRepository.getCloudProjects(currentUserId).getOrNull()
                    ?.filterNot { it.id in com.kidgamer0022.VEXORA1.vfx.pro.data.SampleProjects.SEEDED_SAMPLE_IDS }
                    ?.map { it.toRoomEntity() }
                if (initialCloud != null) {
                    val toUpload = repository.mergeFromCloud(initialCloud)
                    toUpload.forEach { localProj ->
                        val key = "${localProj.id}:${localProj.updatedAt}"
                        if (uploadedVersionKeys.add(key)) {
                            val res = firestoreRepository.upsertCloudProject(localProj)
                            if (res.isSuccess) {
                                repository.markProjectSyncedToCloud(localProj.id, localProj.updatedAt)
                            }
                        }
                    }
                }
            }
            @OptIn(FlowPreview::class)
            viewModelScope.launch {
                repository.currentProject
                    .drop(1)
                    .debounce(700L)
                    .collect { proj ->
                        if (proj.id != "__empty_draft__") {
                            val key = "${proj.id}:${proj.updatedAt}"
                            if (uploadedVersionKeys.add(key)) {
                                val res = firestoreRepository.upsertCloudProject(proj)
                                if (res.isSuccess) {
                                    repository.markProjectSyncedToCloud(proj.id, proj.updatedAt)
                                }
                            }
                        }
                    }
            }
        } else {
            _initialSeedFinished.value = true
        }
    }

    private fun syncCurrentProjectToCloud() {
        val repo = firestoreRepository ?: return
        val proj = currentProject.value
        if (proj.id == "__empty_draft__") return
        val key = "${proj.id}:${proj.updatedAt}"
        uploadedVersionKeys.add(key)
        viewModelScope.launch {
            val res = repo.upsertCloudProject(proj)
            if (res.isSuccess) {
                repository.markProjectSyncedToCloud(proj.id, proj.updatedAt)
            }
        }
    }

    fun retryCloudSync() {
        val repo = firestoreRepository ?: return
        viewModelScope.launch {
            repo.ensureUserProfile(
                displayName = currentUserDisplayName ?: "NovaCut Creator",
                photoUrl = currentUserPhotoUrl
            )
            val cur = currentProject.value
            if (cur.id != "__empty_draft__") {
                repo.upsertCloudProject(cur)
            }
            _cloudSyncRetryTrigger.value += 1
        }
    }

    // --- LANDING VIEW ACTIONS ---
    fun setProjectSearchQuery(query: String) {
        _projectSearchQuery.value = query
    }

    fun setProjectSortMode(mode: ProjectSortMode) {
        _projectSortMode.value = mode
    }

    fun renameProject(projectId: String, newTitle: String) {
        repository.renameProject(projectId, newTitle)
        firestoreRepository?.let { repo ->
            viewModelScope.launch {
                repo.renameCloudProject(projectId, newTitle)
            }
        }
    }

    fun deleteProject(projectId: String) {
        repository.deleteProject(projectId)
        firestoreRepository?.let { repo ->
            viewModelScope.launch {
                repo.deleteCloudProject(projectId)
            }
        }
    }

    fun duplicateProject(projectId: String) {
        repository.duplicateProject(projectId)
        syncCurrentProjectToCloud()
    }

    fun selectProject(projectId: String) {
        playbackEngine.pause()
        audioSynthesizerEngine.stop()
        repository.selectProject(projectId)
        val proj = repository.currentProject.value
        playbackEngine.setDuration(proj.durationMs)
        playbackEngine.seek(0L)
        _selectedClipId.value = proj.tracks.firstOrNull()?.clips?.firstOrNull()?.id
        _showProjectPicker.value = false
    }

    fun createProject(
        title: String,
        ratio: AspectRatio = StudioSettingsManager.settings.value.defaultAspectRatio,
        frameRate: FrameRate = StudioSettingsManager.settings.value.defaultFrameRate,
        resolution: ExportResolution = StudioSettingsManager.settings.value.defaultExportResolution,
        previewBgColorHex: Long? = null
    ) {
        val newProj = Project(
            title = title,
            aspectRatio = ratio,
            frameRate = frameRate,
            resolution = resolution,
            previewBgColorHex = previewBgColorHex,
            durationMs = 10_000L,
            tracks = listOf(
                Track(
                    name = "Main Video",
                    type = TrackType.MAIN_VIDEO,
                    clips = emptyList()
                )
            )
        )
        repository.createNewProject(newProj)
        selectProject(newProj.id)
        syncCurrentProjectToCloud()
    }

    fun createProjectFromTemplate(
        templateKey: String,
        title: String,
        ratio: AspectRatio,
        frameRate: FrameRate,
        resolution: ExportResolution
    ) {
        val mainTrackId = "track_main_${UUID.randomUUID().toString().take(4)}"
        val overlayTrackId = "track_overlay_${UUID.randomUUID().toString().take(4)}"
        val textTrackId = "track_text_${UUID.randomUUID().toString().take(4)}"
        val fxTrackId = "track_fx_${UUID.randomUUID().toString().take(4)}"

        val tracks = mutableListOf<Track>()
        when (templateKey) {
            "monochrome_noir" -> {
                tracks += Track(
                    id = mainTrackId,
                    name = "Main Video",
                    type = TrackType.MAIN_VIDEO,
                    clips = listOf(
                        ClipItem(
                            trackId = mainTrackId,
                            title = "Noir Film Matte",
                            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.COLOR_BG,
                            colorHex = 0xFF141414,
                            startTimeMs = 0L,
                            durationMs = 6000L,
                            colorGrading = ColorGradingSettings(contrast = 1.35f, saturation = 0.0f)
                        )
                    )
                )
                tracks += Track(
                    id = textTrackId,
                    name = "Text & Stickers",
                    type = TrackType.TEXT_STICKER,
                    clips = listOf(
                        ClipItem(
                            trackId = textTrackId,
                            title = "NOIR TITLE",
                            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.TEXT,
                            colorHex = 0xFFFFFFFF,
                            startTimeMs = 400L,
                            durationMs = 4800L,
                            textConfig = TextConfig(
                                text = "MONOCHROME",
                                fontSizeSp = 34f,
                                textColor = 0xFFFFFFFF,
                                isBold = true,
                                letterSpacing = 4f
                            )
                        )
                    )
                )
            }
            "animated_intro" -> {
                val plasmaPreset = com.kidgamer0022.VEXORA1.vfx.pro.data.EffectCatalog.allPresets.firstOrNull {
                    it.category == "Animated Backgrounds"
                }
                val bgEffects = if (plasmaPreset != null) {
                    listOf(
                        VideoEffect(
                            type = plasmaPreset.kernel.toLegacyEffectType(),
                            isEnabled = true,
                            intensity = plasmaPreset.defaultIntensity,
                            speed = plasmaPreset.defaultSpeed,
                            presetId = plasmaPreset.id,
                            customName = plasmaPreset.name,
                            category = plasmaPreset.category,
                            kernel = plasmaPreset.kernel,
                            colorHex = plasmaPreset.defaultColorHex,
                            paramA = plasmaPreset.defaultParamA,
                            paramB = plasmaPreset.defaultParamB,
                            paramALabel = plasmaPreset.paramALabel,
                            paramBLabel = plasmaPreset.paramBLabel,
                            paramC = plasmaPreset.defaultParamC,
                            paramCLabel = plasmaPreset.paramCLabel,
                            secondaryColorHex = plasmaPreset.defaultSecondaryColorHex,
                            supportsSecondaryColor = plasmaPreset.supportsSecondaryColor,
                            variantEnabled = plasmaPreset.defaultVariantEnabled,
                            variantLabel = plasmaPreset.variantLabel
                        )
                    )
                } else emptyList()
                tracks += Track(
                    id = mainTrackId,
                    name = "Main Video",
                    type = TrackType.MAIN_VIDEO,
                    clips = listOf(
                        ClipItem(
                            trackId = mainTrackId,
                            title = "Aurora Opener",
                            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.COLOR_BG,
                            colorHex = 0xFF101824,
                            startTimeMs = 0L,
                            durationMs = 6000L,
                            effects = bgEffects
                        )
                    )
                )
                tracks += Track(
                    id = textTrackId,
                    name = "Text & Stickers",
                    type = TrackType.TEXT_STICKER,
                    clips = listOf(
                        ClipItem(
                            trackId = textTrackId,
                            title = "Intro Headline",
                            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.TEXT,
                            colorHex = 0xFFFFFFFF,
                            startTimeMs = 300L,
                            durationMs = 5000L,
                            textConfig = TextConfig(
                                text = "STUDIO REEL",
                                fontSizeSp = 32f,
                                textColor = 0xFFFFFFFF,
                                isBold = true
                            )
                        )
                    )
                )
            }
            "camera_rig" -> {
                val nullId = "clip_null_${UUID.randomUUID().toString().take(6)}"
                tracks += Track(
                    id = mainTrackId,
                    name = "Main Video",
                    type = TrackType.MAIN_VIDEO,
                    clips = listOf(
                        ClipItem(
                            trackId = mainTrackId,
                            title = "Scene Backdrop",
                            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.COLOR_BG,
                            colorHex = 0xFF1B2330,
                            startTimeMs = 0L,
                            durationMs = 7000L,
                            parentClipId = nullId
                        )
                    )
                )
                tracks += Track(
                    id = overlayTrackId,
                    name = "Overlay Layers",
                    type = TrackType.OVERLAY,
                    clips = listOf(
                        ClipItem(
                            id = nullId,
                            trackId = overlayTrackId,
                            title = "Master Null Rig",
                            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.NULL_OBJECT,
                            colorHex = 0xFF00E5FF,
                            startTimeMs = 0L,
                            durationMs = 7000L,
                            nullConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.NullConfig()
                        )
                    )
                )
                tracks += Track(
                    id = fxTrackId,
                    name = "Effects & Filters",
                    type = TrackType.EFFECTS,
                    clips = listOf(
                        ClipItem(
                            trackId = fxTrackId,
                            title = "Cinema Push Camera",
                            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.CAMERA,
                            colorHex = 0xFF38BDF8,
                            startTimeMs = 0L,
                            durationMs = 7000L,
                            cameraConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.CameraConfig(
                                motionPreset = com.kidgamer0022.VEXORA1.vfx.pro.model.CameraMotionPreset.PUSH_IN,
                                vignette = 0.25f
                            )
                        )
                    )
                )
            }
            "beat_sync" -> {
                tracks += Track(
                    id = mainTrackId,
                    name = "Main Video",
                    type = TrackType.MAIN_VIDEO,
                    clips = listOf(
                        ClipItem(
                            trackId = mainTrackId,
                            title = "Beat Canvas",
                            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.COLOR_BG,
                            colorHex = 0xFF1E1E28,
                            startTimeMs = 0L,
                            durationMs = 6000L
                        )
                    )
                )
                tracks += Track(
                    id = textTrackId,
                    name = "Text & Stickers",
                    type = TrackType.TEXT_STICKER,
                    clips = listOf(
                        ClipItem(
                            trackId = textTrackId,
                            title = "Beat Badge",
                            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.STICKER,
                            colorHex = 0xFFFFB020,
                            startTimeMs = 0L,
                            durationMs = 6000L,
                            stickerConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.StickerConfig(
                                type = com.kidgamer0022.VEXORA1.vfx.pro.model.StickerType.STAR_AWARD,
                                primaryColorHex = 0xFFFFB020,
                                accentColorHex = 0xFF111827,
                                badgeText = "DROP"
                            )
                        )
                    )
                )
            }
            else -> {
                tracks += Track(
                    id = mainTrackId,
                    name = "Main Video",
                    type = TrackType.MAIN_VIDEO,
                    clips = emptyList()
                )
            }
        }

        val newProj = Project(
            title = title,
            aspectRatio = ratio,
            frameRate = frameRate,
            resolution = resolution,
            durationMs = 10_000L,
            tracks = tracks
        )
        repository.createNewProject(newProj)
        selectProject(newProj.id)
        syncCurrentProjectToCloud()
    }

    fun setToolTab(tab: EditorToolTab) {
        _activeToolTab.value = tab
    }

    fun selectClip(clipId: String?) {
        if (_selectedClipId.value != clipId) {
            _selectedEffectId.value = null
        }
        _selectedClipId.value = clipId
    }

    fun selectEffect(clipId: String, effectId: String?) {
        _selectedClipId.value = clipId
        _selectedEffectId.value = effectId
    }

    fun toggleEffectKeyframe(clipId: String, effectId: String, globalTimeMs: Long = playbackEngine.currentTimeMs.value) {
        toggleAllEffectKeyframes(clipId, effectId, globalTimeMs)
    }

    fun toggleEffectOptionKeyframe(
        clipId: String,
        effectId: String,
        paramKey: String,
        globalTimeMs: Long = playbackEngine.currentTimeMs.value
    ) {
        val clip = currentProject.value.findClip(clipId) ?: return
        val fx = clip.effects.firstOrNull { it.id == effectId } ?: return
        val localMs = (globalTimeMs - clip.startTimeMs).coerceIn(0L, clip.durationMs.coerceAtLeast(1L))
        val updated = fx.withToggledOptionKeyframe(paramKey, localMs)
        val hadKf = fx.hasParamKeyframeAt(paramKey, localMs)
        repository.updateClip(clipId, if (hadKf) "Remove Option Keyframe" else "Add Option Keyframe") { c ->
            c.copy(effects = c.effects.map { if (it.id == effectId) updated else it })
        }
        _selectedClipId.value = clipId
        _selectedEffectId.value = effectId
        _undoToastMessage.value = if (hadKf) "Removed keyframe ($paramKey)" else "Added keyframe ($paramKey)"
        syncCurrentProjectToCloud()
    }

    fun toggleAllEffectKeyframes(
        clipId: String,
        effectId: String,
        globalTimeMs: Long = playbackEngine.currentTimeMs.value
    ) {
        val clip = currentProject.value.findClip(clipId) ?: return
        val fx = clip.effects.firstOrNull { it.id == effectId } ?: return
        val localMs = (globalTimeMs - clip.startTimeMs).coerceIn(0L, clip.durationMs.coerceAtLeast(1L))
        val hadKf = fx.hasKeyframeAt(localMs)
        val updated = fx.withToggledAllOptionKeyframes(localMs)
        val label = if (hadKf) "Remove Effect Keyframe" else "Add Effect Keyframe"
        repository.updateClip(clipId, label) { c ->
            c.copy(effects = c.effects.map { if (it.id == effectId) updated else it })
        }
        _selectedClipId.value = clipId
        _selectedEffectId.value = effectId
        _undoToastMessage.value = if (hadKf) "Removed keyframe on '${fx.effectiveName}'" else "Keyframed all options on '${fx.effectiveName}'"
        syncCurrentProjectToCloud()
    }

    fun toggleElementParamKeyframe(
        clipId: String,
        paramKey: String,
        currentValue: Float,
        globalTimeMs: Long = playbackEngine.currentTimeMs.value
    ) {
        val clip = currentProject.value.findClip(clipId) ?: return
        val localMs = (globalTimeMs - clip.startTimeMs).coerceIn(0L, clip.durationMs.coerceAtLeast(1L))
        val hadKf = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.hasKeyframeAt(
            clip.elementParamKeyframes, paramKey, localMs
        )
        val nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.toggleKeyframe(
            clip.elementParamKeyframes, paramKey, currentValue, localMs
        )
        repository.updateClip(clipId, if (hadKf) "Remove Element Keyframe" else "Add Element Keyframe") { c ->
            c.copy(elementParamKeyframes = nextMap)
        }
        _undoToastMessage.value = if (hadKf) "Removed element keyframe" else "Added element keyframe"
        syncCurrentProjectToCloud()
    }

    fun toggleEffectsAndElementsKeyframe(
        clipId: String,
        globalTimeMs: Long = playbackEngine.currentTimeMs.value
    ) {
        val clip = currentProject.value.findClip(clipId) ?: return
        val localMs = (globalTimeMs - clip.startTimeMs).coerceIn(0L, clip.durationMs.coerceAtLeast(1L))
        val elementSnap = clip.snapshotElementParamsAt(globalTimeMs)
        val hasFxOrEl = clip.effects.any { it.hasKeyframeAt(localMs) } ||
            com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.hasAnyKeyframeAt(
                clip.elementParamKeyframes, localMs
            )

        if (clip.effects.isEmpty() && elementSnap.isEmpty()) {
            val hadOpacityKf = clip.hasKeyframeAt(AnimatableProperty.OPACITY, globalTimeMs)
            val evalOp = com.kidgamer0022.VEXORA1.vfx.pro.engine.KeyframeEvaluator.evaluateProperty(
                clip, AnimatableProperty.OPACITY, globalTimeMs
            )
            repository.toggleKeyframe(
                clipId = clipId,
                property = AnimatableProperty.OPACITY,
                playheadTimeMs = globalTimeMs,
                currentValue = evalOp
            )
            _undoToastMessage.value = if (hadOpacityKf) {
                "Removed Effects & Elements keyframe"
            } else {
                "Added Effects & Elements keyframe"
            }
            syncCurrentProjectToCloud()
            return
        }

        val tol = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.DEFAULT_TOLERANCE_MS
        if (hasFxOrEl) {
            val nextEffects = clip.effects.map { fx ->
                val cleanedParamMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.removeKeyframesAt(
                    fx.paramKeyframes, localMs, tol
                )
                val cleanedLegacy = fx.keyframes.filterNot { kotlin.math.abs(it.timeMs - localMs) <= tol }
                fx.copy(paramKeyframes = cleanedParamMap, keyframes = cleanedLegacy)
            }
            val nextElementMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.removeKeyframesAt(
                clip.elementParamKeyframes, localMs, tol
            )
            repository.updateClip(clipId, "Remove Effects & Elements Keyframe") { c ->
                c.copy(effects = nextEffects, elementParamKeyframes = nextElementMap)
            }
            _undoToastMessage.value = "Removed Effects & Elements keyframe"
        } else {
            val nextEffects = clip.effects.map { fx ->
                if (fx.hasKeyframeAt(localMs)) fx else fx.withToggledAllOptionKeyframes(localMs)
            }
            var nextElementMap = clip.elementParamKeyframes
            elementSnap.forEach { (k, v) ->
                nextElementMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.setKeyframeValue(
                    nextElementMap, k, v, localMs
                )
            }
            repository.updateClip(clipId, "Add Effects & Elements Keyframe") { c ->
                c.copy(effects = nextEffects, elementParamKeyframes = nextElementMap)
            }
            _undoToastMessage.value = "Added Effects & Elements keyframe"
        }
        _isEffectsAndElementsKeyframeSelected.value = true
        syncCurrentProjectToCloud()
    }

    fun clearEffectsAndElementsKeyframes(clipId: String) {
        val clip = currentProject.value.findClip(clipId) ?: return
        val nextEffects = clip.effects.map { fx ->
            fx.copy(paramKeyframes = emptyMap(), keyframes = emptyList())
        }
        repository.updateClip(clipId, "Clear Effects & Elements Keyframes") { c ->
            c.copy(effects = nextEffects, elementParamKeyframes = emptyMap())
        }
        _undoToastMessage.value = "Cleared Effects & Elements keyframes"
        syncCurrentProjectToCloud()
    }

    fun jumpToEffectsAndElementsKeyframe(clipId: String, next: Boolean) {
        val clip = currentProject.value.findClip(clipId) ?: return
        val times = clip.allEffectsAndElementsKeyframeTimesMs()
        if (times.isEmpty()) return
        val localMs = (playbackEngine.currentTimeMs.value - clip.startTimeMs).coerceIn(0L, clip.durationMs.coerceAtLeast(1L))
        val targetRelMs = if (next) {
            times.firstOrNull { it > localMs + 60L } ?: times.last()
        } else {
            times.lastOrNull { it < localMs - 60L } ?: times.first()
        }
        seek(clip.startTimeMs + targetRelMs)
    }

    fun selectEffectsAndElementsKeyframe() {
        _isEffectsAndElementsKeyframeSelected.value = true
    }

    fun setActiveProperty(prop: AnimatableProperty) {
        _isEffectsAndElementsKeyframeSelected.value = false
        _activeProperty.value = prop
    }

    fun toggleScopes() {
        _showScopes.value = !_showScopes.value
    }

    fun setScopeMode(mode: ScopeMode) {
        _selectedScope.value = mode
    }

    fun setShowExport(show: Boolean) {
        _showExportDialog.value = show
    }

    fun setShowAddLayer(show: Boolean) {
        if (!show) {
            _initialAddLayerTab.value = AddLayerTab.MEDIA
            _initialAddSideTool.value = AddSidePanelTool.NONE
            _replacingClipId.value = null
        }
        _showAddLayerDialog.value = show
    }

    fun openAddLayerOnTab(tab: AddLayerTab) {
        _replacingClipId.value = null
        _initialAddSideTool.value = AddSidePanelTool.NONE
        _initialAddLayerTab.value = tab
        _showAddLayerDialog.value = true
    }

    fun openAddLayerWithSideTool(sideTool: AddSidePanelTool) {
        _replacingClipId.value = null
        _initialAddSideTool.value = sideTool
        _showAddLayerDialog.value = true
    }

    fun openReplaceClipPicker() {
        val clipId = resolveTargetClipId()
        if (clipId == null) {
            _undoToastMessage.value = "Select a clip first to replace"
            return
        }
        val target = currentProject.value.findClip(clipId)
        _replacingClipId.value = clipId
        _initialAddSideTool.value = AddSidePanelTool.NONE
        _initialAddLayerTab.value = when (target?.type) {
            com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.AUDIO -> AddLayerTab.AUDIO
            com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.SHAPE -> AddLayerTab.SHAPE
            else -> AddLayerTab.MEDIA
        }
        _showAddLayerDialog.value = true
    }

    fun onAddLayerClipConfirmed(clip: ClipItem) {
        onAddLayerClipsConfirmed(listOf(clip))
    }

    fun onAddLayerClipsConfirmed(clips: List<ClipItem>) {
        if (clips.isEmpty()) {
            setShowAddLayer(false)
            return
        }
        val replaceTargetId = _replacingClipId.value
        if (replaceTargetId != null) {
            val first = clips.first()
            repository.replaceClipContent(replaceTargetId, first)
            _replacingClipId.value = null
            clips.drop(1).forEach { extra ->
                repository.addClipToTrack(extra.trackId, extra)
            }
            playbackEngine.setDuration(currentProject.value.durationMs)
            _undoToastMessage.value = "Replaced clip with '${first.title}'"
            syncCurrentProjectToCloud()
        } else {
            clips.forEach { clip ->
                repository.addClipToTrack(clip.trackId, clip)
                if (clip.type != com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.AUDIO) {
                    _selectedClipId.value = clip.id
                }
                when (clip.type) {
                    com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.MODEL_3D -> _activeToolTab.value = EditorToolTab.MODEL_3D
                    com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.NULL_OBJECT,
                    com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.CAMERA,
                    com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.LIGHT -> _activeToolTab.value = EditorToolTab.TIMELINE
                    else -> Unit
                }
            }
            playbackEngine.setDuration(currentProject.value.durationMs)
            _undoToastMessage.value = if (clips.size == 1) {
                "Imported '${clips.first().title}'"
            } else {
                "Imported ${clips.size} clips"
            }
            syncCurrentProjectToCloud()
        }
        setShowAddLayer(false)
    }

    fun setShowProjectPicker(show: Boolean) {
        _showProjectPicker.value = show
    }

    fun setShowMarketplace(show: Boolean) {
        _showMarketplaceSheet.value = show
    }

    fun setShowMusicLibrary(show: Boolean) {
        _showMusicLibrarySheet.value = show
        if (!show) {
            audioSynthesizerEngine.stop()
        }
    }

    fun setShowEffectLibrary(show: Boolean) {
        if (!show) {
            _initialEffectCategory.value = "All"
        }
        _showEffectLibrarySheet.value = show
    }

    fun openEffectLibraryCategory(category: String = "All") {
        _initialEffectCategory.value = category
        _showEffectLibrarySheet.value = true
    }

    fun setShowVolumeDialog(show: Boolean) {
        _showVolumeDialog.value = show
    }

    fun setShowAnimationsDialog(show: Boolean) {
        _showAnimationsDialog.value = show
    }

    fun toggleFavoriteEffect(presetId: String) {
        val cur = _favoriteEffectIds.value
        _favoriteEffectIds.value = if (cur.contains(presetId)) cur - presetId else cur + presetId
    }

    // --- GLOBAL UNDO & REDO ACTIONS ---
    fun undo() {
        val desc = repository.undo()
        if (desc != null) {
            playbackEngine.setDuration(currentProject.value.durationMs)
            _undoToastMessage.value = "Undone: $desc"
            syncCurrentProjectToCloud()
        }
    }

    fun redo() {
        val desc = repository.redo()
        if (desc != null) {
            playbackEngine.setDuration(currentProject.value.durationMs)
            _undoToastMessage.value = "Redone: $desc"
            syncCurrentProjectToCloud()
        }
    }

    fun clearUndoToast() {
        _undoToastMessage.value = null
    }

    fun togglePlay() {
        var maxFps = currentProject.value.frameRate.fps
        currentProject.value.tracks.forEach { track ->
            track.clips.forEach { clip ->
                clip.mediaUri?.let { uri ->
                    val clipFps = kotlin.math.round(com.kidgamer0022.VEXORA1.vfx.pro.engine.gpu.GpuTexturePool.getCachedClipMaxFps(uri)).toInt()
                    if (clipFps > maxFps) maxFps = clipFps
                }
            }
        }
        playbackEngine.setTargetFps(maxFps.coerceIn(24, 120))
        playbackEngine.togglePlay()
    }

    fun seek(timeMs: Long) {
        playbackEngine.seek(timeMs)
    }

    fun stepFrame(forward: Boolean) {
        var maxFps = currentProject.value.frameRate.fps
        currentProject.value.tracks.forEach { track ->
            track.clips.forEach { clip ->
                clip.mediaUri?.let { uri ->
                    val clipFps = kotlin.math.round(com.kidgamer0022.VEXORA1.vfx.pro.engine.gpu.GpuTexturePool.getCachedClipMaxFps(uri)).toInt()
                    if (clipFps > maxFps) maxFps = clipFps
                }
            }
        }
        playbackEngine.stepFrame(forward, maxFps.coerceIn(24, 120))
    }

    fun splitClip(clipId: String, splitTimeMs: Long) {
        repository.splitClipAtPlayhead(clipId, splitTimeMs)
        syncCurrentProjectToCloud()
    }

    fun duplicateClip(clipId: String): String? {
        val title = currentProject.value.findClip(clipId)?.title ?: "Clip"
        val newClipId = repository.duplicateClip(clipId)
        if (newClipId != null) {
            _selectedClipId.value = newClipId
            _undoToastMessage.value = "Duplicated '$title' to new layer"
        }
        syncCurrentProjectToCloud()
        return newClipId
    }

    fun deleteClip(clipId: String) {
        repository.deleteClip(clipId)
        if (_selectedClipId.value == clipId) {
            _selectedClipId.value = null
        }
        syncCurrentProjectToCloud()
    }

    fun toggleKeyframeOnSelectedClip() {
        toggleKeyframeForProperty(_activeProperty.value)
    }

    fun toggleKeyframeForProperty(prop: AnimatableProperty) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        _isEffectsAndElementsKeyframeSelected.value = false
        _activeProperty.value = prop
        val clip = currentProject.value.findClip(clipId) ?: return
        val curTime = playbackEngine.currentTimeMs.value

        val curVal = KeyframeEvaluator.evaluateProperty(clip, prop, curTime)
        val wasPresent = clip.hasKeyframeAt(prop, curTime)
        repository.toggleKeyframe(clipId, prop, curTime, curVal)
        _undoToastMessage.value = if (wasPresent) {
            "Removed ${prop.displayName} keyframe"
        } else {
            "Added ${prop.displayName} keyframe"
        }
        syncCurrentProjectToCloud()
    }

    fun jumpToAdjacentKeyframe(next: Boolean) {
        val clipId = resolveTargetClipId() ?: return
        val clip = currentProject.value.findClip(clipId) ?: return
        val prop = _activeProperty.value
        val keyframes = clip.keyframeTracks[prop]?.keyframes?.sortedBy { it.timeMs }.orEmpty()
        if (keyframes.isEmpty()) return

        val relTime = playbackEngine.currentTimeMs.value - clip.startTimeMs
        val targetKf = if (next) {
            keyframes.firstOrNull { it.timeMs > relTime + 40L } ?: keyframes.last()
        } else {
            keyframes.lastOrNull { it.timeMs < relTime - 40L } ?: keyframes.first()
        }
        playbackEngine.pause()
        playbackEngine.seek(clip.startTimeMs + targetKf.timeMs)
    }

    fun clearKeyframesForProperty(property: AnimatableProperty) {
        val clipId = resolveTargetClipId() ?: return
        repository.clearKeyframesForProperty(clipId, property)
        _undoToastMessage.value = "Cleared ${property.displayName} keyframes"
        syncCurrentProjectToCloud()
    }

    fun deleteKeyframe(property: AnimatableProperty, keyframeId: String) {
        val clipId = resolveTargetClipId() ?: return
        repository.deleteKeyframe(clipId, property, keyframeId)
        _undoToastMessage.value = "Removed ${property.displayName} keyframe"
        syncCurrentProjectToCloud()
    }

    fun deleteKeyframeAtPlayhead(property: AnimatableProperty) {
        val clipId = resolveTargetClipId() ?: return
        repository.deleteKeyframeAtTime(clipId, property, playbackEngine.currentTimeMs.value)
        _undoToastMessage.value = "Removed ${property.displayName} keyframe"
        syncCurrentProjectToCloud()
    }

    fun updateKeyframeEasing(property: AnimatableProperty, keyframeId: String, easing: EasingType) {
        val clipId = resolveTargetClipId() ?: return
        repository.updateKeyframeEasing(clipId, property, keyframeId, easing)
        syncCurrentProjectToCloud()
    }

    fun toggleMoveKeyframe() {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        _isEffectsAndElementsKeyframeSelected.value = false
        _activeProperty.value = AnimatableProperty.POSITION_X
        val clip = currentProject.value.findClip(clipId) ?: return
        val curTime = playbackEngine.currentTimeMs.value
        val curX = KeyframeEvaluator.evaluateProperty(clip, AnimatableProperty.POSITION_X, curTime)
        val curY = KeyframeEvaluator.evaluateProperty(clip, AnimatableProperty.POSITION_Y, curTime)
        val added = repository.toggleMoveKeyframe(clipId, curTime, curX, curY)
        _undoToastMessage.value = if (added) "Added Move keyframe" else "Removed Move keyframe"
        syncCurrentProjectToCloud()
    }

    fun deleteMoveKeyframeAtPlayhead() {
        val clipId = resolveTargetClipId() ?: return
        repository.deleteMoveKeyframeAtTime(clipId, playbackEngine.currentTimeMs.value)
        _undoToastMessage.value = "Removed Move keyframe"
        syncCurrentProjectToCloud()
    }

    fun clearMoveKeyframes() {
        val clipId = resolveTargetClipId() ?: return
        repository.clearMoveKeyframes(clipId)
        _undoToastMessage.value = "Cleared Move keyframes"
        syncCurrentProjectToCloud()
    }

    fun toggleScalePositionLock() {
        val next = !_isScalePositionLocked.value
        _isScalePositionLocked.value = next
        _undoToastMessage.value = if (next) {
            "Position locked during scaling"
        } else {
            "Position unlocked during scaling"
        }
    }

    fun setScalePositionLocked(locked: Boolean) {
        _isScalePositionLocked.value = locked
    }

    fun toggleZPositionLock() {
        val next = !_isZPositionLocked.value
        _isZPositionLocked.value = next
        _undoToastMessage.value = if (next) {
            "Position locked during Z depth adjustment"
        } else {
            "Position unlocked during Z depth adjustment"
        }
    }

    fun setZPositionLocked(locked: Boolean) {
        _isZPositionLocked.value = locked
    }

    fun toggleRotatePositionLock() {
        val next = !_isRotatePositionLocked.value
        _isRotatePositionLocked.value = next
        _undoToastMessage.value = if (next) {
            "Position locked during rotation"
        } else {
            "Position unlocked during rotation"
        }
    }

    fun setRotatePositionLocked(locked: Boolean) {
        _isRotatePositionLocked.value = locked
    }

    fun setMovePosition(posX: Float, posY: Float, posZ: Float? = null, respectZPositionLock: Boolean = false) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        val curTime = playbackEngine.currentTimeMs.value
        val curEval = currentProject.value.findClip(clipId)?.let { KeyframeEvaluator.evaluateClipTransform(it, curTime) }
        val lockXy = respectZPositionLock && _isZPositionLocked.value && posZ != null
        val effX = if (lockXy && curEval != null) curEval.positionX else posX
        val effY = if (lockXy && curEval != null) curEval.positionY else posY
        repository.setMoveValues(clipId, curTime, effX, effY, posZ)
    }

    fun adjustMoveDelta(deltaX: Float, deltaY: Float, deltaZ: Float? = null, respectZPositionLock: Boolean = false) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        val lockXy = respectZPositionLock && _isZPositionLocked.value && deltaZ != null && kotlin.math.abs(deltaZ) > 0.001f
        val effDx = if (lockXy) 0f else deltaX
        val effDy = if (lockXy) 0f else deltaY
        repository.adjustMoveDelta(clipId, playbackEngine.currentTimeMs.value, effDx, effDy, deltaZ)
    }

    fun setRotationValue(degrees: Float) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        repository.setKeyframeValue(
            clipId = clipId,
            property = AnimatableProperty.ROTATION,
            playheadTimeMs = playbackEngine.currentTimeMs.value,
            newValue = degrees,
            autoCreateIfTrackExists = true
        )
    }

    fun adjustRotationDelta(deltaDegrees: Float) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        repository.adjustRotationDelta(clipId, playbackEngine.currentTimeMs.value, deltaDegrees)
    }

    fun setScaleValues(scaleX: Float, scaleY: Float) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        repository.setScaleValues(clipId, playbackEngine.currentTimeMs.value, scaleX, scaleY)
    }

    fun adjustScaleFactor(factorX: Float, factorY: Float, linked: Boolean) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        repository.adjustScaleFactor(clipId, playbackEngine.currentTimeMs.value, factorX, factorY, linked)
    }

    fun setSkewValues(skewX: Float, skewY: Float) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        repository.setSkewValues(clipId, playbackEngine.currentTimeMs.value, skewX, skewY)
    }

    fun setClipOpacity(opacity: Float) {
        updatePropertyValue(AnimatableProperty.OPACITY, opacity.coerceIn(0f, 1f))
    }

    fun toggleClipFlip(horizontal: Boolean) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        val next = repository.toggleClipFlip(clipId, horizontal)
        if (next != null) {
            _undoToastMessage.value = if (horizontal) {
                if (next) "Flipped horizontally" else "Restored horizontal orientation"
            } else {
                if (next) "Flipped vertically" else "Restored vertical orientation"
            }
            syncCurrentProjectToCloud()
        }
    }

    fun adjustSkewDelta(deltaSkewX: Float, deltaSkewY: Float) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        repository.adjustSkewDelta(clipId, playbackEngine.currentTimeMs.value, deltaSkewX, deltaSkewY)
    }

    fun toggleTransformPadKeyframe(mode: com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TransformPadMode) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        _isEffectsAndElementsKeyframeSelected.value = false
        val clip = currentProject.value.findClip(clipId) ?: return
        val curTime = playbackEngine.currentTimeMs.value
        val eval = KeyframeEvaluator.evaluateClipTransform(clip, curTime)
        when (mode) {
            com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TransformPadMode.MOVE -> {
                _activeProperty.value = AnimatableProperty.POSITION_X
                val added = repository.toggleMoveKeyframe(clipId, curTime, eval.positionX, eval.positionY)
                if (kotlin.math.abs(eval.positionZ) > 0.01f || clip.hasKeyframeAt(AnimatableProperty.POSITION_Z, curTime)) {
                    repository.toggleKeyframe(clipId, AnimatableProperty.POSITION_Z, curTime, eval.positionZ)
                }
                _undoToastMessage.value = if (added) "Added Move keyframe" else "Removed Move keyframe"
                syncCurrentProjectToCloud()
            }
            com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TransformPadMode.ROTATE -> toggleKeyframeForProperty(AnimatableProperty.ROTATION)
            com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TransformPadMode.SCALE -> {
                _activeProperty.value = AnimatableProperty.SCALE
                val wasPresent = clip.hasKeyframeAt(AnimatableProperty.SCALE, curTime) ||
                    clip.hasKeyframeAt(AnimatableProperty.SCALE_Y, curTime)
                repository.toggleKeyframe(clipId, AnimatableProperty.SCALE, curTime, eval.scaleX)
                if (kotlin.math.abs(eval.scaleY - eval.scaleX) > 0.005f || clip.hasKeyframeAt(AnimatableProperty.SCALE_Y, curTime)) {
                    repository.toggleKeyframe(clipId, AnimatableProperty.SCALE_Y, curTime, eval.scaleY)
                }
                _undoToastMessage.value = if (wasPresent) "Removed Scale keyframe" else "Added Scale keyframe"
                syncCurrentProjectToCloud()
            }
            com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TransformPadMode.SKEW -> {
                _activeProperty.value = AnimatableProperty.SKEW_X
                val added = repository.toggleSkewKeyframe(clipId, curTime, eval.skewX, eval.skewY)
                _undoToastMessage.value = if (added) "Added Transform skew keyframe" else "Removed Transform skew keyframe"
                syncCurrentProjectToCloud()
            }
        }
    }

    fun resetTransformPadMode(mode: com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TransformPadMode) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        val curTime = playbackEngine.currentTimeMs.value
        when (mode) {
            com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TransformPadMode.MOVE -> {
                repository.setMoveValues(clipId, curTime, 0f, 0f, 0f)
                _undoToastMessage.value = "Reset Move (X, Y, Z)"
            }
            com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TransformPadMode.ROTATE -> {
                repository.setKeyframeValue(clipId, AnimatableProperty.ROTATION, curTime, 0f)
                _undoToastMessage.value = "Reset Rotation"
            }
            com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TransformPadMode.SCALE -> {
                repository.setScaleValues(clipId, curTime, 1.0f, 1.0f)
                _undoToastMessage.value = "Reset Scale"
            }
            com.kidgamer0022.VEXORA1.vfx.pro.ui.components.TransformPadMode.SKEW -> {
                repository.setSkewValues(clipId, curTime, 0f, 0f)
                _undoToastMessage.value = "Reset Skew"
            }
        }
        syncCurrentProjectToCloud()
    }

    fun updateMoveKeyframeEasing(relTimeMs: Long, easing: EasingType) {
        val clipId = resolveTargetClipId() ?: return
        repository.updateMoveKeyframeEasing(clipId, relTimeMs, easing)
        syncCurrentProjectToCloud()
    }

    fun togglePivotKeyframe() {
        val clipId = resolveTargetClipId() ?: return
        _isEffectsAndElementsKeyframeSelected.value = false
        val clip = currentProject.value.findClip(clipId) ?: return
        val curTime = playbackEngine.currentTimeMs.value
        val curX = KeyframeEvaluator.evaluateProperty(clip, AnimatableProperty.PIVOT_X, curTime)
        val curY = KeyframeEvaluator.evaluateProperty(clip, AnimatableProperty.PIVOT_Y, curTime)
        val added = repository.togglePivotKeyframe(clipId, curTime, curX, curY)
        _undoToastMessage.value = if (added) "Added Pivot keyframe" else "Removed Pivot keyframe"
        syncCurrentProjectToCloud()
    }

    fun deletePivotKeyframeAtPlayhead() {
        val clipId = resolveTargetClipId() ?: return
        repository.deletePivotKeyframeAtTime(clipId, playbackEngine.currentTimeMs.value)
        _undoToastMessage.value = "Removed Pivot keyframe"
        syncCurrentProjectToCloud()
    }

    fun clearPivotKeyframes() {
        val clipId = resolveTargetClipId() ?: return
        repository.clearPivotKeyframes(clipId)
        _undoToastMessage.value = "Cleared Pivot keyframes"
        syncCurrentProjectToCloud()
    }

    fun setPivotPosition(pX: Float, pY: Float) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        repository.setPivotValues(clipId, playbackEngine.currentTimeMs.value, pX, pY)
    }

    fun updatePivotKeyframeEasing(relTimeMs: Long, easing: EasingType) {
        val clipId = resolveTargetClipId() ?: return
        repository.updatePivotKeyframeEasing(clipId, relTimeMs, easing)
        syncCurrentProjectToCloud()
    }

    fun updateShapeConfig(clipId: String, config: com.kidgamer0022.VEXORA1.vfx.pro.model.ShapeConfig) {
        val currentMs = playbackEngine.currentTimeMs.value
        val clip = currentProject.value.findClip(clipId)
        if (clip != null) {
            val prevEval = clip.evaluateShapeAt(currentMs) ?: clip.shapeConfig
            val localMs = (currentMs - clip.startTimeMs).coerceIn(0L, clip.durationMs.coerceAtLeast(1L))
            var nextMap = clip.elementParamKeyframes
            if (prevEval != null) {
                if (kotlin.math.abs(prevEval.strokeWidth - config.strokeWidth) > 0.01f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "shape_strokeWidth", config.strokeWidth, localMs)
                }
                if (kotlin.math.abs(prevEval.cornerRadius - config.cornerRadius) > 0.01f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "shape_cornerRadius", config.cornerRadius, localMs)
                }
            }
            if (nextMap !== clip.elementParamKeyframes) {
                repository.updateClip(clipId, "Edit Shape", coalesceIntervalMs = 200L) { c ->
                    c.copy(shapeConfig = config, elementParamKeyframes = nextMap)
                }
                syncCurrentProjectToCloud()
                return
            }
        }
        repository.updateShapeConfig(clipId, config)
        syncCurrentProjectToCloud()
    }

    fun updateGradientConfig(clipId: String, config: com.kidgamer0022.VEXORA1.vfx.pro.model.GradientConfig) {
        val currentMs = playbackEngine.currentTimeMs.value
        val clip = currentProject.value.findClip(clipId) ?: return
        val prevEval = clip.evaluateGradientAt(currentMs) ?: clip.gradientConfig
        val localMs = (currentMs - clip.startTimeMs).coerceIn(0L, clip.durationMs.coerceAtLeast(1L))
        var nextMap = clip.elementParamKeyframes
        if (prevEval != null) {
            if (kotlin.math.abs(prevEval.angleDeg - config.angleDeg) > 0.05f) {
                nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(
                    nextMap, com.kidgamer0022.VEXORA1.vfx.pro.model.GradientConfig.KEY_ANGLE, config.angleDeg, localMs
                )
            }
            if (kotlin.math.abs(prevEval.midpoint - config.midpoint) > 0.002f) {
                nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(
                    nextMap, com.kidgamer0022.VEXORA1.vfx.pro.model.GradientConfig.KEY_MIDPOINT, config.midpoint, localMs
                )
            }
            if (kotlin.math.abs(prevEval.opacity - config.opacity) > 0.002f) {
                nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(
                    nextMap, com.kidgamer0022.VEXORA1.vfx.pro.model.GradientConfig.KEY_OPACITY, config.opacity, localMs
                )
            }
            if (kotlin.math.abs(prevEval.animateSpeed - config.animateSpeed) > 0.005f) {
                nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(
                    nextMap, com.kidgamer0022.VEXORA1.vfx.pro.model.GradientConfig.KEY_ANIMATE_SPEED, config.animateSpeed, localMs
                )
            }
        }
        repository.updateClip(clipId, "Edit Gradient", coalesceIntervalMs = 180L) { c ->
            c.copy(
                colorHex = config.startColorHex,
                gradientConfig = config,
                elementParamKeyframes = nextMap
            )
        }
        syncCurrentProjectToCloud()
    }

    fun updateAnimatedBgClip(updatedClip: com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem) {
        repository.updateClip(updatedClip.id, "Edit Animated Background") {
            updatedClip
        }
        playbackEngine.setDuration(currentProject.value.durationMs)
        _undoToastMessage.value = "Updated '${updatedClip.title}'"
        syncCurrentProjectToCloud()
    }

    fun updateLightConfig(clipId: String, config: com.kidgamer0022.VEXORA1.vfx.pro.model.LightConfig) {
        val currentMs = playbackEngine.currentTimeMs.value
        val clip = currentProject.value.findClip(clipId)
        if (clip != null) {
            val prevEval = clip.evaluateLightAt(currentMs) ?: clip.lightConfig
            val localMs = (currentMs - clip.startTimeMs).coerceIn(0L, clip.durationMs.coerceAtLeast(1L))
            var nextMap = clip.elementParamKeyframes
            if (prevEval != null) {
                if (kotlin.math.abs(prevEval.intensity - config.intensity) > 0.005f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "light_intensity", config.intensity, localMs)
                }
                if (kotlin.math.abs(prevEval.rays - config.rays) > 0.005f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "light_rays", config.rays, localMs)
                }
                if (kotlin.math.abs(prevEval.glowAmount - config.glowAmount) > 0.005f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "light_glow", config.glowAmount, localMs)
                }
                if (kotlin.math.abs(prevEval.radius - config.radius) > 0.5f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "light_radius", config.radius, localMs)
                }
                if (kotlin.math.abs(prevEval.falloff - config.falloff) > 0.005f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "light_falloff", config.falloff, localMs)
                }
                if (kotlin.math.abs(prevEval.angleDegrees - config.angleDegrees) > 0.1f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "light_angle", config.angleDegrees, localMs)
                }
                if (kotlin.math.abs(prevEval.coneSpreadDegrees - config.coneSpreadDegrees) > 0.1f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "light_spread", config.coneSpreadDegrees, localMs)
                }
            }
            if (nextMap !== clip.elementParamKeyframes) {
                repository.updateClip(clipId, "Edit Light", coalesceIntervalMs = 180L) { c ->
                    c.copy(lightConfig = config, colorHex = config.colorHex, elementParamKeyframes = nextMap)
                }
                syncCurrentProjectToCloud()
                return
            }
        }
        repository.updateLightConfig(clipId, config)
        syncCurrentProjectToCloud()
    }

    fun openLightStudioForClip(clipId: String) {
        _selectedClipId.value = clipId
        _lightStudioEditingClipId.value = clipId
    }

    fun closeLightStudio() {
        _lightStudioEditingClipId.value = null
    }

    fun addQuickTextLayer() {
        val created = repository.addQuickTextClip(playheadTimeMs = playbackEngine.currentTimeMs.value)
        _selectedClipId.value = created.id
        _activeToolTab.value = EditorToolTab.TIMELINE
        _undoToastMessage.value = "Added Text Layer"
        syncCurrentProjectToCloud()
    }

    fun updateClipTransform(
        clipId: String,
        panX: Float,
        panY: Float,
        zoom: Float,
        rot: Float,
        isMultiTouch: Boolean = false
    ) {
        val curTime = playbackEngine.currentTimeMs.value
        val lockPosDuringMultiTouch = isMultiTouch && (_isScalePositionLocked.value || _isRotatePositionLocked.value)
        val lockPosDuringScale = _isScalePositionLocked.value && kotlin.math.abs(zoom - 1f) > 0.0001f
        val lockPosDuringRotate = _isRotatePositionLocked.value && kotlin.math.abs(rot) > 0.001f
        val lockPosition = lockPosDuringMultiTouch || lockPosDuringScale || lockPosDuringRotate
        repository.updateClipTransformByDelta(
            clipId = clipId,
            playheadTimeMs = curTime,
            panDeltaX = if (lockPosition) 0f else panX,
            panDeltaY = if (lockPosition) 0f else panY,
            zoomFactor = zoom,
            rotationDelta = rot,
            snapToCenter = _isMagneticSnapEnabled.value
        )
    }

    fun updatePreviewBackgroundColor(colorHex: Long?) {
        val updated = currentProject.value.copy(previewBgColorHex = colorHex)
        repository.updateCurrentProject(updated, actionDescription = "Change Background Color")
        _undoToastMessage.value = if (colorHex == null) "Backdrop: Transparency Checker" else "Updated canvas background color"
        syncCurrentProjectToCloud()
    }

    fun applyEffectsAndGradingToClip(
        clipId: String,
        effects: List<VideoEffect>,
        grading: ColorGradingSettings? = null
    ) {
        repository.updateClip(clipId, "Apply Effects Chain") { clip ->
            clip.copy(
                effects = effects,
                colorGrading = grading ?: clip.colorGrading
            )
        }
        _undoToastMessage.value = "Applied ${effects.size} effect(s)"
        syncCurrentProjectToCloud()
    }

    fun replaceKeyframesOnClip(
        clipId: String,
        property: AnimatableProperty,
        keyframes: List<Keyframe>
    ) {
        repository.updateClip(clipId, "Bake ${property.displayName} Keyframes") { clip ->
            val updatedTracks = clip.keyframeTracks.toMutableMap()
            updatedTracks[property] = KeyframeTrack(property = property, keyframes = keyframes.sortedBy { it.timeMs })
            clip.copy(keyframeTracks = updatedTracks)
        }
        _undoToastMessage.value = "Baked ${keyframes.size} ${property.displayName} keyframes"
        syncCurrentProjectToCloud()
    }

    fun applyClipSpeedById(clipId: String, speed: Float) {
        val clip = currentProject.value.findClip(clipId) ?: return
        repository.updateClipSpeed(clipId, speed.coerceIn(0.1f, 8.0f), clip.preserveAudioPitch, clip.isReversed, true)
        playbackEngine.setDuration(currentProject.value.durationMs)
        _undoToastMessage.value = "Applied speed curve (${String.format(java.util.Locale.US, "%.2fx", speed)} avg)"
        syncCurrentProjectToCloud()
    }

    fun applySeamlessLoop(clipId: String, mode: SeamlessLoopMode, crossfadeMs: Long) {
        val clip = currentProject.value.findClip(clipId) ?: return
        when (mode) {
            SeamlessLoopMode.PING_PONG -> {
                val mirror = clip.copy(
                    id = UUID.randomUUID().toString(),
                    title = "${clip.title} (Rev Loop)",
                    startTimeMs = clip.endTimeMs,
                    isReversed = !clip.isReversed
                )
                repository.addClipToTrack(clip.trackId, mirror)
            }
            SeamlessLoopMode.CROSSFADE -> {
                val safeFade = crossfadeMs.coerceIn(150L, (clip.durationMs / 2L).coerceAtLeast(150L))
                val nextStart = (clip.endTimeMs - safeFade).coerceAtLeast(clip.startTimeMs + 250L)
                val nextLoop = clip.copy(
                    id = UUID.randomUUID().toString(),
                    title = "${clip.title} (Loop)",
                    startTimeMs = nextStart,
                    inTransition = ClipTransition(TransitionType.CROSS_FADE, safeFade)
                )
                repository.addClipToTrack(clip.trackId, nextLoop)
            }
            SeamlessLoopMode.HARD_TRIM -> {
                val nextLoop = clip.copy(
                    id = UUID.randomUUID().toString(),
                    title = "${clip.title} (Loop)",
                    startTimeMs = clip.endTimeMs,
                    inTransition = null
                )
                repository.addClipToTrack(clip.trackId, nextLoop)
            }
        }
        playbackEngine.setDuration(currentProject.value.durationMs)
        _undoToastMessage.value = "Created ${mode.label} loop"
        syncCurrentProjectToCloud()
    }

    fun copyMotionKeyframes(fromClipId: String, toClipId: String) {
        val source = currentProject.value.findClip(fromClipId) ?: return
        if (fromClipId == toClipId) return
        val motionProps = setOf(
            AnimatableProperty.POSITION_X,
            AnimatableProperty.POSITION_Y,
            AnimatableProperty.SCALE,
            AnimatableProperty.SCALE_Y,
            AnimatableProperty.ROTATION
        )
        val copied = source.keyframeTracks.filterKeys { it in motionProps }
        repository.updateClip(toClipId, "Transfer Motion Keyframes") { target ->
            target.copy(keyframeTracks = target.keyframeTracks + copied)
        }
        _undoToastMessage.value = "Transferred ${copied.size} motion track(s)"
        syncCurrentProjectToCloud()
    }

    fun snapClipStartToTime(clipId: String, newStartMs: Long) {
        val safeStart = newStartMs.coerceAtLeast(0L)
        repository.updateClip(clipId, "Snap Clip to Beat") { clip ->
            clip.copy(startTimeMs = safeStart)
        }
        playbackEngine.setDuration(currentProject.value.durationMs)
        _undoToastMessage.value = "Aligned clip to ${safeStart}ms"
        syncCurrentProjectToCloud()
    }

    fun addGeneratedAudioClip(asset: ElevenLabsAudioAsset, isSfx: Boolean) {
        val proj = currentProject.value
        val audioTrackId = proj.tracks.firstOrNull { it.type == TrackType.AUDIO }?.id ?: ""
        val estimatedDurMs = if (isSfx) 3200L else 5000L
        val clip = ClipItem(
            trackId = audioTrackId,
            title = asset.title.take(28),
            type = ClipType.AUDIO,
            mediaUri = asset.uriString,
            colorHex = if (isSfx) 0xFF7C4DFF else 0xFF00BFA5,
            startTimeMs = playbackEngine.currentTimeMs.value,
            durationMs = estimatedDurMs,
            volume = 1.0f
        )
        addClip(clip)
        _undoToastMessage.value = if (isSfx) "Added AI SFX to timeline" else "Added ElevenLabs voiceover"
    }

    fun addGeneratedImageClip(asset: AiGeneratedImageAsset, title: String) {
        val proj = currentProject.value
        val videoTrackId = proj.tracks.firstOrNull { it.type == TrackType.MAIN_VIDEO }?.id ?: ""
        val clip = ClipItem(
            trackId = videoTrackId,
            title = title.ifBlank { asset.prompt.take(22) },
            type = ClipType.VIDEO_SAMPLE,
            mediaUri = asset.uriString,
            colorHex = 0xFF1A2233,
            startTimeMs = playbackEngine.currentTimeMs.value,
            durationMs = 4000L
        )
        addClip(clip)
        _undoToastMessage.value = "Added AI image to timeline"
    }

    fun updatePropertyValue(property: AnimatableProperty, newValue: Float) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        val curTime = playbackEngine.currentTimeMs.value
        repository.setKeyframeValue(
            clipId = clipId,
            property = property,
            playheadTimeMs = curTime,
            newValue = newValue,
            autoCreateIfTrackExists = true
        )
    }

    fun updateColorGrading(grading: ColorGradingSettings) {
        val clipId = _selectedClipId.value
        repository.setColorGradingSettings(clipId, grading, playbackEngine.currentTimeMs.value)
    }

    fun addEffect(type: EffectType) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        repository.updateClip(clipId, "Add ${type.displayName} Effect") { clip ->
            clip.copy(effects = clip.effects + VideoEffect(type = type))
        }
        syncCurrentProjectToCloud()
    }

    fun addEffectPreset(preset: EffectPreset) {
        val effect = VideoEffect(
            type = preset.kernel.toLegacyEffectType(),
            isEnabled = true,
            intensity = preset.defaultIntensity,
            speed = preset.defaultSpeed,
            presetId = preset.id,
            customName = preset.name,
            category = preset.category,
            kernel = preset.kernel,
            colorHex = preset.defaultColorHex,
            paramA = preset.defaultParamA,
            paramB = preset.defaultParamB,
            paramALabel = preset.paramALabel,
            paramBLabel = preset.paramBLabel,
            paramC = preset.defaultParamC,
            paramCLabel = preset.paramCLabel,
            secondaryColorHex = preset.defaultSecondaryColorHex,
            supportsSecondaryColor = preset.supportsSecondaryColor,
            variantEnabled = preset.defaultVariantEnabled,
            variantLabel = preset.variantLabel,
            depthTiltX = preset.defaultDepthTiltX,
            depthTiltY = preset.defaultDepthTiltY,
            depthExtrusion = preset.defaultDepthExtrusion,
            depthSlices = preset.defaultDepthSlices,
            depthPerspective = preset.defaultDepthPerspective,
            depthShadowStrength = preset.defaultDepthShadowStrength,
            depthRimLight = preset.defaultDepthRimLight,
            depthAutoOrbit = preset.defaultDepthAutoOrbit,
            copyBgMirrorCount = preset.defaultCopyBgMirrorCount,
            copyBgLayoutMode = preset.defaultCopyBgLayoutMode,
            copyBgSpread = preset.defaultCopyBgSpread,
            copyBgScaleStep = preset.defaultCopyBgScaleStep,
            copyBgAngleDeg = preset.defaultCopyBgAngleDeg,
            copyBgOpacityDecay = preset.defaultCopyBgOpacityDecay,
            copyBgFlipAlternate = preset.defaultCopyBgFlipAlternate,
            copyBgTintMix = preset.defaultCopyBgTintMix
        )
        val clipId = resolveTargetClipId()
        if (clipId != null) {
            _selectedClipId.value = clipId
            val clipTitle = currentProject.value.findClip(clipId)?.title ?: "Clip"
            repository.updateClip(clipId, "Add ${preset.name}") { clip ->
                clip.copy(effects = clip.effects + effect)
            }
            _undoToastMessage.value = "Applied ${preset.name} to '$clipTitle'"
        } else {
            val fxClip = ClipItem(
                title = preset.name,
                type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.ADJUSTMENT,
                colorHex = com.kidgamer0022.VEXORA1.vfx.pro.data.EffectCatalog.accentHexForCategory(preset.category),
                startTimeMs = playbackEngine.currentTimeMs.value,
                durationMs = 4000L,
                effects = listOf(effect)
            )
            addClip(fxClip)
            _undoToastMessage.value = "Created ${preset.name} clip"
        }
        syncCurrentProjectToCloud()
    }

    fun updateEffect(effect: VideoEffect) {
        val clipId = _selectedClipId.value ?: resolveTargetClipId() ?: return
        val clip = currentProject.value.findClip(clipId) ?: return
        val localMs = (playbackEngine.currentTimeMs.value - clip.startTimeMs).coerceIn(0L, clip.durationMs.coerceAtLeast(1L))
        val prev = clip.effects.firstOrNull { it.id == effect.id }
        val finalEffect = if (prev != null) {
            effect.withAutoRecordedOptionChanges(prev.evaluateAt(localMs), localMs)
        } else {
            effect
        }
        repository.updateClip(clipId, "Adjust Effect", coalesceIntervalMs = 200L) { c ->
            c.copy(effects = c.effects.map { if (it.id == finalEffect.id) finalEffect else it })
        }
    }

    fun deleteEffect(effectId: String) {
        val clipId = _selectedClipId.value ?: resolveTargetClipId() ?: return
        if (_selectedEffectId.value == effectId) _selectedEffectId.value = null
        repository.updateClip(clipId, "Remove Effect") { clip ->
            clip.copy(effects = clip.effects.filter { it.id != effectId })
        }
    }

    fun moveEffectWindow(
        effectId: String,
        startOffsetMs: Long,
        durationMs: Long?,
        extendClipToFit: Boolean = false
    ) {
        val clipId = _selectedClipId.value ?: resolveTargetClipId() ?: return
        moveEffectWindow(clipId, effectId, startOffsetMs, durationMs, extendClipToFit)
    }

    fun moveEffectWindow(
        clipId: String,
        effectId: String,
        startOffsetMs: Long,
        durationMs: Long?,
        extendClipToFit: Boolean = false
    ) {
        repository.moveEffectWindow(clipId, effectId, startOffsetMs, durationMs, extendClipToFit)
        playbackEngine.setDuration(currentProject.value.durationMs)
        syncCurrentProjectToCloud()
    }

    fun reorderEffect(effectId: String, moveUp: Boolean) {
        val clipId = _selectedClipId.value ?: resolveTargetClipId() ?: return
        if (repository.reorderEffect(clipId, effectId, moveUp)) {
            syncCurrentProjectToCloud()
        }
    }

    fun moveClipTimingFromOptions(clipId: String, startTimeMs: Long, durationMs: Long) {
        repository.moveClipTiming(clipId, startTimeMs, durationMs)
        playbackEngine.setDuration(currentProject.value.durationMs)
        syncCurrentProjectToCloud()
    }

    fun setShowFiltersDialog(show: Boolean) {
        _showFiltersDialog.value = show
    }

    fun applyOpticalFilterPreset(settings: ColorGradingSettings, presetLabel: String) {
        val clipId = _selectedClipId.value
        repository.applyColorFilterSettings(clipId, settings, presetLabel)
        _undoToastMessage.value = if (clipId != null) {
            "Filter '$presetLabel' applied to clip"
        } else {
            "Master Filter '$presetLabel' applied"
        }
        syncCurrentProjectToCloud()
    }

    fun updateClipModel3D(clipId: String, updatedConfig: Model3DConfig, actionDescription: String? = "Edit 3D Model") {
        repository.updateClip(clipId, actionDescription, coalesceIntervalMs = 200L) { clip ->
            clip.copy(model3dConfig = updatedConfig)
        }
    }

    fun updateClipTextConfig(textConfig: TextConfig) {
        val clipId = _selectedClipId.value ?: return
        repository.updateClipTextConfig(clipId, textConfig)
        syncCurrentProjectToCloud()
    }

    fun updateClipSpeed(
        speed: Float,
        preserveAudioPitch: Boolean,
        isReversed: Boolean,
        adjustDuration: Boolean = true
    ) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        repository.updateClipSpeed(clipId, speed, preserveAudioPitch, isReversed, adjustDuration)
        playbackEngine.setDuration(currentProject.value.durationMs)
        _undoToastMessage.value = if (isReversed) {
            "Speed ${String.format(java.util.Locale.US, "%.2fx", speed)} • Reversed"
        } else {
            "Clip speed set to ${String.format(java.util.Locale.US, "%.2fx", speed)}"
        }
        syncCurrentProjectToCloud()
    }

    fun runCameraTracking(
        context: Context,
        sourceClipId: String,
        targetClipId: String,
        roiNormX: Float,
        roiNormY: Float,
        applyTranslation: Boolean,
        applyScale: Boolean,
        stabilizeMode: Boolean
    ) {
        val sourceClip = currentProject.value.findClip(sourceClipId) ?: return
        viewModelScope.launch {
            _isCameraTracking.value = true
            _cameraTrackingStatus.value = "Tracking motion patches across video frames..."
            try {
                val result = CameraTracker.trackClipMotion(
                    context = context,
                    clip = sourceClip,
                    roiNormX = roiNormX,
                    roiNormY = roiNormY
                )
                if (result.points.size >= 2) {
                    repository.applyCameraTracking(
                        sourceClipId = sourceClipId,
                        targetClipId = targetClipId,
                        points = result.points,
                        applyTranslation = applyTranslation,
                        applyScale = applyScale,
                        stabilizeMode = stabilizeMode
                    )
                    _cameraTrackingStatus.value = result.summary
                    _undoToastMessage.value = if (stabilizeMode) {
                        "Stabilized ${result.points.size} frames"
                    } else {
                        "Applied ${result.points.size} camera track points"
                    }
                    syncCurrentProjectToCloud()
                } else {
                    _cameraTrackingStatus.value = result.summary
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _cameraTrackingStatus.value = "Tracking failed: ${e.localizedMessage ?: "Unknown error"}"
            } finally {
                _isCameraTracking.value = false
            }
        }
    }

    fun addClip(clip: ClipItem) {
        val targetTrackId = clip.trackId
        repository.addClipToTrack(targetTrackId, clip)
        playbackEngine.setDuration(currentProject.value.durationMs)
        if (clip.type != com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.AUDIO) {
            _selectedClipId.value = clip.id
        }
        when (clip.type) {
            com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.MODEL_3D -> _activeToolTab.value = EditorToolTab.MODEL_3D
            com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.NULL_OBJECT,
            com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.CAMERA,
            com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.LIGHT -> _activeToolTab.value = EditorToolTab.TIMELINE
            else -> Unit
        }
        syncCurrentProjectToCloud()
    }

    // --- MASKING ACTIONS ---
    fun selectMask(maskId: String?) {
        _selectedMaskId.value = maskId
    }

    fun setMaskCanvasDragEnabled(enabled: Boolean) {
        _isMaskCanvasDragEnabled.value = enabled
    }

    fun addMaskToSelectedClip(mask: MaskConfig) {
        val clipId = _selectedClipId.value ?: resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        _selectedMaskId.value = mask.id
        repository.addMaskToClip(clipId, mask)
        syncCurrentProjectToCloud()
    }

    fun updateMaskOnSelectedClip(mask: MaskConfig) {
        val clipId = _selectedClipId.value ?: resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        repository.updateMaskOnClip(clipId, mask)
        syncCurrentProjectToCloud()
    }

    fun deleteMaskFromSelectedClip(maskId: String) {
        val clipId = _selectedClipId.value ?: resolveTargetClipId() ?: return
        repository.deleteMaskFromClip(clipId, maskId)
        if (_selectedMaskId.value == maskId) {
            _selectedMaskId.value = currentProject.value.findClip(clipId)?.masks?.firstOrNull()?.id
        }
        syncCurrentProjectToCloud()
    }

    fun toggleMaskKeyframeOnSelectedClip(maskId: String) {
        val clipId = _selectedClipId.value ?: resolveTargetClipId() ?: return
        val curTime = playbackEngine.currentTimeMs.value
        repository.toggleMaskKeyframe(clipId, maskId, curTime)
        syncCurrentProjectToCloud()
    }

    fun updateMaskTransformByDelta(
        clipId: String,
        maskId: String,
        panDeltaX: Float,
        panDeltaY: Float,
        zoomFactor: Float,
        rotationDelta: Float
    ) {
        val clip = currentProject.value.findClip(clipId) ?: return
        val mask = clip.masks.find { it.id == maskId } ?: return
        val nextPosX = (mask.positionX + panDeltaX).coerceIn(-400f, 400f)
        val nextPosY = (mask.positionY + panDeltaY).coerceIn(-500f, 500f)
        val nextScale = (mask.scaleX * zoomFactor).coerceIn(0.15f, 3.5f)
        val nextRot = ((mask.rotation + rotationDelta + 180f).mod(360f)) - 180f
        val updated = mask.copy(
            positionX = nextPosX,
            positionY = nextPosY,
            scaleX = nextScale,
            scaleY = nextScale,
            rotation = nextRot
        )
        repository.updateMaskOnClip(clipId, updated)
    }

    // --- MARKETPLACE ACTIONS ---
    fun downloadAndApplyMarketplaceItem(item: MarketplaceItem) {
        repository.incrementDownloadCount(item.id)
        when (item.category) {
            MarketplaceCategory.PRESETS -> {
                item.presetColorGrading?.let { preset ->
                    val clipId = _selectedClipId.value
                    if (clipId != null) {
                        repository.updateClip(clipId, "Apply Preset (${item.title})") { clip ->
                            clip.copy(colorGrading = preset)
                        }
                    }
                }
            }
            MarketplaceCategory.TRANSITIONS, MarketplaceCategory.TEMPLATES, MarketplaceCategory.ALL -> {
                val cur = currentProject.value
                val mainTrack = cur.tracks.find { it.type == TrackType.MAIN_VIDEO }
                if (mainTrack != null) {
                    val newClip = ClipItem(
                        id = UUID.randomUUID().toString(),
                        trackId = mainTrack.id,
                        title = item.title,
                        type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.COLOR_BG,
                        colorHex = 0xFF8A2BE2,
                        startTimeMs = playbackEngine.currentTimeMs.value,
                        durationMs = 3000L
                    )
                    repository.addClipToTrack(mainTrack.id, newClip)
                    syncCurrentProjectToCloud()
                }
            }
        }
    }

    fun addMarketplaceReview(itemId: String, review: ReviewItem) {
        repository.addReviewToMarketplaceItem(itemId, review)
    }

    fun publishCreation(item: MarketplaceItem) {
        repository.publishCreationToMarketplace(item)
    }

    // --- MUSIC LIBRARY ACTIONS ---
    fun playMusicPreview(track: MusicTrack) {
        audioSynthesizerEngine.playTrack(track)
    }

    fun stopMusicPreview() {
        audioSynthesizerEngine.stop()
    }

    fun importMusicTrackToTimeline(track: MusicTrack) {
        repository.importMusicTrackToProject(track, playbackEngine.currentTimeMs.value)
        setShowMusicLibrary(false)
        syncCurrentProjectToCloud()
    }

    // --- VOICE-OVER RECORDING ACTIONS ---
    fun setShowVoiceOverSheet(show: Boolean) {
        _showVoiceOverSheet.value = show
        if (show) {
            playbackEngine.pause()
            audioSynthesizerEngine.stop()
            voiceOverRecorderEngine.clearLastRecording()
        } else {
            audioSynthesizerEngine.stop()
            if (voiceOverRecorderEngine.isRecording.value) {
                voiceOverRecorderEngine.stopRecording()
            }
        }
    }

    fun importRecordedVoiceOverToTimeline(voiceOver: RecordedVoiceOver) {
        val playhead = playbackEngine.currentTimeMs.value
        repository.importVoiceOverToProject(voiceOver, playhead)
        playbackEngine.setDuration(currentProject.value.durationMs)
        val inserted = currentProject.value.tracks
            .filter { it.type == com.kidgamer0022.VEXORA1.vfx.pro.model.TrackType.AUDIO }
            .flatMap { it.clips }
            .lastOrNull()
        if (inserted != null) {
            _selectedClipId.value = inserted.id
        }
        playbackEngine.seek(playhead)
        voiceOverRecorderEngine.clearLastRecording()
        setShowVoiceOverSheet(false)
        syncCurrentProjectToCloud()
    }

    // --- TEXT-TO-SPEECH ACTIONS ---
    fun setShowTextToSpeechSheet(show: Boolean) {
        _showTextToSpeechSheet.value = show
        if (show) {
            playbackEngine.pause()
            audioSynthesizerEngine.stop()
        } else {
            nativeTextToSpeechEngine.stopPreview()
        }
    }

    fun importSynthesizedTtsToTimeline(
        result: SynthesizedSpeechResult
    ) {
        val playhead = playbackEngine.currentTimeMs.value
        val cur = currentProject.value
        val audioTrackId = cur.tracks.firstOrNull { it.type == TrackType.AUDIO }?.id ?: ""
        val audioClip = ClipItem(
            trackId = audioTrackId,
            title = result.title,
            type = ClipType.AUDIO,
            mediaUri = result.uriString,
            colorHex = 0xFF00BFA5,
            startTimeMs = playhead,
            durationMs = result.durationMs.coerceAtLeast(1000L),
            volume = 1.0f,
            waveformSamples = result.waveformSamples
        )
        repository.addClipToTrack(audioTrackId, audioClip)

        playbackEngine.setDuration(currentProject.value.durationMs)
        playbackEngine.seek(playhead)
        setShowTextToSpeechSheet(false)
        _undoToastMessage.value = "Added speech audio to timeline"
        syncCurrentProjectToCloud()
    }

    // --- BOTTOM DOCK MODAL CONTROLS & ACTIONS ---
    fun setShowLibraryHub(show: Boolean) {
        _showLibraryHubSheet.value = show
    }

    fun setShowLayoutDialog(show: Boolean) {
        _showLayoutDialog.value = show
    }

    fun setShowSplitPartsDialog(show: Boolean) {
        _showSplitPartsDialog.value = show
    }

    fun setShowUpscaleDialog(show: Boolean) {
        _showUpscaleDialog.value = show
    }

    fun resolveTargetClipId(): String? {
        val proj = currentProject.value
        val selected = _selectedClipId.value
        if (selected != null && proj.findClip(selected) != null) return selected
        val playhead = playbackEngine.currentTimeMs.value
        val atPlayhead = proj.tracks
            .flatMap { it.clips }
            .firstOrNull { playhead in it.startTimeMs..it.endTimeMs }
        return atPlayhead?.id ?: proj.tracks.firstOrNull()?.clips?.firstOrNull()?.id
    }

    fun toggleSelectedClipLink() {
        val clipId = resolveTargetClipId()
        if (clipId == null) {
            _undoToastMessage.value = "Add or select a clip first to link"
            return
        }
        _selectedClipId.value = clipId
        val linked = repository.toggleClipLink(clipId)
        val clipTitle = currentProject.value.findClip(clipId)?.title ?: "Clip"
        if (linked != null) {
            _undoToastMessage.value = if (linked) {
                "Linked & sync-locked '$clipTitle'"
            } else {
                "Unlinked '$clipTitle'"
            }
            syncCurrentProjectToCloud()
        }
    }

    fun applyProjectLayout(
        aspectRatio: AspectRatio,
        layoutPresetLabel: String,
        scale: Float,
        offsetX: Float,
        offsetY: Float
    ) {
        val clipId = resolveTargetClipId()
        repository.updateProjectLayout(
            aspectRatio = aspectRatio,
            clipId = clipId,
            layoutPresetLabel = layoutPresetLabel,
            scale = scale,
            offsetX = offsetX,
            offsetY = offsetY
        )
        _showLayoutDialog.value = false
        _undoToastMessage.value = "Layout: $layoutPresetLabel (${aspectRatio.ratioText})"
        syncCurrentProjectToCloud()
    }

    fun splitActiveClipIntoParts(partCount: Int) {
        val clipId = resolveTargetClipId()
        if (clipId == null) {
            _showSplitPartsDialog.value = false
            _undoToastMessage.value = "Add or select a clip to split"
            return
        }
        _selectedClipId.value = clipId
        repository.splitClipIntoParts(clipId, partCount)
        _showSplitPartsDialog.value = false
        _undoToastMessage.value = "Split clip into $partCount parts"
        syncCurrentProjectToCloud()
    }

    fun splitActiveClipAtPlayhead() {
        val clipId = resolveTargetClipId()
        if (clipId == null) {
            _showSplitPartsDialog.value = false
            _undoToastMessage.value = "Add or select a clip to split"
            return
        }
        val clip = currentProject.value.findClip(clipId) ?: return
        val splitPoint = playbackEngine.currentTimeMs.value.let { cur ->
            if (cur > clip.startTimeMs && cur < clip.endTimeMs) cur
            else clip.startTimeMs + (clip.durationMs / 2L)
        }
        _selectedClipId.value = clipId
        repository.splitClipAtPlayhead(clipId, splitPoint)
        _showSplitPartsDialog.value = false
        _undoToastMessage.value = "Split '${clip.title}' at playhead"
        syncCurrentProjectToCloud()
    }

    private suspend fun extractClipFrameBitmap(context: Context?, clip: ClipItem?): Bitmap? {
        val appCtx = context?.applicationContext ?: return null
        if (clip == null) return null
        return withContext(Dispatchers.IO) {
            runCatching {
                val isVideoHint = clip.type == com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.VIDEO_SAMPLE
                val raw = when {
                    !clip.mediaUri.isNullOrBlank() -> {
                        DeviceMediaScanner.loadFullBitmap(appCtx, clip.mediaUri, isVideoHint)
                    }
                    clip.assetResId != null -> {
                        BitmapFactory.decodeResource(appCtx.resources, clip.assetResId)
                    }
                    else -> null
                } ?: return@runCatching null
                val maxEdge = maxOf(raw.width, raw.height)
                if (maxEdge > 768) {
                    val scale = 768f / maxEdge.toFloat()
                    Bitmap.createScaledBitmap(
                        raw,
                        (raw.width * scale).roundToInt().coerceAtLeast(1),
                        (raw.height * scale).roundToInt().coerceAtLeast(1),
                        true
                    ).also {
                        if (it !== raw && !raw.isRecycled) raw.recycle()
                    }
                } else {
                    raw
                }
            }.getOrNull()
        }
    }

    fun applyAiUpscale(targetResolution: ExportResolution, context: Context? = null) {
        val clipId = resolveTargetClipId()
        val targetClip = clipId?.let { currentProject.value.findClip(it) }
        val clipTitle = targetClip?.title ?: currentProject.value.title
        viewModelScope.launch {
            _isAiProcessing.value = true
            _aiStatusMessage.value = "Optimizing resolution to ${targetResolution.label} with Gemini..."
            var frameBmp: Bitmap? = null
            try {
                frameBmp = extractClipFrameBitmap(context, targetClip)
                val profile = aiToolsManager.generateHdUpscaleProfile(
                    clipTitle = clipTitle,
                    targetResolutionLabel = targetResolution.label,
                    frameBitmap = frameBmp
                )
                repository.upscaleProjectResolution(
                    targetResolution = targetResolution,
                    clipId = clipId,
                    contrastBoost = profile.contrastBoost,
                    saturationBoost = profile.saturationBoost
                )
                _showUpscaleDialog.value = false
                _aiSuccessFeedback.value = "Output set to ${targetResolution.label} — ${profile.clarityNote}"
                _undoToastMessage.value = "Upscaled output to ${targetResolution.label}"
                syncCurrentProjectToCloud()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = "Upscale error: ${e.message ?: "Request failed"}"
                _aiStatusMessage.value = msg
                _undoToastMessage.value = msg
            } finally {
                if (frameBmp != null && !frameBmp.isRecycled) frameBmp.recycle()
                _isAiProcessing.value = false
            }
        }
    }

    fun applyQuickRemoveBg(context: Context? = null) {
        val clipId = resolveTargetClipId()
        if (clipId == null) {
            _undoToastMessage.value = "Add or select an image or video clip first"
            return
        }
        _selectedClipId.value = clipId
        val clip = currentProject.value.findClip(clipId) ?: return
        viewModelScope.launch {
            _isAiProcessing.value = true
            _aiSuccessFeedback.value = null
            _aiStatusMessage.value = "Segmenting '${clip.title}' via Gemini AI..."
            var frameBmp: Bitmap? = null
            try {
                val appContext = context?.applicationContext
                frameBmp = extractClipFrameBitmap(appContext, clip)

                val aiResult = aiToolsManager.removeBackgroundAndGenerateMask(
                    clipTitle = clip.title,
                    targetSubject = "Foreground Subject",
                    cutoutMode = "Transparent Cutout (Remove BG)",
                    frameBitmap = frameBmp
                )

                val isStillImageClip = clip.type != com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.VIDEO_SAMPLE ||
                    (!clip.mediaUri.isNullOrBlank() && appContext != null && !DeviceMediaScanner.isVideoUri(appContext, clip.mediaUri, isVideoHint = false))

                val cutoutUri = if (
                    appContext != null &&
                    isStillImageClip &&
                    (clip.mediaUri != null || clip.assetResId != null)
                ) {
                    AutoBackgroundRemover.removeBackground(appContext, clip).getOrNull()
                } else null

                if (cutoutUri != null) {
                    repository.updateClip(clipId, "Gemini Remove Background") { c ->
                        c.copy(
                            mediaUri = cutoutUri,
                            assetResId = null,
                            colorHex = 0x00000000L
                        )
                    }
                }
                repository.addMaskToClip(clipId, aiResult.mask)
                _aiSuccessFeedback.value = "Gemini segmented '${aiResult.subjectLabel}' (${(aiResult.confidence * 100).roundToInt()}%)"
                _aiStatusMessage.value = null
                _undoToastMessage.value = "Gemini BG cutout applied to '${clip.title}'"
                syncCurrentProjectToCloud()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("EditorViewModel", "Remove BG failed", e)
                val msg = "Remove BG failed: ${e.message ?: "Gemini request failed"}"
                _aiStatusMessage.value = msg
                _undoToastMessage.value = msg
            } finally {
                if (frameBmp != null && !frameBmp.isRecycled) frameBmp.recycle()
                _isAiProcessing.value = false
            }
        }
    }

    fun applyCloudDepthPass(context: Context? = null) {
        val clipId = resolveTargetClipId()
        if (clipId == null) {
            _undoToastMessage.value = "Add or select a clip for Cloud Depth"
            return
        }
        _selectedClipId.value = clipId
        val clip = currentProject.value.findClip(clipId) ?: return
        viewModelScope.launch {
            _isAiProcessing.value = true
            _aiStatusMessage.value = "Computing Gemini cloud depth map & parallax for '${clip.title}'..."
            var frameBmp: Bitmap? = null
            try {
                frameBmp = extractClipFrameBitmap(context, clip)
                val depth = aiToolsManager.generateCloudDepthPass(
                    clipTitle = clip.title,
                    focusSubject = "Foreground Subject",
                    frameBitmap = frameBmp
                )
                repository.applyDepthCloudPass(
                    clipId = clipId,
                    depthMask = depth.depthMask,
                    depthEffect = depth.depthEffect,
                    parallaxScale = depth.parallaxScale
                )
                _aiSuccessFeedback.value = depth.summary
                _aiStatusMessage.value = null
                _undoToastMessage.value = "Cloud Depth Map applied to '${clip.title}'"
                syncCurrentProjectToCloud()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = "Cloud Depth error: ${e.message ?: "Request failed"}"
                _aiStatusMessage.value = msg
                _undoToastMessage.value = msg
            } finally {
                if (frameBmp != null && !frameBmp.isRecycled) frameBmp.recycle()
                _isAiProcessing.value = false
            }
        }
    }

    // --- AI VIDEO TOOLS ACTIONS ---
    fun setShowAiColorizeDialog(show: Boolean) {
        _showAiColorizeDialog.value = show
        if (!show) {
            _aiStatusMessage.value = null
            _aiSuccessFeedback.value = null
        }
    }

    fun applyAiCutout(
        clipId: String?,
        subject: String,
        mode: String,
        feather: Float,
        expansion: Float,
        context: Context? = null
    ) {
        val targetId = clipId ?: resolveTargetClipId() ?: run {
            _aiStatusMessage.value = "Select or add a clip first"
            return
        }
        val clip = currentProject.value.findClip(targetId) ?: return
        viewModelScope.launch {
            _isAiProcessing.value = true
            _aiSuccessFeedback.value = null
            _aiStatusMessage.value = "Analyzing subject bounds for '$subject' with Gemini..."
            var frameBmp: Bitmap? = null
            try {
                frameBmp = extractClipFrameBitmap(context, clip)
                val result = aiToolsManager.removeBackgroundAndGenerateMask(
                    clipTitle = clip.title,
                    targetSubject = subject,
                    cutoutMode = mode,
                    frameBitmap = frameBmp
                )
                val customizedMask = result.mask.copy(
                    featherPx = feather,
                    expansion = expansion
                )
                repository.addMaskToClip(targetId, customizedMask)
                _aiSuccessFeedback.value = "Extracted '${result.subjectLabel}' with Gemini AI mask"
                _aiStatusMessage.value = null
                _undoToastMessage.value = "Gemini AI cutout applied to '${clip.title}'"
                syncCurrentProjectToCloud()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = "AI Cutout error: ${e.message ?: "Request failed"}"
                _aiStatusMessage.value = msg
                _undoToastMessage.value = msg
            } finally {
                if (frameBmp != null && !frameBmp.isRecycled) frameBmp.recycle()
                _isAiProcessing.value = false
            }
        }
    }

    fun applyAiColorGrade(clipId: String?, moodDescription: String, context: Context? = null) {
        val targetId = clipId ?: resolveTargetClipId() ?: run {
            _aiStatusMessage.value = "Select or add a clip first"
            return
        }
        val clip = currentProject.value.findClip(targetId) ?: return
        viewModelScope.launch {
            _isAiProcessing.value = true
            _aiSuccessFeedback.value = null
            _aiStatusMessage.value = "Synthesizing color look: '$moodDescription' with Gemini..."
            var frameBmp: Bitmap? = null
            try {
                frameBmp = extractClipFrameBitmap(context, clip)
                val grading = aiToolsManager.generateAiColorGrade(
                    clipTitle = clip.title,
                    desiredMood = moodDescription,
                    frameBitmap = frameBmp
                )
                repository.updateClip(targetId, "AI Color Grade ($moodDescription)") { it.copy(colorGrading = grading) }
                _aiSuccessFeedback.value = "Applied custom AI color grade for '$moodDescription'"
                _aiStatusMessage.value = null
                _undoToastMessage.value = "Applied Gemini AI color grade"
                syncCurrentProjectToCloud()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = "AI Color grading error: ${e.message ?: "Request failed"}"
                _aiStatusMessage.value = msg
                _undoToastMessage.value = msg
            } finally {
                if (frameBmp != null && !frameBmp.isRecycled) frameBmp.recycle()
                _isAiProcessing.value = false
            }
        }
    }

    fun applyAiCaptions(sceneDescription: String, styleTheme: String, context: Context? = null) {
        val targetClip = resolveTargetClipId()?.let { currentProject.value.findClip(it) }
        viewModelScope.launch {
            _isAiProcessing.value = true
            _aiSuccessFeedback.value = null
            _aiStatusMessage.value = "Generating kinetic animated captions ($styleTheme) with Gemini..."
            var frameBmp: Bitmap? = null
            try {
                frameBmp = extractClipFrameBitmap(context, targetClip)
                val activeLanguage = StudioSettingsManager.settings.value.appLanguage.displayName
                val captions = aiToolsManager.generateKineticCaptions(
                    sceneDescription = sceneDescription,
                    styleTheme = styleTheme,
                    frameBitmap = frameBmp,
                    languageName = activeLanguage
                )
                repository.addCaptionsToProject(captions, baseTimeMs = playbackEngine.currentTimeMs.value)
                _aiSuccessFeedback.value = "Inserted ${captions.size} Gemini AI animated captions"
                _aiStatusMessage.value = null
                _undoToastMessage.value = "Generated ${captions.size} Gemini captions"
                syncCurrentProjectToCloud()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = "AI Captions error: ${e.message ?: "Request failed"}"
                _aiStatusMessage.value = msg
                _undoToastMessage.value = msg
            } finally {
                if (frameBmp != null && !frameBmp.isRecycled) frameBmp.recycle()
                _isAiProcessing.value = false
            }
        }
    }

    fun clearAiFeedback() {
        _aiStatusMessage.value = null
        _aiSuccessFeedback.value = null
    }

    // --- CLIP-SELECTED DOCK HANDLERS ---
    fun updateSelectedClipVolume(volume: Float) {
        val clipId = resolveTargetClipId() ?: return
        repository.updateClipVolume(clipId, volume)
        _undoToastMessage.value = "Volume set to ${(volume.coerceIn(0f, 2f) * 100f).toInt()}%"
        syncCurrentProjectToCloud()
    }

    fun applySelectedClipAnimation(animId: String, label: String) {
        val clipId = resolveTargetClipId() ?: return
        repository.applyClipAnimation(clipId, animId, label)
        _undoToastMessage.value = "Animation: $label"
        syncCurrentProjectToCloud()
    }

    fun addBeatAtPlayheadForSelectedClip(withPulse: Boolean = true) {
        val clipId = resolveTargetClipId() ?: return
        repository.addBeatPulseAtTime(clipId, playbackEngine.currentTimeMs.value, withPulse = withPulse)
        _undoToastMessage.value = if (withPulse) "Added beat pulse at playhead" else "Placed beat marker at playhead"
        syncCurrentProjectToCloud()
    }

    fun autoGenerateBeatsForSelectedClip(bpm: Int, withPulse: Boolean = true) {
        val clipId = resolveTargetClipId() ?: return
        repository.applyBeatMarkersToClip(clipId, bpm, withPulse = withPulse)
        _undoToastMessage.value = "Generated $bpm BPM beat markers"
        syncCurrentProjectToCloud()
    }

    fun removeBeatMarkerForSelectedClip(markerRelMs: Long) {
        val clipId = resolveTargetClipId() ?: return
        repository.removeBeatMarkerAtTime(clipId, markerRelMs)
        _undoToastMessage.value = "Removed beat marker"
        syncCurrentProjectToCloud()
    }

    fun clearBeatsForSelectedClip() {
        val clipId = resolveTargetClipId() ?: return
        repository.clearBeatMarkers(clipId)
        _undoToastMessage.value = "Cleared beat markers"
        syncCurrentProjectToCloud()
    }

    fun duplicateSelectedClip() {
        val clipId = resolveTargetClipId() ?: return
        val newClipId = duplicateClip(clipId)
        if (newClipId != null) {
            _selectedClipId.value = newClipId
        }
    }

    fun deleteSelectedClip() {
        val clipId = _selectedClipId.value ?: resolveTargetClipId() ?: return
        val title = currentProject.value.findClip(clipId)?.title ?: "Clip"
        deleteClip(clipId)
        _undoToastMessage.value = "Deleted '$title'"
    }

    fun toggleSelectedClipOverlay() {
        val clipId = resolveTargetClipId() ?: return
        val newType = repository.toggleClipOverlayTrack(clipId) ?: return
        _undoToastMessage.value = if (newType == TrackType.OVERLAY) {
            "Moved to Overlay track"
        } else {
            "Moved to Main Video track"
        }
        syncCurrentProjectToCloud()
    }

    fun freezeSelectedClipAtPlayhead() {
        val clipId = resolveTargetClipId() ?: return
        val frozen = repository.freezeClipAtPlayhead(clipId, playbackEngine.currentTimeMs.value) ?: return
        playbackEngine.setDuration(currentProject.value.durationMs)
        _selectedClipId.value = frozen.id
        _undoToastMessage.value = "Inserted 2.0s freeze frame"
        syncCurrentProjectToCloud()
    }

    fun toggleSelectedClipReverse() {
        val clipId = resolveTargetClipId() ?: return
        val clip = currentProject.value.findClip(clipId) ?: return
        updateClipSpeed(
            speed = clip.speed,
            preserveAudioPitch = clip.preserveAudioPitch,
            isReversed = !clip.isReversed,
            adjustDuration = false
        )
    }

    fun unlinkSelectedClip() {
        val clipId = resolveTargetClipId() ?: return
        val msg = repository.unlinkClipAudioOrLock(clipId) ?: return
        _undoToastMessage.value = msg
        syncCurrentProjectToCloud()
    }

    fun moveSelectedClipLayerUp() {
        val clipId = resolveTargetClipId() ?: return
        moveClipLayerUp(clipId)
    }

    fun moveClipLayerUp(clipId: String) {
        val title = currentProject.value.findClip(clipId)?.title ?: "Clip"
        val moved = repository.moveClipLayerUp(clipId)
        if (moved) {
            _undoToastMessage.value = "Moved '$title' up a layer"
            syncCurrentProjectToCloud()
        } else {
            _undoToastMessage.value = "'$title' is already at the top layer"
        }
    }

    fun moveClipLayerDown(clipId: String) {
        val title = currentProject.value.findClip(clipId)?.title ?: "Clip"
        val moved = repository.moveClipLayerDown(clipId)
        if (moved) {
            _undoToastMessage.value = "Moved '$title' down a layer"
            syncCurrentProjectToCloud()
        } else {
            _undoToastMessage.value = "'$title' is already at the bottom layer"
        }
    }

    fun moveTrackUp(trackId: String) {
        val trackName = currentProject.value.tracks.find { it.id == trackId }?.name ?: "Track"
        val moved = repository.moveTrackUp(trackId)
        if (moved) {
            _undoToastMessage.value = "Moved '$trackName' layer up"
            syncCurrentProjectToCloud()
        } else {
            _undoToastMessage.value = "'$trackName' is already the top track"
        }
    }

    fun moveTrackDown(trackId: String) {
        val trackName = currentProject.value.tracks.find { it.id == trackId }?.name ?: "Track"
        val moved = repository.moveTrackDown(trackId)
        if (moved) {
            _undoToastMessage.value = "Moved '$trackName' layer down"
            syncCurrentProjectToCloud()
        } else {
            _undoToastMessage.value = "'$trackName' is already the bottom track"
        }
    }

    fun renameTrack(trackId: String, newName: String) {
        if (repository.renameTrack(trackId, newName)) {
            _undoToastMessage.value = "Renamed layer to '${newName.trim()}'"
            syncCurrentProjectToCloud()
        }
    }

    fun deleteTrack(trackId: String) {
        val proj = currentProject.value
        val track = proj.tracks.find { it.id == trackId } ?: return
        val removedClipIds = track.clips.map { it.id }.toSet()
        if (!repository.deleteTrack(trackId)) {
            _undoToastMessage.value = "Cannot remove the only remaining layer"
            return
        }
        if (_selectedClipId.value in removedClipIds) {
            _selectedClipId.value = null
        }
        playbackEngine.setDuration(currentProject.value.durationMs)
        _undoToastMessage.value = "Removed layer '${track.name}'"
        syncCurrentProjectToCloud()
    }

    fun toggleTrackVisibility(trackId: String) {
        val track = currentProject.value.tracks.find { it.id == trackId } ?: return
        val nextVisible = repository.toggleTrackVisibility(trackId)
        _undoToastMessage.value = if (nextVisible) "Shown '${track.name}'" else "Hidden '${track.name}'"
        syncCurrentProjectToCloud()
    }

    fun addTrack(type: TrackType, customName: String? = null): Track {
        val created = repository.addTrack(type, customName)
        _undoToastMessage.value = "Added layer '${created.name}'"
        syncCurrentProjectToCloud()
        return created
    }

    fun updateClipOutline(clipId: String, outline: ClipOutlineConfig?) {
        repository.updateClipOutline(clipId, outline)
        _undoToastMessage.value = if (outline?.enabled == true) "Outline updated" else "Outline removed"
        syncCurrentProjectToCloud()
    }

    fun setProjectResolution(resolution: ExportResolution) {
        val cur = currentProject.value
        if (cur.resolution == resolution) return
        repository.updateCurrentProject(
            cur.copy(resolution = resolution),
            "Set Resolution ${resolution.label}"
        )
        _undoToastMessage.value = "Output resolution: ${resolution.label}"
        syncCurrentProjectToCloud()
    }

    fun setProjectFrameRate(frameRate: FrameRate) {
        val cur = currentProject.value
        if (cur.frameRate == frameRate) return
        repository.updateCurrentProject(
            cur.copy(frameRate = frameRate),
            "Set FPS ${frameRate.fps}"
        )
        playbackEngine.setTargetFps(frameRate.fps.coerceIn(24, 120))
        _undoToastMessage.value = "Timeline frame rate: ${frameRate.fps} FPS"
        syncCurrentProjectToCloud()
    }

    fun setProjectAspectRatio(aspectRatio: AspectRatio) {
        val cur = currentProject.value
        if (cur.aspectRatio == aspectRatio) return
        repository.updateCurrentProject(
            cur.copy(aspectRatio = aspectRatio),
            "Set Aspect Ratio ${aspectRatio.ratioText}"
        )
        _undoToastMessage.value = "Aspect ratio: ${aspectRatio.ratioText}"
        syncCurrentProjectToCloud()
    }

    fun updateProjectVideoSettings(
        resolution: ExportResolution,
        frameRate: FrameRate,
        aspectRatio: AspectRatio,
        previewBgColorHex: Long?
    ) {
        val cur = currentProject.value
        if (cur.resolution == resolution &&
            cur.frameRate == frameRate &&
            cur.aspectRatio == aspectRatio &&
            cur.previewBgColorHex == previewBgColorHex
        ) return
        repository.updateCurrentProject(
            cur.copy(
                resolution = resolution,
                frameRate = frameRate,
                aspectRatio = aspectRatio,
                previewBgColorHex = previewBgColorHex
            ),
            "Update Video Settings"
        )
        playbackEngine.setTargetFps(frameRate.fps.coerceIn(24, 120))
        _undoToastMessage.value = "Updated: ${resolution.label} • ${frameRate.fps} FPS • ${aspectRatio.ratioText}"
        syncCurrentProjectToCloud()
    }

    // --- NULL OBJECT, CAMERA & PARENTING RIG ACTIONS ---
    fun linkClipToParent(childClipId: String, parentClipId: String?) {
        val ok = repository.linkClipToParent(childClipId, parentClipId)
        if (!ok) {
            _undoToastMessage.value = "Cannot create circular parent link"
            return
        }
        val childTitle = currentProject.value.findClip(childClipId)?.title ?: "Clip"
        val parentTitle = parentClipId?.let { currentProject.value.findClip(it)?.title }
        _undoToastMessage.value = if (parentTitle != null) {
            "Linked '$childTitle' to '$parentTitle'"
        } else {
            "Unlinked '$childTitle' from parent"
        }
        syncCurrentProjectToCloud()
    }

    fun updateNullConfig(clipId: String, nullConfig: com.kidgamer0022.VEXORA1.vfx.pro.model.NullConfig) {
        val currentMs = playbackEngine.currentTimeMs.value
        val clip = currentProject.value.findClip(clipId)
        if (clip != null) {
            val prevEval = clip.evaluateNullAt(currentMs) ?: clip.nullConfig
            val localMs = (currentMs - clip.startTimeMs).coerceIn(0L, clip.durationMs.coerceAtLeast(1L))
            var nextMap = clip.elementParamKeyframes
            if (prevEval != null) {
                if (kotlin.math.abs(prevEval.influence - nullConfig.influence) > 0.005f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "null_influence", nullConfig.influence, localMs)
                }
                if (kotlin.math.abs(prevEval.anchorOffsetX - nullConfig.anchorOffsetX) > 0.1f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "null_anchorX", nullConfig.anchorOffsetX, localMs)
                }
                if (kotlin.math.abs(prevEval.anchorOffsetY - nullConfig.anchorOffsetY) > 0.1f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "null_anchorY", nullConfig.anchorOffsetY, localMs)
                }
            }
            if (nextMap !== clip.elementParamKeyframes) {
                repository.updateClip(clipId, "Edit Null Object", coalesceIntervalMs = 180L) { c ->
                    c.copy(nullConfig = nullConfig, elementParamKeyframes = nextMap)
                }
                syncCurrentProjectToCloud()
                return
            }
        }
        repository.updateNullConfig(clipId, nullConfig)
        syncCurrentProjectToCloud()
    }

    fun updateCameraConfig(clipId: String, cameraConfig: com.kidgamer0022.VEXORA1.vfx.pro.model.CameraConfig) {
        val currentMs = playbackEngine.currentTimeMs.value
        val clip = currentProject.value.findClip(clipId)
        if (clip != null) {
            val prevEval = clip.evaluateCameraAt(currentMs) ?: clip.cameraConfig
            val localMs = (currentMs - clip.startTimeMs).coerceIn(0L, clip.durationMs.coerceAtLeast(1L))
            var nextMap = clip.elementParamKeyframes
            if (prevEval != null) {
                if (kotlin.math.abs(prevEval.zoom - cameraConfig.zoom) > 0.005f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "cam_zoom", cameraConfig.zoom, localMs)
                }
                if (kotlin.math.abs(prevEval.panX - cameraConfig.panX) > 0.1f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "cam_panX", cameraConfig.panX, localMs)
                }
                if (kotlin.math.abs(prevEval.panY - cameraConfig.panY) > 0.1f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "cam_panY", cameraConfig.panY, localMs)
                }
                if (kotlin.math.abs(prevEval.rollDegrees - cameraConfig.rollDegrees) > 0.05f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "cam_roll", cameraConfig.rollDegrees, localMs)
                }
                if (kotlin.math.abs(prevEval.fovDegrees - cameraConfig.fovDegrees) > 0.1f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "cam_fov", cameraConfig.fovDegrees, localMs)
                }
                if (kotlin.math.abs(prevEval.depthBlur - cameraConfig.depthBlur) > 0.005f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "cam_depthBlur", cameraConfig.depthBlur, localMs)
                }
                if (kotlin.math.abs(prevEval.handheldShake - cameraConfig.handheldShake) > 0.005f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "cam_shake", cameraConfig.handheldShake, localMs)
                }
                if (kotlin.math.abs(prevEval.vignette - cameraConfig.vignette) > 0.005f) {
                    nextMap = com.kidgamer0022.VEXORA1.vfx.pro.model.ParamKeyframeEngine.recordIfKeyframed(nextMap, "cam_vignette", cameraConfig.vignette, localMs)
                }
            }
            if (nextMap !== clip.elementParamKeyframes) {
                repository.updateClip(clipId, "Edit Camera Rig", coalesceIntervalMs = 180L) { c ->
                    c.copy(cameraConfig = cameraConfig, elementParamKeyframes = nextMap)
                }
                syncCurrentProjectToCloud()
                return
            }
        }
        repository.updateCameraConfig(clipId, cameraConfig)
        syncCurrentProjectToCloud()
    }

    fun resetClipTransform(clipId: String) {
        repository.resetClipTransform(clipId)
        _undoToastMessage.value = "Reset clip transform"
        syncCurrentProjectToCloud()
    }

    fun createQuickNullClip() {
        val start = playbackEngine.currentTimeMs.value
        val dur = StudioSettingsManager.settings.value.defaultClipDurationMs
        val nullClip = ClipItem(
            title = "Null Controller",
            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.NULL_OBJECT,
            colorHex = 0xFF00E5FF,
            startTimeMs = start,
            durationMs = dur,
            nullConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.NullConfig()
        )
        addClip(nullClip)
        _undoToastMessage.value = "Added Null Controller"
    }

    fun createQuickCameraClip() {
        val start = playbackEngine.currentTimeMs.value
        val dur = StudioSettingsManager.settings.value.defaultClipDurationMs
        val camClip = ClipItem(
            title = "Camera Rig",
            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.CAMERA,
            colorHex = 0xFF38BDF8,
            startTimeMs = start,
            durationMs = dur,
            cameraConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.CameraConfig(
                motionPreset = com.kidgamer0022.VEXORA1.vfx.pro.model.CameraMotionPreset.STATIC
            )
        )
        addClip(camClip)
        _undoToastMessage.value = "Added Camera Rig"
    }

    fun createQuickLightClip() {
        val start = playbackEngine.currentTimeMs.value
        val dur = StudioSettingsManager.settings.value.defaultClipDurationMs
        val lightClip = ClipItem(
            title = "Light Source",
            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.LIGHT,
            colorHex = 0xFFFFB020,
            startTimeMs = start,
            durationMs = dur,
            blendMode = ClipBlendMode.ADD,
            lightConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.LightConfig()
        )
        addClip(lightClip)
        _undoToastMessage.value = "Added Light Source"
    }

    // --- PRO WORKFLOW FEATURES: MAGNETIC SNAP, RAM CACHE, PROXIES, TRANSITIONS, BLEND, BLUR, SPEED RAMP, AUTO CAPTIONS, BATCH EXPORT ---
    fun toggleMagneticSnap() {
        setMagneticSnapEnabled(!_isMagneticSnapEnabled.value)
    }

    fun setMagneticSnapEnabled(enabled: Boolean) {
        _isMagneticSnapEnabled.value = enabled
        _undoToastMessage.value = if (enabled) "Magnetic Snapping On" else "Magnetic Snapping Off"
    }

    fun moveClipWithMagneticSnap(clipId: String, rawStartTimeMs: Long) {
        val proj = currentProject.value
        val targetClip = proj.findClip(clipId) ?: return
        val edges = proj.tracks.flatMap { it.clips }.map { Triple(it.id, it.startTimeMs, it.endTimeMs) }
        val (snappedStart, _) = computeMagneticSnapTime(
            rawStartMs = rawStartTimeMs,
            clipDurationMs = targetClip.durationMs,
            clipId = clipId,
            playheadTimeMs = playbackEngine.currentTimeMs.value,
            projectDurationMs = proj.durationMs,
            allClipEdges = edges,
            enabled = _isMagneticSnapEnabled.value
        )
        if (snappedStart != targetClip.startTimeMs) {
            repository.moveClipTime(clipId, snappedStart)
            playbackEngine.setDuration(currentProject.value.durationMs)
            syncCurrentProjectToCloud()
        }
    }

    fun moveClipToTrackWithMagneticSnap(clipId: String, targetTrackId: String, rawStartTimeMs: Long) {
        val proj = currentProject.value
        val targetClip = proj.findClip(clipId) ?: return
        val sourceTrack = proj.findTrackForClip(clipId) ?: return
        val targetTrack = proj.tracks.find { it.id == targetTrackId } ?: return
        val edges = proj.tracks.flatMap { it.clips }.map { Triple(it.id, it.startTimeMs, it.endTimeMs) }
        val (snappedStart, _) = computeMagneticSnapTime(
            rawStartMs = rawStartTimeMs,
            clipDurationMs = targetClip.durationMs,
            clipId = clipId,
            playheadTimeMs = playbackEngine.currentTimeMs.value,
            projectDurationMs = proj.durationMs,
            allClipEdges = edges,
            enabled = _isMagneticSnapEnabled.value
        )
        if (sourceTrack.id == targetTrack.id) {
            if (snappedStart != targetClip.startTimeMs) {
                repository.moveClipTime(clipId, snappedStart)
                playbackEngine.setDuration(currentProject.value.durationMs)
                syncCurrentProjectToCloud()
            }
            return
        }
        val moved = repository.moveClipToTrack(clipId, targetTrackId, snappedStart)
        if (moved) {
            playbackEngine.setDuration(currentProject.value.durationMs)
            _undoToastMessage.value = "Moved '${targetClip.title}' to '${targetTrack.name}'"
            syncCurrentProjectToCloud()
        } else {
            _undoToastMessage.value = "Cannot move clip onto '${targetTrack.name}'"
        }
    }

    fun toggleRamPreview() {
        val next = !_ramPreviewEnabled.value
        ramCacheJob?.cancel()
        _ramPreviewEnabled.value = next
        if (!next) {
            cachedRamTransforms.clear()
            _ramCacheProgress.value = 0f
            _undoToastMessage.value = "RAM Preview Cache Cleared"
            return
        }
        val proj = currentProject.value
        val stepMs = 100L
        val totalDuration = proj.durationMs.coerceAtLeast(1000L)
        val totalBuckets = max(1, (totalDuration / stepMs).toInt() + 1)
        cachedRamTransforms.clear()
        _ramCacheProgress.value = 0f
        _undoToastMessage.value = "Building RAM Preview Cache..."
        ramCacheJob = viewModelScope.launch {
            withContext(Dispatchers.Default) {
                var done = 0
                var t = 0L
                while (t <= totalDuration) {
                    val frameMap = HashMap<String, TransformState>()
                    proj.tracks.forEach { track ->
                        track.clips.forEach { clip ->
                            if (t in clip.startTimeMs..clip.endTimeMs) {
                                frameMap[clip.id] = KeyframeEvaluator.evaluateClipWorldTransform(clip, proj, t)
                            }
                        }
                    }
                    cachedRamTransforms[t] = frameMap
                    done++
                    _ramCacheProgress.value = (done.toFloat() / totalBuckets.toFloat()).coerceIn(0f, 1f)
                    t += stepMs
                }
            }
            _ramCacheProgress.value = 1f
            _undoToastMessage.value = "RAM Cache Ready (${cachedRamTransforms.size} slices)"
        }
    }

    fun getCachedRamTransform(timeMs: Long, clipId: String): TransformState? {
        if (!_ramPreviewEnabled.value) return null
        val bucket = (timeMs / 100L) * 100L
        return cachedRamTransforms[bucket]?.get(clipId)
    }

    fun toggleUseProxies() {
        setUseProxiesEnabled(!_useProxies.value)
    }

    fun setUseProxiesEnabled(enabled: Boolean) {
        _useProxies.value = enabled
        _undoToastMessage.value = if (enabled) "720p Proxy Playback Enabled" else "Full-Res Playback Enabled"
    }

    fun generateProxyForClip(context: Context, clipId: String) {
        val clip = currentProject.value.findClip(clipId) ?: return
        repository.updateClipProxy(clipId, ProxyStatus.GENERATING, clip.proxyUri)
        viewModelScope.launch {
            val proxyUri = withContext(Dispatchers.IO) {
                runCatching {
                    val proxyDir = File(context.applicationContext.cacheDir, "proxies").apply { mkdirs() }
                    val outFile = File(proxyDir, "proxy_720_${clip.id}.jpg")
                    val isVideoHint = clip.type == com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.VIDEO_SAMPLE
                    val sourceBmp: Bitmap? = when {
                        !clip.mediaUri.isNullOrBlank() -> {
                            DeviceMediaScanner.loadFullBitmap(context.applicationContext, clip.mediaUri, isVideoHint)
                        }
                        clip.assetResId != null -> {
                            BitmapFactory.decodeResource(context.applicationContext.resources, clip.assetResId)
                        }
                        else -> null
                    }
                    val bmp = if (sourceBmp != null) {
                        val maxDim = maxOf(sourceBmp.width, sourceBmp.height)
                        if (maxDim > 720) {
                            val scale = 720f / maxDim.toFloat()
                            val scaled = Bitmap.createScaledBitmap(
                                sourceBmp,
                                (sourceBmp.width * scale).roundToInt().coerceAtLeast(1),
                                (sourceBmp.height * scale).roundToInt().coerceAtLeast(1),
                                true
                            )
                            if (scaled !== sourceBmp) sourceBmp.recycle()
                            scaled
                        } else {
                            sourceBmp
                        }
                    } else {
                        Bitmap.createBitmap(720, 405, Bitmap.Config.ARGB_8888).apply {
                            val c = Canvas(this)
                            c.drawColor(clip.colorHex.toInt())
                        }
                    }
                    FileOutputStream(outFile).use { fos ->
                        bmp.compress(Bitmap.CompressFormat.JPEG, 82, fos)
                    }
                    bmp.recycle()
                    Uri.fromFile(outFile).toString()
                }.getOrNull()
            }
            if (proxyUri != null) {
                repository.updateClipProxy(clipId, ProxyStatus.READY, proxyUri)
                _useProxies.value = true
                _undoToastMessage.value = "720p Proxy Ready for '${clip.title}'"
                syncCurrentProjectToCloud()
            } else {
                repository.updateClipProxy(clipId, ProxyStatus.NONE, null)
                _undoToastMessage.value = "Could not build 720p proxy"
            }
        }
    }

    fun openTransitionEditor(clipId: String) {
        _selectedClipId.value = clipId
        _transitionEditingClipId.value = clipId
    }

    fun dismissTransitionEditor() {
        _transitionEditingClipId.value = null
    }

    fun setClipTransition(clipId: String, transition: ClipTransition?) {
        repository.setClipTransition(clipId, transition)
        _transitionEditingClipId.value = null
        _undoToastMessage.value = if (transition != null) {
            "Applied ${transition.type.label} (${transition.durationMs}ms)"
        } else {
            "Removed clip transition"
        }
        syncCurrentProjectToCloud()
    }

    fun updateClipBlendMode(clipId: String, blendMode: ClipBlendMode) {
        repository.updateClipBlendMode(clipId, blendMode)
        _undoToastMessage.value = "Blend mode: ${blendMode.label}"
        syncCurrentProjectToCloud()
    }

    fun updateClipColorGradingById(clipId: String, grading: ColorGradingSettings) {
        repository.setColorGradingSettings(clipId, grading, playbackEngine.currentTimeMs.value)
        syncCurrentProjectToCloud()
    }

    fun updateClipEffectsById(clipId: String, effects: List<VideoEffect>) {
        val currentMs = playbackEngine.currentTimeMs.value
        repository.updateClip(clipId, "Edit Adjustment Effects", coalesceIntervalMs = 200L) { clip ->
            val localMs = (currentMs - clip.startTimeMs).coerceIn(0L, clip.durationMs.coerceAtLeast(1L))
            val prevById = clip.effects.associateBy { it.id }
            val processed = effects.map { nextFx ->
                val prevFx = prevById[nextFx.id]
                if (prevFx != null && prevFx.hasAnyKeyframes()) {
                    nextFx.withAutoRecordedOptionChanges(prevFx.evaluateAt(localMs), localMs)
                } else {
                    nextFx
                }
            }
            clip.copy(effects = processed)
        }
        syncCurrentProjectToCloud()
    }

    fun updateClipOpacityById(clipId: String, opacity: Float) {
        val safeOpacity = opacity.coerceIn(0f, 1f)
        repository.updateClip(clipId, "Edit Adjustment Strength", coalesceIntervalMs = 200L) { clip ->
            clip.copy(baseTransform = clip.baseTransform.copy(opacity = safeOpacity))
        }
        syncCurrentProjectToCloud()
    }

    fun updateClipColorHexById(clipId: String, colorHex: Long) {
        repository.updateClip(clipId, "Edit Adjustment Tint") { clip ->
            clip.copy(colorHex = colorHex)
        }
        syncCurrentProjectToCloud()
    }

    fun updateClipMotionBlur(clipId: String, motionBlur: MotionBlurConfig) {
        repository.updateClipMotionBlur(clipId, motionBlur)
        _undoToastMessage.value = if (motionBlur.enabled) {
            "Motion Blur (${motionBlur.shutterAngle.roundToInt()}°)"
        } else {
            "Motion Blur Off"
        }
        syncCurrentProjectToCloud()
    }

    fun updateClipSpeedRamp(points: List<SpeedRampPoint>) {
        val clipId = resolveTargetClipId() ?: return
        _selectedClipId.value = clipId
        repository.updateClipSpeedRamp(clipId, points)
        _undoToastMessage.value = if (points.isEmpty()) {
            "Cleared Speed Ramp"
        } else {
            "Applied ${points.size}-point Speed Ramp"
        }
        syncCurrentProjectToCloud()
    }

    fun autoCaptionFromAudioTracks(styleTheme: String = "Bold Highlight", context: Context? = null) {
        val appCtx = context?.applicationContext
        if (appCtx == null) {
            val msg = "Unable to access device audio context for Auto Captions."
            _aiStatusMessage.value = msg
            _undoToastMessage.value = msg
            return
        }
        val proj = currentProject.value
        val activeLanguage = StudioSettingsManager.settings.value.appLanguage.displayName
        val preferredId = resolveTargetClipId()

        viewModelScope.launch {
            _isAiProcessing.value = true
            _aiSuccessFeedback.value = null
            _aiStatusMessage.value = "Decoding audio stream & listening in $activeLanguage with Gemini..."
            try {
                val extracted = AudioExtractor.extractProjectAudioForAi(
                    context = appCtx,
                    project = proj,
                    preferredClipId = preferredId
                )
                _aiStatusMessage.value = "Transcribing '${extracted.sourceLabel}' in $activeLanguage..."
                val captions = aiToolsManager.generateKineticCaptionsFromAudio(
                    audioBytes = extracted.bytes,
                    mimeType = extracted.mimeType,
                    styleTheme = styleTheme,
                    languageName = activeLanguage,
                    clipTitleHint = extracted.sourceLabel
                )
                repository.addCaptionsToProject(captions, baseTimeMs = extracted.clipStartTimeMs)
                playbackEngine.setDuration(currentProject.value.durationMs)
                _aiSuccessFeedback.value = "Transcribed ${captions.size} captions ($activeLanguage) from '${extracted.sourceLabel}'"
                _aiStatusMessage.value = null
                _undoToastMessage.value = "Auto-captioned ${captions.size} lines from audio"
                syncCurrentProjectToCloud()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = "Auto-caption error: ${e.message ?: "Request failed"}"
                _aiStatusMessage.value = msg
                _undoToastMessage.value = msg
            } finally {
                _isAiProcessing.value = false
            }
        }
    }

    fun saveExportPreset(
        name: String,
        resolution: ExportResolution,
        frameRate: FrameRate,
        bitrateMbps: Float
    ) {
        val cleanName = name.trim().ifBlank { "${resolution.label} ${frameRate.fps}fps" }
        val preset = ExportPreset(
            name = cleanName,
            resolution = resolution,
            frameRate = frameRate,
            bitrateMbps = bitrateMbps.coerceIn(2f, 60f),
            isBuiltIn = false
        )
        _exportPresets.value = _exportPresets.value + preset
        _undoToastMessage.value = "Saved preset '$cleanName'"
    }

    fun addProjectToBatchQueue(
        project: Project,
        resolution: ExportResolution,
        frameRate: FrameRate,
        bitrateMbps: Float
    ) {
        val job = BatchExportJob(
            projectId = project.id,
            projectTitle = project.title,
            resolution = resolution,
            frameRate = frameRate,
            bitrateMbps = bitrateMbps.coerceIn(2f, 60f),
            status = "Queued",
            progress = 0f
        )
        _batchExportQueue.value = _batchExportQueue.value + job
        _undoToastMessage.value = "Queued '${project.title}' for batch export"
    }

    fun removeBatchJob(jobId: String) {
        _batchExportQueue.value = _batchExportQueue.value.filterNot { it.id == jobId }
    }

    fun runBatchExportQueue(context: Context) {
        if (_isBatchExporting.value) return
        val queued = _batchExportQueue.value.filter { it.status == "Queued" || it.status.startsWith("Failed") }
        if (queued.isEmpty()) return
        _isBatchExporting.value = true
        batchQueueJob = viewModelScope.launch {
            try {
                for (job in queued) {
                    val targetProject = allProjects.value.find { it.id == job.projectId }
                        ?: currentProject.value.takeIf { it.id == job.projectId }
                    if (targetProject == null) {
                        _batchExportQueue.value = _batchExportQueue.value.map {
                            if (it.id == job.id) it.copy(status = "Failed", errorMessage = "Project missing") else it
                        }
                        continue
                    }
                    _batchExportQueue.value = _batchExportQueue.value.map {
                        if (it.id == job.id) it.copy(status = "Rendering", progress = 0.02f, errorMessage = null) else it
                    }
                    try {
                        val res = VideoExporter.exportProjectToMp4(
                            context = context,
                            project = targetProject,
                            resolution = job.resolution,
                            frameRate = job.frameRate,
                            bitrateMbpsOverride = job.bitrateMbps
                        ) { prog, _, _ ->
                            _batchExportQueue.value = _batchExportQueue.value.map {
                                if (it.id == job.id) it.copy(progress = prog.coerceIn(0f, 1f)) else it
                            }
                        }
                        _batchExportQueue.value = _batchExportQueue.value.map {
                            if (it.id == job.id) {
                                it.copy(
                                    status = "Completed",
                                    progress = 1f,
                                    outputPath = res.localFile.absolutePath,
                                    errorMessage = null
                                )
                            } else it
                        }
                    } catch (e: CancellationException) {
                        _batchExportQueue.value = _batchExportQueue.value.map {
                            if (it.id == job.id && it.status == "Rendering") it.copy(status = "Queued", progress = 0f) else it
                        }
                        throw e
                    } catch (e: Exception) {
                        _batchExportQueue.value = _batchExportQueue.value.map {
                            if (it.id == job.id) it.copy(status = "Failed", errorMessage = e.message ?: "Export error") else it
                        }
                    }
                }
                _undoToastMessage.value = "Your project is fully exported"
            } finally {
                _isBatchExporting.value = false
                batchQueueJob = null
            }
        }
    }

    fun pauseBatchExportQueue() {
        batchQueueJob?.cancel()
        _isBatchExporting.value = false
        _undoToastMessage.value = "Render queue paused"
    }

    fun retryFailedBatchJobs() {
        _batchExportQueue.value = _batchExportQueue.value.map {
            if (it.status == "Failed" || it.status.startsWith("Failed")) it.copy(status = "Queued", progress = 0f, errorMessage = null) else it
        }
    }

    fun clearCompletedBatchJobs() {
        _batchExportQueue.value = _batchExportQueue.value.filterNot { it.status == "Completed" }
    }

    fun enqueueBatchProjects(
        projectIds: List<String>,
        resolution: ExportResolution,
        frameRate: FrameRate,
        bitrateMbps: Float
    ) {
        val added = projectIds.mapNotNull { id ->
            allProjects.value.find { it.id == id } ?: currentProject.value.takeIf { it.id == id }
        }.map { proj ->
            BatchExportJob(
                projectId = proj.id,
                projectTitle = proj.title,
                resolution = resolution,
                frameRate = frameRate,
                bitrateMbps = bitrateMbps.coerceIn(2f, 60f),
                status = "Queued",
                progress = 0f
            )
        }
        if (added.isNotEmpty()) {
            _batchExportQueue.value = _batchExportQueue.value + added
            _undoToastMessage.value = "Added ${added.size} project(s) to Render Queue"
        }
    }

    fun toggleHardwareAcceleration() {
        setHardwareAccelerationEnabled(!renderPipeline.hardwareAccelerationEnabled.value)
    }

    fun setHardwareAccelerationEnabled(enabled: Boolean) {
        renderPipeline.setHardwareAccelerationEnabled(enabled)
        _undoToastMessage.value = if (enabled) "Hardware GPU Pipeline On" else "CPU Compatibility Mode"
    }

    fun setPreviewRenderScale(scale: PreviewRenderScale) {
        renderPipeline.setPreviewRenderScale(scale)
        _undoToastMessage.value = "Preview Quality: ${scale.label}"
    }

    fun cyclePreviewRenderScale() {
        val next = renderPipeline.cyclePreviewRenderScale()
        _undoToastMessage.value = "Preview Quality: ${next.label}"
    }

    fun refreshDownloadedVideoClips(context: Context) {
        viewModelScope.launch(Dispatchers.IO) {
            _downloadedClipUris.value = VideoLibraryDownloadStore.getDownloadedUriMap(context)
        }
    }

    fun retryVideoLibrarySync() {
        _videoLibraryError.value = null
        _videoLibraryRetryTrigger.value = _videoLibraryRetryTrigger.value + 1
    }

    fun unlockVideoLibraryAdmin(
        adminKey: String,
        onResult: (Result<Unit>) -> Unit = {}
    ) {
        if (!VideoLibraryAdminManager.verifyAdminKey(adminKey)) {
            onResult(Result.failure(IllegalArgumentException("Incorrect admin key.")))
            return
        }
        val repo = videoLibraryRepository
        if (repo != null && currentUserId != null) {
            viewModelScope.launch {
                _isVideoLibraryBusy.value = true
                try {
                    val res = repo.unlockAdmin(adminKey)
                    if (res.isSuccess) {
                        _undoToastMessage.value = "Video Library Admin Unlocked"
                    }
                    onResult(res)
                } finally {
                    _isVideoLibraryBusy.value = false
                }
            }
        } else {
            _localAdminUnlocked.value = true
            _undoToastMessage.value = "Video Library Admin Unlocked"
            onResult(Result.success(Unit))
        }
    }

    fun lockVideoLibraryAdmin(onResult: (Result<Unit>) -> Unit = {}) {
        val repo = videoLibraryRepository
        if (repo != null && currentUserId != null) {
            viewModelScope.launch {
                _isVideoLibraryBusy.value = true
                try {
                    val res = repo.lockAdmin()
                    if (res.isSuccess) {
                        _undoToastMessage.value = "Video Library Admin Locked"
                    }
                    onResult(res)
                } finally {
                    _isVideoLibraryBusy.value = false
                }
            }
        } else {
            _localAdminUnlocked.value = false
            _undoToastMessage.value = "Video Library Admin Locked"
            onResult(Result.success(Unit))
        }
    }

    fun addVideoLibraryUrlClip(
        title: String,
        description: String,
        category: String,
        videoUrl: String,
        onResult: (Result<VideoLibraryClip>) -> Unit = {}
    ) {
        val repo = videoLibraryRepository
        if (repo != null && currentUserId != null) {
            viewModelScope.launch {
                _isVideoLibraryBusy.value = true
                try {
                    val res = repo.addVideoFromUrl(
                        title = title,
                        description = description,
                        category = category,
                        videoUrl = videoUrl
                    )
                    if (res.isSuccess) {
                        _undoToastMessage.value = "Added '${res.getOrNull()?.title}' to Video Library"
                    }
                    onResult(res)
                } finally {
                    _isVideoLibraryBusy.value = false
                }
            }
        } else {
            if (!_localAdminUnlocked.value) {
                onResult(Result.failure(SecurityException("Admin key required to add videos.")))
                return
            }
            val cleanTitle = title.trim()
            if (cleanTitle.isEmpty()) {
                onResult(Result.failure(IllegalArgumentException("Clip name cannot be empty.")))
                return
            }
            val cleanUrl = videoUrl.trim()
            if (!cleanUrl.startsWith("https://") && !cleanUrl.startsWith("http://")) {
                onResult(Result.failure(IllegalArgumentException("Enter a valid https:// or http:// video URL.")))
                return
            }
            val clip = VideoLibraryClip(
                id = "clip_${UUID.randomUUID().toString().replace("-", "").take(16)}",
                title = cleanTitle.take(120),
                description = description.trim().take(500),
                category = VideoLibraryCategory.normalize(category),
                videoUrl = cleanUrl.take(1000),
                sourceKind = VideoLibraryClip.SOURCE_KIND_URL,
                uploadedByUid = currentUserId ?: "local_admin",
                visibility = VideoLibraryClip.VISIBILITY_PUBLIC
            )
            _localVideoLibraryClips.value = listOf(clip) + _localVideoLibraryClips.value
            onResult(Result.success(clip))
        }
    }

    fun addVideoLibraryUriClip(
        context: Context,
        uri: Uri,
        title: String,
        description: String,
        category: String,
        onProgress: (Float) -> Unit = {},
        onResult: (Result<VideoLibraryClip>) -> Unit = {}
    ) {
        val repo = videoLibraryRepository
        if (repo != null && currentUserId != null) {
            viewModelScope.launch {
                _isVideoLibraryBusy.value = true
                try {
                    val res = repo.addVideoFromUri(
                        context = context,
                        uri = uri,
                        title = title,
                        description = description,
                        category = category,
                        onUploadProgress = onProgress
                    )
                    if (res.isSuccess) {
                        _undoToastMessage.value = "Uploaded '${res.getOrNull()?.title}' to Video Library"
                    }
                    onResult(res)
                } finally {
                    _isVideoLibraryBusy.value = false
                }
            }
        } else {
            if (!_localAdminUnlocked.value) {
                onResult(Result.failure(SecurityException("Admin key required to add videos.")))
                return
            }
            val cleanTitle = title.trim()
            if (cleanTitle.isEmpty()) {
                onResult(Result.failure(IllegalArgumentException("Clip name cannot be empty.")))
                return
            }
            val clip = VideoLibraryClip(
                id = "clip_${UUID.randomUUID().toString().replace("-", "").take(16)}",
                title = cleanTitle.take(120),
                description = description.trim().take(500),
                category = VideoLibraryCategory.normalize(category),
                videoUrl = null,
                sourceKind = VideoLibraryClip.SOURCE_KIND_FIRESTORE_CHUNKS,
                uploadedByUid = currentUserId ?: "local_admin",
                visibility = VideoLibraryClip.VISIBILITY_PUBLIC
            )
            _localVideoLibraryClips.value = listOf(clip) + _localVideoLibraryClips.value
            onResult(Result.success(clip))
        }
    }

    fun updateVideoLibraryClipMetadata(
        clipId: String,
        title: String,
        description: String,
        category: String,
        onResult: (Result<Unit>) -> Unit = {}
    ) {
        val repo = videoLibraryRepository
        if (repo != null && currentUserId != null) {
            viewModelScope.launch {
                _isVideoLibraryBusy.value = true
                try {
                    val res = repo.updateClipMetadata(
                        clipId = clipId,
                        title = title,
                        description = description,
                        category = category
                    )
                    if (res.isSuccess) {
                        _undoToastMessage.value = "Updated '${title.trim()}'"
                    }
                    onResult(res)
                } finally {
                    _isVideoLibraryBusy.value = false
                }
            }
        } else {
            if (!_localAdminUnlocked.value) {
                onResult(Result.failure(SecurityException("Admin key required to edit clips.")))
                return
            }
            val cleanTitle = title.trim()
            if (cleanTitle.isEmpty()) {
                onResult(Result.failure(IllegalArgumentException("Clip name cannot be empty.")))
                return
            }
            _localVideoLibraryClips.value = _localVideoLibraryClips.value.map { clip ->
                if (clip.id == clipId) {
                    clip.copy(
                        title = cleanTitle.take(120),
                        description = description.trim().take(500),
                        category = VideoLibraryCategory.normalize(category)
                    )
                } else clip
            }
            onResult(Result.success(Unit))
        }
    }

    fun deleteVideoLibraryClip(
        clip: VideoLibraryClip,
        context: Context? = null,
        onResult: (Result<Unit>) -> Unit = {}
    ) {
        val repo = videoLibraryRepository
        if (repo != null && currentUserId != null) {
            viewModelScope.launch {
                _isVideoLibraryBusy.value = true
                try {
                    val res = repo.deleteClip(clip)
                    if (res.isSuccess) {
                        if (context != null) {
                            VideoLibraryDownloadStore.removeDownloadRecord(context, clip.id)
                            _downloadedClipUris.value = _downloadedClipUris.value - clip.id
                        }
                        _undoToastMessage.value = "Deleted '${clip.title}'"
                    }
                    onResult(res)
                } finally {
                    _isVideoLibraryBusy.value = false
                }
            }
        } else {
            if (!_localAdminUnlocked.value) {
                onResult(Result.failure(SecurityException("Admin key required to delete clips.")))
                return
            }
            _localVideoLibraryClips.value = _localVideoLibraryClips.value.filterNot { it.id == clip.id }
            if (context != null) {
                VideoLibraryDownloadStore.removeDownloadRecord(context, clip.id)
                _downloadedClipUris.value = _downloadedClipUris.value - clip.id
            }
            onResult(Result.success(Unit))
        }
    }

    fun downloadVideoLibraryClip(
        context: Context,
        clip: VideoLibraryClip,
        onResult: (Result<Uri>) -> Unit = {}
    ) {
        val repo = videoLibraryRepository
        if (repo == null || currentUserId == null) {
            onResult(Result.failure(IllegalStateException("Sign in with Google to download shared clips.")))
            return
        }
        if (_downloadingClipProgress.value.containsKey(clip.id)) return
        viewModelScope.launch {
            _downloadingClipProgress.value = _downloadingClipProgress.value + (clip.id to 0.05f)
            try {
                val res = repo.downloadClipToDevice(context, clip) { prog ->
                    _downloadingClipProgress.value = _downloadingClipProgress.value + (clip.id to prog.coerceIn(0.05f, 1f))
                }
                res.getOrNull()?.let { savedUri ->
                    _downloadedClipUris.value = _downloadedClipUris.value + (clip.id to savedUri.toString())
                    _undoToastMessage.value = "Downloaded '${clip.title}'"
                }
                onResult(res)
            } finally {
                _downloadingClipProgress.value = _downloadingClipProgress.value - clip.id
            }
        }
    }

    fun importDownloadedVideoClipToTimeline(
        clip: VideoLibraryClip,
        localUri: Uri
    ) {
        val clipDuration = clip.durationMs.takeIf { it > 0L }?.coerceIn(1000L, 600_000L) ?: 5000L
        val editorClip = when (clip.mediaKind) {
            LibraryMediaKind.AUDIO -> ClipItem(
                title = clip.title,
                type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.AUDIO,
                mediaUri = localUri.toString(),
                colorHex = 0xFF00BFA5L,
                startTimeMs = playbackEngine.currentTimeMs.value,
                durationMs = clipDuration,
                volume = 0.95f
            )
            LibraryMediaKind.PHOTO -> ClipItem(
                title = clip.title,
                type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.VIDEO_SAMPLE,
                mediaUri = localUri.toString(),
                colorHex = 0x00000000L,
                startTimeMs = playbackEngine.currentTimeMs.value,
                durationMs = 5000L
            )
            LibraryMediaKind.VIDEO -> ClipItem(
                title = clip.title,
                type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.VIDEO_SAMPLE,
                mediaUri = localUri.toString(),
                startTimeMs = playbackEngine.currentTimeMs.value,
                durationMs = clipDuration.coerceAtMost(120_000L)
            )
        }
        onAddLayerClipConfirmed(editorClip)
    }

    fun clearNewgroundsError() {
        _newgroundsError.value = null
    }

    fun downloadAndUseNewgroundsSongId(
        context: Context,
        rawSongId: String,
        onSuccessImported: () -> Unit = {}
    ) {
        val cleanId = newgroundsClient.extractSongId(rawSongId)
        if (cleanId == null) {
            _newgroundsError.value = "Enter a valid Newgrounds Song ID (e.g. 803223)."
            return
        }
        if (_isNewgroundsLoading.value || _newgroundsDownloadingProgress.value.containsKey(cleanId)) return

        viewModelScope.launch {
            _isNewgroundsLoading.value = true
            _newgroundsError.value = null
            _newgroundsDownloadingProgress.value = _newgroundsDownloadingProgress.value + (cleanId to 0.05f)
            try {
                val res = newgroundsClient.downloadTrackBySongId(
                    context = context.applicationContext,
                    rawSongId = cleanId
                ) { prog ->
                    _newgroundsDownloadingProgress.value =
                        _newgroundsDownloadingProgress.value + (cleanId to prog.coerceIn(0.05f, 1f))
                }
                val downloaded = res.getOrElse { err ->
                    val msg = err.message ?: "Failed to download Song #$cleanId."
                    _newgroundsError.value = msg
                    _undoToastMessage.value = msg
                    return@launch
                }

                val track = downloaded.track
                _downloadedNewgroundsUris.value = _downloadedNewgroundsUris.value + (track.id to downloaded.uriString)
                _newgroundsTracks.value = listOf(track) + _newgroundsTracks.value.filterNot { it.id == track.id }

                val displayTitle = if (track.artist.isNotBlank() && track.artist != "Newgrounds Creator") {
                    "${track.title} — ${track.artist}"
                } else {
                    track.title
                }
                val clip = ClipItem(
                    title = displayTitle,
                    type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.AUDIO,
                    mediaUri = downloaded.uriString,
                    colorHex = track.accentColorHex,
                    startTimeMs = playbackEngine.currentTimeMs.value,
                    durationMs = downloaded.durationMs.coerceIn(3000L, 600_000L),
                    volume = 0.95f
                )
                onAddLayerClipConfirmed(clip)
                _undoToastMessage.value = "Saved '${track.title}' to device & added to timeline"
                onSuccessImported()
            } finally {
                _isNewgroundsLoading.value = false
                _newgroundsDownloadingProgress.value = _newgroundsDownloadingProgress.value - cleanId
            }
        }
    }

    fun searchNewgroundsAudio(query: String = "") {
        if (_isNewgroundsLoading.value) return
        viewModelScope.launch {
            _isNewgroundsLoading.value = true
            _newgroundsError.value = null
            val res = newgroundsClient.browseOrSearch(query)
            _isNewgroundsLoading.value = false
            res.onSuccess { list ->
                _newgroundsTracks.value = list
                if (list.isEmpty()) {
                    _newgroundsError.value = if (query.isBlank()) {
                        "No tracks found on Newgrounds Audio Portal right now."
                    } else {
                        "No Newgrounds tracks matched \"$query\"."
                    }
                }
            }.onFailure { err ->
                _newgroundsError.value = err.message ?: "Failed to load Newgrounds Audio Portal."
            }
        }
    }

    fun previewNewgroundsTrack(context: Context, track: NewgroundsTrack) {
        val previewId = "ng_${track.id}"
        if (audioSynthesizerEngine.isPlayingPreview.value &&
            audioSynthesizerEngine.currentTrackId.value == previewId
        ) {
            audioSynthesizerEngine.stop()
            return
        }
        viewModelScope.launch {
            val localUri = _downloadedNewgroundsUris.value[track.id]
            val targetUrl = localUri ?: track.audioUrl ?: newgroundsClient.resolveAudioStreamUrl(
                listenUrl = track.listenUrl,
                context = context.applicationContext
            ).getOrElse { err ->
                _newgroundsError.value = err.message ?: "Could not preview '${track.title}'."
                _undoToastMessage.value = "Newgrounds preview failed"
                return@launch
            }
            if (localUri == null && track.audioUrl == null) {
                _newgroundsTracks.value = _newgroundsTracks.value.map {
                    if (it.id == track.id) it.copy(audioUrl = targetUrl) else it
                }
            }
            audioSynthesizerEngine.playAudioUri(
                context = context.applicationContext,
                id = previewId,
                uriString = targetUrl,
                durationMs = track.durationSec * 1000L
            )
        }
    }

    fun downloadAndImportNewgroundsTrack(
        context: Context,
        track: NewgroundsTrack,
        importToTimeline: Boolean = true
    ) {
        if (_newgroundsDownloadingProgress.value.containsKey(track.id)) return
        viewModelScope.launch {
            _newgroundsDownloadingProgress.value = _newgroundsDownloadingProgress.value + (track.id to 0.05f)
            _newgroundsError.value = null
            try {
                val existingUri = _downloadedNewgroundsUris.value[track.id]
                val finalUri = if (!existingUri.isNullOrBlank()) {
                    existingUri
                } else {
                    val res = newgroundsClient.downloadTrack(context.applicationContext, track) { prog ->
                        _newgroundsDownloadingProgress.value =
                            _newgroundsDownloadingProgress.value + (track.id to prog.coerceIn(0.05f, 1f))
                    }
                    val pair = res.getOrElse { err ->
                        val msg = err.message ?: "Failed to download '${track.title}'."
                        _newgroundsError.value = msg
                        _undoToastMessage.value = msg
                        return@launch
                    }
                    _downloadedNewgroundsUris.value = _downloadedNewgroundsUris.value + (track.id to pair.second)
                    pair.second
                }

                if (importToTimeline) {
                    val clip = ClipItem(
                        title = "${track.title} — ${track.artist}",
                        type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.AUDIO,
                        mediaUri = finalUri,
                        colorHex = track.accentColorHex,
                        startTimeMs = playbackEngine.currentTimeMs.value,
                        durationMs = (track.durationSec * 1000L).coerceIn(3000L, 600_000L),
                        volume = 0.95f
                    )
                    onAddLayerClipConfirmed(clip)
                    _undoToastMessage.value = "Downloaded & imported '${track.title}'"
                } else {
                    _undoToastMessage.value = "Saved '${track.title}' to Audio library"
                }
            } finally {
                _newgroundsDownloadingProgress.value = _newgroundsDownloadingProgress.value - track.id
            }
        }
    }

    // --- GIPHY STICKERS & GIFS ACTIONS ---
    fun isGiphyKeyConfigured(): Boolean = giphyClient.isApiKeyConfigured()

    fun searchGiphyStickers(query: String = "") {
        viewModelScope.launch {
            _isGiphyStickersLoading.value = true
            _giphyStickersError.value = null
            val res = giphyClient.fetchStickers(query = query)
            _isGiphyStickersLoading.value = false
            res.onSuccess { items ->
                _giphyStickers.value = items
                if (items.isEmpty()) {
                    _giphyStickersError.value = if (query.isBlank()) {
                        "No trending stickers returned from Giphy."
                    } else {
                        "No Giphy stickers matched \"$query\"."
                    }
                }
            }.onFailure { err ->
                _giphyStickersError.value = err.message ?: "Failed to load Giphy stickers."
            }
        }
    }

    fun searchGiphyGifs(query: String = "") {
        viewModelScope.launch {
            _isGiphyGifsLoading.value = true
            _giphyGifsError.value = null
            val res = giphyClient.fetchGifs(query = query)
            _isGiphyGifsLoading.value = false
            res.onSuccess { items ->
                _giphyGifs.value = items
                if (items.isEmpty()) {
                    _giphyGifsError.value = if (query.isBlank()) {
                        "No trending GIFs returned from Giphy."
                    } else {
                        "No Giphy GIFs matched \"$query\"."
                    }
                }
            }.onFailure { err ->
                _giphyGifsError.value = err.message ?: "Failed to load Giphy GIFs."
            }
        }
    }

    fun downloadAndImportGiphyMedia(
        context: Context,
        item: GiphyMediaItem,
        startTimeMs: Long = playbackEngine.currentTimeMs.value,
        onComplete: () -> Unit = {}
    ) {
        if (_giphyDownloadingIds.value.contains(item.id)) return
        viewModelScope.launch {
            _giphyDownloadingIds.value = _giphyDownloadingIds.value + item.id
            try {
                val res = giphyClient.downloadGifToLibrary(context.applicationContext, item)
                res.onSuccess { asset ->
                    val clip = ClipItem(
                        title = item.title.take(36).ifBlank { if (item.isSticker) "Giphy Sticker" else "Giphy GIF" },
                        type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.VIDEO_SAMPLE,
                        mediaUri = asset.uriString,
                        colorHex = 0x00000000L,
                        startTimeMs = startTimeMs.coerceAtLeast(0L),
                        durationMs = asset.durationMs.coerceIn(1500L, 12_000L),
                        baseTransform = TransformState(
                            scaleX = if (item.isSticker) 0.65f else 0.85f,
                            scaleY = if (item.isSticker) 0.65f else 0.85f
                        )
                    )
                    onAddLayerClipConfirmed(clip)
                    viewModelScope.launch {
                        runCatching {
                            com.kidgamer0022.VEXORA1.vfx.pro.data.DeviceMediaScanner.loadDeviceAndStudioMedia(
                                context.applicationContext
                            )
                        }
                    }
                    _undoToastMessage.value = "Saved & added '${clip.title}'"
                    onComplete()
                }.onFailure { err ->
                    val msg = err.message ?: "Failed to download Giphy GIF"
                    if (item.isSticker) _giphyStickersError.value = msg else _giphyGifsError.value = msg
                    _undoToastMessage.value = msg
                }
            } finally {
                _giphyDownloadingIds.value = _giphyDownloadingIds.value - item.id
            }
        }
    }

    fun buildAnimated3DClip(
        title: String,
        config: Model3DConfig,
        durationMs: Long,
        keyframes: List<Keyframe3DEntry>,
        startTimeMs: Long = playbackEngine.currentTimeMs.value
    ): ClipItem {
        val safeDur = durationMs.coerceIn(1000L, 60_000L)
        val sorted = keyframes.sortedBy { it.timeMs }
        val bakedTracks = mutableMapOf<AnimatableProperty, KeyframeTrack>()
        if (sorted.isNotEmpty()) {
            fun easingFromLabel(label: String): EasingType = when (label) {
                "Linear" -> EasingType.Linear
                "Ease In" -> EasingType.EaseIn
                "Ease Out" -> EasingType.EaseOut
                "Bounce" -> EasingType.Bounce
                else -> EasingType.EaseInOut
            }
            fun trackFor(prop: AnimatableProperty, extractor: (Keyframe3DEntry) -> Float): KeyframeTrack {
                val list = sorted.map { kf ->
                    Keyframe(
                        timeMs = kf.timeMs.coerceIn(0L, safeDur),
                        value = prop.sanitizeValue(extractor(kf)),
                        easing = easingFromLabel(kf.easingLabel)
                    )
                }
                return KeyframeTrack(property = prop, keyframes = list)
            }
            bakedTracks[AnimatableProperty.ROTATION_X_3D] = trackFor(AnimatableProperty.ROTATION_X_3D) { it.rotationX }
            bakedTracks[AnimatableProperty.ROTATION_Y_3D] = trackFor(AnimatableProperty.ROTATION_Y_3D) { it.rotationY }
            bakedTracks[AnimatableProperty.ROTATION_Z_3D] = trackFor(AnimatableProperty.ROTATION_Z_3D) { it.rotationZ }
            bakedTracks[AnimatableProperty.DEPTH_Z_3D] = trackFor(AnimatableProperty.DEPTH_Z_3D) { it.depthZ }
            bakedTracks[AnimatableProperty.POSITION_X] = trackFor(AnimatableProperty.POSITION_X) { it.posX * 140f }
            bakedTracks[AnimatableProperty.POSITION_Y] = trackFor(AnimatableProperty.POSITION_Y) { -it.posY * 140f }
            bakedTracks[AnimatableProperty.SCALE] = trackFor(AnimatableProperty.SCALE) { it.modelScale }
        }
        return ClipItem(
            title = title.trim().ifBlank { "3D Object" },
            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.MODEL_3D,
            colorHex = config.materialColorHex,
            startTimeMs = startTimeMs.coerceAtLeast(0L),
            durationMs = safeDur,
            model3dConfig = config,
            keyframeTracks = bakedTracks
        )
    }

    // ────────────────────────── DEDICATED PRO STUDIO TOOL MUTATORS ──────────────────────────

    fun setComparisonMode(mode: com.kidgamer0022.VEXORA1.vfx.pro.model.VideoComparisonMode) {
        _comparisonMode.value = mode
    }

    fun setComparisonSplitFraction(fraction: Float) {
        _comparisonSplitFraction.value = fraction.coerceIn(0.05f, 0.95f)
    }

    fun updateClipStabilization(clipId: String, config: com.kidgamer0022.VEXORA1.vfx.pro.model.StabilizationConfig) {
        repository.updateClip(clipId, "Update Video Stabilization") { it.copy(stabilizationConfig = config) }
        _undoToastMessage.value = if (config.enabled) "Stabilization applied" else "Stabilization disabled"
        syncCurrentProjectToCloud()
    }

    fun updateClipMultiCam(clipId: String, config: com.kidgamer0022.VEXORA1.vfx.pro.model.MultiCamConfig) {
        val activeAngle = config.angles.getOrNull(config.activeAngleIndex)
        repository.updateClip(clipId, "Update Multi-Camera") { clip ->
            clip.copy(
                multiCamConfig = config,
                mediaUri = activeAngle?.mediaUri ?: clip.mediaUri
            )
        }
        syncCurrentProjectToCloud()
    }

    fun cutMultiCamAtPlayhead(clipId: String, angleIndex: Int) {
        val splitAt = playbackEngine.currentTimeMs.value
        val clip = currentProject.value.findClip(clipId) ?: return
        val mc = clip.multiCamConfig ?: return
        if (splitAt > clip.startTimeMs + 120L && splitAt < clip.endTimeMs - 120L) {
            repository.splitClipAtPlayhead(clipId, splitAt)
        }
        val activeAngle = mc.angles.getOrNull(angleIndex)
        val rightClip = currentProject.value.tracks
            .flatMap { it.clips }
            .firstOrNull { it.startTimeMs >= splitAt - 10L && it.title == clip.title }
        val targetId = rightClip?.id ?: clipId
        repository.updateClip(targetId, "Cut Multi-Cam Angle") {
            it.copy(
                multiCamConfig = mc.copy(activeAngleIndex = angleIndex),
                mediaUri = activeAngle?.mediaUri ?: it.mediaUri
            )
        }
        _undoToastMessage.value = "Switched to ${activeAngle?.label ?: "Cam ${angleIndex + 1}"}"
        syncCurrentProjectToCloud()
    }

    fun createSeamlessLoopForClip(clipId: String, crossfadeMs: Long, bouncePingPong: Boolean, repeatCount: Int) {
        val proj = currentProject.value
        val clip = proj.findClip(clipId) ?: return
        val track = proj.findTrackForClip(clipId) ?: return
        val extra = mutableListOf<ClipItem>()
        var cursor = clip.endTimeMs
        val cycles = repeatCount.coerceIn(1, 5)
        for (i in 1..cycles) {
            val shouldReverse = bouncePingPong && (i % 2 == 1)
            val copyStart = if (!bouncePingPong) (cursor - crossfadeMs.coerceAtMost(clip.durationMs / 2L)).coerceAtLeast(clip.startTimeMs + 200L) else cursor
            extra.add(
                clip.copy(
                    id = java.util.UUID.randomUUID().toString(),
                    title = "${clip.title} (Loop $i)",
                    startTimeMs = copyStart,
                    isReversed = if (bouncePingPong) !clip.isReversed && shouldReverse else clip.isReversed
                )
            )
            cursor = copyStart + clip.durationMs
        }
        val updatedTracks = proj.tracks.map { t ->
            if (t.id == track.id) t.copy(clips = t.clips + extra) else t
        }
        val newDur = maxOf(proj.durationMs, cursor)
        repository.updateCurrentProject(proj.copy(tracks = updatedTracks, durationMs = newDur), "Create Seamless Loop")
        playbackEngine.setDuration(newDur)
        _undoToastMessage.value = "Created seamless loop ($cycles cycle${if (cycles > 1) "s" else ""})"
        syncCurrentProjectToCloud()
    }

    fun updateClipChromaKey(clipId: String, config: com.kidgamer0022.VEXORA1.vfx.pro.model.ChromaKeyConfig) {
        repository.updateClip(clipId, "Update Chroma Key") { it.copy(chromaKey = config) }
        _undoToastMessage.value = if (config.enabled) "Chroma key enabled" else "Chroma key disabled"
        syncCurrentProjectToCloud()
    }

    fun updateClipMarkers(clipId: String, markers: List<com.kidgamer0022.VEXORA1.vfx.pro.model.ClipMarker>) {
        repository.updateClip(clipId, "Update Clip Markers") { it.copy(markers = markers) }
        syncCurrentProjectToCloud()
    }

    fun insertFreezeFrameForClip(clipId: String, durationMs: Long) {
        val proj = currentProject.value
        val clip = proj.findClip(clipId) ?: return
        val track = proj.findTrackForClip(clipId) ?: return
        val holdDur = durationMs.coerceIn(300L, 15_000L)
        val atMs = playbackEngine.currentTimeMs.value.coerceIn(clip.startTimeMs, clip.endTimeMs)
        val frozen = clip.copy(
            id = java.util.UUID.randomUUID().toString(),
            title = "${clip.title} (Freeze)",
            startTimeMs = atMs,
            durationMs = holdDur,
            speed = 0.01f,
            speedRampPoints = emptyList()
        )
        val updatedTracks = proj.tracks.map { t ->
            if (t.id == track.id) {
                val shifted = t.clips.map { c ->
                    if (c.startTimeMs > atMs) c.copy(startTimeMs = c.startTimeMs + holdDur) else c
                }
                t.copy(clips = shifted + frozen)
            } else t
        }
        val newDur = maxOf(proj.durationMs, updatedTracks.flatMap { it.clips }.maxOfOrNull { it.endTimeMs } ?: proj.durationMs)
        repository.updateCurrentProject(proj.copy(tracks = updatedTracks, durationMs = newDur), "Insert Freeze Frame")
        playbackEngine.setDuration(newDur)
        _undoToastMessage.value = "Inserted ${holdDur / 1000f}s freeze frame"
        syncCurrentProjectToCloud()
    }

    fun setClipReversed(clipId: String, reversed: Boolean) {
        repository.updateClip(clipId, if (reversed) "Reverse Clip" else "Forward Clip") { it.copy(isReversed = reversed) }
        _undoToastMessage.value = if (reversed) "Clip reversed" else "Clip set to forward"
        syncCurrentProjectToCloud()
    }

    fun insertNestedComposition(sourceProject: Project) {
        val startMs = playbackEngine.currentTimeMs.value
        val nested = ClipItem(
            title = "Comp: ${sourceProject.title}",
            type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.NESTED_COMP,
            colorHex = 0xFF7C4DFFL,
            startTimeMs = startMs,
            durationMs = sourceProject.durationMs.coerceIn(1_000L, 120_000L),
            nestedCompConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.NestedCompConfig(
                sourceProjectId = sourceProject.id,
                sourceProjectTitle = sourceProject.title
            )
        )
        com.kidgamer0022.VEXORA1.vfx.pro.engine.NestedCompositionRegistry.register(sourceProject)
        onAddLayerClipConfirmed(nested)
        _undoToastMessage.value = "Embedded '${sourceProject.title}'"
    }

    fun saveCurrentAsNestedComposition(name: String) {
        val copy = currentProject.value.copy(
            id = java.util.UUID.randomUUID().toString(),
            title = name,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        repository.createNewProject(copy)
        com.kidgamer0022.VEXORA1.vfx.pro.engine.NestedCompositionRegistry.register(copy)
        _undoToastMessage.value = "Saved reusable comp '$name'"
    }

    fun splitClipAtTimestamps(clipId: String, timestampsMs: List<Long>) {
        if (timestampsMs.isEmpty()) return
        val proj = currentProject.value
        val clip = proj.findClip(clipId) ?: return
        val track = proj.findTrackForClip(clipId) ?: return
        val sortedCuts = timestampsMs
            .filter { it > clip.startTimeMs + 250L && it < clip.endTimeMs - 250L }
            .distinct()
            .sorted()
        if (sortedCuts.isEmpty()) return

        val points = listOf(clip.startTimeMs) + sortedCuts + listOf(clip.endTimeMs)
        val pieces = points.zipWithNext().mapIndexed { idx, (s, e) ->
            clip.copy(
                id = if (idx == 0) clip.id else java.util.UUID.randomUUID().toString(),
                title = "${clip.title} #${idx + 1}",
                startTimeMs = s,
                durationMs = (e - s).coerceAtLeast(100L)
            )
        }
        val updatedTracks = proj.tracks.map { t ->
            if (t.id == track.id) {
                t.copy(clips = t.clips.filterNot { it.id == clip.id } + pieces)
            } else t
        }
        repository.updateCurrentProject(proj.copy(tracks = updatedTracks), "Auto-Split at Scene Cuts")
        _undoToastMessage.value = "Split clip into ${pieces.size} scenes"
        syncCurrentProjectToCloud()
    }

    fun updateClipAudioProcessing(clipId: String, config: com.kidgamer0022.VEXORA1.vfx.pro.model.AudioProcessingConfig) {
        repository.updateClip(clipId, "Update Audio FX") { it.copy(audioProcessing = config) }
        _undoToastMessage.value = "Audio FX updated"
        syncCurrentProjectToCloud()
    }

    fun addOrUpdateBeatVisualizer(config: com.kidgamer0022.VEXORA1.vfx.pro.model.BeatVisualizerConfig, existingClipId: String? = null) {
        if (existingClipId != null) {
            repository.updateClip(existingClipId, "Update Beat Visualizer") {
                it.copy(beatVisualizerConfig = config)
            }
            _undoToastMessage.value = "Updated Beat Visualizer"
        } else {
            val clip = ClipItem(
                title = "Beat Viz (${config.style.label})",
                type = com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType.BEAT_VISUALIZER,
                colorHex = config.primaryColorHex,
                startTimeMs = playbackEngine.currentTimeMs.value,
                durationMs = minOf(currentProject.value.durationMs, 10_000L).coerceAtLeast(2_000L),
                beatVisualizerConfig = config
            )
            onAddLayerClipConfirmed(clip)
            _undoToastMessage.value = "Added Beat Visualizer layer"
        }
        syncCurrentProjectToCloud()
    }

    fun updateClipSkeleton(clipId: String, bones: List<com.kidgamer0022.VEXORA1.vfx.pro.model.Bone3DNode>) {
        repository.updateClip(clipId, "Update 3D Skeleton") { c ->
            val m = c.model3dConfig ?: Model3DConfig()
            c.copy(model3dConfig = m.copy(skeleton = bones))
        }
        _undoToastMessage.value = "Updated skeleton (${bones.size} bones)"
        syncCurrentProjectToCloud()
    }

    fun updateClipEnvMap(clipId: String, envMap: com.kidgamer0022.VEXORA1.vfx.pro.model.EnvironmentMap3DConfig) {
        repository.updateClip(clipId, "Update 3D Environment Map") { c ->
            val m = c.model3dConfig ?: Model3DConfig()
            c.copy(model3dConfig = m.copy(envMap = envMap))
        }
        _undoToastMessage.value = if (envMap.enabled) "HDR env map applied" else "HDR env map disabled"
        syncCurrentProjectToCloud()
    }

    fun updateClipCameraDof(clipId: String, dof: com.kidgamer0022.VEXORA1.vfx.pro.model.CameraDof3DConfig) {
        repository.updateClip(clipId, "Update 3D Depth of Field") { c ->
            val m = c.model3dConfig ?: Model3DConfig()
            c.copy(model3dConfig = m.copy(cameraDof = dof))
        }
        _undoToastMessage.value = if (dof.enabled) "Depth of field enabled" else "Depth of field off"
        syncCurrentProjectToCloud()
    }

    fun updateClipLodSystem(clipId: String, lod: com.kidgamer0022.VEXORA1.vfx.pro.model.LodSystem3DConfig) {
        repository.updateClip(clipId, "Update 3D LOD System") { c ->
            val m = c.model3dConfig ?: Model3DConfig()
            c.copy(model3dConfig = m.copy(lodSystem = lod))
        }
        _undoToastMessage.value = if (lod.enabled) "Auto-LOD enabled" else "Auto-LOD disabled"
        syncCurrentProjectToCloud()
    }

    fun refreshProjectVersions(context: Context) {
        _projectVersions.value = com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectVersionManager.listVersions(
            context,
            currentProject.value.id
        )
    }

    fun saveProjectVersionSnapshot(context: Context, label: String) {
        val proj = currentProject.value
        com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectVersionManager.saveSnapshot(context, proj, label)
            .onSuccess {
                refreshProjectVersions(context)
                _undoToastMessage.value = "Saved version '$label'"
            }
            .onFailure {
                _undoToastMessage.value = "Failed to save version: ${it.message}"
            }
    }

    fun restoreProjectVersionSnapshot(context: Context, snapshot: com.kidgamer0022.VEXORA1.vfx.pro.model.ProjectVersionSnapshot) {
        val proj = currentProject.value
        com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectVersionManager.restoreSnapshot(context, proj, snapshot)
            .onSuccess { restored ->
                repository.updateCurrentProject(restored, "Restore Version '${snapshot.label}'")
                playbackEngine.setDuration(restored.durationMs)
                refreshProjectVersions(context)
                _undoToastMessage.value = "Restored '${snapshot.label}' (auto-backed up previous state)"
                syncCurrentProjectToCloud()
            }
            .onFailure {
                _undoToastMessage.value = "Restore failed: ${it.message}"
            }
    }

    fun deleteProjectVersionSnapshot(context: Context, snapshotId: String) {
        _projectVersions.value = com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectVersionManager.deleteSnapshot(
            context,
            currentProject.value.id,
            snapshotId
        )
    }

    fun createFromTemplateSpec(spec: com.kidgamer0022.VEXORA1.vfx.pro.model.ProjectTemplateSpec) {
        val created = com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectTemplatesCatalog.instantiate(spec)
        repository.createNewProject(created)
        repository.selectProject(created.id)
        playbackEngine.setDuration(created.durationMs)
        _undoToastMessage.value = "Created '${created.title}' from template"
        syncCurrentProjectToCloud()
    }

    fun autoRelinkMissingAssets(context: Context) {
        val report = com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectAssetScanner.autoRelinkMissingAssets(context, currentProject.value)
        if (report.relinkedCount > 0) {
            repository.updateCurrentProject(report.updatedProject, "Auto-Relink Missing Assets")
            syncCurrentProjectToCloud()
        }
        _lastRelinkReport.value = if (report.totalMissingBefore == 0) {
            "No missing assets found."
        } else {
            "Relinked ${report.relinkedCount} of ${report.totalMissingBefore} missing file(s). Remaining: ${report.remainingMissing}."
        }
        _undoToastMessage.value = _lastRelinkReport.value
    }

    fun relinkSingleAsset(oldUri: String, newUri: String) {
        val updated = com.kidgamer0022.VEXORA1.vfx.pro.engine.ProjectAssetScanner.applySingleRelink(currentProject.value, oldUri, newUri)
        repository.updateCurrentProject(updated, "Relink Media Asset")
        _lastRelinkReport.value = "Asset relinked successfully."
        _undoToastMessage.value = "Asset relinked"
        syncCurrentProjectToCloud()
    }

    override fun onCleared() {
        super.onCleared()
        batchQueueJob?.cancel()
        ramCacheJob?.cancel()
        renderPipeline.release()
        audioSynthesizerEngine.release()
        voiceOverRecorderEngine.release()
        nativeTextToSpeechEngine.shutdown()
    }

    private companion object {
        const val TAG = "EditorViewModel"
    }
}
