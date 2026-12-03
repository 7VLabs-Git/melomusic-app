// File: app/src/main/java/com/melomusic/app/playback/SleepTimerManager.kt
package com.melomusic.app.playback

import android.content.Context
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SleepTimerState(
    val remainingMs: Long = 0L,
    val totalDurationMs: Long = 0L,
    val selectedPresetMinutes: Int? = null,
    val stopAfterCurrentTrack: Boolean = false,
    val fadeOutEnabled: Boolean = true
) {
    val isActive: Boolean
        get() = remainingMs > 0L || stopAfterCurrentTrack
}

/**
 * Drift-free sleep timer backed by [SystemClock.elapsedRealtime] with smooth audio fade-out
 * and "end of current track" support.
 */
class SleepTimerManager(context: Context, private val scope: CoroutineScope) {
    private val prefs = context.getSharedPreferences("melo_vault", Context.MODE_PRIVATE)
    private var timerJob: Job? = null
    private var endElapsedRealtimeMs: Long = 0L

    private val _state = MutableStateFlow(
        SleepTimerState(
            fadeOutEnabled = prefs.getBoolean("sleep_timer_fade_out", true)
        )
    )
    val state: StateFlow<SleepTimerState> = _state.asStateFlow()

    fun setFadeOutEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("sleep_timer_fade_out", enabled).apply()
        _state.value = _state.value.copy(fadeOutEnabled = enabled)
    }

    fun startTimer(
        minutes: Int,
        onVolumeChange: (Float) -> Unit,
        onTimerComplete: () -> Unit
    ) {
        timerJob?.cancel()
        onVolumeChange(1f)

        if (minutes <= 0) {
            endElapsedRealtimeMs = 0L
            _state.value = _state.value.copy(
                remainingMs = 0L,
                totalDurationMs = 0L,
                selectedPresetMinutes = null,
                stopAfterCurrentTrack = false
            )
            return
        }

        val totalMs = minutes * 60_000L
        endElapsedRealtimeMs = SystemClock.elapsedRealtime() + totalMs
        _state.value = _state.value.copy(
            remainingMs = totalMs,
            totalDurationMs = totalMs,
            selectedPresetMinutes = minutes,
            stopAfterCurrentTrack = false
        )

        timerJob = scope.launch {
            val fadeWindowMs = 4_000L
            while (true) {
                val remaining = (endElapsedRealtimeMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
                _state.value = _state.value.copy(remainingMs = remaining)

                if (remaining <= 0L) {
                    onTimerComplete()
                    delay(180L)
                    onVolumeChange(1f)
                    endElapsedRealtimeMs = 0L
                    _state.value = _state.value.copy(
                        remainingMs = 0L,
                        totalDurationMs = 0L,
                        selectedPresetMinutes = null
                    )
                    break
                }

                if (_state.value.fadeOutEnabled && remaining <= fadeWindowMs) {
                    val volume = (remaining.toFloat() / fadeWindowMs.toFloat()).coerceIn(0.05f, 1f)
                    onVolumeChange(volume)
                    delay(150L)
                } else {
                    delay(500L)
                }
            }
        }
    }

    fun extendTimer(extraMinutes: Int, onVolumeChange: (Float) -> Unit) {
        if (extraMinutes <= 0 || _state.value.remainingMs <= 0L) return
        val extraMs = extraMinutes * 60_000L
        endElapsedRealtimeMs += extraMs
        onVolumeChange(1f)
        val newRemaining = (endElapsedRealtimeMs - SystemClock.elapsedRealtime()).coerceAtLeast(0L)
        _state.value = _state.value.copy(
            remainingMs = newRemaining,
            totalDurationMs = maxOf(_state.value.totalDurationMs + extraMs, newRemaining),
            selectedPresetMinutes = null
        )
    }

    fun setStopAfterCurrentTrack(enabled: Boolean, onRestoreVolume: () -> Unit) {
        timerJob?.cancel()
        endElapsedRealtimeMs = 0L
        onRestoreVolume()
        _state.value = _state.value.copy(
            remainingMs = 0L,
            totalDurationMs = 0L,
            selectedPresetMinutes = null,
            stopAfterCurrentTrack = enabled
        )
    }

    fun consumeStopAfterCurrentTrack(): Boolean {
        if (!_state.value.stopAfterCurrentTrack) return false
        _state.value = _state.value.copy(stopAfterCurrentTrack = false)
        return true
    }

    fun cancel(onRestoreVolume: () -> Unit) {
        timerJob?.cancel()
        endElapsedRealtimeMs = 0L
        onRestoreVolume()
        _state.value = _state.value.copy(
            remainingMs = 0L,
            totalDurationMs = 0L,
            selectedPresetMinutes = null,
            stopAfterCurrentTrack = false
        )
    }

    fun release() {
        timerJob?.cancel()
    }
}

fun formatSleepTimerCountdown(remainingMs: Long): String {
    val totalSeconds = ((remainingMs + 999L) / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0L) {
        "%d:%02d:%02d".format(hours, minutes, seconds)
    } else {
        "%02d:%02d".format(minutes, seconds)
    }
}
