package com.kidgamer0022.VEXORA1.vfx.pro.engine

import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import com.kidgamer0022.VEXORA1.vfx.pro.data.local.ProjectJsonCodec
import com.kidgamer0022.VEXORA1.vfx.pro.model.AspectRatio
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipItem
import com.kidgamer0022.VEXORA1.vfx.pro.model.ClipType
import com.kidgamer0022.VEXORA1.vfx.pro.model.ExportResolution
import com.kidgamer0022.VEXORA1.vfx.pro.model.FrameRate
import com.kidgamer0022.VEXORA1.vfx.pro.model.Project
import com.kidgamer0022.VEXORA1.vfx.pro.model.ProjectTemplateSpec
import com.kidgamer0022.VEXORA1.vfx.pro.model.ProjectVersionSnapshot
import com.kidgamer0022.VEXORA1.vfx.pro.model.Track
import com.kidgamer0022.VEXORA1.vfx.pro.model.TrackType
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

// ────────────────────────── PROJECT VERSION HISTORY ──────────────────────────

object ProjectVersionManager {
    private const val ROOT_DIR = "project_versions"
    private const val INDEX_FILE = "index.json"
    private const val MAX_SNAPSHOTS_PER_PROJECT = 30

    private fun projectDir(context: Context, projectId: String): File {
        val safeId = projectId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(File(context.applicationContext.filesDir, ROOT_DIR), safeId).apply { mkdirs() }
    }

    private fun indexFile(context: Context, projectId: String): File =
        File(projectDir(context, projectId), INDEX_FILE)

    fun listVersions(context: Context, projectId: String): List<ProjectVersionSnapshot> {
        val idx = indexFile(context, projectId)
        if (!idx.exists()) return emptyList()
        return runCatching {
            val arr = JSONArray(idx.readText())
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val path = o.optString("filePath")
                    if (path.isNotBlank() && File(path).exists()) {
                        add(
                            ProjectVersionSnapshot(
                                id = o.optString("id", UUID.randomUUID().toString()),
                                projectId = o.optString("projectId", projectId),
                                timestampMs = o.optLong("timestampMs", 0L),
                                label = o.optString("label", "Checkpoint"),
                                clipCount = o.optInt("clipCount", 0),
                                trackCount = o.optInt("trackCount", 0),
                                filePath = path
                            )
                        )
                    }
                }
            }.sortedByDescending { it.timestampMs }
        }.getOrDefault(emptyList())
    }

    fun saveSnapshot(
        context: Context,
        project: Project,
        label: String
    ): Result<ProjectVersionSnapshot> = runCatching {
        val dir = projectDir(context, project.id)
        val snapId = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()
        val snapFile = File(dir, "ver_${now}_${snapId.take(8)}.json")
        val encoded = ProjectJsonCodec.encode(project)
        snapFile.writeText(encoded)

        val clipCount = project.tracks.sumOf { it.clips.size }
        val snap = ProjectVersionSnapshot(
            id = snapId,
            projectId = project.id,
            timestampMs = now,
            label = label.trim().ifEmpty { "Auto Checkpoint" },
            clipCount = clipCount,
            trackCount = project.tracks.size,
            filePath = snapFile.absolutePath
        )

        val updated = (listOf(snap) + listVersions(context, project.id))
            .sortedByDescending { it.timestampMs }
        val trimmed = updated.take(MAX_SNAPSHOTS_PER_PROJECT)
        updated.drop(MAX_SNAPSHOTS_PER_PROJECT).forEach { old ->
            runCatching { File(old.filePath).delete() }
        }
        writeIndex(context, project.id, trimmed)
        snap
    }

    fun restoreSnapshot(
        context: Context,
        currentProject: Project,
        snapshot: ProjectVersionSnapshot
    ): Result<Project> = runCatching {
        // Auto-backup the current state before overwriting
        saveSnapshot(context, currentProject, "Before restoring \"${snapshot.label}\"")
        val file = File(snapshot.filePath)
        require(file.exists()) { "Snapshot file is missing on device." }
        val decoded = ProjectJsonCodec.decode(file.readText())
            ?: error("Could not parse project snapshot.")
        decoded.copy(
            id = currentProject.id,
            updatedAt = System.currentTimeMillis()
        )
    }

    fun deleteSnapshot(
        context: Context,
        projectId: String,
        snapshotId: String
    ): List<ProjectVersionSnapshot> {
        val existing = listVersions(context, projectId)
        val toRemove = existing.find { it.id == snapshotId }
        if (toRemove != null) {
            runCatching { File(toRemove.filePath).delete() }
        }
        val remaining = existing.filterNot { it.id == snapshotId }
        writeIndex(context, projectId, remaining)
        return remaining
    }

    private fun writeIndex(
        context: Context,
        projectId: String,
        list: List<ProjectVersionSnapshot>
    ) {
        val arr = JSONArray()
        list.forEach { s ->
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("projectId", s.projectId)
                    put("timestampMs", s.timestampMs)
                    put("label", s.label)
                    put("clipCount", s.clipCount)
                    put("trackCount", s.trackCount)
                    put("filePath", s.filePath)
                }
            )
        }
        indexFile(context, projectId).writeText(arr.toString())
    }
}

