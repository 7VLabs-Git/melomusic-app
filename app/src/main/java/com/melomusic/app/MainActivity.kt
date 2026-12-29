// File: app/src/main/java/com/melomusic/app/MainActivity.kt
package com.melomusic.app

import androidx.compose.ui.layout.positionInParent
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.CacheWriter
import com.melomusic.app.R
import com.melomusic.app.playback.MeloAudioCache
import com.melomusic.app.playback.PlaybackQueueManager
import com.melomusic.app.playback.SleepTimerManager
import com.melomusic.app.playback.formatSleepTimerCountdown
import com.melomusic.app.ui.BuyMeAChaiDialog
import com.melomusic.app.ui.AccountPushOverDrawer
import com.melomusic.app.ui.AppearanceTutorialOverlay
import com.melomusic.app.ui.AppearanceTutorialStep
import com.melomusic.app.ui.ArtistDetailScene
import com.melomusic.app.ui.DarkMeloColors
import com.melomusic.app.ui.DownloadQualityModalSheet
import com.melomusic.app.ui.ForceDarkMeloTheme
import com.melomusic.app.ui.LegalCompliancePrefs
import com.melomusic.app.ui.LightMeloColors
import com.melomusic.app.ui.LocalAudioModalSheet
import com.melomusic.app.ui.LocalIsLightMode
import com.melomusic.app.ui.LocalMeloColors
import com.melomusic.app.ui.LocalSpecialTheme
import com.melomusic.app.ui.MeloSpecialTheme
import com.melomusic.app.ui.MeloTheme
import com.melomusic.app.ui.MeloThemeMode
import com.melomusic.app.ui.SakuraAmbientHeader
import com.melomusic.app.ui.SakuraMeloColors
import com.melomusic.app.ui.SakuraWaveTransitionOverlay
import com.melomusic.app.ui.SleepTimerModalSheet
import com.melomusic.app.ui.SpideyAmbientHeader
import com.melomusic.app.ui.SpideyMeloColors
import com.melomusic.app.ui.SpideyTransitionOverlay
import com.melomusic.app.ui.ConnectAppsScene
import com.melomusic.app.ui.drawBenDayHalftone
import com.melomusic.app.ui.drawCornerSpiderWeb
import com.melomusic.app.ui.drawNycSkyline
import com.melomusic.app.ui.drawSpiderEmblem
import com.melomusic.app.ui.SoftwareUpdateScene
import com.melomusic.app.ui.SonicImporterModalSheet
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import java.util.concurrent.ConcurrentHashMap
import com.melomusic.app.data.AuthResult
import com.melomusic.app.data.CloudVaultSnapshot
import com.melomusic.app.data.SpotifyAuthResult
import com.melomusic.app.data.SpotifySyncManager
import com.melomusic.app.data.YouTubeMusicSyncManager
import com.melomusic.app.playback.MeloEqualizerManager
import com.melomusic.app.ui.EqualizerScene
import com.melomusic.app.ui.SpotifyWebLoginOverlay
import com.melomusic.app.ui.YouTubeMusicLoginOverlay
import com.melomusic.app.data.SupabaseSyncManager
import android.Manifest
import android.app.Activity
import android.app.DownloadManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.net.ConnectivityManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.PowerManager
import android.util.LruCache
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.PlaylistAdd
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import android.view.inputmethod.InputMethodManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.util.UnstableApi
import coil.compose.AsyncImage
import coil.imageLoader
import coil.request.ImageRequest
import coil.request.SuccessResult
import com.google.gson.Gson
import com.google.gson.JsonParser
import com.google.gson.reflect.TypeToken
import com.melomusic.app.data.JioSaavnRepository
import com.melomusic.app.data.LyricLine
import com.melomusic.app.data.MeloVaultDatabase
import com.melomusic.app.data.Song
import com.melomusic.app.data.VaultEntryEntity
import com.melomusic.app.playback.MusicService
import com.melomusic.app.playback.PlayerConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.absoluteValue
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val VoidBlack: Color @Composable get() = MeloTheme.colors.voidBg
private val DeepSurface: Color @Composable get() = MeloTheme.colors.deepSurface
private val GlassSurface: Color @Composable get() = MeloTheme.colors.glassSurface
private val TextPure: Color @Composable get() = MeloTheme.colors.textPure
private val TextMuted: Color @Composable get() = MeloTheme.colors.textMuted
private val TextSubtle: Color @Composable get() = MeloTheme.colors.textSubtle
private val MeloAccent: Color @Composable get() = MeloTheme.accentPrimary

val PRESET_COVERS = listOf(
    "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=800&q=85", // Liquid Obsidian & Gold 3D Silk
    "https://images.unsplash.com/photo-1634017839464-5c339ebe3cb4?w=800&q=85", // Iridescent Cyber Chromatic Glass
    "https://cdn.pixabay.com/photo/2023/12/07/11/11/girl-8435339_640.png", // moody Classical Fine-Art Oil Painting
    "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=800&q=85", // Crimson Eclipse & Dark Mist
    "https://images.unsplash.com/photo-1604871000636-074fa5117945?w=800&q=85", // Neon Tokyo Midnight Rain & Bokeh
    "https://images.unsplash.com/photo-1614850523459-c2f4c699c52e?w=800&q=85", // Deep Amethyst & Velvet Fluid Wave
    "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=800&q=85"  // Vintage Vinyl & Warm Analog Neon
)

enum class MeloTab(val label: String, val icon: ImageVector, val activeTint: Color) {
    HOME("Home", Icons.Rounded.Home, Color(0xFFFF5252)),
    EXPLORE("Explore", Icons.Rounded.Explore, Color(0xFF00E5FF)),
    LIBRARY("My World", Icons.Rounded.LibraryMusic, Color(0xFFFFD54F))
}

enum class PlayerTier { MINI, EXPANDED, CINEMATIC }

sealed class NavRoute {
    object Main : NavRoute()
    object AuthPortal : NavRoute()
    object ProfilePortal : NavRoute()
    object CreatePlaylist : NavRoute()
    data class PlaylistDetail(val name: String, val cover: String, val songs: List<Song>) : NavRoute()
    object LikedSongs : NavRoute()
    object RecentlyPlayed : NavRoute()
    object Downloads : NavRoute()
    object SoftwareUpdate : NavRoute()
    object ConnectApps : NavRoute()
    object Equalizer : NavRoute()
    data class ArtistDetail(val artistName: String) : NavRoute()
}

data class UserPlaylist(
    var name: String,
    var coverUrl: String,
    val songs: MutableList<Song> = mutableListOf()
)

const val MODE_SHUFFLE = 0
const val MODE_REPEAT_ALL = 1
const val MODE_REPEAT_ONE = 2
private const val UPDATE_NOTIFICATION_ID = 5050
private const val UPDATE_CHANNEL_ID = "melo_updates_channel"

@UnstableApi
@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalFoundationApi::class
)
class MainActivity : ComponentActivity() {

    private lateinit var player: PlayerConnection
    private val saavnRepository by lazy { JioSaavnRepository(this) }
    private val vaultDb by lazy { MeloVaultDatabase.getInstance(this) }

    private val supabaseSync by lazy { SupabaseSyncManager(this, httpClient, gson) }
    private val spotifySync by lazy { SpotifySyncManager(this, httpClient) }
    private val ytMusicSync by lazy { YouTubeMusicSyncManager(this, httpClient) }
    private var spotifySyncJob: Job? = null
    private var ytMusicSyncJob: Job? = null
    private var isSpotifyConnected by mutableStateOf(false)
    private var isSpotifySyncing by mutableStateOf(false)
    private var spotifySyncProgress by mutableFloatStateOf(0f)
    private var spotifySyncStatus by mutableStateOf("")
    private var spotifyAutoSyncEnabled by mutableStateOf(true)
    private var spotifyLastSyncAtMs by mutableLongStateOf(0L)
    private var isYtMusicConnected by mutableStateOf(false)
    private var isYtMusicSyncing by mutableStateOf(false)
    private var ytMusicSyncProgress by mutableFloatStateOf(0f)
    private var ytMusicSyncStatus by mutableStateOf("")
    private var ytMusicAutoSyncEnabled by mutableStateOf(true)
    private var ytMusicLastSyncAtMs by mutableLongStateOf(0L)
    private var showYtMusicLogin by mutableStateOf(false)
    private var showSpotifyWebLogin by mutableStateOf(false)
    private var cloudSyncDebounceJob: Job? = null

    private fun scheduleCloudVaultSync() {
        if (!supabaseSync.isLoggedIn) return
        cloudSyncDebounceJob?.cancel()
        cloudSyncDebounceJob = lifecycleScope.launch {
            delay(1200) // Debounce rapid likes/edits into a single atomic cloud push
            supabaseSync.pushCloudVault(
                CloudVaultSnapshot(
                    displayName = userProfileName.orEmpty(),
                    likedSongs = likedSongsList.toList(),
                    playlists = userPlaylists.toList(),
                    recentSongs = recentlyPlayedList.toList(),
                    savedQueue = currentQueue.take(40).toList()
                )
            )
        }
    }

    private fun applyCloudVaultToLocal(vault: CloudVaultSnapshot) {
        userProfileName = vault.displayName.ifBlank { null }
        prefs.edit().putString("user_profile_name", userProfileName).apply()

        likedSongsList.clear()
        likedSongsList.addAll(vault.likedSongs)
        saveVaultPayloadAsync("liked_songs", likedSongsList.toList())

        userPlaylists.clear()
        userPlaylists.addAll(vault.playlists)
        saveVaultPayloadAsync("user_playlists", userPlaylists.toList())

        recentlyPlayedList.clear()
        recentlyPlayedList.addAll(vault.recentSongs)
        saveVaultPayloadAsync("recent_songs", recentlyPlayedList.toList())

        if (vault.savedQueue.isNotEmpty() && currentQueue.isEmpty()) {
            currentQueue.addAll(vault.savedQueue)
            currentQueueIndex = 0
            persistQueueState()
        }
    }

    private fun performFullLogout() {
        cloudSyncDebounceJob?.cancel()
        supabaseSync.signOut()
        userProfileName = null
        likedSongsList.clear()
        userPlaylists.clear()
        recentlyPlayedList.clear()
        prefs.edit()
            .remove("user_profile_name")
            .putString("liked_songs", "[]")
            .putString("user_playlists", "[]")
            .putString("recent_songs", "[]")
            .apply()
        saveVaultPayloadAsync("liked_songs", emptyList<Song>())
        saveVaultPayloadAsync("user_playlists", emptyList<UserPlaylist>())
        saveVaultPayloadAsync("recent_songs", emptyList<Song>())
        Toast.makeText(this, "Signed out of MeloMusic", Toast.LENGTH_SHORT).show()
    }

    private val httpClient = OkHttpClient.Builder().followRedirects(true).build()
    private val gson = Gson()
    private lateinit var prefs: SharedPreferences

    // In-memory LRU cache for extracted artwork palette colors (increased to 120 entries)
    private val artworkPaletteCache = LruCache<String, Pair<Color, Color>>(120)

    // Pre-resolved stream URL cache + active CacheWriter jobs so screen-off transitions are 0ms
    private val preResolvedStreamUrls = ConcurrentHashMap<String, String>()
    private val activeAutoCacheJobs = ConcurrentHashMap<String, Job>()
    private val autoCacheDataSourceFactory by lazy {
        MeloAudioCache.createDataSourceFactory(this) as CacheDataSource.Factory
    }

    private fun prewarmAndAutoCacheUpcomingTracks() {
        val snapshot = currentQueue.toList()
        val startIdx = currentQueueIndex
        if (snapshot.isEmpty()) return

        // Pre-resolve URLs, pre-extract palettes, and pre-cache audio bytes for the next 2 upcoming tracks
        val upcomingTracks = (1..2).mapNotNull { offset ->
            snapshot.getOrNull((startIdx + offset) % snapshot.size)
        }.distinctBy { it.id }

        upcomingTracks.forEach { upcomingSong ->
            // 1. Pre-extract artwork palette into LruCache so track switch has 0ms bitmap overhead
            if (upcomingSong.thumbnailUrl.isNotBlank() && artworkPaletteCache.get(upcomingSong.thumbnailUrl) == null) {
                lifecycleScope.launch(Dispatchers.IO) {
                    extractTwoDominantColorsAndBitmap(this@MainActivity, upcomingSong.thumbnailUrl)
                }
            }

            // 2. Pre-resolve stream URL and pre-cache first 3MB into MeloAudioCache for offline/screen-off resilience
            if (activeAutoCacheJobs.containsKey(upcomingSong.id)) return@forEach
            val job = lifecycleScope.launch(Dispatchers.IO) {
                try {
                    val localUri = resolvePlayableUrl(upcomingSong)
                    if (localUri != null) {
                        preResolvedStreamUrls[upcomingSong.id] = localUri
                        return@launch
                    }
                    val streamUrl = preResolvedStreamUrls[upcomingSong.id]
                        ?: saavnRepository.getStreamUrl(upcomingSong)
                        ?: saavnRepository.getRemoteDecryptedUrl(upcomingSong)

                    if (!streamUrl.isNullOrBlank()) {
                        preResolvedStreamUrls[upcomingSong.id] = streamUrl
                        val dataSpec = DataSpec.Builder()
                            .setUri(Uri.parse(streamUrl))
                            .setLength(3L * 1024L * 1024L) // Pre-cache 3MB (~1.5 mins at 320kbps) per upcoming track
                            .build()
                        CacheWriter(
                            autoCacheDataSourceFactory.createDataSource(),
                            dataSpec,
                            null,
                            null
                        ).cache()
                    }
                } catch (_: Exception) {
                } finally {
                    activeAutoCacheJobs.remove(upcomingSong.id)
                }
            }
            activeAutoCacheJobs[upcomingSong.id] = job
        }
    }

    private val askNotifications =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    private val userPlaylists = mutableStateListOf<UserPlaylist>()
    private val likedSongsList = mutableStateListOf<Song>()
    private val recentlyPlayedList = mutableStateListOf<Song>()
    private val downloadedSongsList = mutableStateListOf<Song>()
    private val playbackHistory = mutableListOf<Song>()
    private val downloadProgressMap = mutableStateMapOf<String, Float>()

    // Hoisted Home Feed Caches so switching tabs is 0ms and never re-fetches unnecessarily
    private var cachedTopPicks by mutableStateOf<List<Song>>(emptyList())
    private var cachedDhhHits by mutableStateOf<List<Song>>(emptyList())
    private var cachedPunjabiWave by mutableStateOf<List<Song>>(emptyList())
    private var cachedJumpBackIn by mutableStateOf<List<Song>>(emptyList())
    private var cachedLofiSanctuary by mutableStateOf<List<Song>>(emptyList())
    private var cachedIndieAcoustic by mutableStateOf<List<Song>>(emptyList())
    private var cachedGlobalCharts by mutableStateOf<List<Song>>(emptyList())
    private var cachedRetroClassics by mutableStateOf<List<Song>>(emptyList())
    private var cachedPhonkDrive by mutableStateOf<List<Song>>(emptyList())
    private var cachedWorkoutPump by mutableStateOf<List<Song>>(emptyList())
    private var cachedSufiSoul by mutableStateOf<List<Song>>(emptyList())
    private var cachedInstrumentalFocus by mutableStateOf<List<Song>>(emptyList())
    private var cachedHomeFilter by mutableStateOf<String?>(null)
    private var isHomeFeedLoaded by mutableStateOf(false)

    private var currentQueue = mutableStateListOf<Song>()
    private var currentQueueIndex by mutableIntStateOf(0)

    // Isolated position & duration states — read ONLY via lambdas in leaf composables!
    private var currentPlaybackPositionMs by mutableFloatStateOf(0f)
    private var currentTrackDurationMs by mutableFloatStateOf(0f)
    private var isUserSeeking by mutableStateOf(false)
    private var playMode by mutableIntStateOf(MODE_REPEAT_ALL)
    private var userPausedManually = false


    private var userProfileName by mutableStateOf<String?>(null)
    private var themeMode by mutableStateOf(MeloThemeMode.DARK)
    private var specialTheme by mutableStateOf(MeloSpecialTheme.NONE)
    private var currentRoute by mutableStateOf<NavRoute>(NavRoute.Main)
    private var updateReturnRoute by mutableStateOf<NavRoute>(NavRoute.Main)
    private var playlistReturnRoute by mutableStateOf<NavRoute>(NavRoute.Main)
    private var updateVersion by mutableStateOf<String?>(null)
    private var updateNotes by mutableStateOf("")
    private var updateUrl by mutableStateOf("")
    private var updateSizeBytes by mutableLongStateOf(0L)
    private var updatePublishedDate by mutableStateOf("")
    private var updateCheckError by mutableStateOf<String?>(null)
    private var lastUpdateCheckTimeMs by mutableLongStateOf(0L)
    private var isCheckingUpdate by mutableStateOf(false)
    private var isDownloadingUpdate by mutableStateOf(false)
    private var updateDownloadProgress by mutableFloatStateOf(0f)
    private var updateDownloadedBytes by mutableLongStateOf(0L)
    private var updateTotalBytes by mutableLongStateOf(0L)
    private var isUpdateReadyToInstall by mutableStateOf(false)
    private var updateDownloadError by mutableStateOf<String?>(null)
    private var updatePollJob: Job? = null
    private var downloadId by mutableLongStateOf(-1L)

    private val sleepTimer by lazy { SleepTimerManager(this, lifecycleScope) }
    private var backgroundPlaybackJob: Job? = null
    private var activeMoodOrMixJob: Job? = null

    private val currentAppVersionName: String
        get() = "v${BuildConfig.VERSION_NAME.removePrefix("v")}"

    private val updateReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val id = intent?.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1)
            if (id == downloadId && id != -1L && context != null) {
                isDownloadingUpdate = false
                val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
                val cursor = dm?.query(DownloadManager.Query().setFilterById(id))
                var succeeded = false
                cursor?.use {
                    if (it.moveToFirst()) {
                        val statusIdx = it.getColumnIndex(DownloadManager.COLUMN_STATUS)
                        if (statusIdx != -1) {
                            succeeded = it.getInt(statusIdx) == DownloadManager.STATUS_SUCCESSFUL
                        }
                    }
                }
                if (succeeded) {
                    updateDownloadProgress = 1f
                    isUpdateReadyToInstall = true
                    updateDownloadError = null
                    installApk(context)
                } else {
                    updateDownloadError = "Download failed. Please try again."
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            askNotifications.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        prefs = getSharedPreferences("melo_vault", Context.MODE_PRIVATE)
        userProfileName = prefs.getString("user_profile_name", null)
        themeMode = MeloThemeMode.fromPref(prefs.getString("theme_mode", MeloThemeMode.DARK.prefKey))
        specialTheme = when (val saved = prefs.getString("special_theme_mode", null)) {
            null -> if (prefs.getBoolean("sakura_mode_enabled", false)) MeloSpecialTheme.SAKURA else MeloSpecialTheme.NONE
            else -> MeloSpecialTheme.fromPref(saved)
        }
        loadPersistedStateAsync()

        createUpdateNotificationChannel()
        ContextCompat.registerReceiver(
            this,
            updateReceiver,
            IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE),
            ContextCompat.RECEIVER_EXPORTED
        )

        MusicService.onSkipNextRequested = {
            lifecycleScope.launch(Dispatchers.Main.immediate) { playNext() }
        }
        MusicService.onSkipPreviousRequested = {
            lifecycleScope.launch(Dispatchers.Main.immediate) { playPrev() }
        }
        MusicService.onToggleLikeRequested = { targetSong ->
            lifecycleScope.launch(Dispatchers.Main.immediate) { toggleLikeSong(targetSong) }
        }
        MusicService.onCyclePlayModeRequested = {
            lifecycleScope.launch(Dispatchers.Main.immediate) {
                playMode = when (playMode) {
                    MODE_REPEAT_ALL -> MODE_REPEAT_ONE
                    MODE_REPEAT_ONE -> MODE_SHUFFLE
                    else -> MODE_REPEAT_ALL
                }
                PlaybackQueueManager.setPlayMode(playMode)
                MusicService.syncNotificationControls()
            }
        }
        MusicService.onTrackEndedAutoAdvance = {
            lifecycleScope.launch(Dispatchers.Main.immediate) {
                if (sleepTimer.consumeStopAfterCurrentTrack()) {
                    userPausedManually = true
                    player.pause()
                    return@launch
                }
                if (!userPausedManually) {
                    val activeId = player.state.value.song?.id
                    if (activeId == null || lastAutoAdvancedSongId != activeId) {
                        lastAutoAdvancedSongId = activeId
                        playNext()
                    }
                }
            }
        }
        MusicService.onTrackAutoTransitioned = {
            if (sleepTimer.consumeStopAfterCurrentTrack()) {
                lifecycleScope.launch(Dispatchers.Main.immediate) {
                    userPausedManually = true
                    player.pause()
                }
                true
            } else {
                false
            }
        }
        MusicService.onPlaybackErrorRecovery = {
            lifecycleScope.launch(Dispatchers.Main.immediate) {
                val currentSong = player.state.value.song ?: currentQueue.getOrNull(currentQueueIndex)
                if (currentSong != null && !userPausedManually) {
                    val resumePosMs = maxOf(
                        currentPlaybackPositionMs.toLong(),
                        player.state.value.positionMs
                    ).coerceAtLeast(0L)
                    preResolvedStreamUrls.remove(currentSong.id)
                    saavnRepository.clearStreamCache()
                    player.play(currentSong, startPositionMs = resumePosMs) { target ->
                        saavnRepository.getStreamUrl(target)?.also {
                            preResolvedStreamUrls[target.id] = it
                        } ?: resolvePlayableUrl(target)
                            ?: saavnRepository.getRemoteDecryptedUrl(target)
                    }
                }
            }
        }

        player = PlayerConnection(this, lifecycleScope)
        player.connect {
            lifecycleScope.launch(Dispatchers.IO) {
                val lastSongJson = vaultDb.vaultDao().getPayload("last_active_song")
                    ?: prefs.getString("last_active_song", null)
                val fallbackSong = if (!lastSongJson.isNullOrBlank()) {
                    runCatching { gson.fromJson(lastSongJson, Song::class.java) }.getOrNull()
                } else {
                    withContext(Dispatchers.Main) {
                        currentQueue.getOrNull(currentQueueIndex)
                            ?: recentlyPlayedList.firstOrNull()
                    }
                }
                if (fallbackSong != null) {
                    withContext(Dispatchers.Main) {
                        player.restoreLastSongIfIdle(fallbackSong)
                    }
                }
            }
        }

        startBackgroundPlaybackTracker()
        MeloEqualizerManager.init(this)
        checkGithubForUpdates(silentBackgroundCheck = true)

        isSpotifyConnected = spotifySync.isConnected
        spotifyAutoSyncEnabled = spotifySync.autoSyncEnabled
        spotifyLastSyncAtMs = spotifySync.lastSyncAtMs

        isYtMusicConnected = ytMusicSync.isConnected
        ytMusicAutoSyncEnabled = ytMusicSync.autoSyncEnabled
        ytMusicLastSyncAtMs = ytMusicSync.lastSyncAtMs

        if (intent?.getBooleanExtra("OPEN_UPDATE_SHEET", false) == true) {
            updateReturnRoute = NavRoute.Main
            currentRoute = NavRoute.SoftwareUpdate
        }
        handleGoogleOAuthRedirect(intent)
        handleSpotifyOAuthRedirect(intent)

        // Quiet background auto-sync if user connected Spotify & enabled auto-sync (>15 min cooldown)
        if (spotifySync.isConnected && spotifySync.autoSyncEnabled &&
            (System.currentTimeMillis() - spotifySync.lastSyncAtMs) > 15L * 60L * 1000L
        ) {
            lifecycleScope.launch {
                delay(2800)
                if (spotifySync.isConnected && !isSpotifySyncing) {
                    startSpotifyLibrarySync(silent = true)
                }
            }
        }
        // Quiet background auto-sync for YouTube Music
        if (ytMusicSync.isConnected && ytMusicSync.autoSyncEnabled &&
            (System.currentTimeMillis() - ytMusicSync.lastSyncAtMs) > 15L * 60L * 1000L
        ) {
            lifecycleScope.launch {
                delay(3600)
                if (ytMusicSync.isConnected && !isYtMusicSyncing) {
                    startYtMusicLibrarySync(silent = true)
                }
            }
        }

        setContent {
            val systemDark = isSystemInDarkTheme()
            val isLight = when (specialTheme) {
                MeloSpecialTheme.SAKURA -> true
                MeloSpecialTheme.SPIDEY -> false
                MeloSpecialTheme.NONE -> when (themeMode) {
                    MeloThemeMode.LIGHT -> true
                    MeloThemeMode.DARK -> false
                    MeloThemeMode.SYSTEM -> !systemDark
                }
            }
            val palette = when (specialTheme) {
                MeloSpecialTheme.SAKURA -> SakuraMeloColors
                MeloSpecialTheme.SPIDEY -> SpideyMeloColors
                MeloSpecialTheme.NONE -> if (isLight) LightMeloColors else DarkMeloColors
            }
            CompositionLocalProvider(
                LocalMeloColors provides palette,
                LocalIsLightMode provides isLight,
                LocalSpecialTheme provides specialTheme
            ) {
                MeloRoot()
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra("OPEN_UPDATE_SHEET", false)) {
            updateReturnRoute = NavRoute.Main
            currentRoute = NavRoute.SoftwareUpdate
        }
        handleGoogleOAuthRedirect(intent)
        handleSpotifyOAuthRedirect(intent)
    }

    private fun handleSpotifyOAuthRedirect(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "melomusic" && data.host == "spotify-callback") {
            intent.data = null
            lifecycleScope.launch {
                when (val res = spotifySync.completeOAuthCallback(data)) {
                    is SpotifyAuthResult.Success -> {
                        isSpotifyConnected = true
                        spotifyAutoSyncEnabled = spotifySync.autoSyncEnabled
                        currentRoute = NavRoute.ConnectApps
                        Toast.makeText(
                            this@MainActivity,
                            "Connected Spotify as ${res.displayName}!",
                            Toast.LENGTH_SHORT
                        ).show()
                        startSpotifyLibrarySync(silent = false)
                    }
                    is SpotifyAuthResult.Error -> {
                        Toast.makeText(this@MainActivity, res.message, Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun startSpotifyLibrarySync(silent: Boolean) {
        if (!spotifySync.isConnected || isSpotifySyncing) return
        spotifySyncJob?.cancel()
        spotifySyncJob = lifecycleScope.launch {
            isSpotifySyncing = true
            spotifySyncProgress = 0f
            spotifySyncStatus = "Connecting to Spotify…"

            val payloadResult = spotifySync.fetchLibraryPayload(
                onStatus = { msg ->
                    lifecycleScope.launch(Dispatchers.Main) {
                        spotifySyncStatus = msg
                    }
                }
            )
            val payload = payloadResult.getOrNull()
            if (payload == null) {
                isSpotifySyncing = false
                spotifySyncStatus = payloadResult.exceptionOrNull()?.message ?: "Spotify sync failed."
                if (!silent) {
                    Toast.makeText(this@MainActivity, spotifySyncStatus, Toast.LENGTH_LONG).show()
                }
                return@launch
            }

            val totalTracks = payload.likedTracks.size + payload.playlists.sumOf { it.tracks.size }
            if (totalTracks == 0) {
                spotifySync.markSyncedNow()
                spotifyLastSyncAtMs = spotifySync.lastSyncAtMs
                isSpotifySyncing = false
                spotifySyncProgress = 1f
                spotifySyncStatus = "No new tracks found in Spotify."
                return@launch
            }

            var processed = 0
            val existingLikedIds = likedSongsList.mapTo(mutableSetOf()) { it.id }
            var syncedLikedCount = 0

            // 1. Resolve & merge Liked Songs in parallel batches (real-time updates in My World)
            for (batch in payload.likedTracks.chunked(6)) {
                val matches = coroutineScope {
                    batch.map { seed ->
                        async(Dispatchers.IO) {
                            val query = "${seed.title} ${seed.artist}".trim()
                            runCatching {
                                saavnRepository.searchSongsUnified(query).firstOrNull()
                            }.getOrNull()
                        }
                    }.awaitAll()
                }
                val freshLiked = matches.filterNotNull().filter { existingLikedIds.add(it.id) }
                if (freshLiked.isNotEmpty()) {
                    likedSongsList.addAll(0, freshLiked)
                    syncedLikedCount += freshLiked.size
                    persistLikedSongs()
                }
                processed += batch.size
                spotifySyncProgress = processed.toFloat() / totalTracks.toFloat()
                spotifySyncStatus = "Syncing Liked Songs ($processed/$totalTracks)…"
            }

            // 2. Resolve & merge Playlists in parallel batches (show each playlist immediately as it finishes)
            var syncedPlaylistCount = 0
            for (plSeed in payload.playlists) {
                val resolvedTracks = mutableListOf<Song>()
                val seenIds = mutableSetOf<String>()
                for (batch in plSeed.tracks.chunked(6)) {
                    val matches = coroutineScope {
                        batch.map { seed ->
                            async(Dispatchers.IO) {
                                val query = "${seed.title} ${seed.artist}".trim()
                                runCatching {
                                    saavnRepository.searchSongsUnified(query).firstOrNull()
                                }.getOrNull()
                            }
                        }.awaitAll()
                    }
                    for (match in matches) {
                        if (match != null && seenIds.add(match.id)) {
                            resolvedTracks.add(match)
                        }
                    }
                    processed += batch.size
                    spotifySyncProgress = processed.toFloat() / totalTracks.toFloat()
                    spotifySyncStatus = "Syncing \"${plSeed.name}\" ($processed/$totalTracks)…"
                }
                if (resolvedTracks.isNotEmpty()) {
                    val existingIdx = userPlaylists.indexOfFirst {
                        it.name.equals(plSeed.name, ignoreCase = true)
                    }
                    val cover = plSeed.coverUrl.ifBlank { resolvedTracks.first().thumbnailUrl }
                    if (existingIdx != -1) {
                        userPlaylists[existingIdx] = UserPlaylist(
                            name = userPlaylists[existingIdx].name,
                            coverUrl = cover,
                            songs = resolvedTracks.toMutableList()
                        )
                    } else {
                        userPlaylists.add(
                            UserPlaylist(
                                name = plSeed.name,
                                coverUrl = cover,
                                songs = resolvedTracks.toMutableList()
                            )
                        )
                    }
                    syncedPlaylistCount++
                    persistUserPlaylists()
                }
            }
            scheduleCloudVaultSync()

            spotifySync.markSyncedNow()
            spotifyLastSyncAtMs = spotifySync.lastSyncAtMs
            spotifySyncProgress = 1f
            isSpotifySyncing = false
            spotifySyncStatus = "Synced $syncedLikedCount liked songs & $syncedPlaylistCount playlists!"
            if (!silent) {
                Toast.makeText(this@MainActivity, spotifySyncStatus, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun startYtMusicLibrarySync(silent: Boolean) {
        if (!ytMusicSync.isConnected || isYtMusicSyncing) return
        ytMusicSyncJob?.cancel()
        ytMusicSyncJob = lifecycleScope.launch {
            isYtMusicSyncing = true
            ytMusicSyncProgress = 0f
            ytMusicSyncStatus = "Connecting to YouTube Music…"

            val payloadResult = ytMusicSync.fetchLibraryPayload(
                onStatus = { msg ->
                    lifecycleScope.launch(Dispatchers.Main) {
                        ytMusicSyncStatus = msg
                    }
                }
            )
            val payload = payloadResult.getOrNull()
            if (payload == null) {
                isYtMusicSyncing = false
                ytMusicSyncStatus = payloadResult.exceptionOrNull()?.message ?: "YouTube Music sync failed."
                if (!silent) {
                    Toast.makeText(this@MainActivity, ytMusicSyncStatus, Toast.LENGTH_LONG).show()
                }
                return@launch
            }

            val totalTracks = payload.likedTracks.size + payload.playlists.sumOf { it.tracks.size }
            if (totalTracks == 0) {
                ytMusicSync.markSyncedNow()
                ytMusicLastSyncAtMs = ytMusicSync.lastSyncAtMs
                isYtMusicSyncing = false
                ytMusicSyncProgress = 1f
                ytMusicSyncStatus = "No tracks found in YouTube Music."
                return@launch
            }

            var processed = 0
            val existingLikedIds = likedSongsList.mapTo(mutableSetOf()) { it.id }
            var syncedLikedCount = 0

            // 1. Resolve & merge Liked Music in parallel batches
            for (batch in payload.likedTracks.chunked(6)) {
                val matches = coroutineScope {
                    batch.map { seed ->
                        async(Dispatchers.IO) {
                            val query = "${seed.title} ${seed.artist}".trim()
                            runCatching {
                                saavnRepository.searchSongsUnified(query).firstOrNull()
                            }.getOrNull()
                        }
                    }.awaitAll()
                }
                val freshLiked = matches.filterNotNull().filter { existingLikedIds.add(it.id) }
                if (freshLiked.isNotEmpty()) {
                    likedSongsList.addAll(0, freshLiked)
                    syncedLikedCount += freshLiked.size
                    persistLikedSongs()
                }
                processed += batch.size
                ytMusicSyncProgress = processed.toFloat() / totalTracks.toFloat()
                ytMusicSyncStatus = "Syncing Liked Music ($processed/$totalTracks)…"
            }

            // 2. Resolve & merge Playlists in parallel batches
            var syncedPlaylistCount = 0
            for (plSeed in payload.playlists) {
                val resolvedTracks = mutableListOf<Song>()
                val seenIds = mutableSetOf<String>()
                for (batch in plSeed.tracks.chunked(6)) {
                    val matches = coroutineScope {
                        batch.map { seed ->
                            async(Dispatchers.IO) {
                                val query = "${seed.title} ${seed.artist}".trim()
                                runCatching {
                                    saavnRepository.searchSongsUnified(query).firstOrNull()
                                }.getOrNull()
                            }
                        }.awaitAll()
                    }
                    for (match in matches) {
                        if (match != null && seenIds.add(match.id)) {
                            resolvedTracks.add(match)
                        }
                    }
                    processed += batch.size
                    ytMusicSyncProgress = processed.toFloat() / totalTracks.toFloat()
                    ytMusicSyncStatus = "Syncing \"${plSeed.name}\" ($processed/$totalTracks)…"
                }
                if (resolvedTracks.isNotEmpty()) {
                    val existingIdx = userPlaylists.indexOfFirst {
                        it.name.equals(plSeed.name, ignoreCase = true)
                    }
                    val cover = plSeed.coverUrl.ifBlank { resolvedTracks.first().thumbnailUrl }
                    if (existingIdx != -1) {
                        userPlaylists[existingIdx] = UserPlaylist(
                            name = userPlaylists[existingIdx].name,
                            coverUrl = cover,
                            songs = resolvedTracks.toMutableList()
                        )
                    } else {
                        userPlaylists.add(
                            UserPlaylist(
                                name = plSeed.name,
                                coverUrl = cover,
                                songs = resolvedTracks.toMutableList()
                            )
                        )
                    }
                    syncedPlaylistCount++
                    persistUserPlaylists()
                }
            }
            scheduleCloudVaultSync()

            ytMusicSync.markSyncedNow()
            ytMusicLastSyncAtMs = ytMusicSync.lastSyncAtMs
            ytMusicSyncProgress = 1f
            isYtMusicSyncing = false
            ytMusicSyncStatus = "Synced $syncedLikedCount liked songs & $syncedPlaylistCount playlists!"
            if (!silent) {
                Toast.makeText(this@MainActivity, ytMusicSyncStatus, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun handleGoogleOAuthRedirect(intent: Intent?) {
        val data = intent?.data ?: return
        if (data.scheme == "melomusic" && data.host == "auth-callback") {
            val fragment = data.fragment.orEmpty()
            val params = fragment.split("&").associate {
                val parts = it.split("=", limit = 2)
                parts.getOrElse(0) { "" } to Uri.decode(parts.getOrElse(1) { "" })
            }
            val accessToken = params["access_token"] ?: data.getQueryParameter("access_token")
            val refreshToken = params["refresh_token"] ?: data.getQueryParameter("refresh_token")
            if (!accessToken.isNullOrBlank()) {
                intent.data = null
                lifecycleScope.launch {
                    val localSnapshot = CloudVaultSnapshot(
                        displayName = userProfileName.orEmpty(),
                        likedSongs = likedSongsList.toList(),
                        playlists = userPlaylists.toList(),
                        recentSongs = recentlyPlayedList.toList(),
                        savedQueue = currentQueue.take(40).toList()
                    )
                    val result =
                        supabaseSync.completeOAuthSignIn(accessToken, refreshToken, localSnapshot)
                    withContext(Dispatchers.Main) {
                        if (result is AuthResult.Success) {
                            result.vault?.let { applyCloudVaultToLocal(it) }
                            if (userProfileName.isNullOrBlank() && result.displayName.isNotBlank()) {
                                userProfileName = result.displayName
                                prefs.edit().putString("user_profile_name", userProfileName).apply()
                            }
                            currentRoute = NavRoute.Main
                            Toast.makeText(
                                this@MainActivity,
                                "Signed in with Google!",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else if (result is AuthResult.Error) {
                            Toast.makeText(this@MainActivity, result.message, Toast.LENGTH_LONG)
                                .show()
                        }
                    }
                }
            }
        }
    }

    private var isAppInForeground by mutableStateOf(true)

    override fun onStart() {
        super.onStart()
        isAppInForeground = true
        if (::player.isInitialized) player.setForegroundActive(true)
    }

    override fun onStop() {
        isAppInForeground = false
        if (::player.isInitialized) player.setForegroundActive(false)
        super.onStop()
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= TRIM_MEMORY_UI_HIDDEN) {
            artworkPaletteCache.evictAll()
            if (preResolvedStreamUrls.size > 40) {
                preResolvedStreamUrls.clear()
            }
        }
    }

    override fun onDestroy() {
        backgroundPlaybackJob?.cancel()
        activeMoodOrMixJob?.cancel()
        updatePollJob?.cancel()
        runCatching { unregisterReceiver(updateReceiver) }
        MusicService.onSkipNextRequested = null
        MusicService.onSkipPreviousRequested = null
        MusicService.onToggleLikeRequested = null
        MusicService.onCyclePlayModeRequested = null
        MusicService.onTrackEndedAutoAdvance = null
        MusicService.onTrackAutoTransitioned = null
        MusicService.onPlaybackErrorRecovery = null
        MusicService.onAudioSessionChanged = null
        sleepTimer.release()
        player.release()
        super.onDestroy()
    }

    private var lastAutoAdvancedSongId: String? = null

    private fun startBackgroundPlaybackTracker() {
        backgroundPlaybackJob?.cancel()
        backgroundPlaybackJob = lifecycleScope.launch(Dispatchers.Default) {
            player.state.collect { playbackState ->
                withContext(Dispatchers.Main.immediate) {
                    if (!isUserSeeking) {
                        currentPlaybackPositionMs = playbackState.positionMs.toFloat()
                    }
                    if (playbackState.durationMs > 0L) {
                        currentTrackDurationMs = playbackState.durationMs.toFloat()
                    }

                    val activeId = playbackState.song?.id
                    if (playbackState.isPlaying && activeId != null && playbackState.positionMs in 100..2500) {
                        // Reset guard once the new track is actively playing
                        if (lastAutoAdvancedSongId == activeId) {
                            lastAutoAdvancedSongId = null
                        }
                    }

                    // Trigger auto-advance even when screen is locked
                    val nearEnd = playbackState.durationMs > 15_000L &&
                            playbackState.positionMs >= (playbackState.durationMs - 450L)

                    if ((playbackState.isEnded || (nearEnd && !playbackState.isPlaying)) &&
                        !playbackState.isBuffering &&
                        !userPausedManually &&
                        activeId != null &&
                        lastAutoAdvancedSongId != activeId
                    ) {
                        if (sleepTimer.consumeStopAfterCurrentTrack()) {
                            userPausedManually = true
                            player.pause()
                        } else {
                            lastAutoAdvancedSongId = activeId
                            playNext()
                        }
                    }
                }
            }
        }
    }

    // Off-main-thread Room + SharedPreferences fallback loader
    private fun loadPersistedStateAsync() {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val dao = vaultDb.vaultDao()

                suspend fun readJson(key: String, defaultVal: String): String {
                    val fromRoom = dao.getPayload(key)
                    if (!fromRoom.isNullOrBlank()) return fromRoom
                    val fromPrefs = prefs.getString(key, null)
                    if (!fromPrefs.isNullOrBlank()) {
                        dao.putPayload(VaultEntryEntity(key, fromPrefs))
                        return fromPrefs
                    }
                    return defaultVal
                }

                val likedJson = readJson("liked_songs", "[]")
                val liked: List<Song> =
                    gson.fromJson(likedJson, object : TypeToken<List<Song>>() {}.type)
                        ?: emptyList()

                val recentJson = readJson("recent_songs", "[]")
                val recent: List<Song> =
                    gson.fromJson(recentJson, object : TypeToken<List<Song>>() {}.type)
                        ?: emptyList()

                val dlJson = readJson("downloaded_songs", "[]")
                val downloaded: List<Song> =
                    gson.fromJson(dlJson, object : TypeToken<List<Song>>() {}.type) ?: emptyList()
                val validDownloaded = downloaded.mapNotNull { s ->
                    val resolvedPath = resolvePlayableUrl(s)
                    if (resolvedPath != null) {
                        s.localPath = resolvedPath
                        s
                    } else null
                }

                val savedQueueJson = readJson("saved_queue", "[]")
                val qList: List<Song> =
                    gson.fromJson(savedQueueJson, object : TypeToken<List<Song>>() {}.type)
                        ?: emptyList()
                val savedIdx = prefs.getInt("saved_queue_index", 0)

                val plJson = readJson("user_playlists", "[]")
                val plList: List<UserPlaylist> =
                    gson.fromJson(plJson, object : TypeToken<List<UserPlaylist>>() {}.type)
                        ?: emptyList()

                withContext(Dispatchers.Main) {
                    likedSongsList.clear()
                    likedSongsList.addAll(liked)
                    PlaybackQueueManager.setLikedSongIds(liked.map { it.id }.toSet())
                    MusicService.syncNotificationControls()

                    recentlyPlayedList.clear()
                    recentlyPlayedList.addAll(recent)

                    downloadedSongsList.clear()
                    downloadedSongsList.addAll(validDownloaded)
                    validDownloaded.forEach { downloadProgressMap[it.id] = -1f }

                    if (qList.isNotEmpty() && currentQueue.isEmpty()) {
                        currentQueue.addAll(qList)
                        currentQueueIndex = savedIdx.coerceIn(0, qList.lastIndex)
                    }

                    userPlaylists.clear()
                    userPlaylists.addAll(plList)
                }
                if (supabaseSync.isLoggedIn) {
                    lifecycleScope.launch {
                        supabaseSync.fetchCloudVault()?.let { remoteVault ->
                            applyCloudVaultToLocal(remoteVault)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun saveVaultPayloadAsync(key: String, dataSnapshot: Any) {
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching {
                val json = gson.toJson(dataSnapshot)
                vaultDb.vaultDao().putPayload(VaultEntryEntity(key, json))
                prefs.edit().putString(key, json).apply()
            }
        }
    }

    private fun persistLikedSongs() {
        PlaybackQueueManager.setLikedSongIds(likedSongsList.map { it.id }.toSet())
        MusicService.syncNotificationControls()
        saveVaultPayloadAsync("liked_songs", likedSongsList.toList())
        scheduleCloudVaultSync()
    }

    private fun persistRecentSongs() {
        saveVaultPayloadAsync("recent_songs", recentlyPlayedList.toList())
        scheduleCloudVaultSync()
    }

    private fun persistDownloadedSongs() =
        saveVaultPayloadAsync("downloaded_songs", downloadedSongsList.toList())

    fun persistUserPlaylists() {
        saveVaultPayloadAsync("user_playlists", userPlaylists.toList())
        scheduleCloudVaultSync()
    }

    private fun persistQueueState(activeSong: Song? = currentQueue.getOrNull(currentQueueIndex)) {
        val queueSnapshot = currentQueue.take(40).toList()
        val idxSnapshot = currentQueueIndex
        lifecycleScope.launch(Dispatchers.IO) {
            runCatching {
                val qJson = gson.toJson(queueSnapshot)
                vaultDb.vaultDao().putPayload(VaultEntryEntity("saved_queue", qJson))
                val editor = prefs.edit()
                    .putString("saved_queue", qJson)
                    .putInt("saved_queue_index", idxSnapshot)
                if (activeSong != null) {
                    val songJson = gson.toJson(activeSong)
                    vaultDb.vaultDao().putPayload(VaultEntryEntity("last_active_song", songJson))
                    editor.putString("last_active_song", songJson)
                }
                editor.apply()
            }
        }
    }

    private fun toggleLikeSong(song: Song) {
        val exists = likedSongsList.any { it.id == song.id }
        if (exists) likedSongsList.removeAll { it.id == song.id } else likedSongsList.add(0, song)
        persistLikedSongs()
    }

    private fun recordRecentlyPlayed(song: Song) {
        recentlyPlayedList.removeAll { it.id == song.id }
        recentlyPlayedList.add(0, song)
        if (recentlyPlayedList.size > 30) recentlyPlayedList.removeAt(recentlyPlayedList.lastIndex)
        persistRecentSongs()
    }

    // Snapshot-safe playlist mutation helper so Compose UI always recomposes immediately
    private fun updatePlaylistInState(
        targetName: String,
        transform: (UserPlaylist) -> UserPlaylist
    ) {
        val idx = userPlaylists.indexOfFirst { it.name == targetName }
        if (idx != -1) {
            userPlaylists[idx] = transform(userPlaylists[idx])
            persistUserPlaylists()
        }
    }

    private fun addSongToPlaylist(playlist: UserPlaylist, song: Song) {
        updatePlaylistInState(playlist.name) { current ->
            val updatedSongs = current.songs.toMutableList()
            if (updatedSongs.none { it.id == song.id }) {
                updatedSongs.add(song)
            }
            val updatedCover = current.coverUrl.ifBlank { song.thumbnailUrl }
            current.copy(coverUrl = updatedCover, songs = updatedSongs)
        }
    }

    private fun replaceSongInPlaylist(playlist: UserPlaylist, song: Song) {
        updatePlaylistInState(playlist.name) { current ->
            val updatedSongs = current.songs.toMutableList()
            val existingIdx = updatedSongs.indexOfFirst { it.id == song.id }
            if (existingIdx != -1) {
                updatedSongs[existingIdx] = song
            } else {
                updatedSongs.add(song)
            }
            val updatedCover = current.coverUrl.ifBlank { song.thumbnailUrl }
            current.copy(coverUrl = updatedCover, songs = updatedSongs)
        }
    }

    private fun resolvePlayableUrl(song: Song): String? {
        val dirs = listOf(
            File(filesDir, "downloads"),
            filesDir,
            getExternalFilesDir(Environment.DIRECTORY_MUSIC),
            getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        ).filterNotNull()

        val safeId = song.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val candidateIds = listOf(song.id, safeId).distinct()
        val extensions = listOf("mp4", "mp3", "m4a", "aac")

        for (dir in dirs) {
            if (!dir.exists()) continue
            for (id in candidateIds) {
                for (ext in extensions) {
                    val f = File(dir, "$id.$ext")
                    if (f.exists() && f.length() > 5000) {
                        val uriStr = Uri.fromFile(f).toString()
                        song.localPath = uriStr
                        return uriStr
                    }
                }
            }
        }

        val path = song.localPath
        if (!path.isNullOrBlank()) {
            if (path.startsWith("content://")) return path
            val rawPath = if (path.startsWith("file://")) Uri.parse(path).path else path
            if (rawPath != null) {
                val f = File(rawPath)
                if (f.exists() && f.length() > 5000) {
                    val uriStr = Uri.fromFile(f).toString()
                    song.localPath = uriStr
                    return uriStr
                }
            }
        }
        return null
    }

    private var pendingDownloadSong by mutableStateOf<Song?>(null)

    private fun downloadSongInternally(song: Song) {
        if (downloadProgressMap[song.id] == -1f || downloadProgressMap[song.id] != null) return
        val existing = resolvePlayableUrl(song)
        if (existing != null) {
            downloadProgressMap[song.id] = -1f
            if (downloadedSongsList.none { it.id == song.id }) {
                downloadedSongsList.add(0, song)
                persistDownloadedSongs()
            }
            return
        }
        pendingDownloadSong = song
    }

    private fun executeSongDownload(song: Song, bitrateKbps: Int) {
        if (downloadProgressMap[song.id] == -1f || downloadProgressMap[song.id] != null) return
        downloadProgressMap[song.id] = 0.01f

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val existing = resolvePlayableUrl(song)
                if (existing != null) {
                    withContext(Dispatchers.Main) {
                        downloadProgressMap[song.id] = -1f
                        if (downloadedSongsList.none { it.id == song.id }) downloadedSongsList.add(
                            0,
                            song
                        )
                        persistDownloadedSongs()
                    }
                    return@launch
                }

                var streamUrl = saavnRepository.getStreamUrlForDownloadQuality(song, bitrateKbps)
                if (streamUrl.isNullOrBlank()) {
                    streamUrl = saavnRepository.getStreamUrl(song)
                        ?: saavnRepository.getRemoteDecryptedUrl(song)
                }
                if (streamUrl.isNullOrBlank()) {
                    withContext(Dispatchers.Main) {
                        downloadProgressMap.remove(song.id)
                        Toast.makeText(
                            this@MainActivity,
                            "Unable to resolve stream for download.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return@launch
                }

                val downloadDir = File(filesDir, "downloads").apply { if (!exists()) mkdirs() }
                val ext = if (streamUrl.contains(".mp3", ignoreCase = true)) "mp3" else "mp4"
                val safeId = song.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
                val targetFile = File(downloadDir, "$safeId.$ext")
                val tempFile = File(downloadDir, "$safeId.tmp")

                val req = Request.Builder()
                    .url(streamUrl)
                    .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
                    .build()

                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) throw Exception("HTTP ${resp.code}")
                    val body = resp.body ?: throw Exception("Empty stream body")
                    val totalLength = body.contentLength()

                    body.byteStream().use { input ->
                        FileOutputStream(tempFile).use { output ->
                            val buffer = ByteArray(32 * 1024)
                            var read: Int
                            var currentBytes = 0L
                            var lastEmittedProgress = 0f
                            while (input.read(buffer).also { read = it } != -1) {
                                output.write(buffer, 0, read)
                                currentBytes += read
                                if (totalLength > 0) {
                                    val progress =
                                        (currentBytes.toFloat() / totalLength.toFloat()).coerceIn(
                                            0.01f,
                                            0.99f
                                        )
                                    // Throttle UI progress updates to >= 2% increments to avoid main-thread flooding
                                    if (progress - lastEmittedProgress >= 0.02f) {
                                        lastEmittedProgress = progress
                                        withContext(Dispatchers.Main) {
                                            downloadProgressMap[song.id] = progress
                                        }
                                    }
                                }
                            }
                            output.flush()
                        }
                    }
                }

                if (tempFile.length() < 5000) {
                    tempFile.delete()
                    throw Exception("Corrupted download file")
                }

                if (targetFile.exists()) targetFile.delete()
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()

                val localUri = Uri.fromFile(targetFile).toString()
                song.localPath = localUri

                withContext(Dispatchers.Main) {
                    downloadProgressMap[song.id] = -1f
                    if (downloadedSongsList.none { it.id == song.id }) downloadedSongsList.add(
                        0,
                        song
                    )
                    persistDownloadedSongs()
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) { downloadProgressMap.remove(song.id) }
            }
        }
    }

    private fun deleteDownloadedSong(song: Song) {
        val dirs = listOf(
            File(filesDir, "downloads"),
            filesDir,
            getExternalFilesDir(Environment.DIRECTORY_MUSIC),
            getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        ).filterNotNull()

        val safeId = song.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val candidateIds = listOf(song.id, safeId).distinct()

        dirs.forEach { dir ->
            candidateIds.forEach { id ->
                listOf("mp4", "mp3", "m4a", "aac", "tmp").forEach { ext ->
                    val f = File(dir, "$id.$ext")
                    if (f.exists()) f.delete()
                }
            }
        }
        downloadedSongsList.removeAll { it.id == song.id }
        downloadProgressMap.remove(song.id)
        persistDownloadedSongs()
    }

    private var radioRecommendationJob: Job? = null

    private fun playSongWithSmartRadio(seedSong: Song, moodHint: String = "") {
        player.state.value.song?.let { playbackHistory.add(it) }
        recordRecentlyPlayed(seedSong)

        currentQueue.clear()
        currentQueue.add(seedSong)
        currentQueueIndex = 0
        currentPlaybackPositionMs = 0f
        currentTrackDurationMs = parseDurationMs(seedSong.durationText)
        userPausedManually = false

        persistQueueState(seedSong)

        player.play(seedSong) { target ->
            resolvePlayableUrl(target)
                ?: preResolvedStreamUrls[target.id]
                ?: saavnRepository.getStreamUrl(target)?.also { preResolvedStreamUrls[target.id] = it }
                ?: saavnRepository.getRemoteDecryptedUrl(target)?.also { preResolvedStreamUrls[target.id] = it }
        }

        radioRecommendationJob?.cancel()
        if (!prefs.getBoolean("pref_auto_radio", true)) return
        radioRecommendationJob = lifecycleScope.launch {
            val freshRadioTracks = saavnRepository.getRadioRecommendations(seedSong, moodHint)
            withContext(Dispatchers.Main) {
                val existingIds = mutableSetOf(seedSong.id)
                val filtered = freshRadioTracks.filter { existingIds.add(it.id) }
                currentQueue.clear()
                currentQueue.add(seedSong)
                currentQueue.addAll(filtered)
                currentQueueIndex = 0
                persistQueueState(seedSong)
                prewarmAndAutoCacheUpcomingTracks()
            }
        }
    }

    private fun launchMoodOrMixRadio(query: String, label: String) {
        activeMoodOrMixJob?.cancel()
        activeMoodOrMixJob = lifecycleScope.launch {
            val tracks = saavnRepository.searchSongsUnified(query)
            if (tracks.isNotEmpty()) {
                withContext(Dispatchers.Main) {
                    playSongWithSmartRadio(tracks.first(), label)
                }
            }
        }
    }

    private fun playImmediatelyPreservingQueue(song: Song) {
        if (currentQueue.isEmpty()) {
            playSongWithSmartRadio(song)
            return
        }
        val existingIdx = currentQueue.indexOfFirst { it.id == song.id }
        if (existingIdx != -1) {
            currentQueueIndex = existingIdx
            startSongPlayback(song, currentQueue)
        } else {
            val insertIdx = (currentQueueIndex + 1).coerceAtMost(currentQueue.size)
            currentQueue.add(insertIdx, song)
            currentQueueIndex = insertIdx
            startSongPlayback(song, currentQueue)
        }
    }

    private fun insertPlayNext(song: Song) {
        if (currentQueue.isEmpty()) {
            playSongWithSmartRadio(song)
            return
        }
        currentQueue.removeAll {
            it.id == song.id && it.id != currentQueue.getOrNull(
                currentQueueIndex
            )?.id
        }
        val insertIdx = (currentQueueIndex + 1).coerceAtMost(currentQueue.size)
        currentQueue.add(insertIdx, song)
        persistQueueState()
        Toast.makeText(this, "Playing next: ${song.title}", Toast.LENGTH_SHORT).show()
    }

    private fun appendToQueue(song: Song) {
        if (currentQueue.isEmpty()) {
            playSongWithSmartRadio(song)
            return
        }
        if (currentQueue.none { it.id == song.id }) {
            currentQueue.add(song)
            persistQueueState()
        }
        Toast.makeText(this, "Added to queue: ${song.title}", Toast.LENGTH_SHORT).show()
    }

    private fun startArtistRadio(artistName: String) {
        val cleanArtist = artistName.split(",", "&", "/").firstOrNull()?.trim() ?: artistName
        if (cleanArtist.isBlank()) return
        Toast.makeText(this, "Starting $cleanArtist Radio...", Toast.LENGTH_SHORT).show()
        activeMoodOrMixJob?.cancel()
        activeMoodOrMixJob = lifecycleScope.launch {
            val topTracks = saavnRepository.searchSongsUnified("$cleanArtist Hits")
            if (topTracks.isNotEmpty()) {
                withContext(Dispatchers.Main) {
                    playSongWithSmartRadio(topTracks.first(), "Artist Radio")
                }
            }
        }
    }

    private var isRefillingQueue = false
    private var playFirstNewWhenRefillDone = false

    private fun startSongPlayback(song: Song, contextQueue: List<Song>) {
        player.state.value.song?.let { if (it.id != song.id) playbackHistory.add(it) }
        recordRecentlyPlayed(song)
        if (contextQueue !== currentQueue) {
            currentQueue.clear()
            currentQueue.addAll(contextQueue)
        }
        currentQueueIndex = currentQueue.indexOfFirst { it.id == song.id }.coerceAtLeast(0)
        currentPlaybackPositionMs = 0f
        currentTrackDurationMs = parseDurationMs(song.durationText)
        userPausedManually = false

        persistQueueState(song)

        player.play(song) { target ->
            resolvePlayableUrl(target)
                ?: preResolvedStreamUrls[target.id]
                ?: saavnRepository.getStreamUrl(target)?.also { preResolvedStreamUrls[target.id] = it }
                ?: saavnRepository.getRemoteDecryptedUrl(target)?.also { preResolvedStreamUrls[target.id] = it }
        }

        // Pre-resolve and auto-cache the next 5 tracks in background so screen-off & offline transitions are 0ms
        prewarmAndAutoCacheUpcomingTracks()

        val autoRadioEnabled = prefs.getBoolean("pref_auto_radio", true)
        if (autoRadioEnabled && currentQueue.size - currentQueueIndex <= 6 && !isRefillingQueue) {
            refillEndlessRadioQueue(seedSong = currentQueue.lastOrNull() ?: song)
        }
    }

    private fun refillEndlessRadioQueue(seedSong: Song, playFirstNewAfter: Boolean = false) {
        if (playFirstNewAfter) playFirstNewWhenRefillDone = true
        if (isRefillingQueue) return
        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm?.activeNetwork == null) {
            playFirstNewWhenRefillDone = false
            return
        }
        isRefillingQueue = true

        val excludeIds = buildSet {
            currentQueue.forEach { add(it.id) }
            playbackHistory.forEach { add(it.id) }
        }
        val excludeTitles = buildSet {
            currentQueue.forEach { add(it.title) }
            playbackHistory.forEach { add(it.title) }
        }

        lifecycleScope.launch(Dispatchers.IO) {
            val nextBatch = runCatching {
                saavnRepository.getNextEndlessBatch(
                    seedSong = seedSong,
                    excludeIds = excludeIds,
                    excludeTitles = excludeTitles
                )
            }.getOrDefault(emptyList())

            withContext(Dispatchers.Main) {
                val shouldAdvance = playFirstNewWhenRefillDone
                playFirstNewWhenRefillDone = false
                val existingIds = currentQueue.map { it.id }.toSet()
                val fresh = nextBatch.filter { it.id !in existingIds }
                isRefillingQueue = false
                if (fresh.isNotEmpty()) {
                    val insertStart = currentQueue.size
                    currentQueue.addAll(fresh)
                    val anchor = currentQueue.getOrNull(currentQueueIndex) ?: fresh.first()
                    persistQueueState(anchor)
                    prewarmAndAutoCacheUpcomingTracks()
                    if (shouldAdvance) {
                        currentQueueIndex = insertStart
                        startSongPlayback(currentQueue[currentQueueIndex], currentQueue)
                    }
                } else if (shouldAdvance && currentQueue.isNotEmpty()) {
                    // Network fallback only if genuinely zero fresh tracks returned
                    currentQueueIndex = 0
                    startSongPlayback(currentQueue[0], currentQueue)
                }
            }
        }
    }

    private val skippedArtistPenalties = mutableSetOf<String>()

    private fun playNext() {
        if (currentQueue.isEmpty()) return

        val currentTrack = currentQueue.getOrNull(currentQueueIndex)
        val isNaturalTrackEnd =
            player.state.value.isEnded || lastAutoAdvancedSongId == currentTrack?.id
        if (currentTrack != null && !isNaturalTrackEnd && currentPlaybackPositionMs in 500f..15000f) {
            val primary =
                currentTrack.artist.split(",", "&", "/").firstOrNull()?.trim()?.lowercase()
            if (!primary.isNullOrBlank()) {
                skippedArtistPenalties.add(primary)
            }
        }

        currentPlaybackPositionMs = 0f
        player.state.value.song?.let { playbackHistory.add(it) }

        if (playMode == MODE_REPEAT_ONE) {
            seekSong(0f)
            val currentSong = currentQueue[currentQueueIndex]
            userPausedManually = false
            player.play(currentSong) { target ->
                resolvePlayableUrl(target)
                    ?: preResolvedStreamUrls[target.id]
                    ?: saavnRepository.getStreamUrl(target)?.also { preResolvedStreamUrls[target.id] = it }
            }
            return
        }

        // True unlimited radio: when reaching the end of the list, fetch fresh unseen songs
        // instead of wrapping back to index 0 and repeating the same playlist!
        val autoRadioEnabled = prefs.getBoolean("pref_auto_radio", true)
        if (playMode != MODE_SHUFFLE && currentQueueIndex + 1 >= currentQueue.size && autoRadioEnabled) {
            val seed = currentQueue.lastOrNull() ?: currentTrack
            if (seed != null) {
                val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                if (cm?.activeNetwork != null) {
                    refillEndlessRadioQueue(seedSong = seed, playFirstNewAfter = true)
                    return
                }
            }
        }

        var nextIndex = if (playMode == MODE_SHUFFLE && currentQueue.size > 1) {
            var rand = (currentQueue.indices).random()
            while (rand == currentQueueIndex && currentQueue.size > 1) {
                rand = (currentQueue.indices).random()
            }
            rand
        } else {
            (currentQueueIndex + 1) % currentQueue.size
        }

        var attempts = 0
        while (attempts < 3 && nextIndex < currentQueue.size) {
            val candidate = currentQueue[nextIndex]
            val candidatePrimary =
                candidate.artist.split(",", "&", "/").firstOrNull()?.trim()?.lowercase()
            if (candidatePrimary != null && skippedArtistPenalties.contains(candidatePrimary)) {
                nextIndex = (nextIndex + 1) % currentQueue.size
                attempts++
            } else {
                break
            }
        }

        currentQueueIndex = nextIndex
        startSongPlayback(currentQueue[currentQueueIndex], currentQueue)
    }

    private fun playPrev() {
        if (currentPlaybackPositionMs > 3000f) {
            seekSong(0f)
            return
        }
        if (playbackHistory.isNotEmpty()) {
            val previousSong = playbackHistory.removeAt(playbackHistory.lastIndex)
            val idx = currentQueue.indexOfFirst { it.id == previousSong.id }
            if (idx >= 0) {
                currentQueueIndex = idx
            }
            currentPlaybackPositionMs = 0f
            currentTrackDurationMs = parseDurationMs(previousSong.durationText)
            userPausedManually = false
            player.play(previousSong) { target ->
                resolvePlayableUrl(target)
                    ?: preResolvedStreamUrls[target.id]
                    ?: saavnRepository.getStreamUrl(target)?.also { preResolvedStreamUrls[target.id] = it }
            }
            return
        }
        if (currentQueue.isNotEmpty()) {
            currentPlaybackPositionMs = 0f
            currentQueueIndex =
                if (currentQueueIndex - 1 < 0) currentQueue.size - 1 else currentQueueIndex - 1
            startSongPlayback(currentQueue[currentQueueIndex], currentQueue)
        }
    }

    private var seekDebounceJob: Job? = null

    private fun seekSong(targetPositionMs: Float) {
        isUserSeeking = true
        currentPlaybackPositionMs = targetPositionMs
        player.seekTo(targetPositionMs.toLong())
        seekDebounceJob?.cancel()
        seekDebounceJob = lifecycleScope.launch {
            delay(450)
            isUserSeeking = false
        }
    }

    private fun parseDurationMs(durationStr: String): Float {
        return try {
            if (durationStr.contains(":")) {
                val parts = durationStr.split(":")
                val mins = parts[0].trim().toLongOrNull() ?: 3L
                val secs = parts[1].trim().toLongOrNull() ?: 30L
                ((mins * 60 + secs) * 1000L).toFloat().coerceAtLeast(30000f)
            } else {
                val secs = durationStr.trim().toLongOrNull() ?: 210L
                (secs * 1000L).toFloat().coerceAtLeast(30000f)
            }
        } catch (_: Exception) {
            210000f
        }
    }

    private fun isRemoteVersionNewer(currentVer: String, remoteTag: String): Boolean {
        val cleanCurrent =
            currentVer.removePrefix("v").trim().split(".").map { it.toIntOrNull() ?: 0 }
        val cleanRemote =
            remoteTag.removePrefix("v").trim().split(".").map { it.toIntOrNull() ?: 0 }
        val maxLen = maxOf(cleanCurrent.size, cleanRemote.size)
        for (i in 0 until maxLen) {
            val c = cleanCurrent.getOrElse(i) { 0 }
            val r = cleanRemote.getOrElse(i) { 0 }
            if (r > c) return true
            if (r < c) return false
        }
        return false
    }

    private fun createUpdateNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                UPDATE_CHANNEL_ID,
                "Melo App Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notifications when a new Melo release is available"
                enableVibration(true)
            }
            getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
        }
    }

    private fun sendUpdatePushNotification(versionTag: String, releaseNotes: String) {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("OPEN_UPDATE_SHEET", true)
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            99,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, UPDATE_CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        val notification = builder
            .setSmallIcon(R.drawable.ic_notification)
            .setColor(getColor(R.color.melo_ground)) // Applies brand accent behind the small icon
            .setContentTitle("Melo Update $versionTag Available")
            .setContentText(
                releaseNotes.lines().firstOrNull()?.take(80)
                    ?: "Tap to download and install the latest version."
            )
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        getSystemService(NotificationManager::class.java)?.notify(
            UPDATE_NOTIFICATION_ID,
            notification
        )
    }

    private fun checkGithubForUpdates(silentBackgroundCheck: Boolean = false) {
        if (isDownloadingUpdate) return
        if (!silentBackgroundCheck) {
            isCheckingUpdate = true
            updateCheckError = null
        }
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val req = Request.Builder()
                    .url("https://api.github.com/repos/7VLabs-Git/melomusic-app/releases/latest")
                    .header("Accept", "application/vnd.github+json")
                    .build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) {
                        withContext(Dispatchers.Main) {
                            if (!silentBackgroundCheck) {
                                updateCheckError = "Could not reach release server (${resp.code})."
                            }
                            isCheckingUpdate = false
                        }
                        return@launch
                    }
                    val raw = resp.body?.string() ?: ""
                    val json = JsonParser.parseString(raw).asJsonObject
                    val tag = json.get("tag_name")?.asString
                    val body =
                        json.get("body")?.asString ?: "Enhanced sound pipeline and UI improvements."
                    val published = json.get("published_at")?.asString ?: ""
                    val assets = json.getAsJsonArray("assets")
                    var apkUrl = ""
                    var apkSize = 0L
                    if (assets != null && assets.size() > 0) {
                        val apkAsset = (0 until assets.size())
                            .map { assets.get(it).asJsonObject }
                            .firstOrNull {
                                it.get("name")?.asString?.endsWith(".apk", ignoreCase = true) == true
                            } ?: assets.get(0).asJsonObject
                        apkUrl = apkAsset.get("browser_download_url")?.asString ?: ""
                        apkSize = apkAsset.get("size")?.asLong ?: 0L
                    }
                    withContext(Dispatchers.Main) {
                        lastUpdateCheckTimeMs = System.currentTimeMillis()
                        updateCheckError = null
                        if (tag != null && isRemoteVersionNewer(currentAppVersionName, tag)) {
                            if (updateVersion != tag) {
                                isUpdateReadyToInstall = false
                                isDownloadingUpdate = false
                                updateDownloadError = null
                            }
                            updateVersion = tag
                            updateNotes = body
                            updateUrl = apkUrl
                            updateSizeBytes = apkSize
                            updatePublishedDate = published
                            if (silentBackgroundCheck) {
                                sendUpdatePushNotification(tag, body)
                            }
                        } else {
                            updateVersion = null
                            updateUrl = ""
                            updateSizeBytes = 0L
                            updatePublishedDate = ""
                            isUpdateReadyToInstall = false
                        }
                        isCheckingUpdate = false
                    }
                }
            } catch (_: Exception) {
                withContext(Dispatchers.Main) {
                    if (!silentBackgroundCheck) {
                        updateCheckError = "Check your internet connection and try again."
                    }
                    isCheckingUpdate = false
                }
            }
        }
    }

    private fun downloadAndInstallUpdate() {
        if (updateUrl.isEmpty() || isDownloadingUpdate) return
        val parsedUri = Uri.parse(updateUrl)
        val host = parsedUri.host?.lowercase() ?: ""
        // Strict HTTPS domain verification to prevent phishing or rogue downloads
        if (parsedUri.scheme != "https" || (!host.endsWith("github.com") && !host.endsWith("githubusercontent.com"))) {
            updateDownloadError = "Untrusted update host rejected for security."
            Toast.makeText(this, "Untrusted update host rejected for security.", Toast.LENGTH_SHORT).show()
            return
        }
        val file =
            File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "MeloMusic_Update.apk")
        if (file.exists()) file.delete()
        val request = DownloadManager.Request(parsedUri)
            .setTitle("Downloading Melo Update")
            .setDescription("Downloading Melo ${updateVersion.orEmpty()}")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationUri(Uri.fromFile(file))
        downloadId =
            (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)

        isDownloadingUpdate = true
        updateDownloadProgress = -1f
        updateDownloadedBytes = 0L
        updateTotalBytes = updateSizeBytes
        isUpdateReadyToInstall = false
        updateDownloadError = null

        pollUpdateDownloadProgress(downloadId)
    }

    private fun cancelUpdateDownload() {
        updatePollJob?.cancel()
        updatePollJob = null
        val targetId = downloadId
        downloadId = -1L
        if (targetId != -1L) {
            runCatching {
                (getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager)?.remove(targetId)
            }
        }
        runCatching {
            val file = File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), "MeloMusic_Update.apk")
            if (file.exists()) file.delete()
        }
        isDownloadingUpdate = false
        updateDownloadProgress = 0f
        updateDownloadedBytes = 0L
        updateTotalBytes = 0L
        isUpdateReadyToInstall = false
        updateDownloadError = null
        Toast.makeText(this, "Update download cancelled", Toast.LENGTH_SHORT).show()
    }

    private fun pollUpdateDownloadProgress(targetDownloadId: Long) {
        updatePollJob?.cancel()
        updatePollJob = lifecycleScope.launch(Dispatchers.IO) {
            val dm = getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager ?: return@launch
            while (isDownloadingUpdate && downloadId == targetDownloadId) {
                var foundRow = false
                var status = DownloadManager.STATUS_RUNNING
                var downloaded = 0L
                var total = updateSizeBytes
                val cursor = dm.query(DownloadManager.Query().setFilterById(targetDownloadId))
                cursor?.use {
                    if (it.moveToFirst()) {
                        foundRow = true
                        val sIdx = it.getColumnIndex(DownloadManager.COLUMN_STATUS)
                        val dIdx = it.getColumnIndex(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR)
                        val tIdx = it.getColumnIndex(DownloadManager.COLUMN_TOTAL_SIZE_BYTES)
                        if (sIdx != -1) status = it.getInt(sIdx)
                        if (dIdx != -1) downloaded = it.getLong(dIdx).coerceAtLeast(0L)
                        if (tIdx != -1) {
                            val reported = it.getLong(tIdx)
                            if (reported > 0L) total = reported
                        }
                    }
                }
                if (!foundRow) {
                    withContext(Dispatchers.Main) {
                        isDownloadingUpdate = false
                        updateDownloadError = "Download cancelled."
                    }
                    break
                }
                withContext(Dispatchers.Main) {
                    updateDownloadedBytes = downloaded
                    if (total > 0L) {
                        updateTotalBytes = total
                        updateDownloadProgress = (downloaded.toFloat() / total.toFloat()).coerceIn(0f, 1f)
                    } else {
                        updateDownloadProgress = -1f
                    }
                    when (status) {
                        DownloadManager.STATUS_SUCCESSFUL -> {
                            isDownloadingUpdate = false
                            updateDownloadProgress = 1f
                            isUpdateReadyToInstall = true
                            updateDownloadError = null
                        }
                        DownloadManager.STATUS_FAILED -> {
                            isDownloadingUpdate = false
                            updateDownloadError = "Download failed. Please try again."
                        }
                    }
                }
                if (status == DownloadManager.STATUS_SUCCESSFUL || status == DownloadManager.STATUS_FAILED) {
                    break
                }
                delay(300L)
            }
        }
    }

    private fun verifyApkAuthenticity(context: Context, apkFile: File): Boolean {
        return try {
            val pm = context.packageManager
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES
            } else {
                @Suppress("DEPRECATION")
                PackageManager.GET_SIGNATURES
            }
            val archiveInfo = pm.getPackageArchiveInfo(apkFile.absolutePath, flags) ?: return false

            // 1. Verify package name matches com.melomusic.app
            if (archiveInfo.packageName != context.packageName) {
                return false
            }

            // 2. Verify signing certificate matches the currently running app
            val currentInfo = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(context.packageName, PackageManager.PackageInfoFlags.of(flags.toLong()))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(context.packageName, flags)
            }

            val currentSignatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                currentInfo.signingInfo?.apkContentsSigners?.map { it.toCharsString() }?.toSet()
            } else {
                @Suppress("DEPRECATION")
                currentInfo.signatures?.map { it.toCharsString() }?.toSet()
            }

            val updateSignatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                archiveInfo.signingInfo?.apkContentsSigners?.map { it.toCharsString() }?.toSet()
            } else {
                @Suppress("DEPRECATION")
                archiveInfo.signatures?.map { it.toCharsString() }?.toSet()
            }

            if (!currentSignatures.isNullOrEmpty() && !updateSignatures.isNullOrEmpty()) {
                val matches = currentSignatures.intersect(updateSignatures).isNotEmpty()
                if (!matches) return false
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun installApk(context: Context) {
        try {
            val file = File(
                context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                "MeloMusic_Update.apk"
            )
            if (file.exists()) {
                // Anti-Malware / Virus check: Verify package identity & cryptographic signature before launching installer
                if (!verifyApkAuthenticity(context, file)) {
                    file.delete()
                    Toast.makeText(
                        context,
                        "Update rejected: Signature or package verification failed. Security threat prevented.",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }

                val uri =
                    FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, "application/vnd.android.package-archive")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(intent)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    @Composable
    private fun MeloRoot() {
        val context = LocalContext.current as Activity
        val focusManager = LocalFocusManager.current
        val keyboardController = LocalSoftwareKeyboardController.current
        val playerState by player.state.collectAsState()

        var currentTab by remember { mutableStateOf(MeloTab.HOME) }
        var playerTier by remember { mutableStateOf(PlayerTier.MINI) }

        val view = LocalView.current
        val useLightSystemBars = MeloTheme.isLight &&
            currentRoute !is NavRoute.PlaylistDetail &&
            currentRoute !is NavRoute.ArtistDetail
        SideEffect {
            val controller = WindowCompat.getInsetsController(context.window, view)
            controller.isAppearanceLightStatusBars = useLightSystemBars
            controller.isAppearanceLightNavigationBars = useLightSystemBars
        }

        fun dismissKeyboard() {
            focusManager.clearFocus(force = true)
            keyboardController?.hide()
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            val token = context.currentFocus?.windowToken ?: context.window?.decorView?.windowToken
            if (token != null) {
                imm?.hideSoftInputFromWindow(token, 0)
            }
        }

        fun openArtistPage(rawArtistName: String) {
            val clean = rawArtistName
                .replace(" - Topic", "")
                .split(",", "&", "/", "feat.", "ft.", ";")
                .map { it.trim() }
                .firstOrNull { it.isNotBlank() }
                ?: rawArtistName.trim()
            if (clean.isBlank()) return
            dismissKeyboard()
            playerTier = PlayerTier.MINI
            currentRoute = NavRoute.ArtistDetail(clean)
        }

        LaunchedEffect(playerTier) {
            if (playerTier != PlayerTier.MINI) {
                dismissKeyboard()
            }
        }

        var showAccountDrawer by remember { mutableStateOf(false) }
        var showDrawerPrivacyView by remember { mutableStateOf(false) }
        var showAudioQualityPopup by remember { mutableStateOf(false) }
        var showLocalAudioSheet by remember { mutableStateOf(false) }
        var showImportSheet by remember { mutableStateOf(false) }
        var selectedSongForOptions by remember { mutableStateOf<Song?>(null) }
        var lastRetriedErrorSongId by remember { mutableStateOf<String?>(null) }

        // Automatically clear stale/expired stream URLs and retry once from the exact position on playback failure
        LaunchedEffect(playerState.error, playerState.song?.id) {
            val err = playerState.error
            val failingSong = playerState.song
            if (err != null && failingSong != null && failingSong.localPath.isNullOrBlank() && !userPausedManually) {
                val resumePosMs = maxOf(
                    currentPlaybackPositionMs.toLong(),
                    playerState.positionMs
                ).coerceAtLeast(0L)
                preResolvedStreamUrls.remove(failingSong.id)
                saavnRepository.clearStreamCache()
                if (lastRetriedErrorSongId != failingSong.id) {
                    lastRetriedErrorSongId = failingSong.id
                    player.play(failingSong, startPositionMs = resumePosMs) { target ->
                        saavnRepository.getStreamUrl(target)?.also {
                            preResolvedStreamUrls[target.id] = it
                        }
                    }
                }
            } else if (err == null && failingSong != null && playerState.isPlaying) {
                lastRetriedErrorSongId = null
            }
        }

        val currentChaiVersionKey = "${BuildConfig.VERSION_CODE}_${BuildConfig.VERSION_NAME}"
        var showChaiPopup by remember {
            mutableStateOf(
                prefs.getString("chai_dismissed_version", null) != currentChaiVersionKey
            )
        }

        // Special Theme Cycle Easter Egg state (Normal -> Sakura -> Spidey -> Normal)
        var sakuraWaveNonce by remember { mutableIntStateOf(0) }
        var sakuraWaveOrigin by remember { mutableStateOf(Offset.Zero) }
        var sakuraWaveEntering by remember { mutableStateOf(true) }
        var spideyWaveNonce by remember { mutableIntStateOf(0) }
        var spideyWaveTarget by remember { mutableStateOf(MeloSpecialTheme.SPIDEY) }

        // One-time-per-update game-style tutorial for the new Appearance (Light/Dark/System) feature
        val currentTutorialVersionKey = "${BuildConfig.VERSION_CODE}_${BuildConfig.VERSION_NAME}"
        var tutorialPending by remember {
            mutableStateOf(
                prefs.getString("appearance_tutorial_seen_version", null) != currentTutorialVersionKey
            )
        }
        var tutorialStep by remember { mutableStateOf(AppearanceTutorialStep.NONE) }
        var accountIconBounds by remember { mutableStateOf<Rect?>(null) }
        var appearanceCardBounds by remember { mutableStateOf<Rect?>(null) }
        var waitingForDrawerTutorial by remember { mutableStateOf(false) }

        fun markAppearanceTutorialSeen() {
            tutorialStep = AppearanceTutorialStep.NONE
            tutorialPending = false
            waitingForDrawerTutorial = false
            prefs.edit().putString("appearance_tutorial_seen_version", currentTutorialVersionKey).apply()
        }

        LaunchedEffect(
            tutorialPending,
            showChaiPopup,
            currentRoute,
            currentTab,
            playerTier
        ) {
            if (tutorialPending &&
                tutorialStep == AppearanceTutorialStep.NONE &&
                !waitingForDrawerTutorial &&
                !showChaiPopup &&
                currentRoute == NavRoute.Main &&
                currentTab == MeloTab.HOME &&
                playerTier == PlayerTier.MINI &&
                !showAccountDrawer
            ) {
                delay(450)
                if (tutorialPending &&
                    !showChaiPopup &&
                    !showAccountDrawer &&
                    accountIconBounds != null
                ) {
                    tutorialStep = AppearanceTutorialStep.TAP_ACCOUNT_ICON
                }
            }
        }

        LaunchedEffect(waitingForDrawerTutorial, showAccountDrawer) {
            if (waitingForDrawerTutorial && showAccountDrawer) {
                delay(420) // Wait for push-over drawer slide animation to settle
                if (waitingForDrawerTutorial && showAccountDrawer && appearanceCardBounds != null) {
                    waitingForDrawerTutorial = false
                    tutorialStep = AppearanceTutorialStep.CHOOSE_APPEARANCE
                }
            }
        }

        LaunchedEffect(showAccountDrawer, tutorialStep) {
            if (!showAccountDrawer && tutorialStep == AppearanceTutorialStep.CHOOSE_APPEARANCE) {
                markAppearanceTutorialSeen()
            }
        }

        var extractedArtworkColor by remember { mutableStateOf(Color(0xFFFF5252)) }
        var extractedSecondaryColor by remember { mutableStateOf(Color(0xFF00E5FF)) }

        val smoothArtworkColor by animateColorAsState(
            targetValue = extractedArtworkColor,
            animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            label = "smooth_primary_palette"
        )
        val smoothSecondaryColor by animateColorAsState(
            targetValue = extractedSecondaryColor,
            animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
            label = "smooth_secondary_palette"
        )

        var becauseArtistName by remember {
            mutableStateOf(prefs.getString("last_listened_artist", null))
        }
        var becauseRecommendations by remember { mutableStateOf<List<Song>>(emptyList()) }

        val homeScrollState = rememberLazyListState()

        LaunchedEffect(becauseArtistName) {
            val artist = becauseArtistName
            if (!artist.isNullOrBlank() && becauseRecommendations.isEmpty()) {
                val rec = saavnRepository.searchSongsUnified("$artist Hits")
                if (rec.isNotEmpty()) becauseRecommendations = rec
            }
        }

        LaunchedEffect(playerState.song?.id, playerState.song?.thumbnailUrl) {
            val url = playerState.song?.thumbnailUrl
            if (!url.isNullOrBlank()) {
                val (primary, secondary, _) = extractTwoDominantColorsAndBitmap(context, url)
                extractedArtworkColor = primary
                extractedSecondaryColor = secondary
            }
        }

        LaunchedEffect(playerState.isPlaying, playerState.song?.id) {
            if (playerState.song != null && playerState.isPlaying) {
                val artistName = playerState.song?.artist?.split(",")?.firstOrNull()?.trim()
                    ?: playerState.song?.artist ?: ""
                if (artistName.isNotBlank() && artistName != becauseArtistName) {
                    becauseArtistName = artistName
                    prefs.edit().putString("last_listened_artist", artistName).apply()
                    val reco = saavnRepository.searchSongsUnified("$artistName Hits")
                    if (reco.isNotEmpty()) becauseRecommendations = reco
                }
            }
        }

        BackHandler(
            enabled = showAccountDrawer ||
                    playerTier != PlayerTier.MINI ||
                    currentRoute != NavRoute.Main ||
                    currentTab != MeloTab.HOME
        ) {
            when {
                showAccountDrawer && showDrawerPrivacyView -> {
                    showDrawerPrivacyView = false
                }

                showAccountDrawer -> {
                    showAccountDrawer = false
                }

                playerTier == PlayerTier.CINEMATIC -> {
                    playerTier = PlayerTier.EXPANDED
                    context.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                }

                playerTier == PlayerTier.EXPANDED -> {
                    playerTier = PlayerTier.MINI
                }

                currentRoute == NavRoute.SoftwareUpdate -> {
                    currentRoute = updateReturnRoute
                }

                currentRoute == NavRoute.ConnectApps -> {
                    currentRoute = NavRoute.Main
                }

                currentRoute == NavRoute.Equalizer -> {
                    currentRoute = NavRoute.Main
                }

                currentRoute is NavRoute.PlaylistDetail -> {
                    val back = playlistReturnRoute
                    playlistReturnRoute = NavRoute.Main
                    currentRoute = back
                }

                currentRoute != NavRoute.Main -> {
                    currentRoute = NavRoute.Main
                }

                currentTab != MeloTab.HOME -> {
                    currentTab = MeloTab.HOME
                }
            }
        }

        // Background depth recession when Expanded Player is open (tween prevents negative Dp overshoot crash!)
        val backgroundRecedeScale by animateFloatAsState(
            targetValue = if (playerTier == PlayerTier.EXPANDED && playerState.song != null) 0.93f else 1f,
            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
            label = "bg_recede_scale"
        )
        val backgroundRecedeCorner by animateDpAsState(
            targetValue = if (playerTier == PlayerTier.EXPANDED && playerState.song != null) 28.dp else 0.dp,
            animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
            label = "bg_recede_corner"
        )
        val backgroundDimAlpha by animateFloatAsState(
            targetValue = if (playerTier == PlayerTier.EXPANDED && playerState.song != null) 0.55f else 0f,
            animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing),
            label = "bg_dim_alpha"
        )

        // Delay pausing Home's top aurora until the Full-Screen Player has fully covered the screen
        var isFullPlayerSettled by remember { mutableStateOf(false) }
        LaunchedEffect(playerTier) {
            if (playerTier != PlayerTier.MINI) {
                delay(360)
                isFullPlayerSettled = true
            } else {
                isFullPlayerSettled = false
            }
        }

        // Industrial-grade critically damped spring drawer animation (zero bounce, zero recomposition)
        val drawerProgressState = animateFloatAsState(
            targetValue = if (showAccountDrawer) 1f else 0f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioNoBouncy,
                stiffness = 400f,
                visibilityThreshold = 0.001f
            ),
            label = "account_drawer_progress"
        )
        LaunchedEffect(showAccountDrawer) {
            if (!showAccountDrawer && showDrawerPrivacyView) {
                delay(320)
                showDrawerPrivacyView = false
            }
        }
        // Silently reset drawer ONLY after an overlay route has fully covered the screen (prevents competing animations!)
        LaunchedEffect(currentRoute) {
            if (showAccountDrawer && (
                    currentRoute == NavRoute.ProfilePortal ||
                        currentRoute == NavRoute.AuthPortal ||
                        currentRoute == NavRoute.SoftwareUpdate ||
                        currentRoute == NavRoute.ConnectApps ||
                        currentRoute == NavRoute.Equalizer
                    )
            ) {
                delay(420)
                showAccountDrawer = false
                showDrawerPrivacyView = false
            }
        }
        val drawerWidth = 268.dp
        val drawerWidthPx = with(LocalDensity.current) { drawerWidth.toPx() }
        val drawerCardShape = remember { RoundedCornerShape(26.dp) }
        val drawerCurrentQuality = remember(showAudioQualityPopup) {
            prefs.getString("pref_streaming_quality", "Data Saver") ?: "Data Saver"
        }
        val isUserSignedIn = supabaseSync.isLoggedIn || userProfileName != null
        val eqUiState by MeloEqualizerManager.state.collectAsState()

        Box(Modifier.fillMaxSize().background(MeloTheme.colors.drawerBg)) {
            // Drawer stays mounted behind opaque main screen — pure translationX, zero offscreen alpha blend buffer!
            AccountPushOverDrawer(
                isOpen = showAccountDrawer,
                isSignedIn = isUserSignedIn,
                userName = userProfileName.orEmpty(),
                currentQuality = drawerCurrentQuality,
                themeMode = themeMode,
                onThemeModeChange = { newMode ->
                    specialTheme = MeloSpecialTheme.NONE
                    themeMode = newMode
                    prefs.edit()
                        .putString("special_theme_mode", MeloSpecialTheme.NONE.prefKey)
                        .putBoolean("sakura_mode_enabled", false)
                        .putString("theme_mode", newMode.prefKey)
                        .apply()
                },
                showPrivacyView = showDrawerPrivacyView,
                onShowPrivacyViewChange = { if (showAccountDrawer) showDrawerPrivacyView = it },
                onOpenProfile = {
                    if (showAccountDrawer) {
                        currentRoute = if (isUserSignedIn) NavRoute.ProfilePortal else NavRoute.AuthPortal
                    }
                },
                isSpotifyConnected = isSpotifyConnected,
                onOpenSpotifySync = {
                    if (showAccountDrawer) {
                        currentRoute = NavRoute.ConnectApps
                    }
                },
                onImportPlaylist = {
                    if (showAccountDrawer) {
                        showAccountDrawer = false
                        showImportSheet = true
                    }
                },
                isEqualizerEnabled = eqUiState.isEnabled,
                onOpenEqualizer = {
                    if (showAccountDrawer) {
                        currentRoute = NavRoute.Equalizer
                    }
                },
                onOpenAudioQuality = {
                    if (showAccountDrawer) {
                        showAccountDrawer = false
                        showAudioQualityPopup = true
                    }
                },
                onCheckUpdates = {
                    if (showAccountDrawer) {
                        updateReturnRoute = NavRoute.Main
                        currentRoute = NavRoute.SoftwareUpdate
                        checkGithubForUpdates(silentBackgroundCheck = false)
                    }
                },
                onExportData = {
                    lifecycleScope.launch(Dispatchers.IO) {
                        val exportMap = mapOf(
                            "exported_at" to System.currentTimeMillis(),
                            "terms_acceptance" to LegalCompliancePrefs.getAcceptanceSummary(context),
                            "liked_songs" to likedSongsList.toList(),
                            "recently_played" to recentlyPlayedList.toList(),
                            "user_playlists" to userPlaylists.toList()
                        )
                        val outDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
                        val outFile = java.io.File(outDir, "melomusic_data_export.json")
                        outFile.writeText(gson.toJson(exportMap))
                    }
                },
                onDeleteAllData = {
                    likedSongsList.clear()
                    recentlyPlayedList.clear()
                    userPlaylists.clear()
                    prefs.edit().clear().apply()
                    lifecycleScope.launch(Dispatchers.IO) {
                        vaultDb.clearAllTables()
                    }
                    showDrawerPrivacyView = false
                    showAccountDrawer = false
                    Toast.makeText(context, "All local data deleted", Toast.LENGTH_SHORT).show()
                },
                trackAppearanceBounds = waitingForDrawerTutorial || tutorialStep == AppearanceTutorialStep.CHOOSE_APPEARANCE,
                onAppearanceCardBoundsChanged = { rect ->
                    if (appearanceCardBounds == null ||
                        kotlin.math.abs(appearanceCardBounds!!.left - rect.left) > 2f ||
                        kotlin.math.abs(appearanceCardBounds!!.top - rect.top) > 2f ||
                        kotlin.math.abs(appearanceCardBounds!!.width - rect.width) > 2f
                    ) {
                        appearanceCardBounds = rect
                    }
                },
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(drawerWidth)
                    .graphicsLayer {
                        val p = drawerProgressState.value
                        translationX = drawerWidthPx * 0.14f * (1f - p)
                    }
            )

            val isLightMode = MeloTheme.isLight
            // Main Content Wrapper: pure GPU transform (no animated shadowElevation re-rasterization!)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        val p = drawerProgressState.value
                        val pushScale = 1f - (0.06f * p)
                        transformOrigin = TransformOrigin(1f, 0.5f)
                        translationX = -drawerWidthPx * p
                        scaleX = pushScale
                        scaleY = pushScale
                        shape = drawerCardShape
                        clip = p > 0.0005f
                    }
                    .drawWithContent {
                        drawContent()
                        val p = drawerProgressState.value
                        if (!isLightMode && p > 0.001f) {
                            drawRect(Color.Black.copy(alpha = 0.24f * p))
                        } else if (isLightMode && p > 0.001f) {
                            // Lightweight 1.5dp hairline rim on the pushed light card (zero shadow buffer!)
                            drawLine(
                                color = Color.Black.copy(alpha = 0.09f * p),
                                start = Offset(size.width - 1f, 0f),
                                end = Offset(size.width - 1f, size.height),
                                strokeWidth = 2f
                            )
                        }
                    }
                    .background(VoidBlack)
            ) {
            // LAYER 1: Smooth sub-route transitions (Account/Auth/Update live cleanly on a top-level layer!)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = backgroundRecedeScale
                        scaleY = backgroundRecedeScale
                    }
                    .clip(RoundedCornerShape(backgroundRecedeCorner.coerceAtLeast(0.dp)))
            ) {
                AnimatedContent(
                    targetState = if (
                        currentRoute == NavRoute.ProfilePortal ||
                        currentRoute == NavRoute.AuthPortal ||
                        currentRoute == NavRoute.SoftwareUpdate ||
                        currentRoute == NavRoute.ConnectApps ||
                        currentRoute == NavRoute.Equalizer
                    ) NavRoute.Main else currentRoute,
                    transitionSpec = {
                        val slideEase = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
                        val returningHome = targetState == NavRoute.Main && initialState != NavRoute.Main
                        val returningToArtist = targetState is NavRoute.ArtistDetail && initialState is NavRoute.PlaylistDetail
                        val isPop = returningHome || returningToArtist

                        if (isPop) {
                            (slideInHorizontally(tween(340, easing = slideEase)) { -it / 5 } + fadeIn(tween(240))) togetherWith
                                (slideOutHorizontally(tween(340, easing = slideEase)) { it } + fadeOut(tween(220)))
                        } else {
                            (slideInHorizontally(tween(360, easing = slideEase)) { it } + fadeIn(tween(260))) togetherWith
                                (slideOutHorizontally(tween(340, easing = slideEase)) { -it / 5 } + fadeOut(tween(220)))
                        }
                    },
                    label = "subroute_push_pop"
                ) { route ->
                    if (route == NavRoute.Main) {
                        Box(Modifier.fillMaxSize()) {
                            AnimatedContent(
                                targetState = currentTab,
                                transitionSpec = { fadeIn(tween(300)) togetherWith fadeOut(tween(300)) },
                                label = "tab"
                            ) { tab ->
                                when (tab) {
                                    MeloTab.HOME -> HomeScene(
                                        onPlay = { s, q -> startSongPlayback(s, q) },
                                        onSongOptions = { selectedSongForOptions = it },
                                        repo = saavnRepository,
                                        scrollState = homeScrollState,
                                        recentSongs = recentlyPlayedList,
                                        becauseArtist = becauseArtistName,
                                        becauseList = becauseRecommendations,
                                        isLoggedIn = userProfileName != null,
                                        userName = userProfileName.orEmpty(),
                                        isAuroraActive = isAppInForeground && !isFullPlayerSettled,
                                        isAuroraPaused = showAccountDrawer,
                                        onAccountClick = {
                                            showDrawerPrivacyView = false
                                            showAccountDrawer = true
                                        },
                                        onLogoClick = { logoCenter ->
                                            if (sakuraWaveNonce == 0 && spideyWaveNonce == 0) {
                                                val nextTheme = specialTheme.next()
                                                when (nextTheme) {
                                                    MeloSpecialTheme.SAKURA -> {
                                                        sakuraWaveOrigin = logoCenter
                                                        sakuraWaveEntering = true
                                                        sakuraWaveNonce++
                                                    }
                                                    MeloSpecialTheme.SPIDEY -> {
                                                        spideyWaveTarget = MeloSpecialTheme.SPIDEY
                                                        spideyWaveNonce++
                                                    }
                                                    MeloSpecialTheme.NONE -> {
                                                        spideyWaveTarget = MeloSpecialTheme.NONE
                                                        spideyWaveNonce++
                                                    }
                                                }
                                            }
                                        },
                                        trackAccountIconBounds = tutorialPending && tutorialStep == AppearanceTutorialStep.NONE && !showAccountDrawer,
                                        onAccountIconBoundsChanged = { rect ->
                                            if (accountIconBounds == null ||
                                                kotlin.math.abs(accountIconBounds!!.left - rect.left) > 2f ||
                                                kotlin.math.abs(accountIconBounds!!.top - rect.top) > 2f
                                            ) {
                                                accountIconBounds = rect
                                            }
                                        }
                                    )

                                    MeloTab.EXPLORE -> ExploreScene(
                                        onPlaySongTap = { song -> playSongWithSmartRadio(song) },
                                        onSongOptions = { selectedSongForOptions = it },
                                        repo = saavnRepository
                                    )

                                    MeloTab.LIBRARY -> MyWorldScene(
                                        likedSongs = likedSongsList,
                                        recentSongs = recentlyPlayedList,
                                        downloadedSongs = downloadedSongsList,
                                        playlists = userPlaylists,
                                        onOpenLiked = { currentRoute = NavRoute.LikedSongs },
                                        onOpenRecent = { currentRoute = NavRoute.RecentlyPlayed },
                                        onOpenDownloads = { currentRoute = NavRoute.Downloads },
                                        onCreatePlaylist = {
                                            currentRoute = NavRoute.CreatePlaylist
                                        },
                                        onImportPlaylist = { showImportSheet = true },
                                        onOpenLocalAudio = { showLocalAudioSheet = true },
                                        onOpenPlaylist = { currentRoute = it },
                                        onPlayCollection = { list ->
                                            if (list.isNotEmpty()) startSongPlayback(
                                                list.first(),
                                                list
                                            )
                                        }
                                    )
                                }
                            }

                            if (playerTier == PlayerTier.MINI) {
                                MeloBottomNav(
                                    selectedTab = currentTab,
                                    onSelectTab = {
                                        currentTab = it
                                        currentRoute = NavRoute.Main
                                    },
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .navigationBarsPadding()
                                        .padding(bottom = 12.dp)
                                )
                            }
                        }
                    } else {
                        Box(Modifier.fillMaxSize()) {
                            when (route) {
                                NavRoute.Main -> {}
                                is NavRoute.CreatePlaylist -> CreatePlaylistScene(
                                    onBack = { currentRoute = NavRoute.Main },
                                    onCreate = { name, img ->
                                        userPlaylists.add(0, UserPlaylist(name, img))
                                        persistUserPlaylists()
                                        currentRoute = NavRoute.Main
                                    }
                                )

                                is NavRoute.PlaylistDetail -> {
                                    val targetPlaylist =
                                        userPlaylists.find { it.name == route.name }
                                            ?: UserPlaylist(
                                                route.name,
                                                route.cover,
                                                route.songs.toMutableList()
                                            )
                                    ForceDarkMeloTheme {
                                        PlaylistDetailScene(
                                        playlist = targetPlaylist,
                                        onPlay = { s, q -> startSongPlayback(s, q) },
                                        onDelete = {
                                            userPlaylists.removeAll { it.name == targetPlaylist.name }
                                            persistUserPlaylists()
                                            playlistReturnRoute = NavRoute.Main
                                            currentRoute = NavRoute.Main
                                        },
                                        onUpdatePlaylist = { newName, newCover, newSongs ->
                                            updatePlaylistInState(targetPlaylist.name) {
                                                UserPlaylist(
                                                    newName,
                                                    newCover,
                                                    newSongs.toMutableList()
                                                )
                                            }
                                            currentRoute =
                                                NavRoute.PlaylistDetail(newName, newCover, newSongs)
                                        },
                                        onBack = {
                                            val back = playlistReturnRoute
                                            playlistReturnRoute = NavRoute.Main
                                            currentRoute = back
                                        },
                                        repo = saavnRepository
                                        )
                                    }
                                }

                                is NavRoute.LikedSongs -> SongCollectionDetailScene(
                                    title = "Liked Songs",
                                    accentColor = Color(0xFFFF4081),
                                    bgColorTop = Color(0xFF880E4F),
                                    songs = likedSongsList,
                                    onPlay = { s, q -> startSongPlayback(s, q) },
                                    onBack = { currentRoute = NavRoute.Main }
                                )

                                is NavRoute.RecentlyPlayed -> SongCollectionDetailScene(
                                    title = "Recently Played",
                                    accentColor = Color(0xFF00E5FF),
                                    bgColorTop = Color(0xFF01579B),
                                    songs = recentlyPlayedList,
                                    onPlay = { s, q -> startSongPlayback(s, q) },
                                    onBack = { currentRoute = NavRoute.Main }
                                )

                                is NavRoute.Downloads -> DownloadsDetailScene(
                                    songs = downloadedSongsList,
                                    onPlay = { s, q -> startSongPlayback(s, q) },
                                    onDelete = { deleteDownloadedSong(it) },
                                    onBack = { currentRoute = NavRoute.Main }
                                )

                                is NavRoute.ArtistDetail -> ArtistDetailScene(
                                    artistName = route.artistName,
                                    repo = saavnRepository,
                                    onBack = { currentRoute = NavRoute.Main },
                                    onPlay = { s, q -> startSongPlayback(s, q) },
                                    onSongOptions = { selectedSongForOptions = it },
                                    onOpenArtist = { openArtistPage(it) },
                                    onOpenAlbum = { title, cover, albumSongs ->
                                        playlistReturnRoute = NavRoute.ArtistDetail(route.artistName)
                                        currentRoute = NavRoute.PlaylistDetail(title, cover, albumSongs)
                                    }
                                )

                                is NavRoute.AuthPortal,
                                is NavRoute.ProfilePortal,
                                is NavRoute.SoftwareUpdate,
                                is NavRoute.ConnectApps,
                                is NavRoute.Equalizer -> {}
                            }
                        }
                    }
                }
            }

            // Ambient backdrop scrim when Expanded Player is active
            if (backgroundDimAlpha > 0.01f) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(
                            Color.Black.copy(
                                alpha = if (MeloTheme.isLight) backgroundDimAlpha * 0.45f else backgroundDimAlpha
                            )
                        )
                )
            }

            val isKeyboardOpen = WindowInsets.ime.getBottom(LocalDensity.current) > 0
            val miniPlayerBottomPadding by animateDpAsState(
                targetValue = if (isKeyboardOpen) 10.dp else if (currentRoute == NavRoute.Main) 86.dp else 16.dp,
                animationSpec = spring(dampingRatio = 0.80f, stiffness = 380f),
                label = "mini_player_bottom_pad"
            )

            // LAYER 2: MiniPlayer Capsule
            AnimatedVisibility(
                visible = playerState.song != null && playerTier == PlayerTier.MINI &&
                        currentRoute != NavRoute.AuthPortal &&
                        currentRoute != NavRoute.ProfilePortal &&
                        currentRoute != NavRoute.SoftwareUpdate &&
                        currentRoute != NavRoute.ConnectApps &&
                        currentRoute != NavRoute.Equalizer,
                enter = slideInVertically(
                    initialOffsetY = { it / 2 },
                    animationSpec = tween(260, easing = FastOutSlowInEasing)
                ) + scaleIn(
                    initialScale = 0.92f,
                    animationSpec = tween(260, easing = FastOutSlowInEasing)
                ) + fadeIn(tween(200)),
                exit = slideOutVertically(
                    targetOffsetY = { -it / 2 },
                    animationSpec = tween(200, easing = FastOutSlowInEasing)
                ) + scaleOut(
                    targetScale = 0.92f,
                    animationSpec = tween(200, easing = FastOutSlowInEasing)
                ) + fadeOut(tween(150)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(bottom = miniPlayerBottomPadding, start = 14.dp, end = 14.dp)
            ) {
                playerState.song?.let { song ->
                    PremiumMiniPlayer(
                        song = song,
                        artworkColor = smoothArtworkColor,
                        secondaryColor = smoothSecondaryColor,
                        isPlaying = playerState.isPlaying,
                        isBuffering = playerState.isBuffering,
                        progressProvider = {
                            val total =
                                if (currentTrackDurationMs > 0f) currentTrackDurationMs else parseDurationMs(
                                    song.durationText
                                )
                            (currentPlaybackPositionMs / total).coerceIn(0f, 1f)
                        },
                        onExpand = {
                            dismissKeyboard()
                            playerTier = PlayerTier.EXPANDED
                        },
                        onTogglePlay = {
                            userPausedManually = playerState.isPlaying
                            player.togglePlayPause(
                                resolveIfIdle = {
                                    startSongPlayback(
                                        song = song,
                                        contextQueue = if (currentQueue.isNotEmpty()) currentQueue else listOf(
                                            song
                                        )
                                    )
                                }
                            )
                        },
                        onNext = { playNext() },
                        onPrev = { playPrev() }
                    )
                }
            }

            // Touch-only dismiss layer (visual dim is drawn directly via drawWithContent above for 0-pop fade!)
            if (showAccountDrawer) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { _, dragAmount ->
                                if (dragAmount > 18f) {
                                    showAccountDrawer = false
                                }
                            }
                        }
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            showAccountDrawer = false
                        }
                )
            }
            } // End Main Content Wrapper

            // TOP-LEVEL FLUID OVERLAYS: Profile / Auth / Software Update (zero competing drawer scale/clip!)
            val overlayEase = remember { CubicBezierEasing(0.16f, 1f, 0.3f, 1f) }
            AnimatedVisibility(
                visible = currentRoute == NavRoute.ProfilePortal,
                enter = scaleIn(
                    animationSpec = tween(400, easing = overlayEase),
                    initialScale = 0.92f,
                    transformOrigin = TransformOrigin(0.84f, 0.14f)
                ) + fadeIn(tween(260, easing = overlayEase)),
                exit = scaleOut(
                    animationSpec = tween(320, easing = overlayEase),
                    targetScale = 0.92f,
                    transformOrigin = TransformOrigin(0.84f, 0.14f)
                ) + fadeOut(tween(240, easing = overlayEase))
            ) {
                MeloProfileMasterpieceScene(
                    onBack = { currentRoute = NavRoute.Main },
                    onSignInRequest = { currentRoute = NavRoute.AuthPortal },
                    onCheckUpdates = {
                        updateReturnRoute = NavRoute.ProfilePortal
                        currentRoute = NavRoute.SoftwareUpdate
                        checkGithubForUpdates(silentBackgroundCheck = false)
                    }
                )
            }

            AnimatedVisibility(
                visible = currentRoute == NavRoute.AuthPortal,
                enter = scaleIn(
                    animationSpec = tween(400, easing = overlayEase),
                    initialScale = 0.92f,
                    transformOrigin = TransformOrigin(0.84f, 0.14f)
                ) + fadeIn(tween(260, easing = overlayEase)),
                exit = scaleOut(
                    animationSpec = tween(320, easing = overlayEase),
                    targetScale = 0.92f,
                    transformOrigin = TransformOrigin(0.84f, 0.14f)
                ) + fadeOut(tween(240, easing = overlayEase))
            ) {
                LaunchedEffect(supabaseSync.isLoggedIn) {
                    if (supabaseSync.isLoggedIn && currentRoute == NavRoute.AuthPortal) {
                        currentRoute = NavRoute.Main
                    }
                }
                MeloAuthMasterpieceScene(
                    onBack = { currentRoute = NavRoute.Main },
                    onAuthSuccess = { snapshot ->
                        applyCloudVaultToLocal(snapshot)
                        currentRoute = NavRoute.Main
                    }
                )
            }

            AnimatedVisibility(
                visible = currentRoute == NavRoute.SoftwareUpdate,
                enter = slideInHorizontally(
                    animationSpec = tween(380, easing = overlayEase),
                    initialOffsetX = { it / 3 }
                ) + fadeIn(tween(240, easing = overlayEase)),
                exit = slideOutHorizontally(
                    animationSpec = tween(320, easing = overlayEase),
                    targetOffsetX = { it / 3 }
                ) + fadeOut(tween(220, easing = overlayEase))
            ) {
                SoftwareUpdateScene(
                    currentVersion = currentAppVersionName,
                    currentVersionCode = BuildConfig.VERSION_CODE,
                    updateVersion = updateVersion,
                    updateNotes = updateNotes,
                    updateSizeBytes = updateSizeBytes,
                    updatePublishedAt = updatePublishedDate,
                    isCheckingUpdate = isCheckingUpdate,
                    updateCheckError = updateCheckError,
                    lastCheckedAtMs = lastUpdateCheckTimeMs,
                    isDownloading = isDownloadingUpdate,
                    downloadProgress = updateDownloadProgress,
                    downloadedBytes = updateDownloadedBytes,
                    totalBytes = updateTotalBytes,
                    isReadyToInstall = isUpdateReadyToInstall,
                    downloadError = updateDownloadError,
                    onBack = { currentRoute = updateReturnRoute },
                    onCheckForUpdate = {
                        checkGithubForUpdates(silentBackgroundCheck = false)
                    },
                    onDownloadAndInstall = {
                        downloadAndInstallUpdate()
                    },
                    onCancelDownload = {
                        cancelUpdateDownload()
                    },
                    onInstallReadyApk = {
                        installApk(this@MainActivity)
                    }
                )
            }

            AnimatedVisibility(
                visible = currentRoute == NavRoute.ConnectApps,
                enter = slideInHorizontally(
                    animationSpec = tween(380, easing = overlayEase),
                    initialOffsetX = { it / 3 }
                ) + fadeIn(tween(240, easing = overlayEase)),
                exit = slideOutHorizontally(
                    animationSpec = tween(320, easing = overlayEase),
                    targetOffsetX = { it / 3 }
                ) + fadeOut(tween(220, easing = overlayEase))
            ) {
                ConnectAppsScene(
                    isSpotifyConnected = isSpotifyConnected,
                    spotifyDisplayName = spotifySync.displayName,
                    spotifyLastSyncAtMs = spotifyLastSyncAtMs,
                    spotifyAutoSyncEnabled = spotifyAutoSyncEnabled,
                    isSpotifySyncing = isSpotifySyncing,
                    spotifySyncProgress = spotifySyncProgress,
                    spotifySyncStatus = spotifySyncStatus,
                    onToggleSpotifyAutoSync = { enabled ->
                        spotifyAutoSyncEnabled = enabled
                        spotifySync.autoSyncEnabled = enabled
                    },
                    onConnectSpotify = { showSpotifyWebLogin = true },
                    onSyncSpotifyNow = { startSpotifyLibrarySync(silent = false) },
                    onDisconnectSpotify = {
                        spotifySyncJob?.cancel()
                        spotifySync.disconnect()
                        isSpotifyConnected = false
                        isSpotifySyncing = false
                        spotifySyncProgress = 0f
                        spotifySyncStatus = ""
                        spotifyLastSyncAtMs = 0L
                        Toast.makeText(this@MainActivity, "Spotify disconnected", Toast.LENGTH_SHORT).show()
                    },
                    isYtMusicConnected = isYtMusicConnected,
                    ytMusicLastSyncAtMs = ytMusicLastSyncAtMs,
                    ytMusicAutoSyncEnabled = ytMusicAutoSyncEnabled,
                    isYtMusicSyncing = isYtMusicSyncing,
                    ytMusicSyncProgress = ytMusicSyncProgress,
                    ytMusicSyncStatus = ytMusicSyncStatus,
                    onToggleYtMusicAutoSync = { enabled ->
                        ytMusicAutoSyncEnabled = enabled
                        ytMusicSync.autoSyncEnabled = enabled
                    },
                    onConnectYouTubeMusic = { showYtMusicLogin = true },
                    onSyncYtMusicNow = { startYtMusicLibrarySync(silent = false) },
                    onDisconnectYtMusic = {
                        ytMusicSyncJob?.cancel()
                        ytMusicSync.disconnect()
                        isYtMusicConnected = false
                        isYtMusicSyncing = false
                        ytMusicSyncProgress = 0f
                        ytMusicSyncStatus = ""
                        ytMusicLastSyncAtMs = 0L
                        Toast.makeText(this@MainActivity, "YouTube Music disconnected", Toast.LENGTH_SHORT).show()
                    },
                    onConnectAppleMusic = {
                        Toast.makeText(this@MainActivity, "Apple Music coming soon!", Toast.LENGTH_SHORT).show()
                    },
                    onBack = { currentRoute = NavRoute.Main }
                )
            }

            AnimatedVisibility(
                visible = currentRoute == NavRoute.Equalizer,
                enter = slideInHorizontally(
                    animationSpec = tween(380, easing = overlayEase),
                    initialOffsetX = { it / 3 }
                ) + fadeIn(tween(240, easing = overlayEase)),
                exit = slideOutHorizontally(
                    animationSpec = tween(320, easing = overlayEase),
                    targetOffsetX = { it / 3 }
                ) + fadeOut(tween(220, easing = overlayEase))
            ) {
                EqualizerScene(onBack = { currentRoute = NavRoute.Main })
            }

            if (showSpotifyWebLogin) {
                SpotifyWebLoginOverlay(
                    onSessionCaptured = { spDc, spKey ->
                        showSpotifyWebLogin = false
                        lifecycleScope.launch {
                            Toast.makeText(
                                this@MainActivity,
                                "Connecting to Spotify…",
                                Toast.LENGTH_SHORT
                            ).show()
                            val res = spotifySync.saveSpDcSession(spDc, spKey)
                            val name = res.getOrNull()
                            if (name != null) {
                                isSpotifyConnected = true
                                spotifyAutoSyncEnabled = spotifySync.autoSyncEnabled
                                Toast.makeText(
                                    this@MainActivity,
                                    "Connected Spotify as $name!",
                                    Toast.LENGTH_SHORT
                                ).show()
                                startSpotifyLibrarySync(silent = false)
                            } else {
                                Toast.makeText(
                                    this@MainActivity,
                                    res.exceptionOrNull()?.message ?: "Could not connect Spotify. Please try again.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    },
                    onDismiss = { showSpotifyWebLogin = false }
                )
            }

            if (showYtMusicLogin) {
                YouTubeMusicLoginOverlay(
                    onCookiesCaptured = { cookies ->
                        showYtMusicLogin = false
                        if (ytMusicSync.saveSessionCookies(cookies)) {
                            isYtMusicConnected = true
                            ytMusicAutoSyncEnabled = ytMusicSync.autoSyncEnabled
                            Toast.makeText(
                                this@MainActivity,
                                "Connected YouTube Music!",
                                Toast.LENGTH_SHORT
                            ).show()
                            startYtMusicLibrarySync(silent = false)
                        } else {
                            Toast.makeText(
                                this@MainActivity,
                                "Please sign in to YouTube Music first.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    onDismiss = { showYtMusicLogin = false }
                )
            }

            // LAYER 3: Full-Screen Player
            AnimatedVisibility(
                visible = playerState.song != null && playerTier == PlayerTier.EXPANDED,
                enter = slideInVertically(
                    initialOffsetY = { fullHeight -> (fullHeight * 0.65f).toInt() },
                    animationSpec = tween(320, easing = FastOutSlowInEasing)
                ) + scaleIn(
                    initialScale = 0.88f,
                    animationSpec = tween(320, easing = FastOutSlowInEasing)
                ) + fadeIn(tween(220)),
                exit = slideOutVertically(
                    targetOffsetY = { fullHeight -> (fullHeight * 0.65f).toInt() },
                    animationSpec = tween(260, easing = FastOutSlowInEasing)
                ) + scaleOut(
                    targetScale = 0.88f,
                    animationSpec = tween(260, easing = FastOutSlowInEasing)
                ) + fadeOut(tween(180))
            ) {
                playerState.song?.let { song ->
                    ImmersivePlayerScene(
                        song = song,
                        artworkColor = smoothArtworkColor,
                        secondaryColor = smoothSecondaryColor,
                        isPlaying = playerState.isPlaying,
                        isBuffering = playerState.isBuffering,
                        currentPositionProvider = { currentPlaybackPositionMs },
                        totalDurationProvider = {
                            if (currentTrackDurationMs > 0f) currentTrackDurationMs
                            else parseDurationMs(song.durationText)
                        },
                        isLiked = likedSongsList.any { it.id == song.id },
                        queue = currentQueue,
                        currentQueueIndex = currentQueueIndex,
                        playlists = userPlaylists,
                        playMode = playMode,
                        downloadProgress = downloadProgressMap[song.id]
                            ?: (if (downloadedSongsList.any { it.id == song.id }) -1f else 0f),
                        onDownloadClick = { downloadSongInternally(song) },
                        onLikeToggle = { toggleLikeSong(song) },
                        onAddToPlaylist = { pl -> addSongToPlaylist(pl, song) },
                        onPlayQueueSong = { qSong -> startSongPlayback(qSong, currentQueue) },
                        onRemoveFromQueue = { songToRemove ->
                            val removeIndex = currentQueue.indexOf(songToRemove)
                            if (removeIndex != -1) {
                                currentQueue.removeAt(removeIndex)
                                if (removeIndex < currentQueueIndex) {
                                    currentQueueIndex = (currentQueueIndex - 1).coerceAtLeast(0)
                                }
                                persistQueueState()
                            }
                        },
                        onCollapse = { playerTier = PlayerTier.MINI },
                        onTogglePlay = {
                            userPausedManually = playerState.isPlaying
                            player.togglePlayPause(
                                resolveIfIdle = {
                                    startSongPlayback(
                                        song = song,
                                        contextQueue = if (currentQueue.isNotEmpty()) currentQueue else listOf(
                                            song
                                        )
                                    )
                                }
                            )
                        },
                        onNext = { playNext() },
                        onPrev = { playPrev() },
                        onTogglePlayMode = {
                            playMode = when (playMode) {
                                MODE_REPEAT_ALL -> MODE_REPEAT_ONE
                                MODE_REPEAT_ONE -> MODE_SHUFFLE
                                else -> MODE_REPEAT_ALL
                            }
                            PlaybackQueueManager.setPlayMode(playMode)
                            MusicService.syncNotificationControls()
                        },
                        onSeek = { seekSong(it) },
                        onUserSeekingChange = { isUserSeeking = it },
                        onEnterCinematic = {
                            playerTier = PlayerTier.CINEMATIC
                            context.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        },
                        onOpenArtist = { openArtistPage(it) },
                        repository = saavnRepository
                    )
                }
            }

            AnimatedVisibility(
                visible = playerState.song != null && playerTier == PlayerTier.CINEMATIC,
                enter = fadeIn(tween(500)),
                exit = fadeOut(tween(500))
            ) {
                playerState.song?.let { song ->
                    CinematicLandscapeScene(
                        song = song,
                        artworkColor = smoothArtworkColor,
                        secondaryColor = smoothSecondaryColor,
                        isPlaying = playerState.isPlaying,
                        currentPositionProvider = { currentPlaybackPositionMs },
                        onExit = {
                            playerTier = PlayerTier.EXPANDED
                            context.requestedOrientation =
                                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                        },
                        onTogglePlay = {
                            userPausedManually = playerState.isPlaying
                            player.togglePlayPause()
                        },
                        onSeek = { seekSong(it) },
                        repository = saavnRepository
                    )
                }
            }

            selectedSongForOptions?.let { targetSong ->
                ModalBottomSheet(
                    onDismissRequest = { selectedSongForOptions = null },
                    containerColor = DeepSurface
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp)
                            .padding(bottom = 36.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = targetSong.thumbnailUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(54.dp).clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    targetSong.title,
                                    color = TextPure,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    targetSong.artist,
                                    color = TextMuted,
                                    fontSize = 13.sp,
                                    maxLines = 1
                                )
                            }
                            DownloadStateIcon(
                                progress = downloadProgressMap[targetSong.id]
                                    ?: (if (downloadedSongsList.any { it.id == targetSong.id }) -1f else 0f),
                                onClick = { downloadSongInternally(targetSong) }
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        HorizontalDivider(color = GlassSurface)
                        Spacer(Modifier.height(8.dp))

                        ListItem(
                            headlineContent = {
                                Text(
                                    "Play Immediately (Keep Queue)",
                                    color = TextPure,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            leadingContent = {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = MeloAccent
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable {
                                playImmediatelyPreservingQueue(targetSong)
                                selectedSongForOptions = null
                            }
                        )
                        ListItem(
                            headlineContent = {
                                Text(
                                    "Play Next",
                                    color = TextPure,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            leadingContent = {
                                Icon(
                                    Icons.Rounded.QueuePlayNext,
                                    contentDescription = null,
                                    tint = Color(0xFF00E5FF)
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable {
                                insertPlayNext(targetSong)
                                selectedSongForOptions = null
                            }
                        )
                        ListItem(
                            headlineContent = {
                                Text(
                                    "Add to End of Queue",
                                    color = TextPure,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            leadingContent = {
                                Icon(
                                    Icons.AutoMirrored.Rounded.PlaylistAdd,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD54F)
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable {
                                appendToQueue(targetSong)
                                selectedSongForOptions = null
                            }
                        )
                        ListItem(
                            headlineContent = {
                                Text(
                                    "Start Fresh Radio from Song",
                                    color = TextPure,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            leadingContent = {
                                Icon(
                                    Icons.Rounded.Radio,
                                    contentDescription = null,
                                    tint = Color(0xFF9B51E0)
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable {
                                playSongWithSmartRadio(targetSong)
                                selectedSongForOptions = null
                            }
                        )
                        ListItem(
                            headlineContent = {
                                Text(
                                    "View ${
                                        targetSong.artist.split(",").first().trim()
                                    }", color = TextPure, fontWeight = FontWeight.Medium
                                )
                            },
                            leadingContent = {
                                Icon(
                                    Icons.Rounded.Person,
                                    contentDescription = null,
                                    tint = Color(0xFFFFCD01)
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable {
                                val name = targetSong.artist
                                selectedSongForOptions = null
                                openArtistPage(name)
                            }
                        )
                        ListItem(
                            headlineContent = {
                                Text(
                                    "Start ${
                                        targetSong.artist.split(",").first()
                                    } Radio", color = TextPure, fontWeight = FontWeight.Medium
                                )
                            },
                            leadingContent = {
                                Icon(
                                    Icons.Rounded.PersonSearch,
                                    contentDescription = null,
                                    tint = Color(0xFF00E676)
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable {
                                startArtistRadio(targetSong.artist)
                                selectedSongForOptions = null
                            }
                        )
                    }
                }
            }


            BuyMeAChaiDialog(
                visible = showChaiPopup &&
                        currentRoute == NavRoute.Main &&
                        currentTab == MeloTab.HOME &&
                        playerTier == PlayerTier.MINI,
                onDismiss = {
                    showChaiPopup = false
                    prefs.edit().putString("chai_dismissed_version", currentChaiVersionKey).apply()
                }
            )

            AppearanceTutorialOverlay(
                step = tutorialStep,
                accountIconBounds = accountIconBounds,
                appearanceCardBounds = appearanceCardBounds,
                onStep1TargetTapped = {
                    tutorialStep = AppearanceTutorialStep.NONE
                    waitingForDrawerTutorial = true
                    showDrawerPrivacyView = false
                    showAccountDrawer = true
                },
                onStep2ModeCycleTapped = { tapOffset ->
                    val card = appearanceCardBounds
                    if (card != null && card.width > 0f) {
                        val relX = ((tapOffset.x - card.left) / card.width).coerceIn(0f, 1f)
                        val chosen = when {
                            relX < 0.34f -> MeloThemeMode.DARK
                            relX < 0.67f -> MeloThemeMode.LIGHT
                            else -> MeloThemeMode.SYSTEM
                        }
                        specialTheme = MeloSpecialTheme.NONE
                        themeMode = chosen
                        prefs.edit()
                            .putBoolean("sakura_mode_enabled", false)
                            .putString("theme_mode", chosen.prefKey)
                            .apply()
                    }
                },
                onFinish = { markAppearanceTutorialSeen() },
                onSkip = { markAppearanceTutorialSeen() }
            )

            // Full-screen Cherry Blossom wave sweeping across the app on Melo logo tap
            SakuraWaveTransitionOverlay(
                triggerNonce = sakuraWaveNonce,
                origin = sakuraWaveOrigin,
                enteringSakura = sakuraWaveEntering,
                onMidpointSwitch = {
                    val target = if (sakuraWaveEntering) MeloSpecialTheme.SAKURA else MeloSpecialTheme.NONE
                    specialTheme = target
                    prefs.edit().putString("special_theme_mode", target.prefKey).apply()
                },
                onComplete = {
                    sakuraWaveNonce = 0
                }
            )

            // Full-screen heroic Spider-Man web drop transition
            SpideyTransitionOverlay(
                triggerNonce = spideyWaveNonce,
                enteringSpidey = spideyWaveTarget == MeloSpecialTheme.SPIDEY,
                onMidpointSwitch = {
                    specialTheme = spideyWaveTarget
                    prefs.edit().putString("special_theme_mode", spideyWaveTarget.prefKey).apply()
                },
                onComplete = {
                    spideyWaveNonce = 0
                }
            )

            if (showAudioQualityPopup) {
                var selectedQuality by remember {
                    mutableStateOf(
                        prefs.getString("pref_streaming_quality", "Data Saver") ?: "Data Saver"
                    )
                }
                val qualityOptions = listOf("Data Saver", "Normal", "High")
                Dialog(onDismissRequest = { showAudioQualityPopup = false }) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = MeloTheme.colors.cardSurface,
                        tonalElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                        ) {
                            Text(
                                text = "Audio Quality",
                                color = TextPure,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(14.dp))
                            qualityOptions.forEachIndexed { idx, option ->
                                val isSelected = selectedQuality.equals(option, ignoreCase = true) ||
                                    (option == "High" && selectedQuality.contains("320")) ||
                                    (option == "Normal" && selectedQuality.contains("160"))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (isSelected) Color(0xFFFFCD01).copy(alpha = 0.14f)
                                            else MeloTheme.colors.cardSurfaceElevated
                                        )
                                        .clickable {
                                            selectedQuality = option
                                            prefs.edit().putString("pref_streaming_quality", option).apply()
                                            preResolvedStreamUrls.clear()
                                            saavnRepository.clearStreamCache()
                                            showAudioQualityPopup = false
                                            Toast.makeText(
                                                context,
                                                "Audio quality set to $option",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            val activeSong = playerState.song
                                            val resumePosMs = currentPlaybackPositionMs.toLong()
                                            val wasPlaying = playerState.isPlaying
                                            if (activeSong != null && activeSong.localPath.isNullOrBlank() && wasPlaying) {
                                                player.play(activeSong) { target ->
                                                    saavnRepository.getStreamUrl(target)?.also {
                                                        preResolvedStreamUrls[target.id] = it
                                                    }
                                                }
                                                if (resumePosMs > 2000L) {
                                                    lifecycleScope.launch {
                                                        delay(900)
                                                        player.seekTo(resumePosMs)
                                                    }
                                                }
                                            }
                                        }
                                        .padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = option,
                                        color = if (isSelected) (if (MeloTheme.isLight) Color(0xFF9C7200) else Color(0xFFFFCD01)) else TextPure,
                                        fontSize = 15.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = "Selected",
                                            tint = if (MeloTheme.isLight) Color(0xFF9C7200) else Color(0xFFFFCD01),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                if (idx < qualityOptions.lastIndex) {
                                    Spacer(Modifier.height(8.dp))
                                }
                            }
                        }
                    }
                }
            }


            pendingDownloadSong?.let { targetDlSong ->
                DownloadQualityModalSheet(
                    song = targetDlSong,
                    onDismiss = { pendingDownloadSong = null },
                    onSelectQuality = { bitrate ->
                        pendingDownloadSong = null
                        executeSongDownload(targetDlSong, bitrate)
                    }
                )
            }

            if (showLocalAudioSheet) {
                LocalAudioModalSheet(
                    onDismiss = { showLocalAudioSheet = false },
                    onPlayTrack = { song, list ->
                        startSongPlayback(song, list)
                    }
                )
            }

            if (showImportSheet) {
                var linkOrName by remember { mutableStateOf("") }
                var isImporting by remember { mutableStateOf(false) }
                var importProgress by remember { mutableFloatStateOf(0f) }
                var importStatus by remember { mutableStateOf("") }

                SonicImporterModalSheet(
                    linkOrName = linkOrName,
                    onLinkChange = { linkOrName = it },
                    isImporting = isImporting,
                    importProgress = importProgress,
                    importStatus = importStatus,
                    onDismiss = { showImportSheet = false },
                    onStartImport = {
                        isImporting = true
                        importProgress = 0.05f
                        val rawInput = linkOrName.trim()
                        importStatus = when {
                            rawInput.contains("youtube.com") || rawInput.contains("youtu.be") ->
                                "Connecting to YouTube Music..."
                            rawInput.contains("music.apple.com") ->
                                "Connecting to Apple Music..."
                            rawInput.contains("spotify") ->
                                "Connecting to Spotify..."
                            else -> "Searching tracks..."
                        }
                        lifecycleScope.launch(Dispatchers.IO) {
                            var playlistTitle = "Imported Playlist"
                            var playlistCover = ""
                            val trackQueryList = mutableListOf<Pair<String, String>>()
                            val resolvedSongs = mutableListOf<Song>()

                            var targetUrl = rawInput
                            if (targetUrl.contains("spotify.link")) {
                                try {
                                    val headReq = Request.Builder().url(targetUrl)
                                        .header("User-Agent", "Mozilla/5.0").build()
                                    httpClient.newCall(headReq).execute().use { headResp ->
                                        targetUrl = headResp.request.url.toString()
                                    }
                                } catch (_: Exception) {
                                }
                            }

                            if (targetUrl.contains("spotify.com")) {
                                try {
                                    val type = when {
                                        targetUrl.contains("/album/") -> "album"
                                        targetUrl.contains("/track/") -> "track"
                                        else -> "playlist"
                                    }
                                    val idMatch =
                                        Regex("$type/([a-zA-Z0-9]+)").find(targetUrl)
                                    val spotifyId = idMatch?.groupValues?.get(1)

                                    try {
                                        val oembedUrl =
                                            "https://open.spotify.com/oembed?url=${
                                                URLEncoder.encode(
                                                    targetUrl,
                                                    "UTF-8"
                                                )
                                            }"
                                        val oembedReq = Request.Builder().url(oembedUrl)
                                            .header("User-Agent", "Mozilla/5.0").build()
                                        httpClient.newCall(oembedReq).execute().use { res ->
                                            val oembedResp = res.body?.string() ?: ""
                                            val oembedJson =
                                                JsonParser.parseString(oembedResp).asJsonObject
                                            playlistTitle =
                                                oembedJson.get("title")?.asString
                                                    ?: playlistTitle
                                            playlistCover =
                                                oembedJson.get("thumbnail_url")?.asString
                                                    ?: playlistCover
                                        }
                                    } catch (_: Exception) {
                                    }

                                    if (spotifyId != null) {
                                        val embedUrl =
                                            "https://open.spotify.com/embed/$type/$spotifyId"
                                        val embedReq = Request.Builder()
                                            .url(embedUrl)
                                            .header(
                                                "User-Agent",
                                                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36"
                                            )
                                            .header("Accept-Language", "en-US,en;q=0.9")
                                            .build()
                                        val respHtml =
                                            httpClient.newCall(embedReq).execute()
                                                .use { it.body?.string() ?: "" }

                                        val nextDataMatch = Regex(
                                            """<script[^>]*id="__NEXT_DATA__"[^>]*>([\s\S]*?)</script>""",
                                            RegexOption.IGNORE_CASE
                                        ).find(respHtml)
                                        val jsonContent = nextDataMatch?.groupValues?.get(1)

                                        if (!jsonContent.isNullOrBlank()) {
                                            try {
                                                val root =
                                                    JsonParser.parseString(jsonContent).asJsonObject
                                                val entity = root.getAsJsonObject("props")
                                                    ?.getAsJsonObject("pageProps")
                                                    ?.getAsJsonObject("state")
                                                    ?.getAsJsonObject("data")
                                                    ?.getAsJsonObject("entity")

                                                if (entity != null) {
                                                    val name = entity.get("name")?.asString
                                                        ?: entity.get("title")?.asString
                                                    if (!name.isNullOrBlank()) playlistTitle =
                                                        name
                                                    val trackArray =
                                                        entity.getAsJsonArray("trackList")
                                                    if (trackArray != null) {
                                                        for (i in 0 until trackArray.size()) {
                                                            val tObj =
                                                                trackArray.get(i).asJsonObject
                                                            val tName =
                                                                tObj.get("title")?.asString
                                                                    ?: tObj.get("name")?.asString
                                                                    ?: ""
                                                            val tArtist =
                                                                tObj.get("subtitle")?.asString
                                                                    ?: ""
                                                            if (tName.isNotBlank()) {
                                                                trackQueryList.add(
                                                                    Pair(
                                                                        tName,
                                                                        tArtist
                                                                    )
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            } catch (_: Exception) {
                                            }
                                        }

                                        if (trackQueryList.isEmpty()) {
                                            val pattern =
                                                Regex(""""title"\s*:\s*"([^"]+)"\s*,\s*"subtitle"\s*:\s*"([^"]+)"""")
                                            pattern.findAll(respHtml).forEach { match ->
                                                val tName = match.groupValues[1].trim()
                                                val tArtist = match.groupValues[2].trim()
                                                if (tName.isNotBlank() && trackQueryList.none { it.first == tName }) {
                                                    trackQueryList.add(Pair(tName, tArtist))
                                                }
                                            }
                                        }
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            } else if (targetUrl.contains("youtube.com") || targetUrl.contains("youtu.be")) {
                                try {
                                    val listId = Regex("[?&]list=([a-zA-Z0-9_-]+)").find(targetUrl)?.groupValues?.get(1)
                                    val fetchUrl = if (!listId.isNullOrBlank()) {
                                        "https://www.youtube.com/playlist?list=$listId"
                                    } else {
                                        targetUrl
                                    }
                                    val ytReq = Request.Builder()
                                        .url(fetchUrl)
                                        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
                                        .header("Accept-Language", "en-US,en;q=0.9")
                                        .header("Cookie", "CONSENT=YES+cb.20210328-17-p0.en+FX+678")
                                        .build()
                                    val ytHtml = httpClient.newCall(ytReq).execute().use { it.body?.string() ?: "" }

                                    val ogTitle = Regex("""<meta\s+property="og:title"\s+content="([^"]+)"""", RegexOption.IGNORE_CASE)
                                        .find(ytHtml)?.groupValues?.get(1)
                                    if (!ogTitle.isNullOrBlank()) {
                                        playlistTitle = ogTitle.replace(" - YouTube Music", "").replace(" - YouTube", "").trim()
                                    }
                                    val ogImage = Regex("""<meta\s+property="og:image"\s+content="([^"]+)"""", RegexOption.IGNORE_CASE)
                                        .find(ytHtml)?.groupValues?.get(1)
                                    if (!ogImage.isNullOrBlank()) playlistCover = ogImage

                                    // Extract playlistVideoRenderer blocks cleanly without cross-block regex backtracking
                                    val titleRunRegex = Regex(""""title":\{"runs":\[\{"text":"([^"]+)"""")
                                    val bylineRunRegex = Regex(""""(?:short|long)BylineText":\{"runs":\[\{"text":"([^"]+)"""")
                                    ytHtml.split("\"playlistVideoRenderer\":{").drop(1).forEach { rawChunk ->
                                        val chunk = rawChunk.take(2500)
                                        val rawTitle = titleRunRegex.find(chunk)?.groupValues?.get(1) ?: return@forEach
                                        val rawArtist = bylineRunRegex.find(chunk)?.groupValues?.get(1).orEmpty()
                                        val tName = rawTitle
                                            .replace("\\u0026", "&")
                                            .replace("\\\"", "\"")
                                            .replace(Regex("""\s*\((?:Official|Lyric|Audio|Video)[^)]*\)""", RegexOption.IGNORE_CASE), "")
                                            .trim()
                                        val tArtist = rawArtist
                                            .replace(" - Topic", "")
                                            .replace("\\u0026", "&")
                                            .trim()
                                        if (tName.isNotBlank() && trackQueryList.none { it.first.equals(tName, ignoreCase = true) }) {
                                            trackQueryList.add(Pair(tName, tArtist))
                                        }
                                    }

                                    // Fallback for single YouTube / YT Music video link
                                    if (trackQueryList.isEmpty() && !ogTitle.isNullOrBlank()) {
                                        trackQueryList.add(Pair(playlistTitle, ""))
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            } else if (targetUrl.contains("music.apple.com")) {
                                try {
                                    val appleReq = Request.Builder()
                                        .url(targetUrl)
                                        .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
                                        .header("Accept-Language", "en-US,en;q=0.9")
                                        .build()
                                    val appleHtml = httpClient.newCall(appleReq).execute().use { it.body?.string() ?: "" }

                                    val ogTitle = Regex("""<meta\s+property="og:title"\s+content="([^"]+)"""", RegexOption.IGNORE_CASE)
                                        .find(appleHtml)?.groupValues?.get(1)
                                    if (!ogTitle.isNullOrBlank()) {
                                        playlistTitle = ogTitle
                                            .replace("&amp;", "&")
                                            .replace("&#39;", "'")
                                            .replace("&#x27;", "'")
                                            .replace("&quot;", "\"")
                                            .replace(Regex("""\s*on Apple Music$""", RegexOption.IGNORE_CASE), "")
                                            .replace(Regex("""\s*-\s*Playlist by.*$""", RegexOption.IGNORE_CASE), "")
                                            .trim()
                                    }
                                    val ogImage = Regex("""<meta\s+property="og:image"\s+content="([^"]+)"""", RegexOption.IGNORE_CASE)
                                        .find(appleHtml)?.groupValues?.get(1)
                                    if (!ogImage.isNullOrBlank()) playlistCover = ogImage

                                    // 1. Try JSON-LD MusicPlaylist / MusicAlbum track array
                                    val ldJsonMatches = Regex(
                                        """<script[^>]*type="application/ld\+json"[^>]*>([\s\S]*?)</script>""",
                                        RegexOption.IGNORE_CASE
                                    ).findAll(appleHtml)
                                    for (ldMatch in ldJsonMatches) {
                                        runCatching {
                                            val ldObj = JsonParser.parseString(ldMatch.groupValues[1]).asJsonObject
                                            val tracksArr = ldObj.getAsJsonArray("track")
                                            if (tracksArr != null) {
                                                for (i in 0 until tracksArr.size()) {
                                                    val tObj = tracksArr.get(i).asJsonObject
                                                    val tName = tObj.get("name")?.asString?.trim().orEmpty()
                                                    val artistElem = tObj.get("byArtist")
                                                    val tArtist = when {
                                                        artistElem != null && artistElem.isJsonArray && artistElem.asJsonArray.size() > 0 ->
                                                            artistElem.asJsonArray.get(0).asJsonObject.get("name")?.asString?.trim().orEmpty()
                                                        artistElem != null && artistElem.isJsonObject ->
                                                            artistElem.asJsonObject.get("name")?.asString?.trim().orEmpty()
                                                        else -> ""
                                                    }
                                                    if (tName.isNotBlank() && trackQueryList.none { it.first.equals(tName, ignoreCase = true) }) {
                                                        trackQueryList.add(Pair(tName, tArtist))
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    // 2. Fallback: Apple Music serialized-server-data / HTML song titles
                                    if (trackQueryList.isEmpty()) {
                                        val songPairRegex = Regex(""""title"\s*:\s*"([^"]{2,100})"\s*,\s*"artistName"\s*:\s*"([^"]{1,80})"""")
                                        songPairRegex.findAll(appleHtml).forEach { m ->
                                            val tName = m.groupValues[1].trim()
                                            val tArtist = m.groupValues[2].trim()
                                            if (tName.isNotBlank() && trackQueryList.none { it.first.equals(tName, ignoreCase = true) }) {
                                                trackQueryList.add(Pair(tName, tArtist))
                                            }
                                        }
                                    }

                                    // 3. Fallback: meta music:song tags or playlist title search
                                    if (trackQueryList.isEmpty() && playlistTitle.isNotBlank()) {
                                        trackQueryList.add(Pair(playlistTitle, ""))
                                    }
                                } catch (e: Exception) {
                                    e.printStackTrace()
                                }
                            }

                            if (trackQueryList.isNotEmpty()) {
                                val cappedTracks = trackQueryList.take(40)
                                val total = cappedTracks.size
                                var completedCount = 0

                                cappedTracks.chunked(5).forEach { batch ->
                                    val batchMatches = coroutineScope {
                                        batch.map { (trackTitle, trackArtist) ->
                                            async(Dispatchers.IO) {
                                                saavnRepository.searchSongsUnified("$trackTitle $trackArtist")
                                                    .firstOrNull()
                                            }
                                        }.awaitAll().filterNotNull()
                                    }
                                    resolvedSongs.addAll(batchMatches)
                                    completedCount =
                                        (completedCount + batch.size).coerceAtMost(total)
                                    val lastTitleInBatch =
                                        batch.lastOrNull()?.first.orEmpty()
                                    withContext(Dispatchers.Main) {
                                        importProgress =
                                            0.1f + ((completedCount.toFloat() / total.toFloat()) * 0.85f)
                                        importStatus =
                                            "Resolved $completedCount/$total: $lastTitleInBatch"
                                    }
                                }
                            } else {
                                playlistTitle =
                                    if (targetUrl.length > 25) "Imported Playlist" else targetUrl.replaceFirstChar { it.uppercase() }
                                resolvedSongs.addAll(
                                    saavnRepository.searchSongs(
                                        playlistTitle
                                    )
                                )
                            }

                            val finalCover = playlistCover.ifBlank {
                                resolvedSongs.firstOrNull()?.thumbnailUrl
                                    ?: PRESET_COVERS[0]
                            }

                            withContext(Dispatchers.Main) {
                                userPlaylists.add(
                                    0,
                                    UserPlaylist(
                                        name = playlistTitle,
                                        coverUrl = finalCover,
                                        songs = resolvedSongs
                                    )
                                )
                                persistUserPlaylists()
                                isImporting = false
                                showImportSheet = false
                            }
                        }
                    }
                )
            }
        }
    }

    @Composable
    private fun MeloHeartBurstButton(
        isLiked: Boolean,
        onToggle: () -> Unit,
        modifier: Modifier = Modifier,
        iconSize: androidx.compose.ui.unit.Dp = 28.dp,
        unlikedTint: Color = TextPure
    ) {
        val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
        val burstProgress = remember { Animatable(1f) }
        val heartScale = remember { Animatable(1f) }
        val scope = rememberCoroutineScope()

        Box(
            modifier = modifier
                .size(iconSize + 18.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    haptics.performHapticFeedback(
                        androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress
                    )
                    val willBeLiked = !isLiked
                    onToggle()
                    scope.launch {
                        if (willBeLiked) {
                            launch {
                                burstProgress.snapTo(0f)
                                burstProgress.animateTo(
                                    targetValue = 1f,
                                    animationSpec = tween(520, easing = FastOutSlowInEasing)
                                )
                            }
                            heartScale.snapTo(0.65f)
                            heartScale.animateTo(
                                targetValue = 1.32f,
                                animationSpec = spring(dampingRatio = 0.42f, stiffness = 700f)
                            )
                            heartScale.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f)
                            )
                        } else {
                            heartScale.snapTo(0.80f)
                            heartScale.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(dampingRatio = 0.65f, stiffness = 500f)
                            )
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            // 8-Particle Radial Spark Burst + Expanding Shockwave Ring
            if (burstProgress.value < 0.99f) {
                val burstAccent = MeloAccent
                val burstSecondary = when {
                    MeloTheme.isSpidey -> Color(0xFF2E7CFF)
                    MeloTheme.isSakura -> Color(0xFFFFB2CE)
                    else -> Color(0xFFFFD54F)
                }
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val p = burstProgress.value
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val maxRadius = size.minDimension * 0.48f

                    // Expanding shockwave ring
                    drawCircle(
                        color = burstAccent.copy(alpha = (1f - p) * 0.55f),
                        radius = maxRadius * (0.35f + p * 0.65f),
                        center = center,
                        style = Stroke(width = (2.5f * (1f - p)).dp.toPx())
                    )

                    // 8 radial sparks alternating Crimson & Gold (or Cherry & Blossom in Sakura mode!)
                    for (i in 0 until 8) {
                        val angleRad = (i * 45.0) * (Math.PI / 180.0)
                        val dist = maxRadius * (0.28f + p * 0.78f)
                        val sparkCenter = Offset(
                            x = center.x + (cos(angleRad) * dist).toFloat(),
                            y = center.y + (sin(angleRad) * dist).toFloat()
                        )
                        val sparkRadius = (3.2f * (1f - p)).dp.toPx()
                        drawCircle(
                            color = if (i % 2 == 0) burstAccent else burstSecondary,
                            radius = sparkRadius,
                            center = sparkCenter,
                            alpha = (1f - p).coerceIn(0f, 1f)
                        )
                    }
                }
            }

            Icon(
                imageVector = if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                contentDescription = "Like",
                tint = if (isLiked) MeloAccent else unlikedTint,
                modifier = Modifier
                    .size(iconSize)
                    .scale(heartScale.value)
            )
        }
    }

    @Composable
    private fun DownloadStateIcon(
        progress: Float,
        onClick: () -> Unit,
        modifier: Modifier = Modifier
    ) {
        val isDownloaded = progress == -1f
        val isDownloading = progress in 0.01f..0.99f

        Box(
            modifier = modifier
                .size(36.dp)
                .clip(CircleShape)
                .clickable(enabled = !isDownloaded && !isDownloading) { onClick() },
            contentAlignment = Alignment.Center
        ) {
            when {
                isDownloaded -> {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00E676)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = "Downloaded",
                            tint = VoidBlack,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                isDownloading -> {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(26.dp),
                            color = Color(0xFF00E5FF),
                            trackColor = Color(0x3300E5FF),
                            strokeWidth = 2.5.dp
                        )
                        Text(
                            text = "${(progress * 100).toInt()}",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E5FF)
                        )
                    }
                }

                else -> {
                    Icon(
                        Icons.Rounded.Download,
                        contentDescription = "Download",
                        tint = TextSubtle,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    private suspend fun extractTwoDominantColorsAndBitmap(
        context: Context,
        imageUrl: String
    ): Triple<Color, Color, Bitmap?> {
        artworkPaletteCache.get(imageUrl)?.let { (cachedPrimary, cachedSecondary) ->
            return Triple(cachedPrimary, cachedSecondary, null)
        }
        return withContext(Dispatchers.IO) {
            try {
                val loader = context.imageLoader
                val request = ImageRequest.Builder(context)
                    .data(imageUrl)
                    .size(48, 48) // 48x48 micro-sample cuts decode overhead by 4x
                    .bitmapConfig(Bitmap.Config.RGB_565)
                    .allowHardware(false)
                    .build()
                val result = (loader.execute(request) as? SuccessResult)?.drawable
                val bitmap = (result as? BitmapDrawable)?.bitmap
                if (bitmap != null) {
                    data class ColorSample(val color: Int, val hsv: FloatArray, val weight: Float)
                    val samples = ArrayList<ColorSample>()
                    val stepX = (bitmap.width / 12).coerceAtLeast(1)
                    val stepY = (bitmap.height / 12).coerceAtLeast(1)

                    for (x in 0 until bitmap.width step stepX) {
                        for (y in 0 until bitmap.height step stepY) {
                            val pixel = bitmap.getPixel(x, y)
                            val hsv = FloatArray(3)
                            android.graphics.Color.colorToHSV(pixel, hsv)
                            if (hsv[1] > 0.12f && hsv[2] > 0.12f) {
                                samples += ColorSample(
                                    color = pixel,
                                    hsv = hsv,
                                    weight = 0.35f + 0.65f * hsv[1]
                                )
                            }
                        }
                    }

                    fun hueDistance(first: Float, second: Float): Float {
                        val difference = abs(first - second)
                        return minOf(difference, 360f - difference)
                    }

                    fun hueScore(centerHue: Float): Float = samples.sumOf { sample ->
                        val distance = hueDistance(centerHue, sample.hsv[0])
                        if (distance <= 22f) {
                            (sample.weight * (1f - distance / 44f)).toDouble()
                        } else {
                            0.0
                        }
                    }.toFloat()

                    val primaryHue = samples.maxByOrNull { hueScore(it.hsv[0]) }?.hsv?.get(0)
                    val secondaryHue = primaryHue?.let { primary ->
                        val primaryScore = hueScore(primary)
                        val secondary = samples.asSequence()
                            .filter { hueDistance(primary, it.hsv[0]) >= 40f }
                            .maxByOrNull { hueScore(it.hsv[0]) }
                        secondary?.hsv?.get(0)?.takeIf {
                            hueScore(it) >= primaryScore * 0.15f
                        }
                    }

                    fun representativeColor(centerHue: Float?): Int {
                        if (centerHue == null) {
                            return bitmap.getPixel(bitmap.width / 2, bitmap.height / 2)
                        }
                        var red = 0.0
                        var green = 0.0
                        var blue = 0.0
                        var totalWeight = 0.0
                        samples.forEach { sample ->
                            val distance = hueDistance(centerHue, sample.hsv[0])
                            if (distance <= 22f) {
                                val weight = sample.weight * (1f - distance / 44f)
                                red += android.graphics.Color.red(sample.color) * weight
                                green += android.graphics.Color.green(sample.color) * weight
                                blue += android.graphics.Color.blue(sample.color) * weight
                                totalWeight += weight
                            }
                        }
                        if (totalWeight == 0.0) {
                            return bitmap.getPixel(bitmap.width / 2, bitmap.height / 2)
                        }
                        return android.graphics.Color.rgb(
                            (red / totalWeight).toInt(),
                            (green / totalWeight).toInt(),
                            (blue / totalWeight).toInt()
                        )
                    }

                    fun boost(color: Int): Color {
                        val hsv = FloatArray(3)
                        android.graphics.Color.colorToHSV(color, hsv)
                        if (hsv[1] > 0.12f) hsv[1] = hsv[1].coerceAtLeast(0.82f)
                        hsv[2] = hsv[2].coerceAtLeast(0.78f)
                        return Color(android.graphics.Color.HSVToColor(hsv))
                    }

                    val boosted1 = boost(representativeColor(primaryHue))
                    val boosted2 = boost(representativeColor(secondaryHue ?: primaryHue))

                    artworkPaletteCache.put(imageUrl, boosted1 to boosted2)
                    Triple(boosted1, boosted2, bitmap)
                } else Triple(Color(0xFFFF5252), Color(0xFF00E5FF), null)
            } catch (_: Exception) {
                Triple(Color(0xFFFF5252), Color(0xFF00E5FF), null)
            }
        }
    }

    private suspend fun extractDominantColorAndBitmap(
        context: Context,
        imageUrl: String
    ): Pair<Color, Bitmap?> {
        val (c1, _, bmp) = extractTwoDominantColorsAndBitmap(context, imageUrl)
        return Pair(c1, bmp)
    }

    @Composable
    private fun rememberShimmerBrush(): Brush {
        val transition = rememberInfiniteTransition(label = "shimmer_trans")
        val translateAnim by transition.animateFloat(
            initialValue = -350f,
            targetValue = 1350f,
            animationSpec = infiniteRepeatable(
                animation = tween(1450, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_offset"
        )
        val shimmerBase = MeloTheme.colors.shimmerBase
        val shimmerHighlight = MeloTheme.colors.shimmerHighlight
        return Brush.linearGradient(
            colors = listOf(shimmerBase, shimmerHighlight, shimmerBase),
            start = Offset(translateAnim, 0f),
            end = Offset(translateAnim + 380f, 220f)
        )
    }

    // ==========================================
    // SCENE 01: HOME + TRUE BOREALIS RIBBON AURORA
    // ==========================================
    data class CuratedMixCard(
        val tag: String,
        val title: String,
        val subtitle: String,
        val query: String,
        val colors: List<Color>
    )

    @Composable
    private fun GeminiAuroraHeader(
        isActive: Boolean = true,
        isPaused: Boolean = false,
        modifier: Modifier = Modifier
    ) {
        val isLight = MeloTheme.isLight
        if (!isActive) {
            // 0% GPU static fallback when covered by Expanded Player or screen is off
            Box(
                modifier = modifier
                    .fillMaxWidth()
                    .height(500.dp)
                    .background(
                        Brush.verticalGradient(
                            0.0f to if (isLight) Color(0xFF7B5CFF).copy(alpha = 0.28f) else Color(0xFF140D26),
                            0.65f to VoidBlack.copy(alpha = 0.90f),
                            1.0f to VoidBlack
                        )
                    )
            )
            return
        }

        // Continuous pause/resume phase clock: freezes in-place & resumes from exact frame (zero jump, zero teardown stutter)
        val auroraElapsedMs = remember { mutableStateOf(0f) }
        LaunchedEffect(isPaused) {
            if (isPaused) return@LaunchedEffect
            var lastNanos = 0L
            while (true) {
                androidx.compose.runtime.withFrameNanos { nowNanos ->
                    if (lastNanos != 0L) {
                        val deltaMs = ((nowNanos - lastNanos) / 1_000_000f).coerceIn(0f, 50f)
                        auroraElapsedMs.value += deltaMs
                    }
                    lastNanos = nowNanos
                }
            }
        }

        val t = auroraElapsedMs.value
        val colorCycle = (t / 15000f) % 1f
        val breathPrimary = 1.07f - 0.23f * kotlin.math.cos((t / 3600f) * Math.PI).toFloat()
        val breathSecondary = 1.04f + 0.22f * kotlin.math.cos((t / 4600f) * Math.PI).toFloat()
        val orbitPhase = ((t / 10000f) * 2.0 * Math.PI).toFloat()

        // HSV-locked interpolation so colors NEVER lose saturation during transitions
        fun sampleVividSpectrum(palette: List<Color>, phase: Float): Color {
            val scaled = (phase % 1f) * palette.size
            val idx = scaled.toInt() % palette.size
            val nextIdx = (idx + 1) % palette.size
            val frac = scaled - scaled.toInt()
            val blended = androidx.compose.ui.graphics.lerp(palette[idx], palette[nextIdx], frac)

            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(
                android.graphics.Color.argb(
                    255,
                    (blended.red * 255).toInt(),
                    (blended.green * 255).toInt(),
                    (blended.blue * 255).toInt()
                ),
                hsv
            )
            // Lock ultra-vivid saturation (0.96+) and punchy, prominent luminance (0.86..0.96)
            hsv[1] = hsv[1].coerceAtLeast(0.96f)
            hsv[2] = hsv[2].coerceIn(0.86f, 0.96f)
            return Color(android.graphics.Color.HSVToColor(hsv))
        }

        val crownPalette = remember {
            listOf(
                Color(0xFF0048FF), // Vivid Electric Cobalt
                Color(0xFF00D8F5), // Luminous Cyber Cyan
                Color(0xFF9D00FF), // Vivid Royal Violet
                Color(0xFFFF003C), // Punchy Crimson-Rose
                Color(0xFFFFAA00), // Rich Golden Amber
                Color(0xFF00D65B)  // Vivid Aurora Emerald
            )
        }
        val wingPalette = remember {
            listOf(
                Color(0xFF00C8FF), // Vivid Electric Aqua
                Color(0xFF7000FF), // Deep Hyper Indigo
                Color(0xFFFF0077), // Vivid Neon Magenta
                Color(0xFFFF6600), // Radiant Solar Orange
                Color(0xFF33E600), // Vivid Lime
                Color(0xFF1A5CFF)  // Brilliant Sapphire
            )
        }

        val colorA = sampleVividSpectrum(crownPalette, colorCycle)
        val colorB = sampleVividSpectrum(wingPalette, (colorCycle + 0.33f) % 1f)
        val colorC = sampleVividSpectrum(crownPalette, (colorCycle + 0.66f) % 1f)

        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(500.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
            ) {
                val w = size.width
                val h = size.height
                val orbBlend = if (isLight) BlendMode.SrcOver else BlendMode.Screen

                // Orb 1: Prominent Vivid Top-Left Crown
                val c1 = Offset(
                    x = w * (0.22f + 0.20f * sin(orbitPhase)),
                    y = h * (0.04f + 0.08f * cos(orbitPhase * 2f))
                )
                val r1 = w * 0.86f * breathPrimary

                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to colorA.copy(alpha = if (isLight) 0.78f else 0.92f),
                        0.40f to colorA.copy(alpha = if (isLight) 0.52f else 0.62f),
                        0.74f to colorB.copy(alpha = if (isLight) 0.26f else 0.24f),
                        1.0f to Color.Transparent,
                        center = c1,
                        radius = r1
                    ),
                    radius = r1,
                    center = c1,
                    blendMode = orbBlend
                )

                // Orb 2: Prominent Vivid Top-Right Wing
                val c2 = Offset(
                    x = w * (0.80f + 0.17f * cos(orbitPhase)),
                    y = h * (0.11f + 0.08f * sin(orbitPhase))
                )
                val r2 = w * 0.84f * breathSecondary

                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to colorB.copy(alpha = if (isLight) 0.72f else 0.88f),
                        0.42f to colorC.copy(alpha = if (isLight) 0.44f else 0.50f),
                        0.80f to Color.Transparent,
                        center = c2,
                        radius = r2
                    ),
                    radius = r2,
                    center = c2,
                    blendMode = orbBlend
                )

                // Orb 3: Vivid Center Atmospheric Core
                val c3 = Offset(
                    x = w * (0.50f - 0.15f * sin(orbitPhase)),
                    y = h * (0.18f - 0.06f * cos(orbitPhase))
                )
                val r3 = w * 0.68f * ((breathPrimary + breathSecondary) * 0.5f)
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to colorC.copy(alpha = if (isLight) 0.62f else 0.72f),
                        0.48f to colorA.copy(alpha = if (isLight) 0.30f else 0.32f),
                        1.0f to Color.Transparent,
                        center = c3,
                        radius = r3
                    ),
                    radius = r3,
                    center = c3,
                    blendMode = orbBlend
                )
            }

            // Smooth melt into VoidBlack at the bottom while keeping the top 100% unobstructed and vivid
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.46f to Color.Transparent,
                            0.78f to VoidBlack.copy(alpha = 0.82f),
                            1.0f to VoidBlack
                        )
                    )
            )
        }
    }

    @Composable
    private fun HomeScene(
        onPlay: (Song, List<Song>) -> Unit,
        onSongOptions: (Song) -> Unit,
        repo: JioSaavnRepository,
        scrollState: LazyListState,
        recentSongs: List<Song>,
        becauseArtist: String?,
        becauseList: List<Song>,
        isLoggedIn: Boolean,
        userName: String,
        isAuroraActive: Boolean = true,
        isAuroraPaused: Boolean = false,
        onAccountClick: () -> Unit,
        onLogoClick: (Offset) -> Unit = {},
        trackAccountIconBounds: Boolean = false,
        onAccountIconBoundsChanged: (Rect) -> Unit = {}
    ) {
        var isLoading by remember { mutableStateOf(!isHomeFeedLoaded) }
        val shimmerBrush = rememberShimmerBrush()

        val hour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }
        val greeting = when (hour) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            in 17..21 -> "Good evening"
            else -> "Late night"
        }

        val curatedMixes = remember {
            listOf(
                CuratedMixCard(
                    tag = "DAILY MIX 01",
                    title = "Desi Hip-Hop Cypher",
                    subtitle = "Seedhe Maut, KR\$NA, DIVINE, Raftaar",
                    query = "Seedhe Maut KRSNA Divine",
                    colors = listOf(Color(0xFF4285F4), Color(0xFF1A237E))
                ),
                CuratedMixCard(
                    tag = "DAILY MIX 02",
                    title = "Midnight Lo-Fi & Rain",
                    subtitle = "Slowed & Reverb, Aesthetic Beats",
                    query = "Hindi Lofi Slowed Reverb",
                    colors = listOf(Color(0xFF9B72CB), Color(0xFF311B92))
                ),
                CuratedMixCard(
                    tag = "DAILY MIX 03",
                    title = "Punjabi Turbo Drive",
                    subtitle = "Karan Aujla, Diljit, AP Dhillon, Shubh",
                    query = "Karan Aujla Diljit Shubh Hits",
                    colors = listOf(Color(0xFFD96570), Color(0xFF880E4F))
                ),
                CuratedMixCard(
                    tag = "DAILY MIX 04",
                    title = "Indie & Chai Acoustic",
                    subtitle = "Anuv Jain, Prateek Kuhad, The Local Train",
                    query = "Anuv Jain Prateek Kuhad Local Train",
                    colors = listOf(Color(0xFF00BFA5), Color(0xFF004D40))
                ),
                CuratedMixCard(
                    tag = "DAILY MIX 05",
                    title = "Golden 90s & 2000s",
                    subtitle = "KK, Sonu Nigam, Shaan, Kumar Sanu",
                    query = "KK Sonu Nigam 2000s Bollywood Hits",
                    colors = listOf(Color(0xFFFFB300), Color(0xFFE65100))
                )
            )
        }

        val activeQuery = cachedHomeFilter ?: "Top Trending Hindi Hits 2025"

        LaunchedEffect(activeQuery) {
            if (!isHomeFeedLoaded || cachedTopPicks.isEmpty()) {
                isLoading = true
            }
            kotlinx.coroutines.supervisorScope {
                // Phase 1: Load only visible top shelf first so skeleton never stalls or fights 24 HTTP calls
                val fetchedTop = runCatching { repo.searchSongsUnified(activeQuery) }.getOrDefault(emptyList())
                if (fetchedTop.isNotEmpty()) cachedTopPicks = fetchedTop
                isHomeFeedLoaded = true
                isLoading = false

                // Phase 2: Load remaining shelves in calm small batches to keep UI silky at 60/120fps
                val batch1 = listOf(
                    async { if (cachedDhhHits.isEmpty()) runCatching { repo.searchSongsUnified("Seedhe Maut Divine KRSNA Hits") }.getOrDefault(emptyList()) else emptyList() },
                    async { if (cachedPunjabiWave.isEmpty()) runCatching { repo.searchSongsUnified("Karan Aujla Diljit Dosanjh Shubh") }.getOrDefault(emptyList()) else emptyList() },
                    async { if (cachedJumpBackIn.isEmpty()) runCatching { repo.searchSongsUnified("Arijit Singh Atif Aslam KK") }.getOrDefault(emptyList()) else emptyList() }
                )
                batch1[0].await().takeIf { it.isNotEmpty() }?.let { cachedDhhHits = it }
                batch1[1].await().takeIf { it.isNotEmpty() }?.let { cachedPunjabiWave = it }
                batch1[2].await().takeIf { it.isNotEmpty() }?.let { cachedJumpBackIn = it }

                val batch2 = listOf(
                    async { if (cachedLofiSanctuary.isEmpty()) runCatching { repo.searchSongsUnified("Bollywood Lofi Chill Beats") }.getOrDefault(emptyList()) else emptyList() },
                    async { if (cachedIndieAcoustic.isEmpty()) runCatching { repo.searchSongsUnified("Anuv Jain Prateek Kuhad Indie") }.getOrDefault(emptyList()) else emptyList() },
                    async { if (cachedGlobalCharts.isEmpty()) runCatching { repo.searchSongsUnified("The Weeknd Post Malone Popular") }.getOrDefault(emptyList()) else emptyList() }
                )
                batch2[0].await().takeIf { it.isNotEmpty() }?.let { cachedLofiSanctuary = it }
                batch2[1].await().takeIf { it.isNotEmpty() }?.let { cachedIndieAcoustic = it }
                batch2[2].await().takeIf { it.isNotEmpty() }?.let { cachedGlobalCharts = it }

                val batch3 = listOf(
                    async { if (cachedRetroClassics.isEmpty()) runCatching { repo.searchSongsUnified("Kishore Kumar 90s Bollywood Classics") }.getOrDefault(emptyList()) else emptyList() },
                    async { if (cachedPhonkDrive.isEmpty()) runCatching { repo.searchSongsUnified("Nightcall Kavinsky Synthwave Phonk") }.getOrDefault(emptyList()) else emptyList() },
                    async { if (cachedWorkoutPump.isEmpty()) runCatching { repo.searchSongsUnified("Eminem David Guetta Gym Workout Hits") }.getOrDefault(emptyList()) else emptyList() }
                )
                batch3[0].await().takeIf { it.isNotEmpty() }?.let { cachedRetroClassics = it }
                batch3[1].await().takeIf { it.isNotEmpty() }?.let { cachedPhonkDrive = it }
                batch3[2].await().takeIf { it.isNotEmpty() }?.let { cachedWorkoutPump = it }

                val batch4 = listOf(
                    async { if (cachedSufiSoul.isEmpty()) runCatching { repo.searchSongsUnified("A R Rahman Coke Studio Sufi Hits") }.getOrDefault(emptyList()) else emptyList() },
                    async { if (cachedInstrumentalFocus.isEmpty()) runCatching { repo.searchSongsUnified("Ludovico Einaudi Hans Zimmer Instrumental") }.getOrDefault(emptyList()) else emptyList() }
                )
                batch4[0].await().takeIf { it.isNotEmpty() }?.let { cachedSufiSoul = it }
                batch4[1].await().takeIf { it.isNotEmpty() }?.let { cachedInstrumentalFocus = it }
            }
        }
        Box(Modifier.fillMaxSize().background(VoidBlack)) {
            Crossfade(
                targetState = MeloTheme.specialTheme,
                animationSpec = tween(750, easing = FastOutSlowInEasing),
                label = "home_sky_crossfade"
            ) { activeSpecial ->
                when (activeSpecial) {
                    MeloSpecialTheme.SAKURA -> SakuraAmbientHeader(isActive = isAuroraActive, isPaused = isAuroraPaused)
                    MeloSpecialTheme.SPIDEY -> SpideyAmbientHeader(isActive = isAuroraActive, isPaused = isAuroraPaused)
                    MeloSpecialTheme.NONE -> GeminiAuroraHeader(isActive = isAuroraActive, isPaused = isAuroraPaused)
                }
            }

            LazyColumn(
                state = scrollState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 16.dp,
                    bottom = 180.dp
                )
            ) {
                item {
                    Column(Modifier.padding(horizontal = 24.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val logoHaptics = androidx.compose.ui.platform.LocalHapticFeedback.current
                            var logoCenterOffset by remember { mutableStateOf(Offset.Zero) }
                            val logoScale by animateFloatAsState(
                                targetValue = if (MeloTheme.specialTheme != MeloSpecialTheme.NONE) 1.04f else 1f,
                                animationSpec = spring(dampingRatio = 0.55f, stiffness = 360f),
                                label = "logo_special_scale"
                            )
                            Icon(
                                painter = painterResource(
                                    id = when (MeloTheme.specialTheme) {
                                        MeloSpecialTheme.SAKURA -> com.melomusic.app.R.drawable.ic_melo_logo_sakura
                                        MeloSpecialTheme.SPIDEY -> com.melomusic.app.R.drawable.ic_melo_logo_spidey
                                        MeloSpecialTheme.NONE -> com.melomusic.app.R.drawable.ic_melo_logo
                                    }
                                ),
                                contentDescription = "Melo Logo — Tap to switch special theme",
                                tint = Color.Unspecified,
                                modifier = Modifier
                                    .size(73.dp)
                                    .scale(logoScale)
                                    .onGloballyPositioned { coords ->
                                        logoCenterOffset = coords.boundsInRoot().center
                                    }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        logoHaptics.performHapticFeedback(
                                            androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress
                                        )
                                        onLogoClick(logoCenterOffset)
                                    }
                            )
                            IconButton(
                                onClick = onAccountClick,
                                modifier = Modifier
                                    .size(44.dp)
                                    .then(
                                        if (trackAccountIconBounds) {
                                            Modifier.onGloballyPositioned { coords ->
                                                onAccountIconBoundsChanged(coords.boundsInRoot())
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .then(
                                        if (MeloTheme.isLight) Modifier.shadow(
                                            elevation = 8.dp,
                                            shape = CircleShape,
                                            ambientColor = Color.Black.copy(alpha = 0.12f),
                                            spotColor = Color.Black.copy(alpha = 0.12f)
                                        ) else Modifier
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            MeloTheme.isSpidey -> Color.Transparent
                                            MeloTheme.isLight -> Color(0xE6FFFFFF)
                                            else -> Color.White.copy(alpha = 0.12f)
                                        }
                                    )
                            ) {
                                if (MeloTheme.isSpidey) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val w = size.width
                                        val h = size.height
                                        val strokePx = 2.1.dp.toPx()
                                        val leftX = w * 0.24f
                                        val rightX = w * 0.76f
                                        val lineColor = Color(0xFFB0B8C8).copy(alpha = 0.72f)

                                        drawLine(
                                            color = lineColor,
                                            start = Offset(leftX, h * 0.34f),
                                            end = Offset(rightX, h * 0.34f),
                                            strokeWidth = strokePx,
                                            cap = StrokeCap.Round
                                        )
                                        drawLine(
                                            color = lineColor,
                                            start = Offset(leftX, h * 0.50f),
                                            end = Offset(rightX, h * 0.50f),
                                            strokeWidth = strokePx,
                                            cap = StrokeCap.Round
                                        )
                                        drawLine(
                                            color = lineColor,
                                            start = Offset(leftX, h * 0.66f),
                                            end = Offset(rightX, h * 0.66f),
                                            strokeWidth = strokePx,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                } else {
                                    Icon(
                                        Icons.Rounded.Settings,
                                        contentDescription = "Settings",
                                        tint = when {
                                            MeloTheme.isSakura -> Color(0xFFE03E78)
                                            MeloTheme.isLight -> Color(0xFF4B5563)
                                            else -> Color(0xFFE5E7EB)
                                        },
                                        modifier = Modifier.size(25.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(20.dp))
                        if (isLoggedIn && userName.isNotBlank()) {
                            val firstName =
                                userName.trim().split("\\s+".toRegex()).firstOrNull().orEmpty()
                            Text(
                                "$greeting,",
                                fontSize = 24.sp,
                                color = TextMuted,
                                fontFamily = FontFamily.Serif,
                                fontStyle = FontStyle.Italic
                            )
                            Text(
                                "$firstName.",
                                fontSize = 38.sp,
                                color = TextPure,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                "$greeting.",
                                fontSize = 36.sp,
                                color = TextPure,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }


                item {
                    AnimatedContent(
                        targetState = isLoading,
                        transitionSpec = { fadeIn(tween(400)) togetherWith fadeOut(tween(200)) },
                        label = "home_content"
                    ) { loading ->
                        if (loading) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                                repeat(3) {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            Modifier.weight(1f).height(56.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(shimmerBrush)
                                        )
                                        Box(
                                            Modifier.weight(1f).height(56.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(shimmerBrush)
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                }
                                Spacer(Modifier.height(24.dp))
                                Box(
                                    Modifier.width(150.dp).height(22.dp)
                                        .clip(RoundedCornerShape(6.dp)).background(shimmerBrush)
                                )
                                Spacer(Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    repeat(3) {
                                        Box(
                                            Modifier.size(135.dp).clip(RoundedCornerShape(18.dp))
                                                .background(shimmerBrush)
                                        )
                                    }
                                }
                            }
                        } else {
                            Column(Modifier.fillMaxWidth()) {
                                val quickGridSongs =
                                    remember(recentSongs.size, cachedTopPicks, cachedDhhHits) {
                                        (recentSongs + cachedTopPicks + cachedDhhHits).distinctBy { it.id }
                                            .take(6)
                                    }
                                if (quickGridSongs.size >= 4) {
                                    Column(
                                        Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        quickGridSongs.chunked(2).forEach { pair ->
                                            Row(
                                                Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                pair.forEach { qSong ->
                                                    Row(
                                                        Modifier
                                                            .weight(1f)
                                                            .height(56.dp)
                                                            .then(
                                                                if (MeloTheme.isLight) Modifier.shadow(
                                                                    elevation = 6.dp,
                                                                    shape = RoundedCornerShape(12.dp),
                                                                    ambientColor = Color.Black.copy(alpha = 0.08f),
                                                                    spotColor = Color.Black.copy(alpha = 0.08f)
                                                                ) else Modifier
                                                            )
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .background(
                                                                when {
                                                                    MeloTheme.isSpidey -> Color(0xE610182E)
                                                                    MeloTheme.isSakura -> Color(0xEBFFF8FB)
                                                                    MeloTheme.isLight -> Color(0xE6FFFFFF)
                                                                    else -> Color(0x24FFFFFF)
                                                                }
                                                            )
                                                            .combinedClickable(
                                                                onClick = {
                                                                    onPlay(
                                                                        qSong,
                                                                        quickGridSongs
                                                                    )
                                                                },
                                                                onLongClick = { onSongOptions(qSong) }
                                                            ),
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        AsyncImage(
                                                            model = qSong.thumbnailUrl,
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.size(56.dp).clip(
                                                                RoundedCornerShape(
                                                                    topStart = 12.dp,
                                                                    bottomStart = 12.dp
                                                                )
                                                            )
                                                        )
                                                        Spacer(Modifier.width(10.dp))
                                                        Column(
                                                            Modifier.weight(1f).padding(end = 8.dp)
                                                        ) {
                                                            Text(
                                                                qSong.title,
                                                                fontSize = 12.5.sp,
                                                                color = TextPure,
                                                                fontWeight = FontWeight.Bold,
                                                                maxLines = 1
                                                            )
                                                            Text(
                                                                qSong.artist,
                                                                fontSize = 10.5.sp,
                                                                color = TextMuted,
                                                                maxLines = 1
                                                            )
                                                        }
                                                    }
                                                }
                                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(32.dp))
                                }

                                if (cachedTopPicks.isNotEmpty()) {
                                    Text(
                                        text = if (cachedHomeFilter != null) "Mood Spotlight" else "Trending Now",
                                        fontSize = 20.sp,
                                        color = TextPure,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 24.dp)
                                    )
                                    Spacer(Modifier.height(18.dp))
                                    TrendingHits3DCarousel(
                                        songs = cachedTopPicks,
                                        onPlay = { selectedSong ->
                                            onPlay(
                                                selectedSong,
                                                cachedTopPicks
                                            )
                                        },
                                        onLongPress = { selectedSong -> onSongOptions(selectedSong) }
                                    )
                                    Spacer(Modifier.height(32.dp))
                                }

                                Text(
                                    text = "Made For You Mixes",
                                    fontSize = 20.sp,
                                    color = TextPure,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                                Spacer(Modifier.height(16.dp))
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 24.dp),
                                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                                ) {
                                    itemsIndexed(curatedMixes) { mixIdx, mix ->
                                        val isSakura = MeloTheme.isSakura
                                        val isSpidey = MeloTheme.isSpidey
                                        val sakuraMixGradients = remember {
                                            listOf(
                                                listOf(Color(0xFFFF9AB8), Color(0xFFD95B92)),
                                                listOf(Color(0xFFD2A4F5), Color(0xFF9C66CE)),
                                                listOf(Color(0xFFFF8DAA), Color(0xFFE0487B)),
                                                listOf(Color(0xFF8CD5C6), Color(0xFF4CA598)),
                                                listOf(Color(0xFFFFC1A1), Color(0xFFEC7B8E))
                                            )
                                        }
                                        val spideyMixGradients = remember {
                                            listOf(
                                                listOf(Color(0xFFB71C22), Color(0xFF141B38)),
                                                listOf(Color(0xFF1B3A8A), Color(0xFF0A1024)),
                                                listOf(Color(0xFFD32F2F), Color(0xFF280B18)),
                                                listOf(Color(0xFF16244F), Color(0xFF0B0E1D)),
                                                listOf(Color(0xFF8E1B3A), Color(0xFF10193B))
                                            )
                                        }
                                        val cardColors = when {
                                            isSakura -> sakuraMixGradients[mixIdx % sakuraMixGradients.size]
                                            isSpidey -> spideyMixGradients[mixIdx % spideyMixGradients.size]
                                            else -> mix.colors
                                        }
                                        Box(
                                            modifier = Modifier
                                                .width(165.dp)
                                                .height(195.dp)
                                                .then(
                                                    if (isSakura || isSpidey) Modifier.shadow(
                                                        elevation = 10.dp,
                                                        shape = RoundedCornerShape(22.dp),
                                                        ambientColor = cardColors.first().copy(alpha = 0.42f),
                                                        spotColor = cardColors.first().copy(alpha = 0.44f)
                                                    ) else Modifier
                                                )
                                                .clip(RoundedCornerShape(22.dp))
                                                .background(Brush.linearGradient(cardColors))
                                                .clickable {
                                                    launchMoodOrMixRadio(mix.query, mix.title)
                                                }
                                        ) {
                                            if (isSpidey) {
                                                Canvas(Modifier.fillMaxSize()) {
                                                    when (mixIdx % 3) {
                                                        0 -> drawBenDayHalftone(
                                                            origin = Offset(size.width * 0.92f, size.height * 0.12f),
                                                            maxRadius = size.width * 0.92f,
                                                            color = Color.White,
                                                            alpha = 0.16f,
                                                            spacing = 12.dp.toPx(),
                                                            maxDotRadius = 3.2.dp.toPx()
                                                        )
                                                        1 -> drawSpiderEmblem(
                                                            center = Offset(size.width * 0.78f, size.height * 0.30f),
                                                            scale = 1.65f,
                                                            color = Color.White,
                                                            alpha = 0.14f,
                                                            strokeWidth = 2.6f
                                                        )
                                                        else -> drawCornerSpiderWeb(
                                                            anchor = Offset(size.width + 4f, -4f),
                                                            maxRadius = size.width * 0.72f,
                                                            startAngleDeg = 92f,
                                                            endAngleDeg = 182f,
                                                            spokes = 7,
                                                            rings = 5,
                                                            color = Color(0xFFDCE7FF),
                                                            alpha = 0.16f,
                                                            strokePx = 1.dp.toPx()
                                                        )
                                                    }
                                                }
                                            }
                                            Column(
                                                Modifier.fillMaxSize().padding(16.dp),
                                                verticalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(
                                                    Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        Modifier
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(Color.Black.copy(alpha = 0.30f))
                                                            .padding(
                                                                horizontal = 7.dp,
                                                                vertical = 3.dp
                                                            )
                                                    ) {
                                                        Text(
                                                            mix.tag,
                                                            fontSize = 9.sp,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Black,
                                                            letterSpacing = 1.sp
                                                        )
                                                    }
                                                    Icon(
                                                        Icons.Rounded.PlayCircleFilled,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(26.dp)
                                                    )
                                                }
                                                Column {
                                                    Text(
                                                        mix.title,
                                                        fontSize = 18.sp,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Black,
                                                        lineHeight = 22.sp
                                                    )
                                                    Spacer(Modifier.height(6.dp))
                                                    Text(
                                                        mix.subtitle,
                                                        fontSize = 11.sp,
                                                        color = Color.White.copy(alpha = 0.80f),
                                                        maxLines = 2,
                                                        lineHeight = 14.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(34.dp))

                                if (becauseList.isNotEmpty()) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 20.dp)
                                            .clip(RoundedCornerShape(26.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    when {
                                                        MeloTheme.isSpidey -> listOf(
                                                            Color(0xFFE62429).copy(alpha = 0.34f),
                                                            Color(0xFF1A2B5E).copy(alpha = 0.28f),
                                                            VoidBlack
                                                        )
                                                        MeloTheme.isSakura -> listOf(
                                                            Color(0xFFFFB2CE).copy(alpha = 0.50f),
                                                            Color(0xFFFFD8E6).copy(alpha = 0.28f),
                                                            VoidBlack
                                                        )
                                                        else -> listOf(
                                                            Color(0xFFD4AF37).copy(alpha = 0.35f),
                                                            Color(0xFF8C6D23).copy(alpha = 0.15f),
                                                            VoidBlack
                                                        )
                                                    }
                                                )
                                            )
                                            .padding(vertical = 22.dp)
                                    ) {
                                        Column {
                                            Row(
                                                Modifier.fillMaxWidth().padding(horizontal = 22.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column {
                                                    Text(
                                                        "BECAUSE YOU LISTENED TO",
                                                        fontSize = 10.sp,
                                                        letterSpacing = 2.sp,
                                                        color = when {
                                                            MeloTheme.isSpidey -> Color(0xFFFF4D58)
                                                            MeloTheme.isSakura -> Color(0xFFC22D68)
                                                            MeloTheme.isLight -> Color(0xFF9C7200)
                                                            else -> Color(0xFFFFD700)
                                                        },
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = becauseArtist ?: "Favorite Artist",
                                                        fontSize = 22.sp,
                                                        color = TextPure,
                                                        fontWeight = FontWeight.Bold,
                                                        fontFamily = FontFamily.Serif,
                                                        modifier = Modifier.combinedClickable(
                                                            onClick = {},
                                                            onLongClick = {
                                                                becauseArtist?.let {
                                                                    startArtistRadio(
                                                                        it
                                                                    )
                                                                }
                                                            }
                                                        )
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(16.dp))
                                            LazyRow(
                                                contentPadding = PaddingValues(horizontal = 22.dp),
                                                horizontalArrangement = Arrangement.spacedBy(16.dp)
                                            ) {
                                                items(
                                                    becauseList.take(8),
                                                    key = { it.id }) { song ->
                                                    Column(
                                                        Modifier
                                                            .width(120.dp)
                                                            .combinedClickable(
                                                                onClick = {
                                                                    onPlay(
                                                                        song,
                                                                        becauseList
                                                                    )
                                                                },
                                                                onLongClick = { onSongOptions(song) }
                                                            )
                                                    ) {
                                                        AsyncImage(
                                                            model = song.thumbnailUrl,
                                                            contentDescription = null,
                                                            contentScale = ContentScale.Crop,
                                                            modifier = Modifier.size(120.dp)
                                                                .clip(RoundedCornerShape(18.dp))
                                                        )
                                                        Spacer(Modifier.height(8.dp))
                                                        Text(
                                                            song.title,
                                                            fontSize = 13.sp,
                                                            color = TextPure,
                                                            fontWeight = FontWeight.Medium,
                                                            maxLines = 1
                                                        )
                                                        Text(
                                                            song.artist,
                                                            fontSize = 11.sp,
                                                            color = TextSubtle,
                                                            maxLines = 1
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(34.dp))
                                }

                                if (cachedDhhHits.isNotEmpty()) {
                                    HomeSongShelf(
                                        title = "Desi Hip-Hop & Rap",
                                        subtitle = "",
                                        songs = cachedDhhHits,
                                        onPlay = { s -> onPlay(s, cachedDhhHits) },
                                        onLongPress = { s -> onSongOptions(s) }
                                    )
                                    Spacer(Modifier.height(32.dp))
                                }

                                if (cachedPunjabiWave.isNotEmpty()) {
                                    HomeSongShelf(
                                        title = "Punjabi Chartbusters",
                                        subtitle = "",
                                        songs = cachedPunjabiWave,
                                        onPlay = { s -> onPlay(s, cachedPunjabiWave) },
                                        onLongPress = { s -> onSongOptions(s) }
                                    )
                                    Spacer(Modifier.height(32.dp))
                                }

                                if (cachedJumpBackIn.isNotEmpty()) {
                                    Text(
                                        "Favorite Artists (Hold for Radio)",
                                        fontSize = 20.sp,
                                        color = TextPure,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 24.dp)
                                    )
                                    Spacer(Modifier.height(16.dp))
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = 24.dp),
                                        horizontalArrangement = Arrangement.spacedBy(18.dp)
                                    ) {
                                        items(cachedJumpBackIn.take(8), key = { it.id }) { song ->
                                            Column(
                                                Modifier
                                                    .width(105.dp)
                                                    .combinedClickable(
                                                        onClick = {
                                                            onPlay(
                                                                song,
                                                                cachedJumpBackIn
                                                            )
                                                        },
                                                        onLongClick = { startArtistRadio(song.artist) }
                                                    ),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                            ) {
                                                AsyncImage(
                                                    model = song.thumbnailUrl,
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.size(105.dp)
                                                        .clip(CircleShape)
                                                )
                                                Spacer(Modifier.height(10.dp))
                                                Text(
                                                    song.artist,
                                                    fontSize = 12.sp,
                                                    color = TextPure,
                                                    maxLines = 1,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(34.dp))
                                }

                                if (cachedLofiSanctuary.isNotEmpty()) {
                                    HomeSongShelf(
                                        title = "Late Night Lo-Fi & Chill",
                                        subtitle = "",
                                        songs = cachedLofiSanctuary,
                                        onPlay = { s -> onPlay(s, cachedLofiSanctuary) },
                                        onLongPress = { s -> onSongOptions(s) }
                                    )
                                    Spacer(Modifier.height(32.dp))
                                }

                                if (cachedIndieAcoustic.isNotEmpty()) {
                                    HomeSongShelf(
                                        title = "Indie & Acoustic Sanctuary",
                                        subtitle = "Warm guitars & heartfelt storytelling",
                                        songs = cachedIndieAcoustic,
                                        onPlay = { s -> onPlay(s, cachedIndieAcoustic) },
                                        onLongPress = { s -> onSongOptions(s) }
                                    )
                                    Spacer(Modifier.height(32.dp))
                                }

                                if (cachedGlobalCharts.isNotEmpty()) {
                                    HomeSongShelf(
                                        title = "Global Viral Hits",
                                        subtitle = "",
                                        songs = cachedGlobalCharts,
                                        onPlay = { s -> onPlay(s, cachedGlobalCharts) },
                                        onLongPress = { s -> onSongOptions(s) }
                                    )
                                    Spacer(Modifier.height(32.dp))
                                }

                                if (cachedRetroClassics.isNotEmpty()) {
                                    HomeSongShelf(
                                        title = "Retro Golden Classics",
                                        subtitle = "Timeless 70s, 80s & 90s melodies",
                                        songs = cachedRetroClassics,
                                        onPlay = { s -> onPlay(s, cachedRetroClassics) },
                                        onLongPress = { s -> onSongOptions(s) }
                                    )
                                    Spacer(Modifier.height(32.dp))
                                }

                                if (cachedPhonkDrive.isNotEmpty()) {
                                    HomeSongShelf(
                                        title = "Late Night Drive & Phonk",
                                        subtitle = "Dark synth, bass & midnight cruise",
                                        songs = cachedPhonkDrive,
                                        onPlay = { s -> onPlay(s, cachedPhonkDrive) },
                                        onLongPress = { s -> onSongOptions(s) }
                                    )
                                    Spacer(Modifier.height(32.dp))
                                }

                                if (cachedWorkoutPump.isNotEmpty()) {
                                    HomeSongShelf(
                                        title = "Gym & Workout Energy",
                                        subtitle = "High-BPM beats to push harder",
                                        songs = cachedWorkoutPump,
                                        onPlay = { s -> onPlay(s, cachedWorkoutPump) },
                                        onLongPress = { s -> onSongOptions(s) }
                                    )
                                    Spacer(Modifier.height(32.dp))
                                }

                                if (cachedSufiSoul.isNotEmpty()) {
                                    HomeSongShelf(
                                        title = "Sufi & Soulful Evenings",
                                        subtitle = "Coke Studio, Qawwali & unplugged soul",
                                        songs = cachedSufiSoul,
                                        onPlay = { s -> onPlay(s, cachedSufiSoul) },
                                        onLongPress = { s -> onSongOptions(s) }
                                    )
                                    Spacer(Modifier.height(32.dp))
                                }

                                if (cachedInstrumentalFocus.isNotEmpty()) {
                                    HomeSongShelf(
                                        title = "Deep Focus & Instrumentals",
                                        subtitle = "Ambient piano, study & flow state",
                                        songs = cachedInstrumentalFocus,
                                        onPlay = { s -> onPlay(s, cachedInstrumentalFocus) },
                                        onLongPress = { s -> onSongOptions(s) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun HomeSongShelf(
        title: String,
        subtitle: String,
        songs: List<Song>,
        onPlay: (Song) -> Unit,
        onLongPress: (Song) -> Unit
    ) {
        Column(Modifier.fillMaxWidth()) {
            Text(
                text = title,
                fontSize = 20.sp,
                color = TextPure,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            if (subtitle.isNotBlank()) {
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(songs.take(10), key = { it.id }) { song ->
                    Column(
                        Modifier
                            .width(135.dp)
                            .combinedClickable(
                                onClick = { onPlay(song) },
                                onLongClick = { onLongPress(song) }
                            )
                    ) {
                        Box(Modifier.size(135.dp).clip(RoundedCornerShape(18.dp))) {
                            AsyncImage(
                                model = song.thumbnailUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            song.title,
                            fontSize = 14.sp,
                            color = TextPure,
                            maxLines = 1,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = song.artist,
                            fontSize = 12.sp,
                            color = TextSubtle,
                            maxLines = 1,
                            modifier = Modifier.combinedClickable(
                                onClick = { onPlay(song) },
                                onLongClick = { startArtistRadio(song.artist) }
                            )
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun TrendingHits3DCarousel(
        songs: List<Song>,
        onPlay: (Song) -> Unit,
        onLongPress: (Song) -> Unit
    ) {
        if (songs.isEmpty()) return

        val virtualPageCount = 10000
        val initialCenterPage = (virtualPageCount / 2) - ((virtualPageCount / 2) % songs.size)
        val pagerState = rememberPagerState(
            initialPage = initialCenterPage,
            pageCount = { virtualPageCount }
        )

        LaunchedEffect(pagerState, songs.size) {
            if (songs.size <= 1) return@LaunchedEffect
            while (true) {
                delay(3200)
                while (pagerState.isScrollInProgress) {
                    delay(1000)
                }
                try {
                    pagerState.animateScrollToPage(
                        page = pagerState.currentPage + 1,
                        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing)
                    )
                } catch (_: Exception) {
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(horizontal = 115.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth().height(205.dp)
        ) { page ->
            val actualIndex = (page % songs.size + songs.size) % songs.size
            val song = songs[actualIndex]

            val pageOffset =
                ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
            val scale = lerp(0.82f, 1.0f, (1f - pageOffset.coerceIn(0f, 1f)))
            val alpha = lerp(0.40f, 1.0f, (1f - pageOffset.coerceIn(0f, 1f)))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
                    .combinedClickable(
                        onClick = { onPlay(song) },
                        onLongClick = { onLongPress(song) }
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(145.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(DeepSurface)
                ) {
                    AsyncImage(
                        model = song.thumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = song.title,
                    fontSize = 14.sp,
                    color = TextPure,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(140.dp)
                )
                Text(
                    text = song.artist,
                    fontSize = 11.sp,
                    color = TextMuted,
                    maxLines = 1,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.width(140.dp)
                )
            }
        }
    }

    // ==========================================
    // SCENE 02: REDESIGNED EXPLORE & SEARCH
    // ==========================================
    private data class ExploreCategoryItem(
        val tag: String,
        val title: String,
        val subtitle: String,
        val queries: List<String>,
        val colors: List<Color>,
        val icon: ImageVector,
        val patternType: Int,
        val excludeDevotional: Boolean = true
    )

    @Composable
    private fun ExploreScene(
        onPlaySongTap: (Song) -> Unit,
        onSongOptions: (Song) -> Unit,
        repo: JioSaavnRepository
    ) {
        val focusManager = LocalFocusManager.current
        val searchFocusRequester = remember { FocusRequester() }

        var query by remember { mutableStateOf("") }
        var results by remember { mutableStateOf<List<Song>>(emptyList()) }
        var isSearching by remember { mutableStateOf(false) }
        var trendingSongs by remember { mutableStateOf<List<Song>>(emptyList()) }
        var isTrendingLoading by remember { mutableStateOf(true) }
        var isFocused by remember { mutableStateOf(false) }

        val recentSearches = remember {
            val saved = prefs.getString("recent_search_queries", "") ?: ""
            mutableStateListOf<String>().apply {
                addAll(saved.split("||").filter { it.isNotBlank() }.take(8))
            }
        }

        val categories = remember {
            listOf(
                ExploreCategoryItem(
                    tag = "CYPHER",
                    title = "Desi Hip-Hop",
                    subtitle = "Seedhe Maut, KR\$NA, DIVINE",
                    queries = listOf("Seedhe Maut", "KRSNA Rap", "DIVINE Hip Hop"),
                    colors = listOf(Color(0xFF1E3C72), Color(0xFF0A1428)),
                    icon = Icons.Rounded.GraphicEq,
                    patternType = 1
                ),
                ExploreCategoryItem(
                    tag = "TURBO",
                    title = "Punjabi Wave",
                    subtitle = "Karan Aujla, Diljit, Shubh",
                    queries = listOf("Karan Aujla", "Diljit Dosanjh", "Shubh"),
                    colors = listOf(Color(0xFF880E4F), Color(0xFF260517)),
                    icon = Icons.Rounded.Bolt,
                    patternType = 2
                ),
                ExploreCategoryItem(
                    tag = "AESTHETIC",
                    title = "Midnight Lo-Fi",
                    subtitle = "Slowed, reverb & rain",
                    queries = listOf("Arijit Singh Lofi", "Hindi Lofi", "Bollywood Lofi"),
                    colors = listOf(Color(0xFF4A148C), Color(0xFF140726)),
                    icon = Icons.Rounded.NightlightRound,
                    patternType = 3
                ),
                ExploreCategoryItem(
                    tag = "HEARTBEAT",
                    title = "Bollywood Romance",
                    subtitle = "Arijit Singh, Atif, Pritam",
                    queries = listOf("Arijit Singh Love", "Atif Aslam Romantic", "Pritam Love"),
                    colors = listOf(Color(0xFFB71C1C), Color(0xFF2B0707)),
                    icon = Icons.Rounded.Favorite,
                    patternType = 1
                ),
                ExploreCategoryItem(
                    tag = "UNPLUGGED",
                    title = "Indie & Acoustic",
                    subtitle = "Anuv Jain, Prateek Kuhad",
                    queries = listOf("Anuv Jain", "Prateek Kuhad", "When Chai Met Toast"),
                    colors = listOf(Color(0xFF00695C), Color(0xFF041F1B)),
                    icon = Icons.Rounded.Spa,
                    patternType = 2
                ),
                ExploreCategoryItem(
                    tag = "ADRENALINE",
                    title = "Gym & Phonk",
                    subtitle = "Hard bass & rage energy",
                    queries = listOf("Kordhell Phonk", "DVRST Phonk", "Sidhu Moose Wala"),
                    colors = listOf(Color(0xFFE65100), Color(0xFF290F02)),
                    icon = Icons.Rounded.FitnessCenter,
                    patternType = 3
                ),
                ExploreCategoryItem(
                    tag = "TIMELESS",
                    title = "90s & 2000s Gold",
                    subtitle = "KK, Sonu Nigam, Shaan",
                    queries = listOf("KK Bollywood Hits", "Sonu Nigam 90s", "Udit Narayan Hits"),
                    colors = listOf(Color(0xFF827717), Color(0xFF211E05)),
                    icon = Icons.Rounded.Album,
                    patternType = 1
                ),
                ExploreCategoryItem(
                    tag = "BILLBOARD",
                    title = "Global Pop & R&B",
                    subtitle = "The Weeknd, Drake, Dua Lipa",
                    queries = listOf("The Weeknd", "Dua Lipa", "Drake Hits"),
                    colors = listOf(Color(0xFF0D47A1), Color(0xFF051530)),
                    icon = Icons.Rounded.Public,
                    patternType = 2
                ),
                ExploreCategoryItem(
                    tag = "DEVOTION",
                    title = "Sufi & Soul",
                    subtitle = "Nusrat, Rahat, Coke Studio",
                    queries = listOf("Nusrat Fateh Ali Khan", "Rahat Fateh Ali Khan", "Coke Studio"),
                    colors = listOf(Color(0xFF3E2723), Color(0xFF140C0A)),
                    icon = Icons.Rounded.AutoAwesome,
                    patternType = 3,
                    excludeDevotional = false
                ),
                ExploreCategoryItem(
                    tag = "AFTERHOURS",
                    title = "Sad & Melancholy",
                    subtitle = "Deep late emotional echoes",
                    queries = listOf("Arijit Singh Sad", "B Praak Sad", "Darshan Raval Sad"),
                    colors = listOf(Color(0xFF263238), Color(0xFF0B0F12)),
                    icon = Icons.Rounded.WaterDrop,
                    patternType = 1
                ),
                ExploreCategoryItem(
                    tag = "EUPHORIA",
                    title = "Club & Party",
                    subtitle = "High-energy dance floor",
                    queries = listOf("Badshah Party", "Yo Yo Honey Singh", "Neha Kakkar Dance"),
                    colors = listOf(Color(0xFF6A1B9A), Color(0xFF1B0629)),
                    icon = Icons.Rounded.Celebration,
                    patternType = 2
                ),
                ExploreCategoryItem(
                    tag = "DEEP WORK",
                    title = "Instrumental Focus",
                    subtitle = "Ambient piano & study flow",
                    queries = listOf("Yiruma Piano", "Ludovico Einaudi", "A.R. Rahman Instrumental"),
                    colors = listOf(Color(0xFF006064), Color(0xFF031B1C)),
                    icon = Icons.Rounded.LensBlur,
                    patternType = 3
                )
            )
        }

        fun saveSearchQuery(q: String) {
            val clean = q.trim()
            if (clean.length < 2) return
            recentSearches.remove(clean)
            recentSearches.add(0, clean)
            if (recentSearches.size > 8) recentSearches.removeAt(recentSearches.lastIndex)
            prefs.edit().putString("recent_search_queries", recentSearches.joinToString("||"))
                .apply()
        }

        BackHandler(enabled = query.isNotEmpty() || isFocused) {
            if (query.isNotEmpty()) {
                query = ""
                results = emptyList()
                isSearching = false
            }
            focusManager.clearFocus()
        }

        var realmRefreshNonce by remember { mutableIntStateOf(0) }
        var currentSearchPage by remember { mutableIntStateOf(1) }
        var isLoadingMore by remember { mutableStateOf(false) }
        var canLoadMore by remember { mutableStateOf(true) }
        val exploreScope = rememberCoroutineScope()

        LaunchedEffect(query, realmRefreshNonce) {
            val trimmed = query.trim()
            if (trimmed.length < 2) {
                results = emptyList()
                isSearching = false
                currentSearchPage = 1
                canLoadMore = false
                return@LaunchedEffect
            }
            isSearching = true
            currentSearchPage = 1
            delay(160)
            val matchedRealm = categories.firstOrNull { it.title.equals(trimmed, ignoreCase = true) }
            val fetched = if (matchedRealm != null) {
                repo.searchRealmSongs(matchedRealm.queries, matchedRealm.excludeDevotional)
            } else {
                repo.searchSongsUnified(trimmed, page = 1)
            }
            results = fetched
            canLoadMore = matchedRealm == null && fetched.size >= 15
            isSearching = false
        }

        val shimmerBrush = rememberShimmerBrush()

        LaunchedEffect(Unit) {
            isTrendingLoading = true
            trendingSongs = repo.searchSongsUnified("Top Global & Hindi Hits")
            isTrendingLoading = false
        }

        Box(Modifier.fillMaxSize().background(VoidBlack)) {
            // Smooth ambient top glow that blends seamlessly into pure black
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(460.dp)
                    .background(
                        Brush.verticalGradient(
                            0.0f to when {
                                MeloTheme.isSpidey -> Color(0xFF3A0816)
                                MeloTheme.isSakura -> Color(0xFFFFA6C9).copy(alpha = 0.62f)
                                MeloTheme.isLight -> Color(0xFF7B5CFF).copy(alpha = 0.52f)
                                else -> Color(0xFF282042)
                            },
                            0.28f to when {
                                MeloTheme.isSpidey -> Color(0xFF141838)
                                MeloTheme.isSakura -> Color(0xFFF3B8E8).copy(alpha = 0.42f)
                                MeloTheme.isLight -> Color(0xFF7B5CFF).copy(alpha = 0.32f)
                                else -> Color(0xFF1A162D)
                            },
                            0.58f to when {
                                MeloTheme.isSpidey -> Color(0xFF0A1024)
                                MeloTheme.isSakura -> Color(0xFFFFD6E6).copy(alpha = 0.24f)
                                MeloTheme.isLight -> Color(0xFF4FC3F7).copy(alpha = 0.20f)
                                else -> Color(0xFF0E0C18)
                            },
                            0.84f to when {
                                MeloTheme.isSpidey -> Color(0xFF070A16)
                                MeloTheme.isSakura -> Color(0xFFFFEBF2).copy(alpha = 0.10f)
                                MeloTheme.isLight -> Color(0xFF4FC3F7).copy(alpha = 0.07f)
                                else -> Color(0xFF050508)
                            },
                            1.0f to VoidBlack
                        )
                    )
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(460.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                when {
                                    MeloTheme.isSpidey -> Color(0x5AE62429)
                                    MeloTheme.isSakura -> Color(0x80FF78B0)
                                    MeloTheme.isLight -> Color(0x757B5CFF)
                                    else -> Color(0x2F7B5CFF)
                                },
                                when {
                                    MeloTheme.isSpidey -> Color(0x382E7CFF)
                                    MeloTheme.isSakura -> Color(0x55E2A6F7)
                                    MeloTheme.isLight -> Color(0x4D4FC3F7)
                                    else -> Color(0x164FC3F7)
                                },
                                Color.Transparent
                            ),
                            center = Offset(500f, 0f),
                            radius = 580f
                        )
                    )
            )
            if (MeloTheme.isSpidey) {
                Canvas(Modifier.fillMaxWidth().height(300.dp)) {
                    drawBenDayHalftone(
                        origin = Offset(0f, 0f),
                        maxRadius = size.width * 0.58f,
                        color = Color(0xFFFF4D58),
                        alpha = 0.18f,
                        spacing = 14.dp.toPx(),
                        maxDotRadius = 3.5.dp.toPx()
                    )
                    drawBenDayHalftone(
                        origin = Offset(size.width, 0f),
                        maxRadius = size.width * 0.58f,
                        color = Color(0xFF2E7CFF),
                        alpha = 0.18f,
                        spacing = 14.dp.toPx(),
                        maxDotRadius = 3.5.dp.toPx()
                    )
                    drawNycSkyline(
                        baseY = size.height * 0.96f,
                        color = Color(0xFF060914),
                        alpha = 0.65f
                    )
                }
            }
            // Final black veil guarantees zero hard edge at any screen size or DPI
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(460.dp)
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.55f to Color.Transparent,
                            0.82f to VoidBlack.copy(alpha = 0.72f),
                            1.0f to VoidBlack
                        )
                    )
            )

            Column(
                Modifier
                    .fillMaxSize()
                    .padding(
                        top = WindowInsets.statusBars.asPaddingValues()
                            .calculateTopPadding() + 14.dp
                    )
            ) {
                // Header Title (Collapses smoothly when actively typing a query)
                AnimatedVisibility(
                    visible = query.isEmpty(),
                    enter = expandVertically(tween(240)) + fadeIn(tween(220)),
                    exit = shrinkVertically(tween(200)) + fadeOut(tween(150))
                ) {
                    Column(Modifier.padding(horizontal = 22.dp)) {
                        Text(
                            text = "Explore",
                            fontSize = 34.sp,
                            color = TextPure,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(14.dp))
                    }
                }

                // Clean, Zero-Glow Architectural Search Bar with Instant Cursor Support
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MeloTheme.colors.cardSurface)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            searchFocusRequester.requestFocus()
                        }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (query.isNotEmpty() || isFocused) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextPure,
                            modifier = Modifier
                                .size(20.dp)
                                .clickable {
                                    query = ""
                                    results = emptyList()
                                    focusManager.clearFocus()
                                }
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    BasicTextField(
                        value = query,
                        onValueChange = { query = it },
                        textStyle = TextStyle(
                            color = TextPure,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(MeloTheme.accentGold),
                        singleLine = true,
                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                            imeAction = androidx.compose.ui.text.input.ImeAction.Search
                        ),
                        keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                            onSearch = {
                                saveSearchQuery(query)
                                focusManager.clearFocus()
                            }
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .focusRequester(searchFocusRequester)
                            .onFocusChanged { isFocused = it.isFocused },
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (query.isEmpty()) {
                                    Text(
                                        text = "Songs, artists, or moods...",
                                        color = TextSubtle,
                                        fontSize = 14.5.sp
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )

                    AnimatedVisibility(visible = isSearching, enter = fadeIn(), exit = fadeOut()) {
                        CircularProgressIndicator(
                            color = Color(0xFFFFCD01),
                            strokeWidth = 2.dp,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(16.dp)
                        )
                    }

                    AnimatedVisibility(
                        visible = query.isNotEmpty(),
                        enter = scaleIn() + fadeIn(),
                        exit = scaleOut() + fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(MeloTheme.colors.glassSurface)
                                .clickable {
                                    query = ""
                                    results = emptyList()
                                    searchFocusRequester.requestFocus()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = TextPure,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Quick Mood/Artist Pills
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 22.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val quickTags = listOf(
                        "Arijit Singh", "Karan Aujla", "Seedhe Maut", "Diljit Dosanjh",
                        "Lo-Fi Slowed", "The Weeknd", "90s Classics", "Anuv Jain", "Gym Phonk"
                    )
                    items(quickTags) { tag ->
                        val active = query.equals(tag, ignoreCase = true)
                        Box(
                            Modifier
                                .then(
                                    if (MeloTheme.isLight && !active) Modifier.shadow(
                                        elevation = 4.dp,
                                        shape = RoundedCornerShape(12.dp),
                                        ambientColor = Color.Black.copy(alpha = 0.06f),
                                        spotColor = Color.Black.copy(alpha = 0.06f)
                                    ) else Modifier
                                )
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) MeloTheme.accentGold else MeloTheme.colors.cardSurface)
                                .clickable {
                                    query = if (active) "" else tag
                                    if (!active) saveSearchQuery(tag)
                                    focusManager.clearFocus()
                                }
                                .padding(horizontal = 13.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = tag,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (active) (if (MeloTheme.isSakura || MeloTheme.isSpidey) Color.White else Color(0xFF0B0B10)) else TextPure
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Smooth Animated Content Switcher between Browse Mode & Live Search Results
                AnimatedContent(
                    targetState = query.trim().length >= 2,
                    transitionSpec = {
                        (fadeIn(tween(240)) + slideInVertically(tween(240)) { it / 16 })
                            .togetherWith(fadeOut(tween(160)))
                    },
                    label = "explore_mode_switch"
                ) { isShowingSearchResults ->
                    if (!isShowingSearchResults) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 22.dp),
                            contentPadding = PaddingValues(bottom = 180.dp)
                        ) {
                            // 1. Recent Searches Strip
                            if (recentSearches.isNotEmpty()) {
                                item {
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "RECENT SEARCHES",
                                            fontSize = 11.sp,
                                            letterSpacing = 1.3.sp,
                                            color = TextMuted,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "Clear",
                                            fontSize = 12.sp,
                                            color = Color(0xFFFFCD01),
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.clickable {
                                                recentSearches.clear()
                                                prefs.edit().remove("recent_search_queries").apply()
                                            }
                                        )
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(recentSearches) { recent ->
                                            Row(
                                                Modifier
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(MeloTheme.colors.cardSurface)
                                                    .clickable {
                                                        query = recent
                                                        focusManager.clearFocus()
                                                    }
                                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    Icons.Rounded.History,
                                                    contentDescription = null,
                                                    tint = TextSubtle,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    recent,
                                                    fontSize = 12.5.sp,
                                                    color = TextPure,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(26.dp))
                                }
                            }

                            // 2. Browse Sonic Realms (12 Categories in 2x6 Grid)
                            item {
                                Text(
                                    "BROWSE SONIC REALMS",
                                    fontSize = 11.sp,
                                    letterSpacing = 1.4.sp,
                                    color = TextMuted,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(12.dp))
                            }

                            val chunkedCategories = categories.chunked(2)
                            items(chunkedCategories) { rowPair ->
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    rowPair.forEach { cat ->
                                        ExploreCategoryTile(
                                            modifier = Modifier.weight(1f),
                                            item = cat,
                                            onClick = {
                                                query = cat.title
                                                realmRefreshNonce++
                                                saveSearchQuery(cat.title)
                                                focusManager.clearFocus()
                                            }
                                        )
                                    }
                                    if (rowPair.size == 1) Spacer(Modifier.weight(1f))
                                }
                                Spacer(Modifier.height(12.dp))
                            }

                            // 3. Global & Indian Trending Chart
                            item {
                                Spacer(Modifier.height(18.dp))
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        "TRENDING CHARTS",
                                        fontSize = 11.sp,
                                        letterSpacing = 1.4.sp,
                                        color = TextMuted,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        "Top 10",
                                        fontSize = 11.5.sp,
                                        color = Color(0xFFFFCD01),
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                            }

                            if (isTrendingLoading) {
                                items(6) {
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(DeepSurface)
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                                                .background(shimmerBrush)
                                        )
                                        Spacer(Modifier.width(14.dp))
                                        Column(Modifier.weight(1f)) {
                                            Box(
                                                Modifier.fillMaxWidth(0.6f).height(15.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(shimmerBrush)
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Box(
                                                Modifier.fillMaxWidth(0.35f).height(12.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(shimmerBrush)
                                            )
                                        }
                                    }
                                }
                            } else {
                                itemsIndexed(
                                    trendingSongs.take(10),
                                    key = { _, s -> s.id }) { index, song ->
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MeloTheme.colors.cardSurface)
                                            .combinedClickable(
                                                onClick = { onPlaySongTap(song) },
                                                onLongClick = { onSongOptions(song) }
                                            )
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "#%02d".format(index + 1),
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (index < 3) Color(0xFFFFCD01) else TextSubtle,
                                            modifier = Modifier.width(34.dp)
                                        )
                                        AsyncImage(
                                            model = song.thumbnailUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Spacer(Modifier.width(14.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                song.title,
                                                fontSize = 14.5.sp,
                                                color = TextPure,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = song.artist,
                                                fontSize = 12.sp,
                                                color = TextMuted,
                                                maxLines = 1,
                                                modifier = Modifier.combinedClickable(
                                                    onClick = { onPlaySongTap(song) },
                                                    onLongClick = { startArtistRadio(song.artist) }
                                                )
                                            )
                                        }
                                        DownloadStateIcon(
                                            progress = downloadProgressMap[song.id]
                                                ?: (if (downloadedSongsList.any { it.id == song.id }) -1f else 0f),
                                            onClick = { downloadSongInternally(song) }
                                        )
                                        IconButton(
                                            onClick = { onSongOptions(song) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.MoreVert,
                                                contentDescription = "Options",
                                                tint = TextMuted,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Live Search Results View
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 22.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 180.dp)
                        ) {
                            if (isSearching && results.isEmpty()) {
                                items(6) {
                                    Row(
                                        Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MeloTheme.colors.cardSurface)
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            Modifier.size(52.dp).clip(RoundedCornerShape(12.dp))
                                                .background(shimmerBrush)
                                        )
                                        Spacer(Modifier.width(14.dp))
                                        Column(Modifier.weight(1f)) {
                                            Box(
                                                Modifier.fillMaxWidth(0.65f).height(15.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(shimmerBrush)
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Box(
                                                Modifier.fillMaxWidth(0.40f).height(12.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(shimmerBrush)
                                            )
                                        }
                                    }
                                }
                            } else if (!isSearching && results.isEmpty()) {
                                item {
                                    Column(
                                        Modifier
                                            .fillMaxWidth()
                                            .padding(top = 64.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Icon(
                                            Icons.Rounded.SearchOff,
                                            contentDescription = null,
                                            tint = TextSubtle,
                                            modifier = Modifier.size(42.dp)
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            "No matches found for \"$query\"",
                                            color = TextPure,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            "Try searching for another song, artist, or mood",
                                            color = TextMuted,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                }
                            } else {
                                itemsIndexed(
                                    results,
                                    key = { idx, s -> "${s.id}_$idx" }) { index, song ->
                                    val isBestMatch = index == 0
                                    Row(
                                        Modifier
                                            .animateItem()
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(
                                                if (isBestMatch) {
                                                    Brush.horizontalGradient(
                                                        listOf(
                                                            if (MeloTheme.isLight) Color(0xFFFFD54F).copy(alpha = 0.22f) else Color(0xFF1F1A0C),
                                                            MeloTheme.colors.cardSurface
                                                        )
                                                    )
                                                } else {
                                                    SolidColor(MeloTheme.colors.cardSurface)
                                                }
                                            )
                                            .combinedClickable(
                                                onClick = {
                                                    saveSearchQuery(query)
                                                    focusManager.clearFocus(force = true)
                                                    onPlaySongTap(song)
                                                },
                                                onLongClick = { onSongOptions(song) }
                                            )
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        AsyncImage(
                                            model = song.thumbnailUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(if (isBestMatch) 56.dp else 50.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Spacer(Modifier.width(14.dp))
                                        Column(Modifier.weight(1f)) {
                                            if (isBestMatch) {
                                                Text(
                                                    "TOP MATCH",
                                                    fontSize = 9.sp,
                                                    letterSpacing = 1.2.sp,
                                                    color = Color(0xFFFFCD01),
                                                    fontWeight = FontWeight.Black
                                                )
                                                Spacer(Modifier.height(2.dp))
                                            }
                                            Text(
                                                song.title,
                                                fontSize = 15.sp,
                                                color = TextPure,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(Modifier.height(2.dp))
                                            Text(
                                                text = song.artist,
                                                fontSize = 12.sp,
                                                color = TextMuted,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.combinedClickable(
                                                    onClick = {
                                                        saveSearchQuery(query)
                                                        focusManager.clearFocus(force = true)
                                                        onPlaySongTap(song)
                                                    },
                                                    onLongClick = { startArtistRadio(song.artist) }
                                                )
                                            )
                                        }
                                        DownloadStateIcon(
                                            progress = downloadProgressMap[song.id]
                                                ?: (if (downloadedSongsList.any { it.id == song.id }) -1f else 0f),
                                            onClick = { downloadSongInternally(song) }
                                        )
                                        IconButton(
                                            onClick = { onSongOptions(song) },
                                            modifier = Modifier.size(34.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.MoreVert,
                                                contentDescription = "Queue Options",
                                                tint = if (isBestMatch) Color(0xFFFFCD01) else TextMuted,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                                if (canLoadMore) {
                                    item {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 6.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(MeloTheme.colors.cardSurfaceElevated)
                                                .clickable(enabled = !isLoadingMore) {
                                                    isLoadingMore = true
                                                    val nextPage = currentSearchPage + 1
                                                    val q = query.trim()
                                                    exploreScope.launch {
                                                        val more = repo.searchSongsUnified(q, page = nextPage)
                                                        val existingIds = results.mapTo(mutableSetOf()) { it.id }
                                                        val fresh = more.filter { it.id !in existingIds }
                                                        if (fresh.isNotEmpty()) {
                                                            results = results + fresh
                                                            currentSearchPage = nextPage
                                                        } else {
                                                            canLoadMore = false
                                                        }
                                                        isLoadingMore = false
                                                    }
                                                }
                                                .padding(vertical = 13.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (isLoadingMore) "Loading more songs…" else "Load more songs",
                                                color = Color(0xFFFFCD01),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun ExploreCategoryTile(
        modifier: Modifier = Modifier,
        item: ExploreCategoryItem,
        onClick: () -> Unit
    ) {
        val isLight = MeloTheme.isLight
        val isSakura = MeloTheme.isSakura
        val isSpidey = MeloTheme.isSpidey
        val tileColors = remember(item.colors, isLight, isSakura, isSpidey) {
            if (isSpidey) {
                item.colors.mapIndexed { idx, c ->
                    val target = if (idx == 0) Color(0xFFB71C22) else Color(0xFF0D1B44)
                    androidx.compose.ui.graphics.lerp(c, target, if (idx == 0) 0.42f else 0.58f)
                }
            } else if (!isLight) {
                item.colors
            } else {
                item.colors.mapIndexed { idx, c ->
                    val hsv = FloatArray(3)
                    android.graphics.Color.colorToHSV(
                        android.graphics.Color.rgb(
                            (c.red * 255).toInt(),
                            (c.green * 255).toInt(),
                            (c.blue * 255).toInt()
                        ),
                        hsv
                    )
                    if (isSakura) {
                        val lifted = Color(
                            android.graphics.Color.HSVToColor(
                                floatArrayOf(
                                    hsv[0],
                                    hsv[1].coerceIn(0.32f, 0.62f),
                                    if (idx == 0) 0.86f else 0.72f
                                )
                            )
                        )
                        val sakuraTint = if (idx == 0) Color(0xFFFF9EC4) else Color(0xFFE07AA8)
                        androidx.compose.ui.graphics.lerp(lifted, sakuraTint, if (idx == 0) 0.50f else 0.42f)
                    } else {
                        hsv[1] = hsv[1].coerceIn(0.45f, 0.88f)
                        hsv[2] = if (idx == 0) hsv[2].coerceIn(0.62f, 0.86f) else hsv[2].coerceIn(0.48f, 0.72f)
                        Color(android.graphics.Color.HSVToColor(hsv))
                    }
                }
            }
        }
        val glowColor = tileColors.firstOrNull() ?: Color(0xFF7B5CFF)
        Box(
            modifier = modifier
                .height(104.dp)
                .then(
                    if (isLight) Modifier.shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(18.dp),
                        ambientColor = glowColor.copy(alpha = 0.34f),
                        spotColor = glowColor.copy(alpha = 0.38f)
                    ) else Modifier
                )
                .clip(RoundedCornerShape(18.dp))
                .background(Brush.linearGradient(tileColors))
                .clickable { onClick() }
        ) {
            Canvas(Modifier.fillMaxSize()) {
                if (isSpidey) {
                    if (item.patternType % 2 == 0) {
                        drawBenDayHalftone(
                            origin = Offset(size.width * 0.90f, size.height * 0.25f),
                            maxRadius = size.width * 0.65f,
                            color = Color.White,
                            alpha = 0.15f,
                            spacing = 11.dp.toPx(),
                            maxDotRadius = 2.8.dp.toPx()
                        )
                    } else {
                        drawSpiderEmblem(
                            center = Offset(size.width * 0.80f, size.height * 0.52f),
                            scale = 1.35f,
                            color = Color.White,
                            alpha = 0.13f,
                            strokeWidth = 2.4f
                        )
                    }
                } else when (item.patternType) {
                    1 -> {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.06f),
                            radius = size.height * 0.72f,
                            center = Offset(size.width * 0.90f, size.height * 0.25f)
                        )
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.height * 0.45f,
                            center = Offset(size.width * 0.92f, size.height * 0.20f),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    2 -> {
                        for (i in 1..3) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.05f * i),
                                radius = (size.height * 0.32f) * i,
                                center = Offset(size.width * 0.88f, size.height * 0.75f),
                                style = Stroke(width = 2.5f)
                            )
                        }
                    }

                    else -> {
                        val path = Path().apply {
                            moveTo(size.width * 0.45f, size.height)
                            cubicTo(
                                size.width * 0.65f, size.height * 0.55f,
                                size.width * 0.80f, size.height * 0.85f,
                                size.width, size.height * 0.30f
                            )
                            lineTo(size.width, size.height)
                            close()
                        }
                        drawPath(path, Color.White.copy(alpha = 0.07f))
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.tag,
                        fontSize = 8.5.sp,
                        color = Color.White.copy(alpha = 0.70f),
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.2.sp
                    )
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = item.title,
                    fontSize = 16.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }

    // ==========================================
    // SCENE 03: REDESIGNED "MY WORLD" SANCTUARY
    // ==========================================
    @Composable
    private fun MyWorldScene(
        likedSongs: List<Song>,
        recentSongs: List<Song>,
        downloadedSongs: List<Song>,
        playlists: List<UserPlaylist>,
        onOpenLiked: () -> Unit,
        onOpenRecent: () -> Unit,
        onOpenDownloads: () -> Unit,
        onCreatePlaylist: () -> Unit,
        onImportPlaylist: () -> Unit,
        onOpenLocalAudio: () -> Unit,
        onOpenPlaylist: (NavRoute.PlaylistDetail) -> Unit,
        onPlayCollection: (List<Song>) -> Unit
    ) {
        var filterQuery by remember { mutableStateOf("") }
        val filteredPlaylists = remember(playlists.toList(), filterQuery) {
            if (filterQuery.isBlank()) playlists.toList()
            else playlists.filter { it.name.contains(filterQuery.trim(), ignoreCase = true) }
        }

        val voidBgColor = VoidBlack
        val isLight = MeloTheme.isLight
        val isSakura = MeloTheme.isSakura
        val isSpidey = MeloTheme.isSpidey
        Box(Modifier.fillMaxSize().background(voidBgColor)) {
            // Subtle Golden-Amber & Violet (or Cherry-Blossom / Spider-Verse) Sanctuary Atmosphere
            Canvas(Modifier.fillMaxWidth().height(420.dp)) {
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to when {
                            isSpidey -> Color(0xFF340814)
                            isSakura -> Color(0xFFFFAECB).copy(alpha = 0.65f)
                            isLight -> Color(0xFFFFC107).copy(alpha = 0.42f)
                            else -> Color(0xFF1F170B)
                        },
                        0.46f to when {
                            isSpidey -> Color(0xFF101936)
                            isSakura -> Color(0xFFFFD8E6).copy(alpha = 0.36f)
                            isLight -> Color(0xFF9B51E0).copy(alpha = 0.22f)
                            else -> Color(0xFF0C0A10)
                        },
                        1.0f to voidBgColor
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to when {
                            isSpidey -> Color(0xFFE62429).copy(alpha = 0.38f)
                            isSakura -> Color(0xFFFF88B8).copy(alpha = 0.56f)
                            isLight -> Color(0xFFFFD54F).copy(alpha = 0.62f)
                            else -> Color(0xFFFFD54F).copy(alpha = 0.18f)
                        },
                        0.55f to when {
                            isSpidey -> Color(0xFF2E7CFF).copy(alpha = 0.24f)
                            isSakura -> Color(0xFFF3B8EC).copy(alpha = 0.30f)
                            isLight -> Color(0xFF9B51E0).copy(alpha = 0.28f)
                            else -> Color(0xFF9B51E0).copy(alpha = 0.06f)
                        },
                        1.0f to Color.Transparent,
                        center = Offset(size.width * 0.85f, size.height * 0.18f),
                        radius = size.width * 0.75f
                    ),
                    center = Offset(size.width * 0.85f, size.height * 0.18f),
                    radius = size.width * 0.75f,
                    blendMode = if (isLight) BlendMode.SrcOver else BlendMode.Screen
                )
                if (isSpidey) {
                    drawBenDayHalftone(
                        origin = Offset(size.width * 0.94f, size.height * 0.10f),
                        maxRadius = size.width * 0.62f,
                        color = Color(0xFF2E7CFF),
                        alpha = 0.18f,
                        spacing = 15.dp.toPx(),
                        maxDotRadius = 3.8.dp.toPx()
                    )
                    drawSpiderEmblem(
                        center = Offset(size.width * 0.82f, size.height * 0.24f),
                        scale = 2.0f,
                        color = Color(0xFFFF4D58),
                        alpha = 0.14f,
                        strokeWidth = 3.0f
                    )
                }
            }

            LazyColumn(
                Modifier.fillMaxSize().padding(horizontal = 22.dp),
                contentPadding = PaddingValues(
                    top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 18.dp,
                    bottom = 240.dp
                )
            ) {
                // 1. Header & Quick Actions (Clean 28.sp Title + Only Import Icon on Top-Right)
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My World",
                            fontSize = 28.sp,
                            color = TextPure,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = onImportPlaylist,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                Icons.Rounded.CloudDownload,
                                contentDescription = "Import Spotify",
                                tint = Color(0xFF00E5FF),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }

                // 2. Sonic Footprint Glass Telemetry Strip
                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .then(
                                if (isLight) Modifier.shadow(
                                    elevation = 10.dp,
                                    shape = RoundedCornerShape(20.dp),
                                    ambientColor = Color.Black.copy(alpha = 0.07f),
                                    spotColor = Color.Black.copy(alpha = 0.07f)
                                ) else Modifier
                            )
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isLight) Color(0xE8FFFFFF) else Color(0x14FFFFFF))
                            .padding(vertical = 14.dp, horizontal = 18.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SanctuaryStatPill(
                            count = likedSongs.size.toString(),
                            label = "Liked",
                            accent = Color(0xFFFF4081)
                        )
                        Box(Modifier.width(1.dp).height(26.dp).background(GlassSurface))
                        SanctuaryStatPill(
                            count = downloadedSongs.size.toString(),
                            label = "Offline",
                            accent = Color(0xFF00E676)
                        )
                        Box(Modifier.width(1.dp).height(26.dp).background(GlassSurface))
                        SanctuaryStatPill(
                            count = playlists.size.toString(),
                            label = "Collections",
                            accent = Color(0xFFFFD54F)
                        )
                        Box(Modifier.width(1.dp).height(26.dp).background(GlassSurface))
                        SanctuaryStatPill(
                            count = recentSongs.size.toString(),
                            label = "Echoes",
                            accent = Color(0xFF00E5FF)
                        )
                    }
                    Spacer(Modifier.height(22.dp))
                }

                // 3. Bento Grid Vault Cards (Liked, Offline Downloads, Recently Played)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Featured Full-Width Hero Bento Card: Liked Songs
                        BentoVaultHeroCard(
                            title = "Liked Songs",
                            subtitle = "",
                            previewSongs = likedSongs.take(3),
                            icon = Icons.Rounded.Favorite,
                            accentColor = Color(0xFFFF4081),
                            gradientColors = listOf(
                                Color(0xFF4A0E2E),
                                Color(0xFF1A0918),
                                DeepSurface
                            ),
                            onClick = onOpenLiked,
                            onQuickPlay = { onPlayCollection(likedSongs) }
                        )

                        // Dual Bento Row: Offline Downloads & Recently Played
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BentoVaultHalfCard(
                                modifier = Modifier.weight(1f),
                                title = "Downloads",
                                subtitle = "${downloadedSongs.size} offline tracks",
                                icon = Icons.Rounded.DownloadDone,
                                accentColor = Color(0xFF00E676),
                                gradientColors = listOf(Color(0xFF073B32), Color(0xFF0A1414)),
                                latestArt = downloadedSongs.firstOrNull()?.thumbnailUrl,
                                onClick = onOpenDownloads,
                                onQuickPlay = { onPlayCollection(downloadedSongs) }
                            )
                            BentoVaultHalfCard(
                                modifier = Modifier.weight(1f),
                                title = "Recent",
                                subtitle = "${recentSongs.size} played tracks",
                                icon = Icons.Rounded.History,
                                accentColor = Color(0xFF00E5FF),
                                gradientColors = listOf(Color(0xFF082E4A), Color(0xFF0A1018)),
                                latestArt = recentSongs.firstOrNull()?.thumbnailUrl,
                                onClick = onOpenRecent,
                                onQuickPlay = { onPlayCollection(recentSongs) }
                            )
                        }

                        // Local Device Audio Scanner Bento Card (Music/ & Downloads/)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .then(
                                    if (isLight) Modifier.shadow(
                                        elevation = 8.dp,
                                        shape = RoundedCornerShape(22.dp),
                                        ambientColor = Color(0xFFFFCD01).copy(alpha = 0.25f),
                                        spotColor = Color(0xFFFFCD01).copy(alpha = 0.25f)
                                    ) else Modifier
                                )
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    when {
                                        isSpidey -> Brush.horizontalGradient(
                                            listOf(Color(0xFF280B18), Color(0xFF101936))
                                        )
                                        isSakura -> Brush.horizontalGradient(
                                            listOf(Color(0xFFFFE2DC), Color(0xFFFFF4F7))
                                        )
                                        isLight -> Brush.horizontalGradient(
                                            listOf(Color(0xFFFFF5CC), Color(0xFFFFFFFF))
                                        )
                                        else -> SolidColor(Color(0xFF191610))
                                    }
                                )
                                .clickable { onOpenLocalAudio() }
                                .padding(horizontal = 18.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFFFCD01).copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    tint = Color(0xFFFFCD01),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = "This Device",
                                color = TextPure,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = null,
                                tint = Color(0xFFFFCD01),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(30.dp))
                }

                // 4. Collections Header + Search Filter
                item {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "Your Collections",
                                fontSize = 20.sp,
                                color = TextPure,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(onClick = onCreatePlaylist) {
                            Icon(
                                Icons.Rounded.Add,
                                contentDescription = null,
                                tint = Color(0xFFFFD54F),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("New", color = Color(0xFFFFD54F), fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(12.dp))

                    if (playlists.size > 2) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(DeepSurface)
                                .padding(horizontal = 14.dp, vertical = 11.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = TextSubtle,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                BasicTextField(
                                    value = filterQuery,
                                    onValueChange = { filterQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(color = TextPure, fontSize = 14.sp),
                                    cursorBrush = SolidColor(Color(0xFFFFD54F)),
                                    modifier = Modifier.weight(1f),
                                    decorationBox = { inner ->
                                        if (filterQuery.isEmpty()) Text(
                                            "Filter collections...",
                                            color = TextSubtle,
                                            fontSize = 13.sp
                                        )
                                        else inner()
                                    }
                                )
                                if (filterQuery.isNotEmpty()) {
                                    Icon(
                                        Icons.Rounded.Close,
                                        contentDescription = "Clear",
                                        tint = TextMuted,
                                        modifier = Modifier.size(16.dp)
                                            .clickable { filterQuery = "" }
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                    }
                }

                // 5. Empty State or Rich Collection Grid
                if (filteredPlaylists.isEmpty()) {
                    item {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(DeepSurface)
                                .padding(28.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFFD54F).copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.LibraryMusic,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD54F),
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(Modifier.height(14.dp))
                                Text(
                                    if (filterQuery.isNotBlank()) "No matching collections" else "Build Your First Collection",
                                    fontSize = 17.sp,
                                    color = TextPure,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(6.dp))
                                Spacer(Modifier.height(18.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Button(
                                        onClick = onCreatePlaylist,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(
                                                0xFFFFD54F
                                            )
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            "Create Playlist",
                                            color = Color(0xFF0B0B10),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                    Button(
                                        onClick = onImportPlaylist,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF00E5FF).copy(alpha = 0.14f)
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            "Import Spotify",
                                            color = if (isLight) Color(0xFF00838F) else Color(0xFF00E5FF),
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    val chunked = filteredPlaylists.chunked(2)
                    items(chunked) { rowItems ->
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            rowItems.forEach { pl ->
                                SanctuaryPlaylistCard(
                                    modifier = Modifier.weight(1f),
                                    playlist = pl,
                                    onClick = {
                                        onOpenPlaylist(
                                            NavRoute.PlaylistDetail(
                                                pl.name,
                                                pl.coverUrl,
                                                pl.songs
                                            )
                                        )
                                    },
                                    onQuickPlay = {
                                        if (pl.songs.isNotEmpty()) onPlayCollection(pl.songs)
                                        else onOpenPlaylist(
                                            NavRoute.PlaylistDetail(
                                                pl.name,
                                                pl.coverUrl,
                                                pl.songs
                                            )
                                        )
                                    }
                                )
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }
        }
    }

    @Composable
    private fun SanctuaryStatPill(count: String, label: String, accent: Color) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(count, fontSize = 18.sp, color = accent, fontWeight = FontWeight.Black)
            Text(label, fontSize = 11.sp, color = TextMuted, fontWeight = FontWeight.Medium)
        }
    }

    @Composable
    private fun BentoVaultHeroCard(
        title: String,
        subtitle: String,
        previewSongs: List<Song>,
        icon: ImageVector,
        accentColor: Color,
        gradientColors: List<Color>,
        onClick: () -> Unit,
        onQuickPlay: () -> Unit
    ) {
        val isLight = MeloTheme.isLight
        val isSpidey = MeloTheme.isSpidey
        Box(
            Modifier
                .fillMaxWidth()
                .then(
                    if (isLight) Modifier.shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = Color(0xFFFF4081).copy(alpha = 0.22f),
                        spotColor = Color(0xFFFF4081).copy(alpha = 0.22f)
                    ) else Modifier
                )
                .clip(RoundedCornerShape(22.dp))
                .background(
                    when {
                        isSpidey -> Brush.horizontalGradient(
                            listOf(Color(0xFF3A0C1D), Color(0xFF111A38))
                        )
                        isLight -> Brush.horizontalGradient(
                            listOf(Color(0xFFFFE3EE), Color(0xFFFFF4F8))
                        )
                        else -> SolidColor(Color(0xFF1A1118))
                    }
                )
                .clickable { onClick() }
        ) {
            if (isSpidey) {
                Canvas(Modifier.matchParentSize()) {
                    drawSpiderEmblem(
                        center = Offset(size.width * 0.84f, size.height * 0.50f),
                        scale = 1.35f,
                        color = Color(0xFFFF4D58),
                        alpha = 0.22f,
                        strokeWidth = 2.4f
                    )
                    drawBenDayHalftone(
                        origin = Offset(size.width * 0.10f, size.height * 0.95f),
                        maxRadius = size.width * 0.42f,
                        color = Color(0xFF2E7CFF),
                        alpha = 0.14f,
                        spacing = 11.dp.toPx(),
                        maxDotRadius = 2.6.dp.toPx()
                    )
                }
            }
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Rich Heart Emblem
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFFF4081), Color(0xFFC51162))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(Modifier.width(15.dp))

                    Column(Modifier.weight(1f)) {
                        Text(
                            text = title,
                            fontSize = 18.sp,
                            color = TextPure,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.3).sp
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                if (previewSongs.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy((-10).dp)) {
                            previewSongs.take(3).forEach { s ->
                                AsyncImage(
                                    model = s.thumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isLight) Color(0xFFFF4081) else TextPure)
                                .clickable { onQuickPlay() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = "Play Liked",
                                tint = if (isLight) Color.White else VoidBlack,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MeloTheme.colors.glassSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun BentoVaultHalfCard(
        modifier: Modifier = Modifier,
        title: String,
        subtitle: String,
        icon: ImageVector,
        accentColor: Color,
        gradientColors: List<Color>,
        latestArt: String?,
        onClick: () -> Unit,
        onQuickPlay: () -> Unit
    ) {
        val isLight = MeloTheme.isLight
        val isSakura = MeloTheme.isSakura
        val isSpidey = MeloTheme.isSpidey
        val cardBrush = when {
            isSpidey -> Brush.linearGradient(
                listOf(Color(0xFF280B1A), Color(0xFF0E1B3E))
            )
            isSakura -> Brush.verticalGradient(
                listOf(
                    androidx.compose.ui.graphics.lerp(accentColor, Color(0xFFFFA9CA), 0.55f).copy(alpha = 0.34f),
                    Color(0xFFFFF8FB)
                )
            )
            isLight -> Brush.verticalGradient(
                listOf(accentColor.copy(alpha = 0.22f), Color(0xFFFFFFFF))
            )
            else -> SolidColor(gradientColors.firstOrNull() ?: DeepSurface)
        }
        Box(
            modifier = modifier
                .height(132.dp)
                .then(
                    if (isLight) Modifier.shadow(
                        elevation = 10.dp,
                        shape = RoundedCornerShape(22.dp),
                        ambientColor = accentColor.copy(alpha = 0.28f),
                        spotColor = accentColor.copy(alpha = 0.28f)
                    ) else Modifier
                )
                .clip(RoundedCornerShape(22.dp))
                .background(cardBrush)
                .clickable { onClick() }
        ) {
            if (isSpidey) {
                Canvas(Modifier.fillMaxSize()) {
                    drawBenDayHalftone(
                        origin = Offset(size.width * 0.92f, size.height * 0.15f),
                        maxRadius = size.width * 0.68f,
                        color = Color(0xFFFF4D58),
                        alpha = 0.16f,
                        spacing = 10.dp.toPx(),
                        maxDotRadius = 2.6.dp.toPx()
                    )
                }
            }
            Column(
                Modifier.fillMaxSize().padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.20f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            icon,
                            contentDescription = null,
                            tint = if (isLight) accentColor.copy(
                                red = (accentColor.red * 0.72f).coerceIn(0f, 1f),
                                green = (accentColor.green * 0.72f).coerceIn(0f, 1f),
                                blue = (accentColor.blue * 0.72f).coerceIn(0f, 1f)
                            ) else accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (!latestArt.isNullOrBlank()) {
                        Box(
                            Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(accentColor)
                                .clickable { onQuickPlay() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Rounded.PlayArrow,
                                contentDescription = "Quick Play",
                                tint = Color(0xFF0B0B10),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Column {
                    Text(
                        title,
                        fontSize = 16.sp,
                        color = TextPure,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        subtitle,
                        fontSize = 11.5.sp,
                        color = if (isLight) TextMuted else Color.White.copy(alpha = 0.72f),
                        maxLines = 1
                    )
                }
            }
        }
    }

    @Composable
    private fun SanctuaryPlaylistCard(
        modifier: Modifier = Modifier,
        playlist: UserPlaylist,
        onClick: () -> Unit,
        onQuickPlay: () -> Unit
    ) {
        Box(
            modifier = modifier
                .aspectRatio(0.92f)
                .clip(RoundedCornerShape(22.dp))
                .background(DeepSurface)
                .clickable { onClick() }
        ) {
            // If playlist has 4+ songs and uses a default cover, show a 2x2 Mosaic Grid!
            if (playlist.songs.size >= 4 && playlist.coverUrl in PRESET_COVERS) {
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        AsyncImage(
                            model = playlist.songs[0].thumbnailUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                        AsyncImage(
                            model = playlist.songs[1].thumbnailUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        AsyncImage(
                            model = playlist.songs[2].thumbnailUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                        AsyncImage(
                            model = playlist.songs[3].thumbnailUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                }
            } else {
                AsyncImage(
                    model = playlist.coverUrl.ifBlank {
                        playlist.songs.firstOrNull()?.thumbnailUrl ?: PRESET_COVERS[0]
                    },
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.45f to Color(0x66000000),
                            1.0f to Color(0xEB050508)
                        )
                    )
            )

            Row(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        playlist.name,
                        fontSize = 15.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        "${playlist.songs.size} tracks",
                        fontSize = 11.sp,
                        color = Color(0xFFFFD54F),
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Box(
                    Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFD54F))
                        .clickable { onQuickPlay() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = "Play",
                        tint = VoidBlack,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    // ==========================================
    // FULL-SCREEN PROFILE & SETTINGS PORTAL
    // ==========================================
    @Composable
    private fun MeloProfileMasterpieceScene(
        onBack: () -> Unit,
        onSignInRequest: () -> Unit,
        onCheckUpdates: () -> Unit
    ) {
        val context = LocalContext.current
        var showLogoutDialog by remember { mutableStateOf(false) }
        var showEditNameDialog by remember { mutableStateOf(false) }
        var showClearDownloadsDialog by remember { mutableStateOf(false) }
        var showSleepTimerSheet by remember { mutableStateOf(false) }
        var tempName by remember(userProfileName) { mutableStateOf(userProfileName.orEmpty()) }
        var isSyncingNow by remember { mutableStateOf(false) }
        val sleepState by sleepTimer.state.collectAsState()

        var streamingQuality by remember {
            mutableStateOf(
                prefs.getString("pref_streaming_quality", "Data Saver")
                    ?: "Data Saver"
            )
        }
        var autoRadioEnabled by remember {
            mutableStateOf(prefs.getBoolean("pref_auto_radio", true))
        }
        var highResArtwork by remember {
            mutableStateOf(prefs.getBoolean("pref_high_res_art", true))
        }

        var cacheSizeMb by remember {
            val bytes = (context.cacheDir.walkTopDown().filter { it.isFile }.sumOf { it.length() })
            mutableStateOf("%.1f MB".format(bytes.toFloat() / 1048576f))
        }
        val downloadsSizeMb = remember(downloadedSongsList.size) {
            val dlDir = File(filesDir, "downloads")
            val bytes = if (dlDir.exists()) dlDir.walkTopDown().filter { it.isFile }
                .sumOf { it.length() } else 0L
            "%.1f MB".format(bytes.toFloat() / 1048576f)
        }

        val bgVoid = MeloTheme.colors.voidBg
        val cardSurface = MeloTheme.colors.cardSurface
        val cardBorder = MeloTheme.colors.border
        val meloGold = MeloTheme.accentGold
        val pureWhite = MeloTheme.colors.textPure
        val mutedText = MeloTheme.colors.textMuted

        val displayName = userProfileName?.takeIf { it.isNotBlank() }
            ?: supabaseSync.currentUserEmail?.substringBefore("@")
            ?: "Melo Listener"
        val userEmail = supabaseSync.currentUserEmail ?: "Local Device Profile"
        val initials = displayName.trim().split("\\s+".toRegex())
            .mapNotNull { it.firstOrNull()?.uppercaseChar() }
            .take(2)
            .joinToString("")
            .ifEmpty { "M" }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgVoid)
        ) {
            // Subtle top gold atmospheric glow
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .blur(80.dp)
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to meloGold.copy(alpha = 0.12f),
                        0.75f to Color.Transparent,
                        center = Offset(size.width / 2f, 0f),
                        radius = size.width / 1.3f
                    ),
                    radius = size.width / 1.3f,
                    center = Offset(size.width / 2f, 0f)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp)
            ) {
                // 1. Minimal Top Bar
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MeloTheme.colors.glassSurface)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = pureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Text(
                            text = "Account",
                            color = pureWhite,
                            fontSize = 16.5.sp,
                            fontWeight = FontWeight.Bold
                        )

                        IconButton(
                            onClick = {
                                tempName = displayName
                                showEditNameDialog = true
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MeloTheme.colors.glassSurface)
                        ) {
                            Icon(
                                Icons.Rounded.Edit,
                                contentDescription = "Edit Name",
                                tint = meloGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                }

                // 2. Clean Centered Identity Header + Glass Stats Bar
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(cardSurface)
                            .padding(vertical = 22.dp, horizontal = 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        listOf(meloGold, Color(0xFFFF9100))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = initials,
                                color = VoidBlack,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black
                            )
                        }

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = displayName,
                            color = pureWhite,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.3).sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(Modifier.height(4.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (supabaseSync.isLoggedIn) Color(0xFF00E676) else meloGold)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = userEmail,
                                color = mutedText,
                                fontSize = 12.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Spacer(Modifier.height(20.dp))
                        HorizontalDivider(color = cardBorder)
                        Spacer(Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SanctuaryStatPill(
                                count = likedSongsList.size.toString(),
                                label = "Liked",
                                accent = Color(0xFFFF4081)
                            )
                            Box(Modifier.width(1.dp).height(24.dp).background(cardBorder))
                            SanctuaryStatPill(
                                count = userPlaylists.size.toString(),
                                label = "Playlists",
                                accent = meloGold
                            )
                            Box(Modifier.width(1.dp).height(24.dp).background(cardBorder))
                            SanctuaryStatPill(
                                count = downloadedSongsList.size.toString(),
                                label = "Offline",
                                accent = Color(0xFF00E676)
                            )
                            Box(Modifier.width(1.dp).height(24.dp).background(cardBorder))
                            SanctuaryStatPill(
                                count = recentlyPlayedList.size.toString(),
                                label = "History",
                                accent = Color(0xFF00E5FF)
                            )
                        }
                    }
                    Spacer(Modifier.height(22.dp))
                }

                // 3. Cloud Backup Section
                item {
                    Text(
                        text = "CLOUD SYNC",
                        color = mutedText,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardSurface)
                    ) {
                        if (supabaseSync.isLoggedIn) {
                            ProfileSettingRow(
                                icon = Icons.Rounded.CloudDone,
                                iconTint = Color(0xFF00E676),
                                title = if (isSyncingNow) "Backing up..." else "Backup Vault Now",
                                subtitle = "",
                                onClick = {
                                    if (!isSyncingNow) {
                                        isSyncingNow = true
                                        lifecycleScope.launch {
                                            val snap = CloudVaultSnapshot(
                                                displayName = userProfileName.orEmpty(),
                                                likedSongs = likedSongsList.toList(),
                                                playlists = userPlaylists.toList(),
                                                recentSongs = recentlyPlayedList.toList(),
                                                savedQueue = currentQueue.take(40).toList()
                                            )
                                            val ok = supabaseSync.pushCloudVault(snap)
                                            isSyncingNow = false
                                            Toast.makeText(
                                                context,
                                                if (ok) "Cloud Vault backed up!" else "Sync failed. Check connection.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                }
                            )
                        } else {
                            ProfileSettingRow(
                                icon = Icons.Rounded.Login,
                                iconTint = meloGold,
                                title = "Sign in to Cloud",
                                subtitle = "",
                                onClick = onSignInRequest
                            )
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                }

                // 4. Audio & Playback Section
                item {
                    Text(
                        text = "AUDIO & PLAYBACK",
                        color = mutedText,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardSurface)
                    ) {
                        ProfileSettingRow(
                            icon = Icons.Rounded.Bedtime,
                            iconTint = Color(0xFF00E5FF),
                            title = "Sleep Timer",
                            subtitle = when {
                                sleepState.remainingMs > 0L -> "Active • ${formatSleepTimerCountdown(sleepState.remainingMs)} left"
                                sleepState.stopAfterCurrentTrack -> "Active • End of current track"
                                else -> "Off"
                            },
                            onClick = { showSleepTimerSheet = true }
                        )
                        HorizontalDivider(
                            color = cardBorder,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        ProfileSettingRow(
                            icon = Icons.Rounded.GraphicEq,
                            iconTint = meloGold,
                            title = "Audio Quality",
                            subtitle = when {
                                streamingQuality.contains("High", ignoreCase = true) || streamingQuality.contains("320") -> "High"
                                streamingQuality.contains("Normal", ignoreCase = true) || streamingQuality.contains("160") -> "Normal"
                                else -> "Data Saver"
                            },
                            onClick = {
                                val next = when {
                                    streamingQuality.contains("Data Saver", ignoreCase = true) -> "Normal"
                                    streamingQuality.contains("Normal", ignoreCase = true) || streamingQuality.contains("160") -> "High"
                                    else -> "Data Saver"
                                }
                                streamingQuality = next
                                prefs.edit().putString("pref_streaming_quality", next).apply()
                                preResolvedStreamUrls.clear()
                                saavnRepository.clearStreamCache()
                            }
                        )
                        HorizontalDivider(
                            color = cardBorder,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        ProfileToggleRow(
                            icon = Icons.Rounded.Radio,
                            iconTint = Color(0xFF00E5FF),
                            title = "Endless Smart Radio",
                            subtitle = "",
                            checked = autoRadioEnabled,
                            onCheckedChange = {
                                autoRadioEnabled = it
                                prefs.edit().putBoolean("pref_auto_radio", it).apply()
                            }
                        )
                        HorizontalDivider(
                            color = cardBorder,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        ProfileToggleRow(
                            icon = Icons.Rounded.HighQuality,
                            iconTint = Color(0xFF9B51E0),
                            title = "High-Resolution Artwork",
                            subtitle = "",
                            checked = highResArtwork,
                            onCheckedChange = {
                                highResArtwork = it
                                prefs.edit().putBoolean("pref_high_res_art", it).apply()
                            }
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                }

                // 5. Storage & System Section
                item {
                    Text(
                        text = "STORAGE & SYSTEM",
                        color = mutedText,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardSurface)
                    ) {
                        ProfileSettingRow(
                            icon = Icons.Rounded.CleaningServices,
                            iconTint = Color(0xFFFFB74D),
                            title = "Clear Cache",
                            subtitle = "$cacheSizeMb used",
                            onClick = {
                                lifecycleScope.launch(Dispatchers.IO) {
                                    runCatching { context.cacheDir.deleteRecursively() }
                                    withContext(Dispatchers.Main) {
                                        cacheSizeMb = "0.0 MB"
                                        Toast.makeText(context, "Cache cleared", Toast.LENGTH_SHORT)
                                            .show()
                                    }
                                }
                            }
                        )
                        HorizontalDivider(
                            color = cardBorder,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        ProfileSettingRow(
                            icon = Icons.Rounded.OfflinePin,
                            iconTint = Color(0xFF00E676),
                            title = "Offline Downloads",
                            subtitle = "${downloadedSongsList.size} tracks • $downloadsSizeMb",
                            onClick = {
                                if (downloadedSongsList.isNotEmpty()) {
                                    showClearDownloadsDialog = true
                                } else {
                                    Toast.makeText(
                                        context,
                                        "No offline downloads stored",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        )
                        HorizontalDivider(
                            color = cardBorder,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        ProfileSettingRow(
                            icon = Icons.Rounded.SystemUpdateAlt,
                            iconTint = Color(0xFF00E5FF),
                            title = "Software Update",
                            subtitle = "Build $currentAppVersionName",
                            onClick = onCheckUpdates
                        )
                    }
                    Spacer(Modifier.height(26.dp))
                }

                // 6. Clean Red Log Out Button with Confirmation
                if (supabaseSync.isLoggedIn || userProfileName != null) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MeloAccent.copy(alpha = 0.12f))
                                .clickable { showLogoutDialog = true },
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Logout,
                                contentDescription = "Log Out",
                                tint = MeloAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Log Out",
                                color = MeloAccent,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(24.dp))
                    }
                }

                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "7V LABS",
                            color = mutedText.copy(alpha = 0.40f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 3.5.sp
                        )
                    }
                }
            }

            if (showEditNameDialog) {
                AlertDialog(
                    onDismissRequest = { showEditNameDialog = false },
                    containerColor = DeepSurface,
                    title = {
                        Text(
                            "Edit Display Name",
                            color = pureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        BasicTextField(
                            value = tempName,
                            onValueChange = { tempName = it },
                            singleLine = true,
                            textStyle = TextStyle(color = pureWhite, fontSize = 16.sp),
                            cursorBrush = SolidColor(meloGold),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(VoidBlack, RoundedCornerShape(12.dp))
                                .padding(14.dp)
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            val clean = tempName.trim()
                            if (clean.isNotBlank()) {
                                userProfileName = clean
                                prefs.edit().putString("user_profile_name", clean).apply()
                                scheduleCloudVaultSync()
                            }
                            showEditNameDialog = false
                        }) {
                            Text("Save", color = meloGold, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showEditNameDialog = false }) {
                            Text("Cancel", color = mutedText)
                        }
                    }
                )
            }

            if (showClearDownloadsDialog) {
                AlertDialog(
                    onDismissRequest = { showClearDownloadsDialog = false },
                    containerColor = DeepSurface,
                    title = {
                        Text(
                            "Delete All Offline Tracks?",
                            color = pureWhite,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            "This will remove all ${downloadedSongsList.size} downloaded songs from your device storage.",
                            color = mutedText
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            downloadedSongsList.toList().forEach { deleteDownloadedSong(it) }
                            showClearDownloadsDialog = false
                            Toast.makeText(context, "Offline downloads removed", Toast.LENGTH_SHORT)
                                .show()
                        }) {
                            Text("Delete All", color = MeloAccent, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showClearDownloadsDialog = false }) {
                            Text("Cancel", color = pureWhite)
                        }
                    }
                )
            }

            if (showLogoutDialog) {
                AlertDialog(
                    onDismissRequest = { showLogoutDialog = false },
                    containerColor = DeepSurface,
                    title = {
                        Text("Log Out of Melo?", color = pureWhite, fontWeight = FontWeight.Bold)
                    },
                    text = {
                        Text(
                            "Your playlists and liked songs are safely backed up in your Cloud Vault. Are you sure you want to log out?",
                            color = mutedText,
                            fontSize = 14.sp
                        )
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showLogoutDialog = false
                                performFullLogout()
                                onBack()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MeloAccent),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Log Out", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showLogoutDialog = false }) {
                            Text("Cancel", color = pureWhite)
                        }
                    }
                )
            }

            if (showSleepTimerSheet) {
                SleepTimerModalSheet(
                    sleepTimer = sleepTimer,
                    onDismiss = { showSleepTimerSheet = false },
                    onVolumeChange = { player.setVolume(it) },
                    onTriggerSleepPause = {
                        userPausedManually = true
                        player.pause()
                    }
                )
            }
        }
    }

    @Composable
    private fun ProfileSettingRow(
        icon: ImageVector,
        iconTint: Color,
        title: String,
        subtitle: String,
        onClick: () -> Unit
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onClick() }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextPure, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(subtitle, color = TextMuted, fontSize = 12.sp)
                }
            }
            Icon(
                Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = TextSubtle,
                modifier = Modifier.size(18.dp)
            )
        }
    }

    @Composable
    private fun ProfileToggleRow(
        icon: ImageVector,
        iconTint: Color,
        title: String,
        subtitle: String,
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onCheckedChange(!checked) }
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = TextPure, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                if (subtitle.isNotBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(subtitle, color = TextMuted, fontSize = 12.sp)
                }
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = VoidBlack,
                    checkedTrackColor = Color(0xFFFFCD01),
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = MeloTheme.colors.cardSurfaceElevated
                )
            )
        }
    }

    // ==========================================
    // MINIMAL, INDUSTRY-GRADE MELO AUTH SCENE
    // ==========================================
    @Composable
    private fun MeloAuthMasterpieceScene(
        onBack: () -> Unit,
        onAuthSuccess: (CloudVaultSnapshot) -> Unit
    ) {
        val context = LocalContext.current
        val density = LocalDensity.current
        val focusManager = LocalFocusManager.current

        var isSignUp by remember { mutableStateOf(false) }
        var passwordVisible by remember { mutableStateOf(false) }

        var name by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }

        var focusedField by remember { mutableStateOf("") }
        var errorMessage by remember { mutableStateOf<String?>(null) }
        var isSubmitting by remember { mutableStateOf(false) }

        // Exact root coordinates for smooth logo flight between "Sign in to [Logo]" and Top-Right
        var rootOrigin by remember { mutableStateOf(Offset.Zero) }
        var inlineLogoSlotPos by remember { mutableStateOf(Offset.Zero) }
        var topRightLogoSlotPos by remember { mutableStateOf(Offset.Zero) }

        val bgVoid = MeloTheme.colors.voidBg
        val fieldSurface = MeloTheme.colors.cardSurface
        val fieldBorder = MeloTheme.colors.border
        val meloGold = MeloTheme.accentGold
        val darkInk = Color(0xFF0B0B0E)
        val mutedText = MeloTheme.colors.textMuted
        val pureWhite = MeloTheme.colors.textPure

        fun submitForm() {
            focusManager.clearFocus()
            errorMessage = null

            val cleanName = name.trim()
            val cleanEmail = email.trim()

            if (isSignUp && cleanName.isBlank()) {
                errorMessage = "Enter your name."
                return
            }
            if (cleanEmail.isBlank() || !android.util.Patterns.EMAIL_ADDRESS.matcher(cleanEmail)
                    .matches()
            ) {
                errorMessage = "Enter a valid email address."
                return
            }
            if (password.length < 6) {
                errorMessage = "Password must be at least 6 characters."
                return
            }
            if (isSignUp && password != confirmPassword) {
                errorMessage = "Passwords do not match."
                return
            }

            isSubmitting = true
            val currentLocalSnapshot = CloudVaultSnapshot(
                displayName = cleanName.ifBlank { userProfileName.orEmpty() },
                likedSongs = likedSongsList.toList(),
                playlists = userPlaylists.toList(),
                recentSongs = recentlyPlayedList.toList(),
                savedQueue = currentQueue.take(40).toList()
            )

            lifecycleScope.launch {
                val result = if (isSignUp) {
                    supabaseSync.signUp(cleanEmail, password, cleanName, currentLocalSnapshot)
                } else {
                    supabaseSync.signIn(cleanEmail, password, currentLocalSnapshot)
                }
                isSubmitting = false
                when (result) {
                    is AuthResult.Success -> {
                        onAuthSuccess(result.vault ?: currentLocalSnapshot)
                    }

                    is AuthResult.Error -> {
                        errorMessage = result.message
                    }
                }
            }
        }

        val targetLogoPos = if (isSignUp) topRightLogoSlotPos else inlineLogoSlotPos
        val animatedLogoPos by animateOffsetAsState(
            targetValue = targetLogoPos,
            animationSpec = spring(
                dampingRatio = 0.82f,
                stiffness = 300f
            ),
            label = "melo_logo_pos"
        )
        val animatedLogoWidth by animateDpAsState(
            targetValue = if (isSignUp) 68.dp else 74.dp,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 300f),
            label = "melo_logo_w"
        )
        val animatedLogoHeight by animateDpAsState(
            targetValue = if (isSignUp) 36.dp else 38.dp,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = 300f),
            label = "melo_logo_h"
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(bgVoid)
                .onGloballyPositioned { rootOrigin = it.positionInRoot() }
                .pointerInput(Unit) { detectTapGestures { focusManager.clearFocus() } }
        ) {
            // Subtle, ultra-clean ambient top spotlight
            // Subtle, ultra-clean ambient top spotlight
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .blur(80.dp)
            ) {
                drawCircle(
                    brush = Brush.radialGradient(
                        0.0f to meloGold.copy(alpha = 0.14f),
                        0.7f to Color.Transparent,
                        center = Offset(size.width / 2f, 0f),
                        radius = size.width / 1.4f
                    ),
                    radius = size.width / 1.4f,
                    center = Offset(size.width / 2f, 0f)
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .imePadding(),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 1. Top Bar (Back on Top-Left, Invisible Anchor Slot on Top-Right for Create Account)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MeloTheme.colors.glassSurface)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = pureWhite,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Top-Right target anchor slot (where logo glides when isSignUp == true)
                        Box(
                            modifier = Modifier
                                .size(width = 68.dp, height = 36.dp)
                                .onGloballyPositioned { coords ->
                                    topRightLogoSlotPos = coords.positionInRoot() - rootOrigin
                                }
                        )
                    }
                    Spacer(Modifier.height(38.dp))
                }

                // 2. Smooth Animated Heading + Inline Logo Slot
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.animation.AnimatedContent(
                            targetState = isSignUp,
                            transitionSpec = {
                                (fadeIn(tween(260)) + slideInVertically(tween(260)) { it / 3 })
                                    .togetherWith(fadeOut(tween(180)) + slideOutVertically(tween(180)) { -it / 3 })
                            },
                            label = "heading_switch"
                        ) { signUpMode ->
                            if (signUpMode) {
                                Text(
                                    text = "Create your account",
                                    color = pureWhite,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.5).sp
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = "Sign in to",
                                        color = pureWhite,
                                        fontSize = 25.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = (-0.5).sp
                                    )
                                    Spacer(Modifier.width(9.dp))
                                    // Inline target anchor slot right after "Sign in to"
                                    Box(
                                        modifier = Modifier
                                            .size(width = 74.dp, height = 38.dp)
                                            .offset(y = (-1).dp)
                                            .onGloballyPositioned { coords ->
                                                inlineLogoSlotPos =
                                                    coords.positionInRoot() - rootOrigin
                                            }
                                    )
                                }
                            }
                        }
                    }
                    // Generous breathing room between Heading and Continue with Google
                    Spacer(Modifier.height(44.dp))
                }

                // 3. Official Google Sign-In Button + Minimal Divider
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MeloTheme.colors.cardSurfaceElevated)
                            .clickable {
                                runCatching {
                                    val oauthUrl = supabaseSync.getGoogleOAuthUrl()
                                    val browserIntent =
                                        Intent(Intent.ACTION_VIEW, Uri.parse(oauthUrl))
                                    context.startActivity(browserIntent)
                                }.onFailure {
                                    Toast.makeText(
                                        context,
                                        "Unable to open browser for Google Sign-In.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OfficialGoogleLogo(modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Continue with Google",
                            color = pureWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = fieldBorder)
                        Text(
                            text = "or",
                            color = mutedText,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 14.dp)
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = fieldBorder)
                    }

                    Spacer(Modifier.height(24.dp))
                }

                // 4. Minimal Input Fields with Smooth Spring Expansion
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(
                                animationSpec = spring(
                                    dampingRatio = 0.85f,
                                    stiffness = 320f
                                )
                            )
                    ) {
                        AnimatedVisibility(
                            visible = isSignUp,
                            enter = expandVertically(
                                tween(
                                    280,
                                    easing = FastOutSlowInEasing
                                )
                            ) + fadeIn(tween(240)),
                            exit = shrinkVertically(
                                tween(
                                    240,
                                    easing = FastOutSlowInEasing
                                )
                            ) + fadeOut(tween(180))
                        ) {
                            Column {
                                MinimalAuthField(
                                    label = "Name",
                                    value = name,
                                    onValueChange = { name = it; errorMessage = null },
                                    placeholder = "Your name",
                                    isFocused = focusedField == "name",
                                    fieldSurface = fieldSurface,
                                    fieldBorder = fieldBorder,
                                    accentColor = meloGold,
                                    textColor = pureWhite,
                                    mutedColor = mutedText,
                                    onFocusChange = { if (it) focusedField = "name" }
                                )
                                Spacer(Modifier.height(14.dp))
                            }
                        }

                        MinimalAuthField(
                            label = "Email",
                            value = email,
                            onValueChange = { email = it; errorMessage = null },
                            placeholder = "name@example.com",
                            isFocused = focusedField == "email",
                            fieldSurface = fieldSurface,
                            fieldBorder = fieldBorder,
                            accentColor = meloGold,
                            textColor = pureWhite,
                            mutedColor = mutedText,
                            onFocusChange = { if (it) focusedField = "email" }
                        )

                        Spacer(Modifier.height(14.dp))

                        MinimalAuthField(
                            label = "Password",
                            value = password,
                            onValueChange = { password = it; errorMessage = null },
                            placeholder = "••••••••",
                            isPassword = true,
                            passwordVisible = passwordVisible,
                            onTogglePassword = { passwordVisible = !passwordVisible },
                            isFocused = focusedField == "password",
                            fieldSurface = fieldSurface,
                            fieldBorder = fieldBorder,
                            accentColor = meloGold,
                            textColor = pureWhite,
                            mutedColor = mutedText,
                            onFocusChange = { if (it) focusedField = "password" }
                        )

                        AnimatedVisibility(
                            visible = isSignUp,
                            enter = expandVertically(
                                tween(
                                    280,
                                    easing = FastOutSlowInEasing
                                )
                            ) + fadeIn(tween(240)),
                            exit = shrinkVertically(
                                tween(
                                    240,
                                    easing = FastOutSlowInEasing
                                )
                            ) + fadeOut(tween(180))
                        ) {
                            Column {
                                Spacer(Modifier.height(14.dp))
                                MinimalAuthField(
                                    label = "Confirm password",
                                    value = confirmPassword,
                                    onValueChange = { confirmPassword = it; errorMessage = null },
                                    placeholder = "••••••••",
                                    isPassword = true,
                                    passwordVisible = passwordVisible,
                                    onTogglePassword = null,
                                    isFocused = focusedField == "confirm",
                                    fieldSurface = fieldSurface,
                                    fieldBorder = fieldBorder,
                                    accentColor = meloGold,
                                    textColor = pureWhite,
                                    mutedColor = mutedText,
                                    onFocusChange = { if (it) focusedField = "confirm" }
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = !isSignUp,
                            enter = expandVertically(tween(220)) + fadeIn(tween(220)),
                            exit = shrinkVertically(tween(180)) + fadeOut(tween(150))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                Text(
                                    text = "Forgot password?",
                                    color = mutedText,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.clickable {
                                        val cleanEmail = email.trim()
                                        if (cleanEmail.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(
                                                cleanEmail
                                            ).matches()
                                        ) {
                                            errorMessage = "Enter your email address first."
                                            return@clickable
                                        }
                                        lifecycleScope.launch {
                                            when (val res =
                                                supabaseSync.sendPasswordReset(cleanEmail)) {
                                                is AuthResult.Success -> {
                                                    Toast.makeText(
                                                        context,
                                                        "Reset link sent to $cleanEmail",
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }

                                                is AuthResult.Error -> errorMessage = res.message
                                            }
                                        }
                                    }
                                )
                            }
                        }

                        AnimatedVisibility(visible = errorMessage != null) {
                            Text(
                                text = errorMessage.orEmpty(),
                                color = Color(0xFFFF5252),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(top = 12.dp)
                            )
                        }

                        Spacer(Modifier.height(24.dp))

                        // Primary Action Button
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(meloGold)
                                .clickable(enabled = !isSubmitting) { submitForm() },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSubmitting) {
                                CircularProgressIndicator(
                                    color = darkInk,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = if (isSignUp) "Create account" else "Sign in",
                                    color = darkInk,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 5. Minimal Bottom Mode Switcher + Properly Spaced "7V LABS" Footer
                item {
                    Spacer(Modifier.height(24.dp))
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                isSignUp = !isSignUp
                                errorMessage = null
                            }
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = if (isSignUp) "Already have an account? " else "Don't have an account? ",
                            color = mutedText,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (isSignUp) "Sign in" else "Create account",
                            color = meloGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(if (isSignUp) 48.dp else 84.dp))

                    Text(
                        text = "7V LABS",
                        color = mutedText.copy(alpha = 0.45f),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 3.5.sp
                    )

                    Spacer(Modifier.height(28.dp))
                }
            }

            // Floating Animated Melo Logo that physically glides between "Sign in to [Melo]" and Top-Right
            if (inlineLogoSlotPos != Offset.Zero || topRightLogoSlotPos != Offset.Zero) {
                Icon(
                    painter = painterResource(id = when (MeloTheme.specialTheme) { MeloSpecialTheme.SAKURA -> com.melomusic.app.R.drawable.ic_melo_logo_sakura; MeloSpecialTheme.SPIDEY -> com.melomusic.app.R.drawable.ic_melo_logo_spidey; MeloSpecialTheme.NONE -> com.melomusic.app.R.drawable.ic_melo_logo }),
                    contentDescription = "Melo Music",
                    tint = Color.Unspecified,
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                x = animatedLogoPos.x.roundToInt(),
                                y = animatedLogoPos.y.roundToInt()
                            )
                        }
                        .size(width = animatedLogoWidth, height = animatedLogoHeight)
                )
            }
        }
    }

    @Composable
    private fun MinimalAuthField(
        label: String,
        value: String,
        onValueChange: (String) -> Unit,
        placeholder: String,
        isPassword: Boolean = false,
        passwordVisible: Boolean = false,
        onTogglePassword: (() -> Unit)? = null,
        isFocused: Boolean,
        fieldSurface: Color,
        fieldBorder: Color,
        accentColor: Color,
        textColor: Color,
        mutedColor: Color,
        onFocusChange: (Boolean) -> Unit
    ) {
        val visualTransformation = if (isPassword && !passwordVisible) {
            androidx.compose.ui.text.input.PasswordVisualTransformation()
        } else {
            androidx.compose.ui.text.input.VisualTransformation.None
        }

        Column(Modifier.fillMaxWidth()) {
            Text(
                text = label,
                color = if (isFocused) textColor else mutedTextColor(mutedColor),
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(fieldSurface)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = true,
                        visualTransformation = visualTransformation,
                        textStyle = TextStyle(
                            color = textColor,
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Normal
                        ),
                        cursorBrush = SolidColor(accentColor),
                        modifier = Modifier
                            .weight(1f)
                            .onFocusChanged { onFocusChange(it.isFocused) },
                        decorationBox = { inner ->
                            if (value.isEmpty()) {
                                Text(
                                    placeholder,
                                    color = mutedColor.copy(alpha = 0.45f),
                                    fontSize = 14.sp
                                )
                            } else {
                                inner()
                            }
                        }
                    )
                    if (isPassword && onTogglePassword != null) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (passwordVisible) "Hide" else "Show",
                            color = mutedColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.clickable { onTogglePassword() }
                        )
                    }
                }
            }
        }
    }

    private fun mutedTextColor(c: Color) = c

    // Official 4-Color Vector Google "G" Logo
    @Composable
    private fun OfficialGoogleLogo(modifier: Modifier = Modifier) {
        Canvas(modifier = modifier) {
            val w = size.width
            val h = size.height
            val stroke = w * 0.20f
            val inset = stroke / 2f
            val arcSize = androidx.compose.ui.geometry.Size(w - stroke, h - stroke)
            val topLeft = Offset(inset, inset)

            // Red Top Arc
            drawArc(
                color = Color(0xFFEA4335),
                startAngle = -145f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            // Yellow Left Arc
            drawArc(
                color = Color(0xFFFBBC05),
                startAngle = 145f,
                sweepAngle = 70f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            // Green Bottom Arc
            drawArc(
                color = Color(0xFF34A853),
                startAngle = 45f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            // Blue Right Arc + Horizontal Bar
            drawArc(
                color = Color(0xFF4285F4),
                startAngle = -12f,
                sweepAngle = 58f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Butt)
            )
            drawRect(
                color = Color(0xFF4285F4),
                topLeft = Offset(w * 0.50f, h * 0.41f),
                size = androidx.compose.ui.geometry.Size(w * 0.46f, stroke * 0.92f)
            )
        }
    }

    @Composable
    private fun CreatePlaylistScene(onBack: () -> Unit, onCreate: (String, String) -> Unit) {
        var name by remember { mutableStateOf("") }
        var selectedCoverUrl by remember { mutableStateOf(PRESET_COVERS[0]) }

        val photoPicker =
            rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                if (uri != null) selectedCoverUrl = uri.toString()
            }

        Column(
            Modifier.fillMaxSize().padding(horizontal = 24.dp).padding(
                top = WindowInsets.statusBars.asPaddingValues().calculateTopPadding() + 16.dp
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = TextPure
                    )
                }
                Text(
                    "Create New Playlist",
                    fontSize = 20.sp,
                    color = TextPure,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(28.dp))

            Box(
                Modifier
                    .size(190.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(GlassSurface)
                    .align(Alignment.CenterHorizontally)
                    .clickable { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = selectedCoverUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(Modifier.height(18.dp))
            Text(
                "Choose from 7 Artworks or Upload Custom",
                fontSize = 12.sp,
                color = TextMuted,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            Spacer(Modifier.height(12.dp))

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    Box(
                        Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(GlassSurface)
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.AddPhotoAlternate,
                            contentDescription = "Upload",
                            tint = Color(0xFFFFD54F)
                        )
                    }
                }
                items(PRESET_COVERS) { preset ->
                    val isChosen = selectedCoverUrl == preset
                    Box(
                        Modifier
                            .size(62.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedCoverUrl = preset }
                    ) {
                        AsyncImage(
                            model = preset,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (isChosen) {
                            Box(
                                Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = Color(0xFFFFD54F),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(26.dp))
            BasicTextField(
                value = name,
                onValueChange = { name = it },
                textStyle = TextStyle(
                    color = TextPure,
                    fontSize = 20.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                ),
                singleLine = true,
                cursorBrush = SolidColor(Color(0xFFFFD54F)),
                modifier = Modifier.fillMaxWidth()
                    .background(DeepSurface, RoundedCornerShape(16.dp)).padding(18.dp),
                decorationBox = { inner ->
                    if (name.isEmpty()) Text(
                        "Title",
                        color = TextMuted,
                        fontSize = 20.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    ) else inner()
                }
            )
            Spacer(Modifier.height(28.dp))
            Button(
                onClick = { if (name.isNotBlank()) onCreate(name.trim(), selectedCoverUrl) },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD54F)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("DONE", color = Color(0xFF0B0B10), fontWeight = FontWeight.Black, letterSpacing = 1.sp)
            }
        }
    }

    // ==========================================
    // PLAYLIST DETAIL SCENE (Snapshot-Safe)
    // ==========================================
    @Composable
    private fun PlaylistDetailScene(
        playlist: UserPlaylist,
        onPlay: (Song, List<Song>) -> Unit,
        onDelete: () -> Unit,
        onUpdatePlaylist: (String, String, List<Song>) -> Unit,
        onBack: () -> Unit,
        repo: JioSaavnRepository
    ) {
        val context = LocalContext.current
        val initialDominant = DeepSurface
        var dominantColor by remember { mutableStateOf(initialDominant) }
        val smoothDominant by animateColorAsState(dominantColor, tween(600), label = "pl_color")

        var showMenu by remember { mutableStateOf(false) }
        var showEditSheet by remember { mutableStateOf(false) }
        var editName by remember(playlist.name) { mutableStateOf(playlist.name) }
        var editCover by remember(playlist.coverUrl) { mutableStateOf(playlist.coverUrl) }

        var showAddSongsSheet by remember { mutableStateOf(false) }
        var searchSongQuery by remember { mutableStateOf("") }
        var searchSongResults by remember { mutableStateOf<List<Song>>(emptyList()) }

        var showRemoveSongsSheet by remember { mutableStateOf(false) }
        val selectedSongsToRemove = remember { mutableStateListOf<Song>() }
        var showRemoveConfirmation by remember { mutableStateOf(false) }
        var showDeleteConfirmation by remember { mutableStateOf(false) }

        val photoPicker =
            rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
                if (uri != null) editCover = uri.toString()
            }

        LaunchedEffect(playlist.coverUrl) {
            if (playlist.coverUrl.isNotBlank()) {
                val (color, _) = extractDominantColorAndBitmap(context, playlist.coverUrl)
                dominantColor = color
            }
        }

        Box(Modifier.fillMaxSize().background(smoothDominant)) {
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.fillMaxWidth().height(360.dp)) {
                    AsyncImage(
                        model = playlist.coverUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colorStops = arrayOf(
                                        0.0f to Color.Transparent,
                                        0.35f to Color.Transparent,
                                        0.65f to smoothDominant.copy(alpha = 0.55f),
                                        0.85f to smoothDominant.copy(alpha = 0.88f),
                                        1.0f to smoothDominant
                                    )
                                )
                            )
                    )
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                top = WindowInsets.statusBars.asPaddingValues()
                                    .calculateTopPadding() + 12.dp,
                                start = 16.dp,
                                end = 16.dp
                            ),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                tint = TextPure,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                Icons.Rounded.MoreVert,
                                contentDescription = "Options",
                                tint = TextPure,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Row(
                        Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                playlist.name,
                                fontSize = 34.sp,
                                color = TextPure,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "${playlist.songs.size} Frequencies",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        if (playlist.songs.isNotEmpty()) {
                            FloatingActionButton(
                                onClick = { onPlay(playlist.songs.first(), playlist.songs) },
                                containerColor = Color(0xFFFFD54F),
                                contentColor = VoidBlack,
                                shape = CircleShape
                            ) {
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = "Play All",
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }
                    }
                }

                LazyColumn(
                    Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 16.dp, bottom = 140.dp)
                ) {
                    if (playlist.songs.isEmpty()) {
                        item {
                            Box(
                                Modifier.fillMaxWidth().padding(top = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                TextButton(onClick = { showAddSongsSheet = true }) {
                                    Icon(
                                        Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD54F)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Tap to add frequencies to this collection",
                                        color = Color(0xFFFFD54F)
                                    )
                                }
                            }
                        }
                    }
                    items(playlist.songs, key = { it.id }) { song ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.Black.copy(alpha = 0.28f))
                                .clickable { onPlay(song, playlist.songs) }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = song.thumbnailUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.width(16.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    song.title,
                                    fontSize = 15.sp,
                                    color = TextPure,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1
                                )
                                Text(
                                    text = song.artist,
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.75f),
                                    maxLines = 1,
                                    modifier = Modifier.combinedClickable(
                                        onClick = { onPlay(song, playlist.songs) },
                                        onLongClick = { startArtistRadio(song.artist) }
                                    )
                                )
                            }
                            DownloadStateIcon(
                                progress = downloadProgressMap[song.id]
                                    ?: (if (downloadedSongsList.any { it.id == song.id }) -1f else 0f),
                                onClick = { downloadSongInternally(song) }
                            )
                        }
                    }
                }
            }

            if (showMenu) {
                ModalBottomSheet(
                    onDismissRequest = { showMenu = false },
                    containerColor = DeepSurface
                ) {
                    Column(Modifier.fillMaxWidth().padding(24.dp).padding(bottom = 32.dp)) {
                        Text(
                            playlist.name,
                            fontSize = 20.sp,
                            color = TextPure,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            maxLines = 1
                        )
                        Spacer(Modifier.height(18.dp))
                        ListItem(
                            headlineContent = { Text("Edit Playlist", color = TextPure) },
                            leadingContent = {
                                Icon(
                                    Icons.Rounded.Edit,
                                    tint = Color(0xFF00E5FF),
                                    contentDescription = null
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable {
                                showMenu = false
                                editName = playlist.name
                                editCover = playlist.coverUrl
                                showEditSheet = true
                            }
                        )
                        ListItem(
                            headlineContent = { Text("Add Songs", color = TextPure) },
                            leadingContent = {
                                Icon(
                                    Icons.Rounded.Add,
                                    tint = Color(0xFFFFD54F),
                                    contentDescription = null
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable {
                                showMenu = false
                                searchSongQuery = ""
                                searchSongResults = emptyList()
                                showAddSongsSheet = true
                            }
                        )
                        if (playlist.songs.isNotEmpty()) {
                            ListItem(
                                headlineContent = { Text("Remove Songs", color = TextPure) },
                                leadingContent = {
                                    Icon(
                                        Icons.Rounded.PlaylistRemove,
                                        tint = Color(0xFFFFB74D),
                                        contentDescription = null
                                    )
                                },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable {
                                    showMenu = false
                                    selectedSongsToRemove.clear()
                                    showRemoveSongsSheet = true
                                }
                            )
                        }
                        ListItem(
                            headlineContent = {
                                Text(
                                    "Delete Whole Playlist",
                                    color = MeloAccent,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            leadingContent = {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    tint = MeloAccent,
                                    contentDescription = null
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clip(RoundedCornerShape(14.dp)).clickable {
                                showMenu = false
                                showDeleteConfirmation = true
                            }
                        )
                    }
                }
            }

            if (showEditSheet) {
                val editSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { showEditSheet = false },
                    sheetState = editSheetState,
                    containerColor = DeepSurface
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = 24.dp)
                            .padding(top = 8.dp, bottom = 28.dp)
                    ) {
                        Text(
                            "Edit Playlist",
                            fontSize = 22.sp,
                            color = TextPure,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                        Spacer(Modifier.height(18.dp))
                        Box(
                            Modifier
                                .size(130.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(GlassSurface)
                                .align(Alignment.CenterHorizontally)
                                .clickable {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = editCover,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                Box(
                                    Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(GlassSurface)
                                        .clickable {
                                            photoPicker.launch(
                                                PickVisualMediaRequest(
                                                    ActivityResultContracts.PickVisualMedia.ImageOnly
                                                )
                                            )
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD54F),
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            items(PRESET_COVERS) { preset ->
                                Box(
                                    Modifier
                                        .size(50.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { editCover = preset }
                                ) {
                                    AsyncImage(
                                        model = preset,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                    if (editCover == preset) {
                                        Box(
                                            Modifier
                                                .fillMaxSize()
                                                .background(Color.Black.copy(alpha = 0.35f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = "Selected",
                                                tint = Color(0xFFFFD54F),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(18.dp))
                        BasicTextField(
                            value = editName,
                            onValueChange = { editName = it },
                            textStyle = TextStyle(
                                color = TextPure,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            singleLine = true,
                            cursorBrush = SolidColor(Color(0xFFFFD54F)),
                            modifier = Modifier.fillMaxWidth()
                                .background(VoidBlack, RoundedCornerShape(14.dp))
                                .padding(14.dp)
                        )
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = {
                                if (editName.isNotBlank()) {
                                    onUpdatePlaylist(editName.trim(), editCover, playlist.songs)
                                    showEditSheet = false
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD54F)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("SAVE CHANGES", color = VoidBlack, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            if (showAddSongsSheet) {
                val addSongsSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                val hasResults = searchSongResults.isNotEmpty()
                val sheetHeightFraction by animateFloatAsState(
                    targetValue = if (hasResults) 1f else 0.72f,
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = 320f),
                    label = "add_songs_sheet_height"
                )

                LaunchedEffect(searchSongQuery) {
                    val q = searchSongQuery.trim()
                    if (q.length > 2) {
                        delay(300)
                        searchSongResults = repo.searchSongsUnified(q)
                    } else {
                        searchSongResults = emptyList()
                    }
                }

                LaunchedEffect(hasResults) {
                    if (hasResults) {
                        addSongsSheetState.expand()
                    }
                }

                ModalBottomSheet(
                    onDismissRequest = { showAddSongsSheet = false },
                    sheetState = addSongsSheetState,
                    containerColor = DeepSurface
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(sheetHeightFraction)
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text(
                            "Add Songs to Playlist",
                            fontSize = 22.sp,
                            color = TextPure,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                        Spacer(Modifier.height(16.dp))
                        BasicTextField(
                            value = searchSongQuery,
                            onValueChange = { searchSongQuery = it },
                            textStyle = TextStyle(color = TextPure, fontSize = 15.sp),
                            singleLine = true,
                            cursorBrush = SolidColor(Color(0xFF00E5FF)),
                            modifier = Modifier.fillMaxWidth()
                                .background(VoidBlack, RoundedCornerShape(14.dp))
                                .padding(14.dp),
                            decorationBox = { inner ->
                                if (searchSongQuery.isEmpty()) Text(
                                    "Search tracks or artists...",
                                    color = TextMuted,
                                    fontSize = 14.sp
                                ) else inner()
                            }
                        )
                        Spacer(Modifier.height(16.dp))
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(searchSongResults, key = { it.id }) { song ->
                                val alreadyAdded = playlist.songs.any { it.id == song.id }
                                Row(
                                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                        .background(VoidBlack).padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AsyncImage(
                                        model = song.thumbnailUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            song.title,
                                            color = TextPure,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        Text(
                                            song.artist,
                                            color = TextMuted,
                                            fontSize = 12.sp,
                                            maxLines = 1
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (!alreadyAdded) {
                                                val updated = playlist.songs.toMutableList()
                                                    .apply { add(song) }
                                                val cover =
                                                    playlist.coverUrl.ifBlank { song.thumbnailUrl }
                                                onUpdatePlaylist(playlist.name, cover, updated)
                                            }
                                        }
                                    ) {
                                        Icon(
                                            if (alreadyAdded) Icons.Rounded.Check else Icons.Rounded.Add,
                                            contentDescription = null,
                                            tint = if (alreadyAdded) Color(0xFF00E676) else Color(
                                                0xFFFFD54F
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showRemoveSongsSheet) {
                ModalBottomSheet(
                    onDismissRequest = { showRemoveSongsSheet = false },
                    containerColor = DeepSurface
                ) {
                    Column(Modifier.fillMaxWidth().fillMaxHeight(0.85f).padding(20.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Select Songs to Remove",
                                fontSize = 20.sp,
                                color = TextPure,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                            TextButton(
                                onClick = {
                                    if (selectedSongsToRemove.isNotEmpty()) showRemoveConfirmation =
                                        true
                                },
                                enabled = selectedSongsToRemove.isNotEmpty()
                            ) {
                                Text(
                                    "Remove (${selectedSongsToRemove.size})",
                                    color = if (selectedSongsToRemove.isNotEmpty()) MeloAccent else TextSubtle,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(playlist.songs, key = { it.id }) { song ->
                                val isSelected = selectedSongsToRemove.any { it.id == song.id }
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isSelected) Color(0x33FF5252) else VoidBlack)
                                        .clickable {
                                            if (isSelected) selectedSongsToRemove.removeAll { it.id == song.id }
                                            else selectedSongsToRemove.add(song)
                                        }
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = isSelected,
                                        onCheckedChange = { checked ->
                                            if (checked) selectedSongsToRemove.add(song)
                                            else selectedSongsToRemove.removeAll { it.id == song.id }
                                        },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = MeloAccent,
                                            uncheckedColor = TextMuted
                                        )
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    AsyncImage(
                                        model = song.thumbnailUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(44.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            song.title,
                                            color = TextPure,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1
                                        )
                                        Text(
                                            song.artist,
                                            color = TextMuted,
                                            fontSize = 12.sp,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showRemoveConfirmation) {
                AlertDialog(
                    onDismissRequest = { showRemoveConfirmation = false },
                    title = {
                        Text(
                            "Remove Songs?",
                            color = TextPure,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            "Are you sure you want to remove ${selectedSongsToRemove.size} song(s) from '${playlist.name}'?",
                            color = TextMuted
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            val removeIds = selectedSongsToRemove.map { it.id }.toSet()
                            val remaining = playlist.songs.filterNot { it.id in removeIds }
                            onUpdatePlaylist(playlist.name, playlist.coverUrl, remaining)
                            showRemoveConfirmation = false
                            showRemoveSongsSheet = false
                        }) { Text("Remove", color = MeloAccent, fontWeight = FontWeight.Bold) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRemoveConfirmation = false }) {
                            Text(
                                "Cancel",
                                color = TextPure
                            )
                        }
                    },
                    containerColor = DeepSurface
                )
            }

            if (showDeleteConfirmation) {
                AlertDialog(
                    onDismissRequest = { showDeleteConfirmation = false },
                    title = {
                        Text(
                            "Delete Playlist?",
                            color = TextPure,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            "Are you sure you want to delete '${playlist.name}'? All collected frequencies will be erased.",
                            color = TextMuted
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            showDeleteConfirmation = false
                            onDelete()
                        }) { Text("Delete", color = MeloAccent, fontWeight = FontWeight.Bold) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showDeleteConfirmation = false }) {
                            Text(
                                "Cancel",
                                color = TextPure
                            )
                        }
                    },
                    containerColor = DeepSurface
                )
            }
        }
    }

    @Composable
    private fun SongCollectionDetailScene(
        title: String,
        accentColor: Color,
        bgColorTop: Color,
        songs: List<Song>,
        onPlay: (Song, List<Song>) -> Unit,
        onBack: () -> Unit
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            if (MeloTheme.isLight) accentColor.copy(alpha = 0.24f) else bgColorTop,
                            if (MeloTheme.isLight) accentColor.copy(alpha = 0.10f) else bgColorTop.copy(alpha = 0.55f),
                            VoidBlack
                        )
                    )
                )
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .padding(
                        top = WindowInsets.statusBars.asPaddingValues()
                            .calculateTopPadding() + 16.dp
                    )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(40.dp).clip(CircleShape)
                            .background(if (MeloTheme.isLight) Color(0xCCFFFFFF) else Color.White.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = TextPure
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        title,
                        fontSize = 24.sp,
                        color = TextPure,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "${songs.size} tracks available",
                    color = TextMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 52.dp)
                )
                Spacer(Modifier.height(24.dp))
                if (songs.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No frequencies collected yet.", color = TextMuted, fontSize = 15.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 120.dp)
                    ) {
                        items(songs, key = { it.id }) { song ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (MeloTheme.isLight) Color(0xE8FFFFFF) else bgColorTop.copy(alpha = 0.35f))
                                    .clickable { onPlay(song, songs) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = song.thumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(50.dp).clip(RoundedCornerShape(14.dp))
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        song.title,
                                        fontSize = 15.sp,
                                        color = TextPure,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = song.artist,
                                        fontSize = 12.sp,
                                        color = TextMuted,
                                        maxLines = 1,
                                        modifier = Modifier.combinedClickable(
                                            onClick = { onPlay(song, songs) },
                                            onLongClick = { startArtistRadio(song.artist) }
                                        )
                                    )
                                }
                                DownloadStateIcon(
                                    progress = downloadProgressMap[song.id]
                                        ?: (if (downloadedSongsList.any { it.id == song.id }) -1f else 0f),
                                    onClick = { downloadSongInternally(song) }
                                )
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = accentColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun DownloadsDetailScene(
        songs: List<Song>,
        onPlay: (Song, List<Song>) -> Unit,
        onDelete: (Song) -> Unit,
        onBack: () -> Unit
    ) {
        var songToDelete by remember { mutableStateOf<Song?>(null) }
        val emeraldTop = Color(0xFF004D40)
        val emeraldAccent = Color(0xFF00E676)

        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            if (MeloTheme.isLight) emeraldAccent.copy(alpha = 0.24f) else emeraldTop,
                            if (MeloTheme.isLight) emeraldAccent.copy(alpha = 0.10f) else emeraldTop.copy(alpha = 0.55f),
                            VoidBlack
                        )
                    )
                )
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .padding(
                        top = WindowInsets.statusBars.asPaddingValues()
                            .calculateTopPadding() + 16.dp
                    )
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.size(40.dp).clip(CircleShape)
                            .background(if (MeloTheme.isLight) Color(0xCCFFFFFF) else Color.White.copy(alpha = 0.15f))
                    ) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = TextPure
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Offline Downloads",
                        fontSize = 24.sp,
                        color = TextPure,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "${songs.size} offline tracks stored in sanctuary",
                    color = TextMuted,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 52.dp)
                )
                Spacer(Modifier.height(24.dp))
                if (songs.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No offline downloads yet.", color = TextMuted, fontSize = 15.sp)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 120.dp)
                    ) {
                        items(songs, key = { it.id }) { song ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (MeloTheme.isLight) Color(0xE8FFFFFF) else emeraldTop.copy(alpha = 0.35f))
                                    .clickable { onPlay(song, songs) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = song.thumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(50.dp).clip(RoundedCornerShape(14.dp))
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        song.title,
                                        fontSize = 15.sp,
                                        color = TextPure,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        song.artist,
                                        fontSize = 12.sp,
                                        color = TextMuted,
                                        maxLines = 1
                                    )
                                }
                                IconButton(onClick = { songToDelete = song }) {
                                    Icon(
                                        Icons.Rounded.DeleteOutline,
                                        contentDescription = "Delete Download",
                                        tint = MeloAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (songToDelete != null) {
                AlertDialog(
                    onDismissRequest = { songToDelete = null },
                    title = {
                        Text(
                            "Delete Download?",
                            color = TextPure,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    text = {
                        Text(
                            "Are you sure you want to remove '${songToDelete!!.title}' from offline storage?",
                            color = TextMuted
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { onDelete(songToDelete!!); songToDelete = null }) {
                            Text("Delete", color = MeloAccent, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { songToDelete = null }) {
                            Text(
                                "Cancel",
                                color = TextPure
                            )
                        }
                    },
                    containerColor = DeepSurface
                )
            }
        }
    }

    // ==========================================
    // IMMERSIVE FULL-SCREEN PLAYER (Recomposition-Isolated)
    // ==========================================
    // ==========================================
    // IMMERSIVE FULL-SCREEN PLAYER (Spatial Morphing Player <-> Lyrics)
    // ==========================================
    @Composable
    private fun ImmersivePlayerScene(
        song: Song,
        artworkColor: Color,
        secondaryColor: Color,
        isPlaying: Boolean,
        isBuffering: Boolean,
        currentPositionProvider: () -> Float,
        totalDurationProvider: () -> Float,
        isLiked: Boolean,
        queue: List<Song>,
        currentQueueIndex: Int,
        playlists: List<UserPlaylist>,
        playMode: Int,
        downloadProgress: Float,
        onDownloadClick: () -> Unit,
        onLikeToggle: () -> Unit,
        onAddToPlaylist: (UserPlaylist) -> Unit,
        onPlayQueueSong: (Song) -> Unit,
        onRemoveFromQueue: (Song) -> Unit,
        onCollapse: () -> Unit,
        onTogglePlay: () -> Unit,
        onNext: () -> Unit,
        onPrev: () -> Unit,
        onTogglePlayMode: () -> Unit,
        onSeek: (Float) -> Unit,
        onUserSeekingChange: (Boolean) -> Unit,
        onEnterCinematic: () -> Unit,
        onOpenArtist: (String) -> Unit = {},
        repository: JioSaavnRepository
    ) {
        var lyrics by remember { mutableStateOf<List<LyricLine>>(emptyList()) }
        var artLoadFailed by remember(song.id, song.thumbnailUrl) { mutableStateOf(false) }
        val hasNoCoverArt = song.thumbnailUrl.isBlank() || artLoadFailed
        var activeTab by remember { mutableStateOf("Player") }
        var showMenu by remember { mutableStateOf(false) }
        var showQueue by remember { mutableStateOf(false) }
        var showPlaylistPicker by remember { mutableStateOf(false) }
        var showDetailsDialog by remember { mutableStateOf(false) }
        var showArtistsPopup by remember { mutableStateOf(false) }
        var showSleepTimer by remember { mutableStateOf(false) }
        val sleepState by sleepTimer.state.collectAsState()

        val isLyricsMode = activeTab == "Lyrics"

        BackHandler(enabled = showQueue || isLyricsMode) {
            when {
                showQueue -> showQueue = false
                isLyricsMode -> activeTab = "Player"
            }
        }

        LaunchedEffect(song.id) {
            lyrics = repository.getSyncedLyrics(song)
        }

        // Smooth, 100% interruptible transition progress (0f = Player, 1f = Lyrics)
        val lyricsTransitionProgress by animateFloatAsState(
            targetValue = if (isLyricsMode) 1f else 0f,
            animationSpec = spring(
                dampingRatio = 0.86f,
                stiffness = 290f
            ),
            label = "lyrics_morph_progress"
        )

        val density = LocalDensity.current
        var rootOrigin by remember { mutableStateOf(Offset.Zero) }
        var artSourceRect by remember { mutableStateOf<Rect?>(null) }
        var pillAvatarRect by remember { mutableStateOf<Rect?>(null) }
        val isArtInFlight = !hasNoCoverArt &&
            artSourceRect != null &&
            pillAvatarRect != null &&
            lyricsTransitionProgress > 0.002f &&
            lyricsTransitionProgress < 0.998f

        Box(
            Modifier
                .fillMaxSize()
                .background(VoidBlack)
                .onGloballyPositioned { coords ->
                    rootOrigin = coords.positionInRoot()
                }
                .pointerInput(Unit) { detectTapGestures { } }
        ) {
            // Single shared-element floating cover art flying smoothly between center & pill avatar
            if (isArtInFlight) {
                val src = artSourceRect!!
                val dst = pillAvatarRect!!
                val t = lyricsTransitionProgress.coerceIn(0f, 1f)
                val easedT = FastOutSlowInEasing.transform(t)
                val curLeft = lerp(src.left, dst.left, easedT)
                val curTop = lerp(src.top, dst.top, easedT)
                val curW = lerp(src.width, dst.width, easedT)
                val curH = lerp(src.height, dst.height, easedT)
                val curCorner = androidx.compose.ui.unit.lerp(32.dp, 16.dp, easedT)
                val curShadow = androidx.compose.ui.unit.lerp(42.dp, 0.dp, easedT)

                AsyncImage(
                    model = song.thumbnailUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .zIndex(25f)
                        .offset {
                            IntOffset(
                                x = curLeft.roundToInt(),
                                y = curTop.roundToInt()
                            )
                        }
                        .size(
                            width = with(density) { curW.toDp() },
                            height = with(density) { curH.toDp() }
                        )
                        .shadow(
                            elevation = curShadow,
                            shape = RoundedCornerShape(curCorner),
                            ambientColor = artworkColor,
                            spotColor = artworkColor
                        )
                        .clip(RoundedCornerShape(curCorner))
                )
            }
            val infinite = rememberInfiniteTransition(label = "blob_infinite")
            val offsetX1 by infinite.animateFloat(
                initialValue = -70f,
                targetValue = 70f,
                animationSpec = infiniteRepeatable(
                    animation = tween(7500, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "offsetX1"
            )
            val offsetY1 by infinite.animateFloat(
                initialValue = -75f,
                targetValue = 75f,
                animationSpec = infiniteRepeatable(
                    animation = tween(6500, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "offsetY1"
            )

            val isLightPlayer = MeloTheme.isLight
            // Ambient blobs bloom wider & richer across the whole player canvas
            val auraScale = lerp(1.12f, 1.38f, lyricsTransitionProgress)
            val auraAlpha = if (isLightPlayer) lerp(0.90f, 0.96f, lyricsTransitionProgress) else lerp(0.94f, 1.0f, lyricsTransitionProgress)

            val effectivePrimaryOrb = when {
                hasNoCoverArt && MeloTheme.isSpidey -> Color(0xFFE62429)
                hasNoCoverArt && MeloTheme.isSakura -> Color(0xFFFF8AB5)
                hasNoCoverArt -> Color(0xFF7B4DFF)
                MeloTheme.isSpidey -> androidx.compose.ui.graphics.lerp(artworkColor, Color(0xFFE62429), 0.52f)
                MeloTheme.isSakura -> androidx.compose.ui.graphics.lerp(artworkColor, Color(0xFFFF92BC), 0.45f)
                else -> artworkColor
            }
            val effectiveSecondaryOrb = when {
                hasNoCoverArt && MeloTheme.isSpidey -> Color(0xFF2E7CFF)
                hasNoCoverArt && MeloTheme.isSakura -> Color(0xFFE7B3F7)
                hasNoCoverArt -> Color(0xFFFFC107)
                MeloTheme.isSpidey -> androidx.compose.ui.graphics.lerp(secondaryColor, Color(0xFF1E56D9), 0.52f)
                MeloTheme.isSakura -> androidx.compose.ui.graphics.lerp(secondaryColor, Color(0xFFFFC6DA), 0.48f)
                else -> secondaryColor
            }

            Box(
                Modifier
                    .fillMaxSize()
                    .alpha(auraAlpha)
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val c1 = Offset(
                        x = size.width / 2 + offsetX1,
                        y = size.height * lerp(
                            0.32f,
                            0.24f,
                            lyricsTransitionProgress
                        ) + offsetY1
                    )
                    val r1 = size.width * 1.08f * auraScale
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to effectivePrimaryOrb.copy(alpha = 1.0f),
                            0.42f to effectivePrimaryOrb.copy(alpha = 0.68f),
                            0.74f to effectivePrimaryOrb.copy(alpha = 0.28f),
                            1.0f to Color.Transparent,
                            center = c1,
                            radius = r1
                        ),
                        radius = r1,
                        center = c1
                    )
                    val c2 = Offset(
                        x = size.width / 2 - offsetX1,
                        y = size.height * lerp(
                            0.64f,
                            0.72f,
                            lyricsTransitionProgress
                        ) - offsetY1
                    )
                    val r2 = size.width * 1.04f * auraScale
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to effectiveSecondaryOrb.copy(alpha = 0.98f),
                            0.44f to effectiveSecondaryOrb.copy(alpha = 0.62f),
                            0.76f to effectiveSecondaryOrb.copy(alpha = 0.24f),
                            1.0f to Color.Transparent,
                            center = c2,
                            radius = r2
                        ),
                        radius = r2,
                        center = c2
                    )
                    // Subtle 3rd crown bloom behind top artwork edge
                    val c3 = Offset(
                        x = size.width * 0.28f + offsetX1 * 0.6f,
                        y = size.height * 0.14f
                    )
                    val r3 = size.width * 0.72f
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to effectiveSecondaryOrb.copy(alpha = 0.55f),
                            0.55f to effectivePrimaryOrb.copy(alpha = 0.22f),
                            1.0f to Color.Transparent,
                            center = c3,
                            radius = r3
                        ),
                        radius = r3,
                        center = c3
                    )
                }
            }
            Box(
                Modifier.fillMaxSize().background(
                    Brush.verticalGradient(
                        listOf(
                            VoidBlack.copy(alpha = lerp(0.0f, if (isLightPlayer) 0.08f else 0.16f, lyricsTransitionProgress)),
                            VoidBlack.copy(alpha = lerp(if (isLightPlayer) 0.06f else 0.12f, if (isLightPlayer) 0.18f else 0.34f, lyricsTransitionProgress)),
                            VoidBlack.copy(alpha = if (isLightPlayer) 0.42f else 0.64f)
                        )
                    )
                )
            )

            Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onCollapse) {
                        Icon(
                            Icons.Rounded.KeyboardArrowDown,
                            contentDescription = null,
                            tint = TextPure,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    // Floating Mini Header Pill driven by unified lyricsTransitionProgress (100% interruptible)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                            .graphicsLayer {
                                val pillProgress = ((lyricsTransitionProgress - 0.18f) / 0.82f).coerceIn(0f, 1f)
                                alpha = pillProgress
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50))
                                .background(MeloTheme.colors.glassSurface)
                                .clickable(enabled = lyricsTransitionProgress > 0.5f) {
                                    activeTab = "Player"
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .onGloballyPositioned { coords ->
                                        val b = coords.boundsInRoot()
                                        if (b.width > 0f && b.height > 0f) {
                                            pillAvatarRect = Rect(
                                                left = b.left - rootOrigin.x,
                                                top = b.top - rootOrigin.y,
                                                right = b.right - rootOrigin.x,
                                                bottom = b.bottom - rootOrigin.y
                                            )
                                        }
                                    }
                                    .graphicsLayer {
                                        alpha = if (isArtInFlight) 0f else 1f
                                    }
                            ) {
                                if (hasNoCoverArt) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .background(Color(0xFFFFCD01).copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.MusicNote,
                                            contentDescription = null,
                                            tint = Color(0xFFFFCD01),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                } else {
                                    AsyncImage(
                                        model = song.thumbnailUrl,
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                }
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .graphicsLayer {
                                        val p = ((lyricsTransitionProgress - 0.35f) / 0.65f).coerceIn(0f, 1f)
                                        alpha = p
                                        translationX = (1f - p) * 10.dp.toPx()
                                    }
                            ) {
                                Text(
                                    text = song.title,
                                    color = TextPure,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    modifier = Modifier.basicMarquee()
                                )
                                Text(
                                    text = song.artist,
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .graphicsLayer {
                                        val p = ((lyricsTransitionProgress - 0.42f) / 0.58f).coerceIn(0f, 1f)
                                        alpha = p
                                        val s = lerp(0.75f, 1f, p)
                                        scaleX = s
                                        scaleY = s
                                    }
                                    .clip(CircleShape)
                                    .background(TextPure)
                                    .clickable(enabled = lyricsTransitionProgress > 0.5f) {
                                        onTogglePlay()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = VoidBlack,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DownloadStateIcon(
                            progress = downloadProgress,
                            onClick = onDownloadClick
                        )
                        Spacer(Modifier.width(6.dp))
                        IconButton(onClick = { showMenu = true }) {
                            Icon(
                                Icons.Rounded.MoreHoriz,
                                contentDescription = null,
                                tint = TextPure,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }

                Box(Modifier.weight(1f).fillMaxWidth()) {
                    // LAYER A: Lyrics Viewport (GPU-only transform, 100% interruptible)
                    if (lyricsTransitionProgress > 0.005f) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    alpha = ((lyricsTransitionProgress - 0.12f) / 0.88f).coerceIn(0f, 1f)
                                    translationY = (1f - lyricsTransitionProgress) * 34.dp.toPx()
                                    val s = lerp(0.94f, 1f, lyricsTransitionProgress)
                                    scaleX = s
                                    scaleY = s
                                }
                        ) {
                            SyncedLyricsViewport(
                                song = song,
                                artworkColor = artworkColor,
                                secondaryColor = secondaryColor,
                                lyrics = lyrics,
                                currentPositionProvider = currentPositionProvider,
                                onSeek = onSeek
                            )
                        }
                    }

                    // LAYER B: Player Artwork + Controls (artwork flies upward into pill avatar!)
                    if (lyricsTransitionProgress < 0.995f) {
                        Column(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Box(
                                Modifier.weight(1f).fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!hasNoCoverArt) {
                                    val artScale by animateFloatAsState(
                                        targetValue = if (isPlaying) 1f else 0.88f,
                                        animationSpec = spring(dampingRatio = 0.6f, stiffness = 400f),
                                        label = "art_scale"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(324.dp)
                                            .scale(artScale)
                                            .onGloballyPositioned { coords ->
                                                if (lyricsTransitionProgress < 0.02f) {
                                                    val b = coords.boundsInRoot()
                                                    if (b.width > 0f && b.height > 0f) {
                                                        artSourceRect = Rect(
                                                            left = b.left - rootOrigin.x,
                                                            top = b.top - rootOrigin.y,
                                                            right = b.right - rootOrigin.x,
                                                            bottom = b.bottom - rootOrigin.y
                                                        )
                                                    }
                                                }
                                            }
                                            .graphicsLayer {
                                                alpha = if (isArtInFlight || lyricsTransitionProgress >= 0.998f) 0f else 1f
                                            }
                                    ) {
                                        AsyncImage(
                                            model = song.thumbnailUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            onError = { artLoadFailed = true },
                                            onSuccess = { artLoadFailed = false },
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(32.dp))
                                                .shadow(
                                                    42.dp,
                                                    RoundedCornerShape(32.dp),
                                                    ambientColor = artworkColor,
                                                    spotColor = artworkColor
                                                )
                                        )
                                    }
                                }
                            }

                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 32.dp, vertical = 18.dp)
                                    .graphicsLayer {
                                        alpha = (1f - lyricsTransitionProgress * 1.8f).coerceIn(0f, 1f)
                                        translationY = lyricsTransitionProgress * 28.dp.toPx()
                                    }
                            ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    song.title,
                                    fontSize = 24.sp,
                                    color = TextPure,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    modifier = Modifier.basicMarquee()
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = song.artist,
                                    fontSize = 15.sp,
                                    color = TextMuted,
                                    maxLines = 1,
                                    modifier = Modifier
                                        .basicMarquee()
                                        .combinedClickable(
                                            onClick = {
                                                val parsedArtists = song.artist
                                                    .replace(" - Topic", "")
                                                    .split(",", "&", "/", "feat.", "ft.", ";")
                                                    .map { it.trim() }
                                                    .filter { it.isNotBlank() }
                                                    .distinctBy { it.lowercase() }
                                                if (parsedArtists.size <= 1) {
                                                    onOpenArtist(parsedArtists.firstOrNull() ?: song.artist)
                                                } else {
                                                    showArtistsPopup = true
                                                }
                                            },
                                            onLongClick = { startArtistRadio(song.artist) }
                                        )
                                )
                            }
                            MeloHeartBurstButton(
                                isLiked = isLiked,
                                onToggle = onLikeToggle,
                                iconSize = 28.dp
                            )
                        }

                        Spacer(Modifier.height(20.dp))

                        InteractiveWaveScrubber(
                            accentColor = artworkColor,
                            isPlaying = isPlaying,
                            currentPositionProvider = currentPositionProvider,
                            totalDurationProvider = totalDurationProvider,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            onUserSeekingChange = onUserSeekingChange,
                            onSeek = onSeek
                        )

                        Spacer(Modifier.height(20.dp))

                        val transportHaptics =
                            androidx.compose.ui.platform.LocalHapticFeedback.current
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Kinetic Play Mode Button with Spring Spin + Active Dot
                            val modeSpin by animateFloatAsState(
                                targetValue = playMode * 180f,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 380f),
                                label = "mode_spin"
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                IconButton(
                                    onClick = {
                                        transportHaptics.performHapticFeedback(
                                            androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove
                                        )
                                        onTogglePlayMode()
                                    }
                                ) {
                                    Icon(
                                        imageVector = when (playMode) {
                                            MODE_SHUFFLE -> Icons.Rounded.Shuffle
                                            MODE_REPEAT_ONE -> Icons.Rounded.RepeatOne
                                            else -> Icons.Rounded.Repeat
                                        },
                                        contentDescription = null,
                                        tint = if (playMode == MODE_REPEAT_ALL) TextMuted else MeloAccent,
                                        modifier = Modifier
                                            .size(24.dp)
                                            .graphicsLayer {
                                                rotationZ =
                                                    if (playMode == MODE_SHUFFLE) 0f else modeSpin
                                            }
                                    )
                                }
                                AnimatedVisibility(
                                    visible = playMode != MODE_REPEAT_ALL,
                                    enter = scaleIn() + fadeIn(),
                                    exit = scaleOut() + fadeOut()
                                ) {
                                    Box(
                                        Modifier
                                            .offset(y = (-6).dp)
                                            .size(4.dp)
                                            .clip(CircleShape)
                                            .background(MeloAccent)
                                    )
                                }
                            }

                            IconButton(
                                onClick = {
                                    transportHaptics.performHapticFeedback(
                                        androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove
                                    )
                                    onPrev()
                                }
                            ) {
                                Icon(
                                    Icons.Rounded.SkipPrevious,
                                    contentDescription = null,
                                    tint = TextPure,
                                    modifier = Modifier.size(42.dp)
                                )
                            }

                            val interactionSource = remember { MutableInteractionSource() }
                            val isPressed by interactionSource.collectIsPressedAsState()
                            val scale by animateFloatAsState(
                                if (isPressed) 0.88f else 1f,
                                animationSpec = spring(dampingRatio = 0.52f, stiffness = 500f),
                                label = "play_scale"
                            )
                            val playCornerRadius by animateDpAsState(
                                targetValue = if (isPlaying) 22.dp else 38.dp,
                                animationSpec = spring(dampingRatio = 0.68f, stiffness = 360f),
                                label = "play_btn_shape"
                            )
                            val playShape = RoundedCornerShape(playCornerRadius)

                            Box(contentAlignment = Alignment.Center) {
                                Box(
                                    Modifier
                                        .size(76.dp)
                                        .scale(scale)
                                        .shadow(
                                            elevation = 10.dp,
                                            shape = playShape,
                                            ambientColor = Color.Black.copy(alpha = 0.45f),
                                            spotColor = Color.Black.copy(alpha = 0.55f)
                                        )
                                        .clip(playShape)
                                        .background(TextPure)
                                        .clickable(
                                            interactionSource = interactionSource,
                                            indication = null
                                        ) {
                                            transportHaptics.performHapticFeedback(
                                                androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress
                                            )
                                            onTogglePlay()
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isBuffering) {
                                        CircularProgressIndicator(
                                            color = VoidBlack,
                                            modifier = Modifier.size(24.dp),
                                            strokeWidth = 2.5.dp
                                        )
                                    } else {
                                        AnimatedContent(
                                            targetState = isPlaying,
                                            transitionSpec = {
                                                (scaleIn(
                                                    initialScale = 0.55f,
                                                    animationSpec = spring(
                                                        dampingRatio = 0.6f,
                                                        stiffness = 500f
                                                    )
                                                ) + fadeIn(tween(150))) togetherWith
                                                        (scaleOut(
                                                            targetScale = 0.55f,
                                                            animationSpec = tween(120)
                                                        ) + fadeOut(tween(120)))
                                            },
                                            label = "play_pause_morph"
                                        ) { playing ->
                                            Icon(
                                                imageVector = if (playing) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                                contentDescription = null,
                                                tint = VoidBlack,
                                                modifier = Modifier.size(44.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            IconButton(
                                onClick = {
                                    transportHaptics.performHapticFeedback(
                                        androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove
                                    )
                                    onNext()
                                }
                            ) {
                                Icon(
                                    Icons.Rounded.SkipNext,
                                    contentDescription = null,
                                    tint = TextPure,
                                    modifier = Modifier.size(42.dp)
                                )
                            }
                            IconButton(onClick = { showQueue = true }) {
                                Icon(
                                    Icons.Rounded.QueueMusic,
                                    contentDescription = "Queue",
                                    tint = TextMuted,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                        }
                    }
                }

                Box(
                    Modifier.fillMaxWidth().padding(bottom = 26.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(180.dp)
                            .height(38.dp)
                            .clip(RoundedCornerShape(19.dp))
                            .background(GlassSurface)
                            .padding(3.dp)
                    ) {
                        val tabWidth = 87.dp
                        val indicatorOffset by animateDpAsState(
                            targetValue = if (activeTab == "Player") 0.dp else tabWidth,
                            animationSpec = spring(
                                stiffness = Spring.StiffnessMediumLow,
                                dampingRatio = 0.8f
                            ),
                            label = "tab_pill"
                        )
                        Box(
                            Modifier
                                .offset(x = indicatorOffset)
                                .width(tabWidth)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(16.dp))
                                .background(DeepSurface)
                        )
                        Row(Modifier.fillMaxSize()) {
                            Box(
                                Modifier.weight(1f).fillMaxHeight().clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { activeTab = "Player" },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Player",
                                    fontSize = 12.sp,
                                    color = if (activeTab == "Player") TextPure else TextSubtle,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                Modifier.weight(1f).fillMaxHeight().clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { activeTab = "Lyrics" },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Lyrics",
                                    fontSize = 12.sp,
                                    color = if (activeTab == "Lyrics") TextPure else TextSubtle,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (showMenu) {
                val menuSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                ModalBottomSheet(
                    onDismissRequest = { showMenu = false },
                    sheetState = menuSheetState,
                    containerColor = DeepSurface
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp)
                            .padding(bottom = 32.dp)
                    ) {
                        ListItem(
                            headlineContent = { Text("Sleep Timer", color = TextPure) },
                            trailingContent = {
                                if (sleepState.isActive) {
                                    Text(
                                        text = if (sleepState.remainingMs > 0L) formatSleepTimerCountdown(sleepState.remainingMs) else "End of track",
                                        color = Color(0xFF00E5FF),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            },
                            leadingContent = {
                                Icon(
                                    Icons.Rounded.Bedtime,
                                    tint = Color(0xFF00E5FF),
                                    contentDescription = null
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                showMenu = false
                                showSleepTimer = true
                            }
                        )
                        ListItem(
                            headlineContent = { Text("Cinematic Horizon", color = TextPure) },
                            leadingContent = {
                                Icon(
                                    Icons.Rounded.Fullscreen,
                                    tint = Color(0xFF00E5FF),
                                    contentDescription = null
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable { showMenu = false; onEnterCinematic() }
                        )
                        ListItem(
                            headlineContent = {
                                Text(
                                    "Start Artist Radio (${
                                        song.artist.split(",").first()
                                    })", color = TextPure
                                )
                            },
                            leadingContent = {
                                Icon(
                                    Icons.Rounded.Radio,
                                    tint = Color(0xFF00E676),
                                    contentDescription = null
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                showMenu = false
                                startArtistRadio(song.artist)
                            }
                        )
                        ListItem(
                            headlineContent = { Text("Add to Collection", color = TextPure) },
                            leadingContent = {
                                Icon(
                                    Icons.AutoMirrored.Rounded.PlaylistAdd,
                                    tint = Color(0xFFFFD54F),
                                    contentDescription = null
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                showMenu = false
                                showPlaylistPicker = true
                            }
                        )
                        ListItem(
                            headlineContent = { Text("View Details", color = TextPure) },
                            leadingContent = {
                                Icon(
                                    Icons.Rounded.Info,
                                    tint = Color(0xFF9B51E0),
                                    contentDescription = null
                                )
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                showMenu = false
                                showDetailsDialog = true
                            }
                        )
                    }
                }
            }

            if (showSleepTimer) {
                SleepTimerModalSheet(
                    sleepTimer = sleepTimer,
                    onDismiss = { showSleepTimer = false },
                    onVolumeChange = { player.setVolume(it) },
                    onTriggerSleepPause = {
                        userPausedManually = true
                        player.pause()
                    }
                )
            }

            if (showArtistsPopup) {
                val artistsList = remember(song.artist) {
                    song.artist
                        .replace(" - Topic", "")
                        .split(",", "&", "/", "feat.", "ft.", ";")
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .distinctBy { it.lowercase() }
                }
                val artistPhotos = remember(artistsList) { mutableStateMapOf<String, String>() }
                LaunchedEffect(artistsList) {
                    artistsList.forEach { artistName ->
                        launch {
                            val url = runCatching { repository.fetchArtistThumbnail(artistName) }.getOrDefault("")
                            if (url.isNotBlank()) artistPhotos[artistName] = url
                        }
                    }
                }
                ModalBottomSheet(
                    onDismissRequest = { showArtistsPopup = false },
                    containerColor = MeloTheme.colors.sheetBg
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 22.dp)
                            .padding(bottom = 36.dp)
                    ) {
                        Text(
                            text = "Artists",
                            color = TextPure,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(14.dp))
                        artistsList.forEach { name ->
                            val photoUrl = artistPhotos[name].orEmpty()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        showArtistsPopup = false
                                        onOpenArtist(name)
                                    }
                                    .padding(vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(MeloTheme.colors.cardSurfaceElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (photoUrl.isNotBlank()) {
                                            AsyncImage(
                                                model = photoUrl,
                                                contentDescription = name,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(
                                                imageVector = Icons.Rounded.Person,
                                                contentDescription = null,
                                                tint = TextMuted,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(14.dp))
                                    Text(
                                        text = name,
                                        color = TextPure,
                                        fontSize = 15.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = TextMuted,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (showDetailsDialog) {
                val activeQuality = remember {
                    val q = prefs.getString("pref_streaming_quality", "Data Saver") ?: "Data Saver"
                    if (q.contains("High", ignoreCase = true) || q.contains("320")) "High (320 kbps)" else "Data Saver (128 kbps)"
                }
                ModalBottomSheet(
                    onDismissRequest = { showDetailsDialog = false },
                    containerColor = DeepSurface
                ) {
                    Column(Modifier.fillMaxWidth().padding(26.dp).padding(bottom = 36.dp)) {
                        Text(
                            "Track Details",
                            fontSize = 24.sp,
                            color = TextPure,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                        Spacer(Modifier.height(18.dp))
                        DetailRow(label = "Title", value = song.title)
                        DetailRow(label = "Artist", value = song.artist)
                        DetailRow(label = "Album", value = song.album.ifBlank { "Single" })
                        DetailRow(label = "Length", value = song.durationText + " sec")
                        DetailRow(label = "Codec", value = "AAC $activeQuality")
                        DetailRow(
                            label = "Storage",
                            value = if (downloadProgress == -1f) "Offline Local Storage" else "Cloud Stream (JioSaavn CDN)"
                        )
                        Spacer(Modifier.height(18.dp))
                    }
                }
            }

            if (showPlaylistPicker) {
                var duplicateTargetPlaylist by remember { mutableStateOf<UserPlaylist?>(null) }
                ModalBottomSheet(
                    onDismissRequest = { showPlaylistPicker = false },
                    containerColor = DeepSurface
                ) {
                    Column(Modifier.fillMaxWidth().padding(24.dp).padding(bottom = 32.dp)) {
                        Text(
                            "Add to Collection",
                            fontSize = 22.sp,
                            color = TextPure,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif
                        )
                        Spacer(Modifier.height(16.dp))
                        if (playlists.isEmpty()) {
                            Text(
                                "No collections created yet. Go to My World to create one.",
                                color = TextMuted
                            )
                        } else {
                            playlists.forEach { pl ->
                                ListItem(
                                    headlineContent = {
                                        Text(
                                            pl.name,
                                            color = TextPure,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    supportingContent = {
                                        Text(
                                            "${pl.songs.size} tracks",
                                            color = TextMuted
                                        )
                                    },
                                    leadingContent = {
                                        AsyncImage(
                                            model = pl.coverUrl,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(44.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                        )
                                    },
                                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                    modifier = Modifier.clickable {
                                        if (pl.songs.any { it.id == song.id }) {
                                            duplicateTargetPlaylist = pl
                                        } else {
                                            onAddToPlaylist(pl)
                                            showPlaylistPicker = false
                                            Toast.makeText(
                                                this@MainActivity,
                                                "Added to ${pl.name}",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                duplicateTargetPlaylist?.let { dupPl ->
                    AlertDialog(
                        onDismissRequest = { duplicateTargetPlaylist = null },
                        containerColor = DeepSurface,
                        title = {
                            Text(
                                text = "Already in ${dupPl.name}",
                                color = TextPure,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        text = {
                            Text(
                                text = "\"${song.title}\" is already in this playlist. Would you like to replace it or skip?",
                                color = TextMuted,
                                fontSize = 14.sp
                            )
                        },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    replaceSongInPlaylist(dupPl, song)
                                    duplicateTargetPlaylist = null
                                    showPlaylistPicker = false
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Replaced in ${dupPl.name}",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            ) {
                                Text(
                                    "Replace",
                                    color = if (MeloTheme.isSakura) Color(0xFFD84A85) else Color(0xFFFFD54F),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {
                                    duplicateTargetPlaylist = null
                                    showPlaylistPicker = false
                                }
                            ) {
                                Text("Skip", color = TextMuted, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    )
                }
            }

            AnimatedVisibility(
                visible = showQueue,
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
            ) {
                Box(Modifier.fillMaxSize().background(VoidBlack)) {
                    val infiniteMesh = rememberInfiniteTransition(label = "queue_mesh")
                    val qOffsetX by infiniteMesh.animateFloat(
                        initialValue = -90f,
                        targetValue = 90f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(
                                7000,
                                easing = LinearEasing
                            ), repeatMode = RepeatMode.Reverse
                        ),
                        label = "qOffset"
                    )
                    Box(Modifier.fillMaxSize().alpha(0.85f)) {
                        Canvas(Modifier.fillMaxSize()) {
                            val c1 = Offset(size.width / 2 + qOffsetX, size.height * 0.35f)
                            val r1 = size.width * 0.75f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0.0f to artworkColor.copy(alpha = 0.72f),
                                    0.5f to artworkColor.copy(alpha = 0.26f),
                                    1.0f to Color.Transparent,
                                    center = c1,
                                    radius = r1
                                ),
                                radius = r1,
                                center = c1
                            )
                            val c2 = Offset(size.width / 2 - qOffsetX, size.height * 0.65f)
                            val r2 = size.width * 0.68f
                            drawCircle(
                                brush = Brush.radialGradient(
                                    0.0f to secondaryColor.copy(alpha = 0.68f),
                                    0.5f to secondaryColor.copy(alpha = 0.24f),
                                    1.0f to Color.Transparent,
                                    center = c2,
                                    radius = r2
                                ),
                                radius = r2,
                                center = c2
                            )
                        }
                    }
                    Box(
                        Modifier.fillMaxSize().background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Transparent,
                                    VoidBlack.copy(alpha = if (MeloTheme.isLight) 0.24f else 0.4f),
                                    VoidBlack.copy(alpha = if (MeloTheme.isLight) 0.62f else 0.85f)
                                )
                            )
                        )
                    )

                    Column(
                        Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)
                            .padding(horizontal = 24.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "RADIO",
                                fontSize = 24.sp,
                                color = TextPure,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Serif
                            )
                            IconButton(onClick = { showQueue = false }) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = TextPure,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Text(
                            "NOW PLAYING",
                            fontSize = 11.sp,
                            letterSpacing = 1.5.sp,
                            color = artworkColor,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(artworkColor.copy(alpha = 0.30f), MeloTheme.colors.glassSurface)
                                    )
                                )
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = song.thumbnailUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    song.title,
                                    fontSize = 16.sp,
                                    color = TextPure,
                                    fontWeight = FontWeight.Black,
                                    maxLines = 1
                                )
                                Text(
                                    song.artist,
                                    fontSize = 13.sp,
                                    color = TextPure.copy(alpha = 0.80f),
                                    maxLines = 1
                                )
                            }
                            Icon(
                                Icons.Rounded.GraphicEq,
                                contentDescription = null,
                                tint = artworkColor,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(Modifier.height(20.dp))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "UPCOMING",
                                fontSize = 11.sp,
                                letterSpacing = 1.5.sp,
                                color = TextMuted,
                                fontWeight = FontWeight.Bold
                            )
                            Text("Swipe right to remove", fontSize = 11.sp, color = TextSubtle)
                        }
                        Spacer(Modifier.height(10.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(bottom = 60.dp)
                        ) {
                            itemsIndexed(
                                queue.drop(currentQueueIndex + 1),
                                key = { _, item -> item.id }
                            ) { idx, qSong ->
                                SwipeToDismissSongRow(
                                    song = qSong,
                                    queuePosition = idx + 1,
                                    accentColor = artworkColor,
                                    secondaryColor = secondaryColor,
                                    isLiked = likedSongsList.any { it.id == qSong.id },
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = spring(
                                            dampingRatio = 0.78f,
                                            stiffness = 340f
                                        ),
                                        placementSpec = spring(
                                            dampingRatio = 0.54f,
                                            stiffness = (420f - (idx * 28f)).coerceAtLeast(165f)
                                        ),
                                        fadeOutSpec = tween(150)
                                    ),
                                    onSongClick = { onPlayQueueSong(qSong); showQueue = false },
                                    onLikeToggle = { toggleLikeSong(qSong) },
                                    onDismiss = { onRemoveFromQueue(qSong) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun SyncedLyricsViewport(
        song: Song,
        artworkColor: Color,
        secondaryColor: Color,
        lyrics: List<LyricLine>,
        currentPositionProvider: () -> Float,
        onSeek: (Float) -> Unit
    ) {
        val context = LocalContext.current
        val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
        val listState = rememberLazyListState()
        val isSynced = remember(lyrics) { lyrics.any { it.time >= 0f } }
        val currentPositionMs = currentPositionProvider()

        var selectedLyricIndexForShare by remember { mutableStateOf<Int?>(null) }
        var extraLinesCount by remember { mutableIntStateOf(0) } // 0 = 1 line, 1 = 2 lines, 2 = 3 lines
        var isGeneratingCard by remember { mutableStateOf(false) }

        val activeLyricIndex = remember(lyrics, currentPositionMs, isSynced) {
            if (!isSynced) -1
            else lyrics.indexOfLast { (it.time * 1000f) <= (currentPositionMs + 120f) }
        }

        LaunchedEffect(activeLyricIndex) {
            if (isSynced && activeLyricIndex in lyrics.indices) {
                listState.animateScrollToItem(
                    index = activeLyricIndex,
                    scrollOffset = -240
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            contentPadding = PaddingValues(top = 24.dp, bottom = 140.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            if (lyrics.isEmpty()) {
                item {
                    Text(
                        text = "No lyrics found for this track.",
                        color = TextMuted,
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MeloTheme.colors.glassSurface)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.IosShare,
                            contentDescription = null,
                            tint = Color(0xFFFFCD01),
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "HOLD ANY LINE TO SHARE LYRIC CARD",
                            fontSize = 9.5.sp,
                            letterSpacing = 1.2.sp,
                            color = TextPure.copy(alpha = 0.85f),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            itemsIndexed(lyrics) { index, line ->
                val isActive = if (isSynced) index == activeLyricIndex else true
                val distanceFromActive =
                    if (isSynced && activeLyricIndex >= 0) abs(index - activeLyricIndex) else 0
                val targetAlpha = when {
                    !isSynced -> 0.90f
                    isActive -> 1f
                    distanceFromActive == 1 -> 0.48f
                    distanceFromActive == 2 -> 0.30f
                    else -> 0.18f
                }
                val scale by animateFloatAsState(
                    targetValue = if (!isSynced) 1f else if (isActive) 1.05f else 0.95f,
                    animationSpec = spring(
                        dampingRatio = 0.75f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "lyric_scale"
                )
                val alpha by animateFloatAsState(
                    targetValue = targetAlpha,
                    animationSpec = tween(260, easing = FastOutSlowInEasing),
                    label = "lyric_alpha"
                )
                val shiftX by animateDpAsState(
                    targetValue = if (isSynced && isActive) 6.dp else 0.dp,
                    animationSpec = spring(dampingRatio = 0.75f, stiffness = 320f),
                    label = "lyric_shift_x"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .offset(x = shiftX)
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(0f, 0.5f)
                            scaleX = scale
                            scaleY = scale
                            this.alpha = alpha
                        }
                        .clip(RoundedCornerShape(14.dp))
                        .combinedClickable(
                            onClick = {
                                if (isSynced && line.time >= 0f) {
                                    onSeek(line.time * 1000f)
                                } else {
                                    haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                    extraLinesCount = 0
                                    selectedLyricIndexForShare = index
                                }
                            },
                            onLongClick = {
                                haptics.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                extraLinesCount = 0
                                selectedLyricIndexForShare = index
                            }
                        )
                        .padding(vertical = 4.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = line.text,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Black,
                        fontSize = if (isSynced) 26.sp else 21.sp,
                        color = if (isActive) TextPure else TextMuted,
                        lineHeight = if (isSynced) 34.sp else 29.sp,
                        softWrap = true,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Full-Expanded Shareable Lyric Card Bottom Sheet
        if (selectedLyricIndexForShare != null) {
            val startIdx = selectedLyricIndexForShare!!
            val maxExtra = (lyrics.lastIndex - startIdx).coerceIn(0, 2)
            val selectedLines = (0..extraLinesCount.coerceAtMost(maxExtra))
                .mapNotNull { offset -> lyrics.getOrNull(startIdx + offset)?.text?.trim() }
                .filter { it.isNotEmpty() }
            val combinedLyricText = selectedLines.joinToString("\n")

            val shareSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

            ModalBottomSheet(
                onDismissRequest = {
                    if (!isGeneratingCard) selectedLyricIndexForShare = null
                },
                sheetState = shareSheetState,
                containerColor = MeloTheme.colors.sheetBg,
                scrimColor = MeloTheme.colors.scrim
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp)
                        .padding(bottom = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Share Lyric Card",
                            color = TextPure,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold
                        )
                        IconButton(
                            onClick = { if (!isGeneratingCard) selectedLyricIndexForShare = null },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MeloTheme.colors.glassSurface)
                        ) {
                            Icon(
                                Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = TextPure,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(18.dp))

                    // Live Luxury Preview of the Lyric Card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        artworkColor.copy(alpha = 0.90f),
                                        secondaryColor.copy(alpha = 0.55f),
                                        Color(0xFF09090E)
                                    ),
                                    start = Offset(0f, 0f),
                                    end = Offset(900f, 1100f)
                                )
                            )
                            .padding(24.dp)
                    ) {
                        Column {
                            // Top Track Metadata Header
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = song.thumbnailUrl,
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(54.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                )
                                Spacer(Modifier.width(14.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        text = song.title,
                                        color = TextPure,
                                        fontSize = 16.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = song.artist,
                                        color = Color.White.copy(alpha = 0.78f),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(Modifier.height(24.dp))

                            // Bold Editorial Lyric Lines
                            Text(
                                text = combinedLyricText,
                                color = TextPure,
                                fontSize = if (combinedLyricText.length > 85) 20.sp else 23.sp,
                                fontWeight = FontWeight.Black,
                                lineHeight = if (combinedLyricText.length > 85) 28.sp else 31.sp,
                                letterSpacing = (-0.3).sp
                            )

                            Spacer(Modifier.height(28.dp))

                            // Clean Melo Vector Logo Footer (No "7V LABS")
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    painter = painterResource(id = when (MeloTheme.specialTheme) { MeloSpecialTheme.SAKURA -> com.melomusic.app.R.drawable.ic_melo_logo_sakura; MeloSpecialTheme.SPIDEY -> com.melomusic.app.R.drawable.ic_melo_logo_spidey; MeloSpecialTheme.NONE -> com.melomusic.app.R.drawable.ic_melo_logo }),
                                    contentDescription = "Melo",
                                    tint = Color.Unspecified,
                                    modifier = Modifier
                                        .width(62.dp)
                                        .height(30.dp)
                                )
                            }
                        }
                    }

                    // Line Count Selector Pills (1 Line / 2 Lines / 3 Lines)
                    if (maxExtra >= 1) {
                        Spacer(Modifier.height(16.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            for (count in 0..maxExtra) {
                                val isChosen = extraLinesCount == count
                                val label = when (count) {
                                    0 -> "1 Line"
                                    1 -> "2 Lines"
                                    else -> "3 Lines"
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isChosen) Color(0xFFFFCD01)
                                            else MeloTheme.colors.glassSurface
                                        )
                                        .clickable { extraLinesCount = count }
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = label,
                                        color = if (isChosen) Color(0xFF0B0B10) else TextPure,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(22.dp))

                    Button(
                        onClick = {
                            if (!isGeneratingCard) {
                                isGeneratingCard = true
                                lifecycleScope.launch {
                                    shareMeloLyricStoryCard(
                                        context = context,
                                        song = song,
                                        lyricText = combinedLyricText,
                                        primaryColor = artworkColor,
                                        secondaryColor = secondaryColor
                                    )
                                    isGeneratingCard = false
                                    selectedLyricIndexForShare = null
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFCD01)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        if (isGeneratingCard) {
                            CircularProgressIndicator(
                                color = Color(0xFF0B0B10),
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                Icons.Rounded.Share,
                                contentDescription = null,
                                tint = Color(0xFF0B0B10),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                "Share Lyric Card",
                                color = VoidBlack,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    private suspend fun shareMeloLyricStoryCard(
        context: Context,
        song: Song,
        lyricText: String,
        primaryColor: Color,
        secondaryColor: Color
    ) = withContext(Dispatchers.IO) {
        try {
            val width = 1080
            val height = 1920
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = android.graphics.Canvas(bitmap)

            val c1 = android.graphics.Color.argb(
                255,
                (primaryColor.red * 255).toInt(),
                (primaryColor.green * 255).toInt(),
                (primaryColor.blue * 255).toInt()
            )
            val c2 = android.graphics.Color.argb(
                255,
                (secondaryColor.red * 255).toInt(),
                (secondaryColor.green * 255).toInt(),
                (secondaryColor.blue * 255).toInt()
            )
            val obsidian = android.graphics.Color.parseColor("#060609")

            // 1. Rich Multi-Layered Story Backdrop (Deep Obsidian + Dual Radial Aura Orbs)
            canvas.drawColor(obsidian)

            val topOrbPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                shader = android.graphics.RadialGradient(
                    width * 0.22f, height * 0.20f, width * 0.95f,
                    intArrayOf(
                        android.graphics.Color.argb(
                            215,
                            (primaryColor.red * 255).toInt(),
                            (primaryColor.green * 255).toInt(),
                            (primaryColor.blue * 255).toInt()
                        ),
                        android.graphics.Color.argb(
                            95,
                            (secondaryColor.red * 255).toInt(),
                            (secondaryColor.green * 255).toInt(),
                            (secondaryColor.blue * 255).toInt()
                        ),
                        android.graphics.Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 0.52f, 1f),
                    android.graphics.Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), topOrbPaint)

            val bottomOrbPaint =
                android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    shader = android.graphics.RadialGradient(
                        width * 0.82f, height * 0.78f, width * 0.85f,
                        intArrayOf(
                            android.graphics.Color.argb(
                                175,
                                (secondaryColor.red * 255).toInt(),
                                (secondaryColor.green * 255).toInt(),
                                (secondaryColor.blue * 255).toInt()
                            ),
                            android.graphics.Color.argb(
                                70,
                                (primaryColor.red * 255).toInt(),
                                (primaryColor.green * 255).toInt(),
                                (primaryColor.blue * 255).toInt()
                            ),
                            android.graphics.Color.TRANSPARENT
                        ),
                        floatArrayOf(0f, 0.55f, 1f),
                        android.graphics.Shader.TileMode.CLAMP
                    )
                }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bottomOrbPaint)

            // 2. Pre-measure Lyric Text Height so the Card Dynamically Fits the Selected Lines!
            val cardLeft = 86f
            val cardRight = width - 86f
            val innerPadding = 72f
            val contentWidth = (cardRight - cardLeft - (innerPadding * 2)).toInt()

            val lyricPaint = android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                textSize = when {
                    lyricText.length > 140 -> 50f
                    lyricText.length > 85 -> 58f
                    else -> 66f
                }
                typeface = android.graphics.Typeface.create(
                    "sans-serif-black",
                    android.graphics.Typeface.BOLD
                )
                letterSpacing = -0.015f
            }

            val staticLayout = android.text.StaticLayout.Builder
                .obtain(lyricText, 0, lyricText.length, lyricPaint, contentWidth)
                .setAlignment(android.text.Layout.Alignment.ALIGN_NORMAL)
                .setLineSpacing(16f, 1.08f)
                .setIncludePad(false)
                .build()

            val headerHeight = 164f
            val footerHeight = 110f
            val totalCardHeight =
                (innerPadding + headerHeight + 76f + staticLayout.height + 88f + footerHeight + innerPadding)
                    .coerceAtLeast(760f)

            val cardTop = ((height - totalCardHeight) / 2f).coerceAtLeast(220f)
            val cardBottom = cardTop + totalCardHeight
            val cardRect = android.graphics.RectF(cardLeft, cardTop, cardRight, cardBottom)

            // 3. Soft Ambient Drop Shadow + Luxury Frosted Gradient Card
            val shadowPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.argb(140, 0, 0, 0)
                setShadowLayer(56f, 0f, 28f, android.graphics.Color.argb(190, 0, 0, 0))
            }
            canvas.drawRoundRect(cardRect, 68f, 68f, shadowPaint)

            val cardPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                shader = android.graphics.LinearGradient(
                    cardLeft, cardTop, cardRight, cardBottom,
                    intArrayOf(
                        android.graphics.Color.argb(
                            242,
                            (primaryColor.red * 195).toInt(),
                            (primaryColor.green * 195).toInt(),
                            (primaryColor.blue * 195).toInt()
                        ),
                        android.graphics.Color.argb(
                            246,
                            (secondaryColor.red * 115).toInt(),
                            (secondaryColor.green * 115).toInt(),
                            (secondaryColor.blue * 115).toInt()
                        ),
                        android.graphics.Color.parseColor("#F40B0B12")
                    ),
                    floatArrayOf(0f, 0.48f, 1f),
                    android.graphics.Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(cardRect, 68f, 68f, cardPaint)

            // Specular Glass Rim Border
            val borderPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                style = android.graphics.Paint.Style.STROKE
                strokeWidth = 3.5f
                shader = android.graphics.LinearGradient(
                    cardLeft, cardTop, cardRight, cardBottom,
                    intArrayOf(
                        android.graphics.Color.argb(110, 255, 255, 255),
                        android.graphics.Color.argb(25, 255, 255, 255)
                    ),
                    null,
                    android.graphics.Shader.TileMode.CLAMP
                )
            }
            canvas.drawRoundRect(cardRect, 68f, 68f, borderPaint)

            // Subtle Decorative Quote Watermark in Top-Right of Card
            val quoteWatermarkPaint =
                android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    color = android.graphics.Color.argb(24, 255, 255, 255)
                    textSize = 240f
                    typeface = android.graphics.Typeface.create(
                        android.graphics.Typeface.SERIF,
                        android.graphics.Typeface.BOLD
                    )
                }
            canvas.drawText("“", cardRight - 185f, cardTop + 230f, quoteWatermarkPaint)

            // 4. Load & Draw Rounded Album Cover Art
            val loader = context.imageLoader
            val req = ImageRequest.Builder(context)
                .data(song.thumbnailUrl)
                .size(360, 360)
                .allowHardware(false)
                .build()
            val artDrawable = (loader.execute(req) as? SuccessResult)?.drawable
            val artBmp = (artDrawable as? BitmapDrawable)?.bitmap

            val artSize = 160f
            val artLeft = cardLeft + innerPadding
            val artTop = cardTop + innerPadding
            if (artBmp != null) {
                val scaledArt =
                    Bitmap.createScaledBitmap(artBmp, artSize.toInt(), artSize.toInt(), true)
                val saveCount = canvas.save()
                val clipPath = android.graphics.Path().apply {
                    addRoundRect(
                        android.graphics.RectF(
                            artLeft,
                            artTop,
                            artLeft + artSize,
                            artTop + artSize
                        ),
                        36f, 36f,
                        android.graphics.Path.Direction.CW
                    )
                }
                canvas.clipPath(clipPath)
                canvas.drawBitmap(scaledArt, artLeft, artTop, null)
                canvas.restoreToCount(saveCount)
            }

            // 5. Song Title & Artist Header
            val titlePaint = android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.WHITE
                textSize = 45f
                typeface =
                    android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
            }
            val artistPaint = android.text.TextPaint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.argb(200, 255, 255, 255)
                textSize = 33f
                typeface = android.graphics.Typeface.create(
                    "sans-serif-medium",
                    android.graphics.Typeface.NORMAL
                )
            }

            val textStartX = artLeft + artSize + 36f
            val maxHeaderWidth = (cardRight - innerPadding) - textStartX
            val ellipsizedTitle = android.text.TextUtils.ellipsize(
                song.title, titlePaint, maxHeaderWidth, android.text.TextUtils.TruncateAt.END
            ).toString()
            val ellipsizedArtist = android.text.TextUtils.ellipsize(
                song.artist, artistPaint, maxHeaderWidth, android.text.TextUtils.TruncateAt.END
            ).toString()

            canvas.drawText(ellipsizedTitle, textStartX, artTop + 72f, titlePaint)
            canvas.drawText(ellipsizedArtist, textStartX, artTop + 124f, artistPaint)

            // 6. Draw Lyric Block
            val lyricStartY = artTop + artSize + 76f
            canvas.save()
            canvas.translate(artLeft, lyricStartY)
            staticLayout.draw(canvas)
            canvas.restore()

            // 7. Draw Official Melo Vector Logo at Bottom-Left (No "7V LABS")
            val logoDrawable =
                ContextCompat.getDrawable(context, com.melomusic.app.R.drawable.ic_melo_logo)
            if (logoDrawable != null) {
                val logoW = 135
                val logoH = 76
                val logoLeft = artLeft.toInt()
                val logoTop = (cardBottom - innerPadding - logoH + 12f).toInt()
                logoDrawable.setBounds(logoLeft, logoTop, logoLeft + logoW, logoTop + logoH)
                logoDrawable.draw(canvas)
            }

            // 8. Clean old cached lyric cards & save new PNG
            val shareDir = File(context.cacheDir, "lyric_cards").apply {
                if (!exists()) mkdirs()
                listFiles()?.forEach { it.delete() }
            }
            val outFile = File(shareDir, "melo_lyric_${System.currentTimeMillis()}.png")
            FileOutputStream(outFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                out.flush()
            }

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                outFile
            )

            withContext(Dispatchers.Main) {
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, contentUri)
                    putExtra(Intent.EXTRA_TEXT, "“$lyricText” — ${song.title} by ${song.artist}")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Share Lyric Card"))
            }
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Could not generate Lyric Card", Toast.LENGTH_SHORT).show()
            }
        }
    }

    @Composable
    private fun DetailRow(label: String, value: String) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, color = TextMuted, fontSize = 14.sp)
            Text(
                value,
                color = TextPure,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }
    }

    @Composable
    private fun SwipeToDismissSongRow(
        song: Song,
        queuePosition: Int,
        accentColor: Color,
        secondaryColor: Color,
        isLiked: Boolean,
        modifier: Modifier = Modifier,
        onSongClick: () -> Unit,
        onLikeToggle: () -> Unit,
        onDismiss: () -> Unit
    ) {
        val offsetX = remember(song.id) { Animatable(0f) }
        val scope = rememberCoroutineScope()
        var isDismissed by remember(song.id) { mutableStateOf(false) }

        val isImmediateNext = queuePosition == 1
        val rowAlpha = when {
            queuePosition == 1 -> 1.0f
            queuePosition <= 4 -> 0.92f
            else -> 0.78f
        }

        if (!isDismissed) {
            val dragFraction = (offsetX.value / 220f).coerceIn(0f, 1f)

            Box(
                modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFE53935).copy(alpha = (dragFraction * 0.45f)))
            ) {
                if (offsetX.value > 16f) {
                    Icon(
                        Icons.Rounded.DeleteSweep,
                        contentDescription = "Dismiss",
                        tint = TextPure.copy(alpha = dragFraction),
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 20.dp)
                    )
                }

                val cardAlpha = (1f - (offsetX.value / 600f).coerceIn(0f, 1f)) * rowAlpha
                val adaptiveBrush = if (isImmediateNext) {
                    Brush.horizontalGradient(
                        listOf(
                            accentColor.copy(alpha = 0.28f),
                            secondaryColor.copy(alpha = 0.18f)
                        )
                    )
                } else {
                    Brush.horizontalGradient(
                        listOf(
                            accentColor.copy(alpha = 0.14f),
                            secondaryColor.copy(alpha = 0.08f)
                        )
                    )
                }

                Row(
                    Modifier
                        .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                        .alpha(cardAlpha)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            when {
                                MeloTheme.isSpidey -> Color(0xE00D1324)
                                MeloTheme.isSakura -> Color(0xE8FFF6FA)
                                MeloTheme.isLight -> Color(0xD9FFFFFF)
                                else -> Color(0xCC0D0D12)
                            }
                        )
                        .background(adaptiveBrush)
                        .clickable { onSongClick() }
                        .pointerInput(song.id) {
                            detectHorizontalDragGestures(
                                onDragEnd = {
                                    if (offsetX.value > 220f) {
                                        scope.launch {
                                            offsetX.animateTo(
                                                targetValue = 1200f,
                                                animationSpec = tween(
                                                    280,
                                                    easing = FastOutSlowInEasing
                                                )
                                            )
                                            isDismissed = true
                                            onDismiss()
                                        }
                                    } else {
                                        scope.launch {
                                            offsetX.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = 0.75f,
                                                    stiffness = Spring.StiffnessMediumLow
                                                )
                                            )
                                        }
                                    }
                                }
                            ) { change, dragAmount ->
                                change.consume()
                                if (dragAmount > 0 || offsetX.value > 0) {
                                    scope.launch {
                                        offsetX.snapTo((offsetX.value + dragAmount).coerceAtLeast(0f))
                                    }
                                }
                            }
                        }
                        .padding(
                            horizontal = 12.dp,
                            vertical = if (isImmediateNext) 12.dp else 10.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = song.thumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(if (isImmediateNext) 52.dp else 44.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            song.title,
                            fontSize = if (isImmediateNext) 15.sp else 14.sp,
                            color = TextPure,
                            fontWeight = if (isImmediateNext) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1
                        )
                        Text(
                            song.artist,
                            fontSize = 12.sp,
                            color = if (isImmediateNext) TextPure.copy(alpha = 0.85f) else TextMuted,
                            maxLines = 1
                        )
                    }
                    MeloHeartBurstButton(
                        isLiked = isLiked,
                        onToggle = onLikeToggle,
                        iconSize = 20.dp,
                        unlikedTint = TextMuted
                    )
                }
            }
        }
    }

    // ==========================================
    // CINEMATIC LANDSCAPE SCENE
    // ==========================================
    @Composable
    private fun CinematicLandscapeScene(
        song: Song,
        artworkColor: Color,
        secondaryColor: Color,
        isPlaying: Boolean,
        currentPositionProvider: () -> Float,
        onExit: () -> Unit,
        onTogglePlay: () -> Unit,
        onSeek: (Float) -> Unit,
        repository: JioSaavnRepository
    ) {
        var lyrics by remember { mutableStateOf<List<LyricLine>>(emptyList()) }

        LaunchedEffect(song.id) {
            lyrics = repository.getSyncedLyrics(song)
        }

        Box(
            Modifier
                .fillMaxSize()
                .background(VoidBlack)
                .pointerInput(Unit) { detectTapGestures { } }
        ) {
            val infinite = rememberInfiniteTransition(label = "cinematic_blob")
            val offsetX1 by infinite.animateFloat(
                initialValue = -150f,
                targetValue = 150f,
                animationSpec = infiniteRepeatable(
                    animation = tween(8000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "c_offsetX"
            )

            Box(Modifier.fillMaxSize().alpha(if (MeloTheme.isLight) 0.84f else 0.75f)) {
                val cinematicPrimary = when {
                    MeloTheme.isSpidey -> androidx.compose.ui.graphics.lerp(artworkColor, Color(0xFFE62429), 0.52f)
                    MeloTheme.isSakura -> androidx.compose.ui.graphics.lerp(artworkColor, Color(0xFFFF8EBA), 0.45f)
                    else -> artworkColor
                }
                val cinematicSecondary = when {
                    MeloTheme.isSpidey -> androidx.compose.ui.graphics.lerp(secondaryColor, Color(0xFF1E56D9), 0.52f)
                    MeloTheme.isSakura -> androidx.compose.ui.graphics.lerp(secondaryColor, Color(0xFFE9B6F8), 0.45f)
                    else -> secondaryColor
                }
                Canvas(Modifier.fillMaxSize()) {
                    val c1 = Offset(size.width * 0.25f + offsetX1, size.height * 0.5f)
                    val r1 = size.height * 0.95f
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to cinematicPrimary.copy(alpha = 0.72f),
                            0.5f to cinematicPrimary.copy(alpha = 0.25f),
                            1.0f to Color.Transparent,
                            center = c1,
                            radius = r1
                        ),
                        radius = r1,
                        center = c1
                    )
                    val c2 = Offset(size.width * 0.75f - offsetX1, size.height * 0.5f)
                    val r2 = size.height * 0.88f
                    drawCircle(
                        brush = Brush.radialGradient(
                            0.0f to cinematicSecondary.copy(alpha = 0.68f),
                            0.5f to cinematicSecondary.copy(alpha = 0.24f),
                            1.0f to Color.Transparent,
                            center = c2,
                            radius = r2
                        ),
                        radius = r2,
                        center = c2
                    )
                }
            }

            Row(
                Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 36.dp, vertical = 20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    Modifier.weight(0.42f).fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    AsyncImage(
                        model = song.thumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(190.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .shadow(
                                28.dp,
                                RoundedCornerShape(28.dp),
                                ambientColor = artworkColor,
                                spotColor = artworkColor
                            )
                            .clickable { onTogglePlay() }
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        song.title,
                        fontSize = 20.sp,
                        color = TextPure,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                    Text(song.artist, fontSize = 14.sp, color = TextMuted, maxLines = 1)
                }

                Spacer(Modifier.width(28.dp))

                Box(Modifier.weight(0.58f).fillMaxHeight()) {
                    SyncedLyricsViewport(
                        song = song,
                        artworkColor = artworkColor,
                        secondaryColor = secondaryColor,
                        lyrics = lyrics,
                        currentPositionProvider = currentPositionProvider,
                        onSeek = onSeek
                    )
                }
            }

            IconButton(
                onClick = onExit,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(24.dp)
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(GlassSurface)
            ) {
                Icon(Icons.Rounded.FullscreenExit, contentDescription = "Exit", tint = TextPure)
            }
        }
    }

    // ==========================================
    // MINI PLAYER, WAVE SCRUBBER & BOTTOM NAV
    // ==========================================
    @Composable
    private fun PremiumMiniPlayer(
        song: Song,
        artworkColor: Color,
        secondaryColor: Color,
        isPlaying: Boolean,
        isBuffering: Boolean,
        progressProvider: () -> Float,
        onExpand: () -> Unit,
        onTogglePlay: () -> Unit,
        onNext: () -> Unit,
        onPrev: () -> Unit
    ) {
        var dragOffset by remember { mutableFloatStateOf(0f) }

        // Smoothly rises when playing (1f) and recedes flat when paused (0f)
        val waveAmplitude by animateFloatAsState(
            targetValue = if (isPlaying) 1f else 0f,
            animationSpec = spring(
                dampingRatio = 0.72f,
                stiffness = Spring.StiffnessLow
            ),
            label = "waveAmplitude"
        )

        val infinite = rememberInfiniteTransition(label = "mini_fluid_physics")
        val spinAngle by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "spin"
        )
        val phaseFast by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2400, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phaseFast"
        )
        val phaseSlow by infinite.animateFloat(
            initialValue = (2f * Math.PI).toFloat(),
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "phaseSlow"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .shadow(
                    elevation = 28.dp,
                    shape = RoundedCornerShape(35.dp),
                    ambientColor = artworkColor.copy(alpha = if (MeloTheme.isLight) 0.72f else 0.55f),
                    spotColor = artworkColor.copy(alpha = if (MeloTheme.isLight) 0.80f else 0.65f)
                )
                .clip(RoundedCornerShape(35.dp))
                // 1. Opaque base so background text never bleeds through
                .background(MeloTheme.colors.miniPlayerBg)
                // 2. Bright Vivid Artwork Ambient Spotlight
                .background(
                    Brush.horizontalGradient(
                        0.0f to artworkColor.copy(alpha = if (MeloTheme.isLight) 0.60f else 0.62f),
                        0.48f to secondaryColor.copy(alpha = if (MeloTheme.isLight) 0.38f else 0.32f),
                        1.0f to artworkColor.copy(alpha = if (MeloTheme.isLight) 0.18f else 0.12f)
                    )
                )
                // 3. Specular Glass Rim Border
                .clickable { onExpand() }
                .pointerInput(song.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragOffset < -80f) onNext()
                            else if (dragOffset > 80f) onPrev()
                            dragOffset = 0f
                        },
                        onHorizontalDrag = { change, amount ->
                            change.consume()
                            dragOffset += amount
                        }
                    )
                }
        ) {
            // LAYER 1: Multi-Harmonic Cover-Art Fluid Waves at Bottom Edge
            // LAYER 1: Slim Tapered Silk Wave (Emerges & Ends at Both Sides of MiniPlayer)
            if (waveAmplitude > 0.005f) {
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(22.dp)
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 18.dp) // Aligns start/end tips inside the rounded capsule corners
                ) {
                    val w = size.width
                    val h = size.height
                    val anchorY = h - 3.dp.toPx() // Sits sleekly along the bottom edge

                    fun drawTaperedSilkWave(
                        freqA: Float,
                        freqB: Float,
                        phase1: Float,
                        phase2: Float,
                        maxAmpPx: Float,
                        ribbonColor: Color,
                        secondaryTint: Color,
                        strokeWidthPx: Float,
                        fillAlpha: Float
                    ) {
                        val wavePath = Path()
                        val steps = 64
                        val stepX = w / steps

                        // Upper undulating curve from Left Tip (0f) -> Right Tip (w)
                        for (i in 0..steps) {
                            val x = i * stepX
                            val nx = i.toFloat() / steps.toFloat()

                            // Raised-sine pinch envelope: strictly 0.0 at nx=0 and nx=1, smooth peak in middle
                            val s = sin(nx * Math.PI).toFloat().coerceAtLeast(0f)
                            val pinchEnvelope = s * s * kotlin.math.sqrt(s) // sin^2.5(pi * x)

                            val wave = sin(nx * freqA + phase1) * 0.65f +
                                    cos(nx * freqB - phase2) * 0.35f

                            val y =
                                anchorY - (kotlin.math.abs(wave) * maxAmpPx * pinchEnvelope * waveAmplitude) -
                                        (1.5.dp.toPx() * pinchEnvelope * waveAmplitude)

                            if (i == 0) wavePath.moveTo(x, anchorY)
                            else wavePath.lineTo(x, y)
                        }

                        // Draw the sleek glowing filament stroke (emerges from 0 at left, ends at 0 at right)
                        drawPath(
                            path = wavePath,
                            brush = Brush.horizontalGradient(
                                0.0f to Color.Transparent,
                                0.08f to ribbonColor.copy(alpha = 0.75f * waveAmplitude),
                                0.50f to secondaryTint.copy(alpha = 0.95f * waveAmplitude),
                                0.92f to ribbonColor.copy(alpha = 0.75f * waveAmplitude),
                                1.0f to Color.Transparent
                            ),
                            style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round),
                            blendMode = BlendMode.Screen
                        )

                        // Close back along the anchor baseline to create a slim, tapered lens glow
                        wavePath.lineTo(w, anchorY)
                        wavePath.lineTo(0f, anchorY)
                        wavePath.close()

                        drawPath(
                            path = wavePath,
                            brush = Brush.horizontalGradient(
                                0.0f to Color.Transparent,
                                0.12f to ribbonColor.copy(alpha = fillAlpha * 0.6f * waveAmplitude),
                                0.50f to secondaryTint.copy(alpha = fillAlpha * waveAmplitude),
                                0.88f to ribbonColor.copy(alpha = fillAlpha * 0.6f * waveAmplitude),
                                1.0f to Color.Transparent
                            ),
                            blendMode = BlendMode.Screen
                        )
                    }

                    // Secondary Cover-Art Silk Strand (Counter-flowing, wider harmonic)
                    drawTaperedSilkWave(
                        freqA = 8.5f,
                        freqB = 5.0f,
                        phase1 = phaseSlow,
                        phase2 = phaseFast,
                        maxAmpPx = 7.dp.toPx(),
                        ribbonColor = secondaryColor,
                        secondaryTint = artworkColor,
                        strokeWidthPx = 1.4.dp.toPx(),
                        fillAlpha = 0.28f
                    )

                    // Primary Cover-Art Silk Strand (Lead harmonic, crisp luminous filament)
                    drawTaperedSilkWave(
                        freqA = 6.0f,
                        freqB = 11.0f,
                        phase1 = phaseFast,
                        phase2 = phaseSlow,
                        maxAmpPx = 9.dp.toPx(),
                        ribbonColor = artworkColor,
                        secondaryTint = secondaryColor,
                        strokeWidthPx = 2.0.dp.toPx(),
                        fillAlpha = 0.42f
                    )
                }
            }

            // LAYER 2: Foreground Content & Transport Controls
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rotating Vinyl Disc Artwork
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = song.thumbnailUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                rotationZ = if (isPlaying) spinAngle else 0f
                            }
                    )
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(Color(0xD908080C))
                    )
                }

                Spacer(Modifier.width(12.dp))

                // Title & Artist
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = song.title,
                        color = TextPure,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        modifier = Modifier.basicMarquee()
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = song.artist,
                        color = TextMuted,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.width(4.dp))

                // Previous Track Button
                IconButton(
                    onClick = onPrev,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous",
                        tint = TextPure.copy(alpha = 0.90f),
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(Modifier.width(2.dp))

                // Coaxial Progress Ring + Glowing Play/Pause Orb
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .clickable { onTogglePlay() },
                    contentAlignment = Alignment.Center
                ) {
                    val progressTrackColor = MeloTheme.colors.divider
                    Canvas(modifier = Modifier.fillMaxSize().padding(2.dp)) {
                        val p = progressProvider()
                        drawCircle(
                            color = progressTrackColor,
                            style = Stroke(width = 2.4.dp.toPx())
                        )
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(artworkColor, secondaryColor, artworkColor)
                            ),
                            startAngle = -90f,
                            sweepAngle = 360f * p,
                            useCenter = false,
                            style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MeloTheme.colors.glassSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBuffering) {
                            CircularProgressIndicator(
                                color = TextPure,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                        } else {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = TextPure,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.width(2.dp))

                // Next Track Button
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next",
                        tint = TextPure.copy(alpha = 0.90f),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }

    @Composable
    private fun InteractiveWaveScrubber(
        accentColor: Color,
        isPlaying: Boolean = true,
        currentPositionProvider: () -> Float,
        totalDurationProvider: () -> Float,
        modifier: Modifier = Modifier,
        onUserSeekingChange: (Boolean) -> Unit,
        onSeek: (Float) -> Unit
    ) {
        val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current
        val currentPosMs = currentPositionProvider()
        val totalDurMs = totalDurationProvider().coerceAtLeast(1000f)
        val progress = (currentPosMs / totalDurMs).coerceIn(0f, 1f)

        var isDraggingThumb by remember { mutableStateOf(false) }

        // Smoothly flattens the wave when paused and expands it when playing
        val waveAmplitude by animateFloatAsState(
            targetValue = if (isPlaying && !isDraggingThumb) 5.5f else if (isDraggingThumb) 2.5f else 0f,
            animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
            label = "scrubber_wave_amp"
        )
        val thumbScale by animateFloatAsState(
            targetValue = if (isDraggingThumb) 1.45f else 1f,
            animationSpec = spring(dampingRatio = 0.55f, stiffness = 500f),
            label = "scrubber_thumb_scale"
        )
        val thumbHaloAlpha by animateFloatAsState(
            targetValue = if (isDraggingThumb) 0.38f else 0f,
            animationSpec = tween(180),
            label = "scrubber_halo_alpha"
        )

        val infinite = rememberInfiniteTransition(label = "wave_phase")
        val wavePhase by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                tween(2200, easing = LinearEasing),
                RepeatMode.Restart
            ),
            label = "phase"
        )

        fun formatTime(ms: Float): String {
            val totalSeconds = (ms / 1000f).toLong().coerceAtLeast(0L)
            val mins = totalSeconds / 60
            val secs = totalSeconds % 60
            return "%d:%02d".format(mins, secs)
        }

        val thumbColor = TextPure
        Column(modifier = modifier) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .pointerInput(totalDurMs) {
                        detectTapGestures { offset ->
                            haptics.performHapticFeedback(
                                androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove
                            )
                            val pct = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            onSeek(pct * totalDurMs)
                        }
                    }
                    .pointerInput(totalDurMs) {
                        detectHorizontalDragGestures(
                            onDragStart = {
                                isDraggingThumb = true
                                onUserSeekingChange(true)
                                haptics.performHapticFeedback(
                                    androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress
                                )
                            },
                            onDragEnd = {
                                isDraggingThumb = false
                                onUserSeekingChange(false)
                            },
                            onDragCancel = {
                                isDraggingThumb = false
                                onUserSeekingChange(false)
                            }
                        ) { change, _ ->
                            change.consume()
                            val pct = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            onSeek(pct * totalDurMs)
                        }
                    }
            ) {
                val inactiveTrackColor = MeloTheme.colors.divider
                Canvas(Modifier.fillMaxSize()) {
                    val midY = size.height / 2f
                    val edgePad = 7.dp.toPx()
                    val startX = edgePad
                    val endX = (size.width - edgePad).coerceAtLeast(startX)
                    val trackWidth = (endX - startX).coerceAtLeast(1f)
                    val activeX = startX + trackWidth * progress
                    val trackStrokePx = 3.6.dp.toPx()
                    val activeStrokePx = 4.2.dp.toPx()

                    // Inactive track line
                    drawLine(
                        color = inactiveTrackColor,
                        start = Offset(activeX, midY),
                        end = Offset(endX, midY),
                        strokeWidth = trackStrokePx,
                        cap = StrokeCap.Round
                    )

                    // Active sinusoidal wave path with smooth tapered entry and thumb exit
                    if (activeX > startX + 1f) {
                        val wavePath = Path()
                        val step = 3.dp.toPx()
                        val startFadeLen = 28.dp.toPx()
                        val endFadeLen = 18.dp.toPx()
                        var x = startX
                        wavePath.moveTo(startX, midY)
                        while (x < activeX) {
                            val distFromStart = x - startX
                            val distFromEnd = activeX - x
                            val startEnv = (distFromStart / startFadeLen).coerceIn(0f, 1f)
                            val endEnv = (distFromEnd / endFadeLen).coerceIn(0f, 1f)
                            val envelope = startEnv * endEnv
                            val y = midY + sin((distFromStart * 0.045f) + wavePhase) * waveAmplitude * envelope
                            wavePath.lineTo(x, y)
                            x += step
                        }
                        wavePath.lineTo(activeX, midY)
                        drawPath(
                            path = wavePath,
                            color = accentColor,
                            style = Stroke(
                                width = activeStrokePx,
                                cap = StrokeCap.Round,
                                join = androidx.compose.ui.graphics.StrokeJoin.Round
                            )
                        )
                    } else {
                        drawLine(
                            color = accentColor,
                            start = Offset(startX, midY),
                            end = Offset(activeX, midY),
                            strokeWidth = activeStrokePx,
                            cap = StrokeCap.Round
                        )
                    }

                    // Interactive Halo when user is scrubbing
                    if (thumbHaloAlpha > 0.01f) {
                        drawCircle(
                            color = accentColor.copy(alpha = thumbHaloAlpha),
                            radius = 16.dp.toPx() * thumbScale,
                            center = Offset(activeX, midY)
                        )
                    }

                    // Scrubber thumb
                    drawCircle(
                        color = thumbColor,
                        radius = 7.dp.toPx() * thumbScale,
                        center = Offset(activeX, midY)
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    formatTime(currentPosMs),
                    fontSize = 11.sp,
                    color = if (isDraggingThumb) TextPure else TextMuted,
                    fontWeight = if (isDraggingThumb) FontWeight.Bold else FontWeight.Normal
                )
                Text(formatTime(totalDurMs), fontSize = 11.sp, color = TextMuted)
            }
        }
    }

    @Composable
    private fun MeloBottomNav(
        selectedTab: MeloTab,
        onSelectTab: (MeloTab) -> Unit,
        modifier: Modifier = Modifier
    ) {
        val haptics = androidx.compose.ui.platform.LocalHapticFeedback.current

        val smoothActiveTint by animateColorAsState(
            targetValue = MeloTheme.tabTint(selectedTab),
            animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
            label = "nav_capsule_tint"
        )

        Row(
            modifier = modifier
                .shadow(
                    elevation = 22.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = smoothActiveTint.copy(alpha = 0.45f),
                    spotColor = smoothActiveTint.copy(alpha = 0.55f)
                )
                .clip(RoundedCornerShape(32.dp))
                .background(MeloTheme.colors.navBg)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MeloTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()

                val pressScale by animateFloatAsState(
                    targetValue = if (isPressed) 0.86f else if (isSelected) 1.04f else 1f,
                    animationSpec = spring(dampingRatio = 0.50f, stiffness = 440f),
                    label = "nav_tab_press_scale"
                )
                val iconBounce by animateFloatAsState(
                    targetValue = if (isSelected) 1.12f else 1f,
                    animationSpec = spring(dampingRatio = 0.46f, stiffness = 420f),
                    label = "nav_icon_bounce"
                )
                val pillBgAlpha by animateFloatAsState(
                    targetValue = if (isSelected) 1f else 0f,
                    animationSpec = spring(dampingRatio = 0.70f, stiffness = 380f),
                    label = "nav_pill_bg_alpha"
                )

                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .scale(pressScale)
                        .clip(RoundedCornerShape(22.dp))
                        .background(MeloTheme.tabTint(tab).copy(alpha = pillBgAlpha))
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null
                        ) {
                            if (!isSelected) {
                                haptics.performHapticFeedback(
                                    androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove
                                )
                            }
                            onSelectTab(tab)
                        }
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (isSelected) Color(0xFF0B0B10) else TextMuted,
                        modifier = Modifier
                            .size(20.dp)
                            .scale(iconBounce)
                    )
                    AnimatedVisibility(
                        visible = isSelected,
                        enter = expandHorizontally(
                            expandFrom = Alignment.Start,
                            animationSpec = spring(dampingRatio = 0.58f, stiffness = 380f)
                        ) + fadeIn(tween(160)),
                        exit = shrinkHorizontally(
                            shrinkTowards = Alignment.Start,
                            animationSpec = spring(dampingRatio = 0.80f, stiffness = 440f)
                        ) + fadeOut(tween(110))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = tab.label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0B0B10)
                            )
                        }
                    }
                }
            }
        }
    }
}
