package com.relicgrid.game.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.relicgrid.game.ui.theme.CityVisualTheme
import com.relicgrid.game.ui.theme.GemBlockStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Domed brass rivet with specular cap highlight.
 */
fun DrawScope.drawBrassRivet(center: Offset, radius: Float, theme: CityVisualTheme) {
    drawCircle(color = Color.Black.copy(alpha = 0.38f), radius = radius, center = center + Offset(0.6f, radius * 0.35f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.brassLight, theme.brassMid, theme.brassDark),
            center = center - Offset(radius * 0.35f, radius * 0.35f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.85f),
        radius = radius * 0.32f,
        center = center - Offset(radius * 0.34f, radius * 0.34f),
        blendMode = BlendMode.Plus
    )
}

/**
 * Brass corner rosette with a cabochon jewel and four-petal filigree.
 */
fun DrawScope.drawCornerRosette(center: Offset, radius: Float, theme: CityVisualTheme, jewel: GemBlockStyle) {
    // Four petals
    for (k in 0 until 4) {
        val angle = k * PI / 2.0 + PI / 4.0
        val tip = center + Offset((cos(angle) * radius * 1.25f).toFloat(), (sin(angle) * radius * 1.25f).toFloat())
        val petal = Path().apply {
            moveTo(center.x, center.y)
            val side = PI / 7.0
            lineTo(
                center.x + (cos(angle - side) * radius * 0.75f).toFloat(),
                center.y + (sin(angle - side) * radius * 0.75f).toFloat()
            )
            lineTo(tip.x, tip.y)
            lineTo(
                center.x + (cos(angle + side) * radius * 0.75f).toFloat(),
                center.y + (sin(angle + side) * radius * 0.75f).toFloat()
            )
            close()
        }
        drawPath(petal, brush = Brush.linearGradient(listOf(theme.brassLight, theme.brassDark), start = center, end = tip))
    }
    // Brass bezel ring
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.brassLight, theme.brassMid, theme.brassDark),
            center = center - Offset(radius * 0.3f, radius * 0.3f),
            radius = radius * 1.3f
        ),
        radius = radius,
        center = center
    )
    // Cabochon jewel
    val jr = radius * 0.62f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(jewel.lightFacet, jewel.midFace, jewel.darkFacet),
            center = center - Offset(jr * 0.35f, jr * 0.35f),
            radius = jr * 1.3f
        ),
        radius = jr,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.9f),
        radius = jr * 0.30f,
        center = center - Offset(jr * 0.38f, jr * 0.38f),
        blendMode = BlendMode.Plus
    )
}

/**
 * Ornate carved frame decoration drawn inside a [band]-wide border around the content:
 * wood grain, engraved double groove, brass rivets, jeweled corner rosettes and a
 * travelling specular glint. Never draws inside the inner content rect.
 */
fun DrawScope.drawOrnateFrameDecor(
    band: Float,
    theme: CityVisualTheme,
    glintPhase: Float
) {
    val w = size.width
    val h = size.height

    // Subtle wood/metal grain streaks inside the band
    val grain = theme.brassLight.copy(alpha = 0.07f)
    for (k in 1..3) {
        val o = band * k / 4f
        drawLine(grain, Offset(band, o), Offset(w - band, o), strokeWidth = 0.8f)
        drawLine(grain, Offset(band, h - o), Offset(w - band, h - o), strokeWidth = 0.8f)
        drawLine(grain, Offset(o, band), Offset(o, h - band), strokeWidth = 0.8f)
        drawLine(grain, Offset(w - o, band), Offset(w - o, h - band), strokeWidth = 0.8f)
    }

    // Engraved double groove around inner board edge (dark cut + bright lip)
    val inset = band - 2.2f
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(inset, inset),
        size = Size(w - inset * 2f, h - inset * 2f),
        cornerRadius = CornerRadius(8f, 8f),
        style = Stroke(width = 2.2f)
    )
    drawRoundRect(
        color = theme.brassLight.copy(alpha = 0.55f),
        topLeft = Offset(inset - 1.6f, inset - 1.6f),
        size = Size(w - (inset - 1.6f) * 2f, h - (inset - 1.6f) * 2f),
        cornerRadius = CornerRadius(9f, 9f),
        style = Stroke(width = 1.1f)
    )
    // Outer bright bevel lip
    drawRoundRect(
        color = Color.White.copy(alpha = 0.22f),
        topLeft = Offset(1.2f, 1.2f),
        size = Size(w - 2.4f, h - 2.4f),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 1.2f)
    )

    // Brass rivets along each side
    val rivetR = band * 0.17f
    val mid = band * 0.5f
    val count = 5
    for (k in 1..count) {
        val fx = band + (w - band * 2f) * k / (count + 1f)
        val fy = band + (h - band * 2f) * k / (count + 1f)
        drawBrassRivet(Offset(fx, mid), rivetR, theme)
        drawBrassRivet(Offset(fx, h - mid), rivetR, theme)
        drawBrassRivet(Offset(mid, fy), rivetR, theme)
        drawBrassRivet(Offset(w - mid, fy), rivetR, theme)
    }

    // Jeweled corner rosettes (alternating crimson / sapphire)
    val rr = band * 0.50f
    drawCornerRosette(Offset(mid, mid), rr, theme, theme.crimson)
    drawCornerRosette(Offset(w - mid, mid), rr, theme, theme.sapphire)
    drawCornerRosette(Offset(mid, h - mid), rr, theme, theme.sapphire)
    drawCornerRosette(Offset(w - mid, h - mid), rr, theme, theme.crimson)

    // Travelling specular glint around the frame perimeter
    val perimeter = 2f * (w + h)
    val d = (glintPhase % 1f) * perimeter
    val glintPos = when {
        d < w -> Offset(d, mid)
        d < w + h -> Offset(w - mid, d - w)
        d < 2f * w + h -> Offset(w - (d - w - h), h - mid)
        else -> Offset(mid, h - (d - 2f * w - h))
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.75f), theme.previewGlow.copy(alpha = 0.25f), Color.Transparent),
            center = glintPos,
            radius = band * 2.2f
        ),
        radius = band * 2.2f,
        center = glintPos,
        blendMode = BlendMode.Plus
    )
}

