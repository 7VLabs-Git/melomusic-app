// File: app/src/main/java/com/melomusic/app/data/SpotifySyncManager.kt
// Free Web Player TOTP auth & GraphQL library queries adapted from Echo Music (GPL-3.0)
// https://github.com/EchoMusicApp/Echo-Music and Vivi Music (https://github.com/vivizzz007/vivi-music).
package com.melomusic.app.data

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.util.Base64
import android.util.Log
import android.webkit.CookieManager
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.melomusic.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.math.floor

data class SpotifyTrackSeed(
    val title: String,
    val artist: String,
    val album: String,
    val durationSec: Int,
    val artworkUrl: String
)

data class SpotifyPlaylistSeed(
    val id: String,
    val name: String,
    val coverUrl: String,
    val tracks: List<SpotifyTrackSeed>
)

data class SpotifyLibraryPayload(
    val likedTracks: List<SpotifyTrackSeed>,
    val playlists: List<SpotifyPlaylistSeed>
)

sealed class SpotifyAuthResult {
    data class Success(val displayName: String) : SpotifyAuthResult()
    data class Error(val message: String) : SpotifyAuthResult()
}

/**
 * Connects to Spotify **without** requiring Spotify Premium or a Developer Dashboard app.
 *
 * Uses Echo Music's exact sp_dc + sp_key WebView session cookie + TOTP token exchange
 * (`open.spotify.com/api/token`) and Spotify's internal Pathfinder GraphQL API
 * (`api-partner.spotify.com/pathfinder/v2/query`) to read Liked Songs & Playlists,
 * with automatic fallback to `api.spotify.com/v1/`.
 */
