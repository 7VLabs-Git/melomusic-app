// File: app/src/main/java/com/melomusic/app/playback/MeloEqualizerManager.kt
package com.melomusic.app.playback

import android.content.Context
import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import androidx.media3.common.C
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EqBandUi(
    val index: Int,
    val centerFreqHz: Int,
    val label: String,
    val levelMb: Short
)

data class EqPresetDef(
    val name: String,
    val gainsPercent: List<Float> // -1f..1f across 5 standard bands
)

data class MeloEqState(
    val isEnabled: Boolean = false,
    val activePreset: String = "Flat",
    val minLevelMb: Short = -1500,
    val maxLevelMb: Short = 1500,
    val bands: List<EqBandUi> = defaultBands(),
    val bassBoostStrength: Int = 0, // 0..1000
    val virtualizerStrength: Int = 0, // 0..1000
    val isAttached: Boolean = false
)

private fun defaultBands(): List<EqBandUi> = listOf(
    EqBandUi(0, 60, "60Hz", 0),
    EqBandUi(1, 230, "230Hz", 0),
    EqBandUi(2, 910, "910Hz", 0),
    EqBandUi(3, 3600, "3.6kHz", 0),
    EqBandUi(4, 14000, "14kHz", 0)
)

object MeloEqualizerManager {
    private const val PREFS = "melo_equalizer_prefs"
    private const val KEY_ENABLED = "eq_enabled"
    private const val KEY_PRESET = "eq_preset"
    private const val KEY_BASS = "eq_bass"
    private const val KEY_VIRT = "eq_virt"
    private const val KEY_BAND_PREFIX = "eq_band_"

    val presets: List<EqPresetDef> = listOf(
        EqPresetDef("Flat", listOf(0f, 0f, 0f, 0f, 0f)),
        EqPresetDef("Bass Boost", listOf(0.55f, 0.32f, 0.0f, 0.06f, 0.12f)),
        EqPresetDef("Pop", listOf(-0.10f, 0.22f, 0.40f, 0.25f, -0.05f)),
        EqPresetDef("Rock", listOf(0.38f, 0.20f, -0.14f, 0.28f, 0.42f)),
        EqPresetDef("Hip-Hop", listOf(0.48f, 0.28f, -0.08f, 0.12f, 0.26f)),
        EqPresetDef("Electronic", listOf(0.44f, 0.16f, -0.18f, 0.24f, 0.48f)),
        EqPresetDef("Vocal", listOf(-0.22f, 0.06f, 0.44f, 0.34f, 0.05f)),
        EqPresetDef("Jazz", listOf(0.28f, 0.12f, -0.10f, 0.18f, 0.32f)),
        EqPresetDef("Classical", listOf(0.30f, 0.18f, -0.06f, 0.24f, 0.30f))
    )

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var currentSessionId: Int = C.AUDIO_SESSION_ID_UNSET
    private var appContext: Context? = null

    private val _state = MutableStateFlow(MeloEqState())
    val state: StateFlow<MeloEqState> = _state.asStateFlow()

    fun init(context: Context) {
        if (appContext != null) return
        appContext = context.applicationContext
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val enabled = prefs.getBoolean(KEY_ENABLED, false)
        val preset = prefs.getString(KEY_PRESET, "Flat") ?: "Flat"
        val bass = prefs.getInt(KEY_BASS, 0).coerceIn(0, 1000)
        val virt = prefs.getInt(KEY_VIRT, 0).coerceIn(0, 1000)
        val savedBands = defaultBands().map { b ->
            b.copy(levelMb = prefs.getInt("$KEY_BAND_PREFIX${b.index}", 0).toShort())
        }
        _state.value = MeloEqState(
            isEnabled = enabled,
            activePreset = preset,
            bands = savedBands,
            bassBoostStrength = bass,
            virtualizerStrength = virt
        )

        MusicService.onAudioSessionChanged = { sessionId ->
            attachToSession(sessionId)
        }
        if (MusicService.activeAudioSessionId != C.AUDIO_SESSION_ID_UNSET) {
            attachToSession(MusicService.activeAudioSessionId)
        }
    }

