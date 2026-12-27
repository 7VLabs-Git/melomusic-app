// File: app/src/main/java/com/melomusic/app/ui/ConnectAppsScene.kt
package com.melomusic.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melomusic.app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SpotifyBrandGreen = Color(0xFF1ED760)
private val YouTubeMusicRed = Color(0xFFFF0000)
private val AppleMusicRose = Color(0xFFFA2D48)

@Composable
fun ConnectAppsScene(
    isSpotifyConnected: Boolean,
    spotifyDisplayName: String,
    spotifyLastSyncAtMs: Long,
    spotifyAutoSyncEnabled: Boolean,
    isSpotifySyncing: Boolean,
    spotifySyncProgress: Float,
    spotifySyncStatus: String,
    onToggleSpotifyAutoSync: (Boolean) -> Unit,
    onConnectSpotify: () -> Unit,
    onSyncSpotifyNow: () -> Unit,
    onDisconnectSpotify: () -> Unit,
    isYtMusicConnected: Boolean,
    ytMusicLastSyncAtMs: Long,
    ytMusicAutoSyncEnabled: Boolean,
    isYtMusicSyncing: Boolean,
    ytMusicSyncProgress: Float,
    ytMusicSyncStatus: String,
    onToggleYtMusicAutoSync: (Boolean) -> Unit,
    onConnectYouTubeMusic: () -> Unit,
    onSyncYtMusicNow: () -> Unit,
    onDisconnectYtMusic: () -> Unit,
    onConnectAppleMusic: () -> Unit,
    onBack: () -> Unit
) {
    val bgVoid = MeloTheme.colors.voidBg
    val cardBg = MeloTheme.colors.cardSurface
    val textPure = MeloTheme.colors.textPure
    val textMuted = MeloTheme.colors.textMuted

    val logoRes = when (MeloTheme.specialTheme) {
        MeloSpecialTheme.SAKURA -> R.drawable.ic_melo_logo_sakura
        MeloSpecialTheme.SPIDEY -> R.drawable.ic_melo_logo_spidey
        MeloSpecialTheme.NONE -> R.drawable.ic_melo_logo
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgVoid)
    ) {
        // Subtle Sign-In-style ambient glow
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(340.dp)
                .background(
                    Brush.verticalGradient(
                        0.0f to when {
                            MeloTheme.isSpidey -> Color(0xFF280B18)
                            MeloTheme.isSakura -> Color(0xFFFFCCE0)
                            MeloTheme.isLight -> Color(0xFFDCF6E6)
                            else -> Color(0xFF0E2418)
                        },
                        1.0f to bgVoid
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top Back Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(42.dp)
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
            }

            Spacer(Modifier.height(36.dp))

            // Sign-In-style Hero Logo + Title
            Icon(
                painter = painterResource(id = logoRes),
                contentDescription = "Melo Logo",
                tint = Color.Unspecified,
                modifier = Modifier.size(74.dp)
            )

            Spacer(Modifier.height(14.dp))

            Text(
                text = "Connect Apps",
                color = textPure,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif
            )

            Spacer(Modifier.height(40.dp))

            // 1. Spotify Button (or Connected status card)
            if (!isSpotifyConnected) {
                SolidConnectButton(
                    backgroundColor = SpotifyBrandGreen,
                    contentColor = Color(0xFF061209),
                    label = "Connect Spotify",
                    onClick = onConnectSpotify,
                    logo = { SpotifyOfficialLogo(color = Color(0xFF061209)) }
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(cardBg)
                        .border(
                            width = 1.dp,
                            color = SpotifyBrandGreen.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(22.dp)
                        )
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(SpotifyBrandGreen),
                            contentAlignment = Alignment.Center
                        ) {
                            SpotifyOfficialLogo(color = Color(0xFF061209), modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Spotify",
                                color = textPure,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Connected as $spotifyDisplayName",
                                color = SpotifyBrandGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Connected",
                            tint = SpotifyBrandGreen,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = MeloTheme.colors.divider)
                    Spacer(Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Auto-sync on launch",
                                color = textPure,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Last synced: ${formatConnectLastSync(spotifyLastSyncAtMs)}",
                                color = textMuted,
                                fontSize = 11.5.sp
                            )
                        }
                        Switch(
                            checked = spotifyAutoSyncEnabled,
                            onCheckedChange = onToggleSpotifyAutoSync,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SpotifyBrandGreen
                            )
                        )
                    }

                    AnimatedVisibility(visible = isSpotifySyncing || spotifySyncStatus.isNotBlank()) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            Text(
                                text = spotifySyncStatus.ifBlank { "Syncing library…" },
                                color = if (
                                    spotifySyncStatus.contains("error", true) ||
                                    spotifySyncStatus.contains("denied", true) ||
                                    spotifySyncStatus.contains("expired", true)
                                ) {
                                    MeloTheme.accentPrimary
                                } else {
                                    textPure
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 17.sp
                            )
                            if (isSpotifySyncing) {
                                Spacer(Modifier.height(8.dp))
                                if (spotifySyncProgress > 0f) {
                                    LinearProgressIndicator(
                                        progress = { spotifySyncProgress.coerceIn(0f, 1f) },
                                        color = SpotifyBrandGreen,
                                        trackColor = MeloTheme.colors.divider,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(CircleShape)
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        color = SpotifyBrandGreen,
                                        trackColor = MeloTheme.colors.divider,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .clip(RoundedCornerShape(23.dp))
                                .background(if (isSpotifySyncing) MeloTheme.colors.cardSurfaceElevated else SpotifyBrandGreen)
                                .clickable(enabled = !isSpotifySyncing, onClick = onSyncSpotifyNow),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Sync,
                                contentDescription = null,
                                tint = if (isSpotifySyncing) textMuted else Color(0xFF061209),
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (isSpotifySyncing) "Syncing…" else "Sync Now",
                                color = if (isSpotifySyncing) textMuted else Color(0xFF061209),
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Row(
                            modifier = Modifier
                                .height(46.dp)
                                .clip(RoundedCornerShape(23.dp))
                                .background(MeloTheme.accentPrimary.copy(alpha = 0.14f))
                                .clickable(enabled = !isSpotifySyncing, onClick = onDisconnectSpotify)
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LinkOff,
                                contentDescription = "Disconnect",
                                tint = MeloTheme.accentPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // 2. YouTube Music Solid Button (or Connected status card)
            if (!isYtMusicConnected) {
                SolidConnectButton(
                    backgroundColor = YouTubeMusicRed,
                    contentColor = Color.White,
                    label = "Connect YouTube Music",
                    onClick = onConnectYouTubeMusic,
                    logo = { YouTubeMusicOfficialLogo(color = Color.White) }
                )
            } else {
                ConnectedServiceCard(
                    brandColor = YouTubeMusicRed,
                    onBrandTextColor = Color.White,
                    title = "YouTube Music",
                    subtitle = "Connected",
                    lastSyncAtMs = ytMusicLastSyncAtMs,
                    autoSyncEnabled = ytMusicAutoSyncEnabled,
                    isSyncing = isYtMusicSyncing,
                    syncProgress = ytMusicSyncProgress,
                    syncStatus = ytMusicSyncStatus,
                    onToggleAutoSync = onToggleYtMusicAutoSync,
                    onSyncNow = onSyncYtMusicNow,
                    onDisconnect = onDisconnectYtMusic,
                    logo = { YouTubeMusicOfficialLogo(color = Color.White, modifier = Modifier.size(22.dp)) }
                )
            }

            Spacer(Modifier.height(14.dp))

            // 3. Apple Music Solid Button
            SolidConnectButton(
                backgroundColor = AppleMusicRose,
                contentColor = Color.White,
                label = "Connect Apple Music",
                onClick = onConnectAppleMusic,
                logo = { AppleMusicOfficialLogo(color = Color.White) }
            )

            Spacer(Modifier.height(28.dp))
        }
    }
}

@Composable
private fun ConnectedServiceCard(
    brandColor: Color,
    onBrandTextColor: Color,
    title: String,
    subtitle: String,
    lastSyncAtMs: Long,
    autoSyncEnabled: Boolean,
    isSyncing: Boolean,
    syncProgress: Float,
    syncStatus: String,
    onToggleAutoSync: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onDisconnect: () -> Unit,
    logo: @Composable () -> Unit
) {
    val cardBg = MeloTheme.colors.cardSurface
    val textPure = MeloTheme.colors.textPure
    val textMuted = MeloTheme.colors.textMuted

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(cardBg)
            .border(
                width = 1.dp,
                color = brandColor.copy(alpha = 0.45f),
                shape = RoundedCornerShape(22.dp)
            )
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(brandColor),
                contentAlignment = Alignment.Center
            ) {
                logo()
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = title,
                    color = textPure,
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    color = brandColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Connected",
                tint = brandColor,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = MeloTheme.colors.divider)
        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "Auto-sync on launch",
                    color = textPure,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Last synced: ${formatConnectLastSync(lastSyncAtMs)}",
                    color = textMuted,
                    fontSize = 11.5.sp
                )
            }
            Switch(
                checked = autoSyncEnabled,
                onCheckedChange = onToggleAutoSync,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = brandColor
                )
            )
        }

        AnimatedVisibility(visible = isSyncing || syncStatus.isNotBlank()) {
            Column(modifier = Modifier.padding(top = 10.dp)) {
                Text(
                    text = syncStatus.ifBlank { "Syncing library…" },
                    color = if (
                        syncStatus.contains("error", true) ||
                        syncStatus.contains("denied", true) ||
                        syncStatus.contains("expired", true)
                    ) {
                        MeloTheme.accentPrimary
                    } else {
                        textPure
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 17.sp
                )
                if (isSyncing) {
                    Spacer(Modifier.height(8.dp))
                    if (syncProgress > 0f) {
                        LinearProgressIndicator(
                            progress = { syncProgress.coerceIn(0f, 1f) },
                            color = brandColor,
                            trackColor = MeloTheme.colors.divider,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                        )
                    } else {
                        LinearProgressIndicator(
                            color = brandColor,
                            trackColor = MeloTheme.colors.divider,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(CircleShape)
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(46.dp)
                    .clip(RoundedCornerShape(23.dp))
                    .background(if (isSyncing) MeloTheme.colors.cardSurfaceElevated else brandColor)
                    .clickable(enabled = !isSyncing, onClick = onSyncNow),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Sync,
                    contentDescription = null,
                    tint = if (isSyncing) textMuted else onBrandTextColor,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (isSyncing) "Syncing…" else "Sync Now",
                    color = if (isSyncing) textMuted else onBrandTextColor,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Row(
                modifier = Modifier
                    .height(46.dp)
                    .clip(RoundedCornerShape(23.dp))
                    .background(MeloTheme.accentPrimary.copy(alpha = 0.14f))
                    .clickable(enabled = !isSyncing, onClick = onDisconnect)
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.LinkOff,
                    contentDescription = "Disconnect",
                    tint = MeloTheme.accentPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun SolidConnectButton(
    backgroundColor: Color,
    contentColor: Color,
    label: String,
    onClick: () -> Unit,
    logo: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(27.dp))
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        logo()
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            color = contentColor,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.1.sp
        )
    }
}

@Composable
private fun SpotifyOfficialLogo(
    color: Color,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokeTop = Stroke(width = w * 0.12f, cap = StrokeCap.Round)
        val strokeMid = Stroke(width = w * 0.105f, cap = StrokeCap.Round)
        val strokeBot = Stroke(width = w * 0.09f, cap = StrokeCap.Round)

        // Top wave
        drawArc(
            color = color,
            startAngle = 212f,
            sweepAngle = 114f,
            useCenter = false,
            topLeft = Offset(w * 0.04f, h * 0.14f),
            size = Size(w * 0.96f, h * 0.96f),
            style = strokeTop
        )
        // Middle wave
        drawArc(
            color = color,
            startAngle = 214f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = Offset(w * 0.11f, h * 0.34f),
            size = Size(w * 0.80f, h * 0.80f),
            style = strokeMid
        )
        // Bottom wave
        drawArc(
            color = color,
            startAngle = 216f,
            sweepAngle = 104f,
            useCenter = false,
            topLeft = Offset(w * 0.18f, h * 0.54f),
            size = Size(w * 0.64f, h * 0.64f),
            style = strokeBot
        )
    }
}

@Composable
private fun YouTubeMusicOfficialLogo(
    color: Color,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val center = Offset(w / 2f, h / 2f)

        // Outer ring
        drawCircle(
            color = color,
            radius = w * 0.44f,
            center = center,
            style = Stroke(width = w * 0.085f)
        )
        // Inner ring
        drawCircle(
            color = color,
            radius = w * 0.25f,
            center = center,
            style = Stroke(width = w * 0.055f)
        )
        // Play triangle
        val tri = Path().apply {
            moveTo(w * 0.43f, h * 0.36f)
            lineTo(w * 0.66f, h * 0.50f)
            lineTo(w * 0.43f, h * 0.64f)
            close()
        }
        drawPath(path = tri, color = color)
    }
}

@Composable
private fun AppleMusicOfficialLogo(
    color: Color,
    modifier: Modifier = Modifier.size(22.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val path = Path().apply {
            // Slanted top beam + two stems
            moveTo(w * 0.38f, h * 0.20f)
            lineTo(w * 0.84f, h * 0.10f)
            lineTo(w * 0.84f, h * 0.68f)
            lineTo(w * 0.75f, h * 0.68f)
            lineTo(w * 0.75f, h * 0.26f)
            lineTo(w * 0.47f, h * 0.32f)
            lineTo(w * 0.47f, h * 0.76f)
            lineTo(w * 0.38f, h * 0.76f)
            close()
        }
        drawPath(path = path, color = color)

        // Left note head
        drawOval(
            color = color,
            topLeft = Offset(w * 0.16f, h * 0.67f),
            size = Size(w * 0.31f, h * 0.22f)
        )
        // Right note head
        drawOval(
            color = color,
            topLeft = Offset(w * 0.53f, h * 0.59f),
            size = Size(w * 0.31f, h * 0.22f)
        )
    }
}

private fun formatConnectLastSync(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Not synced yet"
    val diff = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    return when {
        diff < 60_000L -> "Just now"
        diff < 3_600_000L -> "${diff / 60_000L}m ago"
        else -> SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(timestampMs))
    }
}