class SpotifySyncManager(
    context: Context,
    private val httpClient: OkHttpClient
) {
    companion object {
        private const val TAG = "SpotifySync"
        const val REDIRECT_URI = "melomusic://spotify-callback"
        private const val AUTH_ENDPOINT = "https://accounts.spotify.com/authorize"
        private const val TOKEN_ENDPOINT = "https://accounts.spotify.com/api/token"
        private const val API_BASE = "https://api.spotify.com/v1"
        private const val SCOPES = "user-library-read playlist-read-private playlist-read-collaborative user-read-private"

        // Echo Music's internal Web Player auth endpoints (free accounts supported)
        private const val WEB_TOKEN_URL = "https://open.spotify.com/api/token"
        private const val SERVER_TIME_URL = "https://open.spotify.com/api/server-time"
        private const val NUANCE_GIST_URL = "https://api.github.com/gists/22ed9c6ba463899e933427f7de1f0eef"
        private const val GQL_URL = "https://api-partner.spotify.com/pathfinder/v2/query"
        private const val WEB_UA =
            "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36"

        // Default TOTP nuance secret (v=61) + remote gist fallback if Spotify rotates it
        private const val DEFAULT_NUANCE_SECRET =
            "GM3TMMJTGYZTQNZVGM4DINJZHA4TGOBYGMZTCMRTGEYDSMJRHE4TEOBUG4YTCMRUGQ4DQOJUGQYTAMRRGA2TCMJSHE3TCMBY"
        private const val DEFAULT_NUANCE_VERSION = 61

        // Pathfinder persisted-query SHA-256 hashes (from Echo Music)
        private const val HASH_PROFILE_ATTRIBUTES = "53bcb064f6cd18c23f752bc324a791194d20df612d8e1239c735144ab0399ced"
        private const val HASH_LIBRARY_V3 = "973e511ca44261fda7eebac8b653155e7caee3675abb4fb110cc1b8c78b091c3"
        private const val HASH_FETCH_PLAYLIST = "346811f856fb0b7e4f6c59f8ebea78dd081c6e2fb01b77c954b26259d5fc6763"
        private const val HASH_FETCH_LIBRARY_TRACKS = "087278b20b743578a6262c2b0b4bcd20d879c503cc359a2285baf083ef944240"

        private val JSON_MEDIA = "application/json; charset=utf-8".toMediaType()

        private const val KEY_ACCESS_TOKEN = "sp_access_token"
        private const val KEY_REFRESH_TOKEN = "sp_refresh_token"
        private const val KEY_EXPIRES_AT_MS = "sp_expires_at_ms"
        private const val KEY_CODE_VERIFIER = "sp_code_verifier"
        private const val KEY_OAUTH_STATE = "sp_oauth_state"
        private const val KEY_DISPLAY_NAME = "sp_display_name"
        private const val KEY_USER_ID = "sp_user_id"
        private const val KEY_LAST_SYNC_MS = "sp_last_sync_ms"
        private const val KEY_AUTO_SYNC = "sp_auto_sync"
        private const val KEY_SP_DC = "sp_dc_cookie"
        private const val KEY_SP_KEY = "sp_key_cookie"
        private const val KEY_AUTH_MODE = "sp_auth_mode"
    }

    private data class Nuance(val s: String, val v: Int)

    @Volatile private var cachedNuance = Nuance(DEFAULT_NUANCE_SECRET, DEFAULT_NUANCE_VERSION)
    @Volatile private var serverTimeOffsetSec: Long? = null

    private val prefs: SharedPreferences = createSecurePrefs(context)

    private fun createSecurePrefs(context: Context): SharedPreferences {
        return runCatching {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()
            EncryptedSharedPreferences.create(
                context,
                "melo_spotify_secure",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }.getOrElse {
            context.getSharedPreferences("melo_spotify_fallback", Context.MODE_PRIVATE)
        }
    }

    val isClientIdConfigured: Boolean
        get() = BuildConfig.SPOTIFY_CLIENT_ID.isNotBlank()

    val isConnected: Boolean
        get() = !prefs.getString(KEY_SP_DC, null).isNullOrBlank() ||
            !prefs.getString(KEY_ACCESS_TOKEN, null).isNullOrBlank()

    val displayName: String
        get() = prefs.getString(KEY_DISPLAY_NAME, null).orEmpty().ifBlank { "Spotify User" }

    val lastSyncAtMs: Long
        get() = prefs.getLong(KEY_LAST_SYNC_MS, 0L)

    var autoSyncEnabled: Boolean
        get() = prefs.getBoolean(KEY_AUTO_SYNC, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_SYNC, value).apply()

    /**
     * Saves the sp_dc / sp_key cookies captured by SpotifyWebLoginOverlay and exchanges them
     * for a real Web Player access token using TOTP (free accounts supported!).
     */
    suspend fun saveSpDcSession(spDc: String, spKey: String): Result<String> = withContext(Dispatchers.IO) {
        val cleanDc = spDc.trim()
        val cleanKey = spKey.trim()
        if (cleanDc.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Missing sp_dc cookie. Please sign in again."))
        }

        val tokenRes = fetchTotpAccessToken(cleanDc, cleanKey, forceRefreshNuance = false)
        val token = tokenRes.getOrElse { err ->
            Log.e(TAG, "TOTP token exchange failed: ${err.message}")
            return@withContext Result.failure(err)
        }

        prefs.edit()
            .putString(KEY_AUTH_MODE, "web")
            .putString(KEY_SP_DC, cleanDc)
            .putString(KEY_SP_KEY, cleanKey)
            .putString(KEY_ACCESS_TOKEN, token.first)
            .putLong(KEY_EXPIRES_AT_MS, token.second - 60_000L)
            .apply()

        val name = fetchProfileDisplayNameGqlOrRest(token.first)
        Result.success(name)
    }

    private fun fetchTotpAccessToken(
        spDc: String,
        spKey: String,
        forceRefreshNuance: Boolean
    ): Result<Pair<String, Long>> = runCatching {
        val nuance = if (forceRefreshNuance) refreshNuance() else cachedNuance
        val serverTimeSec = fetchServerTime()
        val totp = generateTotp(nuance.s, serverTimeSec)

        val url = "$WEB_TOKEN_URL?reason=transport&productType=web-player" +
            "&totp=$totp&totpServer=$totp&totpVer=${nuance.v}"

        val cookieHeader = buildString {
            append("sp_dc=").append(spDc)
            if (spKey.isNotEmpty()) append("; sp_key=").append(spKey)
        }

        val req = Request.Builder()
            .url(url)
            .header("User-Agent", WEB_UA)
            .header("Accept", "application/json, text/plain, */*")
            .header("Accept-Language", "en")
            .header("Cookie", cookieHeader)
            .build()

        val body = httpClient.newCall(req).execute().use { res ->
            val raw = res.body?.string().orEmpty()
            Log.d(TAG, "TOTP /api/token ver=${nuance.v} code=${res.code} len=${raw.length}")
            if (!res.isSuccessful || raw.isBlank()) {
                if (!forceRefreshNuance) {
                    return fetchTotpAccessToken(spDc, spKey, forceRefreshNuance = true)
                }
                throw IllegalStateException("Spotify token error (${res.code}).")
            }
            raw
        }

        val json = JsonParser.parseString(body).asJsonObject
        val isAnon = json.get("isAnonymous")?.asBoolean ?: false
        val accessToken = json.get("accessToken")?.asString.orEmpty()
        val expMs = json.get("accessTokenExpirationTimestampMs")?.asLong
            ?: (System.currentTimeMillis() + 55L * 60L * 1000L)

        if (isAnon || accessToken.isBlank()) {
            if (!forceRefreshNuance) {
                return fetchTotpAccessToken(spDc, spKey, forceRefreshNuance = true)
            }
            throw IllegalStateException("Spotify returned an anonymous token. Please reconnect.")
        }

        Pair(accessToken, expMs)
    }

    private fun refreshNuance(): Nuance {
        return runCatching {
            val req = Request.Builder()
                .url(NUANCE_GIST_URL)
                .header("User-Agent", WEB_UA)
                .header("Accept", "application/json")
                .build()
            val body = httpClient.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@use ""
                res.body?.string().orEmpty()
            }
            if (body.isBlank()) return cachedNuance
            val files = JsonParser.parseString(body).asJsonObject.getAsJsonObject("files")
            val content = files?.entrySet()?.firstOrNull()?.value?.asJsonObject?.get("content")?.asString
                ?: return cachedNuance
            val arr = JsonParser.parseString(content).asJsonArray
            var best = cachedNuance
            for (el in arr) {
                val obj = el.asJsonObject
                val v = obj.get("v")?.asInt ?: continue
                val s = obj.get("s")?.asString?.takeIf { it.isNotBlank() } ?: continue
                if (v >= best.v) best = Nuance(s, v)
            }
            cachedNuance = best
            best
        }.getOrDefault(cachedNuance)
    }

    private fun fetchServerTime(): Long {
        val now = System.currentTimeMillis() / 1000L
        serverTimeOffsetSec?.let { return now + it }
        val serverTime = runCatching {
            val req = Request.Builder()
                .url(SERVER_TIME_URL)
                .header("User-Agent", WEB_UA)
                .header("Accept", "application/json")
                .build()
            httpClient.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@use now
                val obj = JsonParser.parseString(res.body?.string().orEmpty()).asJsonObject
                obj.get("serverTime")?.asLong ?: now
            }
        }.getOrDefault(now)
        serverTimeOffsetSec = serverTime - now
        return serverTime
    }

    private fun generateTotp(secret: String, serverTimeSec: Long): String {
        val key = base32Decode(secret)
        val timeStep = floor(serverTimeSec.toDouble() / 30.0).toLong()
        val timeBytes = ByteArray(8)
        var v = timeStep
        for (i in 7 downTo 0) {
            timeBytes[i] = (v and 0xFF).toByte()
            v = v shr 8
        }
        val mac = Mac.getInstance("HmacSHA1")
        mac.init(SecretKeySpec(key, "HmacSHA1"))
        val hash = mac.doFinal(timeBytes)
        val offset = hash[hash.size - 1].toInt() and 0x0F
        val code =
            ((hash[offset].toInt() and 0x7F) shl 24) or
                ((hash[offset + 1].toInt() and 0xFF) shl 16) or
                ((hash[offset + 2].toInt() and 0xFF) shl 8) or
                (hash[offset + 3].toInt() and 0xFF)
        return (code % 1_000_000).toString().padStart(6, '0')
    }

    private fun base32Decode(input: String): ByteArray {
        val alphabet = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"
        val cleaned = input.uppercase().replace("=", "")
        val out = mutableListOf<Byte>()
        var buffer = 0
        var bitsLeft = 0
        for (c in cleaned) {
            val idx = alphabet.indexOf(c)
            if (idx < 0) continue
            buffer = (buffer shl 5) or idx
            bitsLeft += 5
            if (bitsLeft >= 8) {
                bitsLeft -= 8
                out.add(((buffer shr bitsLeft) and 0xFF).toByte())
            }
        }
        return out.toByteArray()
    }

    // ── Legacy OAuth PKCE (kept unused as optional fallback) ─────────────
    fun buildAuthorizationIntent(): Intent? {
        val clientId = BuildConfig.SPOTIFY_CLIENT_ID.trim()
        if (clientId.isBlank()) return null
        val verifier = generateRandomUrlSafe(64)
        val challenge = sha256Base64Url(verifier)
        val state = generateRandomUrlSafe(24)
        prefs.edit().putString(KEY_CODE_VERIFIER, verifier).putString(KEY_OAUTH_STATE, state).apply()
        val uri = Uri.parse(AUTH_ENDPOINT).buildUpon()
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("response_type", "code")
            .appendQueryParameter("redirect_uri", REDIRECT_URI)
            .appendQueryParameter("scope", SCOPES)
            .appendQueryParameter("state", state)
            .appendQueryParameter("code_challenge_method", "S256")
            .appendQueryParameter("code_challenge", challenge)
            .appendQueryParameter("show_dialog", "true")
            .build()
        return Intent(Intent.ACTION_VIEW, uri).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
    }

    suspend fun completeOAuthCallback(uri: Uri): SpotifyAuthResult = withContext(Dispatchers.IO) {
        val error = uri.getQueryParameter("error")
        if (!error.isNullOrBlank()) return@withContext SpotifyAuthResult.Error("Spotify sign-in was cancelled.")
        val returnedState = uri.getQueryParameter("state")
        val savedState = prefs.getString(KEY_OAUTH_STATE, null)
        if (returnedState.isNullOrBlank() || returnedState != savedState) {
            return@withContext SpotifyAuthResult.Error("Security state mismatch. Please try connecting again.")
        }
        val code = uri.getQueryParameter("code")
        val verifier = prefs.getString(KEY_CODE_VERIFIER, null)
        val clientId = BuildConfig.SPOTIFY_CLIENT_ID.trim()
        if (code.isNullOrBlank() || verifier.isNullOrBlank() || clientId.isBlank()) {
            return@withContext SpotifyAuthResult.Error("Missing authorization code.")
        }
        try {
            val formBody = FormBody.Builder()
                .add("client_id", clientId)
                .add("grant_type", "authorization_code")
                .add("code", code)
                .add("redirect_uri", REDIRECT_URI)
                .add("code_verifier", verifier)
                .build()
            val tokenRes = httpClient.newCall(Request.Builder().url(TOKEN_ENDPOINT).post(formBody).build()).execute()
            val bodyStr = tokenRes.body?.string().orEmpty()
            if (!tokenRes.isSuccessful || bodyStr.isBlank()) {
                return@withContext SpotifyAuthResult.Error("Spotify token exchange failed (${tokenRes.code}).")
            }
            val json = JsonParser.parseString(bodyStr).asJsonObject
            val accessToken = json.get("access_token")?.asString.orEmpty()
            val refreshToken = json.get("refresh_token")?.asString
            val expiresIn = json.get("expires_in")?.asLong ?: 3600L
            if (accessToken.isBlank()) return@withContext SpotifyAuthResult.Error("No access token returned.")
            prefs.edit()
                .putString(KEY_AUTH_MODE, "oauth")
                .putString(KEY_ACCESS_TOKEN, accessToken)
                .apply { if (!refreshToken.isNullOrBlank()) putString(KEY_REFRESH_TOKEN, refreshToken) }
                .putLong(KEY_EXPIRES_AT_MS, System.currentTimeMillis() + (expiresIn - 60L) * 1000L)
                .remove(KEY_CODE_VERIFIER)
                .remove(KEY_OAUTH_STATE)
                .apply()
            SpotifyAuthResult.Success(fetchProfileDisplayNameGqlOrRest(accessToken))
        } catch (e: Exception) {
            SpotifyAuthResult.Error("Failed to connect Spotify: ${e.message ?: "Network error"}")
        }
    }

    private fun ensureValidAccessToken(): String? {
        val current = prefs.getString(KEY_ACCESS_TOKEN, null)
        val expiresAt = prefs.getLong(KEY_EXPIRES_AT_MS, 0L)
        if (!current.isNullOrBlank() && System.currentTimeMillis() < expiresAt) return current

        // Free Web Player session mode: refresh silently via sp_dc + TOTP
        val spDc = prefs.getString(KEY_SP_DC, null)
        if (!spDc.isNullOrBlank()) {
            val spKey = prefs.getString(KEY_SP_KEY, "").orEmpty()
            val refreshed = fetchTotpAccessToken(spDc, spKey, forceRefreshNuance = false).getOrNull()
            if (refreshed != null) {
                prefs.edit()
                    .putString(KEY_ACCESS_TOKEN, refreshed.first)
                    .putLong(KEY_EXPIRES_AT_MS, refreshed.second - 60_000L)
                    .apply()
                return refreshed.first
            }
            return null
        }

        if (current.isNullOrBlank()) return null
        val refreshToken = prefs.getString(KEY_REFRESH_TOKEN, null) ?: return current
        val clientId = BuildConfig.SPOTIFY_CLIENT_ID.trim()
        if (clientId.isBlank()) return null
        return runCatching {
            val formBody = FormBody.Builder()
                .add("client_id", clientId)
                .add("grant_type", "refresh_token")
                .add("refresh_token", refreshToken)
                .build()
            httpClient.newCall(Request.Builder().url(TOKEN_ENDPOINT).post(formBody).build()).execute().use { res ->
                if (!res.isSuccessful) return@use null
                val json = JsonParser.parseString(res.body?.string().orEmpty()).asJsonObject
                val newAccess = json.get("access_token")?.asString.orEmpty()
                val newRefresh = json.get("refresh_token")?.asString
                val expiresIn = json.get("expires_in")?.asLong ?: 3600L
                if (newAccess.isBlank()) return@use null
                prefs.edit()
                    .putString(KEY_ACCESS_TOKEN, newAccess)
                    .apply { if (!newRefresh.isNullOrBlank()) putString(KEY_REFRESH_TOKEN, newRefresh) }
                    .putLong(KEY_EXPIRES_AT_MS, System.currentTimeMillis() + (expiresIn - 60L) * 1000L)
                    .apply()
                newAccess
            }
        }.getOrNull()
    }

    // ── Pathfinder GraphQL Client (Echo Music's free-tier backbone) ──────
    private fun graphqlPost(token: String, operationName: String, sha256Hash: String, variables: JsonObject): JsonObject {
        val body = JsonObject().apply {
            add("variables", variables)
            addProperty("operationName", operationName)
            add("extensions", JsonObject().apply {
                add("persistedQuery", JsonObject().apply {
                    addProperty("version", 1)
                    addProperty("sha256Hash", sha256Hash)
                })
            })
        }
        val req = Request.Builder()
            .url(GQL_URL)
            .header("Authorization", "Bearer $token")
            .header("User-Agent", WEB_UA)
            .header("app-platform", "WebPlayer")
            .header("Origin", "https://open.spotify.com")
            .header("Referer", "https://open.spotify.com/")
            .header("Accept", "application/json")
            .post(body.toString().toRequestBody(JSON_MEDIA))
            .build()

        return httpClient.newCall(req).execute().use { res ->
            val raw = res.body?.string().orEmpty()
            Log.d(TAG, "GQL $operationName code=${res.code} len=${raw.length}")
            if (!res.isSuccessful || raw.isBlank()) {
                throw IllegalStateException("Spotify GQL $operationName error (${res.code}).")
            }
            JsonParser.parseString(raw).asJsonObject
        }
    }

    private fun fetchProfileDisplayNameGqlOrRest(accessToken: String): String {
        val gqlName = runCatching {
            val res = graphqlPost(accessToken, "profileAttributes", HASH_PROFILE_ATTRIBUTES, JsonObject())
            val profile = res.getAsJsonObject("data")?.getAsJsonObject("me")?.getAsJsonObject("profile")
            val uri = profile?.get("uri")?.asString.orEmpty()
            val id = uri.substringAfterLast(":")
            val name = profile?.get("name")?.asString?.takeIf { it.isNotBlank() } ?: id
            if (name.isNotBlank()) {
                prefs.edit().putString(KEY_USER_ID, id).putString(KEY_DISPLAY_NAME, name).apply()
            }
            name
        }.getOrNull()
        if (!gqlName.isNullOrBlank()) return gqlName

        return runCatching {
            val req = Request.Builder()
                .url("$API_BASE/me")
                .header("Authorization", "Bearer $accessToken")
                .header("app-platform", "WebPlayer")
                .header("Origin", "https://open.spotify.com")
                .header("Referer", "https://open.spotify.com/")
                .build()
            httpClient.newCall(req).execute().use { res ->
                if (!res.isSuccessful) return@use ""
                val obj = JsonParser.parseString(res.body?.string().orEmpty()).asJsonObject
                val id = obj.get("id")?.asString.orEmpty()
                val name = obj.get("display_name")?.asString?.takeIf { it.isNotBlank() } ?: id.ifBlank { "Spotify User" }
                prefs.edit().putString(KEY_USER_ID, id).putString(KEY_DISPLAY_NAME, name).apply()
                name
            }
        }.getOrDefault(displayName)
    }

    suspend fun fetchLibraryPayload(
        maxLikedTracks: Int = 120,
        maxPlaylists: Int = 25,
        maxTracksPerPlaylist: Int = 60,
        onStatus: (String) -> Unit = {}
    ): Result<SpotifyLibraryPayload> = withContext(Dispatchers.IO) {
        val token = ensureValidAccessToken()
            ?: return@withContext Result.failure(IllegalStateException("Spotify session expired. Please reconnect."))

        try {
            var likedError: Exception? = null
            onStatus("Reading your Spotify Liked Songs…")
            val liked = try {
                fetchLikedTracksGql(token, maxLikedTracks)
            } catch (e: Exception) {
                Log.w(TAG, "GQL Liked Songs failed (${e.message}), trying REST fallback")
                try {
                    fetchLikedTracksRest(token, maxLikedTracks)
                } catch (re: Exception) {
                    likedError = re
                    emptyList()
                }
            }
            Log.d(TAG, "Liked Songs loaded: ${liked.size}")

            var playlistError: Exception? = null
            onStatus("Reading your Spotify Playlists…")
            val playlists = try {
                fetchPlaylistsGql(token, maxPlaylists, maxTracksPerPlaylist, onStatus)
            } catch (e: Exception) {
                Log.w(TAG, "GQL Playlists failed (${e.message}), trying REST fallback")
                try {
                    fetchPlaylistsRest(token, maxPlaylists, maxTracksPerPlaylist, onStatus)
                } catch (re: Exception) {
                    playlistError = re
                    emptyList()
                }
            }
            Log.d(TAG, "Playlists loaded: ${playlists.size}")

            if (liked.isEmpty() && playlists.isEmpty()) {
                val err = likedError ?: playlistError
                if (err != null) return@withContext Result.failure(err)
            }

            Result.success(SpotifyLibraryPayload(likedTracks = liked, playlists = playlists))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun fetchLikedTracksGql(token: String, maxTracks: Int): List<SpotifyTrackSeed> {
        val out = mutableListOf<SpotifyTrackSeed>()
        var offset = 0
        val pageSize = 50
        while (out.size < maxTracks) {
            val vars = JsonObject().apply {
                addProperty("offset", offset)
                addProperty("limit", pageSize)
            }
            val root = graphqlPost(token, "fetchLibraryTracks", HASH_FETCH_LIBRARY_TRACKS, vars)
            val tracksObj = root.getAsJsonObject("data")
                ?.getAsJsonObject("me")
                ?.getAsJsonObject("library")
                ?.getAsJsonObject("tracks")
                ?: throw IllegalStateException("Invalid fetchLibraryTracks response")
            val items = tracksObj.getAsJsonArray("items") ?: break
            if (items.size() == 0) break

            for (el in items) {
                if (out.size >= maxTracks) break
                val data = el.asJsonObject.getAsJsonObject("track")?.getAsJsonObject("data") ?: continue
                parseGqlTrackSeed(data)?.let { out.add(it) }
            }
            val total = tracksObj.get("totalCount")?.asInt ?: 0
            offset += pageSize
            if (offset >= total) break
        }
        return out
    }

    private fun fetchPlaylistsGql(
        token: String,
        maxPlaylists: Int,
        maxTracksPerPlaylist: Int,
        onStatus: (String) -> Unit
    ): List<SpotifyPlaylistSeed> {
        val vars = JsonObject().apply {
            add("filters", JsonArray().apply { add("Playlists") })
            add("order", null)
            addProperty("textFilter", "")
            add("features", JsonArray().apply {
                add("LIKED_SONGS")
                add("YOUR_EPISODES_V2")
                add("PRERELEASES")
                add("EVENTS")
            })
            addProperty("limit", maxPlaylists.coerceIn(1, 50))
            addProperty("offset", 0)
            addProperty("flatten", true)
            add("expandedFolders", JsonArray())
            add("folderUri", null)
            addProperty("includeFoldersWhenFlattening", false)
        }
        val root = graphqlPost(token, "libraryV3", HASH_LIBRARY_V3, vars)
        val lib = root.getAsJsonObject("data")?.getAsJsonObject("me")?.getAsJsonObject("libraryV3")
            ?: throw IllegalStateException("Invalid libraryV3 response")
        val items = lib.getAsJsonArray("items") ?: return emptyList()

        val result = mutableListOf<SpotifyPlaylistSeed>()
        for (el in items) {
            val wrapper = el.asJsonObject.getAsJsonObject("item") ?: continue
            if (wrapper.get("__typename")?.asString != "PlaylistResponseWrapper") continue
            val data = wrapper.getAsJsonObject("data") ?: continue
            val uri = wrapper.get("_uri")?.asString.orEmpty()
            val id = uri.substringAfterLast(":")
            val name = data.get("name")?.asString?.trim().orEmpty()
            if (id.isBlank() || name.isBlank()) continue

            val coverUrl = data.getAsJsonObject("images")
                ?.getAsJsonArray("items")
                ?.firstOrNull()?.asJsonObject
                ?.getAsJsonArray("sources")
                ?.firstOrNull()?.asJsonObject
                ?.get("url")?.asString
                .orEmpty()

            onStatus("Reading \"$name\"…")
            val tracks = runCatching {
                fetchPlaylistTracksGql(token, id, maxTracksPerPlaylist)
            }.getOrDefault(emptyList())
            Log.d(TAG, "GQL Playlist '$name' ($id) -> ${tracks.size} tracks")
            if (tracks.isNotEmpty()) {
                result.add(SpotifyPlaylistSeed(id = id, name = name, coverUrl = coverUrl, tracks = tracks))
            }
        }
        return result
    }

    private fun fetchPlaylistTracksGql(token: String, playlistId: String, maxTracks: Int): List<SpotifyTrackSeed> {
        val out = mutableListOf<SpotifyTrackSeed>()
        var offset = 0
        val pageSize = 100
        while (out.size < maxTracks) {
            val vars = JsonObject().apply {
                addProperty("uri", "spotify:playlist:$playlistId")
                addProperty("offset", offset)
                addProperty("limit", pageSize)
                addProperty("enableWatchFeedEntrypoint", false)
            }
            val root = graphqlPost(token, "fetchPlaylist", HASH_FETCH_PLAYLIST, vars)
            val content = root.getAsJsonObject("data")?.getAsJsonObject("playlistV2")?.getAsJsonObject("content")
                ?: break
            val items = content.getAsJsonArray("items") ?: break
            if (items.size() == 0) break

            for (el in items) {
                if (out.size >= maxTracks) break
                val itemData = el.asJsonObject.getAsJsonObject("itemV2")?.getAsJsonObject("data") ?: continue
                parseGqlTrackSeed(itemData)?.let { out.add(it) }
            }
            val total = content.get("totalCount")?.asInt ?: 0
            offset += pageSize
            if (offset >= total) break
        }
        return out
    }

    private fun parseGqlTrackSeed(data: JsonObject): SpotifyTrackSeed? {
        val title = data.get("name")?.asString?.trim().orEmpty()
        if (title.isBlank()) return null
        val artists = data.getAsJsonObject("artists")?.getAsJsonArray("items")
            ?.mapNotNull { it.asJsonObject.getAsJsonObject("profile")?.get("name")?.asString?.trim() }
            ?.filter { it.isNotBlank() }
            ?.joinToString(", ")
            .orEmpty()
        val albumObj = data.getAsJsonObject("albumOfTrack")
        val album = albumObj?.get("name")?.asString.orEmpty()
        val artworkUrl = albumObj?.getAsJsonObject("coverArt")?.getAsJsonArray("sources")
            ?.firstOrNull()?.asJsonObject?.get("url")?.asString.orEmpty()
        val durationMs = data.getAsJsonObject("trackDuration")?.get("totalMilliseconds")?.asLong
            ?: data.getAsJsonObject("duration")?.get("totalMilliseconds")?.asLong
            ?: 0L
        return SpotifyTrackSeed(
            title = title,
            artist = artists,
            album = album,
            durationSec = (durationMs / 1000L).toInt(),
            artworkUrl = artworkUrl
        )
    }

    // ── REST Fallbacks ───────────────────────────────────────────────────
    private fun fetchLikedTracksRest(token: String, maxTracks: Int): List<SpotifyTrackSeed> {
        val out = mutableListOf<SpotifyTrackSeed>()
        var offset = 0
        val pageSize = 50
        while (out.size < maxTracks) {
            val req = Request.Builder()
                .url("$API_BASE/me/tracks?limit=$pageSize&offset=$offset")
                .header("Authorization", "Bearer $token")
                .header("app-platform", "WebPlayer")
                .header("Origin", "https://open.spotify.com")
                .header("Referer", "https://open.spotify.com/")
                .build()
            val bodyStr = httpClient.newCall(req).execute().use { res ->
                val raw = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    val hint = extractSpotifyErrorMessage(raw) ?: "Access denied."
                    throw IllegalStateException("Spotify ${res.code}: $hint")
                }
                raw
            }
            val root = JsonParser.parseString(bodyStr).asJsonObject
            val items = root.getAsJsonArray("items") ?: break
            if (items.size() == 0) break
            for (el in items) {
                if (out.size >= maxTracks) break
                val trackObj = el.asJsonObject.getAsJsonObject("track")
                    ?: el.asJsonObject.getAsJsonObject("item") ?: continue
                parseTrackSeed(trackObj)?.let { out.add(it) }
            }
            if (root.get("next")?.isJsonNull != false) break
            offset += pageSize
        }
        return out
    }

    private fun fetchPlaylistsRest(
        token: String,
        maxPlaylists: Int,
        maxTracksPerPlaylist: Int,
        onStatus: (String) -> Unit
    ): List<SpotifyPlaylistSeed> {
        val result = mutableListOf<SpotifyPlaylistSeed>()
        val req = Request.Builder()
            .url("$API_BASE/me/playlists?limit=${maxPlaylists.coerceIn(1, 50)}")
            .header("Authorization", "Bearer $token")
            .header("app-platform", "WebPlayer")
            .header("Origin", "https://open.spotify.com")
            .header("Referer", "https://open.spotify.com/")
            .build()
        val bodyStr = httpClient.newCall(req).execute().use { res ->
            if (!res.isSuccessful) return@use null
            res.body?.string().orEmpty()
        } ?: return result
        val items = JsonParser.parseString(bodyStr).asJsonObject.getAsJsonArray("items") ?: return result
        for (el in items) {
            if (el.isJsonNull) continue
            val plObj = el.asJsonObject
            val id = plObj.get("id")?.asString.orEmpty()
            val name = plObj.get("name")?.asString?.trim().orEmpty()
            if (id.isBlank() || name.isBlank()) continue
            val coverUrl = plObj.getAsJsonArray("images")
                ?.firstOrNull()?.takeIf { !it.isJsonNull }?.asJsonObject?.get("url")?.asString.orEmpty()
            onStatus("Reading \"$name\"…")
            val tracks = fetchPlaylistTracksRest(token, id, maxTracksPerPlaylist)
            if (tracks.isNotEmpty()) result.add(SpotifyPlaylistSeed(id, name, coverUrl, tracks))
        }
        return result
    }

    private fun fetchPlaylistTracksRest(token: String, playlistId: String, maxTracks: Int): List<SpotifyTrackSeed> {
        val out = mutableListOf<SpotifyTrackSeed>()
        var endpointPath = "items"
        var offset = 0
        val pageSize = 50
        while (out.size < maxTracks) {
            val req = Request.Builder()
                .url("$API_BASE/playlists/$playlistId/$endpointPath?limit=$pageSize&offset=$offset")
                .header("Authorization", "Bearer $token")
                .header("app-platform", "WebPlayer")
                .header("Origin", "https://open.spotify.com")
                .header("Referer", "https://open.spotify.com/")
                .build()
            val bodyStr = httpClient.newCall(req).execute().use { res ->
                val raw = res.body?.string().orEmpty()
                if (!res.isSuccessful) {
                    if (endpointPath == "items" && offset == 0 && (res.code == 400 || res.code == 403 || res.code == 404)) {
                        endpointPath = "tracks"
                        return@use "RETRY_LEGACY"
                    }
                    return@use null
                }
                raw
            } ?: break
            if (bodyStr == "RETRY_LEGACY") continue
            val root = JsonParser.parseString(bodyStr).asJsonObject
            val items = root.getAsJsonArray("items") ?: break
            if (items.size() == 0) break
            for (el in items) {
                if (out.size >= maxTracks) break
                val itemObj = el.asJsonObject
                val trackObj = itemObj.getAsJsonObject("track") ?: itemObj.getAsJsonObject("item") ?: continue
                parseTrackSeed(trackObj)?.let { out.add(it) }
            }
            if (root.get("next")?.isJsonNull != false) break
            offset += pageSize
        }
        return out
    }

    private fun parseTrackSeed(trackObj: JsonObject): SpotifyTrackSeed? {
        val title = trackObj.get("name")?.asString?.trim().orEmpty()
        if (title.isBlank()) return null
        val artists = trackObj.getAsJsonArray("artists")
            ?.mapNotNull { it.asJsonObject.get("name")?.asString?.trim()?.takeIf(String::isNotBlank) }
            ?.joinToString(", ")
            .orEmpty()
        val albumObj = trackObj.getAsJsonObject("album")
        val album = albumObj?.get("name")?.asString.orEmpty()
        val artworkUrl = albumObj?.getAsJsonArray("images")
            ?.firstOrNull()?.asJsonObject?.get("url")?.asString.orEmpty()
        val durationSec = ((trackObj.get("duration_ms")?.asLong ?: 0L) / 1000L).toInt()
        return SpotifyTrackSeed(title, artists, album, durationSec, artworkUrl)
    }

    private fun extractSpotifyErrorMessage(raw: String): String? {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return null
        val jsonMsg = runCatching {
            val obj = JsonParser.parseString(trimmed).asJsonObject
            obj.getAsJsonObject("error")?.get("message")?.asString
                ?: obj.get("message")?.asString
                ?: obj.get("error_description")?.asString
        }.getOrNull()?.trim()?.takeIf { it.isNotBlank() }
        if (jsonMsg != null) return jsonMsg
        return trimmed.replace(Regex("\\s+"), " ").take(160)
    }

    fun markSyncedNow() {
        prefs.edit().putLong(KEY_LAST_SYNC_MS, System.currentTimeMillis()).apply()
    }

    fun disconnect() {
        prefs.edit().clear().apply()
        runCatching {
            val cm = CookieManager.getInstance()
            cm.removeAllCookies(null)
            cm.flush()
        }
    }

    private fun generateRandomUrlSafe(length: Int): String {
        val bytes = ByteArray(length)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP).take(length)
    }

    private fun sha256Base64Url(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.US_ASCII))
        return Base64.encodeToString(digest, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
    }
}
