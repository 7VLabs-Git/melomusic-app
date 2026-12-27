// File: app/src/main/java/com/melomusic/app/ui/SpotifyConnectSheet.kt
package com.melomusic.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val SpotifyGreen = Color(0xFF1ED760)
private val SpotifyInk = Color(0xFF07120A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotifyConnectModalSheet(
    isConnected: Boolean,
    isClientIdConfigured: Boolean,
    displayName: String,
    lastSyncAtMs: Long,
    autoSyncEnabled: Boolean,
    isSyncing: Boolean,
    syncProgress: Float,
    syncStatus: String,
    onToggleAutoSync: (Boolean) -> Unit,
    onConnectClick: () -> Unit,
    onSyncNowClick: () -> Unit,
    onDisconnectClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetBg = MeloTheme.colors.sheetBg
    val cardBg = MeloTheme.colors.cardSurfaceElevated
    val textPure = MeloTheme.colors.textPure
    val textMuted = MeloTheme.colors.textMuted

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = sheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp)
        ) {
            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(SpotifyGreen.copy(alpha = 0.28f), SpotifyGreen.copy(alpha = 0.12f))
                            )
                        )
                        .border(1.dp, SpotifyGreen.copy(alpha = 0.35f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LibraryMusic,
                        contentDescription = null,
                        tint = SpotifyGreen,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Spotify Sync",
                        color = textPure,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = if (isConnected) "Connected as $displayName" else "Auto-sync Liked Songs & Playlists",
                        color = if (isConnected) SpotifyGreen else textMuted,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (isConnected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Connected",
                        tint = SpotifyGreen,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            if (!isConnected) {
                // Disconnected Info Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cardBg)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Bring your Spotify library into MeloMusic",
                        color = textPure,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• Automatically brings your Liked Songs and Playlists into Melo\n" +
                            "• Read-only access via official Spotify OAuth (PKCE)\n" +
                            "• Your credentials are never seen by MeloMusic",
                        color = textMuted,
                        fontSize = 12.5.sp,
                        lineHeight = 19.sp
                    )
                }

                if (!isClientIdConfigured) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Setup note: Add SPOTIFY_CLIENT_ID to gradle.properties with redirect URI melomusic://spotify-callback to enable login.",
                        color = MeloTheme.accentGold,
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }

                Spacer(Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(SpotifyGreen)
                        .clickable { onConnectClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Connect Spotify Account",
                        color = SpotifyInk,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            } else {
                // Connected Status & Auto-Sync Toggle
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(cardBg)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Auto-sync on launch",
                                color = textPure,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Last synced: ${formatSpotifyLastSync(lastSyncAtMs)}",
                                color = textMuted,
                                fontSize = 12.sp
                            )
                        }
                        Switch(
                            checked = autoSyncEnabled,
                            onCheckedChange = onToggleAutoSync,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = SpotifyGreen
                            )
                        )
                    }

                    AnimatedVisibility(visible = isSyncing || syncStatus.isNotBlank()) {
                        Column(modifier = Modifier.padding(top = 14.dp)) {
                            Text(
                                text = syncStatus.ifBlank { "Syncing your library…" },
                                color = textPure,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Medium
                            )
                            if (isSyncing) {
                                Spacer(Modifier.height(8.dp))
                                if (syncProgress > 0f) {
                                    LinearProgressIndicator(
                                        progress = { syncProgress.coerceIn(0f, 1f) },
                                        color = SpotifyGreen,
                                        trackColor = MeloTheme.colors.divider,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape)
                                    )
                                } else {
                                    LinearProgressIndicator(
                                        color = SpotifyGreen,
                                        trackColor = MeloTheme.colors.divider,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .clip(RoundedCornerShape(25.dp))
                            .background(if (isSyncing) cardBg else SpotifyGreen)
                            .clickable(enabled = !isSyncing) { onSyncNowClick() },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = null,
                            tint = if (isSyncing) textMuted else SpotifyInk,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(7.dp))
                        Text(
                            text = if (isSyncing) "Syncing…" else "Sync Now",
                            color = if (isSyncing) textMuted else SpotifyInk,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Row(
                        modifier = Modifier
                            .height(50.dp)
                            .clip(RoundedCornerShape(25.dp))
                            .background(MeloTheme.accentPrimary.copy(alpha = 0.14f))
                            .clickable(enabled = !isSyncing) { onDisconnectClick() }
                            .padding(horizontal = 18.dp),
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
    }
}

private fun formatSpotifyLastSync(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Not synced yet"
    val diff = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    return when {
        diff < 60_000L -> "Just now"
        diff < 3_600_000L -> "${diff / 60_000L}m ago"
        else -> SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()).format(Date(timestampMs))
    }
}
