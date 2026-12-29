// File: app/src/main/java/com/melomusic/app/data/JioSaavnRepository.kt
package com.melomusic.app.data

import android.content.Context
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.melomusic.app.data.local.MeloDatabase
import com.melomusic.app.data.local.SongEntity
import com.melomusic.app.data.network.NetworkQualityHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
import kotlin.math.abs

// -------------------------------------------------------------
// YOUTUBE MUSIC INNERTUBE ENGINE
// -------------------------------------------------------------
data class YTRecommendedTrack(
    val title: String,
    val artist: String,
    val videoId: String
)

data class ArtistAlbumItem(
    val id: String,
    val title: String,
    val year: String,
    val imageUrl: String
)

data class SimilarArtistItem(
    val name: String,
    val imageUrl: String,
    val browseId: String = ""
)

data class ArtistDetailData(
    val name: String,
    val imageUrl: String,
    val subtitle: String,
    val topSongs: List<Song>,
    val albums: List<ArtistAlbumItem>,
    val singlesAndEps: List<ArtistAlbumItem> = emptyList(),
    val similarArtists: List<SimilarArtistItem> = emptyList(),
    val about: String = ""
)

data class YTRadioResult(
    val tracks: List<YTRecommendedTrack>,
    val continuationToken: String?
)

class YouTubeMusicRadioEngine(private val httpClient: OkHttpClient) {
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    private fun getClientContext(): JsonObject {
        val client = JsonObject().apply {
            addProperty("clientName", "WEB_REMIX")
            addProperty("clientVersion", "1.20241009.01.00")
            addProperty("hl", "en")
            addProperty("gl", "IN")
        }
        return JsonObject().apply { add("client", client) }
    }

    suspend fun resolveVideoId(title: String, artist: String, moodHint: String = ""): String? = withContext(Dispatchers.IO) {
        try {
            val cleanTitle = title.replace(Regex("""\s*[(\[{].*?[)\]}]"""), "").trim()
            val cleanArtist = artist.split(",", "&", "/").firstOrNull()?.trim() ?: ""
            val query = "$cleanTitle $cleanArtist $moodHint".trim()

            val payload = JsonObject().apply {
                add("context", getClientContext())
                addProperty("query", query)
                addProperty("params", "Eg-KAQwIARAAGAAgACgAMABqChAEEAMQCRAFEAo%3D")
            }

            val request = Request.Builder()
                .url("https://music.youtube.com/youtubei/v1/search")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .header("Referer", "https://music.youtube.com/")
                .header("Origin", "https://music.youtube.com")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            val response = httpClient.newCall(request).execute()
            val body = response.body?.string() ?: return@withContext null
            val root = JsonParser.parseString(body).asJsonObject

            val contents = root.getAsJsonObject("contents")
                ?.getAsJsonObject("tabbedSearchResultsRenderer")
                ?.getAsJsonArray("tabs")?.get(0)?.asJsonObject
                ?.getAsJsonObject("tabRenderer")
                ?.getAsJsonObject("content")
                ?.getAsJsonObject("sectionListRenderer")
                ?.getAsJsonArray("contents") ?: return@withContext null

            for (i in 0 until contents.size()) {
                val section = contents.get(i).asJsonObject
                val items = section.getAsJsonObject("musicShelfRenderer")?.getAsJsonArray("contents") ?: continue

                for (j in 0 until items.size()) {
                    val item = items.get(j).asJsonObject
                    val playNav = item.getAsJsonObject("musicResponsiveListItemRenderer")
                        ?.getAsJsonObject("overlay")
                        ?.getAsJsonObject("musicItemThumbnailOverlayRenderer")
                        ?.getAsJsonObject("content")
                        ?.getAsJsonObject("musicPlayButtonRenderer")
                        ?.getAsJsonObject("playNavigationEndpoint")

                    val videoId = playNav?.getAsJsonObject("watchEndpoint")?.get("videoId")?.asString
                    if (!videoId.isNullOrBlank()) return@withContext videoId
                }
            }
        } catch (_: Exception) {}
        null
    }

    suspend fun fetchAutomixRadio(videoId: String): YTRadioResult = withContext(Dispatchers.IO) {
        val tracks = mutableListOf<YTRecommendedTrack>()
        var nextContinuation: String? = null

        try {
            val payload = JsonObject().apply {
                add("context", getClientContext())
                addProperty("videoId", videoId)
                addProperty("playlistId", "RDAMVM$videoId")
                addProperty("isAudioOnly", true)
            }

            val request = Request.Builder()
                .url("https://music.youtube.com/youtubei/v1/next")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .header("Referer", "https://music.youtube.com/")
                .header("Origin", "https://music.youtube.com")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            val response = httpClient.newCall(request).execute()
            val body = response.body?.string() ?: return@withContext YTRadioResult(emptyList(), null)
            val root = JsonParser.parseString(body).asJsonObject

            val playlistPanel = root.getAsJsonObject("contents")
                ?.getAsJsonObject("singleColumnMusicWatchNextResultsRenderer")
                ?.getAsJsonObject("tabbedRenderer")
                ?.getAsJsonObject("watchNextTabbedResultsRenderer")
                ?.getAsJsonArray("tabs")?.get(0)?.asJsonObject
                ?.getAsJsonObject("tabRenderer")
                ?.getAsJsonObject("content")
                ?.getAsJsonObject("musicQueueRenderer")
                ?.getAsJsonObject("content")
                ?.getAsJsonObject("playlistPanelRenderer") ?: return@withContext YTRadioResult(emptyList(), null)

            val contents = playlistPanel.getAsJsonArray("contents") ?: return@withContext YTRadioResult(emptyList(), null)

            for (i in 0 until contents.size()) {
                val renderer = contents.get(i).asJsonObject.getAsJsonObject("playlistPanelVideoRenderer") ?: continue
                val vId = renderer.get("videoId")?.asString ?: ""
                if (vId == videoId) continue

                val title = renderer.getAsJsonObject("title")
                    ?.getAsJsonArray("runs")?.get(0)?.asJsonObject?.get("text")?.asString ?: ""
                val artist = renderer.getAsJsonObject("longBylineText")
                    ?.getAsJsonArray("runs")?.get(0)?.asJsonObject?.get("text")?.asString ?: ""

                if (title.isNotBlank() && artist.isNotBlank()) {
                    tracks.add(YTRecommendedTrack(title, artist, vId))
                }
            }

            val continuations = playlistPanel.getAsJsonArray("continuations")
            if (continuations != null && continuations.size() > 0) {
                nextContinuation = continuations.get(0).asJsonObject
                    .getAsJsonObject("nextRadioContinuationData")
                    ?.get("continuation")?.asString
            }
        } catch (_: Exception) {}

        YTRadioResult(tracks, nextContinuation)
    }

    suspend fun fetchContinuation(token: String): YTRadioResult = withContext(Dispatchers.IO) {
        val tracks = mutableListOf<YTRecommendedTrack>()
        var nextContinuation: String? = null

        try {
            val payload = JsonObject().apply {
                add("context", getClientContext())
                addProperty("continuation", token)
            }

            val request = Request.Builder()
                .url("https://music.youtube.com/youtubei/v1/next")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .header("Referer", "https://music.youtube.com/")
                .header("Origin", "https://music.youtube.com")
                .post(payload.toString().toRequestBody(jsonMediaType))
                .build()

            val response = httpClient.newCall(request).execute()
            val body = response.body?.string() ?: return@withContext YTRadioResult(emptyList(), null)
            val root = JsonParser.parseString(body).asJsonObject

            val continuationContents = root.getAsJsonObject("continuationContents")
                ?.getAsJsonObject("playlistPanelContinuation") ?: return@withContext YTRadioResult(emptyList(), null)

            val contents = continuationContents.getAsJsonArray("contents") ?: return@withContext YTRadioResult(emptyList(), null)

            for (i in 0 until contents.size()) {
                val renderer = contents.get(i).asJsonObject.getAsJsonObject("playlistPanelVideoRenderer") ?: continue
                val vId = renderer.get("videoId")?.asString ?: ""
                val title = renderer.getAsJsonObject("title")
                    ?.getAsJsonArray("runs")?.get(0)?.asJsonObject?.get("text")?.asString ?: ""
                val artist = renderer.getAsJsonObject("longBylineText")
                    ?.getAsJsonArray("runs")?.get(0)?.asJsonObject?.get("text")?.asString ?: ""

                if (title.isNotBlank() && artist.isNotBlank()) {
                    tracks.add(YTRecommendedTrack(title, artist, vId))
                }
            }

            val continuations = continuationContents.getAsJsonArray("continuations")
            if (continuations != null && continuations.size() > 0) {
                nextContinuation = continuations.get(0).asJsonObject
                    .getAsJsonObject("nextRadioContinuationData")
                    ?.get("continuation")?.asString
            }
        } catch (_: Exception) {}

        YTRadioResult(tracks, nextContinuation)
    }
}