// ────────────────────────── PROJECT TEMPLATES ──────────────────────────

object ProjectTemplatesCatalog {
    val templates: List<ProjectTemplateSpec> = listOf(
        ProjectTemplateSpec(
            id = "tpl_vertical_beat",
            title = "Vertical Beat Montage",
            category = "Social",
            description = "9:16 60fps reel with title intro, beat visualizer layer, and punchy grading.",
            aspectRatio = AspectRatio.PORTRAIT_9_16,
            frameRate = FrameRate.FPS_60,
            resolution = ExportResolution.FHD_1080P,
            accentColorHex = 0xFF00E5FFL
        ),
        ProjectTemplateSpec(
            id = "tpl_youtube_talking_head",
            title = "YouTube Talking Head",
            category = "Creator",
            description = "16:9 workspace with lower-third title, audio ducking guide, and adjustment layer.",
            aspectRatio = AspectRatio.LANDSCAPE_16_9,
            frameRate = FrameRate.FPS_30,
            resolution = ExportResolution.FHD_1080P,
            accentColorHex = 0xFFFF5252L
        ),
        ProjectTemplateSpec(
            id = "tpl_podcast_highlight",
            title = "Podcast Highlight",
            category = "Audio",
            description = "1:1 square clip with headline text, radial beat visualizer, and speech focus.",
            aspectRatio = AspectRatio.SQUARE_1_1,
            frameRate = FrameRate.FPS_30,
            resolution = ExportResolution.FHD_1080P,
            accentColorHex = 0xFF7C4DFFL
        ),
        ProjectTemplateSpec(
            id = "tpl_cinematic_trailer",
            title = "Cinematic Trailer",
            category = "Film",
            description = "21:9 anamorphic 24fps timeline with title card, vignette adjustment, and impact FX.",
            aspectRatio = AspectRatio.CINEMATIC_21_9,
            frameRate = FrameRate.FPS_24,
            resolution = ExportResolution.FHD_1080P,
            accentColorHex = 0xFFFFB300L
        ),
        ProjectTemplateSpec(
            id = "tpl_greenscreen_studio",
            title = "Green Screen Studio",
            category = "VFX",
            description = "16:9 compositing rig pre-layered for chroma key foreground and backdrop plate.",
            aspectRatio = AspectRatio.LANDSCAPE_16_9,
            frameRate = FrameRate.FPS_30,
            resolution = ExportResolution.FHD_1080P,
            accentColorHex = 0xFF00E676L
        ),
        ProjectTemplateSpec(
            id = "tpl_3d_product",
            title = "3D Product Showcase",
            category = "3D",
            description = "9:16 spotlight stage with animated 3D hero, soft rim lighting, and product title.",
            aspectRatio = AspectRatio.PORTRAIT_9_16,
            frameRate = FrameRate.FPS_60,
            resolution = ExportResolution.FHD_1080P,
            accentColorHex = 0xFF40C4FFL
        )
    )

