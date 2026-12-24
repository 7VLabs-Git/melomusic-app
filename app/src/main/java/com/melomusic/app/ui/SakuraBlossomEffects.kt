// File: app/src/main/java/com/melomusic/app/ui/SakuraBlossomEffects.kt
package com.melomusic.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class FallingPetal(
    val xSeed: Float,
    val yOffset: Float,
    val speed: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val size: Float,
    val spinSpeed: Float,
    val spinOffset: Float,
    val color: Color,
    val alpha: Float
)

private data class WavePetal(
    val angle: Float,
    val radiusFactor: Float,
    val size: Float,
    val spinOffset: Float,
    val spinDelta: Float,
    val color: Color
)

private val SakuraPetalPalette = listOf(
    Color(0xFFFFB7D0),
    Color(0xFFFFC9DC),
    Color(0xFFFFDCE8),
    Color(0xFFF699B8),
    Color(0xFFFFEEF4)
)

/**
 * Draws a soft, notched 5-style single cherry blossom petal centered at (0, 0).
 */
private fun DrawScope.drawSakuraPetal(
    size: Float,
    color: Color,
    alpha: Float
) {
    val w = size * 0.56f
    val h = size
    val path = Path().apply {
        moveTo(0f, h * 0.5f)
        cubicTo(-w * 1.15f, h * 0.15f, -w * 0.95f, -h * 0.45f, -w * 0.22f, -h * 0.48f)
        // Delicate cherry-blossom notch at the tip
        lineTo(0f, -h * 0.30f)
        lineTo(w * 0.22f, -h * 0.48f)
        cubicTo(w * 0.95f, -h * 0.45f, w * 1.15f, h * 0.15f, 0f, h * 0.5f)
        close()
    }
    drawPath(path = path, color = color.copy(alpha = alpha))
}

/**
 * Draws a delicate full 5-petal cherry blossom flower centered at (0, 0).
 */
private fun DrawScope.drawSakuraFlower(
    radius: Float,
    petalColor: Color,
    centerColor: Color,
    alpha: Float
) {
    for (i in 0 until 5) {
        rotate(degrees = i * 72f, pivot = Offset.Zero) {
            translate(top = -radius * 0.52f) {
                drawSakuraPetal(size = radius * 0.85f, color = petalColor, alpha = alpha)
            }
        }
    }
    drawCircle(
        color = centerColor.copy(alpha = alpha),
        radius = radius * 0.18f,
        center = Offset.Zero
    )
}

/**
 * Pastel cherry-blossom sky header that replaces the Aurora on Home when Sakura mode is active.
 * Includes a delicate corner blossom branch and softly drifting sakura petals.
 */
