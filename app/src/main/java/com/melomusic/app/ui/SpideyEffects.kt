// File: app/src/main/java/com/melomusic/app/ui/SpideyEffects.kt
package com.melomusic.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private val SpideyRed = Color(0xFFE62429)
private val SpideyRedBright = Color(0xFFFF4D58)
private val SpideyBlue = Color(0xFF1D4ED8)
private val SpideyElectricBlue = Color(0xFF2E7CFF)
private val SpideyNavy = Color(0xFF0A142D)
private val SpideyYellow = Color(0xFFFFD84D)
private val WebSilk = Color(0xFFD8E4FF)

/**
 * Draws an intricate curved corner spiderweb anchored at [anchor].
 */
fun DrawScope.drawCornerSpiderWeb(
    anchor: Offset,
    maxRadius: Float,
    startAngleDeg: Float,
    endAngleDeg: Float,
    spokes: Int = 10,
    rings: Int = 7,
    color: Color = WebSilk,
    alpha: Float = 0.22f,
    strokePx: Float = 1.25.dp.toPx()
) {
    val startRad = startAngleDeg * (PI / 180.0)
    val endRad = endAngleDeg * (PI / 180.0)
    val angleStep = if (spokes > 1) (endRad - startRad) / (spokes - 1) else 0.0

    for (i in 0 until spokes) {
        val a = startRad + angleStep * i
        val endPt = Offset(
            x = anchor.x + (cos(a) * maxRadius).toFloat(),
            y = anchor.y + (sin(a) * maxRadius).toFloat()
        )
        drawLine(
            color = color.copy(alpha = alpha * (if (i == 0 || i == spokes - 1) 1.2f else 0.9f)),
            start = anchor,
            end = endPt,
            strokeWidth = strokePx * (if (i == 0 || i == spokes - 1) 1.15f else 0.85f),
            cap = StrokeCap.Round
        )
    }

    for (rIdx in 1..rings) {
        val frac = rIdx.toFloat() / rings.toFloat()
        val r = maxRadius * (frac * frac * 0.25f + frac * 0.75f)
        val ringFade = 1f - (frac * 0.35f)
        val path = Path()
        for (i in 0 until spokes - 1) {
            val a1 = startRad + angleStep * i
            val a2 = startRad + angleStep * (i + 1)
            val aMid = (a1 + a2) * 0.5
            val p1 = Offset(anchor.x + (cos(a1) * r).toFloat(), anchor.y + (sin(a1) * r).toFloat())
            val p2 = Offset(anchor.x + (cos(a2) * r).toFloat(), anchor.y + (sin(a2) * r).toFloat())
            val ctrlR = r * 0.80f
            val ctrl = Offset(
                anchor.x + (cos(aMid) * ctrlR).toFloat(),
                anchor.y + (sin(aMid) * ctrlR).toFloat()
            )
            if (i == 0) path.moveTo(p1.x, p1.y)
            path.quadraticTo(ctrl.x, ctrl.y, p2.x, p2.y)
        }
        drawPath(
            path = path,
            color = color.copy(alpha = alpha * ringFade),
            style = Stroke(width = strokePx * 0.78f, cap = StrokeCap.Round)
        )
    }
}

/**
 * Draws classic comic-book Ben-Day halftone dot cluster radiating from [origin].
 * Instantly evokes the iconic Spider-Verse print aesthetic!
 */
fun DrawScope.drawBenDayHalftone(
    origin: Offset,
    maxRadius: Float,
    color: Color,
    alpha: Float = 0.24f,
    spacing: Float = 16.dp.toPx(),
    maxDotRadius: Float = 4.2.dp.toPx()
) {
    val cols = (maxRadius / spacing).toInt() + 1
    for (gx in -cols..cols) {
        for (gy in -cols..cols) {
            val px = origin.x + gx * spacing + (if (gy % 2 == 0) 0f else spacing * 0.5f)
            val py = origin.y + gy * spacing
            if (px < -maxDotRadius || px > size.width + maxDotRadius ||
                py < -maxDotRadius || py > size.height + maxDotRadius
            ) continue
            val dist = hypot(px - origin.x, py - origin.y)
            if (dist < maxRadius) {
                val falloff = (1f - dist / maxRadius).coerceIn(0f, 1f)
                val r = maxDotRadius * (falloff * falloff * 0.55f + falloff * 0.45f)
                if (r > 0.7f) {
                    drawCircle(
                        color = color.copy(alpha = alpha * falloff),
                        radius = r,
                        center = Offset(px, py)
                    )
                }
            }
        }
    }
}

