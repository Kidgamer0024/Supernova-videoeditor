package com.kidgamer0022.VEXORA1.vfx.pro.data.remote

import android.annotation.SuppressLint
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.text.Html
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import com.kidgamer0022.VEXORA1.vfx.pro.data.DeviceMediaScanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume
import kotlin.math.abs

data class NewgroundsTrack(
    val id: String,
    val title: String,
    val artist: String,
    val genre: String,
    val durationSec: Int,
    val listensLabel: String,
    val listenUrl: String,
    val audioUrl: String? = null,
    val accentColorHex: Long = 0xFFFFB020L
)

data class NewgroundsDownloadResult(
    val track: NewgroundsTrack,
    val file: File,
    val uriString: String,
    val durationMs: Long
)

private data class ResolvedNewgroundsStream(
    val track: NewgroundsTrack,
    val streamUrl: String,
    val referer: String,
    val cookies: String? = null,
    val userAgent: String? = null
)

class NewgroundsAudioClient(
    private val httpClient: OkHttpClient = defaultClient()
) {
    fun extractSongId(rawInput: String): String? {
        val trimmed = rawInput.trim()
        if (trimmed.isEmpty()) return null
        if (PURE_DIGITS_REGEX.matches(trimmed)) {
            return trimmed.takeIf { it.toLongOrNull()?.let { n -> n > 0L } == true }
        }
        val urlMatch = NG_URL_ID_REGEX.find(trimmed)
        if (urlMatch != null) {
            return urlMatch.groupValues[1].takeIf { it.toLongOrNull()?.let { n -> n > 0L } == true }
        }
        val fallbackDigits = FALLBACK_ID_REGEX.find(trimmed)?.groupValues?.getOrNull(1)
        return fallbackDigits?.takeIf { it.toLongOrNull()?.let { n -> n > 0L } == true }
    }

    suspend fun downloadTrackBySongId(
        context: Context,
        rawSongId: String,
        onProgress: (Float) -> Unit = {}
    ): Result<NewgroundsDownloadResult> = withContext(Dispatchers.IO) {
        runCatching {
            val songId = extractSongId(rawSongId)
                ?: throw IllegalArgumentException("Enter a valid numeric Newgrounds Song ID (e.g. 803223).")

            onProgress(0.08f)
            val resolved = resolveBySongId(context.applicationContext, songId).getOrThrow()
            onProgress(0.28f)

            val savedFile = downloadStreamToFile(
                context = context.applicationContext,
                songId = songId,
                track = resolved.track,
                primaryStreamUrl = resolved.streamUrl,
                referer = resolved.referer,
                cookies = resolved.cookies,
                preferredUserAgent = resolved.userAgent
            ) { dlProg ->
                onProgress(0.28f + dlProg * 0.68f)
            }

            val measuredDurationMs = measureAudioDurationMs(savedFile)
                ?: (resolved.track.durationSec.coerceAtLeast(15) * 1000L)
            val finalDurationSec = ((measuredDurationMs + 500L) / 1000L).toInt().coerceIn(5, 3600)
            val finalTrack = resolved.track.copy(
                durationSec = finalDurationSec,
                audioUrl = resolved.streamUrl
            )

            val ext = savedFile.extension.lowercase(Locale.US)
            val mime = mimeForExtension(ext)
            val displayTitle = if (finalTrack.artist.isNotBlank() && finalTrack.artist != "Newgrounds Creator") {
                "${finalTrack.title} - ${finalTrack.artist}"
            } else {
                finalTrack.title
            }
            val registeredUri = DeviceMediaScanner.registerExternalFileInStudioLibrary(
                context = context.applicationContext,
                file = savedFile,
                mimeType = mime,
                title = displayTitle
            )
            onProgress(1f)

            NewgroundsDownloadResult(
                track = finalTrack,
                file = savedFile,
                uriString = registeredUri.toString(),
                durationMs = measuredDurationMs
            )
        }
    }

    suspend fun browseOrSearch(query: String): Result<List<NewgroundsTrack>> = withContext(Dispatchers.IO) {
        runCatching {
            val maybeId = extractSongId(query)
            if (maybeId != null && query.trim() == maybeId) {
                val gdTrack = fetchViaBoomlingsApi(maybeId)?.track
                if (gdTrack != null) return@runCatching listOf(gdTrack)
            }

            val cleanQuery = query.trim()
            val urlsToTry = if (cleanQuery.isEmpty()) {
                listOf(
                    "https://www.newgrounds.com/audio/browse",
                    "https://www.newgrounds.com/audio"
                )
            } else {
                val encoded = URLEncoder.encode(cleanQuery, "UTF-8")
                listOf(
                    "https://www.newgrounds.com/search/conduct/audio?terms=$encoded",
                    "https://www.newgrounds.com/audio/browse?terms=$encoded"
                )
            }

            var lastError: Throwable? = null
            for (url in urlsToTry) {
                val htmlAttempt = runCatching { fetchText(url) }
                val html = htmlAttempt.getOrNull()
                if (html != null) {
                    val parsed = parseTracksFromHtml(html)
                    if (parsed.isNotEmpty()) {
                        return@runCatching parsed
                    }
                } else {
                    lastError = htmlAttempt.exceptionOrNull()
                }
            }
            if (lastError != null) throw lastError
            emptyList()
        }
    }

    suspend fun resolveAudioStreamUrl(
        listenUrl: String,
        context: Context? = null
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val songId = extractSongId(listenUrl)
            if (songId != null && context != null) {
                val resolved = resolveBySongId(context.applicationContext, songId).getOrNull()
                if (resolved != null) return@runCatching resolved.streamUrl
            }
            if (songId != null) {
                fetchViaBoomlingsApi(songId)?.streamUrl?.let { return@runCatching it }
            }
            val normalizedUrl = if (listenUrl.startsWith("http")) {
                listenUrl
            } else {
                "https://www.newgrounds.com/${listenUrl.trimStart('/')}"
            }
            val html = fetchText(normalizedUrl)
            extractAudioUrlFromListenHtml(html)
                ?: throw IllegalStateException("Could not find downloadable audio stream on Newgrounds page.")
        }
    }

    suspend fun downloadTrack(
        context: Context,
        track: NewgroundsTrack,
        onProgress: (Float) -> Unit = {}
    ): Result<Pair<File, String>> = withContext(Dispatchers.IO) {
        runCatching {
            onProgress(0.05f)
            val resolved = if (track.audioUrl?.startsWith("http") == true) {
                ResolvedNewgroundsStream(
                    track = track,
                    streamUrl = track.audioUrl,
                    referer = track.listenUrl
                )
            } else {
                resolveBySongId(context.applicationContext, track.id).getOrThrow()
            }

            val outFile = downloadStreamToFile(
                context = context.applicationContext,
                songId = track.id,
                track = track,
                primaryStreamUrl = resolved.streamUrl,
                referer = resolved.referer,
                cookies = resolved.cookies,
                preferredUserAgent = resolved.userAgent
            ) { prog ->
                onProgress((0.1f + prog * 0.86f).coerceIn(0.1f, 0.96f))
            }

            val ext = outFile.extension.lowercase(Locale.US)
            val mime = mimeForExtension(ext)
            DeviceMediaScanner.registerExternalFileInStudioLibrary(
                context = context.applicationContext,
                file = outFile,
                mimeType = mime,
                title = "${track.title} - ${track.artist}"
            )
            onProgress(1f)
            outFile to Uri.fromFile(outFile).toString()
        }
    }

    private suspend fun resolveBySongId(
        context: Context,
        songId: String
    ): Result<ResolvedNewgroundsStream> = withContext(Dispatchers.IO) {
        runCatching {
            val listenUrl = "https://www.newgrounds.com/audio/listen/$songId"

            // Tier 1: Geometry Dash / Newgrounds Song Info API (avoids Cloudflare 403 on HTML pages)
            val boomlings = runCatching { fetchViaBoomlingsApi(songId) }.getOrNull()
            if (boomlings != null) {
                return@runCatching boomlings
            }

            // Tier 2a: Direct /audio/download/{id} redirect check via OkHttp
            val directRedirectUrl = runCatching { resolveDownloadEndpointRedirect(songId) }.getOrNull()
            if (!directRedirectUrl.isNullOrBlank()) {
                val track = NewgroundsTrack(
                    id = songId,
                    title = "Newgrounds #$songId",
                    artist = "Newgrounds Creator",
                    genre = "Audio Portal",
                    durationSec = 120,
                    listensLabel = "Newgrounds #$songId",
                    listenUrl = listenUrl,
                    audioUrl = directRedirectUrl,
                    accentColorHex = CARD_ACCENTS[abs(songId.hashCode()) % CARD_ACCENTS.size]
                )
                return@runCatching ResolvedNewgroundsStream(
                    track = track,
                    streamUrl = directRedirectUrl,
                    referer = listenUrl
                )
            }

            // Tier 2b: Direct listen HTML via OkHttp with browser headers
            val directHtmlResult = runCatching { fetchText(listenUrl) }
            val html = directHtmlResult.getOrNull()
            if (!html.isNullOrBlank()) {
                val extractedUrl = extractAudioUrlFromListenHtml(html)
                if (!extractedUrl.isNullOrBlank()) {
                    val track = buildTrackFromListenHtml(songId, listenUrl, html, extractedUrl)
                    return@runCatching ResolvedNewgroundsStream(
                        track = track,
                        streamUrl = extractedUrl,
                        referer = listenUrl
                    )
                }
            }

            // Tier 3: Real Chromium WebView resolver (passes TLS fingerprint & Cloudflare JS checks)
            val webResolved = resolveViaWebView(context, songId)
            if (webResolved != null) {
                return@runCatching webResolved
            }

            val rootErr = directHtmlResult.exceptionOrNull()
            throw IllegalStateException(
                rootErr?.message?.takeIf { !it.contains("403") }
                    ?: "Could not download Song #$songId from Newgrounds. Verify the Song ID exists and is public."
            )
        }
    }

    private fun fetchViaBoomlingsApi(songId: String): ResolvedNewgroundsStream? {
        val body = FormBody.Builder()
            .add("songID", songId)
            .add("secret", "Wmfd2893gb7")
            .build()
        val req = Request.Builder()
            .url("https://www.boomlings.com/database/getGJSongInfo.php")
            .header("User-Agent", "")
            .header("Content-Type", "application/x-www-form-urlencoded")
            .post(body)
            .build()

        httpClient.newCall(req).execute().use { response ->
            if (!response.isSuccessful) return null
            val raw = response.body?.string()?.trim().orEmpty()
            if (raw.isEmpty() || raw.startsWith("-")) return null

            val parts = raw.split("~|~")
            if (parts.size < 4) return null
            val fields = mutableMapOf<String, String>()
            var idx = 0
            while (idx + 1 < parts.size) {
                fields[parts[idx]] = parts[idx + 1]
                idx += 2
            }

            val encodedUrl = fields["10"]?.trim().orEmpty()
            if (encodedUrl.isBlank()) return null
            val decodedUrl = runCatching { URLDecoder.decode(encodedUrl, "UTF-8") }
                .getOrDefault(encodedUrl)
                .trim()
            if (!decodedUrl.startsWith("http", ignoreCase = true)) return null

            val title = fields["2"]?.trim()?.takeIf { it.isNotBlank() } ?: "Newgrounds #$songId"
            val artist = fields["4"]?.trim()?.takeIf { it.isNotBlank() } ?: "Newgrounds Creator"
            val listenUrl = "https://www.newgrounds.com/audio/listen/$songId"
            val track = NewgroundsTrack(
                id = songId,
                title = title.take(96),
                artist = artist.take(64),
                genre = "Audio Portal",
                durationSec = 120,
                listensLabel = "Newgrounds #$songId",
                listenUrl = listenUrl,
                audioUrl = decodedUrl,
                accentColorHex = CARD_ACCENTS[abs(songId.hashCode()) % CARD_ACCENTS.size]
            )
            return ResolvedNewgroundsStream(
                track = track,
                streamUrl = decodedUrl,
                referer = listenUrl
            )
        }
    }

    private fun resolveDownloadEndpointRedirect(songId: String): String? {
        val noRedirectClient = httpClient.newBuilder()
            .followRedirects(false)
            .followSslRedirects(false)
            .build()
        val listenUrl = "https://www.newgrounds.com/audio/listen/$songId"
        val req = Request.Builder()
            .url("https://www.newgrounds.com/audio/download/$songId")
            .header("User-Agent", USER_AGENT)
            .header("Referer", listenUrl)
            .header("Accept", "*/*")
            .header("Accept-Language", "en-US,en;q=0.9")
            .get()
            .build()

        noRedirectClient.newCall(req).execute().use { response ->
            val location = response.header("Location")?.trim()
            if (!location.isNullOrBlank() &&
                (location.contains("ngfiles.com", ignoreCase = true) ||
                    location.contains(".mp3", ignoreCase = true) ||
                    location.contains(".m4a", ignoreCase = true) ||
                    location.contains(".ogg", ignoreCase = true) ||
                    location.contains(".wav", ignoreCase = true))
            ) {
                return location
            }
            val contentType = response.header("Content-Type").orEmpty().lowercase(Locale.US)
            if (response.isSuccessful && contentType.startsWith("audio/")) {
                return response.request.url.toString()
            }
        }
        return null
    }

    @SuppressLint("SetJavaScriptEnabled")
    private suspend fun resolveViaWebView(
        context: Context,
        songId: String
    ): ResolvedNewgroundsStream? {
        val listenUrl = "https://www.newgrounds.com/audio/listen/$songId"
        return withTimeoutOrNull(15_000L) {
            withContext(Dispatchers.Main) {
                suspendCancellableCoroutine { cont ->
                    val finished = AtomicBoolean(false)
                    var webViewRef: WebView? = null

                    fun finishWith(result: ResolvedNewgroundsStream?) {
                        if (!finished.compareAndSet(false, true)) return
                        val view = webViewRef
                        webViewRef = null
                        runCatching {
                            view?.stopLoading()
                            view?.destroy()
                        }
                        if (cont.isActive) cont.resume(result)
                    }

                    try {
                        val wv = WebView(context.applicationContext)
                        webViewRef = wv
                        wv.settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            loadsImagesAutomatically = false
                            mediaPlaybackRequiresUserGesture = true
                        }
                        val cookieManager = CookieManager.getInstance()
                        cookieManager.setAcceptCookie(true)
                        cookieManager.setAcceptThirdPartyCookies(wv, true)
                        val webUa = runCatching { wv.settings.userAgentString }.getOrNull() ?: USER_AGENT

                        fun makeResolved(
                            audioUrl: String,
                            title: String?,
                            artist: String?
                        ): ResolvedNewgroundsStream {
                            val cleanTitle = title?.trim()
                                ?.removeSuffix(" - Newgrounds.com")
                                ?.removeSuffix(" | Newgrounds")
                                ?.takeIf { it.isNotBlank() && !it.contains("Just a moment", ignoreCase = true) }
                                ?: "Newgrounds #$songId"
                            val cleanArtist = artist?.trim()?.takeIf { it.isNotBlank() } ?: "Newgrounds Creator"
                            val cookies = runCatching {
                                listOfNotNull(
                                    cookieManager.getCookie("https://www.newgrounds.com"),
                                    cookieManager.getCookie(audioUrl)
                                ).filter { it.isNotBlank() }.joinToString("; ").takeIf { it.isNotBlank() }
                            }.getOrNull()
                            return ResolvedNewgroundsStream(
                                track = NewgroundsTrack(
                                    id = songId,
                                    title = cleanTitle.take(96),
                                    artist = cleanArtist.take(64),
                                    genre = "Audio Portal",
                                    durationSec = 120,
                                    listensLabel = "Newgrounds #$songId",
                                    listenUrl = listenUrl,
                                    audioUrl = audioUrl,
                                    accentColorHex = CARD_ACCENTS[abs(songId.hashCode()) % CARD_ACCENTS.size]
                                ),
                                streamUrl = audioUrl,
                                referer = listenUrl,
                                cookies = cookies,
                                userAgent = webUa
                            )
                        }

                        wv.webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): WebResourceResponse? {
                                val reqUrl = request?.url?.toString().orEmpty()
                                if (NG_AUDIO_URL_REGEX.containsMatchIn(reqUrl)) {
                                    wv.post {
                                        finishWith(makeResolved(reqUrl, view?.title, null))
                                    }
                                }
                                return super.shouldInterceptRequest(view, request)
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                if (finished.get()) return
                                val pollJob = kotlinx.coroutines.CoroutineScope(Dispatchers.Main).launch {
                                    repeat(12) { attempt ->
                                        if (finished.get()) return@launch
                                        val js = """
                                            (function() {
                                                var html = document.documentElement ? document.documentElement.innerHTML : '';
                                                var unescaped = html.replace(/\\\//g, '/');
                                                var m = unescaped.match(/https?:\/\/audio\.ngfiles\.com\/[^"'\s<>\\]+?\.(?:mp3|m4a|wav|ogg|aac)(?:\?[^"'\s<>\\]*)?/i);
                                                var audioSrc = m ? m[0] : '';
                                                if (!audioSrc) {
                                                    var el = document.querySelector('audio, audio source');
                                                    if (el && el.src) audioSrc = el.src;
                                                }
                                                if (!audioSrc && window.performance && performance.getEntriesByType) {
                                                    var res = performance.getEntriesByType('resource');
                                                    for (var i = 0; i < res.length; i++) {
                                                        if (res[i].name && /audio\.ngfiles\.com\/.*\.(?:mp3|m4a|wav|ogg|aac)/i.test(res[i].name)) {
                                                            audioSrc = res[i].name;
                                                            break;
                                                        }
                                                    }
                                                }
                                                var ogTitle = '';
                                                var meta = document.querySelector('meta[property="og:title"]');
                                                if (meta) ogTitle = meta.getAttribute('content') || '';
                                                var title = ogTitle || document.title || '';
                                                var artistEl = document.querySelector('.item-user a, [data-author], .authorlinks a');
                                                var artist = artistEl ? (artistEl.getAttribute('data-author') || artistEl.textContent || '').trim() : '';
                                                return JSON.stringify({ audioUrl: audioSrc, title: title, artist: artist });
                                            })();
                                        """.trimIndent()

                                        var parsedJson: JSONObject? = null
                                        suspendCancellableCoroutine<Unit> { jsCont ->
                                            wv.evaluateJavascript(js) { rawJson ->
                                                if (!rawJson.isNullOrBlank() && rawJson != "null") {
                                                    runCatching {
                                                        val unquoted = JSONObject("{\"v\":$rawJson}").optString("v")
                                                        if (unquoted.isNotBlank()) {
                                                            parsedJson = JSONObject(unquoted)
                                                        }
                                                    }
                                                }
                                                if (jsCont.isActive) jsCont.resume(Unit)
                                            }
                                        }

                                        val foundUrl = parsedJson?.optString("audioUrl")?.trim().orEmpty()
                                        if (foundUrl.startsWith("http")) {
                                            finishWith(
                                                makeResolved(
                                                    audioUrl = foundUrl,
                                                    title = parsedJson?.optString("title"),
                                                    artist = parsedJson?.optString("artist")
                                                )
                                            )
                                            return@launch
                                        }
                                        if (attempt < 11) delay(700L)
                                    }
                                    finishWith(null)
                                }
                                cont.invokeOnCancellation { pollJob.cancel() }
                            }
                        }

                        cont.invokeOnCancellation { finishWith(null) }
                        wv.loadUrl(listenUrl)
                    } catch (_: Throwable) {
                        finishWith(null)
                    }
                }
            }
        }
    }

    private fun downloadStreamToFile(
        context: Context,
        songId: String,
        track: NewgroundsTrack,
        primaryStreamUrl: String,
        referer: String,
        cookies: String?,
        preferredUserAgent: String?,
        onProgress: (Float) -> Unit
    ): File {
        val dir = File(context.applicationContext.filesDir, "newgrounds_audio").apply { mkdirs() }
        val ext = primaryStreamUrl.substringBefore('?').substringAfterLast('.', "mp3")
            .lowercase(Locale.US)
            .takeIf { it in setOf("mp3", "m4a", "wav", "ogg", "aac") }
            ?: "mp3"
        val safeName = track.title
            .replace(Regex("[^a-zA-Z0-9._\\- ]"), "_")
            .trim()
            .ifBlank { "ng_$songId" }
            .take(48)
        val outFile = File(dir, "ng_${songId}_${safeName.replace(' ', '_')}.$ext")
        val tmpFile = File(dir, "${outFile.name}.tmp")

        val candidateRequests = buildList {
            // Attempt 1: Preferred UA + listen Referer + cookies
            add(
                Request.Builder()
                    .url(primaryStreamUrl)
                    .header("User-Agent", preferredUserAgent ?: USER_AGENT)
                    .header("Referer", referer)
                    .apply { if (!cookies.isNullOrBlank()) header("Cookie", cookies) }
                    .get()
                    .build()
            )
            // Attempt 2: Root Newgrounds referer + empty UA (works for ngfiles CDN hotlink filters)
            add(
                Request.Builder()
                    .url(primaryStreamUrl)
                    .header("User-Agent", "")
                    .header("Referer", "https://www.newgrounds.com/")
                    .get()
                    .build()
            )
            // Attempt 3: Direct download URL fallback
            val dlUrl = "https://www.newgrounds.com/audio/download/$songId"
            if (dlUrl != primaryStreamUrl) {
                add(
                    Request.Builder()
                        .url(dlUrl)
                        .header("User-Agent", preferredUserAgent ?: USER_AGENT)
                        .header("Referer", referer)
                        .apply { if (!cookies.isNullOrBlank()) header("Cookie", cookies) }
                        .get()
                        .build()
                )
            }
        }

        var lastCode = 0
        var lastError: Throwable? = null
        for (req in candidateRequests) {
            try {
                httpClient.newCall(req).execute().use { response ->
                    lastCode = response.code
                    if (!response.isSuccessful) {
                        return@use
                    }
                    val contentType = response.header("Content-Type").orEmpty().lowercase(Locale.US)
                    if (contentType.contains("text/html")) {
                        return@use
                    }
                    val body = response.body ?: return@use
                    val total = body.contentLength()
                    body.byteStream().use { input ->
                        FileOutputStream(tmpFile).use { fos ->
                            val buf = ByteArray(16 * 1024)
                            var copied = 0L
                            var checkedHeader = false
                            while (true) {
                                val read = input.read(buf)
                                if (read <= 0) break
                                if (!checkedHeader) {
                                    checkedHeader = true
                                    val headStr = String(buf, 0, read.coerceAtMost(64), Charsets.UTF_8)
                                        .trimStart()
                                        .lowercase(Locale.US)
                                    if (headStr.startsWith("<!doctype") || headStr.startsWith("<html")) {
                                        throw IllegalStateException("Newgrounds returned an HTML page instead of audio.")
                                    }
                                }
                                fos.write(buf, 0, read)
                                copied += read
                                if (total > 0L) {
                                    onProgress((copied.toFloat() / total.toFloat()).coerceIn(0.05f, 0.98f))
                                } else {
                                    onProgress(0.65f)
                                }
                            }
                            fos.flush()
                        }
                    }

                    if (tmpFile.exists() && tmpFile.length() >= 512L) {
                        if (outFile.exists()) outFile.delete()
                        if (!tmpFile.renameTo(outFile)) {
                            tmpFile.copyTo(outFile, overwrite = true)
                            tmpFile.delete()
                        }
                        onProgress(1f)
                        return outFile
                    }
                }
            } catch (t: Throwable) {
                lastError = t
                runCatching { tmpFile.delete() }
            }
        }

        runCatching { tmpFile.delete() }
        if (lastCode > 0) {
            throw IllegalStateException("Newgrounds audio download failed (HTTP $lastCode).")
        }
        throw IllegalStateException(lastError?.message ?: "Newgrounds audio download failed.")
    }

    private fun buildTrackFromListenHtml(
        songId: String,
        listenUrl: String,
        html: String,
        extractedAudioUrl: String
    ): NewgroundsTrack {
        val rawTitle = OG_TITLE_REGEX.find(html)?.groupValues?.getOrNull(1)
            ?: HTML_TITLE_REGEX.find(html)?.groupValues?.getOrNull(1)
            ?: "Newgrounds #$songId"
        val cleanTitle = stripHtml(rawTitle)
            .removeSuffix("- Newgrounds.com")
            .removeSuffix("| Newgrounds")
            .trim()
            .ifBlank { "Newgrounds #$songId" }
        val artist = AUTHOR_DATA_REGEX.find(html)?.groupValues?.getOrNull(1)?.let(::stripHtml)
            ?: BY_ARTIST_REGEX.find(html)?.let { m ->
                stripHtml(m.groupValues[1].ifBlank { m.groupValues[2] })
            }?.takeIf { it.isNotBlank() }
            ?: "Newgrounds Creator"
        return NewgroundsTrack(
            id = songId,
            title = cleanTitle.take(96),
            artist = artist.take(64),
            genre = "Audio Portal",
            durationSec = 120,
            listensLabel = "Newgrounds #$songId",
            listenUrl = listenUrl,
            audioUrl = extractedAudioUrl,
            accentColorHex = CARD_ACCENTS[abs(songId.hashCode()) % CARD_ACCENTS.size]
        )
    }

    private fun measureAudioDurationMs(file: File): Long? = runCatching {
        val mmr = MediaMetadataRetriever()
        try {
            mmr.setDataSource(file.absolutePath)
            mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()
                ?.takeIf { it > 0L }
        } finally {
            runCatching { mmr.release() }
        }
    }.getOrNull()

    private fun mimeForExtension(ext: String): String = when (ext.lowercase(Locale.US)) {
        "wav" -> "audio/wav"
        "m4a" -> "audio/mp4"
        "ogg" -> "audio/ogg"
        "aac" -> "audio/aac"
        else -> "audio/mpeg"
    }

    private fun fetchText(url: String): String {
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
            .header("Accept-Language", "en-US,en;q=0.9")
            .header("Upgrade-Insecure-Requests", "1")
            .header("Sec-Fetch-Dest", "document")
            .header("Sec-Fetch-Mode", "navigate")
            .header("Sec-Fetch-Site", "none")
            .get()
            .build()
        httpClient.newCall(req).execute().use { response ->
            if (!response.isSuccessful) {
                throw IllegalStateException("Newgrounds request failed with HTTP ${response.code}.")
            }
            return response.body?.string().orEmpty()
        }
    }

    companion object {
        private const val USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

        private val PURE_DIGITS_REGEX = Regex("""^\d{2,10}$""")
        private val NG_URL_ID_REGEX = Regex("""newgrounds\.com/audio/(?:listen|download)/(\d{2,10})""", RegexOption.IGNORE_CASE)
        private val FALLBACK_ID_REGEX = Regex("""(?:^|\D)(\d{4,10})(?:\D|$)""")

        private val OG_TITLE_REGEX = Regex(
            """<meta\s+[^>]*property=["']og:title["'][^>]*content=["']([^"']+)["']""",
            RegexOption.IGNORE_CASE
        )
        private val HTML_TITLE_REGEX = Regex(
            """<title>(.*?)</title>""",
            setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )

        private val CARD_ACCENTS = listOf(
            0xFFFFB020L,
            0xFFFF6D00L,
            0xFF00E5FFL,
            0xFF10E878L,
            0xFFD580FFL,
            0xFFFF4D6DL
        )

        private val LISTEN_ANCHOR_REGEX = Regex(
            pattern = """<a\s+[^>]*href=["']((?:https?://www\.newgrounds\.com)?/audio/listen/(\d+))["'][^>]*>(.*?)</a>""",
            options = setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )

        private val NG_AUDIO_URL_REGEX = Regex(
            pattern = """https?:\\?/\\?/audio\.ngfiles\.com\\?/[^"'\s<>\\]+?\.(?:mp3|m4a|wav|ogg|aac)(?:\?[^"'\s<>\\]*)?""",
            options = setOf(RegexOption.IGNORE_CASE)
        )

        private val BY_ARTIST_REGEX = Regex(
            pattern = """by\s*<a[^>]*>([^<]{1,64})</a>|class=["'][^"']*detail-description[^"']*["'][^>]*>([^<]{1,80})<""",
            options = setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL)
        )

        private val AUTHOR_DATA_REGEX = Regex(
            pattern = """data-author=["']([^"']+)["']""",
            options = setOf(RegexOption.IGNORE_CASE)
        )

        internal fun parseTracksFromHtml(html: String): List<NewgroundsTrack> {
            if (html.isBlank()) return emptyList()
            val results = linkedMapOf<String, NewgroundsTrack>()
            val matches = LISTEN_ANCHOR_REGEX.findAll(html).toList()

            for (match in matches) {
                val rawHref = match.groupValues[1]
                val trackId = match.groupValues[2]
                if (trackId.isBlank()) continue
                val innerHtml = match.groupValues[3]
                val cleanTitle = stripHtml(innerHtml)
                    .lineSequence()
                    .map { it.trim() }
                    .firstOrNull { it.isNotBlank() && !it.startsWith("Listen", ignoreCase = true) }
                    .orEmpty()
                if (cleanTitle.length < 2) continue

                val contextWindowStart = (match.range.first - 200).coerceAtLeast(0)
                val contextWindowEnd = (match.range.last + 420).coerceAtMost(html.length)
                val snippet = html.substring(contextWindowStart, contextWindowEnd)

                val artist = AUTHOR_DATA_REGEX.find(snippet)?.groupValues?.getOrNull(1)?.let(::stripHtml)
                    ?: BY_ARTIST_REGEX.find(snippet)?.let { m ->
                        stripHtml(m.groupValues[1].ifBlank { m.groupValues[2] })
                    }?.takeIf { it.isNotBlank() }
                    ?: "Newgrounds Creator"

                val genreMatch = Regex("""(?:genre|tag)[^"']*["'][^>]*>([^<]{2,32})<""", RegexOption.IGNORE_CASE)
                    .find(snippet)?.groupValues?.getOrNull(1)?.let(::stripHtml)
                    ?: "Audio Portal"

                val durSec = Regex("""(\d{1,2}):(\d{2})""").find(snippet)?.let { durM ->
                    val mins = durM.groupValues[1].toIntOrNull() ?: 0
                    val secs = durM.groupValues[2].toIntOrNull() ?: 0
                    (mins * 60 + secs).coerceIn(5, 3600)
                } ?: 120

                val listenUrl = if (rawHref.startsWith("http")) {
                    rawHref
                } else {
                    "https://www.newgrounds.com$rawHref"
                }

                if (!results.containsKey(trackId)) {
                    results[trackId] = NewgroundsTrack(
                        id = trackId,
                        title = cleanTitle.take(96),
                        artist = artist.take(64),
                        genre = genreMatch.take(32),
                        durationSec = durSec,
                        listensLabel = "Newgrounds #$trackId",
                        listenUrl = listenUrl,
                        audioUrl = null,
                        accentColorHex = CARD_ACCENTS[abs(trackId.hashCode()) % CARD_ACCENTS.size]
                    )
                } else if (results[trackId]?.artist == "Newgrounds Creator" && artist != "Newgrounds Creator") {
                    results[trackId] = results[trackId]!!.copy(artist = artist.take(64))
                }
                if (results.size >= 30) break
            }
            return results.values.toList()
        }

        internal fun extractAudioUrlFromListenHtml(html: String): String? {
            if (html.isBlank()) return null
            val unescaped = html.replace("\\/", "/")
            val match = NG_AUDIO_URL_REGEX.find(unescaped) ?: return null
            return match.value.replace("\\", "")
        }

        private fun stripHtml(raw: String): String {
            val noTags = raw.replace(Regex("<[^>]+>"), " ")
            return Html.fromHtml(noTags, Html.FROM_HTML_MODE_COMPACT)
                .toString()
                .replace(Regex("\\s+"), " ")
                .trim()
        }

        private fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .build()
    }
}
