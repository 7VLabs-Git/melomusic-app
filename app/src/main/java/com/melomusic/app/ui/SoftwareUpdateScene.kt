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
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdateAlt
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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

private val UpdateBgVoid: Color @Composable get() = MeloTheme.colors.voidBg
private val UpdateCardGlass: Color
    @Composable get() = when {
        MeloTheme.isSakura -> Color(0xEBFFF8FB)
        MeloTheme.isLight -> Color(0xEBFFFFFF)
        MeloTheme.isSpidey -> Color(0xD810172A)
        else -> Color(0xD8131622)
    }
private val UpdateCardElevated: Color @Composable get() = MeloTheme.colors.cardSurfaceElevated
private val UpdateAccentBlue = Color(0xFF42C8FF)
private val UpdateAccentCyan = Color(0xFF6AE3FF)
private val UpdateAccentIndigo = Color(0xFF6E68FF)
private val UpdateAccentEmerald = Color(0xFF2EDB9B)
private val UpdateAccentGold: Color @Composable get() = MeloTheme.accentGold
private val UpdateAccentRed: Color @Composable get() = MeloTheme.accentPrimary
private val UpdateTextPure: Color @Composable get() = MeloTheme.colors.textPure
private val UpdateTextMuted: Color @Composable get() = MeloTheme.colors.textMuted