/**
 * Draws the iconic angular Spider-Man chest spider emblem centered at [center].
 */
fun DrawScope.drawSpiderEmblem(
    center: Offset,
    scale: Float,
    color: Color,
    alpha: Float = 0.25f,
    strokeWidth: Float = 2.6f
) {
    translate(left = center.x, top = center.y) {
        val s = scale
        // Sharp diamond abdomen + thorax
        val abdomen = Path().apply {
            moveTo(0f, -6f * s)
            lineTo(7f * s, 6f * s)
            lineTo(0f, 22f * s)
            lineTo(-7f * s, 6f * s)
            close()
        }
        val thorax = Path().apply {
            moveTo(0f, -18f * s)
            lineTo(5.5f * s, -9f * s)
            lineTo(0f, -4f * s)
            lineTo(-5.5f * s, -9f * s)
            close()
        }
        drawPath(abdomen, color = color.copy(alpha = alpha))
        drawPath(thorax, color = color.copy(alpha = alpha))

        val legStroke = Stroke(
            width = strokeWidth * (s.coerceIn(0.6f, 3.0f)),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        // 8 sharp comic angular legs radiating symmetrically
        for (side in listOf(-1f, 1f)) {
            val l1 = Path().apply {
                moveTo(side * 4f * s, -12f * s)
                lineTo(side * 16f * s, -22f * s)
                lineTo(side * 22f * s, -40f * s)
            }
            val l2 = Path().apply {
                moveTo(side * 5f * s, -8f * s)
                lineTo(side * 24f * s, -16f * s)
                lineTo(side * 34f * s, -32f * s)
            }
            val l3 = Path().apply {
                moveTo(side * 5.5f * s, -2f * s)
                lineTo(side * 26f * s, 4f * s)
                lineTo(side * 34f * s, 26f * s)
            }
            val l4 = Path().apply {
                moveTo(side * 5f * s, 4f * s)
                lineTo(side * 18f * s, 16f * s)
                lineTo(side * 22f * s, 38f * s)
            }
            drawPath(l1, color = color.copy(alpha = alpha), style = legStroke)
            drawPath(l2, color = color.copy(alpha = alpha), style = legStroke)
            drawPath(l3, color = color.copy(alpha = alpha), style = legStroke)
            drawPath(l4, color = color.copy(alpha = alpha), style = legStroke)
        }
    }
}

/**
 * Draws a moody NYC Manhattan skyscraper skyline silhouette along the bottom of [height].
 */
fun DrawScope.drawNycSkyline(
    baseY: Float,
    color: Color = Color(0xFF060914),
    windowAccentRed: Color = SpideyRedBright,
    windowAccentGold: Color = SpideyYellow,
    alpha: Float = 0.85f
) {
    val w = size.width
    data class Building(val xFrac: Float, val wFrac: Float, val hDp: Float, val spire: Boolean = false)
    val buildings = listOf(
        Building(0.00f, 0.08f, 54f),
        Building(0.07f, 0.09f, 88f),
        Building(0.15f, 0.07f, 64f),
        Building(0.21f, 0.10f, 118f, spire = true),
        Building(0.30f, 0.08f, 76f),
        Building(0.37f, 0.09f, 96f),
        Building(0.45f, 0.08f, 62f),
        Building(0.52f, 0.10f, 108f),
        Building(0.61f, 0.07f, 72f),
        Building(0.67f, 0.11f, 128f, spire = true),
        Building(0.77f, 0.08f, 82f),
        Building(0.84f, 0.09f, 68f),
        Building(0.92f, 0.09f, 94f)
    )
    buildings.forEachIndexed { idx, b ->
        val bx = b.xFrac * w
        val bw = b.wFrac * w
        val bh = b.hDp.dp.toPx()
        val topY = baseY - bh
        drawRect(
            color = color.copy(alpha = alpha),
            topLeft = Offset(bx, topY),
            size = Size(bw + 1f, bh)
        )
        if (b.spire) {
            val sx = bx + bw * 0.5f
            drawLine(
                color = color.copy(alpha = alpha),
                start = Offset(sx, topY),
                end = Offset(sx, topY - 26.dp.toPx()),
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            // Tiny blinking aviation red beacon at top of skyscraper spire
            drawCircle(
                color = windowAccentRed.copy(alpha = 0.72f * alpha),
                radius = 2.dp.toPx(),
                center = Offset(sx, topY - 27.dp.toPx())
            )
        }
        // Scattered warm illuminated skyscraper windows
        val winColor = if (idx % 3 == 0) SpideyElectricBlue else windowAccentGold
        for (row in 0..4) {
            for (col in 0..1) {
                if ((idx + row * 3 + col) % 3 == 0) {
                    val wx = bx + bw * (0.24f + col * 0.36f)
                    val wy = topY + 12.dp.toPx() + row * 12.dp.toPx()
                    if (wy < baseY - 12.dp.toPx()) {
                        drawRect(
                            color = winColor.copy(alpha = 0.30f * alpha),
                            topLeft = Offset(wx, wy),
                            size = Size(3.2.dp.toPx(), 4.5.dp.toPx())
                        )
                    }
                }
            }
        }
    }
}

/**
 * Draws Spider-Sense radiating electric zig-zag lightning lines around [center].
 */
private fun DrawScope.drawSpiderSenseArcs(
    center: Offset,
    radius: Float,
    alpha: Float,
    scale: Float
) {
    val angles = listOf(-155f, -135f, -45f, -25f, 150f, 175f, 5f, 30f)
    angles.forEachIndexed { idx, deg ->
        val rad = deg * (PI / 180.0)
        val perp = rad + PI * 0.5
        val r0 = radius * 0.85f
        val r1 = radius * 1.15f
        val r2 = radius * 1.38f
        val p0 = Offset(center.x + (cos(rad) * r0).toFloat(), center.y + (sin(rad) * r0).toFloat())
        val pMid = Offset(
            center.x + (cos(rad) * r1 + cos(perp) * 8f * scale * (if (idx % 2 == 0) 1f else -1f)).toFloat(),
            center.y + (sin(rad) * r1 + sin(perp) * 8f * scale * (if (idx % 2 == 0) 1f else -1f)).toFloat()
        )
        val p2 = Offset(center.x + (cos(rad) * r2).toFloat(), center.y + (sin(rad) * r2).toFloat())
        val bolt = Path().apply {
            moveTo(p0.x, p0.y)
            lineTo(pMid.x, pMid.y)
            lineTo(p2.x, p2.y)
        }
        drawPath(
            path = bolt,
            color = (if (idx % 2 == 0) SpideyYellow else SpideyRedBright).copy(alpha = alpha),
            style = Stroke(width = 3.2f * scale, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

/**
 * Draws a heroic, richly detailed hanging-upside-down Spider-Man with web-patterned mask,
 * glowing expressive angular white eyes, crimson/navy suit panels, and chest spider emblem.
 */
private fun DrawScope.drawHangingSpiderMan(
    center: Offset,
    scale: Float,
    eyeGlowBoost: Float = 0f
) {
    translate(left = center.x, top = center.y) {
        val s = scale

        // Dramatic dual red/blue Spider-Verse rim aura
        drawCircle(
            brush = Brush.radialGradient(
                0.0f to SpideyRed.copy(alpha = 0.62f),
                0.42f to SpideyElectricBlue.copy(alpha = 0.34f),
                1.0f to Color.Transparent,
                center = Offset.Zero,
                radius = 74f * s
            ),
            radius = 74f * s,
            center = Offset.Zero
        )

        // Hanging suit boots/legs pointing upward gripping the taut silk line
        val legLeft = Path().apply {
            moveTo(-11f * s, -22f * s)
            cubicTo(-26f * s, -42f * s, -15f * s, -66f * s, -3f * s, -78f * s)
            lineTo(4f * s, -74f * s)
            cubicTo(-4f * s, -56f * s, -10f * s, -39f * s, -2f * s, -22f * s)
            close()
        }
        val legRight = Path().apply {
            moveTo(11f * s, -22f * s)
            cubicTo(26f * s, -42f * s, 15f * s, -66f * s, 3f * s, -78f * s)
            lineTo(-4f * s, -74f * s)
            cubicTo(4f * s, -56f * s, 10f * s, -39f * s, 2f * s, -22f * s)
            close()
        }
        drawPath(legLeft, color = SpideyNavy)
        drawPath(legRight, color = SpideyNavy)
        // Crimson boot cuffs
        drawLine(SpideyRed, Offset(-16f * s, -58f * s), Offset(-3f * s, -74f * s), strokeWidth = 9f * s, cap = StrokeCap.Round)
        drawLine(SpideyRed, Offset(16f * s, -58f * s), Offset(3f * s, -74f * s), strokeWidth = 9f * s, cap = StrokeCap.Round)
        drawPath(legLeft, color = SpideyElectricBlue.copy(alpha = 0.55f), style = Stroke(width = 1.6f * s))
        drawPath(legRight, color = SpideyElectricBlue.copy(alpha = 0.55f), style = Stroke(width = 1.6f * s))

        // Upper torso (inverted heroic wedge)
        val torso = Path().apply {
            moveTo(-15f * s, -22f * s)
            lineTo(15f * s, -22f * s)
            lineTo(24f * s, 12f * s)
            lineTo(-24f * s, 12f * s)
            close()
        }
        drawPath(torso, color = SpideyNavy)

        // Crimson chest V-panel + comic outline
        val chestPanel = Path().apply {
            moveTo(-9f * s, -22f * s)
            lineTo(9f * s, -22f * s)
            lineTo(15f * s, 12f * s)
            lineTo(-15f * s, 12f * s)
            close()
        }
        drawPath(chestPanel, color = SpideyRed)
        drawPath(torso, color = Color(0xFF0A0A12), style = Stroke(width = 1.6f * s))

        // Iconic chest spider emblem (drawn upside-down on torso)
        drawSpiderEmblem(center = Offset(0f, -6f * s), scale = 0.34f * s, color = Color(0xFF0A0A12), alpha = 0.96f, strokeWidth = 2.0f)

        // Heroic crouched arms with gloves and red/blue shading
        val leftArm = Path().apply {
            moveTo(-21f * s, 6f * s)
            cubicTo(-39f * s, 13f * s, -44f * s, 29f * s, -30f * s, 40f * s)
        }
        val rightArm = Path().apply {
            moveTo(21f * s, 6f * s)
            cubicTo(39f * s, 13f * s, 44f * s, 29f * s, 30f * s, 40f * s)
        }
        drawPath(leftArm, color = Color(0xFF0A0A12), style = Stroke(width = 10.5f * s, cap = StrokeCap.Round))
        drawPath(rightArm, color = Color(0xFF0A0A12), style = Stroke(width = 10.5f * s, cap = StrokeCap.Round))
        drawPath(leftArm, color = SpideyRed, style = Stroke(width = 7.8f * s, cap = StrokeCap.Round))
        drawPath(rightArm, color = SpideyRed, style = Stroke(width = 7.8f * s, cap = StrokeCap.Round))

        // Iconic upside-down masked head with detailed webbing grid
        val head = Path().apply {
            moveTo(-16f * s, 10f * s)
            cubicTo(-21f * s, 28f * s, -13f * s, 50f * s, 0f, 52f * s)
            cubicTo(13f * s, 50f * s, 21f * s, 28f * s, 16f * s, 10f * s)
            close()
        }
        drawPath(head, color = SpideyRed)
        drawPath(head, color = Color(0xFF0A0A12), style = Stroke(width = 1.8f * s))

        // Crisp radial mask webbing
        drawLine(Color(0xFF1A070D).copy(alpha = 0.60f), Offset(0f, 10f * s), Offset(0f, 52f * s), 1.2f * s)
        drawLine(Color(0xFF1A070D).copy(alpha = 0.50f), Offset(-11f * s, 12f * s), Offset(0f, 34f * s), 1.0f * s)
        drawLine(Color(0xFF1A070D).copy(alpha = 0.50f), Offset(11f * s, 12f * s), Offset(0f, 34f * s), 1.0f * s)
        drawLine(Color(0xFF1A070D).copy(alpha = 0.45f), Offset(-18f * s, 24f * s), Offset(18f * s, 24f * s), 1.0f * s)
        drawLine(Color(0xFF1A070D).copy(alpha = 0.45f), Offset(-14f * s, 39f * s), Offset(14f * s, 39f * s), 1.0f * s)

        // Expressive iconic white angular eye lenses (flash brighter during Spider-Sense!)
        val leftEye = Path().apply {
            moveTo(-3.5f * s, 25f * s)
            cubicTo(-9f * s, 22f * s, -15f * s, 26f * s, -14.5f * s, 34f * s)
            cubicTo(-9.5f * s, 37.5f * s, -4.5f * s, 32f * s, -3.5f * s, 25f * s)
            close()
        }
        val rightEye = Path().apply {
            moveTo(3.5f * s, 25f * s)
            cubicTo(9f * s, 22f * s, 15f * s, 26f * s, 14.5f * s, 34f * s)
            cubicTo(9.5f * s, 37.5f * s, 4.5f * s, 32f * s, 3.5f * s, 25f * s)
            close()
        }
        if (eyeGlowBoost > 0.01f) {
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color.White.copy(alpha = 0.65f * eyeGlowBoost),
                    1.0f to Color.Transparent,
                    center = Offset(-9f * s, 30f * s),
                    radius = 18f * s
                ),
                radius = 18f * s,
                center = Offset(-9f * s, 30f * s)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to Color.White.copy(alpha = 0.65f * eyeGlowBoost),
                    1.0f to Color.Transparent,
                    center = Offset(9f * s, 30f * s),
                    radius = 18f * s
                ),
                radius = 18f * s,
                center = Offset(9f * s, 30f * s)
            )
        }
        drawPath(leftEye, color = Color(0xFF0A0A12), style = Stroke(width = 3.6f * s, join = StrokeJoin.Round))
        drawPath(rightEye, color = Color(0xFF0A0A12), style = Stroke(width = 3.6f * s, join = StrokeJoin.Round))
        drawPath(leftEye, color = Color.White)
        drawPath(rightEye, color = Color.White)
    }
}

/**
 * Rich Spider-Verse NYC night header replacing the Home Aurora in Spidey mode:
 * - Crimson & cobalt atmospheric skyline spotlights
 * - Ben-Day comic-book halftone dot shading in the corners
 * - Faint iconic Spider emblem watermark centered behind the header
 * - NYC Manhattan skyscraper skyline silhouette with glowing windows & beacons
 * - Corner silk web anchor + tiny swaying spider silhouette
 */
@Composable
fun SpideyAmbientHeader(
    isActive: Boolean = true,
    isPaused: Boolean = false,
    modifier: Modifier = Modifier
) {
    val elapsedMs = remember { mutableFloatStateOf(0f) }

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
                    0.0f to Color(0xFF340814),
                    0.24f to Color(0xFF190C2E),
                    0.56f to Color(0xFF0B142C),
                    0.85f to Color(0xFF070A16),
                    1.0f to SpideyMeloColors.voidBg
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val tSec = elapsedMs.floatValue / 1000f

            // Spider-Verse crimson & electric-cobalt rooftop spotlights
            val crimsonCenter = Offset(w * 0.18f + sin(tSec * 0.35f) * 20f, h * 0.16f)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to SpideyRed.copy(alpha = 0.48f),
                    0.52f to SpideyRed.copy(alpha = 0.15f),
                    1.0f to Color.Transparent,
                    center = crimsonCenter,
                    radius = w * 0.68f
                ),
                radius = w * 0.68f,
                center = crimsonCenter
            )
            val blueCenter = Offset(w * 0.86f + cos(tSec * 0.30f) * 18f, h * 0.22f)
            drawCircle(
                brush = Brush.radialGradient(
                    0.0f to SpideyElectricBlue.copy(alpha = 0.44f),
                    0.52f to SpideyBlue.copy(alpha = 0.16f),
                    1.0f to Color.Transparent,
                    center = blueCenter,
                    radius = w * 0.70f
                ),
                radius = w * 0.70f,
                center = blueCenter
            )

            // Signature comic-book Ben-Day halftone dots fading from top-left (red) & top-right (blue)
            drawBenDayHalftone(
                origin = Offset(w * 0.05f, h * 0.02f),
                maxRadius = w * 0.62f,
                color = SpideyRedBright,
                alpha = 0.18f,
                spacing = 15.dp.toPx(),
                maxDotRadius = 3.8.dp.toPx()
            )
            drawBenDayHalftone(
                origin = Offset(w * 0.98f, h * 0.06f),
                maxRadius = w * 0.58f,
                color = SpideyElectricBlue,
                alpha = 0.18f,
                spacing = 15.dp.toPx(),
                maxDotRadius = 3.8.dp.toPx()
            )

            // NYC Manhattan skyscraper skyline silhouette rising higher across the horizon
            drawNycSkyline(
                baseY = h * 0.48f,
                color = Color(0xFF050711),
                windowAccentRed = SpideyRedBright,
                windowAccentGold = SpideyYellow,
                alpha = 0.80f
            )

            // Smooth bottom melt into midnight obsidian
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.56f to Color.Transparent,
                    0.82f to SpideyMeloColors.voidBg.copy(alpha = 0.88f),
                    1.0f to SpideyMeloColors.voidBg
                )
            )

            // Single refined silk corner web anchor at top-right (no repetitive clutter)
            drawCornerSpiderWeb(
                anchor = Offset(w + 6f, -6f),
                maxRadius = w * 0.50f,
                startAngleDeg = 94f,
                endAngleDeg = 180f,
                spokes = 9,
                rings = 6,
                color = WebSilk,
                alpha = 0.18f,
                strokePx = 1.1.dp.toPx()
            )

            // Tiny swaying spider silhouette anchored from the top-right web
            val swayX = sin(tSec * 1.05f) * 7.dp.toPx()
            val spiderAnchor = Offset(w * 0.85f, 0f)
            val spiderPos = Offset(w * 0.85f + swayX, h * 0.25f + cos(tSec * 0.65f) * 5.dp.toPx())
            drawLine(
                color = WebSilk.copy(alpha = 0.36f),
                start = spiderAnchor,
                end = spiderPos,
                strokeWidth = 1.dp.toPx()
            )
            drawCircle(color = Color(0xFF090A12), radius = 4.2.dp.toPx(), center = spiderPos)
            drawCircle(color = SpideyRed, radius = 1.8.dp.toPx(), center = spiderPos)
            for (side in listOf(-1f, 1f)) {
                for (leg in -1..1) {
                    val ly = spiderPos.y + leg * 2.5.dp.toPx()
                    drawLine(
                        color = Color(0xFF090A12),
                        start = Offset(spiderPos.x + side * 3.dp.toPx(), ly),
                        end = Offset(spiderPos.x + side * 8.5.dp.toPx(), ly + leg * 2.5.dp.toPx()),
                        strokeWidth = 1.1.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}

/**
 * Cinematic 3-act Spider-Man web-drop transition (~2.45 seconds):
 *  - Act 1 (0.00..0.34): Silk web shoots down & Spider-Man drops into heroic center hover.
 *  - Act 2 (0.34..0.64): Dramatic hold! Eyes flash bright white, Spider-Sense bolts crackle,
 *    comic Ben-Day halftones + radial web burst erupt as the theme swaps seamlessly at 0.50.
 *  - Act 3 (0.64..1.00): He drops smoothly off the bottom edge while the veil clears!
 */
@Composable
fun SpideyTransitionOverlay(
    triggerNonce: Int,
    enteringSpidey: Boolean,
    onMidpointSwitch: () -> Unit,
    onComplete: () -> Unit
) {
    if (triggerNonce == 0) return

    val progress = remember(triggerNonce) { Animatable(0f) }

    LaunchedEffect(triggerNonce) {
        var switched = false
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 2450,
                easing = LinearEasing
            )
        ) {
            if (!switched && value >= 0.50f) {
                switched = true
                onMidpointSwitch()
            }
        }
        onComplete()
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val p = progress.value
        val w = size.width
        val h = size.height

        fun smoothStep(t: Float): Float {
            val c = t.coerceIn(0f, 1f)
            return c * c * (3f - 2f * c)
        }

        // Act-based vertical choreography with dramatic center pause!
        val startY = -165.dp.toPx()
        val hoverY = h * 0.44f
        val endY = h + 185.dp.toPx()

        val spideyY = when {
            p < 0.34f -> {
                val t = smoothStep(p / 0.34f)
                startY + (hoverY - startY) * t
            }
            p < 0.64f -> {
                // Gentle breathing hover during his heroic pose!
                hoverY + sin(((p - 0.34f) / 0.30f) * PI.toFloat() * 2f) * 8.dp.toPx()
            }
            else -> {
                val t = ((p - 0.64f) / 0.36f).coerceIn(0f, 1f)
                hoverY + (endY - hoverY) * (t * t)
            }
        }
        val spideyX = w * 0.5f + sin(p * PI.toFloat() * 2f) * 10.dp.toPx()
        val spideyScale = (density * 1.65f).coerceAtLeast(2.6f)

        // Smooth full-screen crimson-navy Spider-Verse backdrop veil peaking solidly during Act 2
        val veilAlpha = when {
            p < 0.28f -> smoothStep(p / 0.28f)
            p < 0.62f -> 1f
            else -> 1f - smoothStep((p - 0.62f) / 0.38f)
        }
        if (veilAlpha > 0.005f) {
            drawRect(
                brush = Brush.verticalGradient(
                    0.0f to (if (enteringSpidey) Color(0xFF2B0712) else Color(0xFF141624)).copy(alpha = 0.96f * veilAlpha),
                    0.5f to (if (enteringSpidey) Color(0xFF0A122B) else Color(0xFF0E0F18)).copy(alpha = 0.98f * veilAlpha),
                    1.0f to (if (enteringSpidey) Color(0xFF060811) else Color(0xFF07070A)).copy(alpha = 0.96f * veilAlpha)
                )
            )
            // Comic Ben-Day halftone corners fading in during the transition hold
            drawBenDayHalftone(
                origin = Offset(0f, 0f),
                maxRadius = w * 0.68f,
                color = if (enteringSpidey) SpideyRedBright else Color(0xFF9EAAD0),
                alpha = 0.28f * veilAlpha,
                spacing = 16.dp.toPx(),
                maxDotRadius = 4.5.dp.toPx()
            )
            drawBenDayHalftone(
                origin = Offset(w, h),
                maxRadius = w * 0.68f,
                color = if (enteringSpidey) SpideyElectricBlue else Color(0xFF9EAAD0),
                alpha = 0.28f * veilAlpha,
                spacing = 16.dp.toPx(),
                maxDotRadius = 4.5.dp.toPx()
            )
        }

        // Radial web burst + subtle giant Spider emblem behind Spider-Man during Act 2
        val poseIntensity = when {
            p < 0.28f -> 0f
            p < 0.42f -> smoothStep((p - 0.28f) / 0.14f)
            p < 0.62f -> 1f
            else -> 1f - smoothStep((p - 0.62f) / 0.28f)
        }
        if (poseIntensity > 0.01f) {
            val maxR = hypot(w, h) * 0.60f * (0.35f + 0.65f * ((p - 0.26f) / 0.40f).coerceIn(0f, 1f))
            drawCornerSpiderWeb(
                anchor = Offset(w * 0.5f, hoverY),
                maxRadius = maxR,
                startAngleDeg = 0f,
                endAngleDeg = 360f,
                spokes = 16,
                rings = 8,
                color = if (enteringSpidey) WebSilk else Color(0xFFE0E0F0),
                alpha = 0.46f * poseIntensity,
                strokePx = 1.6.dp.toPx()
            )
            // Dramatic Spider-Sense zig-zag sparks crackling around his head
            drawSpiderSenseArcs(
                center = Offset(spideyX, spideyY + 26f * spideyScale),
                radius = 38f * spideyScale,
                alpha = poseIntensity * 0.92f,
                scale = spideyScale * 0.72f
            )
        }

        // Taut glowing vertical silk line above Spider-Man
        drawLine(
            color = Color.White.copy(alpha = (1f - ((p - 0.78f) / 0.22f)).coerceIn(0f, 0.94f)),
            start = Offset(w * 0.5f, 0f),
            end = Offset(spideyX, spideyY - 68f * spideyScale),
            strokeWidth = 2.6.dp.toPx(),
            cap = StrokeCap.Round
        )

        drawHangingSpiderMan(
            center = Offset(spideyX, spideyY),
            scale = spideyScale,
            eyeGlowBoost = poseIntensity
        )
    }
}
