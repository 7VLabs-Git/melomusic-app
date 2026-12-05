// File: app/src/main/java/com/melomusic/app/ui/SoftwareUpdateScene.kt
package com.melomusic.app.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.melomusic.app.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val UpdateBgVoid = Color(0xFF05060A)
private val UpdateCardGlass = Color(0xCC13151F)
private val UpdateCardElevated = Color(0xFF1A1D29)
private val UpdateAccentBlue = Color(0xFF4FD2FF)
private val UpdateAccentIndigo = Color(0xFF7B61FF)
private val UpdateAccentEmerald = Color(0xFF34D399)
private val UpdateAccentGold = Color(0xFFFFCD01)
private val UpdateAccentRed = Color(0xFFFF5252)
private val UpdateTextPure = Color(0xFFF8F9FC)
private val UpdateTextMuted = Color(0xA6FFFFFF)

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

    val targetHeroTint = when (stateKey) {
        "available" -> UpdateAccentBlue
        "error" -> UpdateAccentRed
        "checking" -> UpdateAccentIndigo
        else -> UpdateAccentEmerald
    }
    val heroTint by animateColorAsState(
        targetValue = targetHeroTint,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "hero_tint"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "coloros17_aura")
    val auraDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aura_drift"
    )
    val breatheScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe_scale"
    )
    val orbitAngle = if (stateKey == "checking") {
        val angle by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(5500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orbit_angle"
        )
        angle
    } else 0f

    val shimmerSweep = if (stateKey == "available") {
        val sweep by infiniteTransition.animateFloat(
            initialValue = -0.5f,
            targetValue = 1.5f,
            animationSpec = infiniteRepeatable(
                animation = tween(3800, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_sweep"
        )
        sweep
    } else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UpdateBgVoid)
    ) {
        // ColorOS 17 Living Luminous Fluid Mesh Aura (soft radial gradients without expensive per-frame RenderEffect blur)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(420.dp)
        ) {
            val driftX = cos(auraDrift) * size.width * 0.14f
            val driftY = sin(auraDrift) * 32f
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to heroTint.copy(alpha = 0.28f),
                    0.65f to heroTint.copy(alpha = 0.08f),
                    1.0f to Color.Transparent,
                    center = Offset(size.width * 0.5f + driftX, 90f + driftY),
                    radius = size.width * 0.78f
                ),
                radius = size.width * 0.78f,
                center = Offset(size.width * 0.5f + driftX, 90f + driftY)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to UpdateAccentIndigo.copy(alpha = 0.22f),
                    0.7f to Color.Transparent,
                    center = Offset(size.width * 0.25f - driftX * 0.6f, 160f - driftY),
                    radius = size.width * 0.6f
                ),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.25f - driftX * 0.6f, 160f - driftY)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // ColorOS 17 Minimal Glass Top Bar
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
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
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
                        .background(Color.White.copy(alpha = 0.08f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Official",
                        color = UpdateTextPure,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Main Animated Content
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                AnimatedContent(
                    targetState = stateKey,
                    transitionSpec = {
                        (fadeIn(tween(340, easing = FastOutSlowInEasing)) +
                            scaleIn(initialScale = 0.96f, animationSpec = spring(stiffness = Spring.StiffnessMediumLow))) togetherWith
                            fadeOut(tween(180))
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
                                    modifier = Modifier.size(144.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Outer orbiting luminous arc
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .rotate(orbitAngle)
                                    ) {
                                        drawArc(
                                            brush = Brush.sweepGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    UpdateAccentBlue.copy(alpha = 0.85f),
                                                    UpdateAccentIndigo,
                                                    Color.Transparent
                                                )
                                            ),
                                            startAngle = 0f,
                                            sweepAngle = 240f,
                                            useCenter = false,
                                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    // Inner counter-rotating arc
                                    Canvas(
                                        modifier = Modifier
                                            .size(106.dp)
                                            .rotate(-orbitAngle * 1.4f)
                                    ) {
                                        drawArc(
                                            brush = Brush.sweepGradient(
                                                listOf(
                                                    Color.Transparent,
                                                    UpdateAccentGold.copy(alpha = 0.75f),
                                                    Color.Transparent
                                                )
                                            ),
                                            startAngle = 60f,
                                            sweepAngle = 160f,
                                            useCenter = false,
                                            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .scale(breatheScale)
                                            .clip(CircleShape)
                                            .background(UpdateAccentIndigo.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_melo_logo),
                                            contentDescription = null,
                                            tint = Color.Unspecified,
                                            modifier = Modifier.size(38.dp)
                                        )
                                    }
                                }

                                Spacer(Modifier.height(28.dp))
                                Text(
                                    text = "Checking for updates…",
                                    color = UpdateTextPure,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.3).sp
                                )
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Melo Music $currentVersion • Build $currentVersionCode",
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
                                        .size(96.dp)
                                        .scale(breatheScale)
                                        .clip(CircleShape)
                                        .background(UpdateAccentRed.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = UpdateAccentRed,
                                        modifier = Modifier.size(44.dp)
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
                                // ColorOS 17 Cinematic Version Poster Card
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(30.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        Color(0xFF142B47),
                                                        Color(0xFF181A33),
                                                        UpdateCardGlass
                                                    )
                                                )
                                            )
                                    ) {
                                        // Animated light sweep across poster card
                                        Canvas(modifier = Modifier.matchParentSize()) {
                                            val sweepX = size.width * shimmerSweep
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(
                                                        UpdateAccentBlue.copy(alpha = 0.18f),
                                                        Color.Transparent
                                                    ),
                                                    center = Offset(sweepX, size.height * 0.25f),
                                                    radius = size.width * 0.55f
                                                ),
                                                radius = size.width * 0.55f,
                                                center = Offset(sweepX, size.height * 0.25f)
                                            )
                                        }

                                        Column(modifier = Modifier.padding(24.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(48.dp)
                                                            .clip(RoundedCornerShape(16.dp))
                                                            .background(Color.White.copy(alpha = 0.08f)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            painter = painterResource(id = R.drawable.ic_melo_logo),
                                                            contentDescription = "Melo",
                                                            tint = Color.Unspecified,
                                                            modifier = Modifier.size(34.dp)
                                                        )
                                                    }
                                                    Spacer(Modifier.width(12.dp))
                                                    Column {
                                                        Text(
                                                            text = "Melo Music",
                                                            color = UpdateTextPure,
                                                            fontSize = 16.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = "New version ready",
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

                                            Spacer(Modifier.height(22.dp))

                                            Text(
                                                text = "Melo ${updateVersion.orEmpty()}",
                                                color = UpdateTextPure,
                                                fontSize = 32.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = (-0.7).sp
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = metaSummary,
                                                color = UpdateTextMuted,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Medium
                                            )

                                            if (isDownloading || isReadyToInstall || downloadError != null) {
                                                Spacer(Modifier.height(20.dp))
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(20.dp))
                                                        .background(Color.Black.copy(alpha = 0.36f))
                                                        .padding(16.dp)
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
                                                                    modifier = Modifier.size(20.dp)
                                                                )
                                                                Spacer(Modifier.width(8.dp))
                                                                Text(
                                                                    text = "Package verified & ready to install",
                                                                    color = UpdateAccentEmerald,
                                                                    fontSize = 13.5.sp,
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
                                                                        .height(8.dp)
                                                                        .clip(RoundedCornerShape(50))
                                                                )
                                                            } else {
                                                                LinearProgressIndicator(
                                                                    color = UpdateAccentBlue,
                                                                    trackColor = Color.White.copy(alpha = 0.12f),
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .height(8.dp)
                                                                        .clip(RoundedCornerShape(50))
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // Release Notes Card
                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(26.dp))
                                            .background(UpdateCardGlass)
                                            .padding(22.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.AutoAwesome,
                                                contentDescription = null,
                                                tint = UpdateAccentBlue,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = "What's new",
                                                color = UpdateTextPure,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(Modifier.height(14.dp))
                                        val cleanedLines = parseReleaseNotes(updateNotes)
                                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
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
                                            .clip(RoundedCornerShape(26.dp))
                                            .background(UpdateCardGlass)
                                            .padding(22.dp),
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
                            // ColorOS 17 Up-to-date Poster Hero + Build Details
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(30.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        Color(0xFF0E2622),
                                                        Color(0xFF121622),
                                                        UpdateCardGlass
                                                    )
                                                )
                                            )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 24.dp, vertical = 34.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier.size(110.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .scale(breatheScale)
                                                        .clip(CircleShape)
                                                        .background(UpdateAccentEmerald.copy(alpha = 0.10f))
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(82.dp)
                                                        .clip(CircleShape)
                                                        .background(UpdateAccentEmerald.copy(alpha = 0.18f)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Verified,
                                                        contentDescription = null,
                                                        tint = UpdateAccentEmerald,
                                                        modifier = Modifier.size(42.dp)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(20.dp))
                                            Text(
                                                text = "Your app is up to date",
                                                color = UpdateTextPure,
                                                fontSize = 25.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = (-0.4).sp,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(Modifier.height(8.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(UpdateAccentEmerald.copy(alpha = 0.14f))
                                                    .padding(horizontal = 14.dp, vertical = 5.dp)
                                            ) {
                                                Text(
                                                    text = "Melo Music $currentVersion",
                                                    color = UpdateAccentEmerald,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            Spacer(Modifier.height(10.dp))
                                            Text(
                                                text = "Last checked: ${formatLastChecked(lastCheckedAtMs)}",
                                                color = UpdateTextMuted,
                                                fontSize = 12.5.sp
                                            )
                                        }
                                    }
                                }

                                item {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(26.dp))
                                            .background(UpdateCardGlass)
                                            .padding(22.dp),
                                        verticalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        Text(
                                            text = "Build details",
                                            color = UpdateTextPure,
                                            fontSize = 15.5.sp,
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
                                            .clip(RoundedCornerShape(24.dp))
                                            .background(UpdateCardGlass)
                                            .padding(18.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(UpdateAccentGold.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Security,
                                                contentDescription = null,
                                                tint = UpdateAccentGold,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Spacer(Modifier.width(14.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(
                                                text = "Signature-verified updates",
                                                color = UpdateTextPure,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Spacer(Modifier.height(2.dp))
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

            // Bottom Pinned Action Bar with Tactile Spring Press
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

                val animatedBtnColor by animateColorAsState(
                    targetValue = buttonColor,
                    animationSpec = tween(300),
                    label = "btn_color"
                )
                val interactionSource = remember { MutableInteractionSource() }
                val isPressed by interactionSource.collectIsPressedAsState()
                val pressScale by animateFloatAsState(
                    targetValue = if (isPressed && enabled) 0.96f else 1f,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium),
                    label = "btn_press_scale"
                )

                val textColor = if (enabled) Color(0xFF050608) else UpdateTextMuted

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .scale(pressScale)
                        .height(56.dp)
                        .clip(RoundedCornerShape(28.dp))
                        .background(animatedBtnColor)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            enabled = enabled
                        ) {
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
                        fontSize = 15.5.sp,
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
