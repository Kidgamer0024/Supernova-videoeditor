package com.kidgamer0022.VEXORA1.vfx.pro.model

import java.util.UUID

enum class AspectRatio(val ratioText: String, val useCase: String, val ratioFloat: Float) {
    PORTRAIT_9_16("9:16", "TikTok / Reels / Shorts", 9f / 16f),
    LANDSCAPE_16_9("16:9", "YouTube / Cinema", 16f / 9f),
    SQUARE_1_1("1:1", "Instagram Feed", 1f),
    PORTRAIT_4_5("4:5", "Portrait Feed", 4f / 5f),
    CINEMATIC_21_9("21:9", "Anamorphic Scope", 21f / 9f)
}

enum class ExportResolution(val label: String, val width: Int, val height: Int, val bitrateMbps: Float) {
    HD_720P("720p HD", 1280, 720, 6.0f),
    FHD_1080P("1080p Full HD", 1920, 1080, 12.0f),
    UHD_4K("4K Ultra HD", 3840, 2160, 35.0f)
}

enum class FrameRate(val fps: Int, val label: String) {
    FPS_24(24, "24 fps (Cinematic)"),
    FPS_30(30, "30 fps (Standard)"),
    FPS_60(60, "60 fps (Smooth)")
}

data class ExportPreset(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val resolution: ExportResolution,
    val frameRate: FrameRate,
    val bitrateMbps: Float,
    val isBuiltIn: Boolean = false
)

enum class VideoComparisonMode(val label: String) {
    OFF("Off"),
    SPLIT_WIPE("Split Wipe"),
    SIDE_BY_SIDE("Side by Side")
}

data class ProjectVersionSnapshot(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val timestampMs: Long = System.currentTimeMillis(),
    val label: String,
    val clipCount: Int,
    val trackCount: Int,
    val filePath: String
)

data class ProjectTemplateSpec(
    val id: String,
    val title: String,
    val category: String,
    val description: String,
    val aspectRatio: AspectRatio,
    val frameRate: FrameRate,
    val resolution: ExportResolution,
    val accentColorHex: Long
)

data class BatchExportJob(
    val id: String = UUID.randomUUID().toString(),
    val projectId: String,
    val projectTitle: String,
    val resolution: ExportResolution,
    val frameRate: FrameRate,
    val bitrateMbps: Float,
    val status: String = "Queued",
    val progress: Float = 0f,
    val outputPath: String? = null,
    val errorMessage: String? = null
)

data class Project(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val aspectRatio: AspectRatio = AspectRatio.PORTRAIT_9_16,
    val frameRate: FrameRate = FrameRate.FPS_60,
    val resolution: ExportResolution = ExportResolution.FHD_1080P,
    val durationMs: Long = 10_000L,
    val tracks: List<Track> = emptyList(),
    val masterColorGrading: ColorGradingSettings = ColorGradingSettings(),
    val previewBgColorHex: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun findClip(clipId: String): ClipItem? {
        for (track in tracks) {
            val clip = track.clips.find { it.id == clipId }
            if (clip != null) return clip
        }
        return null
    }

    fun findTrackForClip(clipId: String): Track? {
        return tracks.find { track -> track.clips.any { it.id == clipId } }
    }

    fun orderedVisualLayers(includeAudioTracks: Boolean = false): List<OrderedVisualLayer> {
        val list = mutableListOf<OrderedVisualLayer>()
        tracks.forEachIndexed { trackIdx, track ->
            if (!includeAudioTracks && track.type == TrackType.AUDIO) return@forEachIndexed
            track.clips.forEachIndexed { clipIdx, clip ->
                if (clip.type == ClipType.CAMERA) return@forEachIndexed
                if (!includeAudioTracks && clip.type == ClipType.AUDIO) return@forEachIndexed
                list.add(
                    OrderedVisualLayer(
                        clip = clip,
                        track = track,
                        trackIndex = trackIdx,
                        clipIndex = clipIdx
                    )
                )
            }
        }
        return list.sortedWith(
            compareBy<OrderedVisualLayer> { it.clip.zOrder }
                .thenBy { it.track.type.renderWeight() }
                .thenBy { it.trackIndex }
                .thenBy { it.clipIndex }
        )
    }
}

data class OrderedVisualLayer(
    val clip: ClipItem,
    val track: Track,
    val trackIndex: Int,
    val clipIndex: Int
)

fun TrackType.renderWeight(): Int = when (this) {
    TrackType.MAIN_VIDEO -> 0
    TrackType.OVERLAY -> 1
    TrackType.TEXT_STICKER -> 2
    TrackType.ELEMENT -> 3
    TrackType.EFFECTS -> 4
    TrackType.AUDIO -> 5
}
