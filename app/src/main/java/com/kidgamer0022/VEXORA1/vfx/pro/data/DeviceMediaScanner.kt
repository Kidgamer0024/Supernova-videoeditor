package com.kidgamer0022.VEXORA1.vfx.pro.data

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Size
import android.webkit.MimeTypeMap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.kidgamer0022.VEXORA1.vfx.pro.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.security.MessageDigest
import java.util.Locale
import kotlin.math.abs

data class DeviceMediaItem(
    val id: String,
    val title: String,
    val uriString: String?,
    val isVideo: Boolean,
    val durationMs: Long,
    val mimeType: String,
    val sampleResId: Int? = null,
    val colorHex: Long = 0xFF14242A,
    val isDeviceFile: Boolean = true,
    val folderName: String = "Device",
    val lastModifiedMs: Long = 0L
)

data class DeviceAudioItem(
    val id: String,
    val title: String,
    val artist: String,
    val uriString: String?,
    val durationMs: Long,
    val accentColorHex: Long,
    val bpm: Int = 110,
    val isDeviceFile: Boolean = true,
    val waveformSamples: List<Float> = emptyList(),
    val folderName: String = "Audios",
    val lastModifiedMs: Long = 0L
)

object DeviceMediaScanner {
    private const val PREFS_NAME = "motioncut_device_library"
    private const val KEY_MEDIA_URIS = "persisted_media_uris"
    private const val KEY_AUDIO_URIS = "persisted_audio_uris"
    private const val KEY_MEDIA_URI_TIMESTAMPS = "persisted_media_uri_timestamps"
    private const val KEY_AUDIO_URI_TIMESTAMPS = "persisted_audio_uri_timestamps"
    private const val KEY_TREE_URIS = "persisted_tree_uris"

    fun sortMediaNewestFirst(items: List<DeviceMediaItem>): List<DeviceMediaItem> =
        items.sortedWith(
            compareByDescending<DeviceMediaItem> { it.lastModifiedMs }
                .thenBy { it.title.lowercase(Locale.US) }
        )

    fun sortAudioNewestFirst(items: List<DeviceAudioItem>): List<DeviceAudioItem> =
        items.sortedWith(
            compareByDescending<DeviceAudioItem> { it.lastModifiedMs }
                .thenBy { it.title.lowercase(Locale.US) }
        )

    private val IMAGE_EXTENSIONS = setOf("jpg", "jpeg", "png", "webp", "heic", "heif", "gif", "bmp")
    private val VIDEO_EXTENSIONS = setOf("mp4", "mov", "webm", "mkv", "m4v", "3gp", "avi")
    private val AUDIO_EXTENSIONS = setOf("mp3", "m4a", "wav", "aac", "ogg", "flac", "opus", "3gp")

    private data class SniffedMediaKind(
        val ext: String,
        val category: String,
        val isVideo: Boolean,
        val isGif: Boolean
    )

    private val sniffCache = java.util.concurrent.ConcurrentHashMap<String, SniffedMediaKind>()

    private val AUDIO_CARD_COLORS = listOf(
        0xFF0BE87A,
        0xFF00B8D9,
        0xFF10B981,
        0xFF38BDF8,
        0xFFA855F7,
        0xFFFF7043
    )

    private val preloadMutex = Mutex()
    private val _cachedMedia = MutableStateFlow<List<DeviceMediaItem>>(emptyList())
    val cachedMedia: StateFlow<List<DeviceMediaItem>> = _cachedMedia.asStateFlow()

    private val _cachedAudio = MutableStateFlow<List<DeviceAudioItem>>(emptyList())
    val cachedAudio: StateFlow<List<DeviceAudioItem>> = _cachedAudio.asStateFlow()

    private val _isMediaLibraryPreloaded = MutableStateFlow(false)
    val isMediaLibraryPreloaded: StateFlow<Boolean> = _isMediaLibraryPreloaded.asStateFlow()

    private val _preloadProgress = MutableStateFlow(0f)
    val preloadProgress: StateFlow<Float> = _preloadProgress.asStateFlow()

    private val _preloadStatus = MutableStateFlow("Preparing VEXORA Studio...")
    val preloadStatus: StateFlow<String> = _preloadStatus.asStateFlow()

    suspend fun preloadAllMediaAndAudio(
        context: Context,
        forceRefresh: Boolean = false
    ) = withContext(Dispatchers.IO) {
        val appCtx = context.applicationContext ?: context
        preloadMutex.withLock {
            if (_isMediaLibraryPreloaded.value && !forceRefresh) {
                _preloadProgress.value = 1f
                _preloadStatus.value = "Ready to launch VEXORA Studio"
                return@withLock
            }
            if (!forceRefresh) {
                _preloadProgress.value = 0.08f
                _preloadStatus.value = "Loading imported & device media..."
            }
            val media = loadDeviceAndStudioMedia(appCtx) { frac, status ->
                if (!forceRefresh) {
                    _preloadProgress.value = (0.08f + frac * 0.48f).coerceIn(0f, 0.56f)
                    _preloadStatus.value = status
                }
            }
            val audio = loadDeviceAndStudioAudio(appCtx) { frac, status ->
                if (!forceRefresh) {
                    _preloadProgress.value = (0.56f + frac * 0.40f).coerceIn(0.56f, 0.96f)
                    _preloadStatus.value = status
                }
            }
            _cachedMedia.value = media
            _cachedAudio.value = audio
            _isMediaLibraryPreloaded.value = true
            if (!forceRefresh) {
                _preloadProgress.value = 1f
                _preloadStatus.value = "Ready — ${media.size} media & ${audio.size} audio loaded"
            }
        }
    }

