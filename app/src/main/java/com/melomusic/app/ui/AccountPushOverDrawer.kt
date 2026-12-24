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
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.SettingsBrightness
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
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
    onImportPlaylist: () -> Unit,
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
                            start = 14.dp,
                            end = 14.dp
                        )
                ) {
                    // Profile / Sign-In Header
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = isOpen, onClick = onOpenProfile)
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSignedIn) {
                                        Brush.linearGradient(
                                            colors = listOf(Color(0xFFFFD83B), Color(0xFFFF9F1C))
                                        )
                                    } else {
                                        Brush.linearGradient(
                                            colors = listOf(
                                                DrawerGold.copy(alpha = 0.22f),
                                                DrawerGold.copy(alpha = 0.10f)
                                            )
                                        )
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSignedIn) {
                                Text(
                                    text = initial,
                                    color = Color.Black,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.PersonOutline,
                                    contentDescription = null,
                                    tint = DrawerGold,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }

                        Spacer(Modifier.width(14.dp))

                        Text(
                            text = if (isSignedIn) userName.ifBlank { "Account" } else "Sign In",
                            color = DrawerPure,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = DrawerMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(Modifier.height(20.dp))
                    HorizontalDivider(color = MeloTheme.colors.divider)
                    Spacer(Modifier.height(16.dp))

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
                            .clip(RoundedCornerShape(16.dp))
                            .background(DrawerCard)
                            .padding(horizontal = 12.dp, vertical = 12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(DrawerGold.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (themeMode) {
                                        MeloThemeMode.DARK -> Icons.Rounded.DarkMode
                                        MeloThemeMode.LIGHT -> Icons.Rounded.LightMode
                                        MeloThemeMode.SYSTEM -> Icons.Rounded.SettingsBrightness
                                    },
                                    contentDescription = null,
                                    tint = DrawerGold,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = "Appearance",
                                color = DrawerPure,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            if (MeloTheme.isSakura || MeloTheme.isSpidey) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            if (MeloTheme.isSpidey) Color(0xFFE62429).copy(alpha = 0.24f)
                                            else Color(0xFFFF8AB5).copy(alpha = 0.25f)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = if (MeloTheme.isSpidey) "Spidey" else "Sakura",
                                        color = if (MeloTheme.isSpidey) Color(0xFFFF5E66) else Color(0xFFC22D68),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        val specialLocked = MeloTheme.isSakura || MeloTheme.isSpidey
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .alpha(if (specialLocked) 0.45f else 1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MeloTheme.colors.glassSubtle)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            MeloThemeMode.entries.forEach { mode ->
                                val selected = !specialLocked && mode == themeMode
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(
                                            if (selected) DrawerGold else Color.Transparent
                                        )
                                        .clickable(enabled = isOpen && !specialLocked) {
                                            onThemeModeChange(mode)
                                        }
                                        .padding(vertical = 8.dp),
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
                            Spacer(Modifier.height(7.dp))
                            Text(
                                text = "Tap the Melo logo on Home to switch themes",
                                color = DrawerMuted,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    DrawerMenuItem(
                        icon = Icons.Rounded.CloudDownload,
                        iconColor = Color(0xFFBA68C8),
                        label = "Import Playlist",
                        enabled = isOpen,
                        onClick = onImportPlaylist
                    )
                    Spacer(Modifier.height(6.dp))
                    DrawerMenuItem(
                        icon = Icons.Rounded.GraphicEq,
                        iconColor = Color(0xFFFF7043),
                        label = "Audio Quality",
                        trailingText = currentQuality,
                        enabled = isOpen,
                        onClick = onOpenAudioQuality
                    )
                    Spacer(Modifier.height(6.dp))
                    DrawerMenuItem(
                        icon = Icons.Rounded.SystemUpdateAlt,
                        iconColor = Color(0xFF00E5FF),
                        label = "Check Updates",
                        enabled = isOpen,
                        onClick = onCheckUpdates
                    )
                    Spacer(Modifier.height(6.dp))
                    DrawerMenuItem(
                        icon = Icons.Rounded.VerifiedUser,
                        iconColor = Color(0xFF66E3A4),
                        label = "Privacy, Terms & Data",
                        enabled = isOpen,
                        onClick = { onShowPrivacyViewChange(true) }
                    )

                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.height(24.dp))

                    Text(
                        text = "MeloMusic",
                        color = DrawerMuted.copy(alpha = 0.55f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 1.sp,
                        modifier = Modifier
                            .align(Alignment.End)
                            .padding(end = 8.dp)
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
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = LegalCompliancePrefs.getAcceptanceSummary(context),
                        fontSize = 12.sp,
                        color = DrawerGold,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = MeloTheme.colors.divider)
                    Spacer(Modifier.height(14.dp))

                    DrawerMenuItem(
                        icon = Icons.Rounded.PrivacyTip,
                        iconColor = DrawerGold,
                        label = "Privacy Policy",
                        enabled = isOpen,
                        onClick = { activeLegalDoc = "privacy" }
                    )
                    Spacer(Modifier.height(6.dp))
                    DrawerMenuItem(
                        icon = Icons.Rounded.Gavel,
                        iconColor = DrawerGold,
                        label = "Terms of Service",
                        enabled = isOpen,
                        onClick = { activeLegalDoc = "terms" }
                    )
                    Spacer(Modifier.height(6.dp))
                    DrawerMenuItem(
                        icon = Icons.Rounded.VerifiedUser,
                        iconColor = Color(0xFF00E5FF),
                        label = "Open-Source Licenses",
                        enabled = isOpen,
                        onClick = { activeLegalDoc = "licenses" }
                    )
                    Spacer(Modifier.height(6.dp))
                    DrawerMenuItem(
                        icon = Icons.Rounded.Download,
                        iconColor = Color(0xFF66E3A4),
                        label = "Export My Data",
                        enabled = isOpen,
                        onClick = {
                            onExportData()
                            Toast.makeText(context, "Data exported to Downloads", Toast.LENGTH_SHORT).show()
                        }
                    )
                    Spacer(Modifier.height(6.dp))
                    DrawerMenuItem(
                        icon = Icons.Rounded.DeleteForever,
                        iconColor = Color(0xFFFF6B6B),
                        label = "Delete My Data",
                        labelColor = Color(0xFFFF6B6B),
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
                    Text("Delete", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold)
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
    iconColor: Color,
    label: String,
    labelColor: Color = DrawerPure,
    trailingText: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text = label,
                color = labelColor,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!trailingText.isNullOrBlank()) {
            Text(
                text = trailingText,
                color = iconColor,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}