    fun instantiate(template: ProjectTemplateSpec, customTitle: String? = null): Project {
        val now = System.currentTimeMillis()
        val mainTrack = Track(
            id = UUID.randomUUID().toString(),
            name = "Main Video",
            type = TrackType.MAIN_VIDEO
        )
        val overlayTrack = Track(
            id = UUID.randomUUID().toString(),
            name = "Overlay",
            type = TrackType.OVERLAY
        )
        val textTrack = Track(
            id = UUID.randomUUID().toString(),
            name = "Titles",
            type = TrackType.TEXT_STICKER
        )
        val fxTrack = Track(
            id = UUID.randomUUID().toString(),
            name = "FX & Adjustments",
            type = TrackType.EFFECTS
        )
        val audioTrack = Track(
            id = UUID.randomUUID().toString(),
            name = "Audio",
            type = TrackType.AUDIO
        )

        val tracks = when (template.id) {
            "tpl_vertical_beat" -> listOf(
                mainTrack,
                textTrack.copy(
                    clips = listOf(
                        ClipItem(
                            trackId = textTrack.id,
                            title = "HOOK TITLE",
                            type = ClipType.TEXT,
                            startTimeMs = 0L,
                            durationMs = 2_600L,
                            textConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.TextConfig(
                                text = "DROP THE BEAT",
                                textColor = 0xFFFFFFFFL,
                                fontSizeSp = 44f
                            ),
                            baseTransform = com.kidgamer0022.VEXORA1.vfx.pro.model.TransformState(positionY = -0.32f)
                        )
                    )
                ),
                fxTrack.copy(
                    clips = listOf(
                        ClipItem(
                            trackId = fxTrack.id,
                            title = "Beat Visualizer",
                            type = ClipType.BEAT_VISUALIZER,
                            startTimeMs = 0L,
                            durationMs = 10_000L,
                            beatVisualizerConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.BeatVisualizerConfig(
                                style = com.kidgamer0022.VEXORA1.vfx.pro.model.BeatVisualizerStyle.SPECTRUM_BARS,
                                primaryColorHex = 0xFF00E5FFL,
                                secondaryColorHex = 0xFFFF2E93L,
                                barCount = 28
                            ),
                            baseTransform = com.kidgamer0022.VEXORA1.vfx.pro.model.TransformState(positionY = 0.25f)
                        )
                    )
                ),
                audioTrack
            )

            "tpl_youtube_talking_head" -> listOf(
                mainTrack,
                textTrack.copy(
                    clips = listOf(
                        ClipItem(
                            trackId = textTrack.id,
                            title = "Lower Third",
                            type = ClipType.TEXT,
                            startTimeMs = 500L,
                            durationMs = 3_500L,
                            textConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.TextConfig(
                                text = "YOUR NAME  |  CREATOR",
                                textColor = 0xFFFFFFFFL,
                                fontSizeSp = 28f,
                                hasBackgroundPill = true
                            ),
                            baseTransform = com.kidgamer0022.VEXORA1.vfx.pro.model.TransformState(positionX = -0.22f, positionY = 0.34f)
                        )
                    )
                ),
                fxTrack.copy(
                    clips = listOf(
                        ClipItem(
                            trackId = fxTrack.id,
                            title = "Studio Grade",
                            type = ClipType.ADJUSTMENT,
                            startTimeMs = 0L,
                            durationMs = 12_000L,
                            colorGrading = com.kidgamer0022.VEXORA1.vfx.pro.model.ColorGradingSettings(
                                contrast = 1.12f,
                                saturation = 1.08f,
                                vignette = 18f,
                                sharpness = 15f
                            )
                        )
                    )
                ),
                audioTrack
            )

            "tpl_podcast_highlight" -> listOf(
                mainTrack,
                textTrack.copy(
                    clips = listOf(
                        ClipItem(
                            trackId = textTrack.id,
                            title = "Episode Quote",
                            type = ClipType.TEXT,
                            startTimeMs = 0L,
                            durationMs = 10_000L,
                            textConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.TextConfig(
                                text = "EPISODE HIGHLIGHT",
                                textColor = 0xFFEAEAF5L,
                                fontSizeSp = 34f
                            ),
                            baseTransform = com.kidgamer0022.VEXORA1.vfx.pro.model.TransformState(positionY = -0.35f)
                        )
                    )
                ),
                fxTrack.copy(
                    clips = listOf(
                        ClipItem(
                            trackId = fxTrack.id,
                            title = "Radial Waveform",
                            type = ClipType.BEAT_VISUALIZER,
                            startTimeMs = 0L,
                            durationMs = 10_000L,
                            beatVisualizerConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.BeatVisualizerConfig(
                                style = com.kidgamer0022.VEXORA1.vfx.pro.model.BeatVisualizerStyle.RADIAL_PULSE,
                                primaryColorHex = 0xFF7C4DFFL,
                                secondaryColorHex = 0xFF00E5FFL,
                                barCount = 32
                            )
                        )
                    )
                ),
                audioTrack
            )

            "tpl_cinematic_trailer" -> listOf(
                mainTrack,
                textTrack.copy(
                    clips = listOf(
                        ClipItem(
                            trackId = textTrack.id,
                            title = "Trailer Title",
                            type = ClipType.TEXT,
                            startTimeMs = 1_200L,
                            durationMs = 3_800L,
                            textConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.TextConfig(
                                text = "COMING SOON",
                                textColor = 0xFFFFE082L,
                                fontSizeSp = 48f
                            )
                        )
                    )
                ),

                fxTrack.copy(
                    clips = listOf(
                        ClipItem(
                            trackId = fxTrack.id,
                            title = "Cinema Grade",
                            type = ClipType.ADJUSTMENT,
                            startTimeMs = 0L,
                            durationMs = 12_000L,
                            colorGrading = com.kidgamer0022.VEXORA1.vfx.pro.model.ColorGradingSettings(
                                contrast = 1.22f,
                                shadows = -15f,
                                highlights = 10f,
                                vignette = 35f,
                                temperature = -10f,
                                lutPreset = com.kidgamer0022.VEXORA1.vfx.pro.model.LutPreset.TEAL_AND_ORANGE,
                                lutIntensity = 0.65f
                            )
                        )
                    )
                ),
                audioTrack
            )

            "tpl_greenscreen_studio" -> listOf(
                mainTrack,
                overlayTrack.copy(
                    clips = listOf(
                        ClipItem(
                            trackId = overlayTrack.id,
                            title = "Keyed Foreground",
                            type = ClipType.SHAPE,
                            startTimeMs = 0L,
                            durationMs = 10_000L,
                            colorHex = 0xFF00E676L,
                            shapeConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.ShapeConfig(
                                fillColor = 0xFF00E676L
                            ),
                            chromaKey = com.kidgamer0022.VEXORA1.vfx.pro.model.ChromaKeyConfig(
                                enabled = true,
                                keyColorHex = 0xFF00FF00L,
                                similarity = 0.36f,
                                softness = 0.18f,
                                spillSuppression = 0.35f
                            )
                        )
                    )
                ),
                textTrack,
                fxTrack,
                audioTrack
            )

            else -> listOf(
                mainTrack,
                overlayTrack.copy(
                    clips = listOf(
                        ClipItem(
                            trackId = overlayTrack.id,
                            title = "Hero 3D Object",
                            type = ClipType.MODEL_3D,
                            startTimeMs = 0L,
                            durationMs = 10_000L,
                            model3dConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.Model3DConfig(
                                source = com.kidgamer0022.VEXORA1.vfx.pro.model.Model3DSource.PRIMITIVE,
                                primitiveShape = com.kidgamer0022.VEXORA1.vfx.pro.model.Primitive3DShape.OCTAHEDRON,
                                materialColorHex = 0xFF40C4FFL,
                                metallic = 0.72f
                            )
                        )
                    )
                ),
                textTrack.copy(
                    clips = listOf(
                        ClipItem(
                            trackId = textTrack.id,
                            title = "Product Title",
                            type = ClipType.TEXT,
                            startTimeMs = 400L,
                            durationMs = 4_500L,
                            textConfig = com.kidgamer0022.VEXORA1.vfx.pro.model.TextConfig(
                                text = "NEW DROP 2026",
                                textColor = 0xFFFFFFFFL,
                                fontSizeSp = 36f
                            ),
                            baseTransform = com.kidgamer0022.VEXORA1.vfx.pro.model.TransformState(positionY = 0.36f)
                        )
                    )
                ),
                fxTrack,
                audioTrack
            )
        }

        return Project(
            id = UUID.randomUUID().toString(),
            title = customTitle?.trim()?.takeIf { it.isNotEmpty() } ?: template.title,
            aspectRatio = template.aspectRatio,
            frameRate = template.frameRate,
            resolution = template.resolution,
            durationMs = 12_000L,
            tracks = tracks,
            createdAt = now,
            updatedAt = now
        )
    }
}

