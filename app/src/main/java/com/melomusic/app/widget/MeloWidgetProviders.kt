// File: app/src/main/java/com/melomusic/app/widget/MeloWidgetProviders.kt
package com.melomusic.app.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import com.melomusic.app.MainActivity
import com.melomusic.app.playback.MusicService

class MeloPillWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        MeloWidgetUpdater.refreshAllFromSavedState(context)
    }
}

class MeloCardWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        MeloWidgetUpdater.refreshAllFromSavedState(context)
    }
}

class MeloSquareWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        MeloWidgetUpdater.refreshAllFromSavedState(context)
    }
}

class MeloWidgetActionReceiver : BroadcastReceiver() {
    @OptIn(UnstableApi::class)
    override fun onReceive(context: Context, intent: Intent) {
        val service = MusicService.activeInstance
        if (service == null) {
            val launch = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            context.startActivity(launch)
            return
        }

        when (intent.action) {
            MeloWidgetUpdater.ACTION_PLAY_PAUSE -> service.togglePlayPauseFromWidget()
            MeloWidgetUpdater.ACTION_NEXT -> service.skipToNextTrack()
            MeloWidgetUpdater.ACTION_PREV -> service.skipToPreviousTrack()
        }
    }
}