// -------------------------------------------------------------
// MAIN JIOSAAVN REPOSITORY IMPLEMENTATION
// -------------------------------------------------------------
class JioSaavnRepository(private val context: Context? = null) {

    private val vaultPrefs by lazy {
        context?.getSharedPreferences("melo_vault", Context.MODE_PRIVATE)
    }

    fun clearStreamCache() {
        multiSourceEngine.clearStreamCache()
    }

    private fun applyPreferredBitrate(rawUrl: String): String {
        val qualityPref = vaultPrefs?.getString("pref_streaming_quality", "Data Saver").orEmpty()
        val targetSuffix = when {
            qualityPref.contains("High", ignoreCase = true) || qualityPref.contains("320") -> "_320.mp4"
            qualityPref.contains("Normal", ignoreCase = true) || qualityPref.contains("160") -> "_160.mp4"
            else -> "_96.mp4"
        }
        return rawUrl
            .replace("_96.mp4", targetSuffix)
            .replace("_160.mp4", targetSuffix)
            .replace("_320.mp4", targetSuffix)
            .replace("_96.mp3", targetSuffix.replace(".mp4", ".mp3"))
            .replace("_160.mp3", targetSuffix.replace(".mp4", ".mp3"))
            .replace("_320.mp3", targetSuffix.replace(".mp4", ".mp3"))
    }

    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val ytRadioEngine = YouTubeMusicRadioEngine(client)
    private val multiSourceEngine = MultiSourceMusicEngine(client)
    private val db: MeloDatabase? = context?.let { MeloDatabase.getInstance(it) }

    private val lyricsMemoryCache = mutableMapOf<String, List<LyricLine>>()

    var currentContinuationToken: String? = null
        private set

    suspend fun searchSongs(query: String, page: Int = 1): List<Song> = withContext(Dispatchers.IO) {
        val raw = fetchSaavnSearchPage(query, page)
        val filtered = raw.filter { TrackQualityFilter.isRealSong(it, query) }.toMutableList()
        val seenIds = filtered.mapTo(mutableSetOf()) { it.id }

        if (page == 1) {
            val cleaned = TrackQualityFilter.cleanSearchQuery(query)
            if (filtered.size < 5 && cleaned.isNotBlank() && !cleaned.equals(query, ignoreCase = true)) {
                fetchSaavnSearchPage(cleaned, 1).forEach { song ->
                    if (TrackQualityFilter.isRealSong(song, query) && seenIds.add(song.id)) {
                        filtered.add(song)
                    }
                }
            }
            // Multi-endpoint boost: autocomplete catches songs missed by search.getResults
            if (filtered.size < 14 && query.trim().length >= 2) {
                fetchSaavnAutocompleteSongs(query).forEach { song ->
                    if (TrackQualityFilter.isRealSong(song, query) && seenIds.add(song.id)) {
                        filtered.add(song)
                    }
                }
            }
            // Album expansion for soundtrack/album queries when results are still thin
            if (filtered.size < 10 && query.trim().length >= 3) {
                fetchSaavnTopAlbumSongs(query).forEach { song ->
                    if (TrackQualityFilter.isRealSong(song, query) && seenIds.add(song.id)) {
                        filtered.add(song)
                    }
                }
            }
        }
        filtered
    }

    private suspend fun fetchSaavnSearchPage(query: String, page: Int): List<Song> {
        val list = mutableListOf<Song>()
        try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val url = "https://www.jiosaavn.com/api.php?__call=search.getResults&q=$encodedQuery&p=$page&n=30&_format=json&_marker=0&api_version=4&ctx=web6dot0"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .header("Accept", "application/json")
                .header("Accept-Language", "en-US,en;q=0.9,hi;q=0.8")
                .build()

            val jsonString = client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                response.body?.string()
            } ?: return emptyList()

            val root = JsonParser.parseString(jsonString)
            val resultsArray: JsonArray? = if (root.isJsonObject) {
                val obj = root.asJsonObject
                when {
                    obj.has("results") && obj.get("results").isJsonArray -> obj.getAsJsonArray("results")
                    obj.has("results") && obj.get("results").isJsonObject -> obj.getAsJsonObject("results").getAsJsonArray("songs")
                    obj.has("data") && obj.get("data").isJsonArray -> obj.getAsJsonArray("data")
                    else -> null
                }
            } else if (root.isJsonArray) {
                root.asJsonArray
            } else null