// ────────────────────────── PROJECT ASSET MANAGER & RELINKER ──────────────────────────

enum class ProjectAssetCategory(val label: String) {
    VIDEO("Video"),
    IMAGE("Image"),
    AUDIO("Audio"),
    MODEL_3D("3D Model")
}

data class ProjectAssetRecord(
    val uri: String,
    val displayName: String,
    val category: ProjectAssetCategory,
    val clipIds: List<String>,
    val clipNames: List<String>,
    val isMissing: Boolean,
    val sizeBytes: Long? = null
)

data class RelinkBatchReport(
    val totalMissingBefore: Int,
    val relinkedCount: Int,
    val remainingMissing: Int,
    val updatedProject: Project
)

object ProjectAssetScanner {
    fun scanProject(context: Context, project: Project): List<ProjectAssetRecord> {
        data class Entry(
            val category: ProjectAssetCategory,
            val clipIds: MutableList<String>,
            val clipNames: MutableList<String>
        )

        val map = linkedMapOf<String, Entry>()
        fun addRef(uri: String?, category: ProjectAssetCategory, clip: ClipItem) {
            val clean = uri?.trim().orEmpty()
            if (clean.isEmpty()) return
            val existing = map.getOrPut(clean) {
                Entry(category, mutableListOf(), mutableListOf())
            }
            if (clip.id !in existing.clipIds) {
                existing.clipIds.add(clip.id)
                existing.clipNames.add(clip.title)
            }
        }

        for (track in project.tracks) {
            for (clip in track.clips) {
                when (clip.type) {
                    ClipType.VIDEO_SAMPLE -> {
                        val uri = clip.mediaUri
                        if (!uri.isNullOrBlank()) {
                            val lower = uri.lowercase()
                            val cat = if (lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".webp")) {
                                ProjectAssetCategory.IMAGE
                            } else ProjectAssetCategory.VIDEO
                            addRef(uri, cat, clip)
                        }
                    }
                    ClipType.AUDIO -> addRef(clip.mediaUri, ProjectAssetCategory.AUDIO, clip)
                    ClipType.MODEL_3D -> {
                        addRef(clip.model3dConfig?.importedUri, ProjectAssetCategory.MODEL_3D, clip)
                        addRef(clip.model3dConfig?.imageUri, ProjectAssetCategory.IMAGE, clip)
                        addRef(clip.model3dConfig?.envMap?.customImageUri, ProjectAssetCategory.IMAGE, clip)
                    }
                    else -> {
                        if (!clip.mediaUri.isNullOrBlank()) {
                            addRef(clip.mediaUri, ProjectAssetCategory.VIDEO, clip)
                        }
                    }
                }
                clip.multiCamConfig?.angles?.forEach { angle ->
                    addRef(angle.mediaUri, ProjectAssetCategory.VIDEO, clip)
                }
            }
        }

