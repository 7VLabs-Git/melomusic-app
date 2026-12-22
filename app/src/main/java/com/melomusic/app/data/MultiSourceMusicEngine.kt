// File: app/src/main/java/com/melomusic/app/data/MultiSourceMusicEngine.kt
package com.melomusic.app.data

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

private data class CachedStreamEntry(
    val url: String,
    val expiresAtMs: Long
)

private data class InnerTubeClientProfile(
    val clientName: String,
    val clientVersion: String,
    val clientId: String,
    val userAgent: String,
    val osName: String? = null,
    val osVersion: String? = null,
    val deviceMake: String? = null,
    val deviceModel: String? = null,
    val androidSdkVersion: Int? = null
)

/**
 * Primary YouTube Music InnerTube engine (Echo-Music-style sw.js_data visitorData +
 * VISIONOS / ANDROID_VR 1.65.10 / ANDROID / IPADOS / IOS cascade + Range probe +
 * Piped/Invidious fallback).
 */
class MultiSourceMusicEngine(baseClient: OkHttpClient) {

    private val client: OkHttpClient = baseClient.newBuilder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .callTimeout(14, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
    private val streamCache = ConcurrentHashMap<String, CachedStreamEntry>()
    private val artistThumbCache = ConcurrentHashMap<String, String>()

    @Volatile
    private var cachedVisitorData: String? = null
    @Volatile
    private var visitorDataFetchedAtMs: Long = 0L

    private val visitorDataRegex = Regex("^Cg[ts]")

    private val webRemixClient = InnerTubeClientProfile(
        clientName = "WEB_REMIX",
        clientVersion = "1.20260213.01.00",
        clientId = "67",
        userAgent = "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:140.0) Gecko/20100101 Firefox/140.0"
    )

    // Ordered by Echo-Music's measured full-file playback reliability
    private val streamClientCascade = listOf(
        InnerTubeClientProfile(
            clientName = "VISIONOS",
            clientVersion = "0.1",
            clientId = "101",
            userAgent = "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/18.0 Safari/605.1.15",
            osName = "visionOS",
            osVersion = "1.3.21O771",
            deviceMake = "Apple",
            deviceModel = "RealityDevice14,1"
        ),
        InnerTubeClientProfile(
            clientName = "ANDROID_VR",
            clientVersion = "1.65.10",
            clientId = "28",
            userAgent = "com.google.android.apps.youtube.vr.oculus/1.65.10 (Linux; U; Android 12L; eureka-user Build/SQ3A.220605.009.A1) gzip",
            osName = "Android",
            osVersion = "12L",
            deviceMake = "Oculus",
            deviceModel = "Quest 3",
            androidSdkVersion = 32
        ),
        InnerTubeClientProfile(
            clientName = "ANDROID",
            clientVersion = "21.03.38",
            clientId = "3",
            userAgent = "com.google.android.youtube/21.03.38 (Linux; U; Android 14) gzip"
        ),
        InnerTubeClientProfile(
            clientName = "IOS",
            clientVersion = "21.03.3",
            clientId = "5",
            userAgent = "com.google.ios.youtube/21.03.3 (iPad7,6; U; CPU iPadOS 17_7_10 like Mac OS X; en-US)",
            osName = "iPadOS",
            osVersion = "17.7.10.21H450",
            deviceMake = "Apple",
            deviceModel = "iPad7,6"
        ),
        InnerTubeClientProfile(
            clientName = "IOS",
            clientVersion = "21.03.1",
            clientId = "5",
            userAgent = "com.google.ios.youtube/21.03.1 (iPhone16,2; U; CPU iOS 18_2 like Mac OS X;)",
            osVersion = "18.2.22C152"
        )
    )

    private val pipedInstances = listOf(
        "https://pipedapi.kavin.rocks",
        "https://api.piped.private.coffee",
        "https://pipedapi.adminforge.de"
    )

    private val invidiousInstances = listOf(
        "https://inv.nadeko.net",
        "https://invidious.nerdvpn.de"
    )

    // -------------------------------------------------------------------------
    // VISITOR DATA (matches Echo-Music's sw.js_data extraction)
    // -------------------------------------------------------------------------
    private fun getOrFetchVisitorData(forceRefresh: Boolean = false): String? {
        val now = System.currentTimeMillis()
        val existing = cachedVisitorData
        if (!forceRefresh && !existing.isNullOrBlank() && now - visitorDataFetchedAtMs < 6L * 60L * 60_000L) {
            return existing
        }
        return try {
            val req = Request.Builder()
                .url("https://music.youtube.com/sw.js_data")
                .header("User-Agent", webRemixClient.userAgent)
                .header("Accept", "*/*")
                .build()
            val raw = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body?.string()
            } ?: return existing

            val jsonText = if (raw.startsWith(")]}'")) raw.substring(5) else raw
            val root = JsonParser.parseString(jsonText)
            val found = findVisitorDataString(root)
            if (!found.isNullOrBlank()) {
                cachedVisitorData = found
                visitorDataFetchedAtMs = now
                found
            } else {
                existing
            }
        } catch (_: Exception) {
            existing
        }
    }

    private fun findVisitorDataString(el: JsonElement): String? {
        return when {
            el.isJsonPrimitive && el.asJsonPrimitive.isString -> {
                val s = el.asString
                if (s.length >= 16 && visitorDataRegex.containsMatchIn(s)) s else null
            }
            el.isJsonArray -> {
                for (child in el.asJsonArray) {
                    findVisitorDataString(child)?.let { return it }
                }
                null
            }
            el.isJsonObject -> {
                for ((_, v) in el.asJsonObject.entrySet()) {
                    findVisitorDataString(v)?.let { return it }
                }
                null
            }
            else -> null
        }
    }

