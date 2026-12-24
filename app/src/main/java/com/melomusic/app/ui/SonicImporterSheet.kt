// File: app/src/main/java/com/melomusic/app/ui/SonicImporterSheet.kt
package com.melomusic.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private val ImporterSheetBg: Color @Composable get() = MeloTheme.colors.sheetBg
private val ImporterCardBg: Color @Composable get() = MeloTheme.colors.cardSurfaceElevated
private val ImporterFieldBg: Color @Composable get() = MeloTheme.colors.inputBg
private val ImporterGold: Color @Composable get() = MeloTheme.accentGold
private val ImporterEmerald = Color(0xFF1ED760)
private val ImporterCyan = Color(0xFF00E5FF)
private val ImporterTextPure: Color @Composable get() = MeloTheme.colors.textPure
private val ImporterTextMuted: Color @Composable get() = MeloTheme.colors.textMuted
private val ImporterInk = Color(0xFF060608)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SonicImporterModalSheet(
    linkOrName: String,
    onLinkChange: (String) -> Unit,
    isImporting: Boolean,
    importProgress: Float,
    importStatus: String,
    onDismiss: () -> Unit,
    onStartImport: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val trimmed = linkOrName.trim()

    val detectedBadge = when {
        trimmed.isEmpty() -> null
        trimmed.contains("spotify.com/playlist/") -> "Spotify Playlist" to ImporterEmerald
        trimmed.contains("spotify.com/album/") -> "Spotify Album" to ImporterCyan
        trimmed.contains("spotify.com/track/") -> "Spotify Track" to ImporterGold
        trimmed.contains("spotify.link") -> "Spotify Short Link" to ImporterEmerald
        trimmed.contains("music.youtube.com") || trimmed.contains("youtube.com") || trimmed.contains("youtu.be") ->
            "YouTube Music" to Color(0xFFFF4E45)
        trimmed.contains("music.apple.com") -> "Apple Music" to Color(0xFFFA2D48)
        else -> "Smart Search Mix" to ImporterGold
    }

    ModalBottomSheet(
        onDismissRequest = { if (!isImporting) onDismiss() },
        containerColor = ImporterSheetBg
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 28.dp)
        ) {
            // Hero Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        ImporterEmerald.copy(alpha = 0.24f),
                                        ImporterGold.copy(alpha = 0.16f)
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloudDownload,
                            contentDescription = null,
                            tint = ImporterEmerald,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Sonic Importer",
                            fontSize = 21.sp,
                            color = ImporterTextPure,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "Bring playlists, albums, or mixes into My World",
                            color = ImporterTextMuted,
                            fontSize = 12.5.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Main Body: Input State vs Live Importing State
            AnimatedContent(
                targetState = isImporting,
                transitionSpec = {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(150))
                },
                label = "importer_body"
            ) { importing ->
                if (importing) {
                    val smoothProgress by animateFloatAsState(
                        targetValue = importProgress.coerceIn(0f, 1f),
                        animationSpec = tween(250),
                        label = "importer_progress"
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .background(ImporterCardBg)
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    color = ImporterGold,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = "Extracting tracks…",
                                    color = ImporterTextPure,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(ImporterGold.copy(alpha = 0.16f))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${(smoothProgress * 100).roundToInt()}%",
                                    color = ImporterGold,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        LinearProgressIndicator(
                            progress = { smoothProgress },
                            color = ImporterGold,
                            trackColor = MeloTheme.colors.glassSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(50))
                        )

                        Spacer(Modifier.height(12.dp))

                        Text(
                            text = importStatus.ifBlank { "Connecting..." },
                            color = ImporterTextMuted,
                            fontSize = 12.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                } else {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Modern Link Input Pill/Card with Paste Button
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .background(ImporterFieldBg)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Link,
                                contentDescription = null,
                                tint = if (trimmed.isNotEmpty()) ImporterEmerald else ImporterTextMuted,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            BasicTextField(
                                value = linkOrName,
                                onValueChange = onLinkChange,
                                textStyle = TextStyle(
                                    color = ImporterTextPure,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                singleLine = true,
                                cursorBrush = SolidColor(ImporterGold),
                                modifier = Modifier.weight(1f),
                                decorationBox = { inner ->
                                    if (linkOrName.isEmpty()) {
                                        Text(
                                            text = "Paste Spotify, YT Music, Apple Music link…",
                                            color = MeloTheme.colors.textSubtle,
                                            fontSize = 14.sp
                                        )
                                    } else {
                                        inner()
                                    }
                                }
                            )
                            Spacer(Modifier.width(8.dp))
                            if (linkOrName.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .size(26.dp)
                                        .clip(CircleShape)
                                        .background(MeloTheme.colors.glassSurface)
                                        .clickable { onLinkChange("") },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear",
                                        tint = ImporterTextPure,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            } else {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(ImporterGold.copy(alpha = 0.16f))
                                        .clickable {
                                            clipboard.getText()?.text?.let { pasted ->
                                                onLinkChange(pasted.trim())
                                            }
                                        }
                                        .padding(horizontal = 11.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentPaste,
                                        contentDescription = "Paste",
                                        tint = ImporterGold,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "Paste",
                                        color = ImporterGold,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Detected Source Pill
                        AnimatedVisibility(visible = detectedBadge != null) {
                            detectedBadge?.let { (label, badgeColor) ->
                                Row(
                                    modifier = Modifier
                                        .padding(top = 10.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(badgeColor.copy(alpha = 0.13f))
                                        .padding(horizontal = 11.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (label.contains("Spotify")) Icons.Rounded.CheckCircle else Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = badgeColor,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = label,
                                        color = badgeColor,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Primary CTA Button
            val canImport = trimmed.isNotEmpty() && !isImporting
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        if (canImport) ImporterGold else MeloTheme.colors.glassSurface
                    )
                    .clickable(enabled = canImport) { onStartImport() },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudDownload,
                    contentDescription = null,
                    tint = if (canImport) ImporterInk else ImporterTextMuted,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = if (isImporting) "Importing to My World…" else "Import to My World",
                    color = if (canImport) ImporterInk else ImporterTextMuted,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