@Composable
fun SakuraAmbientHeader(
    isActive: Boolean = true,
    isPaused: Boolean = false,
    modifier: Modifier = Modifier
) {
    val elapsedMs = remember { mutableFloatStateOf(0f) }
    val petals = remember {
        val rng = Random(719)
        List(26) {
            FallingPetal(
                xSeed = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.018f + rng.nextFloat() * 0.022f,
                swayAmp = 18f + rng.nextFloat() * 26f,
                swayFreq = 0.7f + rng.nextFloat() * 1.0f,
                size = 11f + rng.nextFloat() * 11f,
                spinSpeed = (if (rng.nextBoolean()) 1f else -1f) * (24f + rng.nextFloat() * 38f),
                spinOffset = rng.nextFloat() * 360f,
                color = SakuraPetalPalette[it % SakuraPetalPalette.size],
                alpha = 0.55f + rng.nextFloat() * 0.35f
            )
        }
    }

    LaunchedEffect(isActive, isPaused) {
        if (!isActive || isPaused) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nowNanos ->
                if (lastNanos != 0L) {
                    val deltaMs = ((nowNanos - lastNanos) / 1_000_000f).coerceIn(0f, 50f)
                    elapsedMs.floatValue += deltaMs
                }
                lastNanos = nowNanos
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(500.dp)
            .background(
                Brush.verticalGradient(
                    0.0f to Color(0xFFFFBBD4),
                    0.26f to Color(0xFFFFD5E5),
                    0.56f to Color(0xFFFFE7F0),
                    0.82f to Color(0xFFFFF0F5),
                    1.0f to SakuraMeloColors.voidBg
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val tSec = elapsedMs.floatValue / 1000f

            // Soft pastel atmospheric blooms
            val bloom1 = Offset(w * 0.18f + sin(tSec * 0.35f) * 28f, h * 0.16f)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFFFF8AB5).copy(alpha = 0.42f),
                    0.55f to Color(0xFFFFC1D8).copy(alpha = 0.18f),
                    1.0f to Color.Transparent,
                    center = bloom1,
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = bloom1
            )
            val bloom2 = Offset(w * 0.85f + cos(tSec * 0.30f) * 24f, h * 0.22f)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color(0xFFFFCFE2).copy(alpha = 0.55f),
                    0.55f to Color(0xFFF3C6F1).copy(alpha = 0.22f),
                    1.0f to Color.Transparent,
                    center = bloom2,
                    radius = w * 0.66f
                ),
                radius = w * 0.66f,
                center = bloom2
            )

            // Delicate stylized sakura branch in top-right corner
            val branchPath = Path().apply {
                moveTo(w * 1.04f, h * 0.04f)
                cubicTo(w * 0.84f, h * 0.10f, w * 0.72f, h * 0.07f, w * 0.55f, h * 0.15f)
            }
            drawPath(
                path = branchPath,
                color = Color(0xFF8C5368).copy(alpha = 0.34f),
                style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
            )
            val twigPath = Path().apply {
                moveTo(w * 0.80f, h * 0.085f)
                cubicTo(w * 0.74f, h * 0.16f, w * 0.69f, h * 0.18f, w * 0.64f, h * 0.22f)
            }
            drawPath(
                path = twigPath,
                color = Color(0xFF8C5368).copy(alpha = 0.28f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Clustered cherry blossom flowers along the branch
            val flowers = listOf(
                Triple(Offset(w * 0.90f, h * 0.065f), 22.dp.toPx(), 0.78f),
                Triple(Offset(w * 0.77f, h * 0.085f), 19.dp.toPx(), 0.74f),
                Triple(Offset(w * 0.66f, h * 0.112f), 16.dp.toPx(), 0.68f),
                Triple(Offset(w * 0.57f, h * 0.148f), 14.dp.toPx(), 0.62f),
                Triple(Offset(w * 0.72f, h * 0.168f), 15.dp.toPx(), 0.66f),
                Triple(Offset(w * 0.64f, h * 0.215f), 12.dp.toPx(), 0.58f)
            )
            flowers.forEachIndexed { idx, (pos, r, a) ->
                val gentleSway = sin(tSec * 0.8f + idx * 0.9f) * 3f
                translate(left = pos.x + gentleSway, top = pos.y) {
                    drawSakuraFlower(
                        radius = r,
                        petalColor = if (idx % 2 == 0) Color(0xFFFFD1E2) else Color(0xFFFFE5EF),
                        centerColor = Color(0xFFE05288),
                        alpha = a
                    )
                }
            }

            // Softly drifting sakura petals
            petals.forEach { p ->
                val cycleY = ((p.yOffset + tSec * p.speed) % 1.08f) - 0.04f
                val swayX = sin(tSec * p.swayFreq + p.xSeed * 6.28f) * p.swayAmp
                val px = p.xSeed * w + swayX
                val py = cycleY * h
                // Fade gracefully near bottom edge so petals melt into the page
                val edgeFade = when {
                    cycleY < 0.05f -> (cycleY + 0.04f) / 0.09f
                    cycleY > 0.76f -> (1.04f - cycleY) / 0.28f
                    else -> 1f
                }.coerceIn(0f, 1f)
                val rot = p.spinOffset + tSec * p.spinSpeed
                translate(left = px, top = py) {
                    rotate(degrees = rot, pivot = Offset.Zero) {
                        drawSakuraPetal(
                            size = p.size * density,
                            color = p.color,
                            alpha = p.alpha * edgeFade
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-screen expanding Cherry Blossom wave overlay triggered when tapping the Melo logo on Home.
 * Calls [onMidpointSwitch] once when the wave covers the screen so the theme transforms seamlessly
 * underneath the crest of drifting petals.
 */
@Composable
fun SakuraWaveTransitionOverlay(
    triggerNonce: Int,
    origin: Offset,
    enteringSakura: Boolean,
    onMidpointSwitch: () -> Unit,
    onComplete: () -> Unit
) {
    if (triggerNonce == 0) return

    val progress = remember(triggerNonce) { Animatable(0f) }
    val wavePetals = remember(triggerNonce) {
        val rng = Random(triggerNonce * 31 + 17)
        List(52) {
            WavePetal(
                angle = (it.toFloat() / 52f) * 2f * PI.toFloat() + (rng.nextFloat() - 0.5f) * 0.32f,
                radiusFactor = 0.55f + rng.nextFloat() * 0.62f,
                size = 12f + rng.nextFloat() * 15f,
                spinOffset = rng.nextFloat() * 360f,
                spinDelta = (if (rng.nextBoolean()) 1f else -1f) * (140f + rng.nextFloat() * 200f),
                color = SakuraPetalPalette[it % SakuraPetalPalette.size]
            )
        }
    }

    LaunchedEffect(triggerNonce) {
        var switched = false
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 2250,
                easing = androidx.compose.animation.core.LinearEasing
            )
        ) {
            if (!switched && value >= 0.48f) {
                switched = true
                onMidpointSwitch()
            }
        }
        onComplete()
    }

    // Pure GPU draw-phase animation — zero recompositions per frame!
    Canvas(modifier = Modifier.fillMaxSize()) {
        val p = progress.value
        val w = size.width
        val h = size.height
        val safeOrigin = if (origin == Offset.Zero) Offset(w * 0.14f, h * 0.08f) else origin
        val maxDist = maxOf(
            hypot(safeOrigin.x, safeOrigin.y),
            hypot(w - safeOrigin.x, safeOrigin.y),
            hypot(safeOrigin.x, h - safeOrigin.y),
            hypot(w - safeOrigin.x, h - safeOrigin.y)
        ) * 1.28f

        fun smoothStep(t: Float): Float {
            val c = t.coerceIn(0f, 1f)
            return c * c * (3f - 2f * c)
        }

        // 3-act velvety blush veil peaking seamlessly during the center bloom hold (0.36..0.58)
        val veilAlpha = when {
            p < 0.36f -> smoothStep(p / 0.36f)
            p < 0.58f -> 1f
            else -> 1f - smoothStep((p - 0.58f) / 0.42f)
        }

        val expandRadius = maxDist * smoothStep((p / 0.46f).coerceIn(0f, 1f))
        val coreColor = if (enteringSakura) Color(0xFFFFE2ED) else Color(0xFFECECF8)
        val midColor = if (enteringSakura) Color(0xFFFFBBD6) else Color(0xFFD9D8F2)
        val outerColor = if (enteringSakura) Color(0xFFFF82B2) else Color(0xFFA8A2E8)

        // Full-screen smooth pastel veil expanding from the tapped Melo logo
        if (veilAlpha > 0.004f && expandRadius > 2f) {
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to coreColor.copy(alpha = 0.98f * veilAlpha),
                    0.62f to midColor.copy(alpha = 0.96f * veilAlpha),
                    0.92f to outerColor.copy(alpha = 0.72f * veilAlpha),
                    1.0f to Color.Transparent,
                    center = safeOrigin,
                    radius = expandRadius
                ),
                radius = expandRadius,
                center = safeOrigin
            )
        }

        // Soft glowing petal bloom flower unfolding gracefully at screen center during Act 2
        val bloomProgress = when {
            p < 0.22f -> 0f
            p < 0.56f -> smoothStep((p - 0.22f) / 0.34f)
            else -> 1f + (p - 0.56f) * 0.45f
        }
        val bloomAlpha = when {
            p < 0.22f -> 0f
            p < 0.46f -> smoothStep((p - 0.22f) / 0.24f) * 0.72f
            else -> (1f - smoothStep((p - 0.46f) / 0.44f)) * 0.72f
        }
        if (bloomAlpha > 0.01f) {
            val flowerRadius = minOf(w, h) * 0.30f * bloomProgress
            val rotDeg = (p - 0.22f) * 58f
            translate(left = w * 0.5f, top = h * 0.47f) {
                rotate(degrees = rotDeg, pivot = Offset.Zero) {
                    drawSakuraFlower(
                        radius = flowerRadius,
                        petalColor = if (enteringSakura) Color(0xFFFFD1E4) else Color(0xFFEAE8FA),
                        centerColor = if (enteringSakura) Color(0xFFE8528A) else Color(0xFF9C93E8),
                        alpha = bloomAlpha
                    )
                }
            }
        }

        // Delicate dual wave rings trailing softly outward
        if (p < 0.76f && expandRadius > 4f) {
            val ringFade = (1f - smoothStep(p / 0.76f)) * 0.55f
            drawCircle(
                color = outerColor.copy(alpha = ringFade),
                radius = expandRadius * 0.90f,
                center = safeOrigin,
                style = Stroke(width = 3.2.dp.toPx())
            )
            drawCircle(
                color = Color.White.copy(alpha = ringFade * 0.65f),
                radius = expandRadius * 0.78f,
                center = safeOrigin,
                style = Stroke(width = 1.6.dp.toPx())
            )
        }

        // 52 silky drifting sakura petals swirling outward along the breeze
        val petalTravel = maxDist * smoothStep(p)
        val petalFade = when {
            p < 0.14f -> smoothStep(p / 0.14f)
            p < 0.62f -> 1f
            else -> 1f - smoothStep((p - 0.62f) / 0.38f)
        }
        if (petalFade > 0.01f) {
            wavePetals.forEach { wp ->
                val swirlAngle = wp.angle + (p * 0.45f)
                val pr = petalTravel * wp.radiusFactor
                val px = safeOrigin.x + cos(swirlAngle) * pr
                val py = safeOrigin.y + sin(swirlAngle) * pr + sin(p * PI.toFloat() * 2f + wp.angle) * 14f
                val rot = wp.spinOffset + wp.spinDelta * p
                translate(left = px, top = py) {
                    rotate(degrees = rot, pivot = Offset.Zero) {
                        drawSakuraPetal(
                            size = wp.size * density,
                            color = if (enteringSakura) wp.color else Color(0xFFF3E5F5),
                            alpha = 0.88f * petalFade
                        )
                    }
                }
            }
        }
    }
}
