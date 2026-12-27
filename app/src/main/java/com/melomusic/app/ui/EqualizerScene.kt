// File: app/src/main/java/com/melomusic/app/ui/EqualizerScene.kt
// Equalizer concept inspired by Echo Music (https://github.com/EchoMusicApp/Echo-Music).
package com.melomusic.app.ui

import android.content.Intent
import android.media.audiofx.AudioEffect
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melomusic.app.playback.MeloEqualizerManager
import com.melomusic.app.playback.MusicService
import kotlin.math.roundToInt

@Composable
fun EqualizerScene(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by MeloEqualizerManager.state.collectAsState()
    val bgVoid = MeloTheme.colors.voidBg
    val cardBg = MeloTheme.colors.cardSurface
    val border = MeloTheme.colors.border
    val textPure = MeloTheme.colors.textPure
    val textMuted = MeloTheme.colors.textMuted
    val accent = MeloTheme.accentGold

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgVoid)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        // Header Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MeloTheme.colors.glassSurface)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = textPure,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(
                text = "Equalizer",
                color = textPure,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { MeloEqualizerManager.reset() }) {
                Icon(
                    imageVector = Icons.Outlined.RestartAlt,
                    contentDescription = "Reset",
                    tint = textMuted,
                    modifier = Modifier.size(21.dp)
                )
            }
            IconButton(
                onClick = {
                    val intent = Intent(AudioEffect.ACTION_DISPLAY_AUDIO_EFFECT_CONTROL_PANEL).apply {
                        putExtra(AudioEffect.EXTRA_AUDIO_SESSION, MusicService.activeAudioSessionId)
                        putExtra(AudioEffect.EXTRA_PACKAGE_NAME, context.packageName)
                        putExtra(AudioEffect.EXTRA_CONTENT_TYPE, AudioEffect.CONTENT_TYPE_MUSIC)
                    }
                    runCatching { context.startActivity(intent) }.onFailure {
                        Toast.makeText(context, "System equalizer not available", Toast.LENGTH_SHORT).show()
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = "System Equalizer",
                    tint = textMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Master Enable Toggle Card
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(cardBg)
                .border(1.dp, border, RoundedCornerShape(18.dp))
                .clickable { MeloEqualizerManager.setEnabled(!state.isEnabled) }
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Enable Equalizer",
                    color = textPure,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = if (state.isEnabled) "Active • ${state.activePreset}" else "Off",
                    color = if (state.isEnabled) accent else textMuted,
                    fontSize = 12.sp
                )
            }
            Switch(
                checked = state.isEnabled,
                onCheckedChange = { MeloEqualizerManager.setEnabled(it) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.Black,
                    checkedTrackColor = accent
                )
            )
        }

        Spacer(Modifier.height(18.dp))

        // Presets Strip
        Text(
            text = "PRESETS",
            color = textMuted,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(start = 4.dp, bottom = 10.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MeloEqualizerManager.presets.forEach { preset ->
                val selected = state.activePreset.equals(preset.name, ignoreCase = true)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(if (selected) accent else cardBg)
                        .border(1.dp, if (selected) accent else border, RoundedCornerShape(50))
                        .clickable { MeloEqualizerManager.applyPreset(preset.name) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = preset.name,
                        color = if (selected) Color(0xFF0A0A11) else textPure,
                        fontSize = 12.5.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }

        Spacer(Modifier.height(20.dp))

        // Vertical Frequency Bands Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (state.isEnabled) 1f else 0.5f)
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(1.dp, border, RoundedCornerShape(20.dp))
                .padding(horizontal = 14.dp, vertical = 18.dp)
        ) {
            Text(
                text = "FREQUENCY BANDS",
                color = textMuted,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(start = 4.dp, bottom = 14.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                state.bands.forEach { band ->
                    val db = band.levelMb / 100f
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (db >= 0) "+${db.roundToInt()}" else "${db.roundToInt()}",
                            color = if (state.isEnabled && band.levelMb != 0.toShort()) accent else textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Slider(
                            value = band.levelMb.toFloat(),
                            onValueChange = {
                                MeloEqualizerManager.setBandLevel(band.index, it.roundToInt().toShort())
                            },
                            enabled = state.isEnabled,
                            valueRange = state.minLevelMb.toFloat()..state.maxLevelMb.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = accent,
                                activeTrackColor = accent,
                                inactiveTrackColor = MeloTheme.colors.divider
                            ),
                            modifier = Modifier
                                .graphicsLayer {
                                    rotationZ = 270f
                                    transformOrigin = TransformOrigin(0f, 0f)
                                }
                                .layout { measurable, constraints ->
                                    val placeable = measurable.measure(
                                        Constraints(
                                            minWidth = constraints.minHeight,
                                            maxWidth = constraints.maxHeight,
                                            minHeight = constraints.minWidth,
                                            maxHeight = constraints.maxHeight
                                        )
                                    )
                                    layout(placeable.height, placeable.width) {
                                        placeable.place(-placeable.width, 0)
                                    }
                                }
                                .width(170.dp)
                                .height(42.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = band.label,
                            color = textMuted,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Bass Boost & Virtualizer Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (state.isEnabled) 1f else 0.5f)
                .clip(RoundedCornerShape(20.dp))
                .background(cardBg)
                .border(1.dp, border, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Bass Boost", color = textPure, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("${state.bassBoostStrength / 10}%", color = accent, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
            }
            Slider(
                value = state.bassBoostStrength.toFloat(),
                onValueChange = { MeloEqualizerManager.setBassBoost(it.roundToInt()) },
                enabled = state.isEnabled,
                valueRange = 0f..1000f,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = MeloTheme.colors.divider
                )
            )

            HorizontalDivider(color = MeloTheme.colors.divider, modifier = Modifier.padding(vertical = 4.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Spatializer", color = textPure, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Text("${state.virtualizerStrength / 10}%", color = accent, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
            }
            Slider(
                value = state.virtualizerStrength.toFloat(),
                onValueChange = { MeloEqualizerManager.setVirtualizer(it.roundToInt()) },
                enabled = state.isEnabled,
                valueRange = 0f..1000f,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent,
                    inactiveTrackColor = MeloTheme.colors.divider
                )
            )
        }

        Spacer(Modifier.height(28.dp))
    }
}
