package com.melomusic.app.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val MeloGold = Color(0xFFFFCD01)
private val MeloSurface = Color(0xFF0E0E15)
private val MeloCard = Color(0xFF171722)

object LegalCompliancePrefs {
    const val PREFS_NAME = "melo_legal_prefs"
    const val KEY_ACCEPTED = "legal_terms_accepted"
    const val KEY_VERSION = "legal_terms_version"
    const val KEY_TIMESTAMP = "legal_terms_accepted_at"
    const val CURRENT_TERMS_VERSION = "1.0"

    fun isAccepted(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_ACCEPTED, false) &&
            prefs.getString(KEY_VERSION, "") == CURRENT_TERMS_VERSION
    }

    fun recordAcceptance(context: Context) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_ACCEPTED, true)
            .putString(KEY_VERSION, CURRENT_TERMS_VERSION)
            .putLong(KEY_TIMESTAMP, System.currentTimeMillis())
            .apply()
    }

    fun getAcceptanceSummary(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_ACCEPTED, false)) return "Not yet accepted"
        val ts = prefs.getLong(KEY_TIMESTAMP, 0L)
        val ver = prefs.getString(KEY_VERSION, CURRENT_TERMS_VERSION) ?: CURRENT_TERMS_VERSION
        val dateStr = if (ts > 0L) {
            SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(ts))
        } else {
            "Recorded"
        }
        return "Accepted v$ver • $dateStr"
    }
}

@Composable
fun LegalConsentDialog(
    onAccepted: () -> Unit
) {
    val context = LocalContext.current
    var checked by remember { mutableStateOf(false) }
    var activeDoc by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = { /* Explicit consent required on first launch */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MeloSurface,
            tonalElevation = 12.dp,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight()
        ) {
            Column(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xFF1A1628), MeloSurface)
                        )
                    )
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MeloGold.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MeloGold,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "MELOMUSIC",
                            color = MeloGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.6.sp
                        )
                        Text(
                            text = "Privacy & Terms",
                            color = Color.White,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Your playlists, liked songs, and preferences stay on your device (with optional cloud sync if you sign in). Zero ad trackers, zero data selling, and zero AI training on your data.",
                    color = Color(0xFFDADAE6),
                    fontSize = 13.5.sp,
                    lineHeight = 20.sp
                )

                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MeloCard,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { activeDoc = "privacy" }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.PrivacyTip, null, tint = MeloGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Privacy Policy", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MeloCard,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { activeDoc = "terms" }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.Gavel, null, tint = MeloGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Terms of Use", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (checked) MeloGold.copy(alpha = 0.14f) else MeloCard)
                        .clickable { checked = !checked }
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (checked) MeloGold else Color(0xFF282838)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (checked) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Checked",
                                tint = Color.Black,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "I have read and agree to the Privacy Policy and Terms of Service.",
                        color = Color.White,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }

                Spacer(Modifier.height(18.dp))
                Button(
                    onClick = {
                        LegalCompliancePrefs.recordAcceptance(context)
                        onAccepted()
                    },
                    enabled = checked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MeloGold,
                        contentColor = Color.Black,
                        disabledContainerColor = Color(0xFF232330),
                        disabledContentColor = Color(0xFF7D7D8E)
                    )
                ) {
                    Text("Continue to MeloMusic", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
    }

    if (activeDoc != null) {
        LegalDocumentDialog(
            docType = activeDoc!!,
            onDismiss = { activeDoc = null }
        )
    }
}