    suspend fun loadDeviceAndStudioMedia(
        context: Context,
        onProgress: ((Float, String) -> Unit)? = null
    ): List<DeviceMediaItem> =
        withContext(Dispatchers.IO) {
            val items = mutableListOf<DeviceMediaItem>()
            val seenUris = mutableSetOf<String>()
            val seenSignatures = mutableSetOf<String>()
            val importedSizes = mutableSetOf<Long>()
            val importedFingerprints = mutableSetOf<String>()

            fun tryAddMedia(
                item: DeviceMediaItem,
                rawNameForSig: String,
                sizeBytes: Long,
                isImportedOrExported: Boolean,
                isPersistedImport: Boolean
            ): Boolean {
                val uriStr = item.uriString ?: item.id
                val canonicalKey = canonicalUriKey(uriStr)
                if (canonicalKey in seenUris) return false

                val kind = if (item.isVideo) "video" else "image"
                val sig = signatureKey(kind, rawNameForSig, sizeBytes, isImportedOrExported)
                if (sig != null && sig in seenSignatures) return false

                var fingerprint: String? = null
                val shouldCheckFingerprint = sizeBytes > 0L && (isPersistedImport || sizeBytes in importedSizes)
                if (shouldCheckFingerprint) {
                    fingerprint = computeFastContentFingerprint(context, Uri.parse(uriStr), sizeBytes)
                    if (fingerprint != null && fingerprint in importedFingerprints) return false
                }

                seenUris.add(canonicalKey)
                if (sig != null) seenSignatures.add(sig)
                if (isPersistedImport && sizeBytes > 0L) {
                    importedSizes.add(sizeBytes)
                    if (fingerprint != null) importedFingerprints.add(fingerprint)
                }
                items.add(item)
                return true
            }

            // 1. User-picked persisted URIs (Photo Picker / SAF Files)
            onProgress?.invoke(0.10f, "Loading imported media...")
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedUris = prefs.getStringSet(KEY_MEDIA_URIS, emptySet()).orEmpty()
            val savedMediaTs = readUriTimestamps(prefs, KEY_MEDIA_URI_TIMESTAMPS)
            for (uriStr in savedUris) {
                runCatching {
                    val uri = Uri.parse(uriStr)
                    val built = buildMediaItemFromUri(context, uri)
                    if (built != null) {
                        val item = built.copy(
                            lastModifiedMs = maxOf(built.lastModifiedMs, savedMediaTs[uriStr] ?: 0L)
                        )
                        val sizeBytes = queryFileSizeBytes(context, uri)
                        val rawName = queryDisplayName(context, uri).orEmpty().ifBlank { item.title }
                        val isImported = uriStr.contains("/imported_media/")
                        tryAddMedia(
                            item = item,
                            rawNameForSig = rawName,
                            sizeBytes = sizeBytes,
                            isImportedOrExported = isImported,
                            isPersistedImport = true
                        )
                    }
                }
            }

            // 2. Persisted SAF Folders from "Files" (e.g. Photos, Videos, Pictures, Movies, DCIM)
            onProgress?.invoke(0.32f, "Scanning linked media folders...")
            val treeUris = prefs.getStringSet(KEY_TREE_URIS, emptySet()).orEmpty()
            for (treeStr in treeUris) {
                runCatching {
                    val treeUri = Uri.parse(treeStr)
                    val treeCollected = scanDocumentTreeForMedia(context, treeUri)
                    treeCollected.forEach { item ->
                        val uriStr = item.uriString ?: item.id
                        val sizeBytes = item.uriString?.let { queryFileSizeBytes(context, Uri.parse(it)) } ?: 0L
                        val isExported = item.folderName.equals("VEXORA", ignoreCase = true) ||
                            item.folderName.equals("NovaCut", ignoreCase = true) ||
                            uriStr.contains("/imported_media/") ||
                            uriStr.contains("/giphy_media/")
                        tryAddMedia(
                            item = item,
                            rawNameForSig = item.title,
                            sizeBytes = sizeBytes,
                            isImportedOrExported = isExported,
                            isPersistedImport = false
                        )
                    }
                }
            }

            // 3. App-scoped & accessible "Photos" / "Videos" / "Pictures" / "Movies" directories in Files
            onProgress?.invoke(0.52f, "Scanning photo & video directories...")
            collectMediaFromDirectories(
                context = context,
                directories = getPhotoAndVideoDirectories(context),
                seenUris = seenUris,
                seenSignatures = seenSignatures,
                importedSizes = importedSizes,
                importedFingerprints = importedFingerprints,
                outItems = items
            )

            // 4. Existing device videos via MediaStore
            onProgress?.invoke(0.72f, "Indexing device videos (${items.size} found)...")
            runCatching {
                val projectionList = mutableListOf(
                    MediaStore.Video.Media._ID,
                    MediaStore.Video.Media.DISPLAY_NAME,
                    MediaStore.Video.Media.DURATION,
                    MediaStore.Video.Media.MIME_TYPE,
                    MediaStore.Video.Media.BUCKET_DISPLAY_NAME,
                    MediaStore.Video.Media.SIZE,
                    MediaStore.Video.Media.DATE_MODIFIED,
                    MediaStore.Video.Media.DATE_ADDED
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    projectionList.add(MediaStore.Video.Media.RELATIVE_PATH)
                }
                context.contentResolver.query(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    projectionList.toTypedArray(),
                    null,
                    null,
                    "${MediaStore.Video.Media.DATE_MODIFIED} DESC, ${MediaStore.Video.Media.DATE_ADDED} DESC"
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                    val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                    val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.MIME_TYPE)
                    val bucketCol = cursor.getColumnIndex(MediaStore.Video.Media.BUCKET_DISPLAY_NAME)
                    val sizeCol = cursor.getColumnIndex(MediaStore.Video.Media.SIZE)
                    val dateModCol = cursor.getColumnIndex(MediaStore.Video.Media.DATE_MODIFIED)
                    val dateAddCol = cursor.getColumnIndex(MediaStore.Video.Media.DATE_ADDED)
                    val relCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        cursor.getColumnIndex(MediaStore.Video.Media.RELATIVE_PATH)
                    } else -1
                    var count = 0
                    while (cursor.moveToNext() && count < 150) {
                        val mediaId = cursor.getLong(idCol)
                        val title = cursor.getString(nameCol) ?: "Device Video"
                        val duration = cursor.getLong(durCol).coerceAtLeast(3000L)
                        val mime = cursor.getString(mimeCol) ?: "video/mp4"
                        val sizeBytes = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                        val dateModSec = if (dateModCol >= 0) cursor.getLong(dateModCol) else 0L
                        val dateAddSec = if (dateAddCol >= 0) cursor.getLong(dateAddCol) else 0L
                        val lastModMs = (if (dateModSec > 0L) dateModSec else dateAddSec) * 1000L
                        val relPath = if (relCol >= 0) cursor.getString(relCol).orEmpty() else ""
                        val folder = if (bucketCol >= 0) {
                            cursor.getString(bucketCol)?.takeIf { it.isNotBlank() } ?: "Videos"
                        } else "Videos"
                        val contentUri = ContentUris.withAppendedId(
                            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                            mediaId
                        ).toString()
                        val isExported = folder.equals("VEXORA", ignoreCase = true) ||
                            folder.equals("NovaCut", ignoreCase = true) ||
                            relPath.contains("VEXORA", ignoreCase = true) ||
                            relPath.contains("NovaCut", ignoreCase = true)
                        val added = tryAddMedia(
                            item = DeviceMediaItem(
                                id = "ms_vid_$mediaId",
                                title = title,
                                uriString = contentUri,
                                isVideo = true,
                                durationMs = duration,
                                mimeType = mime,
                                isDeviceFile = true,
                                folderName = folder,
                                lastModifiedMs = lastModMs
                            ),
                            rawNameForSig = title,
                            sizeBytes = sizeBytes,
                            isImportedOrExported = isExported,
                            isPersistedImport = false
                        )
                        if (added) count++
                    }
                }
            }

            // 5. Existing device images via MediaStore
            onProgress?.invoke(0.88f, "Indexing device photos (${items.size} found)...")
            runCatching {
                val projectionList = mutableListOf(
                    MediaStore.Images.Media._ID,
                    MediaStore.Images.Media.DISPLAY_NAME,
                    MediaStore.Images.Media.MIME_TYPE,
                    MediaStore.Images.Media.BUCKET_DISPLAY_NAME,
                    MediaStore.Images.Media.SIZE,
                    MediaStore.Images.Media.DATE_MODIFIED,
                    MediaStore.Images.Media.DATE_ADDED
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    projectionList.add(MediaStore.Images.Media.RELATIVE_PATH)
                }
                context.contentResolver.query(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    projectionList.toTypedArray(),
                    null,
                    null,
                    "${MediaStore.Images.Media.DATE_MODIFIED} DESC, ${MediaStore.Images.Media.DATE_ADDED} DESC"
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                    val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.MIME_TYPE)
                    val bucketCol = cursor.getColumnIndex(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)
                    val sizeCol = cursor.getColumnIndex(MediaStore.Images.Media.SIZE)
                    val dateModCol = cursor.getColumnIndex(MediaStore.Images.Media.DATE_MODIFIED)
                    val dateAddCol = cursor.getColumnIndex(MediaStore.Images.Media.DATE_ADDED)
                    val relCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        cursor.getColumnIndex(MediaStore.Images.Media.RELATIVE_PATH)
                    } else -1
                    var count = 0
                    while (cursor.moveToNext() && count < 150) {
                        val mediaId = cursor.getLong(idCol)
                        val title = cursor.getString(nameCol) ?: "Device Photo"
                        val mime = cursor.getString(mimeCol) ?: "image/jpeg"
                        val sizeBytes = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                        val dateModSec = if (dateModCol >= 0) cursor.getLong(dateModCol) else 0L
                        val dateAddSec = if (dateAddCol >= 0) cursor.getLong(dateAddCol) else 0L
                        val lastModMs = (if (dateModSec > 0L) dateModSec else dateAddSec) * 1000L
                        val relPath = if (relCol >= 0) cursor.getString(relCol).orEmpty() else ""
                        val folder = if (bucketCol >= 0) {
                            cursor.getString(bucketCol)?.takeIf { it.isNotBlank() } ?: "Photos"
                        } else "Photos"
                        val contentUri = ContentUris.withAppendedId(
                            MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                            mediaId
                        ).toString()
                        val isExported = folder.equals("VEXORA", ignoreCase = true) ||
                            folder.equals("NovaCut", ignoreCase = true) ||
                            relPath.contains("VEXORA", ignoreCase = true) ||
                            relPath.contains("NovaCut", ignoreCase = true)
                        val isGifItem = mime.equals("image/gif", ignoreCase = true) ||
                            title.endsWith(".gif", ignoreCase = true)
                        val imgDurationMs = if (isGifItem) {
                            readGifDurationMs(context, Uri.parse(contentUri))
                        } else 5000L
                        val added = tryAddMedia(
                            item = DeviceMediaItem(
                                id = "ms_img_$mediaId",
                                title = title,
                                uriString = contentUri,
                                isVideo = false,
                                durationMs = imgDurationMs,
                                mimeType = if (isGifItem) "image/gif" else mime,
                                isDeviceFile = true,
                                folderName = if (isGifItem && folder == "Photos") "GIFs" else folder,
                                lastModifiedMs = lastModMs
                            ),
                            rawNameForSig = title,
                            sizeBytes = sizeBytes,
                            isImportedOrExported = isExported,
                            isPersistedImport = false
                        )
                        if (added) count++
                    }
                }
            }

            val sortedItems = sortMediaNewestFirst(items)
            onProgress?.invoke(1f, "Loaded ${sortedItems.size} media items")
            _cachedMedia.value = sortedItems
            sortedItems
        }

    suspend fun loadDeviceAndStudioAudio(
        context: Context,
        onProgress: ((Float, String) -> Unit)? = null
    ): List<DeviceAudioItem> =
        withContext(Dispatchers.IO) {
            val items = mutableListOf<DeviceAudioItem>()
            val seenUris = mutableSetOf<String>()
            val seenSignatures = mutableSetOf<String>()
            val importedSizes = mutableSetOf<Long>()
            val importedFingerprints = mutableSetOf<String>()

            fun tryAddAudio(
                item: DeviceAudioItem,
                rawNameForSig: String,
                sizeBytes: Long,
                isImportedOrExported: Boolean,
                isPersistedImport: Boolean
            ): Boolean {
                val uriStr = item.uriString ?: item.id
                val canonicalKey = canonicalUriKey(uriStr)
                if (canonicalKey in seenUris) return false

                val sig = signatureKey("audio", rawNameForSig, sizeBytes, isImportedOrExported)
                if (sig != null && sig in seenSignatures) return false

                var fingerprint: String? = null
                val shouldCheckFingerprint = sizeBytes > 0L && (isPersistedImport || sizeBytes in importedSizes)
                if (shouldCheckFingerprint) {
                    fingerprint = computeFastContentFingerprint(context, Uri.parse(uriStr), sizeBytes)
                    if (fingerprint != null && fingerprint in importedFingerprints) return false
                }

                seenUris.add(canonicalKey)
                if (sig != null) seenSignatures.add(sig)
                if (isPersistedImport && sizeBytes > 0L) {
                    importedSizes.add(sizeBytes)
                    if (fingerprint != null) importedFingerprints.add(fingerprint)
                }
                items.add(item)
                return true
            }

            // 1. Persisted user-picked SAF audio files
            onProgress?.invoke(0.15f, "Loading imported audio...")
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val savedAudio = prefs.getStringSet(KEY_AUDIO_URIS, emptySet()).orEmpty()
            val savedAudioTs = readUriTimestamps(prefs, KEY_AUDIO_URI_TIMESTAMPS)
            for (uriStr in savedAudio) {
                runCatching {
                    val uri = Uri.parse(uriStr)
                    val builtRaw = buildAudioItemFromUri(context, uri)
                    if (builtRaw != null) {
                        val built = builtRaw.copy(
                            lastModifiedMs = maxOf(builtRaw.lastModifiedMs, savedAudioTs[uriStr] ?: 0L)
                        )
                        val sizeBytes = queryFileSizeBytes(context, uri)
                        val rawName = queryDisplayName(context, uri).orEmpty().ifBlank { built.title }
                        val isImported = uriStr.contains("/imported_media/")
                        tryAddAudio(
                            item = built,
                            rawNameForSig = rawName,
                            sizeBytes = sizeBytes,
                            isImportedOrExported = isImported,
                            isPersistedImport = true
                        )
                    }
                }
            }

            // 2. Persisted SAF Folders from "Files" (e.g. Audios, Music, Recordings)
            onProgress?.invoke(0.40f, "Scanning linked audio folders...")
            val treeUris = prefs.getStringSet(KEY_TREE_URIS, emptySet()).orEmpty()
            for (treeStr in treeUris) {
                runCatching {
                    val treeUri = Uri.parse(treeStr)
                    val treeAudio = scanDocumentTreeForAudio(context, treeUri)
                    treeAudio.forEach { item ->
                        val uriStr = item.uriString ?: item.id
                        val sizeBytes = item.uriString?.let { queryFileSizeBytes(context, Uri.parse(it)) } ?: 0L
                        val isExported = item.folderName.equals("VEXORA", ignoreCase = true) ||
                            item.folderName.equals("NovaCut", ignoreCase = true) ||
                            uriStr.contains("/imported_media/")
                        tryAddAudio(
                            item = item,
                            rawNameForSig = item.title,
                            sizeBytes = sizeBytes,
                            isImportedOrExported = isExported,
                            isPersistedImport = false
                        )
                    }
                }
            }

            // 3. App-scoped & accessible "Audios" / "Music" / "Recordings" directories in Files
            onProgress?.invoke(0.65f, "Scanning music & audio folders...")
            collectAudioFromDirectories(
                context = context,
                directories = getAudioDirectories(context),
                seenUris = seenUris,
                seenSignatures = seenSignatures,
                importedSizes = importedSizes,
                importedFingerprints = importedFingerprints,
                outItems = items
            )

            // 4. Existing device audio via MediaStore
            onProgress?.invoke(0.86f, "Indexing device audio (${items.size} found)...")
            runCatching {
                val projectionList = mutableListOf(
                    MediaStore.Audio.Media._ID,
                    MediaStore.Audio.Media.TITLE,
                    MediaStore.Audio.Media.DISPLAY_NAME,
                    MediaStore.Audio.Media.ARTIST,
                    MediaStore.Audio.Media.DURATION,
                    MediaStore.Audio.Media.SIZE,
                    MediaStore.Audio.Media.DATE_MODIFIED,
                    MediaStore.Audio.Media.DATE_ADDED
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    projectionList.add(MediaStore.Audio.Media.RELATIVE_PATH)
                }
                context.contentResolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    projectionList.toTypedArray(),
                    null,
                    null,
                    "${MediaStore.Audio.Media.DATE_MODIFIED} DESC, ${MediaStore.Audio.Media.DATE_ADDED} DESC"
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                    val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
                    val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                    val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                    val sizeCol = cursor.getColumnIndex(MediaStore.Audio.Media.SIZE)
                    val dateModCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_MODIFIED)
                    val dateAddCol = cursor.getColumnIndex(MediaStore.Audio.Media.DATE_ADDED)
                    val relCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        cursor.getColumnIndex(MediaStore.Audio.Media.RELATIVE_PATH)
                    } else -1
                    var count = 0
                    while (cursor.moveToNext() && count < 150) {
                        val audioId = cursor.getLong(idCol)
                        val displayName = cursor.getString(nameCol).orEmpty()
                        val title = cursor.getString(titleCol)?.takeIf { it.isNotBlank() }
                            ?: displayName.takeIf { it.isNotBlank() }
                            ?: "Device Audio"
                        val artist = cursor.getString(artistCol)
                            ?.takeIf { it.isNotBlank() && it != "<unknown>" }
                            ?: "Device Audio"
                        val duration = cursor.getLong(durCol).coerceAtLeast(3000L)
                        val sizeBytes = if (sizeCol >= 0) cursor.getLong(sizeCol) else 0L
                        val dateModSec = if (dateModCol >= 0) cursor.getLong(dateModCol) else 0L
                        val dateAddSec = if (dateAddCol >= 0) cursor.getLong(dateAddCol) else 0L
                        val lastModMs = (if (dateModSec > 0L) dateModSec else dateAddSec) * 1000L
                        val relPath = if (relCol >= 0) cursor.getString(relCol).orEmpty() else ""
                        val uriStr = ContentUris.withAppendedId(
                            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                            audioId
                        ).toString()
                        val isExported = relPath.contains("VEXORA", ignoreCase = true) ||
                            relPath.contains("NovaCut", ignoreCase = true)
                        val added = tryAddAudio(
                            item = DeviceAudioItem(
                                id = "ms_aud_$audioId",
                                title = title,
                                artist = artist,
                                uriString = uriStr,
                                durationMs = duration,
                                accentColorHex = AUDIO_CARD_COLORS[abs(title.hashCode()) % AUDIO_CARD_COLORS.size],
                                isDeviceFile = true,
                                waveformSamples = defaultWaveForTitle(title),
                                folderName = "Device Audio",
                                lastModifiedMs = lastModMs
                            ),
                            rawNameForSig = displayName.ifBlank { title },
                            sizeBytes = sizeBytes,
                            isImportedOrExported = isExported,
                            isPersistedImport = false
                        )
                        if (added) count++
                    }
                }
            }

            val sortedAudio = sortAudioNewestFirst(items)
            onProgress?.invoke(1f, "Loaded ${sortedAudio.size} audio tracks")
            _cachedAudio.value = sortedAudio
            sortedAudio
        }

    private fun readUriTimestamps(prefs: android.content.SharedPreferences, key: String): Map<String, Long> {
        val raw = prefs.getString(key, null) ?: return emptyMap()
        return runCatching {
            val obj = org.json.JSONObject(raw)
            val map = mutableMapOf<String, Long>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                map[k] = obj.optLong(k, 0L)
            }
            map
        }.getOrDefault(emptyMap())
    }

    private fun writeUriTimestamps(prefs: android.content.SharedPreferences, key: String, map: Map<String, Long>): String {
        val obj = org.json.JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    fun persistPickedMediaUris(context: Context, uris: List<Uri>, commitSync: Boolean = false) {
        if (uris.isEmpty()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = HashSet(prefs.getStringSet(KEY_MEDIA_URIS, emptySet()).orEmpty())
        val timestamps = readUriTimestamps(prefs, KEY_MEDIA_URI_TIMESTAMPS).toMutableMap()
        val now = System.currentTimeMillis()
        for ((idx, uri) in uris.withIndex()) {
            if (uri.scheme == "content") {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
            }
            val uriStr = uri.toString()
            existing.add(uriStr)
            timestamps[uriStr] = now + idx
        }
        val editor = prefs.edit()
            .putStringSet(KEY_MEDIA_URIS, existing)
            .putString(KEY_MEDIA_URI_TIMESTAMPS, writeUriTimestamps(prefs, KEY_MEDIA_URI_TIMESTAMPS, timestamps))
        if (commitSync) editor.commit() else editor.apply()
    }

    fun persistPickedAudioUris(context: Context, uris: List<Uri>, commitSync: Boolean = false) {
        if (uris.isEmpty()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = HashSet(prefs.getStringSet(KEY_AUDIO_URIS, emptySet()).orEmpty())
        val timestamps = readUriTimestamps(prefs, KEY_AUDIO_URI_TIMESTAMPS).toMutableMap()
        val now = System.currentTimeMillis()
        for ((idx, uri) in uris.withIndex()) {
            if (uri.scheme == "content") {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
            }
            val uriStr = uri.toString()
            existing.add(uriStr)
            timestamps[uriStr] = now + idx
        }
        val editor = prefs.edit()
            .putStringSet(KEY_AUDIO_URIS, existing)
            .putString(KEY_AUDIO_URI_TIMESTAMPS, writeUriTimestamps(prefs, KEY_AUDIO_URI_TIMESTAMPS, timestamps))
        if (commitSync) editor.commit() else editor.apply()
    }

    fun persistTreeUri(context: Context, treeUri: Uri) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val existing = HashSet(prefs.getStringSet(KEY_TREE_URIS, emptySet()).orEmpty())
        existing.add(treeUri.toString())
        prefs.edit().putStringSet(KEY_TREE_URIS, existing).apply()
    }

    /**
     * Copies a picked or SAF content:// URI into durable app-internal storage with a canonical
     * file extension so Photo Picker ephemeral grants, missing extensions, and OEM URI quirks
     * never cause first-import failures across preview, timeline, audio playback, or export.
     */
    fun materializeUriToAppStorage(
        context: Context,
        uri: Uri,
        categoryHint: String? = null
    ): Uri {
        val appCtx = context.applicationContext ?: context
        if (uri.scheme == "file") {
            val path = uri.path
            if (!path.isNullOrBlank() && File(path).let { it.exists() && it.length() > 0L }) {
                return uri
            }
            return uri
        }
        if (uri.scheme != "content") return uri

        runCatching {
            appCtx.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }

        val mime = runCatching { appCtx.contentResolver.getType(uri) }.getOrNull().orEmpty()
        val displayName = queryDisplayName(appCtx, uri)
        val rawExt = displayName
            ?.substringAfterLast('.', "")
            ?.lowercase(Locale.US)
            ?.takeIf { it.isNotBlank() && it.length <= 6 && it.all { ch -> ch.isLetterOrDigit() } }
        val mimeExt = MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(mime)
            ?.lowercase(Locale.US)
            ?.takeIf { it.isNotBlank() }

        val preliminaryCategory = when {
            categoryHint != null -> categoryHint
            mime.startsWith("video/") || rawExt in VIDEO_EXTENSIONS -> "videos"
            mime.startsWith("audio/") || rawExt in AUDIO_EXTENSIONS -> "audio"
            mime.startsWith("image/") || rawExt in IMAGE_EXTENSIONS -> "images"
            else -> "files"
        }
        val baseTitle = (displayName?.substringBeforeLast('.') ?: "media")
            .replace(Regex("[^a-zA-Z0-9._-]+"), "_")
            .trim('_', '-', '.')
            .ifBlank { "media" }
            .take(40)
        val stableHash = abs(uri.toString().hashCode())

        val initialExt = rawExt ?: mimeExt
        if (initialExt != null) {
            val fastDir = File(appCtx.filesDir, "imported_media/$preliminaryCategory").apply { mkdirs() }
            val fastFile = File(fastDir, "${stableHash}_${baseTitle}.$initialExt")
            if (fastFile.exists() && fastFile.length() > 0L) {
                return Uri.fromFile(fastFile)
            }
        }

        val stagingDir = File(appCtx.filesDir, "imported_media/_staging").apply { mkdirs() }
        val tempFile = File(stagingDir, "${stableHash}_${baseTitle}.part")
        val copied = runCatching {
            appCtx.contentResolver.openInputStream(uri)?.use { input ->
                tempFile.outputStream().use { output ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                }
            }
            tempFile.exists() && tempFile.length() > 0L
        }.getOrElse {
            tempFile.delete()
            false
        }
        if (!copied) {
            tempFile.delete()
            return uri
        }

        val sniffed = readFileHeaderKind(tempFile)
        val resolvedCategory = when {
            sniffed != null && categoryHint != "audio" && categoryHint != "models" -> sniffed.category
            else -> preliminaryCategory
        }
        val defaultExt = when (resolvedCategory) {
            "videos" -> "mp4"
            "audio" -> "m4a"
            "models" -> "obj"
            "images" -> "jpg"
            else -> "bin"
        }
        val finalExt = when {
            sniffed != null && categoryHint != "audio" && categoryHint != "models" -> {
                if (rawExt in VIDEO_EXTENSIONS && sniffed.isVideo) rawExt!!
                else if (rawExt in IMAGE_EXTENSIONS && !sniffed.isVideo && !sniffed.isGif) rawExt!!
                else sniffed.ext
            }
            else -> rawExt ?: mimeExt ?: defaultExt
        }

        val targetDir = File(appCtx.filesDir, "imported_media/$resolvedCategory").apply { mkdirs() }
        val targetFile = File(targetDir, "${stableHash}_${baseTitle}.$finalExt")
        if (targetFile.exists() && targetFile.length() > 0L) {
            tempFile.delete()
            return Uri.fromFile(targetFile)
        }

        val moved = runCatching {
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            targetFile.exists() && targetFile.length() > 0L
        }.getOrElse {
            tempFile.delete()
            false
        }

        return if (moved) {
            Uri.fromFile(targetFile)
        } else {
            uri
        }
    }

    suspend fun importPickedMediaUris(
        context: Context,
        uris: List<Uri>
    ): List<DeviceMediaItem> = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) return@withContext emptyList()
        val durableUris = uris
            .map { uri -> materializeUriToAppStorage(context, uri) }
            .distinctBy { canonicalUriKey(it.toString()) }
        persistPickedMediaUris(context, durableUris, commitSync = true)
        val built = durableUris.mapNotNull { durableUri ->
            buildMediaItemFromUri(context, durableUri)
        }
        if (_isMediaLibraryPreloaded.value && built.isNotEmpty()) {
            loadDeviceAndStudioMedia(context.applicationContext ?: context)
        }
        built
    }

    suspend fun importPickedAudioUris(
        context: Context,
        uris: List<Uri>
    ): List<DeviceAudioItem> = withContext(Dispatchers.IO) {
        if (uris.isEmpty()) return@withContext emptyList()
        val durableUris = uris
            .map { uri -> materializeUriToAppStorage(context, uri, categoryHint = "audio") }
            .distinctBy { canonicalUriKey(it.toString()) }
        persistPickedAudioUris(context, durableUris, commitSync = true)
        val built = durableUris.mapNotNull { durableUri ->
            buildAudioItemFromUri(context, durableUri)
        }
        if (_isMediaLibraryPreloaded.value && built.isNotEmpty()) {
            loadDeviceAndStudioAudio(context.applicationContext ?: context)
        }
        built
    }

    fun registerExternalFileInStudioLibrary(
        context: Context,
        file: File,
        mimeType: String,
        title: String? = null
    ): Uri {
        val localUri = Uri.fromFile(file)
        val kind = when {
            mimeType.startsWith("audio/") -> "audio"
            mimeType.startsWith("image/") -> "image"
            else -> "video"
        }
        val cleanTitle = title?.takeIf { it.isNotBlank() } ?: file.name
        val extFromFile = file.extension.lowercase(Locale.US)
        val extFromMime = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)?.lowercase(Locale.US)
        val desiredExt = extFromFile.ifBlank { extFromMime.orEmpty() }
        val exportName = if (desiredExt.isNotBlank() && !cleanTitle.lowercase(Locale.US).endsWith(".$desiredExt")) {
            "$cleanTitle.$desiredExt"
        } else {
            cleanTitle
        }
        if (kind == "audio") {
            persistPickedAudioUris(context, listOf(localUri), commitSync = true)
        } else {
            persistPickedMediaUris(context, listOf(localUri), commitSync = true)
            // Optimistically update cachedMedia so imported GIFs/stickers show up immediately
            val item = buildMediaItemFromUri(context, localUri)?.copy(title = cleanTitle)
            if (item != null) {
                val cur = _cachedMedia.value
                if (cur.none { canonicalUriKey(it.uriString.orEmpty()) == canonicalUriKey(localUri.toString()) }) {
                    _cachedMedia.value = listOf(item) + cur
                }
            }
        }
        exportUriToScopedMediaStore(
            context = context,
            sourceUri = localUri,
            displayName = exportName,
            mimeType = mimeType,
            kind = kind
        )
        return localUri
    }

    private fun exportUriToScopedMediaStore(
        context: Context,
        sourceUri: Uri,
        displayName: String,
        mimeType: String,
        kind: String
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        val appCtx = context.applicationContext ?: context
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val exportedSet = HashSet(prefs.getStringSet("exported_ms_keys", emptySet()).orEmpty())
        val dedupeKey = "${kind}_${sourceUri}"
        if (dedupeKey in exportedSet) return

        runCatching {
            val collection = when (kind) {
                "audio" -> MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                "image" -> MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
                else -> MediaStore.Video.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
            }
            val relPath = when (kind) {
                "audio" -> "${Environment.DIRECTORY_MUSIC}/VEXORA"
                "image" -> "${Environment.DIRECTORY_PICTURES}/VEXORA"
                else -> "${Environment.DIRECTORY_MOVIES}/VEXORA"
            }
            val mimeExt = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
                ?.lowercase(Locale.US)
                ?.takeIf { it.isNotBlank() }
            var safeName = displayName
                .replace(Regex("[^a-zA-Z0-9._\\- ]"), "_")
                .trim()
                .ifBlank { "vexora_${System.currentTimeMillis()}" }
            if (mimeExt != null && !safeName.lowercase(Locale.US).endsWith(".$mimeExt")) {
                safeName = "$safeName.$mimeExt"
            }
            val values = android.content.ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, safeName)
                put(MediaStore.MediaColumns.MIME_TYPE, mimeType)
                put(MediaStore.MediaColumns.RELATIVE_PATH, relPath)
                put(MediaStore.MediaColumns.IS_PENDING, 1)
            }
            val resolver = appCtx.contentResolver
            val inserted = resolver.insert(collection, values) ?: return
            openInputStreamForUri(appCtx, sourceUri)?.use { input ->
                resolver.openOutputStream(inserted)?.use { output ->
                    input.copyTo(output, bufferSize = 32 * 1024)
                }
            }
            val publish = android.content.ContentValues().apply {
                put(MediaStore.MediaColumns.IS_PENDING, 0)
            }
            resolver.update(inserted, publish, null, null)
            exportedSet.add(dedupeKey)
            prefs.edit().putStringSet("exported_ms_keys", exportedSet).apply()
        }
    }

    suspend fun resolvePlayableMediaItem(
        context: Context,
        item: DeviceMediaItem
    ): DeviceMediaItem = withContext(Dispatchers.IO) {
        val uriStr = item.uriString ?: return@withContext item
        val parsed = Uri.parse(uriStr)
        if (parsed.scheme != "content") return@withContext item
        val category = if (item.isVideo) "videos" else "images"
        val durableUri = materializeUriToAppStorage(context, parsed, categoryHint = category)
        val built = if (durableUri != parsed) buildMediaItemFromUri(context, durableUri) else null
        built?.copy(
            title = item.title.ifBlank { built.title },
            folderName = item.folderName
        ) ?: item.copy(uriString = durableUri.toString())
    }

    suspend fun resolvePlayableAudioItem(
        context: Context,
        item: DeviceAudioItem
    ): DeviceAudioItem = withContext(Dispatchers.IO) {
        val uriStr = item.uriString ?: return@withContext item
        val parsed = Uri.parse(uriStr)
        if (parsed.scheme != "content") return@withContext item
        val durableUri = materializeUriToAppStorage(context, parsed, categoryHint = "audio")
        if (durableUri != parsed) {
            val dur = readDurationMsFromUri(context, durableUri)
            item.copy(
                uriString = durableUri.toString(),
                durationMs = dur.coerceAtLeast(1000L)
            )
        } else {
            item
        }
    }

    fun isGifUri(context: Context, uriString: String): Boolean {
        val lower = uriString.lowercase(Locale.US)
        val ext = lower.substringBefore('?').substringAfterLast('.', "")
        if (ext == "gif") return true
        val mime = runCatching { context.contentResolver.getType(Uri.parse(uriString)) }.getOrNull().orEmpty()
        if (mime.equals("image/gif", ignoreCase = true)) return true
        if (ext.isBlank() || mime.isBlank() || mime == "application/octet-stream") {
            return sniffUriMediaKind(context, uriString)?.isGif == true
        }
        return false
    }

    fun isVideoUri(context: Context, uriString: String, isVideoHint: Boolean = true): Boolean {
        val lower = uriString.lowercase(Locale.US)
        val ext = lower.substringBefore('?').substringAfterLast('.', "")
        if (ext in IMAGE_EXTENSIONS) return false
        if (ext in VIDEO_EXTENSIONS) return true
        val mime = runCatching { context.contentResolver.getType(Uri.parse(uriString)) }.getOrNull().orEmpty()
        if (mime.startsWith("image/")) return false
        if (mime.startsWith("video/")) return true
        sniffUriMediaKind(context, uriString)?.let { return it.isVideo }
        return isVideoHint
    }

    internal fun openInputStreamForUri(context: Context, uri: Uri) = when (uri.scheme) {
        "file" -> uri.path?.let { path ->
            File(path).takeIf { it.exists() && it.isFile }?.inputStream()
        }
        null -> if (uri.path != null) {
            File(uri.path!!).takeIf { it.exists() && it.isFile }?.inputStream()
        } else null
        else -> runCatching { context.applicationContext.contentResolver.openInputStream(uri) }.getOrNull()
    }

    private fun sniffUriMediaKind(context: Context, uriString: String): SniffedMediaKind? {
        sniffCache[uriString]?.let { return it }
        val uri = runCatching { Uri.parse(uriString) }.getOrNull() ?: return null
        val bytes = runCatching {
            openInputStreamForUri(context, uri)?.use { stream ->
                val buf = ByteArray(32)
                var total = 0
                while (total < buf.size) {
                    val read = stream.read(buf, total, buf.size - total)
                    if (read <= 0) break
                    total += read
                }
                if (total > 0) buf.copyOf(total) else null
            }
        }.getOrNull() ?: return null
        val kind = sniffMediaHeader(bytes) ?: return null
        if (sniffCache.size > 128) sniffCache.clear()
        sniffCache[uriString] = kind
        return kind
    }

    private fun readFileHeaderKind(file: File): SniffedMediaKind? {
        return runCatching {
            val buf = ByteArray(32)
            val total = file.inputStream().use { it.read(buf) }
            if (total > 0) sniffMediaHeader(buf.copyOf(total)) else null
        }.getOrNull()
    }

    private fun sniffMediaHeader(header: ByteArray): SniffedMediaKind? {
        if (header.size >= 6 && com.kidgamer0022.VEXORA1.vfx.pro.engine.GifFrameDecoder.isGifHeader(header, header.size)) {
            return SniffedMediaKind(ext = "gif", category = "images", isVideo = false, isGif = true)
        }
        if (header.size >= 8 &&
            header[0] == 0x89.toByte() && header[1] == 0x50.toByte() &&
            header[2] == 0x4E.toByte() && header[3] == 0x47.toByte()
        ) {
            return SniffedMediaKind(ext = "png", category = "images", isVideo = false, isGif = false)
        }
        if (header.size >= 3 &&
            header[0] == 0xFF.toByte() && header[1] == 0xD8.toByte() && header[2] == 0xFF.toByte()
        ) {
            return SniffedMediaKind(ext = "jpg", category = "images", isVideo = false, isGif = false)
        }
        if (header.size >= 12 &&
            header[0] == 'R'.code.toByte() && header[1] == 'I'.code.toByte() &&
            header[2] == 'F'.code.toByte() && header[3] == 'F'.code.toByte()
        ) {
            val tag = String(header, 8, 4, Charsets.US_ASCII)
            if (tag == "WEBP") {
                return SniffedMediaKind(ext = "webp", category = "images", isVideo = false, isGif = false)
            }
            if (tag == "AVI ") {
                return SniffedMediaKind(ext = "avi", category = "videos", isVideo = true, isGif = false)
            }
        }
        if (header.size >= 12 &&
            header[4] == 'f'.code.toByte() && header[5] == 't'.code.toByte() &&
            header[6] == 'y'.code.toByte() && header[7] == 'p'.code.toByte()
        ) {
            val brand = String(header, 8, 4, Charsets.US_ASCII).lowercase(Locale.US)
            return when (brand) {
                "avif", "avis", "heic", "heix", "hevc", "hevx", "mif1", "msf1" ->
                    SniffedMediaKind(ext = if (brand.startsWith("avi")) "avif" else "heic", category = "images", isVideo = false, isGif = false)
                "qt  " ->
                    SniffedMediaKind(ext = "mov", category = "videos", isVideo = true, isGif = false)
                else ->
                    SniffedMediaKind(ext = "mp4", category = "videos", isVideo = true, isGif = false)
            }
        }
        if (header.size >= 4 &&
            header[0] == 0x1A.toByte() && header[1] == 0x45.toByte() &&
            header[2] == 0xDF.toByte() && header[3] == 0xA3.toByte()
        ) {
            return SniffedMediaKind(ext = "webm", category = "videos", isVideo = true, isGif = false)
        }
        return null
    }

    fun transparentBitmapOptions(sampleSize: Int = 1): BitmapFactory.Options {
        return BitmapFactory.Options().apply {
            inSampleSize = sampleSize.coerceAtLeast(1)
            inPreferredConfig = Bitmap.Config.ARGB_8888
            inPremultiplied = true
        }
    }

    fun applyExifOrientation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        val orientation = runCatching {
            if (uri.scheme == "file" && uri.path != null) {
                android.media.ExifInterface(uri.path!!)
            } else {
                context.contentResolver.openInputStream(uri)?.use { android.media.ExifInterface(it) }
            }?.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, android.media.ExifInterface.ORIENTATION_NORMAL)
        }.getOrNull() ?: android.media.ExifInterface.ORIENTATION_NORMAL

        val degrees = when (orientation) {
            android.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            android.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            android.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bitmap
        val matrix = android.graphics.Matrix().apply { postRotate(degrees) }
        val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        if (rotated !== bitmap) bitmap.recycle()
        return rotated
    }
    private fun decodeAndroidBitmapFromUri(context: Context, uri: Uri, sampleSize: Int): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val decoded = runCatching {
                val source = if (uri.scheme == "file" && uri.path != null) {
                    ImageDecoder.createSource(File(uri.path!!))
                } else {
                    ImageDecoder.createSource(context.contentResolver, uri)
                }
                ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    decoder.isMutableRequired = false
                    if (sampleSize > 1) {
                        val targetW = (info.size.width / sampleSize).coerceAtLeast(1)
                        val targetH = (info.size.height / sampleSize).coerceAtLeast(1)
                        decoder.setTargetSize(targetW, targetH)
                    }
                }
            }.getOrNull()
            if (decoded != null) {
                val argb = if (decoded.config != Bitmap.Config.ARGB_8888) {
                    decoded.copy(Bitmap.Config.ARGB_8888, false)?.also {
                        it.setHasAlpha(true)
                        decoded.recycle()
                    } ?: decoded
                } else {
                    decoded.also { runCatching { it.setHasAlpha(true) } }
                }
                return applyExifOrientation(context, uri, argb)
            }
        }

        val opts = transparentBitmapOptions(sampleSize)
        val decoded = if (uri.scheme == "file" && uri.path != null) {
            BitmapFactory.decodeFile(uri.path, opts)
        } else {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            }
        } ?: return null

        val argb = if (decoded.config != Bitmap.Config.ARGB_8888) {
            decoded.copy(Bitmap.Config.ARGB_8888, false)?.also {
                it.setHasAlpha(true)
                decoded.recycle()
            } ?: decoded
        } else {
            decoded.also { runCatching { it.setHasAlpha(true) } }
        }
        return applyExifOrientation(context, uri, argb)
    }

    suspend fun loadThumbnailBitmap(context: Context, uriString: String, isVideo: Boolean): ImageBitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                val uri = Uri.parse(uriString)
                val actuallyVideo = isVideoUri(context, uriString, isVideo)
                if (!actuallyVideo) {
                    // Decode images directly in ARGB_8888 so PNG/WebP transparency is preserved
                    // (MediaStore/ContentResolver.loadThumbnail composites opaque black over alpha).
                    decodeAndroidBitmapFromUri(context, uri, sampleSize = 2)?.asImageBitmap()
                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && uri.scheme == "content") {
                    context.contentResolver.loadThumbnail(uri, Size(360, 260), null).asImageBitmap()
                } else {
                    val retriever = MediaMetadataRetriever()
                    try {
                        if (uri.scheme == "file" && uri.path != null) {
                            retriever.setDataSource(uri.path)
                        } else {
                            retriever.setDataSource(context, uri)
                        }
                        retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)?.asImageBitmap()
                    } finally {
                        retriever.release()
                    }
                }
            }.getOrNull()
        }

    suspend fun loadFullBitmap(context: Context, uriString: String, isVideoHint: Boolean = false): Bitmap? =
        withContext(Dispatchers.IO) {
            runCatching {
                val uri = Uri.parse(uriString)
                val actuallyVideo = isVideoUri(context, uriString, isVideoHint)
                if (!actuallyVideo) {
                    decodeAndroidBitmapFromUri(context, uri, sampleSize = 1)?.let { bmp ->
                        val maxDim = maxOf(bmp.width, bmp.height)
                        if (maxDim > 1920) {
                            val scale = 1920f / maxDim.toFloat()
                            val scaled = Bitmap.createScaledBitmap(
                                bmp,
                                (bmp.width * scale).toInt().coerceAtLeast(1),
                                (bmp.height * scale).toInt().coerceAtLeast(1),
                                true
                            )
                            if (scaled !== bmp) bmp.recycle()
                            scaled
                        } else bmp
                    }
                } else {
                    val retriever = MediaMetadataRetriever()
                    try {
                        if (uri.scheme == "file" && uri.path != null) {
                            retriever.setDataSource(uri.path)
                        } else {
                            retriever.setDataSource(context, uri)
                        }
                        retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    } finally {
                        retriever.release()
                    }
                }
            }.getOrNull()
        }

    suspend fun loadFullImageBitmap(context: Context, uriString: String, isVideoHint: Boolean = false): ImageBitmap? {
        return loadFullBitmap(context, uriString, isVideoHint)?.asImageBitmap()
    }

    fun formatShortDuration(durationMs: Long): String {
        val totalSec = (durationMs / 1000L).coerceAtLeast(1L)
        val mins = totalSec / 60L
        val secs = totalSec % 60L
        return String.format(Locale.US, "%d:%02d", mins, secs)
    }

    @Suppress("DEPRECATION")
    internal fun getPhotoAndVideoDirectories(context: Context): List<File> {
        val roots = mutableListOf<File>()
        // App files & external files folders (photos / videos / pictures / movies / dcim)
        listOfNotNull(
            context.filesDir,
            context.cacheDir,
            context.getExternalFilesDir(null),
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            context.getExternalFilesDir(Environment.DIRECTORY_MOVIES),
            context.getExternalFilesDir(Environment.DIRECTORY_DCIM)
        ).forEach { base ->
            roots.add(base)
            listOf("photos", "Photos", "videos", "Videos", "images", "Images", "media", "Media", "giphy_media", "stickers").forEach { sub ->
                roots.add(File(base, sub))
            }
        }
        // Device public Files directories
        runCatching {
            val extRoot = Environment.getExternalStorageDirectory()
            listOf(
                "Photos", "photos", "Videos", "videos",
                Environment.DIRECTORY_PICTURES,
                Environment.DIRECTORY_MOVIES,
                Environment.DIRECTORY_DCIM,
                "Images", "images",
                Environment.DIRECTORY_DOWNLOADS
            ).forEach { name ->
                roots.add(File(extRoot, name))
            }
            roots.add(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES))
            roots.add(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MOVIES))
            roots.add(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DCIM))
        }
        return roots.distinctBy { runCatching { it.canonicalPath }.getOrDefault(it.absolutePath) }
    }

    @Suppress("DEPRECATION")
    internal fun getAudioDirectories(context: Context): List<File> {
        val roots = mutableListOf<File>()
        listOfNotNull(
            context.filesDir,
            context.cacheDir,
            context.getExternalFilesDir(null),
            context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)
        ).forEach { base ->
            roots.add(base)
            listOf("audios", "Audios", "audio", "Audio", "music", "Music", "recordings", "Recordings").forEach { sub ->
                roots.add(File(base, sub))
            }
        }
        runCatching {
            val extRoot = Environment.getExternalStorageDirectory()
            listOf(
                "Audios", "audios", "Audio", "audio",
                Environment.DIRECTORY_MUSIC,
                "Recordings", "Podcasts", "Audiobooks",
                Environment.DIRECTORY_DOWNLOADS
            ).forEach { name ->
                roots.add(File(extRoot, name))
            }
            roots.add(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_MUSIC))
        }
        return roots.distinctBy { runCatching { it.canonicalPath }.getOrDefault(it.absolutePath) }
    }

    private fun collectMediaFromDirectories(
        context: Context,
        directories: List<File>,
        seenUris: MutableSet<String>,
        seenSignatures: MutableSet<String>,
        importedSizes: Set<Long>,
        importedFingerprints: Set<String>,
        outItems: MutableList<DeviceMediaItem>
    ) {
        val allowedExt = IMAGE_EXTENSIONS + VIDEO_EXTENSIONS
        for (dir in directories) {
            val files = listFilesRecursively(dir, allowedExt, maxDepth = 3, maxFiles = 60)
            for (file in files) {
                val uri = Uri.fromFile(file)
                val uriStr = uri.toString()
                val canonicalKey = canonicalUriKey(uriStr)
                if (canonicalKey in seenUris) continue

                val ext = file.extension.lowercase(Locale.US)
                val isVid = ext in VIDEO_EXTENSIONS
                val sizeBytes = file.length()
                val isImportedOrExported = file.absolutePath.contains("/imported_media/") ||
                    file.absolutePath.contains("/giphy_media/") ||
                    file.parentFile?.name.equals("VEXORA", ignoreCase = true) ||
                    file.parentFile?.name.equals("NovaCut", ignoreCase = true)
                val sig = signatureKey(if (isVid) "video" else "image", file.name, sizeBytes, isImportedOrExported)
                if (sig != null && sig in seenSignatures) continue
                if (sizeBytes > 0L && sizeBytes in importedSizes) {
                    val fp = computeFastContentFingerprint(context, uri, sizeBytes)
                    if (fp != null && fp in importedFingerprints) continue
                }

                seenUris.add(canonicalKey)
                if (sig != null) seenSignatures.add(sig)
                val dur = when {
                    isVid -> readDurationMsFromPath(file.absolutePath)
                    ext == "gif" -> runCatching {
                        val hdr = file.readBytes()
                        com.kidgamer0022.VEXORA1.vfx.pro.engine.GifFrameDecoder.parseMetadata(hdr)?.totalDurationMs
                    }.getOrNull() ?: 5000L
                    else -> 5000L
                }
                val folderLabel = file.parentFile?.name?.takeIf { it.isNotBlank() }
                    ?: if (isVid) "Videos" else "Photos"
                val displayTitle = stripImportedDisplayPrefix(file.name, file.absolutePath.contains("/imported_media/"))
                outItems.add(
                    DeviceMediaItem(
                        id = "file_media_${canonicalKey.hashCode()}",
                        title = displayTitle,
                        uriString = uriStr,
                        isVideo = isVid,
                        durationMs = dur,
                        mimeType = if (isVid) "video/$ext" else "image/$ext",
                        isDeviceFile = true,
                        folderName = folderLabel,
                        lastModifiedMs = file.lastModified()
                    )
                )
            }
        }
    }

    private fun collectAudioFromDirectories(
        context: Context,
        directories: List<File>,
        seenUris: MutableSet<String>,
        seenSignatures: MutableSet<String>,
        importedSizes: Set<Long>,
        importedFingerprints: Set<String>,
        outItems: MutableList<DeviceAudioItem>
    ) {
        for (dir in directories) {
            val files = listFilesRecursively(dir, AUDIO_EXTENSIONS, maxDepth = 3, maxFiles = 60)
            for (file in files) {
                val uri = Uri.fromFile(file)
                val uriStr = uri.toString()
                val canonicalKey = canonicalUriKey(uriStr)
                if (canonicalKey in seenUris) continue

                val sizeBytes = file.length()
                val isImportedOrExported = file.absolutePath.contains("/imported_media/") ||
                    file.parentFile?.name.equals("VEXORA", ignoreCase = true) ||
                    file.parentFile?.name.equals("NovaCut", ignoreCase = true)
                val sig = signatureKey("audio", file.name, sizeBytes, isImportedOrExported)
                if (sig != null && sig in seenSignatures) continue
                if (sizeBytes > 0L && sizeBytes in importedSizes) {
                    val fp = computeFastContentFingerprint(context, uri, sizeBytes)
                    if (fp != null && fp in importedFingerprints) continue
                }

                seenUris.add(canonicalKey)
                if (sig != null) seenSignatures.add(sig)
                val dur = readDurationMsFromPath(file.absolutePath)
                val folderLabel = file.parentFile?.name?.takeIf { it.isNotBlank() } ?: "Audios"
                val displayTitle = stripImportedDisplayPrefix(
                    file.nameWithoutExtension,
                    file.absolutePath.contains("/imported_media/")
                )
                outItems.add(
                    DeviceAudioItem(
                        id = "file_aud_${canonicalKey.hashCode()}",
                        title = displayTitle,
                        artist = folderLabel,
                        uriString = uriStr,
                        durationMs = dur,
                        accentColorHex = AUDIO_CARD_COLORS[abs(displayTitle.hashCode()) % AUDIO_CARD_COLORS.size],
                        isDeviceFile = true,
                        waveformSamples = defaultWaveForTitle(displayTitle),
                        folderName = folderLabel,
                        lastModifiedMs = file.lastModified()
                    )
                )
            }
        }
    }

    private fun listFilesRecursively(
        root: File,
        extensions: Set<String>,
        maxDepth: Int,
        maxFiles: Int
    ): List<File> {
        if (!root.exists() || !root.isDirectory) return emptyList()
        val results = mutableListOf<File>()
        fun walk(current: File, depth: Int) {
            if (depth > maxDepth || results.size >= maxFiles) return
            val children = runCatching { current.listFiles() }.getOrNull() ?: return
            for (child in children) {
                if (results.size >= maxFiles) break
                if (child.isDirectory) {
                    if (!child.name.startsWith(".") && child.name != "_staging") {
                        walk(child, depth + 1)
                    }
                } else if (child.isFile && child.length() > 0L) {
                    if (child.extension.lowercase(Locale.US) in extensions) {
                        results.add(child)
                    }
                }
            }
        }
        walk(root, 0)
        return results
    }

    private fun scanDocumentTreeForMedia(context: Context, treeUri: Uri): List<DeviceMediaItem> {
        val results = mutableListOf<DeviceMediaItem>()
        val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: return emptyList()
        val rootFolderLabel = queryDocumentDisplayName(context, treeUri, rootDocId) ?: "Files"

        fun walkDoc(parentDocId: String, folderName: String, depth: Int) {
            if (depth > 3 || results.size >= 80) return
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED
            )
            runCatching {
                context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                    val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                    val modCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                    while (cursor.moveToNext() && results.size < 80) {
                        val docId = if (idCol >= 0) cursor.getString(idCol) else continue
                        val name = (if (nameCol >= 0) cursor.getString(nameCol) else null) ?: "Media"
                        val mime = (if (mimeCol >= 0) cursor.getString(mimeCol) else null).orEmpty()
                        val lastModMs = if (modCol >= 0) cursor.getLong(modCol) else 0L
                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                            walkDoc(docId, name, depth + 1)
                        } else {
                            val ext = name.substringAfterLast('.', "").lowercase(Locale.US)
                            val isVideo = mime.startsWith("video/") || ext in VIDEO_EXTENSIONS
                            val isImage = mime.startsWith("image/") || ext in IMAGE_EXTENSIONS
                            if (isVideo || isImage) {
                                val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                                val dur = if (isVideo) readDurationMsFromUri(context, docUri) else 5000L
                                results.add(
                                    DeviceMediaItem(
                                        id = "saf_media_${docUri.toString().hashCode()}",
                                        title = name,
                                        uriString = docUri.toString(),
                                        isVideo = isVideo,
                                        durationMs = dur,
                                        mimeType = mime.ifBlank { if (isVideo) "video/mp4" else "image/jpeg" },
                                        isDeviceFile = true,
                                        folderName = folderName,
                                        lastModifiedMs = lastModMs
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        walkDoc(rootDocId, rootFolderLabel, 0)
        return results
    }

    private fun scanDocumentTreeForAudio(context: Context, treeUri: Uri): List<DeviceAudioItem> {
        val results = mutableListOf<DeviceAudioItem>()
        val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(treeUri) }.getOrNull() ?: return emptyList()
        val rootFolderLabel = queryDocumentDisplayName(context, treeUri, rootDocId) ?: "Audios"

        fun walkDoc(parentDocId: String, folderName: String, depth: Int) {
            if (depth > 3 || results.size >= 80) return
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocId)
            val projection = arrayOf(
                DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                DocumentsContract.Document.COLUMN_MIME_TYPE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED
            )
            runCatching {
                context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                    val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                    val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                    val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                    val modCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                    while (cursor.moveToNext() && results.size < 80) {
                        val docId = if (idCol >= 0) cursor.getString(idCol) else continue
                        val name = (if (nameCol >= 0) cursor.getString(nameCol) else null) ?: "Audio"
                        val mime = (if (mimeCol >= 0) cursor.getString(mimeCol) else null).orEmpty()
                        val lastModMs = if (modCol >= 0) cursor.getLong(modCol) else 0L
                        if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                            walkDoc(docId, name, depth + 1)
                        } else {
                            val ext = name.substringAfterLast('.', "").lowercase(Locale.US)
                            if (mime.startsWith("audio/") || ext in AUDIO_EXTENSIONS) {
                                val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                                val dur = readDurationMsFromUri(context, docUri)
                                results.add(
                                    DeviceAudioItem(
                                        id = "saf_aud_${docUri.toString().hashCode()}",
                                        title = name.substringBeforeLast("."),
                                        artist = folderName,
                                        uriString = docUri.toString(),
                                        durationMs = dur,
                                        accentColorHex = AUDIO_CARD_COLORS[abs(name.hashCode()) % AUDIO_CARD_COLORS.size],
                                        isDeviceFile = true,
                                        waveformSamples = defaultWaveForTitle(name),
                                        folderName = folderName,
                                        lastModifiedMs = lastModMs
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        walkDoc(rootDocId, rootFolderLabel, 0)
        return results
    }

    private fun queryDocumentDisplayName(context: Context, treeUri: Uri, docId: String): String? {
        return runCatching {
            val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
            context.contentResolver.query(
                docUri,
                arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null,
                null,
                null
            )?.use { c ->
                if (c.moveToFirst()) c.getString(0) else null
            }
        }.getOrNull()
    }

    fun readGifDurationMs(context: Context, uri: Uri): Long {
        return runCatching {
            val bytes = openInputStreamForUri(context, uri)?.use { it.readBytes() }
            if (bytes != null && bytes.isNotEmpty()) {
                val parsed = com.kidgamer0022.VEXORA1.vfx.pro.engine.GifFrameDecoder.parseMetadata(bytes)?.totalDurationMs
                if (parsed != null && parsed > 0L) return@runCatching parsed
                @Suppress("DEPRECATION")
                val movie = android.graphics.Movie.decodeByteArray(bytes, 0, bytes.size)
                val d = movie?.duration()?.toLong() ?: 0L
                if (d > 0L) d else 5000L
            } else 5000L
        }.getOrNull() ?: 5000L
    }

    fun buildMediaItemFromUri(context: Context, uri: Uri): DeviceMediaItem? {
        val uriStr = uri.toString()
        val ext = uriStr.lowercase(Locale.US).substringBefore('?').substringAfterLast('.', "")
        val mimeFromResolver = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
        val sniffed = sniffUriMediaKind(context, uriStr)
        val mime = when {
            mimeFromResolver.isNotBlank() && mimeFromResolver != "application/octet-stream" -> mimeFromResolver
            sniffed?.isGif == true -> "image/gif"
            sniffed?.isVideo == true -> "video/${sniffed.ext}"
            sniffed != null -> "image/${sniffed.ext}"
            ext == "gif" -> "image/gif"
            ext in IMAGE_EXTENSIONS -> "image/$ext"
            ext in VIDEO_EXTENSIONS -> "video/$ext"
            else -> "video/mp4"
        }
        val isVideo = isVideoUri(context, uriStr, mime.startsWith("video/"))
        val isGif = !isVideo && isGifUri(context, uriStr)
        val rawName = queryDisplayName(context, uri)
        val cleanName = rawName?.let { stripImportedDisplayPrefix(it, uriStr.contains("/imported_media/")) }
        val name = cleanName?.takeIf { it.isNotBlank() }
            ?: (if (isVideo) "Device Video" else if (isGif) "GIF Animation" else "Device Image")
        val duration = if (isVideo) {
            readDurationMsFromUri(context, uri)
        } else if (isGif) {
            readGifDurationMs(context, uri)
        } else {
            5000L
        }
        return DeviceMediaItem(
            id = "picked_${uriStr.hashCode()}",
            title = name,
            uriString = uriStr,
            isVideo = isVideo,
            durationMs = duration,
            mimeType = if (isGif) "image/gif" else mime,
            colorHex = if (isVideo) 0xFF14242A else 0x00000000L,
            isDeviceFile = true,
            folderName = if (isVideo) "Videos" else if (isGif) "GIFs" else "Photos",
            lastModifiedMs = queryUriLastModifiedMs(context, uri)
        )
    }

    fun buildAudioItemFromUri(context: Context, uri: Uri): DeviceAudioItem? {
        val uriStr = uri.toString()
        val rawName = queryDisplayName(context, uri) ?: "Device Audio"
        val cleanName = stripImportedDisplayPrefix(rawName, uriStr.contains("/imported_media/"))
        val duration = readDurationMsFromUri(context, uri)
        val title = cleanName.substringBeforeLast(".").ifBlank { cleanName }
        return DeviceAudioItem(
            id = "picked_aud_${uriStr.hashCode()}",
            title = title,
            artist = "Device Audio File",
            uriString = uriStr,
            durationMs = duration,
            accentColorHex = AUDIO_CARD_COLORS[abs(title.hashCode()) % AUDIO_CARD_COLORS.size],
            isDeviceFile = true,
            waveformSamples = defaultWaveForTitle(title),
            folderName = "Audios",
            lastModifiedMs = queryUriLastModifiedMs(context, uri)
        )
    }

    private fun queryUriLastModifiedMs(context: Context, uri: Uri): Long {
        if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
            val file = File(uri.path!!)
            if (file.exists()) return file.lastModified()
        }
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_LAST_MODIFIED,
                    MediaStore.MediaColumns.DATE_MODIFIED
                ),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val docCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                    if (docCol >= 0 && !cursor.isNull(docCol)) {
                        val v = cursor.getLong(docCol)
                        if (v > 0L) return v
                    }
                    val modCol = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_MODIFIED)
                    if (modCol >= 0 && !cursor.isNull(modCol)) {
                        val v = cursor.getLong(modCol)
                        if (v > 0L) return if (v < 100_000_000_000L) v * 1000L else v
                    }
                }
            }
        }
        return 0L
    }

    private val IMPORTED_HASH_PREFIX_REGEX = Regex("^\\d{4,}_(.+)$")

    private fun canonicalUriKey(uriStr: String): String {
        val uri = runCatching { Uri.parse(uriStr) }.getOrNull() ?: return uriStr
        if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
            val canonical = runCatching { File(uri.path!!).canonicalPath }.getOrDefault(uri.path!!)
            return "file://$canonical"
        }
        return uriStr
    }

    private fun stripImportedDisplayPrefix(name: String, isImportedPath: Boolean): String {
        if (!isImportedPath) return name
        return IMPORTED_HASH_PREFIX_REGEX.matchEntire(name)?.groupValues?.getOrNull(1)?.takeIf { it.isNotBlank() } ?: name
    }

    private fun signatureKey(
        kind: String,
        rawName: String,
        sizeBytes: Long,
        isImportedOrExported: Boolean
    ): String? {
        if (sizeBytes <= 0L) return null
        val fileName = rawName.substringAfterLast('/').substringAfterLast('\\')
        val withoutExt = fileName.substringBeforeLast('.')
        val stripped = if (isImportedOrExported) {
            IMPORTED_HASH_PREFIX_REGEX.matchEntire(withoutExt)?.groupValues?.getOrNull(1) ?: withoutExt
        } else {
            withoutExt
        }
        val normalized = stripped
            .lowercase(Locale.US)
            .replace(Regex("[^a-z0-9._-]+"), "_")
            .trim('_', '-', '.')
            .take(40)
        if (normalized.isBlank()) return null
        return "$kind|$normalized|$sizeBytes"
    }

    private fun queryFileSizeBytes(context: Context, uri: Uri): Long {
        if (uri.scheme == "file") {
            return uri.path?.let { runCatching { File(it).length() }.getOrDefault(0L) } ?: 0L
        }
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else 0L
                } ?: 0L
        }.getOrDefault(0L)
    }

    private fun computeFastContentFingerprint(context: Context, uri: Uri, sizeBytes: Long): String? {
        if (sizeBytes <= 0L) return null
        val sampleSize = 64 * 1024
        return runCatching {
            val digest = MessageDigest.getInstance("SHA-256")
            var sz = sizeBytes
            for (i in 0 until 8) {
                digest.update((sz and 0xFFL).toByte())
                sz = sz ushr 8
            }

            fun hashFromChannel(channel: java.nio.channels.FileChannel): Boolean {
                val readBuf = java.nio.ByteBuffer.allocate(sampleSize)
                if (sizeBytes <= sampleSize * 2L) {
                    channel.position(0L)
                    while (true) {
                        readBuf.clear()
                        val read = channel.read(readBuf)
                        if (read <= 0) break
                        digest.update(readBuf.array(), 0, read)
                    }
                } else {
                    channel.position(0L)
                    var headRemaining = sampleSize
                    while (headRemaining > 0) {
                        readBuf.clear()
                        readBuf.limit(headRemaining)
                        val read = channel.read(readBuf)
                        if (read <= 0) break
                        digest.update(readBuf.array(), 0, read)
                        headRemaining -= read
                    }
                    val tailStart = (sizeBytes - sampleSize).coerceAtLeast(0L)
                    channel.position(tailStart)
                    var tailRemaining = sampleSize
                    while (tailRemaining > 0) {
                        readBuf.clear()
                        readBuf.limit(tailRemaining)
                        val read = channel.read(readBuf)
                        if (read <= 0) break
                        digest.update(readBuf.array(), 0, read)
                        tailRemaining -= read
                    }
                }
                return true
            }

            val hashed = if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
                val file = File(uri.path!!)
                if (!file.exists() || !file.isFile) return@runCatching null
                FileInputStream(file).use { fis -> hashFromChannel(fis.channel) }
            } else {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { pfd ->
                    FileInputStream(pfd.fileDescriptor).use { fis -> hashFromChannel(fis.channel) }
                } ?: false
            }
            if (!hashed) return@runCatching null
            digest.digest().joinToString("") { "%02x".format(it) }
        }.getOrNull()
    }

    private fun queryDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) cursor.getString(0) else null
                }
        }.getOrNull() ?: uri.lastPathSegment
    }

    private fun readDurationMsFromUri(context: Context, uri: Uri): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            if (uri.scheme == "file" && !uri.path.isNullOrBlank()) {
                retriever.setDataSource(uri.path)
            } else {
                retriever.setDataSource(context, uri)
            }
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?.coerceIn(1000L, 600_000L)
                ?: 6000L
        } catch (_: Exception) {
            6000L
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun readDurationMsFromPath(path: String): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(path)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?.coerceIn(1000L, 600_000L)
                ?: 5000L
        } catch (_: Exception) {
            5000L
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun defaultWaveForTitle(seed: String): List<Float> {
        val base = abs(seed.hashCode())
        return List(20) { idx ->
            val v = ((base + idx * 37) % 85) / 100f + 0.15f
            v.coerceIn(0.15f, 1.0f)
        }
    }
}