            if (resultsArray != null) {
                for (i in 0 until resultsArray.size()) {
                    val el = resultsArray.get(i)
                    if (!el.isJsonObject) continue
                    val song = parseSongObject(el.asJsonObject)
                    if (song != null) {
                        list.add(song)
                        cacheSongAttributes(song)
                    }
                }
            }
        } catch (_: Exception) {
        }
        return list
    }

    private suspend fun fetchSaavnAutocompleteSongs(query: String): List<Song> {
        val list = mutableListOf<Song>()
        try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = "https://www.jiosaavn.com/api.php?__call=autocomplete.get&query=$encoded&_format=json&_marker=0&api_version=4&ctx=web6dot0"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .header("Accept", "application/json")
                .build()
            val body = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                resp.body?.string()
            } ?: return emptyList()

            val songsData = JsonParser.parseString(body).asJsonObject
                .getAsJsonObject("songs")
                ?.getAsJsonArray("data") ?: return emptyList()

            val ids = mutableListOf<String>()
            for (i in 0 until songsData.size()) {
                songsData.get(i).asJsonObject.get("id")?.asString?.takeIf { it.isNotBlank() }?.let { ids.add(it) }
            }
            if (ids.isEmpty()) return emptyList()

            val detailsUrl = "https://www.jiosaavn.com/api.php?__call=song.getDetails&pids=${ids.joinToString(",")}&_format=json&_marker=0&api_version=4&ctx=web6dot0"
            val detailsReq = Request.Builder()
                .url(detailsUrl)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .header("Accept", "application/json")
                .build()
            val detailsBody = client.newCall(detailsReq).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                resp.body?.string()
            } ?: return emptyList()

            val rootObj = JsonParser.parseString(detailsBody).asJsonObject
            val songsArr = rootObj.getAsJsonArray("songs")
            if (songsArr != null) {
                for (i in 0 until songsArr.size()) {
                    parseSongObject(songsArr.get(i).asJsonObject)?.let {
                        list.add(it)
                        cacheSongAttributes(it)
                    }
                }
            } else {
                for (entry in rootObj.entrySet()) {
                    if (entry.value.isJsonObject) {
                        parseSongObject(entry.value.asJsonObject)?.let {
                            list.add(it)
                            cacheSongAttributes(it)
                        }
                    }
                }
            }
        } catch (_: Exception) {
        }
        return list
    }

    private suspend fun fetchSaavnTopAlbumSongs(query: String): List<Song> {
        val list = mutableListOf<Song>()
        try {
            val encoded = URLEncoder.encode(query, "UTF-8")
            val albumSearchUrl = "https://www.jiosaavn.com/api.php?__call=search.getAlbumResults&q=$encoded&p=1&n=3&_format=json&_marker=0&api_version=4&ctx=web6dot0"
            val req = Request.Builder()
                .url(albumSearchUrl)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .header("Accept", "application/json")
                .build()
            val body = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                resp.body?.string()
            } ?: return emptyList()

            val albums = JsonParser.parseString(body).asJsonObject.getAsJsonArray("results") ?: return emptyList()
            val topAlbumId = albums.firstOrNull()?.asJsonObject?.get("id")?.asString ?: return emptyList()

            val albumDetailsUrl = "https://www.jiosaavn.com/api.php?__call=content.getAlbumDetails&albumid=$topAlbumId&_format=json&_marker=0&api_version=4&ctx=web6dot0"
            val detailsReq = Request.Builder()
                .url(albumDetailsUrl)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .header("Accept", "application/json")
                .build()
            val detailsBody = client.newCall(detailsReq).execute().use { resp ->
                if (!resp.isSuccessful) return emptyList()
                resp.body?.string()
            } ?: return emptyList()

            val albumObj = JsonParser.parseString(detailsBody).asJsonObject
            val songsArr = albumObj.getAsJsonArray("list") ?: albumObj.getAsJsonArray("songs") ?: return emptyList()
            for (i in 0 until songsArr.size()) {
                val el = songsArr.get(i)
                if (!el.isJsonObject) continue
                parseSongObject(el.asJsonObject)?.let {
                    list.add(it)
                    cacheSongAttributes(it)
                }
            }
        } catch (_: Exception) {
        }
        return list
    }

    /**
     * Unified search with YouTube Music as primary source and JioSaavn as fallback.
     * Filters out ringtones/caller tunes/non-song junk and deduplicates smartly.
     */
    suspend fun searchSongsUnified(
        query: String,
        page: Int = 1,
        sourceFilter: String = "ALL"
    ): List<Song> = withContext(Dispatchers.IO) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return@withContext emptyList()

        val filter = sourceFilter.uppercase()
        if (filter == "YTMUSIC") {
            return@withContext TrackQualityFilter.mergeAndRank(
                multiSourceEngine.searchYouTubeMusic(trimmed, limit = 30),
                trimmed,
                maxResults = 40
            )
        }
        if (filter == "HIFI" || filter == "JIOSAAVN") {
            return@withContext TrackQualityFilter.mergeAndRank(searchSongs(trimmed, page), trimmed, maxResults = 40)
        }

        // Pagination pages > 1 append deeper JioSaavn fallback results cleanly
        if (page > 1) {
            return@withContext TrackQualityFilter.mergeAndRank(searchSongs(trimmed, page), trimmed, maxResults = 35)
        }

        coroutineScope {
            val ytmDeferred = async { runCatching { multiSourceEngine.searchYouTubeMusic(trimmed, limit = 30) }.getOrDefault(emptyList()) }
            val saavnDeferred = async { runCatching { searchSongs(trimmed, 1) }.getOrDefault(emptyList()) }

            val ytmTracks = ytmDeferred.await()
            val saavnTracks = saavnDeferred.await()

            val pool = mutableListOf<Song>()
            pool.addAll(ytmTracks)
            pool.addAll(saavnTracks)

            TrackQualityFilter.mergeAndRank(pool, trimmed, maxResults = 55)
        }
    }

    suspend fun getRadioRecommendations(
        seedSong: Song,
        moodHint: String = "",
        extraExcludeIds: Set<String> = emptySet(),
        extraExcludeTitles: Set<String> = emptySet()
    ): List<Song> = withContext(Dispatchers.IO) {
        val pool = mutableListOf<Song>()
        val seenTrackIds = mutableSetOf(seedSong.id).apply { addAll(extraExcludeIds) }

        val seedFingerprint = normalizeTitle(seedSong.title)
        val seenFingerprints = mutableSetOf<String>().apply {
            add(seedFingerprint)
            extraExcludeTitles.mapNotNull { normalizeTitle(it).takeIf(String::isNotBlank) }.forEach(::add)
        }

        // 1. YouTube Music Automix ("RDAMVM" algorithm) — primary source directly
        try {
            val ytVideoId = ytRadioEngine.resolveVideoId(seedSong.title, seedSong.artist, moodHint)
            if (!ytVideoId.isNullOrBlank()) {
                val radioResult = ytRadioEngine.fetchAutomixRadio(ytVideoId)
                currentContinuationToken = radioResult.continuationToken

                for (ytTrack in radioResult.tracks) {
                    if (pool.size >= 25) break
                    if (ytTrack.videoId.isBlank()) continue
                    val ytmSong = Song(
                        id = "ytm_${ytTrack.videoId}",
                        title = TrackQualityFilter.cleanDisplayTitle(ytTrack.title),
                        artist = ytTrack.artist.replace(" - Topic", "").trim(),
                        album = "YouTube Music",
                        thumbnailUrl = "https://i.ytimg.com/vi/${ytTrack.videoId}/hqdefault.jpg",
                        durationText = "3:30",
                        encryptedMediaUrl = "",
                        language = "global",
                        mediaUrl = "ytm://${ytTrack.videoId}",
                        source = "ytmusic"
                    )
                    if (TrackQualityFilter.isRealSong(ytmSong) &&
                        shouldAcceptCandidate(ytmSong, seedFingerprint, seenTrackIds, seenFingerprints)
                    ) {
                        pool.add(ytmSong)
                    }
                }
            }
        } catch (_: Exception) {}

        // 2. JioSaavn WebRadio Entity Station fallback
        if (pool.size < 12) {
            val stationTracks = fetchStationRadio(seedSong.id)
            for (track in stationTracks) {
                if (shouldAcceptCandidate(track, seedFingerprint, seenTrackIds, seenFingerprints)) {
                    pool.add(track)
                    cacheSongAttributes(track)
                }
            }
        }

        // 3. Fallback to reco.getreco endpoint
        if (pool.size < 15) {
            try {
                val recoUrl = "https://www.jiosaavn.com/api.php?__call=reco.getreco&pid=${seedSong.id}&_format=json&_marker=0&api_version=4&ctx=web6dot0"
                val request = Request.Builder().url(recoUrl).header("User-Agent", "Mozilla/5.0").build()
                val response = client.newCall(request).execute()
                val jsonString = response.body?.string() ?: ""
                if (jsonString.startsWith("[")) {
                    val array = JsonParser.parseString(jsonString).asJsonArray
                    for (i in 0 until array.size()) {
                        val song = parseSongObject(array.get(i).asJsonObject)
                        if (song != null && shouldAcceptCandidate(song, seedFingerprint, seenTrackIds, seenFingerprints)) {
                            pool.add(song)
                            cacheSongAttributes(song)
                        }
                    }
                }
            } catch (_: Exception) {}
        }

        // 4. Local Room acoustic profile matching
        if (db != null && pool.size < 15) {
            val seedEntity = db.songDao().getSongById(songId = seedSong.id)
            val seedBpm = seedEntity?.bpm ?: estimateBpm(seedSong.title, seedSong.album, durationStr = seedSong.durationText)
            val seedEnergy = seedEntity?.energyScore ?: estimateEnergy(seedSong.title)
            val seedYearInt: Int = seedEntity?.year?.toIntOrNull()
                ?: (seedSong.year as String?)?.toIntOrNull()
                ?: estimateYear(seedSong.title, seedSong.artist, seedSong.album)
            val seedLangStr: String = (seedEntity?.language ?: (seedSong.language as String?).orEmpty()).ifBlank { "hindi" }

            val localAcoustic = db.songDao().getSongsByAcousticProfile(
                minBpm = (seedBpm - 20).coerceAtLeast(60),
                maxBpm = (seedBpm + 20).coerceAtMost(180),
                targetEnergy = seedEnergy,
                language = seedLangStr,
                seedYear = seedYearInt,
                limit = 15
            )
            for (neighbor in localAcoustic) {
                val song = neighbor.toSong()
                if (shouldAcceptCandidate(song, seedFingerprint, seenTrackIds, seenFingerprints)) {
                    pool.add(song)
                }
            }
        }

        // 5. Sliding-window artist dispersion (Max 2 songs per artist, 4-track spacing)
        val finalizedQueue = mutableListOf<Song>()
        val artistAppearanceCount = mutableMapOf<String, Int>()
        val recentArtistsWindow = ArrayDeque<String>(4)

        for (candidate in pool) {
            val allArtists = extractAllArtistTokens(candidate.artist)
            val primaryArtist = allArtists.firstOrNull() ?: "unknown"

            if (allArtists.any { artistAppearanceCount.getOrDefault(it, 0) >= 2 }) continue
            if (recentArtistsWindow.contains(primaryArtist)) continue

            allArtists.forEach { artist ->
                artistAppearanceCount[artist] = artistAppearanceCount.getOrDefault(artist, 0) + 1
            }

            recentArtistsWindow.addLast(primaryArtist)
            if (recentArtistsWindow.size > 4) recentArtistsWindow.removeFirst()

            finalizedQueue.add(candidate)
            if (finalizedQueue.size >= 25) break
        }

        finalizedQueue
    }

    suspend fun getNextEndlessBatch(
        seedSong: Song? = null,
        excludeIds: Set<String> = emptySet(),
        excludeTitles: Set<String> = emptySet()
    ): List<Song> = withContext(Dispatchers.IO) {
        val pool = mutableListOf<Song>()
        val seenTrackIds = excludeIds.toMutableSet()
        seedSong?.id?.let { seenTrackIds.add(it) }
        val seedFingerprint = seedSong?.title?.let { normalizeTitle(it) }.orEmpty()
        val seenFingerprints = mutableSetOf<String>().apply {
            if (seedFingerprint.isNotBlank()) add(seedFingerprint)
            excludeTitles.mapNotNull { normalizeTitle(it).takeIf(String::isNotBlank) }.forEach(::add)
        }

        // 1. Continue YouTube Music Automix continuation chain (directly, zero lossy search drop!)
        val token = currentContinuationToken
        if (!token.isNullOrBlank()) {
            val result = runCatching { ytRadioEngine.fetchContinuation(token) }.getOrNull()
            if (result != null) {
                currentContinuationToken = result.continuationToken
                for (ytTrack in result.tracks) {
                    if (pool.size >= 20) break
                    if (ytTrack.videoId.isBlank()) continue
                    val ytmSong = Song(
                        id = "ytm_${ytTrack.videoId}",
                        title = TrackQualityFilter.cleanDisplayTitle(ytTrack.title),
                        artist = ytTrack.artist.replace(" - Topic", "").trim(),
                        album = "YouTube Music",
                        thumbnailUrl = "https://i.ytimg.com/vi/${ytTrack.videoId}/hqdefault.jpg",
                        durationText = "3:30",
                        encryptedMediaUrl = "",
                        language = "global",
                        mediaUrl = "ytm://${ytTrack.videoId}",
                        source = "ytmusic"
                    )
                    if (TrackQualityFilter.isRealSong(ytmSong) &&
                        shouldAcceptCandidate(ytmSong, seedFingerprint, seenTrackIds, seenFingerprints)
                    ) {
                        pool.add(ytmSong)
                    }
                }
            } else {
                currentContinuationToken = null
            }
        }

        // 2. If continuation ran out or returned too few unseen tracks, re-seed fresh radio from latest song!
        if (pool.size < 8 && seedSong != null) {
            val fresh = getRadioRecommendations(
                seedSong = seedSong,
                moodHint = "auto-endless",
                extraExcludeIds = seenTrackIds,
                extraExcludeTitles = seenFingerprints
            )
            for (song in fresh) {
                if (shouldAcceptCandidate(song, seedFingerprint, seenTrackIds, seenFingerprints)) {
                    pool.add(song)
                }
                if (pool.size >= 20) break
            }
        }

        pool
    }

    private fun shouldAcceptCandidate(
        candidate: Song,
        seedFingerprint: String,
        seenTrackIds: MutableSet<String>,
        seenFingerprints: MutableSet<String>
    ): Boolean {
        if (!seenTrackIds.add(candidate.id)) return false

        val candidateFingerprint = normalizeTitle(candidate.title)
        if (candidateFingerprint.isBlank()) return false

        if (candidateFingerprint == seedFingerprint || seenFingerprints.contains(candidateFingerprint)) {
            return false
        }

        if (areTitlesSubstantiallyIdentical(candidateFingerprint, seedFingerprint)) {
            return false
        }

        if (seenFingerprints.any { areTitlesSubstantiallyIdentical(candidateFingerprint, it) }) {
            return false
        }

        seenFingerprints.add(candidateFingerprint)
        return true
    }

    private fun normalizeTitle(rawTitle: String): String {
        return rawTitle.lowercase()
            .replace(Regex("""\s*[(\[{].*?[)\]}]"""), "")
            .replace(Regex("""(?i)\b(from\s+".*?"|from\s+'.*?'|from\s+.*|feat.*|ft.*|solo|duet|remix|version|remastered|classic|original|soundtrack|audio|video)\b"""), "")
            .replace(Regex("""[^a-z0-9\s]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun areTitlesSubstantiallyIdentical(t1: String, t2: String): Boolean {
        if (t1 == t2) return true
        val words1 = t1.split(" ").filter { it.length > 2 }.toSet()
        val words2 = t2.split(" ").filter { it.length > 2 }.toSet()
        if (words1.isEmpty() || words2.isEmpty()) return false

        val overlap = words1.intersect(words2).size
        val minCount = minOf(words1.size, words2.size)
        return (overlap.toFloat() / minCount.toFloat()) >= 0.60f
    }

    private fun extractAllArtistTokens(artistString: String): List<String> {
        return artistString.lowercase()
            .split(",", "&", "/", "feat.", "ft.", "and", ";")
            .map { it.trim() }
            .filter { it.length > 2 }
    }

    private fun estimateYear(title: String, artist: String, album: String): Int {
        val text = "$title $artist $album".lowercase()
        return when {
            text.contains("mukesh") || text.contains("kishore") || text.contains("rafi") || text.contains("lata") -> 1978
            text.contains("kumar sanu") || text.contains("udit narayan") || text.contains("alka yagnik") -> 1998
            text.contains("honey singh") || text.contains("badshah") || text.contains("paradox") || text.contains("mc stan") -> 2023
            else -> 2020
        }
    }

    private fun fetchStationRadio(songId: String): List<Song> {
        val tracks = mutableListOf<Song>()
        try {
            val createUrl = "https://www.jiosaavn.com/api.php?__call=webradio.createEntityStation&entity_id=[%22$songId%22]&entity_type=queue&_format=json&_marker=0&api_version=4&ctx=web6dot0"
            val req1 = Request.Builder().url(createUrl).header("User-Agent", "Mozilla/5.0").build()
            val res1 = client.newCall(req1).execute()
            val json1 = res1.body?.string() ?: ""
            val stationId = JsonParser.parseString(json1).asJsonObject.get("stationid")?.asString ?: return emptyList()

            val getSongsUrl = "https://www.jiosaavn.com/api.php?__call=webradio.getSong&stationid=$stationId&k=20&next=1&_format=json&_marker=0&api_version=4&ctx=web6dot0"
            val req2 = Request.Builder().url(getSongsUrl).header("User-Agent", "Mozilla/5.0").build()
            val res2 = client.newCall(req2).execute()
            val json2 = res2.body?.string() ?: ""
            val root = JsonParser.parseString(json2).asJsonObject

            for (key in root.keySet()) {
                val element = root.get(key)
                if (element != null && element.isJsonObject) {
                    val obj = element.asJsonObject
                    if (obj.has("song") || obj.has("title")) {
                        val parsed = parseSongObject(obj)
                        if (parsed != null) tracks.add(parsed)
                    }
                }
            }
        } catch (_: Exception) {}
        return tracks
    }

    suspend fun getStreamUrl(song: Song): String? = withContext(Dispatchers.IO) {
        if (!song.localPath.isNullOrBlank()) return@withContext song.localPath

        val userPrefQuality = context?.getSharedPreferences("melo_vault", Context.MODE_PRIVATE)
            ?.getString("pref_streaming_quality", "Data Saver") ?: "Data Saver"

        val qualityTier = when {
            userPrefQuality.contains("High", ignoreCase = true) || userPrefQuality.contains("320") -> "high"
            userPrefQuality.contains("Normal", ignoreCase = true) || userPrefQuality.contains("160") -> "normal"
            else -> "low"
        }

        // 1. YouTube Music track (PRIMARY -> fall back to JioSaavn only if YT Music fails)
        if (song.id.startsWith("ytm_") || song.source == "ytmusic") {
            val videoId = song.id.removePrefix("ytm_").ifBlank {
                song.mediaUrl?.removePrefix("ytm://").orEmpty()
            }
            if (videoId.isNotBlank()) {
                multiSourceEngine.resolveYouTubeStreamUrl(videoId, qualityTier)?.let { return@withContext it }
            }
            // Fallback to JioSaavn when YT Music stream cannot be resolved
            val saavnFallback = runCatching {
                val targetFp = TrackQualityFilter.fingerprint(song)
                fetchSaavnSearchPage("${song.title} ${song.artist}", 1).firstOrNull { candidate ->
                    TrackQualityFilter.fingerprint(candidate) == targetFp &&
                        !candidate.encryptedMediaUrl.isNullOrBlank()
                }
            }.getOrNull()
            if (saavnFallback != null) {
                getRemoteDecryptedUrl(saavnFallback)?.let { return@withContext applyPreferredBitrate(it) }
            }
            return@withContext null
        }

        // 2. Direct non-encrypted mediaUrl fallback if already populated
        if (song.encryptedMediaUrl.isNullOrBlank() && !song.mediaUrl.isNullOrBlank() && song.mediaUrl.startsWith("https://")) {
            return@withContext song.mediaUrl
        }

        val cached = db?.songDao()?.getSongById(song.id)
        if (cached != null) {
            val baseCachedUrl = cached.streamUrl320?.takeIf { it.isNotBlank() }
                ?: cached.streamUrl160?.takeIf { it.isNotBlank() }
            if (baseCachedUrl != null) {
                return@withContext applyPreferredBitrate(baseCachedUrl)
            }
        }

        val decryptedUrl = getRemoteDecryptedUrl(song)
        if (decryptedUrl != null) {
            val url320 = decryptedUrl.replace("_96.mp4", "_320.mp4").replace("_160.mp4", "_320.mp4")
            val url160 = decryptedUrl.replace("_96.mp4", "_160.mp4").replace("_320.mp4", "_160.mp4")
            val url96 = decryptedUrl.replace("_320.mp4", "_96.mp4").replace("_160.mp4", "_96.mp4")

            val safeYear = (song.year as String?).orEmpty().ifBlank {
                estimateYear(song.title, song.artist, song.album).toString()
            }
            val safeLang = (song.language as String?).orEmpty().ifBlank { "hindi" }

            db?.songDao()?.insertOrUpdateSong(
                SongEntity(
                    id = song.id,
                    title = song.title,
                    artist = song.artist,
                    album = song.album,
                    thumbnailUrl = song.thumbnailUrl,
                    durationText = song.durationText,
                    encryptedMediaUrl = song.encryptedMediaUrl.orEmpty(),
                    localPath = song.localPath,
                    streamUrl320 = url320,
                    streamUrl160 = url160,
                    bpm = estimateBpm(song.title, song.album, song.durationText),
                    energyScore = estimateEnergy(song.title),
                    year = safeYear,
                    language = safeLang
                )
            )

            return@withContext when (qualityTier) {
                "high" -> url320
                "normal" -> url160
                else -> url96
            }
        }

        // 4. Automatic cross-source fallback: JioSaavn failed -> resolve via YouTube Music
        val fallbackYt = runCatching {
            multiSourceEngine.searchYouTubeMusic("${song.title} ${song.artist}", limit = 3)
                .firstOrNull { TrackQualityFilter.isRealSong(it, song.title) }
        }.getOrNull()
        if (fallbackYt != null) {
            val videoId = fallbackYt.id.removePrefix("ytm_")
            multiSourceEngine.resolveYouTubeStreamUrl(videoId, qualityTier)?.let { return@withContext it }
        }
        null
    }

    /**
     * Resolves a verified stream URL for a specific download bitrate (320, 160, or 96 kbps),
     * falling back gracefully if the requested bitrate is unavailable on the CDN.
     */
    suspend fun getStreamUrlForDownloadQuality(song: Song, bitrateKbps: Int): String? = withContext(Dispatchers.IO) {
        if (song.id.startsWith("ytm_") || song.source == "ytmusic") {
            val videoId = song.id.removePrefix("ytm_").ifBlank {
                song.mediaUrl?.removePrefix("ytm://").orEmpty()
            }
            if (videoId.isNotBlank()) {
                multiSourceEngine.resolveYouTubeStreamUrl(
                    videoId = videoId,
                    preferHighQuality = bitrateKbps >= 160
                )?.let { return@withContext it }
            }
        }
        val cached = db?.songDao()?.getSongById(song.id)
        val baseUrl = cached?.streamUrl320?.takeIf { it.isNotBlank() }
            ?: cached?.streamUrl160?.takeIf { it.isNotBlank() }
            ?: getRemoteDecryptedUrl(song)
            ?: return@withContext null

        val candidateBitrates = when (bitrateKbps) {
            320 -> listOf(320, 160, 96)
            160 -> listOf(160, 96)
            else -> listOf(96, 160)
        }

        for (rate in candidateBitrates) {
            val candidateUrl = baseUrl
                .replace("_320.mp4", "_${rate}.mp4")
                .replace("_160.mp4", "_${rate}.mp4")
                .replace("_96.mp4", "_${rate}.mp4")
                .replace("_320.mp3", "_${rate}.mp3")
                .replace("_160.mp3", "_${rate}.mp3")
                .replace("_96.mp3", "_${rate}.mp3")

            val reachable = runCatching {
                val headReq = Request.Builder()
                    .url(candidateUrl)
                    .head()
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                    .build()
                client.newCall(headReq).execute().use { it.isSuccessful }
            }.getOrDefault(false)

            if (reachable) return@withContext candidateUrl
        }
        baseUrl
    }

    /**
     * Fetches curated tracks for a Browse Sonic Realm by running multiple targeted queries
     * in parallel, deduplicating, and filtering out off-topic devotional/spam uploads.
     */
    suspend fun searchRealmSongs(
        queries: List<String>,
        excludeDevotional: Boolean = true
    ): List<Song> = withContext(Dispatchers.IO) {
        val spamTokens = listOf(
            "bhajan", "aarti", "arti ", "arti(", "chalisa", "mantra", "stotra",
            "kirtan", "bhakti", "hanuman", "gayatri", "mata rani", "shri krishna",
            "shiv tandav", "ganesh", "navratri", "ringtone", "karaoke", "dialogue"
        )
        val perQueryLists = coroutineScope {
            queries.shuffled().map { q ->
                async {
                    val ytmList = runCatching {
                        multiSourceEngine.searchYouTubeMusic(q, limit = 16)
                    }.getOrDefault(emptyList())
                    val randomPage = (1..2).random()
                    val primary = searchSongs(q, page = randomPage)
                    val saavnList = if (primary.isNotEmpty()) primary else searchSongs(q, page = 1)
                    ytmList + saavnList
                }
            }.awaitAll()
        }
        val merged = mutableListOf<Song>()
        val seenIds = mutableSetOf<String>()
        val seenTitles = mutableSetOf<String>()
        val maxLen = perQueryLists.maxOfOrNull { it.size } ?: 0

        for (i in 0 until maxLen) {
            for (list in perQueryLists) {
                val song = list.getOrNull(i) ?: continue
                if (!TrackQualityFilter.isRealSong(song)) continue
                if (!seenIds.add(song.id)) continue
                val normTitle = normalizeTitle(song.title)
                if (normTitle.isNotBlank() && !seenTitles.add(normTitle)) continue
                if (excludeDevotional) {
                    val combined = "${song.title} ${song.album} ${song.artist}".lowercase()
                    if (spamTokens.any { combined.contains(it) }) continue
                }
                merged.add(song)
            }
        }
        merged.shuffled()
    }

    @Suppress("GetInstance")
    fun getRemoteDecryptedUrl(song: Song): String? {
        val enc = song.encryptedMediaUrl.orEmpty().trim()
        if (enc.isBlank()) return null
        return try {
            val key = "38346591".toByteArray(Charsets.UTF_8)
            val secretKey = SecretKeySpec(key, "DES")
            val cipher = Cipher.getInstance("DES/ECB/PKCS5Padding")
            cipher.init(Cipher.DECRYPT_MODE, secretKey)
            val decoded = android.util.Base64.decode(enc, android.util.Base64.DEFAULT)
            val decryptedBytes = cipher.doFinal(decoded)
            val httpsUrl = String(decryptedBytes, Charsets.UTF_8).replace("http://", "https://")
            applyPreferredBitrate(httpsUrl)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private suspend fun cacheSongAttributes(song: Song) {
        if (db == null) return
        val existing = db.songDao().getSongById(song.id)
        if (existing == null) {
            val safeYear = (song.year as String?).orEmpty().ifBlank {
                estimateYear(song.title, song.artist, song.album).toString()
            }
            val safeLang = (song.language as String?).orEmpty().ifBlank { "hindi" }

            db.songDao().insertOrUpdateSong(
                SongEntity(
                    id = song.id,
                    title = song.title,
                    artist = song.artist,
                    album = song.album,
                    thumbnailUrl = song.thumbnailUrl,
                    durationText = song.durationText,
                    encryptedMediaUrl = song.encryptedMediaUrl.orEmpty(),
                    bpm = estimateBpm(song.title, song.album, song.durationText),
                    energyScore = estimateEnergy(song.title),
                    year = safeYear,
                    language = safeLang
                )
            )
        }
    }

    private fun estimateBpm(title: String, album: String, durationStr: String): Int {
        val lower = "$title $album".lowercase()
        return when {
            lower.contains("remix") || lower.contains("club") || lower.contains("edm") || lower.contains("glory") -> 128
            lower.contains("lofi") || lower.contains("chill") || lower.contains("unplugged") -> 85
            lower.contains("sad") || lower.contains("acoustic") || lower.contains("slow") -> 75
            lower.contains("party") || lower.contains("dance") || lower.contains("bhangra") -> 132
            else -> {
                val dur = durationStr.toIntOrNull() ?: 210
                if (dur > 300) 88 else 115
            }
        }
    }

    private fun estimateEnergy(title: String): Float {
        val lower = title.lowercase()
        return when {
            lower.contains("remix") || lower.contains("dance") || lower.contains("bass") || lower.contains("glory") -> 0.88f
            lower.contains("unplugged") || lower.contains("acoustic") || lower.contains("piano") -> 0.28f
            lower.contains("lofi") || lower.contains("sleep") || lower.contains("relax") -> 0.18f
            else -> 0.60f
        }
    }

    private fun parseSongObject(obj: JsonObject): Song? {
        val id = obj.get("id")?.asString ?: return null
        val moreInfo = if (obj.has("more_info") && obj.get("more_info").isJsonObject) obj.getAsJsonObject("more_info") else null
        val rawTitle = obj.get("song")?.asString
            ?: obj.get("title")?.asString
            ?: moreInfo?.get("song")?.asString
            ?: "Unknown Track"
        val title = cleanHtmlEntities(rawTitle)

        val rawArtist = moreInfo?.get("primary_artists")?.asString
            ?: moreInfo?.get("singers")?.asString
            ?: obj.get("primary_artists")?.asString
            ?: obj.get("singers")?.asString
            ?: obj.get("subtitle")?.asString
            ?: "Unknown Artist"
        val artist = cleanHtmlEntities(rawArtist)

        val rawAlbum = moreInfo?.get("album")?.asString
            ?: obj.get("album")?.asString
            ?: "Single"
        val album = cleanHtmlEntities(rawAlbum)

        val rawImage = obj.get("image")?.asString ?: moreInfo?.get("image")?.asString ?: ""
        val useHighRes = context?.getSharedPreferences("melo_vault", Context.MODE_PRIVATE)
            ?.getBoolean("pref_high_res_art", true) ?: true

        val targetRes = if (useHighRes) "500x500" else "150x150"
        val highResImage = rawImage
            .replace("50x50", targetRes)
            .replace("150x150", targetRes)
            .replace("http://", "https://")

        val duration = moreInfo?.get("duration")?.asString ?: obj.get("duration")?.asString ?: "210"
        val encryptedMediaUrl = moreInfo?.get("encrypted_media_url")?.asString
            ?: obj.get("encrypted_media_url")?.asString
            ?: ""

        val year = obj.get("year")?.asString ?: moreInfo?.get("year")?.asString ?: ""
        val language = obj.get("language")?.asString ?: moreInfo?.get("language")?.asString ?: "hindi"

        return Song(
            id = id,
            title = title,
            artist = artist,
            album = album,
            thumbnailUrl = highResImage,
            durationText = duration,
            encryptedMediaUrl = encryptedMediaUrl,
            localPath = null,
            year = year,
            language = language
        )
    }

    // =========================================================================
    // PRECISION SYNCED LYRICS ENGINE
    // =========================================================================

    suspend fun getSyncedLyrics(title: String, artist: String): List<LyricLine> = withContext(Dispatchers.IO) {
        val dummySong = Song(
            id = "${title}_${artist}".hashCode().toString(),
            title = title,
            artist = artist,
            album = "",
            thumbnailUrl = "",
            durationText = "210",
            encryptedMediaUrl = ""
        )
        getSyncedLyrics(dummySong)
    }

    suspend fun getSyncedLyrics(song: Song): List<LyricLine> = withContext(Dispatchers.IO) {
        lyricsMemoryCache[song.id]?.let { return@withContext it }

        val cleanTitle = cleanTitleForLyrics(song.title)
        val cleanArtist = cleanArtistForLyrics(song.artist)
        val durationSec = parseDurationSeconds(song.durationText)
        val isPlaceholderDuration = song.durationText.trim() == "3:30" || song.durationText.trim() == "210"
        val effectiveDurationSec = if (isPlaceholderDuration) 0 else durationSec
        val isYtmTrack = song.id.startsWith("ytm_") || song.source == "ytmusic"

        // Helper: detect half/truncated lyrics (too few lines or ends far before track end)
        fun isLikelyIncomplete(lines: List<LyricLine>): Boolean {
            if (lines.size < 10) return true
            val syncedTimes = lines.filter { it.time >= 0f }.map { it.time }
            if (syncedTimes.isNotEmpty() && effectiveDurationSec > 90) {
                val lastTs = syncedTimes.maxOrNull() ?: 0f
                if (lastTs < effectiveDurationSec * 0.55f) return true
            }
            return false
        }

        // 1. Try YouTube Music native lyrics first for YT Music tracks
        val ytmLyrics = if (isYtmTrack) {
            val videoId = song.id.removePrefix("ytm_").ifBlank {
                song.mediaUrl?.removePrefix("ytm://").orEmpty()
            }
            if (videoId.isNotBlank()) fetchYouTubeMusicLyrics(videoId) else emptyList()
        } else {
            emptyList()
        }

        if (ytmLyrics.any { it.time >= 0f } && !isLikelyIncomplete(ytmLyrics)) {
            lyricsMemoryCache[song.id] = ytmLyrics
            return@withContext ytmLyrics
        }

        // 2. Try LRCLIB exact match (synced lyrics preferred)
        var bestSynced: List<LyricLine> = emptyList()
        var bestPlain: List<LyricLine> = ytmLyrics

        val exact = fetchLrclibExact(cleanTitle, cleanArtist, effectiveDurationSec)
        if (exact.any { it.time >= 0f }) {
            if (!isLikelyIncomplete(exact)) {
                lyricsMemoryCache[song.id] = exact
                return@withContext exact
            }
            bestSynced = exact
        } else if (exact.size > bestPlain.size) {
            bestPlain = exact
        }

        // 3. Try LRCLIB smart fuzzy search (handles missing/different durations & composite credits)
        val fuzzy = fetchLrclibFuzzy(cleanTitle, cleanArtist, effectiveDurationSec)
        if (fuzzy.any { it.time >= 0f }) {
            if (!isLikelyIncomplete(fuzzy) || fuzzy.size > bestSynced.size) {
                bestSynced = fuzzy
            }
        } else if (fuzzy.size > bestPlain.size) {
            bestPlain = fuzzy
        }

        // 4. Try title-only LRCLIB search if still empty or incomplete
        if ((bestSynced.isEmpty() || isLikelyIncomplete(bestSynced)) && cleanTitle.length >= 3) {
            val titleOnly = fetchLrclibFuzzy(cleanTitle, "", effectiveDurationSec)
            if (titleOnly.any { it.time >= 0f }) {
                if (!isLikelyIncomplete(titleOnly) || titleOnly.size > bestSynced.size) {
                    bestSynced = titleOnly
                }
            } else if (titleOnly.size > bestPlain.size) {
                bestPlain = titleOnly
            }
        }

        // If we have complete synced lyrics, return them right away
        if (bestSynced.isNotEmpty() && !isLikelyIncomplete(bestSynced)) {
            lyricsMemoryCache[song.id] = bestSynced
            return@withContext bestSynced
        }

        // 5. Fallback to JioSaavn native lyrics (for JioSaavn IDs directly OR via quick ID lookup for ytm_ tracks)
        if (bestPlain.size < 12) {
            val saavnId = if (!isYtmTrack) {
                song.id
            } else {
                runCatching {
                    fetchSaavnSearchPage("$cleanTitle $cleanArtist".trim(), 1)
                        .firstOrNull { TrackQualityFilter.isRealSong(it, cleanTitle) }?.id
                }.getOrNull().orEmpty()
            }
            if (saavnId.isNotBlank()) {
                val saavnLyrics = fetchJioSaavnNativeLyrics(saavnId)
                if (saavnLyrics.size > bestPlain.size) {
                    bestPlain = saavnLyrics
                }
            }
        }

        // 6. Final fallback: lyrics.ovh plain lyrics
        if (bestPlain.size < 12 && cleanTitle.isNotBlank() && cleanArtist.isNotBlank()) {
            val ovhLyrics = fetchLyricsOvh(cleanTitle, cleanArtist)
            if (ovhLyrics.size > bestPlain.size) {
                bestPlain = ovhLyrics
            }
        }

        // Pick best complete lyrics: prefer full plain over a truncated half-song synced file
        val result = when {
            bestSynced.isNotEmpty() && !isLikelyIncomplete(bestSynced) -> bestSynced
            bestPlain.size >= bestSynced.size + 6 -> bestPlain
            bestSynced.isNotEmpty() -> bestSynced
            else -> bestPlain
        }

        if (result.isNotEmpty()) {
            lyricsMemoryCache[song.id] = result
        }

        result
    }

    private fun fetchYouTubeMusicLyrics(videoId: String): List<LyricLine> {
        return try {
            val clientContext = JsonObject().apply {
                add("client", JsonObject().apply {
                    addProperty("clientName", "WEB_REMIX")
                    addProperty("clientVersion", "1.20260213.01.00")
                    addProperty("hl", "en")
                    addProperty("gl", "IN")
                })
            }

            // Step A: call /next to get the Lyrics tab browseId
            val nextPayload = JsonObject().apply {
                add("context", clientContext)
                addProperty("videoId", videoId)
            }
            val nextReq = Request.Builder()
                .url("https://music.youtube.com/youtubei/v1/next?prettyPrint=false")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:140.0) Gecko/20100101 Firefox/140.0")
                .header("Content-Type", "application/json")
                .header("X-YouTube-Client-Name", "67")
                .header("X-YouTube-Client-Version", "1.20260213.01.00")
                .header("Origin", "https://music.youtube.com")
                .header("Referer", "https://music.youtube.com/")
                .post(nextPayload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            val nextBody = client.newCall(nextReq).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body?.string()
            } ?: return emptyList()

            val nextRoot = JsonParser.parseString(nextBody).asJsonObject
            val tabs = nextRoot.getAsJsonObject("contents")
                ?.getAsJsonObject("singleColumnMusicWatchNextResultsRenderer")
                ?.getAsJsonObject("tabbedRenderer")
                ?.getAsJsonObject("watchNextTabbedResultsRenderer")
                ?.getAsJsonArray("tabs") ?: return emptyList()

            var lyricsBrowseId: String? = null
            for (i in 0 until tabs.size()) {
                val tab = tabs[i].asJsonObject.getAsJsonObject("tabRenderer") ?: continue
                val title = tab.get("title")?.asString.orEmpty()
                if (title.equals("Lyrics", ignoreCase = true)) {
                    lyricsBrowseId = tab.getAsJsonObject("endpoint")
                        ?.getAsJsonObject("browseEndpoint")
                        ?.get("browseId")?.asString
                    break
                }
            }
            if (lyricsBrowseId.isNullOrBlank()) return emptyList()

            // Step B: call /browse with the Lyrics browseId
            val browsePayload = JsonObject().apply {
                add("context", clientContext)
                addProperty("browseId", lyricsBrowseId)
            }
            val browseReq = Request.Builder()
                .url("https://music.youtube.com/youtubei/v1/browse?prettyPrint=false")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64; rv:140.0) Gecko/20100101 Firefox/140.0")
                .header("Content-Type", "application/json")
                .header("X-YouTube-Client-Name", "67")
                .header("X-YouTube-Client-Version", "1.20260213.01.00")
                .header("Origin", "https://music.youtube.com")
                .header("Referer", "https://music.youtube.com/")
                .post(browsePayload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            val browseBody = client.newCall(browseReq).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body?.string()
            } ?: return emptyList()

            val browseRoot = JsonParser.parseString(browseBody).asJsonObject
            val sectionList = browseRoot.getAsJsonObject("contents")
                ?.getAsJsonObject("sectionListRenderer")
                ?.getAsJsonArray("contents") ?: return emptyList()

            for (i in 0 until sectionList.size()) {
                val shelf = sectionList[i].asJsonObject
                    .getAsJsonObject("musicDescriptionShelfRenderer") ?: continue
                val runs = shelf.getAsJsonObject("description")?.getAsJsonArray("runs") ?: continue
                val text = buildString {
                    for (j in 0 until runs.size()) {
                        runs[j].asJsonObject.get("text")?.asString?.let { append(it) }
                    }
                }.trim()
                if (text.isNotBlank()) {
                    return text.lines()
                        .map { it.trim() }
                        .filter { it.isNotEmpty() }
                        .map { LyricLine(-1f, it) }
                }
            }
            emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchLyricsOvh(title: String, artist: String): List<LyricLine> {
        return try {
            val encArtist = URLEncoder.encode(artist, "UTF-8").replace("+", "%20")
            val encTitle = URLEncoder.encode(title, "UTF-8").replace("+", "%20")
            val req = Request.Builder()
                .url("https://api.lyrics.ovh/v1/$encArtist/$encTitle")
                .header("User-Agent", "MeloMusic-App/2.0")
                .build()
            val body = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body?.string()
            } ?: return emptyList()
            val raw = JsonParser.parseString(body).asJsonObject.get("lyrics")?.asString.orEmpty()
            raw.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() && !it.startsWith("Paroles de la chanson", ignoreCase = true) }
                .map { LyricLine(-1f, it) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun cleanTitleForLyrics(rawTitle: String): String {
        return rawTitle
            .replace(Regex("""\s*[(\[{].*?[)\]}]"""), "")
            .replace(Regex("""(?i)\b(from\s+".*?"|from\s+'.*?'|hindi|punjabi|tamil|telugu|malayalam|remix|lofi|slowed|reverb|version|video|audio|official|full\s+song|lyrical|lyrics)\b"""), "")
            .replace(Regex("""\s+[-|]\s+.*$"""), "")
            .replace(Regex("""[^a-zA-Z0-9\s']"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
    }

    private fun cleanArtistForLyrics(rawArtist: String): String {
        return rawArtist
            .replace(" - Topic", "")
            .split(",", "&", "/", "feat.", "ft.", "and", ";")
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() } ?: rawArtist
    }

    private fun parseDurationSeconds(durationText: String): Int {
        return if (durationText.contains(":")) {
            val parts = durationText.split(":")
            val mins = parts.getOrNull(0)?.trim()?.toIntOrNull() ?: 0
            val secs = parts.getOrNull(1)?.trim()?.toIntOrNull() ?: 0
            mins * 60 + secs
        } else {
            durationText.trim().toIntOrNull() ?: 0
        }
    }

    private fun fetchLrclibExact(title: String, artist: String, durationSec: Int): List<LyricLine> {
        return try {
            val encTitle = URLEncoder.encode(title, "UTF-8")
            val encArtist = URLEncoder.encode(artist, "UTF-8")
            val durationParam = if (durationSec > 30) "&duration=$durationSec" else ""
            val url = "https://lrclib.net/api/get?track_name=$encTitle&artist_name=$encArtist$durationParam"

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "MeloMusic-App/2.0")
                .build()

            val jsonString = client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                response.body?.string()
            } ?: return emptyList()

            val json = JsonParser.parseString(jsonString).asJsonObject
            if (durationSec > 30 && json.has("duration") && !json.get("duration").isJsonNull) {
                val apiDur = json.get("duration").asInt
                if (abs(apiDur - durationSec) > 15) return emptyList()
            }
            parseLrclibObject(json)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun fetchLrclibFuzzy(title: String, artist: String, durationSec: Int): List<LyricLine> {
        return try {
            val query = "$title $artist".trim()
            val encQuery = URLEncoder.encode(query, "UTF-8")
            val url = "https://lrclib.net/api/search?q=$encQuery"

            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "MeloMusic-App/2.0")
                .build()

            val jsonString = client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use null
                response.body?.string()
            } ?: return emptyList()

            val array = JsonParser.parseString(jsonString).asJsonArray
            if (array.size() == 0) return emptyList()

            val normTitle = title.lowercase().trim()
            val normArtist = artist.lowercase().trim()
            val titleTokens = normTitle.split(" ").filter { it.length > 1 }.toSet()

            var bestItem: JsonObject? = null
            var bestScore = Int.MIN_VALUE

            for (i in 0 until array.size()) {
                val item = array.get(i).asJsonObject
                val hasSynced = item.has("syncedLyrics") && !item.get("syncedLyrics").isJsonNull && item.get("syncedLyrics").asString.isNotBlank()
                val hasPlain = item.has("plainLyrics") && !item.get("plainLyrics").isJsonNull && item.get("plainLyrics").asString.isNotBlank()
                if (!hasSynced && !hasPlain) continue

                val itemTitle = item.get("trackName")?.asString.orEmpty().lowercase()
                val itemArtist = item.get("artistName")?.asString.orEmpty().lowercase()
                val itemDuration = if (item.has("duration") && !item.get("duration").isJsonNull) item.get("duration").asInt else durationSec
                val delta = if (durationSec > 30) abs(itemDuration - durationSec) else 0

                // Don't hard-drop valid tracks with different intro/outro lengths — score them instead
                var score = 0
                if (hasSynced) score += 50
                if (itemTitle == normTitle) score += 60
                else if (itemTitle.contains(normTitle) || normTitle.contains(itemTitle)) score += 35
                else if (titleTokens.isNotEmpty()) {
                    val overlap = titleTokens.count { itemTitle.contains(it) }
                    if (overlap == 0) continue
                    score += overlap * 12
                }
                if (normArtist.isNotBlank()) {
                    if (itemArtist.contains(normArtist) || normArtist.contains(itemArtist)) score += 45
                    else score -= 10
                }
                if (durationSec > 30) {
                    score += when {
                        delta <= 10 -> 25
                        delta <= 25 -> 12
                        delta <= 45 -> 0
                        else -> -15
                    }
                }
                // Favor fuller lyric entries over truncated/half-song snippets
                val rawText = if (hasSynced) item.get("syncedLyrics").asString else item.get("plainLyrics").asString
                val lineCount = rawText.lines().count { it.isNotBlank() }
                if (lineCount >= 20) score += 18
                else if (lineCount >= 12) score += 8
                else score -= 12

                if (score > bestScore) {
                    bestScore = score
                    bestItem = item
                }
            }

            if (bestItem != null && bestScore >= 40) parseLrclibObject(bestItem) else emptyList()
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun parseLrclibObject(json: JsonObject): List<LyricLine> {
        val lines = mutableListOf<LyricLine>()
        val synced = if (json.has("syncedLyrics") && !json.get("syncedLyrics").isJsonNull) json.get("syncedLyrics").asString else null
        val plain = if (json.has("plainLyrics") && !json.get("plainLyrics").isJsonNull) json.get("plainLyrics").asString else null

        if (!synced.isNullOrBlank()) {
            val timestampRegex = Regex("""\[(\d{1,2}):(\d{2})(?:[.:](\d{1,3}))?]""")
            for (rawLine in synced.lines()) {
                val matches = timestampRegex.findAll(rawLine).toList()
                if (matches.isEmpty()) continue

                val lyricText = rawLine.substring(matches.last().range.last + 1).trim()
                if (lyricText.isEmpty()) continue

                for (match in matches) {
                    val mins = match.groupValues[1].toFloatOrNull() ?: 0f
                    val secs = match.groupValues[2].toFloatOrNull() ?: 0f
                    val fracStr = match.groupValues[3]
                    val fracSec = when (fracStr.length) {
                        1 -> (fracStr.toFloatOrNull() ?: 0f) / 10f
                        2 -> (fracStr.toFloatOrNull() ?: 0f) / 100f
                        3 -> (fracStr.toFloatOrNull() ?: 0f) / 1000f
                        else -> 0f
                    }
                    val totalSeconds = (mins * 60f) + secs + fracSec
                    lines.add(LyricLine(totalSeconds, lyricText))
                }
            }
            return lines.sortedBy { it.time }
        } else if (!plain.isNullOrBlank()) {
            plain.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .forEach { txt ->
                    lines.add(LyricLine(-1f, txt))
                }
        }
        return lines
    }

    private fun fetchJioSaavnNativeLyrics(songId: String): List<LyricLine> {
        return try {
            val url = "https://www.jiosaavn.com/api.php?__call=lyrics.getLyrics&lyrics_id=$songId&ctx=web6dot0&api_version=4&_format=json"
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0")
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return emptyList()

            val jsonString = response.body?.string() ?: return emptyList()
            val root = JsonParser.parseString(jsonString).asJsonObject
            val rawLyrics = root.get("lyrics")?.asString ?: return emptyList()

            val cleanLyrics = rawLyrics
                .replace("<br />", "\n")
                .replace("<br/>", "\n")
                .replace("<br>", "\n")
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&#039;", "'")
                .trim()

            cleanLyrics.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .map { LyricLine(-1f, it) }
        } catch (_: Exception) {
            emptyList()
        }
    }

    // =========================================================================
    // ARTIST DETAILS (YT Music top songs primary + JioSaavn portrait & albums)
    // =========================================================================

    suspend fun fetchArtistDetails(rawArtistName: String): ArtistDetailData = withContext(Dispatchers.IO) {
        val cleanName = rawArtistName
            .replace(" - Topic", "")
            .split(",", "&", "/", "feat.", "ft.", ";")
            .map { it.trim() }
            .firstOrNull { it.isNotBlank() }
            ?: rawArtistName.trim()

        coroutineScope {
            val ytmArtistDeferred = async {
                runCatching { multiSourceEngine.fetchYouTubeArtistDetails(cleanName) }.getOrNull()
            }
            val topSearchDeferred = async {
                runCatching { searchSongsUnified("$cleanName", page = 1) }.getOrDefault(emptyList())
            }

            val ytmArtist = ytmArtistDeferred.await()
            val searchSongs = topSearchDeferred.await()

            // Build exactly up to 20 top songs: YT Music shelf first, topped up by search
            val mergedSongs = mutableListOf<Song>()
            val seenIds = mutableSetOf<String>()
            ytmArtist?.topSongs.orEmpty().forEach { s ->
                if (mergedSongs.size < 20 && seenIds.add(s.id)) mergedSongs.add(s)
            }
            searchSongs.forEach { s ->
                if (mergedSongs.size < 20 && seenIds.add(s.id)) mergedSongs.add(s)
            }

            // If YT Music gave exact photo & albums, use them directly
            if (ytmArtist != null && ytmArtist.imageUrl.isNotBlank() &&
                (ytmArtist.albums.isNotEmpty() || ytmArtist.singlesAndEps.isNotEmpty())
            ) {
                return@coroutineScope ArtistDetailData(
                    name = ytmArtist.name.ifBlank { cleanName },
                    imageUrl = ytmArtist.imageUrl,
                    subtitle = ytmArtist.subtitle.ifBlank { "Artist" },
                    topSongs = mergedSongs,
                    albums = ytmArtist.albums,
                    singlesAndEps = ytmArtist.singlesAndEps,
                    similarArtists = ytmArtist.similarArtists,
                    about = ytmArtist.about
                )
            }

            // Fallback to JioSaavn only for missing portrait or missing albums
            val (saavnPhoto, saavnSubtitle, saavnAlbums) = runCatching {
                fetchArtistMetaAndAlbumsFromSaavn(cleanName)
            }.getOrDefault(Triple("", "Artist", emptyList()))

            val finalPhoto = ytmArtist?.imageUrl.orEmpty()
                .ifBlank { saavnPhoto }
                .ifBlank { mergedSongs.firstOrNull { it.thumbnailUrl.isNotBlank() }?.thumbnailUrl.orEmpty() }

            val finalAlbums = when {
                !ytmArtist?.albums.isNullOrEmpty() -> ytmArtist!!.albums
                saavnAlbums.isNotEmpty() -> saavnAlbums
                else -> mergedSongs
                    .filter { it.album.isNotBlank() && !it.album.equals("Single", ignoreCase = true) }
                    .distinctBy { it.album.lowercase() }
                    .take(12)
                    .map { s ->
                        ArtistAlbumItem(
                            id = "",
                            title = s.album,
                            year = s.year.orEmpty(),
                            imageUrl = s.thumbnailUrl
                        )
                    }
            }

            ArtistDetailData(
                name = ytmArtist?.name.orEmpty().ifBlank { cleanName },
                imageUrl = finalPhoto,
                subtitle = ytmArtist?.subtitle?.takeIf { it.isNotBlank() && it != "Artist" }
                    ?: saavnSubtitle,
                topSongs = mergedSongs,
                albums = finalAlbums,
                singlesAndEps = ytmArtist?.singlesAndEps.orEmpty(),
                similarArtists = ytmArtist?.similarArtists.orEmpty(),
                about = ytmArtist?.about.orEmpty()
            )
        }
    }

    private fun fetchArtistMetaAndAlbumsFromSaavn(artistName: String): Triple<String, String, List<ArtistAlbumItem>> {
        var photoUrl = ""
        var subtitle = "Artist"
        val albums = mutableListOf<ArtistAlbumItem>()
        try {
            val encoded = URLEncoder.encode(artistName, "UTF-8")
            val url = "https://www.jiosaavn.com/api.php?__call=autocomplete.get&query=$encoded&_format=json&_marker=0&ctx=web6dot0"
            val req = Request.Builder()
                .url(url)
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .header("Accept", "application/json")
                .build()
            val body = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body?.string()
            } ?: return Triple("", "Artist", emptyList())

            val root = JsonParser.parseString(body).asJsonObject
            val artistsData = root.getAsJsonObject("artists")?.getAsJsonArray("data")
            if (artistsData != null && artistsData.size() > 0) {
                val match = artistsData.firstOrNull { el ->
                    el.asJsonObject.get("title")?.asString.orEmpty()
                        .equals(artistName, ignoreCase = true)
                }?.asJsonObject ?: artistsData[0].asJsonObject

                val rawImg = match.get("image")?.asString.orEmpty()
                photoUrl = rawImg
                    .replace("50x50", "500x500")
                    .replace("150x150", "500x500")
                    .replace("http://", "https://")
                val desc = match.get("description")?.asString.orEmpty().trim()
                if (desc.isNotBlank()) subtitle = cleanHtmlEntities(desc)
            }

            val albumsData = root.getAsJsonObject("albums")?.getAsJsonArray("data")
            if (albumsData != null) {
                for (i in 0 until albumsData.size()) {
                    val obj = albumsData[i].asJsonObject
                    val id = obj.get("id")?.asString.orEmpty()
                    val title = cleanHtmlEntities(obj.get("title")?.asString.orEmpty())
                    val moreInfo = obj.getAsJsonObject("more_info")
                    val year = moreInfo?.get("year")?.asString
                        ?: obj.get("year")?.asString.orEmpty()
                    val img = obj.get("image")?.asString.orEmpty()
                        .replace("50x50", "500x500")
                        .replace("150x150", "500x500")
                        .replace("http://", "https://")
                    if (title.isNotBlank()) {
                        albums.add(ArtistAlbumItem(id = id, title = title, year = year, imageUrl = img))
                    }
                }
            }
        } catch (_: Exception) {
        }
        return Triple(photoUrl, subtitle, albums.take(12))
    }

    suspend fun fetchArtistThumbnail(artistName: String): String =
        multiSourceEngine.fetchYouTubeArtistThumbnail(artistName)

    suspend fun fetchAlbumTracksById(albumId: String, fallbackArtist: String = ""): List<Song> = withContext(Dispatchers.IO) {
        if (albumId.isBlank()) return@withContext emptyList()
        if (albumId.startsWith("MPREb_") || albumId.startsWith("OLAK5uy_")) {
            val ytTracks = multiSourceEngine.fetchYouTubeAlbumTracks(albumId, fallbackArtist)
            if (ytTracks.isNotEmpty()) return@withContext ytTracks
        }
        val list = mutableListOf<Song>()
        try {
            val req = Request.Builder()
                .url("https://www.jiosaavn.com/api.php?__call=content.getAlbumDetails&albumid=$albumId&_format=json&_marker=0&api_version=4&ctx=web6dot0")
                .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                .header("Accept", "application/json")
                .build()
            val body = client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) return@use null
                resp.body?.string()
            } ?: return@withContext emptyList()
            val obj = JsonParser.parseString(body).asJsonObject
            val songsArr = obj.getAsJsonArray("list") ?: obj.getAsJsonArray("songs") ?: return@withContext emptyList()
            for (i in 0 until songsArr.size()) {
                val el = songsArr[i]
                if (!el.isJsonObject) continue
                parseSongObject(el.asJsonObject)?.let { list.add(it) }
            }
        } catch (_: Exception) {
        }
        list
    }

    private fun cleanHtmlEntities(input: String): String {
        return input.replace("&quot;", "\"")
            .replace("&amp;", "&")
            .replace("&#039;", "'")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
    }
}