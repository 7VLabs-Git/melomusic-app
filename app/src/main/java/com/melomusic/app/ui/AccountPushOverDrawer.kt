// File: app/src/main/java/com/melomusic/app/ui/AccountPushOverDrawer.kt
package com.melomusic.app.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Equalizer
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SettingsBrightness
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SystemUpdateAlt
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val DrawerBg: Color @Composable get() = MeloTheme.colors.drawerBg
private val DrawerCard: Color @Composable get() = MeloTheme.colors.drawerCard
private val DrawerGold: Color @Composable get() = MeloTheme.accentGold
private val DrawerPure: Color @Composable get() = MeloTheme.colors.textPure
private val DrawerMuted: Color @Composable get() = MeloTheme.colors.textMuted

@Composable
fun AccountPushOverDrawer(
    isOpen: Boolean,
    isSignedIn: Boolean,
    userName: String,
    currentQuality: String,
    themeMode: MeloThemeMode,
    onThemeModeChange: (MeloThemeMode) -> Unit,
    showPrivacyView: Boolean,
    onShowPrivacyViewChange: (Boolean) -> Unit,
    onOpenProfile: () -> Unit,
    isSpotifyConnected: Boolean = false,
    onOpenSpotifySync: () -> Unit = {},
    onImportPlaylist: () -> Unit,
    isEqualizerEnabled: Boolean = false,
    onOpenEqualizer: () -> Unit = {},
    onOpenAudioQuality: () -> Unit,
    onCheckUpdates: () -> Unit,
    onExportData: () -> Unit,
    onDeleteAllData: () -> Unit,
    trackAppearanceBounds: Boolean = false,
    onAppearanceCardBoundsChanged: (Rect) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val topPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val initial = userName.trim().firstOrNull()?.uppercaseChar()?.toString() ?: "M"

    var activeLegalDoc by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxHeight()
            .background(DrawerBg)
    ) {
        AnimatedContent(
            targetState = showPrivacyView,
            transitionSpec = {
                if (targetState) {
                    (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { it / 3 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { -it / 4 } + fadeOut(tween(180)))
                } else {
                    (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { -it / 3 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(220, easing = FastOutSlowInEasing)) { it / 4 } + fadeOut(tween(180)))
                }
            },
            label = "drawer_panel_switch"
        ) { inPrivacy ->
            if (!inPrivacy) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            top = topPad + 28.dp,
                            bottom = bottomPad + 24.dp,
                            start = 16.dp,
                            end = 16.dp
                        )
                ) {
                    // Minimal Profile / Sign-In Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = isOpen, onClick = onOpenProfile)
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(if (isSignedIn) DrawerGold else DrawerCard),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSignedIn) {
                                Text(
                                    text = initial,
                                    color = Color(0xFF0A0A11),
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Outlined.Person,
                                    contentDescription = null,
                                    tint = DrawerPure,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        Text(
                            text = if (isSignedIn) userName.ifBlank { "Account" } else "Sign In",
                            color = DrawerPure,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = DrawerMuted.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = MeloTheme.colors.divider)
                    Spacer(Modifier.height(14.dp))

                    // Appearance: Dark / Light / System
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (trackAppearanceBounds) {
                                    Modifier.onGloballyPositioned { coords ->
                                        if (isOpen) {
                                            onAppearanceCardBoundsChanged(coords.boundsInRoot())
                                        }
                                    }
                                } else {
                                    Modifier
                                }
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .background(DrawerCard)
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            Icon(
                                imageVector = when (themeMode) {
                                    MeloThemeMode.DARK -> Icons.Outlined.DarkMode
                                    MeloThemeMode.LIGHT -> Icons.Outlined.LightMode
                                    MeloThemeMode.SYSTEM -> Icons.Outlined.SettingsBrightness
                                },
                                contentDescription = null,
                                tint = DrawerPure.copy(alpha = 0.85f),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Appearance",
                                color = DrawerPure,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            if (MeloTheme.isSakura || MeloTheme.isSpidey) {
                                Text(
                                    text = if (MeloTheme.isSpidey) "Spidey" else "Sakura",
                                    color = if (MeloTheme.isSpidey) Color(0xFFFF5E66) else Color(0xFFC22D68),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        val specialLocked = MeloTheme.isSakura || MeloTheme.isSpidey
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (specialLocked) 0.45f else 1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MeloTheme.colors.glassSubtle)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            MeloThemeMode.entries.forEach { mode ->
                                val selected = !specialLocked && mode == themeMode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(7.dp))
                                        .background(if (selected) DrawerGold else Color.Transparent)
                                        .clickable(enabled = isOpen && !specialLocked) {
                                            onThemeModeChange(mode)
                                        }
                                        .padding(vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = mode.label,
                                        color = if (selected) Color(0xFF0A0A11) else DrawerMuted,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                }
                            }
                        }
                        if (specialLocked) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Tap the Melo logo on Home to switch themes",
                                color = DrawerMuted,
                                fontSize = 10.5.sp,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    DrawerMenuItem(
                        icon = Icons.Outlined.Link,
                        label = "Connect Apps",
                        trailingText = if (isSpotifyConnected) "Linked" else null,
                        enabled = isOpen,
                        onClick = onOpenSpotifySync
                    )
                    DrawerMenuItem(
                        icon = Icons.Outlined.CloudDownload,
                        label = "Import Playlist",
                        enabled = isOpen,
                        onClick = onImportPlaylist
                    )
                    DrawerMenuItem(
                        icon = Icons.Outlined.Equalizer,
                        label = "Equalizer",
                        trailingText = if (isEqualizerEnabled) "On" else null,
                        enabled = isOpen,
                        onClick = onOpenEqualizer
                    )
                    DrawerMenuItem(
                        icon = Icons.Outlined.GraphicEq,
                        label = "Audio Quality",
                        trailingText = currentQuality,
                        enabled = isOpen,
                        onClick = onOpenAudioQuality
                    )
                    DrawerMenuItem(
                        icon = Icons.Outlined.SystemUpdateAlt,
                        label = "Check Updates",
                        enabled = isOpen,
                        onClick = onCheckUpdates
                    )
                    DrawerMenuItem(
                        icon = Icons.Outlined.Shield,
                        label = "Privacy, Terms & Data",
                        enabled = isOpen,
                        onClick = { onShowPrivacyViewChange(true) }
                    )

                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = "MeloMusic",
                        color = DrawerMuted.copy(alpha = 0.45f),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.8.sp,
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(end = 6.dp)
                    )
                }
            } else {
                // Privacy, Terms & Data nested inside the push-over drawer
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            top = topPad + 20.dp,
                            bottom = bottomPad + 24.dp,
                            start = 16.dp,
                            end = 16.dp
                        )
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { onShowPrivacyViewChange(false) },
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowBackIosNew,
                                contentDescription = "Back",
                                tint = DrawerPure,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Privacy, Terms & Data",
                            color = DrawerPure,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = LegalCompliancePrefs.getAcceptanceSummary(context),
                        fontSize = 11.5.sp,
                        color = DrawerMuted,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    Spacer(Modifier.height(14.dp))
                    HorizontalDivider(color = MeloTheme.colors.divider)
                    Spacer(Modifier.height(10.dp))

                    DrawerMenuItem(
                        icon = Icons.Outlined.Shield,
                        label = "Privacy Policy",
                        enabled = isOpen,
                        onClick = { activeLegalDoc = "privacy" }
                    )
                    DrawerMenuItem(
                        icon = Icons.Outlined.Gavel,
                        label = "Terms of Service",
                        enabled = isOpen,
                        onClick = { activeLegalDoc = "terms" }
                    )
                    DrawerMenuItem(
                        icon = Icons.Outlined.Description,
                        label = "Open-Source Licenses",
                        enabled = isOpen,
                        onClick = { activeLegalDoc = "licenses" }
                    )
                    DrawerMenuItem(
                        icon = Icons.Outlined.FileDownload,
                        label = "Export My Data",
                        enabled = isOpen,
                        onClick = {
                            onExportData()
                            Toast.makeText(context, "Data exported to Downloads", Toast.LENGTH_SHORT).show()
                        }
                    )
                    DrawerMenuItem(
                        icon = Icons.Outlined.DeleteOutline,
                        label = "Delete My Data",
                        tint = Color(0xFFE5534B),
                        enabled = isOpen,
                        onClick = { confirmDelete = true }
                    )
                }
            }
        }
    }

    activeLegalDoc?.let { doc ->
        LegalDocumentDialog(docType = doc, onDismiss = { activeLegalDoc = null })
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = DrawerCard,
            title = { Text("Delete all your data?", color = DrawerPure, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This will permanently clear your liked songs, playlists, listening history, and cached files from this device.",
                    color = DrawerMuted
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDeleteAllData()
                    }
                ) {
                    Text("Delete", color = Color(0xFFE5534B), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancel", color = DrawerPure)
                }
            }
        )
    }
}

@Composable
private fun DrawerMenuItem(
    icon: ImageVector,
    label: String,
    tint: Color? = null,
    trailingText: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    val iconTint = tint ?: DrawerPure.copy(alpha = 0.80f)
    val textTint = tint ?: DrawerPure

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(21.dp)
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = label,
                color = textTint,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!trailingText.isNullOrBlank()) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = trailingText,
                color = DrawerMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