    private fun buildClientContext(profile: InnerTubeClientProfile, visitorData: String?): JsonObject {
        val clientObj = JsonObject().apply {
            addProperty("clientName", profile.clientName)
            addProperty("clientVersion", profile.clientVersion)
            addProperty("hl", "en")
            addProperty("gl", "IN")
            profile.osName?.let { addProperty("osName", it) }
            profile.osVersion?.let { addProperty("osVersion", it) }
            profile.deviceMake?.let { addProperty("deviceMake", it) }
            profile.deviceModel?.let { addProperty("deviceModel", it) }
            profile.androidSdkVersion?.let { addProperty("androidSdkVersion", it) }
            if (!visitorData.isNullOrBlank()) {
                addProperty("visitorData", visitorData)
            }
        }
        return JsonObject().apply { add("client", clientObj) }
    }

    private fun Request.Builder.applyInnerTubeHeaders(
        profile: InnerTubeClientProfile,
        visitorData: String?
    ): Request.Builder {
        header("User-Agent", profile.userAgent)
        header("Content-Type", "application/json")
        header("X-Goog-Api-Format-Version", "1")
        header("X-YouTube-Client-Name", profile.clientId)
        header("X-YouTube-Client-Version", profile.clientVersion)
        header("X-Origin", "https://music.youtube.com")
        header("Origin", "https://music.youtube.com")
        header("Referer", "https://music.youtube.com/")
        header("Accept-Language", "en-IN,en;q=0.9")
        if (!visitorData.isNullOrBlank()) {
            header("X-Goog-Visitor-Id", visitorData)
        }
        return this
    }

    @Volatile
    private var isWarmingVisitorData: Boolean = false

    private fun warmUpVisitorDataAsync() {
        val now = System.currentTimeMillis()
        if (!cachedVisitorData.isNullOrBlank() && now - visitorDataFetchedAtMs < 6L * 60L * 60_000L) return
        if (isWarmingVisitorData) return
        isWarmingVisitorData = true
        Thread {
            try {
                getOrFetchVisitorData(forceRefresh = false)
            } finally {
                isWarmingVisitorData = false
            }
        }.start()
    }

    // -------------------------------------------------------------------------
    // 1. YOUTUBE MUSIC SEARCH (Songs-only filter -> fallback to unfiltered)
    // -------------------------------------------------------------------------
    suspend fun searchYouTubeMusic(query: String, limit: Int = 30): List<Song> =
        withContext(Dispatchers.IO) {
            val visitorData = cachedVisitorData
            if (visitorData.isNullOrBlank()) {
                warmUpVisitorDataAsync()
            }
            val songsOnlyParams = "EgWKAQIIAWoKEAMQBBAJEAoQBQ=="
            val primary = executeYtmSearch(query, songsOnlyParams, visitorData, limit)
            if (primary.isNotEmpty()) return@withContext primary
            executeYtmSearch(query, null, visitorData, limit)
        }

