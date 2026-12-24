// File: app/src/main/java/com/melomusic/app/ui/SleepTimerSheet.kt
package com.melomusic.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melomusic.app.playback.SleepTimerManager
import com.melomusic.app.playback.formatSleepTimerCountdown
import kotlin.math.roundToInt

private val VoidBlack: Color @Composable get() = MeloTheme.colors.voidBg
private val DeepSurface: Color @Composable get() = MeloTheme.colors.sheetBg
private val CardSurface: Color @Composable get() = MeloTheme.colors.cardSurfaceElevated
private val MeloCyan = Color(0xFF00E5FF)
private val MeloGold: Color @Composable get() = MeloTheme.accentGold
private val MeloAccent: Color @Composable get() = MeloTheme.accentPrimary
private val TextPure: Color @Composable get() = MeloTheme.colors.textPure
private val TextMuted: Color @Composable get() = MeloTheme.colors.textMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SleepTimerModalSheet(
    sleepTimer: SleepTimerManager,
    onDismiss: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onTriggerSleepPause: () -> Unit
) {
    val timerState by sleepTimer.state.collectAsState()
    var customMinutes by remember { mutableFloatStateOf(25f) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DeepSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MeloCyan.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bedtime,
                            contentDescription = null,
                            tint = MeloCyan,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Sleep Timer",
                            fontSize = 20.sp,
                            color = TextPure,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = when {
                                timerState.remainingMs > 0L -> "Pausing in ${formatSleepTimerCountdown(timerState.remainingMs)}"
                                timerState.stopAfterCurrentTrack -> "Pausing after current track"
                                else -> "Auto-pause playback while you rest"
                            },
                            fontSize = 12.sp,
                            color = if (timerState.isActive) MeloCyan else TextMuted
                        )
                    }
                }

                if (timerState.isActive) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(MeloAccent.copy(alpha = 0.16f))
                            .clickable { sleepTimer.cancel(onRestoreVolume = { onVolumeChange(1f) }) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Turn off",
                                tint = MeloAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "Off",
                                color = MeloAccent,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Live Countdown Card (when timed countdown is running)
            AnimatedVisibility(visible = timerState.remainingMs > 0L) {
                val progress = if (timerState.totalDurationMs > 0L) {
                    (timerState.remainingMs.toFloat() / timerState.totalDurationMs.toFloat()).coerceIn(0f, 1f)
                } else 0f
                val animatedProgress by animateFloatAsState(
                    targetValue = progress,
                    animationSpec = tween(300),
                    label = "sleep_progress"
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 18.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(CardSurface)
                        .padding(18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "TIME REMAINING",
                                fontSize = 10.sp,
                                letterSpacing = 1.3.sp,
                                color = TextMuted,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = formatSleepTimerCountdown(timerState.remainingMs),
                                fontSize = 32.sp,
                                color = TextPure,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .background(MeloCyan.copy(alpha = 0.16f))
                                .clickable {
                                    sleepTimer.extendTimer(5, onVolumeChange = onVolumeChange)
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = MeloCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "5 min",
                                    color = MeloCyan,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        color = MeloCyan,
                        trackColor = VoidBlack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(50))
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Text(
                text = "QUICK PRESETS",
                fontSize = 10.5.sp,
                letterSpacing = 1.3.sp,
                color = TextMuted,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(10.dp))

            val presetRows = listOf(
                listOf(5, 10, 15, 30),
                listOf(45, 60, 90, 0)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presetRows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { mins ->
                            val isSelected = when {
                                mins == 0 -> !timerState.isActive
                                else -> timerState.selectedPresetMinutes == mins && timerState.remainingMs > 0L
                            }
                            val label = when (mins) {
                                0 -> "Off"
                                60 -> "1 hr"
                                90 -> "1.5 hr"
                                else -> "${mins}m"
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (isSelected) MeloCyan else CardSurface)
                                    .clickable {
                                        if (mins == 0) {
                                            sleepTimer.cancel(onRestoreVolume = { onVolumeChange(1f) })
                                        } else {
                                            sleepTimer.startTimer(
                                                minutes = mins,
                                                onVolumeChange = onVolumeChange,
                                                onTimerComplete = onTriggerSleepPause
                                            )
                                        }
                                    }
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) VoidBlack else TextPure
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // End of Current Track Option
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (timerState.stopAfterCurrentTrack) MeloGold.copy(alpha = 0.16f)
                        else CardSurface
                    )
                    .clickable {
                        sleepTimer.setStopAfterCurrentTrack(
                            enabled = !timerState.stopAfterCurrentTrack,
                            onRestoreVolume = { onVolumeChange(1f) }
                        )
                    }
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = null,
                        tint = if (timerState.stopAfterCurrentTrack) MeloGold else TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "End of current track",
                        color = if (timerState.stopAfterCurrentTrack) MeloGold else TextPure,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (timerState.stopAfterCurrentTrack) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Active",
                        tint = MeloGold,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            // Custom Duration Slider Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(CardSurface)
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Custom duration",
                        color = TextPure,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${customMinutes.roundToInt()} min",
                        color = MeloCyan,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Slider(
                        value = customMinutes,
                        onValueChange = { customMinutes = it },
                        valueRange = 5f..120f,
                        steps = 22,
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            thumbColor = MeloCyan,
                            activeTrackColor = MeloCyan,
                            inactiveTrackColor = VoidBlack
                        )
                    )
                    Spacer(Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(MeloCyan)
                            .clickable {
                                sleepTimer.startTimer(
                                    minutes = customMinutes.roundToInt(),
                                    onVolumeChange = onVolumeChange,
                                    onTimerComplete = onTriggerSleepPause
                                )
                            }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = "Start",
                            color = VoidBlack,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Smooth Fade-Out Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(CardSurface)
                    .clickable { sleepTimer.setFadeOutEnabled(!timerState.fadeOutEnabled) }
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Smooth audio fade-out",
                        color = TextPure,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Gently lowers volume before pausing",
                        color = TextMuted,
                        fontSize = 11.5.sp
                    )
                }
                Switch(
                    checked = timerState.fadeOutEnabled,
                    onCheckedChange = { sleepTimer.setFadeOutEnabled(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = VoidBlack,
                        checkedTrackColor = MeloCyan,
                        uncheckedThumbColor = TextMuted,
                        uncheckedTrackColor = VoidBlack
                    )
                )
            }
        }
    }
}