        return map.entries.map { (uri, entry) ->
            val accessible = isUriAccessible(context, uri)
            val name = extractDisplayName(context, uri)
            val size = querySizeBytes(context, uri)
            ProjectAssetRecord(
                uri = uri,
                displayName = name,
                category = entry.category,
                clipIds = entry.clipIds.toList(),
                clipNames = entry.clipNames.toList(),
                isMissing = !accessible,
                sizeBytes = size
            )
        }
    }

    fun isUriAccessible(context: Context, uriString: String): Boolean {
        if (uriString.isBlank()) return false
        return runCatching {
            val parsed = Uri.parse(uriString)
            when (parsed.scheme?.lowercase()) {
                "http", "https" -> true
                "file", null -> {
                    val path = parsed.path ?: uriString
                    val f = File(path)
                    f.exists() && f.canRead()
                }
                "content" -> {
                    context.contentResolver.openAssetFileDescriptor(parsed, "r")?.use { true } ?: false
                }
                else -> false
            }
        }.getOrDefault(false)
    }

    fun extractDisplayName(context: Context, uriString: String): String {
        val parsed = runCatching { Uri.parse(uriString) }.getOrNull()
        if (parsed != null && parsed.scheme == "content") {
            runCatching {
                context.contentResolver.query(
                    parsed,
                    arrayOf(MediaStore.MediaColumns.DISPLAY_NAME),
                    null, null, null
                )?.use { c ->
                    if (c.moveToFirst()) {
                        val n = c.getString(0)
                        if (!n.isNullOrBlank()) return n
                    }
                }
            }
        }
        val tail = uriString.substringAfterLast('/').substringBefore('?')
        return tail.ifBlank { "asset_file" }
    }

    private fun querySizeBytes(context: Context, uriString: String): Long? = runCatching {
        val parsed = Uri.parse(uriString)
        when (parsed.scheme?.lowercase()) {
            "file", null -> File(parsed.path ?: uriString).takeIf { it.exists() }?.length()
            "content" -> context.contentResolver.openAssetFileDescriptor(parsed, "r")?.use {
                it.length.takeIf { len -> len >= 0L }
            }
            else -> null
        }
    }.getOrNull()

    fun autoRelinkMissingAssets(context: Context, project: Project): RelinkBatchReport {
        val scanned = scanProject(context, project)
        val missing = scanned.filter { it.isMissing }
        if (missing.isEmpty()) {
            return RelinkBatchReport(0, 0, 0, project)
        }

        // Index files within app-owned directories (zero broad storage permission required)
        val localFiles = buildList {
            listOf(context.applicationContext.filesDir, context.applicationContext.cacheDir).forEach { root ->
                root.walkTopDown().maxDepth(4).filter { it.isFile && it.length() > 0L }.forEach { add(it) }
            }
        }.associateBy { it.name.lowercase() }

        var working = project
        var relinked = 0

        for (asset in missing) {
            val targetName = asset.displayName.lowercase()
            val candidateUri = localFiles[targetName]?.let { Uri.fromFile(it).toString() }
                ?: findInMediaStoreByName(context, asset.displayName, asset.category)

            if (!candidateUri.isNullOrBlank() && isUriAccessible(context, candidateUri)) {
                working = applySingleRelink(working, asset.uri, candidateUri)
                relinked++
            }
        }

        return RelinkBatchReport(
            totalMissingBefore = missing.size,
            relinkedCount = relinked,
            remainingMissing = (missing.size - relinked).coerceAtLeast(0),
            updatedProject = working
        )
    }

    private fun findInMediaStoreByName(
        context: Context,
        displayName: String,
        category: ProjectAssetCategory
    ): String? {
        val collection = when (category) {
            ProjectAssetCategory.VIDEO -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            ProjectAssetCategory.IMAGE -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            ProjectAssetCategory.AUDIO -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
            ProjectAssetCategory.MODEL_3D -> return null
        }
        return runCatching {
            context.contentResolver.query(
                collection,
                arrayOf(MediaStore.MediaColumns._ID, MediaStore.MediaColumns.DISPLAY_NAME),
                "${MediaStore.MediaColumns.DISPLAY_NAME} = ?",
                arrayOf(displayName),
                null
            )?.use { c ->
                if (c.moveToFirst()) {
                    val id = c.getLong(0)
                    Uri.withAppendedPath(collection, id.toString()).toString()
                } else null
            }
        }.getOrNull()
    }

    fun applySingleRelink(project: Project, oldUri: String, newUri: String): Project {
        val updatedTracks = project.tracks.map { track ->
            track.copy(
                clips = track.clips.map { clip ->
                    var c = clip
                    if (c.mediaUri == oldUri) {
                        c = c.copy(mediaUri = newUri)
                    }
                    c.model3dConfig?.let { m ->
                        var updatedM = m
                        if (m.importedUri == oldUri) updatedM = updatedM.copy(importedUri = newUri)
                        if (m.imageUri == oldUri) updatedM = updatedM.copy(imageUri = newUri)
                        if (m.envMap?.customImageUri == oldUri) {
                            updatedM = updatedM.copy(envMap = m.envMap.copy(customImageUri = newUri))
                        }
                        if (updatedM != m) c = c.copy(model3dConfig = updatedM)
                    }
                    c.multiCamConfig?.let { mc ->
                        if (mc.angles.any { it.mediaUri == oldUri }) {
                            c = c.copy(
                                multiCamConfig = mc.copy(
                                    angles = mc.angles.map { a ->
                                        if (a.mediaUri == oldUri) a.copy(mediaUri = newUri) else a
                                    }
                                )
                            )
                        }
                    }
                    c
                }
            )
        }
        return project.copy(tracks = updatedTracks, updatedAt = System.currentTimeMillis())
    }
}