    private fun executeYtmSearch(
        query: String,
        params: String?,
        visitorData: String?,
        limit: Int
    ): List<Song> {
        val results = mutableListOf<Song>()
        try {
            val payload = JsonObject().apply {
                add("context", buildClientContext(webRemixClient, visitorData))
                addProperty("query", query)
                if (!params.isNullOrBlank()) {
                    addProperty("params", params)
                }
            }

            val req = Request.Builder()
                .url("https://music.youtube.com/youtubei/v1/search?prettyPrint=false")
                .applyInnerTubeHeaders(webRemixClient, visitorData)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            val body = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                resp.body?.string()
            } ?: return emptyList()

            val root = JsonParser.parseString(body).asJsonObject
            val sectionContents = root.getAsJsonObject("contents")
                ?.getAsJsonObject("tabbedSearchResultsRenderer")
                ?.getAsJsonArray("tabs")
                ?.firstOrNull()?.asJsonObject
                ?.getAsJsonObject("tabRenderer")
                ?.getAsJsonObject("content")
                ?.getAsJsonObject("sectionListRenderer")
                ?.getAsJsonArray("contents") ?: return emptyList()

            for (sectionEl in sectionContents) {
                val sectionObj = sectionEl.asJsonObject
                val shelf = sectionObj.getAsJsonObject("musicShelfRenderer") ?: continue
                val items = shelf.getAsJsonArray("contents") ?: continue
                for (itemEl in items) {
                    if (results.size >= limit) break
                    val renderer = itemEl.asJsonObject
                        .getAsJsonObject("musicResponsiveListItemRenderer") ?: continue

                    val videoId = extractYtmVideoId(renderer) ?: continue
                    val flexCols = renderer.getAsJsonArray("flexColumns") ?: continue
                    if (flexCols.size() == 0) continue

                    val title = extractRunsText(
                        flexCols[0].asJsonObject
                            .getAsJsonObject("musicResponsiveListItemFlexColumnRenderer")
                            ?.getAsJsonObject("text")
                            ?.getAsJsonArray("runs")
                    ).trim()
                    if (title.isBlank()) continue

                    var artist = "Unknown Artist"
                    var album = "Single"
                    var durationText = "3:30"

                    if (flexCols.size() > 1) {
                        val metaRuns = flexCols[1].asJsonObject
                            .getAsJsonObject("musicResponsiveListItemFlexColumnRenderer")
                            ?.getAsJsonObject("text")
                            ?.getAsJsonArray("runs")
                        if (metaRuns != null) {
                            val rawText = extractRunsText(metaRuns)
                            val segments = rawText.split("•", "·")
                                .map { it.trim() }
                                .filter { it.isNotBlank() }

                            val durationCandidate = segments.lastOrNull {
                                it.matches(Regex("""^\d{1,2}:\d{2}(:\d{2})?$"""))
                            }
                            if (durationCandidate != null) {
                                durationText = durationCandidate
                            }

                            val contentSegments = segments.filterNot {
                                it.matches(Regex("""^\d{1,2}:\d{2}(:\d{2})?$""")) ||
                                    it.equals("Song", ignoreCase = true) ||
                                    it.equals("Video", ignoreCase = true) ||
                                    it.contains("plays", ignoreCase = true) ||
                                    it.contains("views", ignoreCase = true) ||
                                    it.matches(Regex("""^\d{4}$"""))
                            }
                            if (contentSegments.isNotEmpty()) artist = contentSegments[0]
                            if (contentSegments.size > 1) album = contentSegments[1]
                        }
                    }

                    val rawThumb = renderer.getAsJsonObject("thumbnail")
                        ?.getAsJsonObject("musicThumbnailRenderer")
                        ?.getAsJsonObject("thumbnail")
                        ?.getAsJsonArray("thumbnails")
                        ?.lastOrNull()?.asJsonObject
                        ?.get("url")?.asString.orEmpty()
                    val highResThumb = upgradeYtmThumbnail(rawThumb)

                    results.add(
                        Song(
                            id = "ytm_$videoId",
                            title = TrackQualityFilter.cleanDisplayTitle(title),
                            artist = artist.replace(" - Topic", "").trim(),
                            album = album,
                            thumbnailUrl = highResThumb,
                            durationText = durationText,
                            encryptedMediaUrl = "",
                            language = "global",
                            mediaUrl = "ytm://$videoId",
                            source = "ytmusic"
                        )
                    )
                }
            }
        } catch (_: Exception) {
        }
        return results
    }

    private fun extractYtmVideoId(renderer: JsonObject): String? {
        renderer.getAsJsonObject("playlistItemData")?.get("videoId")?.asString
            ?.takeIf { it.isNotBlank() }?.let { return it }

        val watchId = renderer.getAsJsonObject("overlay")
            ?.getAsJsonObject("musicItemThumbnailOverlayRenderer")
            ?.getAsJsonObject("content")
            ?.getAsJsonObject("musicPlayButtonRenderer")
            ?.getAsJsonObject("playNavigationEndpoint")
            ?.getAsJsonObject("watchEndpoint")
            ?.get("videoId")?.asString
        if (!watchId.isNullOrBlank()) return watchId

        val navId = renderer.getAsJsonObject("navigationEndpoint")
            ?.getAsJsonObject("watchEndpoint")
            ?.get("videoId")?.asString
        return navId?.takeIf { it.isNotBlank() }
    }

    private fun extractRunsText(runs: JsonArray?): String {
        if (runs == null || runs.size() == 0) return ""
        return buildString {
            for (el in runs) {
                el.asJsonObject.get("text")?.asString?.let { append(it) }
            }
        }
    }

    private fun upgradeYtmThumbnail(url: String): String {
        if (url.isBlank()) return ""
        return url
            .replace(Regex("""=w\d+-h\d+.*$"""), "=w544-h544-l90-rj")
            .replace("http://", "https://")
    }

    private fun upgradeYtmArtistHero(url: String): String {
        if (url.isBlank()) return ""
        return url
            .replace(Regex("""=w\d+-h\d+.*$"""), "=w1080-h1080-l90-rj")
            .replace(Regex("""=s\d+.*$"""), "=s1080")
            .replace("http://", "https://")
    }

    // -------------------------------------------------------------------------
    // 1B. YOUTUBE MUSIC ARTIST PROFILE & ALBUM BROWSER
    // -------------------------------------------------------------------------
    suspend fun fetchYouTubeArtistDetails(artistName: String): ArtistDetailData? =
        withContext(Dispatchers.IO) {
            try {
                val visitorData = getOrFetchVisitorData()
                val browseIdAndThumb = findYtmArtistBrowseId(artistName, visitorData) ?: return@withContext null
                val (browseId, searchThumb) = browseIdAndThumb

                val payload = JsonObject().apply {
                    add("context", buildClientContext(webRemixClient, visitorData))
                    addProperty("browseId", browseId)
                }
                val req = Request.Builder()
                    .url("https://music.youtube.com/youtubei/v1/browse?prettyPrint=false")
                    .applyInnerTubeHeaders(webRemixClient, visitorData)
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()

                val body = client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    resp.body?.string()
                } ?: return@withContext null

                val root = JsonParser.parseString(body).asJsonObject
                val header = root.getAsJsonObject("header")
                val immersiveHeader = header?.getAsJsonObject("musicImmersiveHeaderRenderer")
                val visualHeader = header?.getAsJsonObject("musicVisualHeaderRenderer")

                val resolvedName = extractRunsText(
                    immersiveHeader?.getAsJsonObject("title")?.getAsJsonArray("runs")
                        ?: visualHeader?.getAsJsonObject("title")?.getAsJsonArray("runs")
                ).ifBlank { artistName }.trim()

                val monthlyListenersText = extractRunsText(
                    immersiveHeader?.getAsJsonObject("monthlyListenerCount")?.getAsJsonArray("runs")
                        ?: immersiveHeader?.getAsJsonObject("subscriptionButton")
                            ?.getAsJsonObject("subscribeButtonRenderer")
                            ?.getAsJsonObject("subscriberCountText")
                            ?.getAsJsonArray("runs")
                        ?: visualHeader?.getAsJsonObject("subscriptionButton")
                            ?.getAsJsonObject("subscribeButtonRenderer")
                            ?.getAsJsonObject("subscriberCountText")
                            ?.getAsJsonArray("runs")
                ).trim()

                val rawAboutText = extractRunsText(
                    immersiveHeader?.getAsJsonObject("description")?.getAsJsonArray("runs")
                ).trim()
                val aboutText = rawAboutText
                    .replace(Regex("""(?is)\s*(from\s+wikipedia.*|source\s*:.*|read\s+more\s+on\s+.*|description\s+from\s+.*)$"""), "")
                    .trim()

                val rawHeroThumb = immersiveHeader?.getAsJsonObject("thumbnail")
                    ?.getAsJsonObject("musicThumbnailRenderer")
                    ?.getAsJsonObject("thumbnail")
                    ?.getAsJsonArray("thumbnails")
                    ?.lastOrNull()?.asJsonObject?.get("url")?.asString
                    ?: visualHeader?.getAsJsonObject("foregroundThumbnail")
                        ?.getAsJsonObject("musicThumbnailRenderer")
                        ?.getAsJsonObject("thumbnail")
                        ?.getAsJsonArray("thumbnails")
                        ?.lastOrNull()?.asJsonObject?.get("url")?.asString
                    ?: visualHeader?.getAsJsonObject("thumbnail")
                        ?.getAsJsonObject("musicThumbnailRenderer")
                        ?.getAsJsonObject("thumbnail")
                        ?.getAsJsonArray("thumbnails")
                        ?.lastOrNull()?.asJsonObject?.get("url")?.asString
                    ?: searchThumb

                val heroUrl = upgradeYtmArtistHero(rawHeroThumb)

                val sections = root.getAsJsonObject("contents")
                    ?.getAsJsonObject("singleColumnBrowseResultsRenderer")
                    ?.getAsJsonArray("tabs")
                    ?.firstOrNull()?.asJsonObject
                    ?.getAsJsonObject("tabRenderer")
                    ?.getAsJsonObject("content")
                    ?.getAsJsonObject("sectionListRenderer")
                    ?.getAsJsonArray("contents")

                val topSongs = mutableListOf<Song>()
                val albums = mutableListOf<ArtistAlbumItem>()
                val singlesAndEps = mutableListOf<ArtistAlbumItem>()
                val similarArtists = mutableListOf<SimilarArtistItem>()
                val seenSongIds = mutableSetOf<String>()
                val seenAlbumIds = mutableSetOf<String>()
                val seenSingleIds = mutableSetOf<String>()
                val seenSimilarNames = mutableSetOf<String>()

                if (sections != null) {
                    for (sectionEl in sections) {
                        val sectionObj = sectionEl.asJsonObject

                        // Top songs shelf
                        sectionObj.getAsJsonObject("musicShelfRenderer")?.let { shelf ->
                            val items = shelf.getAsJsonArray("contents") ?: return@let
                            for (itemEl in items) {
                                if (topSongs.size >= 20) break
                                val renderer = itemEl.asJsonObject
                                    .getAsJsonObject("musicResponsiveListItemRenderer") ?: continue
                                val videoId = extractYtmVideoId(renderer) ?: continue
                                if (!seenSongIds.add(videoId)) continue
                                val flexCols = renderer.getAsJsonArray("flexColumns") ?: continue
                                if (flexCols.size() == 0) continue

                                val title = extractRunsText(
                                    flexCols[0].asJsonObject
                                        .getAsJsonObject("musicResponsiveListItemFlexColumnRenderer")
                                        ?.getAsJsonObject("text")?.getAsJsonArray("runs")
                                ).trim()
                                if (title.isBlank()) continue

                                var trackArtists = resolvedName
                                var albumName = "Single"
                                var durationText = "3:30"
                                if (flexCols.size() > 1) {
                                    val metaRuns = flexCols[1].asJsonObject
                                        .getAsJsonObject("musicResponsiveListItemFlexColumnRenderer")
                                        ?.getAsJsonObject("text")?.getAsJsonArray("runs")
                                    if (metaRuns != null) {
                                        val segments = extractRunsText(metaRuns).split("•", "·")
                                            .map { it.trim() }
                                            .filter { it.isNotBlank() }
                                        segments.lastOrNull { it.matches(Regex("""^\d{1,2}:\d{2}(:\d{2})?$""")) }
                                            ?.let { durationText = it }
                                        val cleanSegments = segments.filterNot {
                                            it.matches(Regex("""^\d{1,2}:\d{2}(:\d{2})?$""")) ||
                                                it.contains("plays", ignoreCase = true) ||
                                                it.contains("views", ignoreCase = true) ||
                                                it.matches(Regex("""^\d{4}$"""))
                                        }
                                        if (cleanSegments.isNotEmpty()) trackArtists = cleanSegments[0].replace(" - Topic", "").trim()
                                        if (cleanSegments.size > 1) albumName = cleanSegments.last()
                                    }
                                }

                                val rawThumb = renderer.getAsJsonObject("thumbnail")
                                    ?.getAsJsonObject("musicThumbnailRenderer")
                                    ?.getAsJsonObject("thumbnail")
                                    ?.getAsJsonArray("thumbnails")
                                    ?.lastOrNull()?.asJsonObject?.get("url")?.asString.orEmpty()

                                topSongs.add(
                                    Song(
                                        id = "ytm_$videoId",
                                        title = TrackQualityFilter.cleanDisplayTitle(title),
                                        artist = trackArtists.ifBlank { resolvedName },
                                        album = albumName,
                                        thumbnailUrl = upgradeYtmThumbnail(rawThumb),
                                        durationText = durationText,
                                        encryptedMediaUrl = "",
                                        language = "global",
                                        mediaUrl = "ytm://$videoId",
                                        source = "ytmusic"
                                    )
                                )
                            }
                        }

                        // Albums, Singles & EPs, and Similar Artists carousels
                        sectionObj.getAsJsonObject("musicCarouselShelfRenderer")?.let { carousel ->
                            val headerTitle = extractRunsText(
                                carousel.getAsJsonObject("header")
                                    ?.getAsJsonObject("musicCarouselShelfBasicHeaderRenderer")
                                    ?.getAsJsonObject("title")
                                    ?.getAsJsonArray("runs")
                            ).lowercase()

                            val isAlbumShelf = headerTitle.contains("album")
                            val isSingleShelf = headerTitle.contains("single") || headerTitle.contains("ep")
                            val isSimilarShelf = headerTitle.contains("fans might also like") ||
                                headerTitle.contains("similar") ||
                                headerTitle.contains("related")

                            if (!isAlbumShelf && !isSingleShelf && !isSimilarShelf) return@let

                            val items = carousel.getAsJsonArray("contents") ?: return@let
                            for (itemEl in items) {
                                val card = itemEl.asJsonObject
                                    .getAsJsonObject("musicTwoRowItemRenderer") ?: continue

                                if (isSimilarShelf) {
                                    if (similarArtists.size >= 10) continue
                                    val name = extractRunsText(
                                        card.getAsJsonObject("title")?.getAsJsonArray("runs")
                                    ).trim()
                                    if (name.isBlank() || !seenSimilarNames.add(name.lowercase())) continue
                                    val simBrowseId = card.getAsJsonObject("navigationEndpoint")
                                        ?.getAsJsonObject("browseEndpoint")
                                        ?.get("browseId")?.asString.orEmpty()
                                    val rawImg = card.getAsJsonObject("thumbnailRenderer")
                                        ?.getAsJsonObject("musicThumbnailRenderer")
                                        ?.getAsJsonObject("thumbnail")
                                        ?.getAsJsonArray("thumbnails")
                                        ?.lastOrNull()?.asJsonObject?.get("url")?.asString.orEmpty()
                                    similarArtists.add(
                                        SimilarArtistItem(
                                            name = name,
                                            imageUrl = upgradeYtmThumbnail(rawImg),
                                            browseId = simBrowseId
                                        )
                                    )
                                    continue
                                }

                                val releaseId = card.getAsJsonObject("navigationEndpoint")
                                    ?.getAsJsonObject("browseEndpoint")
                                    ?.get("browseId")?.asString.orEmpty()
                                val releaseTitle = extractRunsText(
                                    card.getAsJsonObject("title")?.getAsJsonArray("runs")
                                ).trim()
                                if (releaseTitle.isBlank()) continue
                                val dedupeKey = releaseId.ifBlank { releaseTitle.lowercase() }

                                val subRuns = card.getAsJsonObject("subtitle")?.getAsJsonArray("runs")
                                val year = subRuns?.mapNotNull { it.asJsonObject.get("text")?.asString?.trim() }
                                    ?.firstOrNull { it.matches(Regex("""^\d{4}$""")) }.orEmpty()
                                val typeLabel = subRuns?.mapNotNull { it.asJsonObject.get("text")?.asString?.trim() }
                                    ?.firstOrNull {
                                        it.equals("Album", true) || it.equals("EP", true) || it.equals("Single", true)
                                    }.orEmpty()
                                val metaYear = when {
                                    typeLabel.isNotBlank() && year.isNotBlank() -> "$typeLabel • $year"
                                    year.isNotBlank() -> year
                                    else -> typeLabel
                                }

                                val rawImg = card.getAsJsonObject("thumbnailRenderer")
                                    ?.getAsJsonObject("musicThumbnailRenderer")
                                    ?.getAsJsonObject("thumbnail")
                                    ?.getAsJsonArray("thumbnails")
                                    ?.lastOrNull()?.asJsonObject?.get("url")?.asString.orEmpty()

                                val item = ArtistAlbumItem(
                                    id = releaseId,
                                    title = releaseTitle,
                                    year = metaYear,
                                    imageUrl = upgradeYtmThumbnail(rawImg)
                                )
                                if (isSingleShelf) {
                                    if (seenSingleIds.add(dedupeKey)) singlesAndEps.add(item)
                                } else {
                                    if (seenAlbumIds.add(dedupeKey)) albums.add(item)
                                }
                            }
                        }
                    }
                }

                // If the initial "Top songs" shelf had fewer than 20 tracks, check "more" button? Or search fallback handled by caller
                ArtistDetailData(
                    name = resolvedName,
                    imageUrl = heroUrl,
                    subtitle = if (monthlyListenersText.isNotBlank()) monthlyListenersText else "Artist",
                    topSongs = topSongs.take(20),
                    albums = albums.take(15),
                    singlesAndEps = singlesAndEps.take(15),
                    similarArtists = similarArtists.take(10),
                    about = aboutText
                )
            } catch (_: Exception) {
                null
            }
        }

    suspend fun fetchYouTubeArtistThumbnail(artistName: String): String =
        withContext(Dispatchers.IO) {
            val key = artistName.trim().lowercase()
            if (key.isBlank()) return@withContext ""
            artistThumbCache[key]?.let { return@withContext it }
            val visitorData = getOrFetchVisitorData()
            val found = findYtmArtistBrowseId(artistName, visitorData)?.second.orEmpty()
            val upgraded = upgradeYtmThumbnail(found)
            if (upgraded.isNotBlank()) artistThumbCache[key] = upgraded
            upgraded
        }

    private fun findYtmArtistBrowseId(artistName: String, visitorData: String?): Pair<String, String>? {
        return try {
            val payload = JsonObject().apply {
                add("context", buildClientContext(webRemixClient, visitorData))
                addProperty("query", artistName)
                // Raw YouTube Music "Artists" search filter
                addProperty("params", "EgWKAQIgAWoKEAMQBBAJEAoQBQ==")
            }
            val req = Request.Builder()
                .url("https://music.youtube.com/youtubei/v1/search?prettyPrint=false")
                .applyInnerTubeHeaders(webRemixClient, visitorData)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            val body = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body?.string()
            } ?: return null

            val root = JsonParser.parseString(body).asJsonObject
            val sections = root.getAsJsonObject("contents")
                ?.getAsJsonObject("tabbedSearchResultsRenderer")
                ?.getAsJsonArray("tabs")
                ?.firstOrNull()?.asJsonObject
                ?.getAsJsonObject("tabRenderer")
                ?.getAsJsonObject("content")
                ?.getAsJsonObject("sectionListRenderer")
                ?.getAsJsonArray("contents") ?: return null

            val candidates = mutableListOf<Triple<String, String, String>>() // browseId, title, thumb
            for (sectionEl in sections) {
                val shelf = sectionEl.asJsonObject.getAsJsonObject("musicShelfRenderer") ?: continue
                val items = shelf.getAsJsonArray("contents") ?: continue
                for (itemEl in items) {
                    val renderer = itemEl.asJsonObject
                        .getAsJsonObject("musicResponsiveListItemRenderer") ?: continue
                    val browseId = renderer.getAsJsonObject("navigationEndpoint")
                        ?.getAsJsonObject("browseEndpoint")
                        ?.get("browseId")?.asString
                        ?.takeIf { it.startsWith("UC") } ?: continue
                    val flexCols = renderer.getAsJsonArray("flexColumns") ?: continue
                    val title = extractRunsText(
                        flexCols.firstOrNull()?.asJsonObject
                            ?.getAsJsonObject("musicResponsiveListItemFlexColumnRenderer")
                            ?.getAsJsonObject("text")?.getAsJsonArray("runs")
                    ).trim()
                    val thumb = renderer.getAsJsonObject("thumbnail")
                        ?.getAsJsonObject("musicThumbnailRenderer")
                        ?.getAsJsonObject("thumbnail")
                        ?.getAsJsonArray("thumbnails")
                        ?.lastOrNull()?.asJsonObject?.get("url")?.asString.orEmpty()
                    candidates.add(Triple(browseId, title, thumb))
                }
            }
            if (candidates.isEmpty()) return null
            val target = artistName.trim().lowercase()
            val exact = candidates.firstOrNull { it.second.lowercase() == target }
                ?: candidates.firstOrNull { it.second.lowercase().contains(target) || target.contains(it.second.lowercase()) }
                ?: candidates.first()
            exact.first to exact.third
        } catch (_: Exception) {
            null
        }
    }

    suspend fun fetchYouTubeAlbumTracks(browseId: String, fallbackArtist: String = ""): List<Song> =
        withContext(Dispatchers.IO) {
            try {
                val visitorData = getOrFetchVisitorData()
                val payload = JsonObject().apply {
                    add("context", buildClientContext(webRemixClient, visitorData))
                    addProperty("browseId", browseId)
                }
                val req = Request.Builder()
                    .url("https://music.youtube.com/youtubei/v1/browse?prettyPrint=false")
                    .applyInnerTubeHeaders(webRemixClient, visitorData)
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()

                val body = client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    resp.body?.string()
                } ?: return@withContext emptyList()

                val root = JsonParser.parseString(body).asJsonObject
                val header = root.getAsJsonObject("contents")
                    ?.getAsJsonObject("twoColumnBrowseResultsRenderer")
                    ?.getAsJsonArray("tabs")?.firstOrNull()?.asJsonObject
                    ?.getAsJsonObject("tabRenderer")?.getAsJsonObject("content")
                    ?.getAsJsonObject("sectionListRenderer")?.getAsJsonArray("contents")
                    ?.firstOrNull()?.asJsonObject?.getAsJsonObject("musicResponsiveHeaderRenderer")

                val albumTitle = extractRunsText(
                    header?.getAsJsonObject("title")?.getAsJsonArray("runs")
                ).ifBlank { "Album" }
                val albumThumb = upgradeYtmThumbnail(
                    header?.getAsJsonObject("thumbnail")
                        ?.getAsJsonObject("musicThumbnailRenderer")
                        ?.getAsJsonObject("thumbnail")
                        ?.getAsJsonArray("thumbnails")
                        ?.lastOrNull()?.asJsonObject?.get("url")?.asString.orEmpty()
                )

                val secondaryContents = root.getAsJsonObject("contents")
                    ?.getAsJsonObject("twoColumnBrowseResultsRenderer")
                    ?.getAsJsonObject("secondaryContents")
                    ?.getAsJsonObject("sectionListRenderer")
                    ?.getAsJsonArray("contents")
                    ?: root.getAsJsonObject("contents")
                        ?.getAsJsonObject("singleColumnBrowseResultsRenderer")
                        ?.getAsJsonArray("tabs")?.firstOrNull()?.asJsonObject
                        ?.getAsJsonObject("tabRenderer")?.getAsJsonObject("content")
                        ?.getAsJsonObject("sectionListRenderer")?.getAsJsonArray("contents")
                    ?: return@withContext emptyList()

                val songs = mutableListOf<Song>()
                for (sectionEl in secondaryContents) {
                    val shelf = sectionEl.asJsonObject.getAsJsonObject("musicShelfRenderer") ?: continue
                    val items = shelf.getAsJsonArray("contents") ?: continue
                    for (itemEl in items) {
                        val renderer = itemEl.asJsonObject
                            .getAsJsonObject("musicResponsiveListItemRenderer") ?: continue
                        val videoId = extractYtmVideoId(renderer) ?: continue
                        val flexCols = renderer.getAsJsonArray("flexColumns") ?: continue
                        val title = extractRunsText(
                            flexCols.firstOrNull()?.asJsonObject
                                ?.getAsJsonObject("musicResponsiveListItemFlexColumnRenderer")
                                ?.getAsJsonObject("text")?.getAsJsonArray("runs")
                        ).trim()
                        if (title.isBlank()) continue
                        val durationText = renderer.getAsJsonArray("fixedColumns")
                            ?.firstOrNull()?.asJsonObject
                            ?.getAsJsonObject("musicResponsiveListItemFixedColumnRenderer")
                            ?.getAsJsonObject("text")?.getAsJsonArray("runs")
                            ?.let { extractRunsText(it) }
                            ?.trim()
                            ?.takeIf { it.matches(Regex("""^\d{1,2}:\d{2}(:\d{2})?$""")) }
                            ?: "3:30"

                        songs.add(
                            Song(
                                id = "ytm_$videoId",
                                title = TrackQualityFilter.cleanDisplayTitle(title),
                                artist = fallbackArtist.ifBlank { "Unknown Artist" },
                                album = albumTitle,
                                thumbnailUrl = albumThumb,
                                durationText = durationText,
                                encryptedMediaUrl = "",
                                language = "global",
                                mediaUrl = "ytm://$videoId",
                                source = "ytmusic"
                            )
                        )
                    }
                }
                songs
            } catch (_: Exception) {
                emptyList()
            }
        }

    fun clearStreamCache() {
        streamCache.clear()
    }

    // -------------------------------------------------------------------------
    // 2. YOUTUBE AUDIO STREAM RESOLUTION
    //    (visitorData + VISIONOS / ANDROID_VR 1.65.10 + Range probe -> Piped -> Invidious)
    // -------------------------------------------------------------------------
    suspend fun resolveYouTubeStreamUrl(videoId: String, preferHighQuality: Boolean): String? =
        resolveYouTubeStreamUrl(videoId, if (preferHighQuality) "high" else "low")

    suspend fun resolveYouTubeStreamUrl(videoId: String, qualityTier: String): String? =
        withContext(Dispatchers.IO) {
            val tier = qualityTier.lowercase()
            val cacheKey = "$videoId:$tier"
            val cached = streamCache[cacheKey]
            val now = System.currentTimeMillis()
            if (cached != null && now < cached.expiresAtMs) {
                return@withContext cached.url
            }

            // Tier A: Echo-Music client cascade with cached visitorData
            val visitorData = getOrFetchVisitorData(forceRefresh = false)
            resolveViaInnerTubePlayer(videoId, tier, visitorData)?.let { url ->
                streamCache[cacheKey] = CachedStreamEntry(url, now + 40L * 60_000L)
                return@withContext url
            }

            // Tier A2: Force-refresh visitorData once if YouTube rotated/rejected it
            val refreshedVisitor = getOrFetchVisitorData(forceRefresh = true)
            if (!refreshedVisitor.isNullOrBlank() && refreshedVisitor != visitorData) {
                resolveViaInnerTubePlayer(videoId, tier, refreshedVisitor)?.let { url ->
                    streamCache[cacheKey] = CachedStreamEntry(url, now + 40L * 60_000L)
                    return@withContext url
                }
            }

            // Tier B: Piped public instances
            resolveViaPiped(videoId, tier)?.let { url ->
                streamCache[cacheKey] = CachedStreamEntry(url, now + 40L * 60_000L)
                return@withContext url
            }

            // Tier C: Invidious public instances
            resolveViaInvidious(videoId, tier)?.let { url ->
                streamCache[cacheKey] = CachedStreamEntry(url, now + 40L * 60_000L)
                return@withContext url
            }

            null
        }

    private fun orderAudioCandidates(
        audioCandidates: List<Pair<Int, String>>,
        qualityTier: String
    ): List<Pair<Int, String>> {
        return when (qualityTier) {
            "high" -> audioCandidates.sortedByDescending { it.first }
            "normal" -> audioCandidates.sortedBy { kotlin.math.abs(it.first - 128_000) }
            else -> audioCandidates.sortedBy {
                val b = it.first
                if (b >= 48_000) b else b + 1_000_000
            }
        }
    }

    private fun resolveViaInnerTubePlayer(
        videoId: String,
        qualityTier: String,
        visitorData: String?
    ): String? {
        for (profile in streamClientCascade) {
            try {
                val payload = JsonObject().apply {
                    add("context", buildClientContext(profile, visitorData))
                    addProperty("videoId", videoId)
                    addProperty("contentCheckOk", true)
                    addProperty("racyCheckOk", true)
                }

                val req = Request.Builder()
                    .url("https://music.youtube.com/youtubei/v1/player?prettyPrint=false")
                    .applyInnerTubeHeaders(profile, visitorData)
                    .post(payload.toString().toRequestBody(jsonMediaType))
                    .build()

                val body = client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    resp.body?.string()
                } ?: continue

                val root = JsonParser.parseString(body).asJsonObject
                val status = root.getAsJsonObject("playabilityStatus")?.get("status")?.asString
                if (status != null && status != "OK") continue

                val formats = root.getAsJsonObject("streamingData")
                    ?.getAsJsonArray("adaptiveFormats") ?: continue

                val audioCandidates = mutableListOf<Pair<Int, String>>()
                for (el in formats) {
                    val f = el.asJsonObject
                    val mime = f.get("mimeType")?.asString.orEmpty()
                    if (!mime.startsWith("audio/")) continue
                    val directUrl = f.get("url")?.asString?.takeIf { it.startsWith("https://") } ?: continue
                    val bitrate = f.get("bitrate")?.asInt ?: 0
                    val isMp4a = mime.contains("mp4a") || mime.contains("audio/mp4")
                    val weightedBitrate = if (isMp4a) bitrate + 5000 else bitrate
                    audioCandidates.add(weightedBitrate to directUrl)
                }

                val ordered = orderAudioCandidates(audioCandidates, qualityTier)

                for ((_, candidateUrl) in ordered.take(3)) {
                    if (validateStreamUrl(candidateUrl, profile.userAgent)) {
                        return candidateUrl
                    }
                }
            } catch (_: Exception) {
            }
        }
        return null
    }

    private fun validateStreamUrl(url: String, userAgent: String): Boolean {
        return try {
            val probe = Request.Builder()
                .url(url)
                .header("User-Agent", userAgent)
                .header("Range", "bytes=0-1023")
                .get()
                .build()
            client.newCall(probe).execute().use { resp ->
                resp.code == 200 || resp.code == 206
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun resolveViaPiped(videoId: String, qualityTier: String): String? {
        for (base in pipedInstances) {
            try {
                val req = Request.Builder()
                    .url("$base/streams/$videoId")
                    .header("User-Agent", "MeloMusic/2.0 (Android)")
                    .header("Accept", "application/json")
                    .build()

                val body = client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    resp.body?.string()
                } ?: continue

                val root = JsonParser.parseString(body).asJsonObject
                val streams = root.getAsJsonArray("audioStreams") ?: continue
                val candidates = mutableListOf<Pair<Int, String>>()
                for (el in streams) {
                    val obj = el.asJsonObject
                    val url = obj.get("url")?.asString?.takeIf { it.startsWith("https://") } ?: continue
                    val mime = obj.get("mimeType")?.asString.orEmpty()
                    val bitrate = obj.get("bitrate")?.asInt ?: 0
                    val score = if (mime.contains("mp4") || mime.contains("m4a")) bitrate + 5000 else bitrate
                    candidates.add(score to url)
                }

                val picked = orderAudioCandidates(candidates, qualityTier).firstOrNull()?.second
                if (!picked.isNullOrBlank() && validateStreamUrl(picked, "MeloMusic/2.0 (Android)")) {
                    return picked
                }
            } catch (_: Exception) {
            }
        }
        return null
    }

    private fun resolveViaInvidious(videoId: String, qualityTier: String): String? {
        for (base in invidiousInstances) {
            try {
                val req = Request.Builder()
                    .url("$base/api/v1/videos/$videoId?fields=adaptiveFormats")
                    .header("User-Agent", "MeloMusic/2.0 (Android)")
                    .header("Accept", "application/json")
                    .build()

                val body = client.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    resp.body?.string()
                } ?: continue

                val root = JsonParser.parseString(body).asJsonObject
                val formats = root.getAsJsonArray("adaptiveFormats") ?: continue
                val candidates = mutableListOf<Pair<Int, String>>()
                for (el in formats) {
                    val obj = el.asJsonObject
                    val type = obj.get("type")?.asString.orEmpty()
                    if (!type.startsWith("audio/")) continue
                    val url = obj.get("url")?.asString?.takeIf { it.startsWith("https://") } ?: continue
                    val bitrate = obj.get("bitrate")?.asString?.toIntOrNull()
                        ?: obj.get("bitrate")?.asInt ?: 0
                    val score = if (type.contains("mp4")) bitrate + 5000 else bitrate
                    candidates.add(score to url)
                }

                val picked = orderAudioCandidates(candidates, qualityTier).firstOrNull()?.second
                if (!picked.isNullOrBlank() && validateStreamUrl(picked, "MeloMusic/2.0 (Android)")) {
                    return picked
                }
            } catch (_: Exception) {
            }
        }
        return null
    }
}