/**
 * Curled brass filigree scroll for plaque corners. [flipX]/[flipY] mirror the flourish.
 */
fun DrawScope.drawFiligreeCorner(
    origin: Offset,
    span: Float,
    theme: CityVisualTheme,
    flipX: Boolean,
    flipY: Boolean
) {
    val sx = if (flipX) -1f else 1f
    val sy = if (flipY) -1f else 1f
    fun p(x: Float, y: Float) = Offset(origin.x + x * span * sx, origin.y + y * span * sy)

    val scroll = Path().apply {
        val a = p(0.08f, 0.62f)
        moveTo(a.x, a.y)
        val c1 = p(0.06f, 0.18f); val c2 = p(0.20f, 0.06f); val e1 = p(0.62f, 0.08f)
        cubicTo(c1.x, c1.y, c2.x, c2.y, e1.x, e1.y)
        val c3 = p(0.80f, 0.09f); val c4 = p(0.86f, 0.24f); val e2 = p(0.70f, 0.28f)
        cubicTo(c3.x, c3.y, c4.x, c4.y, e2.x, e2.y)
    }
    drawPath(scroll, color = Color.Black.copy(alpha = 0.35f), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
    drawPath(scroll, color = theme.brassLight.copy(alpha = 0.92f), style = Stroke(width = 1.8f, cap = StrokeCap.Round))

    val inner = Path().apply {
        val a = p(0.20f, 0.50f)
        moveTo(a.x, a.y)
        val c1 = p(0.18f, 0.26f); val c2 = p(0.30f, 0.20f); val e = p(0.44f, 0.22f)
        cubicTo(c1.x, c1.y, c2.x, c2.y, e.x, e.y)
    }
    drawPath(inner, color = theme.brassMid.copy(alpha = 0.85f), style = Stroke(width = 1.3f, cap = StrokeCap.Round))

    val stud = p(0.10f, 0.10f)
    drawBrassRivet(stud, span * 0.07f, theme)
}

/**
 * Animated volumetric god rays, drifting warm bokeh orbs and a soft vignette.
 * Purely additive (BlendMode.Plus) light layer – never blocks touches.
 */
@Composable
fun AtmosphericLightRays(
    modifier: Modifier = Modifier,
    theme: CityVisualTheme,
    intensity: Float = 1f
) {
    val transition = rememberInfiniteTransition(label = "atmosphere")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "atmospherePhase"
    )

    Canvas(modifier = modifier) {
        val twoPi = 2.0 * PI
        val origin = Offset(size.width * 0.22f, -size.height * 0.10f)
        val length = size.height * 1.3f

        for (i in 0 until 6) {
            val sway = sin(phase * twoPi + i * 1.3).toFloat() * 0.04f
            val angle = 0.95f + i * 0.14f + sway
            val dir = Offset(cos(angle.toDouble()).toFloat(), sin(angle.toDouble()).toFloat())
            val perp = Offset(-dir.y, dir.x)
            val halfWidth = size.width * (0.035f + (i % 3) * 0.022f)
            val end = origin + dir * length
            val ray = Path().apply {
                moveTo(origin.x, origin.y)
                lineTo(end.x + perp.x * halfWidth, end.y + perp.y * halfWidth)
                lineTo(end.x - perp.x * halfWidth, end.y - perp.y * halfWidth)
                close()
            }
            val pulse = 0.55f + 0.45f * sin(phase * twoPi * 2.0 + i * 0.9).toFloat()
            drawPath(
                path = ray,
                brush = Brush.linearGradient(
                    colors = listOf(
                        theme.previewCore.copy(alpha = 0.13f * pulse * intensity),
                        theme.previewGlow.copy(alpha = 0.05f * pulse * intensity),
                        Color.Transparent
                    ),
                    start = origin,
                    end = end
                ),
                blendMode = BlendMode.Plus
            )
        }

        for (i in 0 until 10) {
            val seedX = ((i * 61 + 13) % 100) / 100f
            val seedY = ((i * 37 + 29) % 100) / 100f
            val drift = sin(phase * twoPi + i * 0.7).toFloat()
            val center = Offset(
                size.width * seedX + drift * size.width * 0.03f,
                size.height * ((seedY - phase * 0.25f + 1f) % 1f)
            )
            val r = size.minDimension * (0.025f + (i % 4) * 0.012f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        theme.previewGlow.copy(alpha = 0.16f * intensity),
                        theme.previewCore.copy(alpha = 0.05f * intensity),
                        Color.Transparent
                    ),
                    center = center,
                    radius = r
                ),
                radius = r,
                center = center,
                blendMode = BlendMode.Plus
            )
        }

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.22f)),
                center = Offset(size.width / 2f, size.height * 0.45f),
                radius = size.maxDimension * 0.78f
            )
        )
    }
}
