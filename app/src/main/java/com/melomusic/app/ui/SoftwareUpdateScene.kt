// File: app/src/main/java/com/melomusic/app/ui/SoftwareUpdateScene.kt
package com.melomusic.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melomusic.app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private val UpdateBgVoid = Color(0xFF06070A)
private val UpdateCardSurface = Color(0xFF121319)
private val UpdateCardElevated = Color(0xFF191B24)
private val UpdateAccentBlue = Color(0xFF4FC3F7)
private val UpdateAccentEmerald = Color(0xFF34D399)
private val UpdateAccentGold = Color(0xFFFFCD01)
private val UpdateAccentRed = Color(0xFFFF5252)
private val UpdateTextPure = Color(0xFFF7F8FA)
private val UpdateTextMuted = Color(0x99FFFFFF)

@Composable
fun SoftwareUpdateScene(
    currentVersion: String,
    currentVersionCode: Int,
    updateVersion: String?,
    updateNotes: String,
    updateSizeBytes: Long,
    updatePublishedAt: String,
    isCheckingUpdate: Boolean,
    updateCheckError: String?,
    lastCheckedAtMs: Long,
    isDownloading: Boolean,
    downloadProgress: Float,
    downloadedBytes: Long,
    totalBytes: Long,
    isReadyToInstall: Boolean,
    downloadError: String?,
    onBack: () -> Unit,
    onCheckForUpdate: () -> Unit,
    onDownloadAndInstall: () -> Unit,
    onInstallReadyApk: () -> Unit
) {
    val stateKey = when {
        isCheckingUpdate -> "checking"
        updateVersion != null -> "available"
        updateCheckError != null -> "error"
        else -> "uptodate"
    }

    val heroTint = when (stateKey) {
        "available" -> UpdateAccentBlue
        "error" -> UpdateAccentRed
        else -> UpdateAccentEmerald
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UpdateBgVoid)
    ) {
        // Subtle ColorOS / Pixel atmospheric top glow
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .blur(90.dp)
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to heroTint.copy(alpha = 0.16f),
                    0.75f to Color.Transparent,
                    center = Offset(size.width * 0.5f, 0f),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.5f, 0f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // Top Bar (ColorOS / Pixel style)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.07f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = UpdateTextPure,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Text(
                        text = "Software update",
                        color = UpdateTextPure,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = (-0.3).sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.07f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Official",
                        color = UpdateTextMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Scrollable Main Body
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AnimatedContent(
                    targetState = stateKey,
                    transitionSpec = {
                        fadeIn(tween(240, easing = FastOutSlowInEasing)) togetherWith
                            fadeOut(tween(160))
                    },
                    label = "software_update_state"
                ) { currentState ->
                    when (currentState) {
                        "checking" -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 28.dp, vertical = 24.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(88.dp)
                                        .clip(CircleShape)
                                        .background(UpdateAccentBlue.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        color = UpdateAccentBlue,
                                        strokeWidth = 3.5.dp,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                                Spacer(Modifier.height(26.dp))
                                Text(
                                    text = "Checking for updates…",
                                    color = UpdateTextPure,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Installed version $currentVersion",
                                    color = UpdateTextMuted,
                                    fontSize = 14.sp
                                )
                            }
                        }

                        "error" -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(horizontal = 28.dp, vertical = 24.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(84.dp)
                                        .clip(CircleShape)
                                        .background(UpdateAccentRed.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = UpdateAccentRed,
                                        modifier = Modifier.size(40.dp)
                                    )
                                }
                                Spacer(Modifier.height(24.dp))
                                Text(
                                    text = "Couldn't check for updates",
                                    color = UpdateTextPure,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = updateCheckError ?: "Check your internet connection and try again.",
                                    color = UpdateTextMuted,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center,
                                    lineHeight = 20.sp
                                )
                            }
                        }

                        "available" -> {
                            val formattedSize = if (updateSizeBytes > 0L) formatUpdateSize(updateSizeBytes) else ""
                            val formattedDate = formatReleaseDate(updatePublishedAt)
                            val metaSummary = listOfNotNull(
                                formattedSize.takeIf { it.isNotBlank() },
                                formattedDate.takeIf { it.isNotBlank() },
                                "Official Release"
                            ).joinToString(" • ")

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // ColorOS-style Version Poster Card
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(28.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        Color(0xFF112438),
                                                        Color(0xFF111522),
                                                        UpdateCardSurface
                                                    )
                                                )
                                            )
                                            .padding(22.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    painter = painterResource(id = R.drawable.ic_melo_logo),
                                                    contentDescription = "Melo",
                                                    tint = Color.Unspecified,
                                                    modifier = Modifier.size(46.dp)
                                                )
                                                Spacer(Modifier.width(12.dp))
                                                Column {
                                                    Text(
                                                        text = "Melo Music",
                                                        color = UpdateTextPure,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "New update ready",
                                                        color = UpdateAccentBlue,
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }

                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(UpdateAccentBlue.copy(alpha = 0.18f))
                                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = updateVersion.orEmpty(),
                                                    color = UpdateAccentBlue,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.ExtraBold
                                                )
                                            }
                                        }

                                        Spacer(Modifier.height(20.dp))

                                        Text(
                                            text = "Melo ${updateVersion.orEmpty()}",
                                            color = UpdateTextPure,
                                            fontSize = 28.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = (-0.5).sp
                                        )
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = metaSummary,
                                            color = UpdateTextMuted,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium
                                        )

                                        // Live Download / Install Progress Strip
                                        if (isDownloading || isReadyToInstall || downloadError != null) {
                                            Spacer(Modifier.height(18.dp))
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(18.dp))
                                                    .background(Color.Black.copy(alpha = 0.32f))
                                                    .padding(14.dp)
                                            ) {
                                                when {
                                                    downloadError != null -> {
                                                        Text(
                                                            text = downloadError,
                                                            color = UpdateAccentRed,
                                                            fontSize = 13.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }
                                                    isReadyToInstall -> {
                                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.CheckCircle,
                                                                contentDescription = null,
                                                                tint = UpdateAccentEmerald,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                            Spacer(Modifier.width(8.dp))
                                                            Text(
                                                                text = "Package downloaded & ready to install",
                                                                color = UpdateAccentEmerald,
                                                                fontSize = 13.sp,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                        }
                                                    }
                                                    else -> {
                                                        val smoothProgress by animateFloatAsState(
                                                            targetValue = downloadProgress.coerceIn(0f, 1f),
                                                            animationSpec = tween(250),
                                                            label = "apk_dl_progress"
                                                        )
                                                        val pct = (smoothProgress * 100).roundToInt()
                                                        Row(
                                                            modifier = Modifier.fillMaxWidth(),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = if (downloadProgress >= 0f) "Downloading update… $pct%" else "Preparing download…",
                                                                color = UpdateTextPure,
                                                                fontSize = 13.sp,
                                                                fontWeight = FontWeight.SemiBold
                                                            )
                                                            if (totalBytes > 0L) {
                                                                Text(
                                                                    text = "${formatUpdateSize(downloadedBytes)} / ${formatUpdateSize(totalBytes)}",
                                                                    color = UpdateTextMuted,
                                                                    fontSize = 11.5.sp
                                                                )
                                                            }
                                                        }
                                                        Spacer(Modifier.height(10.dp))
                                                        if (downloadProgress >= 0f) {
                                                            LinearProgressIndicator(
                                                                progress = { smoothProgress },
                                                                color = UpdateAccentBlue,
                                                                trackColor = Color.White.copy(alpha = 0.12f),
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .height(7.dp)
                                                                    .clip(RoundedCornerShape(50))
                                                            )
                                                        } else {
                                                            LinearProgressIndicator(
                                                                color = UpdateAccentBlue,
                                                                trackColor = Color.White.copy(alpha = 0.12f),
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .height(7.dp)
                                                                    .clip(RoundedCornerShape(50))
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Release Notes Card (ColorOS changelog card)
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(UpdateCardSurface)
                                            .padding(20.dp)
                                    ) {
                                        Text(
                                            text = "What's new",
                                            color = UpdateTextPure,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(Modifier.height(12.dp))
                                        val cleanedLines = parseReleaseNotes(updateNotes)
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            cleanedLines.forEach { line ->
                                                Text(
                                                    text = line,
                                                    color = UpdateTextMuted,
                                                    fontSize = 14.sp,
                                                    lineHeight = 21.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                // Version & Security Comparison Card
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(UpdateCardSurface)
                                            .padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        UpdateInfoRow("Installed version", currentVersion)
                                        UpdateInfoRow("Target version", updateVersion.orEmpty())
                                        UpdateInfoRow("Verification", "Signed APK & HTTPS")
                                    }
                                }
                            }
                        }

                        else -> {
                            // Up-to-date state (Android Pixel System Update style)
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(28.dp))
                                            .background(UpdateCardSurface)
                                            .padding(horizontal = 24.dp, vertical = 32.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(76.dp)
                                                .clip(CircleShape)
                                                .background(UpdateAccentEmerald.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = null,
                                                tint = UpdateAccentEmerald,
                                                modifier = Modifier.size(38.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(20.dp))
                                        Text(
                                            text = "Your app is up to date",
                                            color = UpdateTextPure,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = "Melo Music $currentVersion",
                                            color = UpdateAccentEmerald,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Last checked: ${formatLastChecked(lastCheckedAtMs)}",
                                            color = UpdateTextMuted,
                                            fontSize = 12.5.sp
                                        )
                                    }
                                }

                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(UpdateCardSurface)
                                            .padding(20.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Text(
                                            text = "Build details",
                                            color = UpdateTextPure,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        UpdateInfoRow("Version", currentVersion)
                                        UpdateInfoRow("Build number", "Build $currentVersionCode")
                                        UpdateInfoRow("Release channel", "Official Stable")
                                        UpdateInfoRow("Package", "com.melomusic.app")
                                    }
                                }

                                item {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(UpdateCardElevated)
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(UpdateAccentGold.copy(alpha = 0.14f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Security,
                                                contentDescription = null,
                                                tint = UpdateAccentGold,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = "Signature-verified updates",
                                                color = UpdateTextPure,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = "Every APK is verified against the app's signing certificate before installation.",
                                                color = UpdateTextMuted,
                                                fontSize = 12.sp,
                                                lineHeight = 17.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom Pinned Action Bar (Pixel System Update style)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UpdateBgVoid)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                val (buttonText, buttonColor, buttonIcon, enabled) = when {
                    isCheckingUpdate -> Quad("Checking for update…", UpdateCardElevated, Icons.Rounded.Refresh, false)
                    isDownloading -> Quad(
                        if (downloadProgress >= 0f) "Downloading ${(downloadProgress * 100).roundToInt()}%…" else "Downloading…",
                        UpdateCardElevated,
                        Icons.Rounded.Download,
                        false
                    )
                    isReadyToInstall -> Quad("Install update", UpdateAccentEmerald, Icons.Rounded.InstallMobile, true)
                    updateVersion != null -> Quad("Download & install", UpdateAccentBlue, Icons.Rounded.SystemUpdateAlt, true)
                    updateCheckError != null -> Quad("Try again", UpdateAccentGold, Icons.Rounded.Refresh, true)
                    else -> Quad("Check for update", UpdateAccentGold, Icons.Rounded.Refresh, true)
                }

                val textColor = if (enabled) Color(0xFF050608) else UpdateTextMuted

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(buttonColor)
                        .clickable(enabled = enabled) {
                            when {
                                isReadyToInstall -> onInstallReadyApk()
                                updateVersion != null -> onDownloadAndInstall()
                                else -> onCheckForUpdate()
                            }
                        },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = buttonIcon,
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = buttonText,
                        color = textColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun UpdateInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = UpdateTextMuted,
            fontSize = 13.5.sp
        )
        Text(
            text = value,
            color = UpdateTextPure,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun parseReleaseNotes(raw: String): List<String> {
    val lines = raw.lines()
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .map { line ->
            line.removePrefix("### ").removePrefix("## ").removePrefix("# ")
                .replace(Regex("^[-*]\\s+"), "• ")
                .replace("**", "")
        }
    return lines.ifEmpty { listOf("• Performance optimizations, playback reliability upgrades, and UI refinements.") }
}

private fun formatUpdateSize(bytes: Long): String {
    if (bytes <= 0L) return ""
    val mb = bytes.toFloat() / (1024f * 1024f)
    return if (mb >= 1f) "%.1f MB".format(mb) else "${(bytes / 1024L).coerceAtLeast(1L)} KB"
}

private fun formatReleaseDate(isoDate: String): String {
    if (isoDate.isBlank()) return ""
    return runCatching {
        val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        val date = parser.parse(isoDate) ?: return ""
        SimpleDateFormat("MMM d, yyyy", Locale.US).format(date)
    }.getOrDefault("")
}

private fun formatLastChecked(timestampMs: Long): String {
    if (timestampMs <= 0L) return "Just now"
    val diffMs = (System.currentTimeMillis() - timestampMs).coerceAtLeast(0L)
    return when {
        diffMs < 60_000L -> "Just now"
        diffMs < 3_600_000L -> "${diffMs / 60_000L}m ago"
        else -> SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(timestampMs))
    }
}