@Composable
private fun glassRimBrush(): Brush {
    val isLight = MeloTheme.isLight
    return Brush.verticalGradient(
        if (isLight) {
            listOf(Color.White.copy(alpha = 0.85f), Color.Black.copy(alpha = 0.06f))
        } else {
            listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.03f))
        }
    )
}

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
    onCancelDownload: () -> Unit = {},
    onInstallReadyApk: () -> Unit
) {
    val stateKey = when {
        isCheckingUpdate -> "checking"
        updateVersion != null -> "available"
        updateCheckError != null -> "error"
        else -> "uptodate"
    }

    val targetHeroTint = when {
        stateKey == "available" && MeloTheme.isSpidey -> Color(0xFFE62429)
        stateKey == "available" && MeloTheme.isSakura -> Color(0xFFE85692)
        stateKey == "available" -> UpdateAccentBlue
        stateKey == "error" -> UpdateAccentRed
        stateKey == "checking" -> UpdateAccentIndigo
        else -> UpdateAccentEmerald
    }
    val heroTint by animateColorAsState(
        targetValue = targetHeroTint,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "hero_tint"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "coloros17_fluid")
    val auraDrift by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(13_000, easing = LinearEasing),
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
    val shimmerSweep by infiniteTransition.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep"
    )
    val indeterminatePhase by infiniteTransition.animateFloat(
        initialValue = -0.4f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "indeterminate_phase"
    )
    val checkSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "check_spin"
    )

    val logoResId = when (MeloTheme.specialTheme) {
        MeloSpecialTheme.SAKURA -> R.drawable.ic_melo_logo_sakura
        MeloSpecialTheme.SPIDEY -> R.drawable.ic_melo_logo_spidey
        MeloSpecialTheme.NONE -> R.drawable.ic_melo_logo
    }

    val isLight = MeloTheme.isLight
    val rimBrush = glassRimBrush()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(UpdateBgVoid)
    ) {
        // ColorOS 17 Living Luminous Fluid Mesh Backdrop
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(480.dp)
        ) {
            val driftX = cos(auraDrift) * size.width * 0.16f
            val driftY = sin(auraDrift) * 34f
            val orbAlphaBoost = if (isLight) 0.42f else 0.30f
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to heroTint.copy(alpha = orbAlphaBoost),
                    0.55f to heroTint.copy(alpha = orbAlphaBoost * 0.35f),
                    1.0f to Color.Transparent,
                    center = Offset(size.width * 0.5f + driftX, 90f + driftY),
                    radius = size.width * 0.85f
                ),
                radius = size.width * 0.85f,
                center = Offset(size.width * 0.5f + driftX, 90f + driftY)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to UpdateAccentIndigo.copy(alpha = orbAlphaBoost * 0.85f),
                    0.65f to Color.Transparent,
                    center = Offset(size.width * 0.18f - driftX * 0.55f, 175f - driftY),
                    radius = size.width * 0.66f
                ),
                radius = size.width * 0.66f,
                center = Offset(size.width * 0.18f - driftX * 0.55f, 175f - driftY)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to UpdateAccentCyan.copy(alpha = orbAlphaBoost * 0.62f),
                    0.70f to Color.Transparent,
                    center = Offset(size.width * 0.86f - driftX * 0.4f, 120f + driftY * 0.6f),
                    radius = size.width * 0.55f
                ),
                radius = size.width * 0.55f,
                center = Offset(size.width * 0.86f - driftX * 0.4f, 120f + driftY * 0.6f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            // ColorOS 17 Minimal Floating Glass Header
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
                            .background(UpdateCardGlass)
                            .border(0.8.dp, rimBrush, CircleShape)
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
                        letterSpacing = (-0.4).sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(UpdateCardGlass)
                        .border(0.8.dp, rimBrush, RoundedCornerShape(50))
                        .padding(horizontal = 13.dp, vertical = 6.dp)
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
                                // ColorOS 17 glowing orbital checking ring
                                Box(
                                    modifier = Modifier.size(98.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val stroke = 3.5.dp.toPx()
                                        drawCircle(
                                            color = UpdateAccentIndigo.copy(alpha = 0.14f),
                                            style = Stroke(width = stroke)
                                        )
                                        drawArc(
                                            brush = Brush.sweepGradient(
                                                listOf(Color.Transparent, UpdateAccentIndigo, UpdateAccentCyan)
                                            ),
                                            startAngle = checkSpin,
                                            sweepAngle = 250f,
                                            useCenter = false,
                                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                                        )
                                    }
                                    Icon(
                                        painter = painterResource(id = logoResId),
                                        contentDescription = "Melo",
                                        tint = Color.Unspecified,
                                        modifier = Modifier.size(44.dp)
                                    )
                                }
                                Spacer(Modifier.height(26.dp))
                                Text(
                                    text = "Checking for updates…",
                                    color = UpdateTextPure,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = (-0.3).sp
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = "Melo Music $currentVersion • Build $currentVersionCode",
                                    color = UpdateTextMuted,
                                    fontSize = 13.5.sp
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
                                        .size(104.dp)
                                        .scale(breatheScale)
                                        .clip(CircleShape)
                                        .background(UpdateAccentRed.copy(alpha = 0.13f))
                                        .border(1.dp, UpdateAccentRed.copy(alpha = 0.28f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CloudOff,
                                        contentDescription = null,
                                        tint = UpdateAccentRed,
                                        modifier = Modifier.size(46.dp)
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
                            val posterShape = RoundedCornerShape(32.dp)

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // ColorOS 17 Luminous Glass Hero Poster Card
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .shadow(
                                                elevation = if (isLight) 14.dp else 0.dp,
                                                shape = posterShape,
                                                ambientColor = heroTint.copy(alpha = 0.24f),
                                                spotColor = heroTint.copy(alpha = 0.28f)
                                            )
                                            .clip(posterShape)
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        when {
                                                            MeloTheme.isSpidey -> Color(0xFF340A16)
                                                            MeloTheme.isSakura -> Color(0xFFFFD6E6)
                                                            MeloTheme.isLight -> Color(0xFFDCEEFF)
                                                            else -> Color(0xFF142B47)
                                                        },
                                                        when {
                                                            MeloTheme.isSpidey -> Color(0xFF0F1B3D)
                                                            MeloTheme.isSakura -> Color(0xFFF3DCF8)
                                                            MeloTheme.isLight -> Color(0xFFECE9FF)
                                                            else -> Color(0xFF1A1E38)
                                                        },
                                                        UpdateCardGlass
                                                    )
                                                )
                                            )
                                            .border(0.9.dp, rimBrush, posterShape)
                                    ) {
                                        // Subtle luminous sweep across poster card
                                        Canvas(modifier = Modifier.matchParentSize()) {
                                            val sweepX = size.width * shimmerSweep
                                            drawCircle(
                                                brush = Brush.radialGradient(
                                                    colors = listOf(
                                                        heroTint.copy(alpha = 0.20f),
                                                        Color.Transparent
                                                    ),
                                                    center = Offset(sweepX, size.height * 0.22f),
                                                    radius = size.width * 0.58f
                                                ),
                                                radius = size.width * 0.58f,
                                                center = Offset(sweepX, size.height * 0.22f)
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
                                                            .size(50.dp)
                                                            .clip(RoundedCornerShape(16.dp))
                                                            .background(
                                                                if (isLight) Color.White.copy(alpha = 0.72f)
                                                                else Color.White.copy(alpha = 0.08f)
                                                            )
                                                            .border(0.8.dp, rimBrush, RoundedCornerShape(16.dp)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                            painter = painterResource(id = logoResId),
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
                                                            color = if (isLight && !MeloTheme.isSakura) Color(0xFF0B78B8) else heroTint,
                                                            fontSize = 12.5.sp,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }
                                                }

                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(50))
                                                        .background(heroTint.copy(alpha = 0.16f))
                                                        .border(0.8.dp, heroTint.copy(alpha = 0.32f), RoundedCornerShape(50))
                                                        .padding(horizontal = 12.dp, vertical = 5.dp)
                                                ) {
                                                    Text(
                                                        text = "NEW",
                                                        color = if (isLight && !MeloTheme.isSakura) Color(0xFF0B78B8) else heroTint,
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        letterSpacing = 0.8.sp
                                                    )
                                                }
                                            }

                                            Spacer(Modifier.height(24.dp))

                                            Text(
                                                text = "Melo ${updateVersion.orEmpty()}",
                                                color = UpdateTextPure,
                                                fontSize = 36.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = (-1.0).sp
                                            )
                                            Spacer(Modifier.height(10.dp))

                                            // Clean ColorOS 17 metadata chips
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (formattedSize.isNotBlank()) {
                                                    UpdateMetaChip(formattedSize)
                                                }
                                                if (formattedDate.isNotBlank()) {
                                                    UpdateMetaChip(formattedDate)
                                                }
                                                UpdateMetaChip("Stable")
                                            }

                                            // Polished Download Progress / Status Card
                                            if (isDownloading || isReadyToInstall || downloadError != null) {
                                                Spacer(Modifier.height(20.dp))
                                                val progressCardShape = RoundedCornerShape(22.dp)
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(progressCardShape)
                                                        .background(
                                                            if (isLight) Color.White.copy(alpha = 0.72f)
                                                            else Color.Black.copy(alpha = 0.32f)
                                                        )
                                                        .border(0.8.dp, rimBrush, progressCardShape)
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
                                                                animationSpec = tween(280, easing = FastOutSlowInEasing),
                                                                label = "apk_dl_progress"
                                                            )
                                                            val pct = (smoothProgress * 100).roundToInt()
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.CenterVertically
                                                            ) {
                                                                Column {
                                                                    Text(
                                                                        text = if (downloadProgress >= 0f) "Downloading update…" else "Preparing package…",
                                                                        color = UpdateTextPure,
                                                                        fontSize = 13.5.sp,
                                                                        fontWeight = FontWeight.SemiBold
                                                                    )
                                                                    Spacer(Modifier.height(2.dp))
                                                                    Text(
                                                                        text = if (totalBytes > 0L) {
                                                                            "${formatUpdateSize(downloadedBytes)} of ${formatUpdateSize(totalBytes)}"
                                                                        } else {
                                                                            "Connecting securely…"
                                                                        },
                                                                        color = UpdateTextMuted,
                                                                        fontSize = 11.5.sp
                                                                    )
                                                                }
                                                                if (downloadProgress >= 0f) {
                                                                    Text(
                                                                        text = "$pct%",
                                                                        color = if (isLight && !MeloTheme.isSakura) Color(0xFF0B78B8) else heroTint,
                                                                        fontSize = 20.sp,
                                                                        fontWeight = FontWeight.ExtraBold,
                                                                        letterSpacing = (-0.5).sp
                                                                    )
                                                                }
                                                            }

                                                            Spacer(Modifier.height(14.dp))

                                                            // Ultra-polished fluid gradient progress bar with shimmering sheen & glowing head orb
                                                            ColorOsFluidProgressBar(
                                                                progress = smoothProgress,
                                                                isIndeterminate = downloadProgress < 0f,
                                                                accentStart = UpdateAccentIndigo,
                                                                accentEnd = heroTint,
                                                                shimmerPhase = shimmerSweep,
                                                                indeterminatePhase = indeterminatePhase
                                                            )

                                                            Spacer(Modifier.height(12.dp))

                                                            // Inline quick Cancel chip
                                                            Row(
                                                                modifier = Modifier.fillMaxWidth(),
                                                                horizontalArrangement = Arrangement.End
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier
                                                                        .clip(RoundedCornerShape(50))
                                                                        .background(UpdateAccentRed.copy(alpha = 0.14f))
                                                                        .clickable(onClick = onCancelDownload)
                                                                        .padding(horizontal = 12.dp, vertical = 6.dp),
                                                                    verticalAlignment = Alignment.CenterVertically
                                                                ) {
                                                                    Icon(
                                                                        imageVector = Icons.Rounded.Close,
                                                                        contentDescription = "Cancel download",
                                                                        tint = UpdateAccentRed,
                                                                        modifier = Modifier.size(14.dp)
                                                                    )
                                                                    Spacer(Modifier.width(4.dp))
                                                                    Text(
                                                                        text = "Cancel",
                                                                        color = UpdateAccentRed,
                                                                        fontSize = 12.sp,
                                                                        fontWeight = FontWeight.Bold
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                // ColorOS 17 Release Notes Card
                                item {
                                    val notesShape = RoundedCornerShape(28.dp)
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(notesShape)
                                            .background(UpdateCardGlass)
                                            .border(0.8.dp, rimBrush, notesShape)
                                            .padding(22.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(heroTint.copy(alpha = 0.15f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.AutoAwesome,
                                                    contentDescription = null,
                                                    tint = if (isLight && !MeloTheme.isSakura) Color(0xFF0B78B8) else heroTint,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = "What's new",
                                                color = UpdateTextPure,
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Spacer(Modifier.height(14.dp))
                                        val cleanedLines = parseReleaseNotes(updateNotes)
                                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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

                                // Version & Verification Comparison Card
                                item {
                                    val infoShape = RoundedCornerShape(28.dp)
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(infoShape)
                                            .background(UpdateCardGlass)
                                            .border(0.8.dp, rimBrush, infoShape)
                                            .padding(22.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        UpdateInfoRow("Installed version", currentVersion)
                                        HorizontalDivider(color = MeloTheme.colors.divider)
                                        UpdateInfoRow("Target version", updateVersion.orEmpty())
                                        HorizontalDivider(color = MeloTheme.colors.divider)
                                        UpdateInfoRow("Verification", "Signed APK & HTTPS")
                                    }
                                }
                            }
                        }

                        else -> {
                            // ColorOS 17 Up-to-date Hero Card + Build Details
                            val heroShape = RoundedCornerShape(32.dp)
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                item {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .shadow(
                                                elevation = if (isLight) 12.dp else 0.dp,
                                                shape = heroShape,
                                                ambientColor = UpdateAccentEmerald.copy(alpha = 0.18f),
                                                spotColor = UpdateAccentEmerald.copy(alpha = 0.22f)
                                            )
                                            .clip(heroShape)
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(
                                                        when {
                                                            MeloTheme.isSpidey -> Color(0xFF1B0B1E)
                                                            MeloTheme.isSakura -> Color(0xFFFFDCE9)
                                                            MeloTheme.isLight -> Color(0xFFD9F5EA)
                                                            else -> Color(0xFF0E2622)
                                                        },
                                                        when {
                                                            MeloTheme.isSpidey -> Color(0xFF0D1A3B)
                                                            MeloTheme.isSakura -> Color(0xFFFCE8F3)
                                                            MeloTheme.isLight -> Color(0xFFEBF5FA)
                                                            else -> Color(0xFF121622)
                                                        },
                                                        UpdateCardGlass
                                                    )
                                                )
                                            )
                                            .border(0.9.dp, rimBrush, heroShape)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 24.dp, vertical = 38.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                modifier = Modifier.size(116.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .scale(breatheScale)
                                                        .clip(CircleShape)
                                                        .background(UpdateAccentEmerald.copy(alpha = 0.11f))
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .size(84.dp)
                                                        .clip(CircleShape)
                                                        .background(UpdateAccentEmerald.copy(alpha = 0.18f))
                                                        .border(1.dp, UpdateAccentEmerald.copy(alpha = 0.35f), CircleShape),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Verified,
                                                        contentDescription = null,
                                                        tint = UpdateAccentEmerald,
                                                        modifier = Modifier.size(44.dp)
                                                    )
                                                }
                                            }
                                            Spacer(Modifier.height(22.dp))
                                            Text(
                                                text = "Your app is up to date",
                                                color = UpdateTextPure,
                                                fontSize = 26.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = (-0.5).sp,
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(Modifier.height(10.dp))
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(50))
                                                    .background(UpdateAccentEmerald.copy(alpha = 0.15f))
                                                    .border(0.8.dp, UpdateAccentEmerald.copy(alpha = 0.30f), RoundedCornerShape(50))
                                                    .padding(horizontal = 15.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = "Melo Music $currentVersion",
                                                    color = if (isLight) Color(0xFF0A8A5D) else UpdateAccentEmerald,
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
                                    val buildShape = RoundedCornerShape(28.dp)
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(buildShape)
                                            .background(UpdateCardGlass)
                                            .border(0.8.dp, rimBrush, buildShape)
                                            .padding(22.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = "Build details",
                                            color = UpdateTextPure,
                                            fontSize = 15.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        UpdateInfoRow("Version", currentVersion)
                                        HorizontalDivider(color = MeloTheme.colors.divider)
                                        UpdateInfoRow("Build number", "Build $currentVersionCode")
                                        HorizontalDivider(color = MeloTheme.colors.divider)
                                        UpdateInfoRow("Release channel", "Official Stable")
                                        HorizontalDivider(color = MeloTheme.colors.divider)
                                        UpdateInfoRow("Package", "com.melomusic.app")
                                    }
                                }

                                item {
                                    val secShape = RoundedCornerShape(26.dp)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(secShape)
                                            .background(UpdateCardGlass)
                                            .border(0.8.dp, rimBrush, secShape)
                                            .padding(18.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(UpdateAccentGold.copy(alpha = 0.15f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Security,
                                                contentDescription = null,
                                                tint = UpdateAccentGold,
                                                modifier = Modifier.size(21.dp)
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

            // Bottom Pinned Action Bar (shows live Cancel Download button during active download!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(UpdateBgVoid)
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                if (isDownloading) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(UpdateCardGlass)
                                .border(0.8.dp, rimBrush, RoundedCornerShape(28.dp))
                                .padding(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Download,
                                contentDescription = null,
                                tint = heroTint,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (downloadProgress >= 0f) "Downloading ${(downloadProgress * 100).roundToInt()}%" else "Preparing…",
                                color = UpdateTextPure,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier
                                .height(54.dp)
                                .clip(RoundedCornerShape(28.dp))
                                .background(UpdateAccentRed.copy(alpha = 0.16f))
                                .border(0.8.dp, UpdateAccentRed.copy(alpha = 0.35f), RoundedCornerShape(28.dp))
                                .clickable(onClick = onCancelDownload)
                                .padding(horizontal = 22.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cancel",
                                tint = UpdateAccentRed,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Cancel",
                                color = UpdateAccentRed,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    val (buttonText, buttonColor, buttonIcon, enabled) = when {
                        isCheckingUpdate -> Quad("Checking for update…", UpdateCardElevated, Icons.Rounded.Refresh, false)
                        isReadyToInstall -> Quad("Install update", UpdateAccentEmerald, Icons.Rounded.InstallMobile, true)
                        updateVersion != null -> Quad("Download & install", heroTint, Icons.Rounded.SystemUpdateAlt, true)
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

                    val textColor = when {
                        !enabled -> UpdateTextMuted
                        MeloTheme.isSakura || MeloTheme.isSpidey -> Color.White
                        else -> Color(0xFF050608)
                    }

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
}

/**
 * ColorOS 17 fluid gradient progress bar with animated glossy shimmer sheen and glowing leading orb.
 */
@Composable
private fun ColorOsFluidProgressBar(
    progress: Float,
    isIndeterminate: Boolean,
    accentStart: Color,
    accentEnd: Color,
    shimmerPhase: Float,
    indeterminatePhase: Float
) {
    val trackColor = MeloTheme.colors.divider
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
    ) {
        val barH = 10.dp.toPx()
        val topY = (size.height - barH) * 0.5f
        val corner = CornerRadius(barH * 0.5f, barH * 0.5f)

        // Pill track
        drawRoundRect(
            color = trackColor,
            topLeft = Offset(0f, topY),
            size = Size(size.width, barH),
            cornerRadius = corner
        )

        if (isIndeterminate) {
            val segW = size.width * 0.34f
            val startX = (size.width * indeterminatePhase - segW * 0.5f).coerceIn(0f, size.width)
            val endX = (startX + segW).coerceIn(0f, size.width)
            val drawW = (endX - startX).coerceAtLeast(0f)
            if (drawW > 1f) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        listOf(Color.Transparent, accentStart, accentEnd, Color.Transparent),
                        startX = startX,
                        endX = endX
                    ),
                    topLeft = Offset(startX, topY),
                    size = Size(drawW, barH),
                    cornerRadius = corner
                )
            }
        } else {
            val fillW = (size.width * progress.coerceIn(0f, 1f)).coerceAtLeast(barH)
            if (progress > 0.005f) {
                // Luminous gradient fill
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(accentStart, accentEnd),
                        startX = 0f,
                        endX = size.width
                    ),
                    topLeft = Offset(0f, topY),
                    size = Size(fillW, barH),
                    cornerRadius = corner
                )

                // Animated traveling glossy sheen highlight inside the filled bar
                val sheenX = fillW * shimmerPhase
                val sheenW = 46.dp.toPx()
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.45f),
                            Color.Transparent
                        ),
                        startX = sheenX - sheenW * 0.5f,
                        endX = sheenX + sheenW * 0.5f
                    ),
                    topLeft = Offset(0f, topY),
                    size = Size(fillW, barH),
                    cornerRadius = corner
                )

                // Glowing leading tip orb
                val tipX = fillW - barH * 0.5f
                val tipY = size.height * 0.5f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(accentEnd.copy(alpha = 0.65f), Color.Transparent),
                        center = Offset(tipX, tipY),
                        radius = 12.dp.toPx()
                    ),
                    radius = 12.dp.toPx(),
                    center = Offset(tipX, tipY)
                )
                drawCircle(
                    color = Color.White,
                    radius = 3.2.dp.toPx(),
                    center = Offset(tipX, tipY)
                )
            }
        }
    }
}

@Composable
private fun UpdateMetaChip(label: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(MeloTheme.colors.glassSurface)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = label,
            color = UpdateTextMuted,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold
        )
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
