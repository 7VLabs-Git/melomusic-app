// File: app/src/main/java/com/melomusic/app/ui/AppearanceTutorialOverlay.kt
package com.melomusic.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

enum class AppearanceTutorialStep {
    NONE,
    TAP_ACCOUNT_ICON,
    CHOOSE_APPEARANCE
}

private val TutorialGold = Color(0xFFFFCD01)
private val TutorialAmber = Color(0xFFFF9F0A)
private val TutorialCardDark = Color(0xF514141C)
private val TutorialCardLight = Color(0xF8FFFFFF)

/**
 * Game-style interactive spotlight tutorial introducing the new Appearance feature
 * (Dark / Light / System mode). Renders a real punched-out spotlight hole over the
 * live target control, pulsing golden beacon rings, a bouncing arrow pointer, and
 * a sleek floating guide card.
 */
@Composable
fun AppearanceTutorialOverlay(
    step: AppearanceTutorialStep,
    accountIconBounds: Rect?,
    appearanceCardBounds: Rect?,
    onStep1TargetTapped: () -> Unit,
    onStep2ModeCycleTapped: (Offset) -> Unit,
    onFinish: () -> Unit,
    onSkip: () -> Unit
) {
    val visible = step != AppearanceTutorialStep.NONE
    val activeBounds = when (step) {
        AppearanceTutorialStep.TAP_ACCOUNT_ICON -> accountIconBounds
        AppearanceTutorialStep.CHOOSE_APPEARANCE -> appearanceCardBounds
        AppearanceTutorialStep.NONE -> null
    }

    AnimatedVisibility(
        visible = visible && activeBounds != null,
        enter = fadeIn(tween(280, easing = FastOutSlowInEasing)),
        exit = fadeOut(tween(220, easing = FastOutSlowInEasing))
    ) {
        val target = activeBounds ?: return@AnimatedVisibility
        val density = LocalDensity.current
        val isLight = MeloTheme.isLight

        val padPx = with(density) {
            if (step == AppearanceTutorialStep.TAP_ACCOUNT_ICON) 10.dp.toPx() else 8.dp.toPx()
        }
        val holeLeft = (target.left - padPx).coerceAtLeast(0f)
        val holeTop = (target.top - padPx).coerceAtLeast(0f)
        val holeWidth = target.width + padPx * 2f
        val holeHeight = target.height + padPx * 2f
        val holeRect = Rect(holeLeft, holeTop, holeLeft + holeWidth, holeTop + holeHeight)
        val cornerPx = with(density) {
            if (step == AppearanceTutorialStep.TAP_ACCOUNT_ICON) (holeWidth / 2f).toDp().toPx()
            else 20.dp.toPx()
        }

        // Pulsing game-beacon animation
        val infinite = rememberInfiniteTransition(label = "tutorial_beacon")
        val pulseExpand by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulse_expand"
        )
        val ringBreath by infinite.animateFloat(
            initialValue = 0.72f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(850, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ring_breath"
        )
        val arrowBounceDp by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 9f,
            animationSpec = infiniteRepeatable(
                animation = tween(680, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "arrow_bounce"
        )

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val screenW = with(density) { maxWidth.toPx() }
            val screenH = with(density) { maxHeight.toPx() }

            // Layer 1: Real cutout spotlight overlay + pulsing golden game rings
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .pointerInput(step, holeRect) {
                        detectTapGestures { tapOffset ->
                            if (holeRect.contains(tapOffset)) {
                                when (step) {
                                    AppearanceTutorialStep.TAP_ACCOUNT_ICON -> onStep1TargetTapped()
                                    AppearanceTutorialStep.CHOOSE_APPEARANCE -> onStep2ModeCycleTapped(tapOffset)
                                    AppearanceTutorialStep.NONE -> Unit
                                }
                            }
                            // Tapping outside the spotlight intentionally holds focus like a game tutorial
                        }
                    }
            ) {
                // Dimmed dramatic backdrop
                drawRect(color = Color.Black.copy(alpha = 0.74f))

                // Punched-out spotlight hole revealing the live glowing UI
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(holeRect.left, holeRect.top),
                    size = Size(holeRect.width, holeRect.height),
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    blendMode = BlendMode.Clear
                )

                // Expanding sonar ripple ring (game objective pulse)
                val rippleGrow = pulseExpand * 18.dp.toPx()
                val rippleAlpha = (1f - pulseExpand) * 0.65f
                drawRoundRect(
                    color = TutorialGold.copy(alpha = rippleAlpha),
                    topLeft = Offset(holeRect.left - rippleGrow, holeRect.top - rippleGrow),
                    size = Size(holeRect.width + rippleGrow * 2f, holeRect.height + rippleGrow * 2f),
                    cornerRadius = CornerRadius(cornerPx + rippleGrow, cornerPx + rippleGrow),
                    style = Stroke(width = 3.dp.toPx())
                )

                // Crisp glowing golden focus ring
                val glowPad = 3.dp.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(TutorialGold, TutorialAmber, TutorialGold),
                        start = Offset(holeRect.left, holeRect.top),
                        end = Offset(holeRect.right, holeRect.bottom)
                    ),
                    topLeft = Offset(holeRect.left - glowPad, holeRect.top - glowPad),
                    size = Size(holeRect.width + glowPad * 2f, holeRect.height + glowPad * 2f),
                    cornerRadius = CornerRadius(cornerPx + glowPad, cornerPx + glowPad),
                    alpha = ringBreath,
                    style = Stroke(width = 2.8.dp.toPx())
                )
            }

            // Compute smart floating tooltip card placement (always fully on-screen)
            val cardMarginPx = with(density) { 18.dp.toPx() }
            val arrowGapPx = with(density) { 46.dp.toPx() }
            val desiredTopPx = holeRect.bottom + arrowGapPx
            val maxCardTopPx = (screenH - with(density) { 260.dp.toPx() }).coerceAtLeast(cardMarginPx)
            val cardTopPx = desiredTopPx.coerceIn(cardMarginPx, maxCardTopPx)

            val arrowCenterX = holeRect.center.x.coerceIn(
                with(density) { 42.dp.toPx() },
                screenW - with(density) { 42.dp.toPx() }
            )
            val arrowSizePx = with(density) { 38.dp.toPx() }

            // Bouncing golden arrow pointer pointing straight up at the spotlight
            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = (arrowCenterX - arrowSizePx / 2f).roundToInt(),
                            y = (holeRect.bottom + with(density) { (4f + arrowBounceDp).dp.toPx() }).roundToInt()
                        )
                    }
                    .size(38.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = null,
                    tint = TutorialGold,
                    modifier = Modifier.size(38.dp)
                )
            }

            // Game-style floating guide card
            val cardShape = RoundedCornerShape(24.dp)
            val cardWidthModifier = if (step == AppearanceTutorialStep.CHOOSE_APPEARANCE) {
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 18.dp)
                    .offset { IntOffset(0, cardTopPx.roundToInt()) }
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
            } else {
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 18.dp, start = 18.dp)
                    .offset { IntOffset(0, cardTopPx.roundToInt()) }
                    .fillMaxWidth()
                    .widthIn(max = 320.dp)
            }

            val cardBg = if (isLight) TutorialCardLight else TutorialCardDark
            val titleColor = if (isLight) Color(0xFF0E0E14) else Color.White
            val bodyColor = if (isLight) Color(0xFF4F4F5E) else Color(0xFFC8C8D8)
            val dotInactive = if (isLight) Color(0x28000000) else Color(0x38FFFFFF)
            val stepNum = if (step == AppearanceTutorialStep.TAP_ACCOUNT_ICON) 1 else 2

            Column(
                modifier = cardWidthModifier
                    .shadow(
                        elevation = 24.dp,
                        shape = cardShape,
                        ambientColor = TutorialGold.copy(alpha = 0.32f),
                        spotColor = TutorialGold.copy(alpha = 0.42f)
                    )
                    .clip(cardShape)
                    .background(cardBg)
                    .border(
                        width = 1.2.dp,
                        brush = Brush.linearGradient(
                            listOf(
                                TutorialGold.copy(alpha = 0.80f),
                                TutorialAmber.copy(alpha = 0.30f),
                                TutorialGold.copy(alpha = 0.65f)
                            )
                        ),
                        shape = cardShape
                    )
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                // Header badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(TutorialGold.copy(alpha = 0.16f))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "NEW FEATURE",
                            color = if (isLight) Color(0xFF9C7200) else TutorialGold,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.1.sp
                        )
                    }

                    Text(
                        text = "$stepNum / 2",
                        color = bodyColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = if (step == AppearanceTutorialStep.TAP_ACCOUNT_ICON) {
                        "Light Mode is Here!"
                    } else {
                        "Pick Your Appearance"
                    },
                    color = titleColor,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = if (step == AppearanceTutorialStep.TAP_ACCOUNT_ICON) {
                        "Tap the glowing Account icon above to open the menu and explore the new Appearance setting."
                    } else {
                        "Tap Dark, Light, or System right inside the spotlight to preview it live — your glows and gradients stay vivid!"
                    },
                    color = bodyColor,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp
                )

                Spacer(Modifier.height(16.dp))

                // Progress dots + Skip / Action buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val w1 by animateDpAsState(
                            if (stepNum == 1) 18.dp else 6.dp,
                            spring(stiffness = Spring.StiffnessMediumLow),
                            label = "dot1"
                        )
                        val w2 by animateDpAsState(
                            if (stepNum == 2) 18.dp else 6.dp,
                            spring(stiffness = Spring.StiffnessMediumLow),
                            label = "dot2"
                        )
                        Box(
                            Modifier
                                .height(6.dp)
                                .width(w1)
                                .clip(CircleShape)
                                .background(if (stepNum == 1) TutorialGold else dotInactive)
                        )
                        Box(
                            Modifier
                                .height(6.dp)
                                .width(w2)
                                .clip(CircleShape)
                                .background(if (stepNum == 2) TutorialGold else dotInactive)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (step == AppearanceTutorialStep.TAP_ACCOUNT_ICON) {
                            TextButton(onClick = onSkip) {
                                Text(
                                    "Skip",
                                    color = bodyColor,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Button(
                                onClick = onStep1TargetTapped,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TutorialGold,
                                    contentColor = Color(0xFF0B0B10)
                                )
                            ) {
                                Text(
                                    "Open",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        } else {
                            Button(
                                onClick = onFinish,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = TutorialGold,
                                    contentColor = Color(0xFF0B0B10)
                                )
                            ) {
                                Text(
                                    "Got it!",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
