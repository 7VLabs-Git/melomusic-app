// File: app/src/main/java/com/melomusic/app/data/YouTubeMusicSyncManager.kt
package com.melomusic.app.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import android.webkit.CookieManager
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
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
import java.security.MessageDigest

data class YtMusicTrackSeed(
    val title: String,
    val artist: String,
    val artworkUrl: String
)

data class YtMusicPlaylistSeed(
    val id: String,
    val name: String,
    val coverUrl: String,
    val tracks: List<YtMusicTrackSeed>
)

data class YtMusicLibraryPayload(
    val likedTracks: List<YtMusicTrackSeed>,
    val playlists: List<YtMusicPlaylistSeed>
)

/**
 * Syncs Liked Music and User Playlists directly from YouTube Music's
 * authenticated InnerTube API using session cookies captured via WebView sign-in.
 * Requires zero Google Cloud API keys or OAuth client secrets.
 */
class YouTubeMusicSyncManager(
    context: Context,
    private val httpClient: OkHttpClient
) {
    companion object {
        private const val TAG = "YtMusicSync"
        private const val INNERTUBE_BROWSE = "https://music.youtube.com/youtubei/v1/browse"
        private const val ORIGIN = "https://music.youtube.com"
        private const val USER_AGENT =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Safari/537.36"

        private const val KEY_COOKIES = "ytm_cookies"
        private const val KEY_DISPLAY_NAME = "ytm_display_name"
        private const val KEY_LAST_SYNC_MS = "ytm_last_sync_ms"
        private const val KEY_AUTO_SYNC = "ytm_auto_sync"

        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()
    }

    private val prefs: SharedPreferences = createSecurePrefs(context)

    private fun createSecurePrefs(context: Context): SharedPreferences {
        return runCatching {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                "melo_ytmusic_secure",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }.getOrElse {
            context.getSharedPreferences("melo_ytmusic_fallback", Context.MODE_PRIVATE)
        }
    }

    val isConnected: Boolean
        get() = extractSapisid(prefs.getString(KEY_COOKIES, null).orEmpty()) != null

    val displayName: String
        get() = prefs.getString(KEY_DISPLAY_NAME, null).orEmpty().ifBlank { "YouTube Music" }

    val lastSyncAtMs: Long
        get() = prefs.getLong(KEY_LAST_SYNC_MS, 0L)

    var autoSyncEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_SYNC, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_SYNC, value).apply()

    fun saveSessionCookies(cookieHeader: String, label: String = "YouTube Music"): Boolean {
        if (extractSapisid(cookieHeader) == null) return false
        prefs.edit()
            .putString(KEY_COOKIES, cookieHeader)
            .putString(KEY_DISPLAY_NAME, label)
            .apply()
        return true
    }

    fun markSyncedNow() {
        prefs.edit().putLong(KEY_LAST_SYNC_MS, System.currentTimeMillis()).apply()
    }

    fun disconnect() {
        prefs.edit()
            .remove(KEY_COOKIES)
            .remove(KEY_DISPLAY_NAME)
            .remove(KEY_LAST_SYNC_MS)
            .apply()
        runCatching {
            val cm = CookieManager.getInstance()
            cm.removeAllCookies(null)
            cm.flush()
        }
    }

    suspend fun fetchLibraryPayload(
        maxLikedTracks: Int = 120,
        maxPlaylists: Int = 25,
        maxTracksPerPlaylist: Int = 60,
        onStatus: (String) -> Unit = {}
    ): Result<YtMusicLibraryPayload> = withContext(Dispatchers.IO) {
        val cookieHeader = prefs.getString(KEY_COOKIES, null).orEmpty()
        val sapisid = extractSapisid(cookieHeader)
            ?: return@withContext Result.failure(IllegalStateException("YouTube Music session expired. Please reconnect."))

        try {
            var likedError: Exception? = null
            onStatus("Reading your YouTube Music Liked Songs…")
            val liked = try {
                val root = postBrowse(cookieHeader, sapisid, "VLLM")
                extractTracksFromBrowse(root, maxLikedTracks)
            } catch (e: Exception) {
                likedError = e
                Log.w(TAG, "Liked Music failed: ${e.message}")
                emptyList()
            }
            Log.d(TAG, "Liked Music extracted: ${liked.size}")

            onStatus("Reading your YouTube Music Playlists…")
            val playlists = mutableListOf<YtMusicPlaylistSeed>()
            var playlistError: Exception? = null
            try {
                val plRoot = postBrowse(cookieHeader, sapisid, "FEmusic_liked_playlists")
                val seeds = extractPlaylistStubs(plRoot)
                    .filter {
                        val bId = it.first
                        bId != "VLLM" && bId != "VLSE" && !it.second.equals("Liked Music", ignoreCase = true)
                    }
                    .take(maxPlaylists)
                Log.d(TAG, "Found ${seeds.size} YouTube Music playlists")

                for ((browseId, name, coverUrl) in seeds) {
                    onStatus("Reading \"$name\"…")
                    val tracks = runCatching {
                        val body = postBrowse(cookieHeader, sapisid, browseId)
                        extractTracksFromBrowse(body, maxTracksPerPlaylist)
                    }.getOrDefault(emptyList())
                    Log.d(TAG, "Playlist '$name' ($browseId) -> ${tracks.size} tracks")
                    if (tracks.isNotEmpty()) {
                        playlists.add(
                            YtMusicPlaylistSeed(
                                id = browseId,
                                name = name,
                                coverUrl = coverUrl,
                                tracks = tracks
                            )
                        )
                    }
                }
            } catch (e: Exception) {
                playlistError = e
                Log.w(TAG, "Playlists failed: ${e.message}")
            }

            if (liked.isEmpty() && playlists.isEmpty()) {
                val err = likedError ?: playlistError
                if (err != null) return@withContext Result.failure(err)
            }

            Result.success(YtMusicLibraryPayload(likedTracks = liked, playlists = playlists))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun postBrowse(cookieHeader: String, sapisid: String, browseId: String): JsonObject {
        val ts = System.currentTimeMillis() / 1000L
        val hash = sha1Hex("$ts $sapisid $ORIGIN")
        val auth = "SAPISIDHASH ${ts}_$hash"

        val payload = """
            {
              "context": {
                "client": {
                  "clientName": "WEB_REMIX",
                  "clientVersion": "1.20250101.01.00",
                  "hl": "en",
                  "gl": "US"
                }
              },
              "browseId": "$browseId"
            }
        """.trimIndent()

        val req = Request.Builder()
            .url(INNERTUBE_BROWSE)
            .header("Content-Type", "application/json")
            .header("User-Agent", USER_AGENT)
            .header("Origin", ORIGIN)
            .header("Referer", "$ORIGIN/")
            .header("X-Origin", ORIGIN)
            .header("X-YouTube-Client-Name", "67")
            .header("X-YouTube-Client-Version", "1.20250101.01.00")
            .header("Authorization", auth)
            .header("Cookie", cookieHeader)
            .post(payload.toRequestBody(JSON_MEDIA))
            .build()

        return httpClient.newCall(req).execute().use { res ->
            val raw = res.body?.string().orEmpty()
            Log.d(TAG, "browse($browseId) code=${res.code} len=${raw.length}")
            if (!res.isSuccessful || raw.isBlank()) {
                if (res.code == 401 || res.code == 403) {
                    throw IllegalStateException("YouTube Music session expired (${res.code}). Please reconnect.")
                }
                throw IllegalStateException("YouTube Music error (${res.code}).")
            }
            JsonParser.parseString(raw).asJsonObject
        }
    }

    private fun extractTracksFromBrowse(root: JsonObject, limit: Int): List<YtMusicTrackSeed> {
        val out = mutableListOf<YtMusicTrackSeed>()
        val seen = mutableSetOf<String>()

        fun walk(el: JsonElement?) {
            if (el == null || out.size >= limit) return
            when {
                el.isJsonObject -> {
                    val obj = el.asJsonObject
                    val r = obj.getAsJsonObject("musicResponsiveListItemRenderer")
                    if (r != null) {
                        parseTrackRenderer(r)?.let { seed ->
                            val key = "${seed.title.lowercase()}|${seed.artist.lowercase()}"
                            if (seen.add(key)) out.add(seed)
                        }
                    } else {
                        for ((_, value) in obj.entrySet()) {
                            walk(value)
                            if (out.size >= limit) return
                        }
                    }
                }
                el.isJsonArray -> {
                    for (item in el.asJsonArray) {
                        walk(item)
                        if (out.size >= limit) return
                    }
                }
            }
        }

        walk(root)
        return out
    }

    private fun parseTrackRenderer(renderer: JsonObject): YtMusicTrackSeed? {
        val flexCols = renderer.getAsJsonArray("flexColumns") ?: return null
        if (flexCols.size() == 0) return null

        val title = readFlexColumnText(flexCols.get(0)).trim()
        if (title.isBlank()) return null

        val artist = if (flexCols.size() > 1) {
            readFlexColumnText(flexCols.get(1))
                .split("•", "·")
                .firstOrNull()
                ?.trim()
                .orEmpty()
        } else ""

        val artworkUrl = renderer
            .getAsJsonObject("thumbnail")
            ?.getAsJsonObject("musicThumbnailRenderer")
            ?.getAsJsonObject("thumbnail")
            ?.getAsJsonArray("thumbnails")
            ?.lastOrNull()
            ?.takeIf { it.isJsonObject }
            ?.asJsonObject
            ?.get("url")?.asString
            .orEmpty()

        return YtMusicTrackSeed(
            title = title,
            artist = artist.replace(" - Topic", "").trim(),
            artworkUrl = artworkUrl
        )
    }

    private fun extractPlaylistStubs(root: JsonObject): List<Triple<String, String, String>> {
        val out = mutableListOf<Triple<String, String, String>>()
        val seen = mutableSetOf<String>()

        fun walk(el: JsonElement?) {
            if (el == null) return
            when {
                el.isJsonObject -> {
                    val obj = el.asJsonObject
                    val r = obj.getAsJsonObject("musicTwoRowItemRenderer")
                    if (r != null) {
                        val browseId = r.getAsJsonObject("navigationEndpoint")
                            ?.getAsJsonObject("browseEndpoint")
                            ?.get("browseId")?.asString.orEmpty()
                        val title = readRuns(r.getAsJsonObject("title")).trim()
                        val cover = r.getAsJsonObject("thumbnailRenderer")
                            ?.getAsJsonObject("musicThumbnailRenderer")
                            ?.getAsJsonObject("thumbnail")
                            ?.getAsJsonArray("thumbnails")
                            ?.lastOrNull()
                            ?.takeIf { it.isJsonObject }
                            ?.asJsonObject
                            ?.get("url")?.asString.orEmpty()

                        if (browseId.startsWith("VL") && title.isNotBlank() && seen.add(browseId)) {
                            out.add(Triple(browseId, title, cover))
                        }
                    } else {
                        for ((_, value) in obj.entrySet()) walk(value)
                    }
                }
                el.isJsonArray -> {
                    for (item in el.asJsonArray) walk(item)
                }
            }
        }

        walk(root)
        return out
    }

    private fun readFlexColumnText(colEl: JsonElement): String {
        val textObj = colEl.asJsonObject
            ?.getAsJsonObject("musicResponsiveListItemFlexColumnRenderer")
            ?.getAsJsonObject("text")
        return readRuns(textObj)
    }

    private fun readRuns(textObj: JsonObject?): String {
        val runs: JsonArray = textObj?.getAsJsonArray("runs") ?: return ""
        return buildString {
            for (el in runs) {
                val t = el.asJsonObject?.get("text")?.asString
                if (!t.isNullOrEmpty()) append(t)
            }
        }
    }

    private fun extractSapisid(cookieHeader: String): String? {
        if (cookieHeader.isBlank()) return null
        val map = cookieHeader.split(";")
            .mapNotNull { part ->
                val idx = part.indexOf('=')
                if (idx <= 0) null else part.substring(0, idx).trim() to part.substring(idx + 1).trim()
            }
            .toMap()
        return map["SAPISID"]?.takeIf { it.isNotBlank() }
            ?: map["__Secure-3PAPISID"]?.takeIf { it.isNotBlank() }
            ?: map["__Secure-1PAPISID"]?.takeIf { it.isNotBlank() }
    }

    private fun sha1Hex(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-1").digest(input.toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
