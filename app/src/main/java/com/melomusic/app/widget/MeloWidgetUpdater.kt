// File: app/src/main/java/com/melomusic/app/widget/MeloWidgetUpdater.kt
package com.melomusic.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.util.LruCache
import android.widget.RemoteViews
import com.melomusic.app.MainActivity
import com.melomusic.app.R
import com.melomusic.app.data.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.net.HttpURLConnection
import java.net.URL

object MeloWidgetUpdater {
    const val ACTION_PLAY_PAUSE = "com.melomusic.app.widget.ACTION_PLAY_PAUSE"
    const val ACTION_NEXT = "com.melomusic.app.widget.ACTION_NEXT"
    const val ACTION_PREV = "com.melomusic.app.widget.ACTION_PREV"

    private const val PREFS_NAME = "melo_widget_state"
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val rawBitmapCache = LruCache<String, Bitmap>(8)

    data class WidgetSnapshot(
        val title: String,
        val artist: String,
        val artworkUrl: String,
        val isPlaying: Boolean
    )

    fun saveAndUpdateAll(context: Context, song: Song?, isPlaying: Boolean) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val snapshot = if (song != null) {
            WidgetSnapshot(
                title = song.title.ifBlank { "Melo Music" },
                artist = song.artist.ifBlank { "Unknown Artist" },
                artworkUrl = song.thumbnailUrl,
                isPlaying = isPlaying
            ).also {
                prefs.edit()
                    .putString("title", it.title)
                    .putString("artist", it.artist)
                    .putString("artwork_url", it.artworkUrl)
                    .putBoolean("is_playing", it.isPlaying)
                    .apply()
            }
        } else {
            loadSnapshot(context).copy(isPlaying = false).also {
                prefs.edit().putBoolean("is_playing", false).apply()
            }
        }
        pushSnapshotToWidgets(context, snapshot)
    }

    fun refreshAllFromSavedState(context: Context) {
        pushSnapshotToWidgets(context, loadSnapshot(context))
    }

    private fun loadSnapshot(context: Context): WidgetSnapshot {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return WidgetSnapshot(
            title = prefs.getString("title", "Melo Music") ?: "Melo Music",
            artist = prefs.getString("artist", "Tap to play") ?: "Tap to play",
            artworkUrl = prefs.getString("artwork_url", "") ?: "",
            isPlaying = prefs.getBoolean("is_playing", false)
        )
    }

    private fun pushSnapshotToWidgets(context: Context, snapshot: WidgetSnapshot) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext)
        val cachedRaw = snapshot.artworkUrl.takeIf { it.isNotBlank() }?.let { rawBitmapCache.get(it) }

        applyViews(appContext, manager, snapshot, cachedRaw)

        if (snapshot.artworkUrl.isNotBlank() && cachedRaw == null) {
            scope.launch {
                val downloaded = fetchBitmap(snapshot.artworkUrl)
                if (downloaded != null) {
                    rawBitmapCache.put(snapshot.artworkUrl, downloaded)
                    applyViews(appContext, manager, snapshot, downloaded)
                }
            }
        }
    }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    private fun applyViews(
        context: Context,
        manager: AppWidgetManager,
        snapshot: WidgetSnapshot,
        rawArt: Bitmap?
    ) {
        val openAppIntent = PendingIntent.getActivity(
            context,
            100,
            Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val playPausePi = actionPendingIntent(context, ACTION_PLAY_PAUSE, 101)
        val nextPi = actionPendingIntent(context, ACTION_NEXT, 102)
        val prevPi = actionPendingIntent(context, ACTION_PREV, 103)
        val playPauseIcon = if (snapshot.isPlaying) R.drawable.ic_widget_pause else R.drawable.ic_widget_play

        // 1. Pill Widget
        val pillIds = manager.getAppWidgetIds(ComponentName(context, MeloPillWidgetProvider::class.java))
        if (pillIds.isNotEmpty()) {
            val circleArt = rawArt?.let { toCircleBitmap(it, 140) }
            val views = RemoteViews(context.packageName, R.layout.widget_melo_pill).apply {
                setTextViewText(R.id.widget_pill_title, snapshot.title)
                setTextViewText(R.id.widget_pill_artist, snapshot.artist)
                setImageViewResource(R.id.widget_pill_play_pause, playPauseIcon)
                if (circleArt != null) {
                    setImageViewBitmap(R.id.widget_pill_art, circleArt)
                } else {
                    setImageViewResource(R.id.widget_pill_art, R.mipmap.ic_launcher_round)
                }
                setOnClickPendingIntent(R.id.widget_pill_root, openAppIntent)
                setOnClickPendingIntent(R.id.widget_pill_prev, prevPi)
                setOnClickPendingIntent(R.id.widget_pill_play_pause, playPausePi)
                setOnClickPendingIntent(R.id.widget_pill_next, nextPi)
            }
            manager.updateAppWidget(pillIds, views)
        }

        // 2. Aura Card Widget
        val cardIds = manager.getAppWidgetIds(ComponentName(context, MeloCardWidgetProvider::class.java))
        if (cardIds.isNotEmpty()) {
            val roundedArt = rawArt?.let { toRoundedBitmap(it, 200, 32f) }
            val views = RemoteViews(context.packageName, R.layout.widget_melo_card).apply {
                setTextViewText(R.id.widget_card_title, snapshot.title)
                setTextViewText(R.id.widget_card_artist, snapshot.artist)
                setImageViewResource(R.id.widget_card_play_pause, playPauseIcon)
                if (roundedArt != null) {
                    setImageViewBitmap(R.id.widget_card_art, roundedArt)
                } else {
                    setImageViewResource(R.id.widget_card_art, R.drawable.widget_art_placeholder)
                }
                setOnClickPendingIntent(R.id.widget_card_root, openAppIntent)
                setOnClickPendingIntent(R.id.widget_card_play_pause, playPausePi)
                setOnClickPendingIntent(R.id.widget_card_next, nextPi)
                setOnClickPendingIntent(R.id.widget_card_prev, prevPi)
            }
            manager.updateAppWidget(cardIds, views)
        }

        // 3. Square Cover Widget
        val squareIds = manager.getAppWidgetIds(ComponentName(context, MeloSquareWidgetProvider::class.java))
        if (squareIds.isNotEmpty()) {
            val squareArt = rawArt?.let { toRoundedBitmap(it, 360, 48f) }
            val views = RemoteViews(context.packageName, R.layout.widget_melo_square).apply {
                setTextViewText(R.id.widget_square_title, snapshot.title)
                setTextViewText(R.id.widget_square_artist, snapshot.artist)
                setImageViewResource(R.id.widget_square_play_pause, playPauseIcon)
                if (squareArt != null) {
                    setImageViewBitmap(R.id.widget_square_art, squareArt)
                } else {
                    setImageViewResource(R.id.widget_square_art, R.drawable.widget_art_placeholder)
                }
                setOnClickPendingIntent(R.id.widget_square_root, openAppIntent)
                setOnClickPendingIntent(R.id.widget_square_next, nextPi)
                setOnClickPendingIntent(R.id.widget_square_play_pause, playPausePi)
            }
            manager.updateAppWidget(squareIds, views)
        }
    }

    private fun actionPendingIntent(context: Context, action: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MeloWidgetActionReceiver::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun fetchBitmap(urlStr: String): Bitmap? = runCatching {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000
            readTimeout = 5000
            doInput = true
        }
        try {
            conn.connect()
            val bytes = conn.inputStream.use { it.readBytes() }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            var sampleSize = 1
            val maxDim = maxOf(bounds.outWidth, bounds.outHeight)
            while (maxDim / sampleSize > 360) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
        } finally {
            conn.disconnect()
        }
    }.getOrNull()

    private fun toCircleBitmap(source: Bitmap, sizePx: Int): Bitmap {
        val scaled = Bitmap.createScaledBitmap(source, sizePx, sizePx, true)
        val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        }
        val r = sizePx / 2f
        canvas.drawCircle(r, r, r, paint)
        if (scaled !== source) scaled.recycle()
        return out
    }

    private fun toRoundedBitmap(source: Bitmap, sizePx: Int, radiusPx: Float): Bitmap {
        val scaled = Bitmap.createScaledBitmap(source, sizePx, sizePx, true)
        val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        }
        val rect = RectF(0f, 0f, sizePx.toFloat(), sizePx.toFloat())
        canvas.drawRoundRect(rect, radiusPx, radiusPx, paint)
        if (scaled !== source) scaled.recycle()
        return out
    }
}