@Composable
fun LegalDocumentDialog(
    docType: String,
    onDismiss: () -> Unit
) {
    val (title, body) = when (docType) {
        "privacy" -> "Privacy Policy" to PRIVACY_POLICY_TEXT
        "terms" -> "Terms of Service" to TERMS_OF_SERVICE_TEXT
        else -> "Open-Source Licenses" to OPEN_SOURCE_LICENSES_TEXT
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = MeloSurface,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.84f)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(title, color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MeloCard)
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                }
                Spacer(Modifier.height(14.dp))
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                    Text(
                        text = body.trim(),
                        color = Color(0xFFE0E0E8),
                        fontSize = 13.5.sp,
                        lineHeight = 20.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacyAndDataModalSheet(
    onDismiss: () -> Unit,
    onExportData: () -> Unit,
    onDeleteAllData: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeDoc by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MeloSurface,
        contentColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = "Privacy, Terms & Data",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = LegalCompliancePrefs.getAcceptanceSummary(context),
                fontSize = 12.5.sp,
                color = MeloGold
            )
            Spacer(Modifier.height(16.dp))

            LegalSheetActionRow(
                icon = Icons.Rounded.PrivacyTip,
                iconTint = MeloGold,
                title = "Privacy Policy",
                subtitle = "90-day cache limit, no tracking, no AI training",
                onClick = { activeDoc = "privacy" }
            )
            Spacer(Modifier.height(10.dp))

            LegalSheetActionRow(
                icon = Icons.Rounded.Gavel,
                iconTint = MeloGold,
                title = "Terms of Service",
                subtitle = "Personal use, no subscriptions, optional support",
                onClick = { activeDoc = "terms" }
            )
            Spacer(Modifier.height(10.dp))

            LegalSheetActionRow(
                icon = Icons.Rounded.VerifiedUser,
                iconTint = MeloGold,
                title = "Open-Source Licenses",
                subtitle = "Apache-2.0 & third-party library attributions",
                onClick = { activeDoc = "licenses" }
            )
            Spacer(Modifier.height(10.dp))

            LegalSheetActionRow(
                icon = Icons.Rounded.Download,
                iconTint = Color(0xFF66E3A4),
                title = "Export My Data",
                subtitle = "Save a JSON copy of your library & preferences",
                onClick = {
                    onExportData()
                    Toast.makeText(context, "Data exported to Downloads", Toast.LENGTH_SHORT).show()
                }
            )
            Spacer(Modifier.height(10.dp))

            LegalSheetActionRow(
                icon = Icons.Rounded.DeleteForever,
                iconTint = Color(0xFFFF6B6B),
                title = "Delete My Data",
                titleColor = Color(0xFFFF6B6B),
                subtitle = "Clear local library, cache, and account sync",
                onClick = { confirmDelete = true }
            )
        }
    }

    if (activeDoc != null) {
        LegalDocumentDialog(docType = activeDoc!!, onDismiss = { activeDoc = null })
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            containerColor = MeloCard,
            title = { Text("Delete all your data?", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "This will permanently clear your liked songs, playlists, listening history, and cached files from this device.",
                    color = Color(0xFFE0E0E8)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmDelete = false
                        onDeleteAllData()
                        onDismiss()
                    }
                ) {
                    Text("Delete", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text("Cancel", color = Color.White)
                }
            }
        )
    }
}

@Composable
private fun LegalSheetActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    titleColor: Color = Color.White,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MeloCard,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = titleColor, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(2.dp))
                Text(subtitle, color = Color(0xFFB8B8C8), fontSize = 12.sp)
            }
        }
    }
}

private const val PRIVACY_POLICY_TEXT = """
MeloMusic Privacy Policy (v1.0)

1. Data We Store Locally
Your liked songs, playlists, listening history, and audio quality preferences are stored locally on your device using Android Room and EncryptedSharedPreferences.

2. Optional Cloud Sync
If you choose to sign in, your library metadata is synced to your account via Supabase so you can restore it across devices.

3. No Tracking, No Ads, No AI Training
MeloMusic contains no advertising SDKs, no third-party analytics trackers, and does not use your listening data to train AI models.

4. Data Retention Limits
Cached audio streams and temporary search caches are automatically bounded and purged after 90 days of inactivity or when you clear app data.

5. Your Rights (Access & Deletion)
You can export a JSON copy of your data or permanently delete all local data at any time from Account > Privacy, Terms & Data.
"""

private const val TERMS_OF_SERVICE_TEXT = """
MeloMusic Terms of Service (v1.0)

1. Personal Use
MeloMusic is provided for personal, non-commercial music playback and organization.

2. No Subscriptions or Hidden Charges
MeloMusic has no paid subscriptions or recurring auto-renewals. Any "Buy me a Chai" contribution is strictly optional and one-time via your UPI app.

3. Third-Party Services
Search and streaming metadata are fetched from public third-party APIs. Availability of external tracks is subject to those providers.

4. Updates & Changes
Continued use of updated terms requires your explicit acceptance when material changes are made.
"""

private const val OPEN_SOURCE_LICENSES_TEXT = """
Open-Source Attributions

MeloMusic uses the following open-source libraries (licensed under Apache License 2.0):
• AndroidX Core, AppCompat, Activity Compose, Room, Security Crypto
• Jetpack Compose & Material 3
• AndroidX Media3 (ExoPlayer, MediaSession, DataSource)
• OkHttp (Square)
• Coil Compose
• Gson (Google)
"""