    @Synchronized
    fun attachToSession(sessionId: Int) {
        if (sessionId == C.AUDIO_SESSION_ID_UNSET || sessionId == 0) return
        if (sessionId == currentSessionId && equalizer != null) return
        releaseEffects()
        currentSessionId = sessionId

        runCatching {
            val eq = Equalizer(0, sessionId)
            val range = eq.bandLevelRange
            val minMb = range.getOrNull(0) ?: (-1500).toShort()
            val maxMb = range.getOrNull(1) ?: 1500.toShort()
            val count = eq.numberOfBands.toInt().coerceAtLeast(1)
            val prefs = appContext?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

            val hwBands = (0 until count).map { idx ->
                val shortIdx = idx.toShort()
                val hz = eq.getCenterFreq(shortIdx) / 1000
                val savedMb = (prefs?.getInt("$KEY_BAND_PREFIX$idx", 0) ?: 0)
                    .coerceIn(minMb.toInt(), maxMb.toInt())
                    .toShort()
                eq.setBandLevel(shortIdx, savedMb)
                EqBandUi(
                    index = idx,
                    centerFreqHz = hz,
                    label = formatFreqLabel(hz),
                    levelMb = savedMb
                )
            }
            eq.enabled = _state.value.isEnabled
            equalizer = eq

            runCatching {
                bassBoost = BassBoost(0, sessionId).apply {
                    if (strengthSupported) setStrength(_state.value.bassBoostStrength.toShort())
                    enabled = _state.value.isEnabled
                }
            }
            runCatching {
                virtualizer = Virtualizer(0, sessionId).apply {
                    if (strengthSupported) setStrength(_state.value.virtualizerStrength.toShort())
                    enabled = _state.value.isEnabled
                }
            }

            _state.value = _state.value.copy(
                minLevelMb = minMb,
                maxLevelMb = maxMb,
                bands = hwBands,
                isAttached = true
            )
        }.onFailure {
            _state.value = _state.value.copy(isAttached = false)
        }
    }

    fun setEnabled(enabled: Boolean) {
        _state.value = _state.value.copy(isEnabled = enabled)
        runCatching { equalizer?.enabled = enabled }
        runCatching { bassBoost?.enabled = enabled }
        runCatching { virtualizer?.enabled = enabled }
        persist { putBoolean(KEY_ENABLED, enabled) }
    }

    fun setBandLevel(index: Int, levelMb: Short) {
        val cur = _state.value
        val clamped = levelMb.toInt().coerceIn(cur.minLevelMb.toInt(), cur.maxLevelMb.toInt()).toShort()
        val updated = cur.bands.map { if (it.index == index) it.copy(levelMb = clamped) else it }
        _state.value = cur.copy(bands = updated, activePreset = "Custom")
        runCatching { equalizer?.setBandLevel(index.toShort(), clamped) }
        persist {
            putInt("$KEY_BAND_PREFIX$index", clamped.toInt())
            putString(KEY_PRESET, "Custom")
        }
    }

    fun applyPreset(presetName: String) {
        val preset = presets.firstOrNull { it.name.equals(presetName, ignoreCase = true) } ?: return
        val cur = _state.value
        val rangeHalf = ((cur.maxLevelMb - cur.minLevelMb) / 2f).coerceAtLeast(100f)
        val count = cur.bands.size.coerceAtLeast(1)
        val updated = cur.bands.mapIndexed { idx, band ->
            val ratio = if (count == 1) 0f else idx.toFloat() / (count - 1).toFloat()
            val mappedIdx = (ratio * (preset.gainsPercent.size - 1)).toInt()
                .coerceIn(0, preset.gainsPercent.lastIndex)
            val targetMb = (preset.gainsPercent[mappedIdx] * rangeHalf)
                .toInt()
                .coerceIn(cur.minLevelMb.toInt(), cur.maxLevelMb.toInt())
                .toShort()
            runCatching { equalizer?.setBandLevel(idx.toShort(), targetMb) }
            band.copy(levelMb = targetMb)
        }
        val autoEnabled = if (presetName == "Flat") cur.isEnabled else true
        _state.value = cur.copy(
            isEnabled = autoEnabled,
            activePreset = preset.name,
            bands = updated
        )
        runCatching { equalizer?.enabled = autoEnabled }
        runCatching { bassBoost?.enabled = autoEnabled }
        runCatching { virtualizer?.enabled = autoEnabled }
        persist {
            putBoolean(KEY_ENABLED, autoEnabled)
            putString(KEY_PRESET, preset.name)
            updated.forEach { putInt("$KEY_BAND_PREFIX${it.index}", it.levelMb.toInt()) }
        }
    }

    fun setBassBoost(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        _state.value = _state.value.copy(bassBoostStrength = clamped)
        runCatching {
            bassBoost?.let {
                if (it.strengthSupported) it.setStrength(clamped.toShort())
            }
        }
        persist { putInt(KEY_BASS, clamped) }
    }

    fun setVirtualizer(strength: Int) {
        val clamped = strength.coerceIn(0, 1000)
        _state.value = _state.value.copy(virtualizerStrength = clamped)
        runCatching {
            virtualizer?.let {
                if (it.strengthSupported) it.setStrength(clamped.toShort())
            }
        }
        persist { putInt(KEY_VIRT, clamped) }
    }

    fun reset() {
        applyPreset("Flat")
        setBassBoost(0)
        setVirtualizer(0)
    }

    private fun releaseEffects() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        equalizer = null
        bassBoost = null
        virtualizer = null
    }

    private fun persist(block: android.content.SharedPreferences.Editor.() -> Unit) {
        appContext?.getSharedPreferences(PREFS, Context.MODE_PRIVATE)?.edit()?.apply(block)?.apply()
    }

    private fun formatFreqLabel(hz: Int): String = when {
        hz >= 1000 -> {
            val khz = hz / 1000f
            if (khz % 1f == 0f) "${khz.toInt()}k" else String.format("%.1fk", khz)
        }
        else -> "$hz"
    }
}
