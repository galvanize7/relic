package com.relicgrid.game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.relicgrid.game.ui.theme.BoardFrameStyle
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
        val petal = DrawScratchPaths.use(0) {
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
    val mid = band * 0.5f

    // Engraved double groove around inner board edge (dark cut + bright lip)
    val inset = band - 2.2f
    val innerCorner = (band * 0.55f).coerceAtLeast(4f)
    drawRoundRect(
        color = Color.Black.copy(alpha = 0.45f),
        topLeft = Offset(inset, inset),
        size = Size(w - inset * 2f, h - inset * 2f),
        cornerRadius = CornerRadius(innerCorner, innerCorner),
        style = Stroke(width = 2.2f)
    )
    drawRoundRect(
        color = theme.brassLight.copy(alpha = 0.58f),
        topLeft = Offset(inset - 1.6f, inset - 1.6f),
        size = Size(w - (inset - 1.6f) * 2f, h - (inset - 1.6f) * 2f),
        cornerRadius = CornerRadius(innerCorner + 1f, innerCorner + 1f),
        style = Stroke(width = 1.15f)
    )
    // Outer bright bevel lip
    drawRoundRect(
        color = Color.White.copy(alpha = 0.25f),
        topLeft = Offset(1.2f, 1.2f),
        size = Size(w - 2.4f, h - 2.4f),
        cornerRadius = CornerRadius(innerCorner + 2f, innerCorner + 2f),
        style = Stroke(width = 1.2f)
    )

    when (theme.frameStyle) {
        BoardFrameStyle.VICTORIAN_MAHOGANY -> {
            val grain = theme.brassLight.copy(alpha = 0.08f)
            for (k in 1..3) {
                val o = band * k / 4f
                drawLine(grain, Offset(band, o), Offset(w - band, o), strokeWidth = 0.8f)
                drawLine(grain, Offset(band, h - o), Offset(w - band, h - o), strokeWidth = 0.8f)
                drawLine(grain, Offset(o, band), Offset(o, h - band), strokeWidth = 0.8f)
                drawLine(grain, Offset(w - o, band), Offset(w - o, h - band), strokeWidth = 0.8f)
            }
            val rivetR = band * 0.17f
            val count = 5
            for (k in 1..count) {
                val fx = band + (w - band * 2f) * k / (count + 1f)
                val fy = band + (h - band * 2f) * k / (count + 1f)
                drawBrassRivet(Offset(fx, mid), rivetR, theme)
                drawBrassRivet(Offset(fx, h - mid), rivetR, theme)
                drawBrassRivet(Offset(mid, fy), rivetR, theme)
                drawBrassRivet(Offset(w - mid, fy), rivetR, theme)
            }
            val rr = band * 0.50f
            drawCornerRosette(Offset(mid, mid), rr, theme, theme.crimson)
            drawCornerRosette(Offset(w - mid, mid), rr, theme, theme.sapphire)
            drawCornerRosette(Offset(mid, h - mid), rr, theme, theme.sapphire)
            drawCornerRosette(Offset(w - mid, h - mid), rr, theme, theme.crimson)
        }

        BoardFrameStyle.PARISIENNE_IRON -> {
            val lace = theme.brassLight.copy(alpha = 0.42f)
            val step = band * 1.15f
            var x = band
            while (x + step <= w - band + 1f) {
                val cx = x + step * 0.5f
                drawDiamondTrim(Offset(cx, mid), band * 0.27f, lace)
                drawDiamondTrim(Offset(cx, h - mid), band * 0.27f, lace)
                x += step
            }
            var y = band
            while (y + step <= h - band + 1f) {
                val cy = y + step * 0.5f
                drawDiamondTrim(Offset(mid, cy), band * 0.27f, lace)
                drawDiamondTrim(Offset(w - mid, cy), band * 0.27f, lace)
                y += step
            }
            drawFiligreeCorner(Offset(2f, 2f), band * 1.45f, theme, flipX = false, flipY = false)
            drawFiligreeCorner(Offset(w - 2f, 2f), band * 1.45f, theme, flipX = true, flipY = false)
            drawFiligreeCorner(Offset(2f, h - 2f), band * 1.45f, theme, flipX = false, flipY = true)
            drawFiligreeCorner(Offset(w - 2f, h - 2f), band * 1.45f, theme, flipX = true, flipY = true)
            val pr = band * 0.26f
            listOf(Offset(mid, mid), Offset(w - mid, mid), Offset(mid, h - mid), Offset(w - mid, h - mid)).forEach {
                drawCircle(color = theme.brassLight, radius = pr, center = it)
                drawCircle(color = Color.White, radius = pr * 0.45f, center = it - Offset(pr * 0.25f, pr * 0.25f), blendMode = BlendMode.Plus)
            }
        }

        BoardFrameStyle.BERLIN_STONE -> {
            val fluteDark = Color.Black.copy(alpha = 0.28f)
            val fluteLight = theme.brassLight.copy(alpha = 0.45f)
            val step = band * 1.4f
            var x = band + 4f
            while (x < w - band - 4f) {
                drawLine(fluteDark, Offset(x, 2f), Offset(x, band - 3f), strokeWidth = 1.6f)
                drawLine(fluteLight, Offset(x + 1.5f, 2f), Offset(x + 1.5f, band - 3f), strokeWidth = 1f)
                drawLine(fluteDark, Offset(x, h - band + 3f), Offset(x, h - 2f), strokeWidth = 1.6f)
                drawLine(fluteLight, Offset(x + 1.5f, h - band + 3f), Offset(x + 1.5f, h - 2f), strokeWidth = 1f)
                x += step
            }
            var y = band + 4f
            while (y < h - band - 4f) {
                drawLine(fluteDark, Offset(2f, y), Offset(band - 3f, y), strokeWidth = 1.6f)
                drawLine(fluteLight, Offset(2f, y + 1.5f), Offset(band - 3f, y + 1.5f), strokeWidth = 1f)
                drawLine(fluteDark, Offset(w - band + 3f, y), Offset(w - 2f, y), strokeWidth = 1.6f)
                drawLine(fluteLight, Offset(w - band + 3f, y + 1.5f), Offset(w - 2f, y + 1.5f), strokeWidth = 1f)
                y += step
            }
            val kp = band * 0.90f
            listOf(Offset(0f, 0f), Offset(w - kp, 0f), Offset(0f, h - kp), Offset(w - kp, h - kp)).forEach { tl ->
                drawRect(color = theme.brassMid.copy(alpha = 0.85f), topLeft = tl + Offset(2f, 2f), size = Size(kp - 4f, kp - 4f))
                drawRect(color = theme.brassLight, topLeft = tl + Offset(2f, 2f), size = Size(kp - 4f, kp - 4f), style = Stroke(width = 1.4f))
                drawBrassRivet(tl + Offset(kp / 2f, kp / 2f), band * 0.16f, theme)
            }
        }

        BoardFrameStyle.WARSAW_AMBER -> {
            val beadR = band * 0.20f
            val count = 9
            for (k in 1..count) {
                val fx = band + (w - band * 2f) * k / (count + 1f)
                val fy = band + (h - band * 2f) * k / (count + 1f)
                drawAmberCabochon(Offset(fx, mid), beadR, theme)
                drawAmberCabochon(Offset(fx, h - mid), beadR, theme)
                drawAmberCabochon(Offset(mid, fy), beadR, theme)
                drawAmberCabochon(Offset(w - mid, fy), beadR, theme)
            }
            val sr = band * 0.44f
            listOf(Offset(mid, mid), Offset(w - mid, mid), Offset(mid, h - mid), Offset(w - mid, h - mid)).forEach {
                drawHexShield(it, sr, theme)
            }
        }

        BoardFrameStyle.ISTANBUL_IZNIK,
        BoardFrameStyle.BAKU_CARPET -> {
            val trimColor = theme.brassLight.copy(alpha = 0.72f)
            val step = band * 0.9f
            var x = band
            while (x + step <= w - band + 1f) {
                val cx = x + step * 0.5f
                drawChevronTriangle(Offset(cx, mid), step * 0.42f, band * 0.28f, vertical = true, pointInward = true, color = trimColor)
                drawChevronTriangle(Offset(cx, h - mid), step * 0.42f, band * 0.28f, vertical = true, pointInward = false, color = trimColor)
                x += step
            }
            var y = band
            while (y + step <= h - band + 1f) {
                val cy = y + step * 0.5f
                drawChevronTriangle(Offset(mid, cy), step * 0.42f, band * 0.28f, vertical = false, pointInward = true, color = trimColor)
                drawChevronTriangle(Offset(w - mid, cy), step * 0.42f, band * 0.28f, vertical = false, pointInward = false, color = trimColor)
                y += step
            }
            val sr = band * 0.44f
            listOf(Offset(mid, mid), Offset(w - mid, mid), Offset(mid, h - mid), Offset(w - mid, h - mid)).forEach {
                drawEightPointStar(it, sr, theme)
            }
        }

        BoardFrameStyle.CAIRO_SANDSTONE -> {
            val groove = theme.brassDark.copy(alpha = 0.55f)
            val step = band * 1.6f
            var x = band
            while (x < w - band) {
                drawLine(groove, Offset(x, 1f), Offset(x, band - 2f), strokeWidth = 1.6f)
                drawLine(groove, Offset(x, h - band + 2f), Offset(x, h - 1f), strokeWidth = 1.6f)
                x += step
            }
            val sr = band * 0.42f
            listOf(Offset(mid, mid), Offset(w - mid, mid), Offset(mid, h - mid), Offset(w - mid, h - mid)).forEach {
                drawCornerRosette(it, sr, theme, theme.gold)
            }
        }

        BoardFrameStyle.TOKYO_CEDAR -> {
            val slat = theme.brassLight.copy(alpha = 0.14f)
            for (k in 1..2) {
                val o = band * k / 3f
                drawLine(slat, Offset(band, o), Offset(w - band, o), strokeWidth = 1f)
                drawLine(slat, Offset(band, h - o), Offset(w - band, h - o), strokeWidth = 1f)
            }
            val sr = band * 0.34f
            listOf(Offset(mid, mid), Offset(w - mid, mid), Offset(mid, h - mid), Offset(w - mid, h - mid)).forEach {
                drawCircle(color = theme.brassLight.copy(alpha = 0.9f), radius = sr, center = it)
                drawCircle(color = theme.crimson.lightFacet, radius = sr * 0.55f, center = it)
            }
        }

        BoardFrameStyle.NEW_YORK_DECO -> {
            val deco = theme.brassLight.copy(alpha = 0.62f)
            drawRoundRect(deco, Offset(band * 0.35f, band * 0.35f), Size(w - band * 0.7f, h - band * 0.7f), CornerRadius(4f, 4f), style = Stroke(width = 1.2f))
            val sr = band * 0.44f
            listOf(Offset(mid, mid), Offset(w - mid, mid), Offset(mid, h - mid), Offset(w - mid, h - mid)).forEach {
                drawDiamondTrim(it, sr, theme.brassLight)
                drawBrassRivet(it, sr * 0.32f, theme)
            }
        }
    }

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
 * Matching architectural trim along the top border of the 3-piece tray.
 */
fun DrawScope.drawTrayTrimDecor(theme: CityVisualTheme) {
    val ry = 9.dp.toPx()
    val inset = 4.dp.toPx()
    val corner = (theme.frameCornerDp - 3f).coerceAtLeast(4f).dp.toPx()
    drawRoundRect(
        color = theme.brassLight.copy(alpha = 0.38f),
        topLeft = Offset(inset, inset),
        size = Size(size.width - inset * 2f, size.height - inset * 2f),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = 1.15f)
    )
    when (theme.frameStyle) {
        BoardFrameStyle.PARISIENNE_IRON -> {
            for (k in 0..8) {
                val rx = size.width * (0.06f + 0.88f * k / 8f)
                drawDiamondTrim(Offset(rx, ry), 3.4.dp.toPx(), theme.brassLight.copy(alpha = 0.78f))
            }
        }
        BoardFrameStyle.BERLIN_STONE -> {
            for (k in 0..10) {
                val rx = size.width * (0.06f + 0.88f * k / 10f)
                drawLine(Color.Black.copy(alpha = 0.32f), Offset(rx, inset), Offset(rx, 13.dp.toPx()), strokeWidth = 1.4f)
                drawLine(theme.brassLight.copy(alpha = 0.45f), Offset(rx + 1.5f, inset), Offset(rx + 1.5f, 13.dp.toPx()), strokeWidth = 1f)
            }
        }
        BoardFrameStyle.WARSAW_AMBER -> {
            for (k in 0..6) {
                val rx = size.width * (0.06f + 0.88f * k / 6f)
                drawAmberCabochon(Offset(rx, ry), 3.dp.toPx(), theme)
            }
        }
        BoardFrameStyle.ISTANBUL_IZNIK,
        BoardFrameStyle.BAKU_CARPET -> {
            for (k in 0..8) {
                val rx = size.width * (0.06f + 0.88f * k / 8f)
                drawChevronTriangle(Offset(rx, ry), 5.5.dp.toPx(), 3.2.dp.toPx(), vertical = true, pointInward = true, color = theme.brassLight.copy(alpha = 0.78f))
            }
        }
        else -> {
            val rivetR = 2.6.dp.toPx()
            for (k in 0..6) {
                val rx = size.width * (0.06f + 0.88f * k / 6f)
                drawBrassRivet(Offset(rx, ry), rivetR, theme)
            }
        }
    }
}

private fun DrawScope.drawDiamondTrim(center: Offset, radius: Float, color: Color) {
    val path = DrawScratchPaths.use(0) {
        moveTo(center.x, center.y - radius)
        lineTo(center.x + radius, center.y)
        lineTo(center.x, center.y + radius)
        lineTo(center.x - radius, center.y)
        close()
    }
    drawPath(path, color = color, style = Stroke(width = 1.4f))
}

private fun DrawScope.drawAmberCabochon(center: Offset, radius: Float, theme: CityVisualTheme) {
    drawCircle(color = Color.Black.copy(alpha = 0.35f), radius = radius, center = center + Offset(0.5f, 1f))
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(theme.brassLight, theme.gold.midFace, theme.brassDark),
            center = center - Offset(radius * 0.3f, radius * 0.3f),
            radius = radius * 1.4f
        ),
        radius = radius,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.88f),
        radius = radius * 0.3f,
        center = center - Offset(radius * 0.3f, radius * 0.3f),
        blendMode = BlendMode.Plus
    )
}

private fun DrawScope.drawHexShield(center: Offset, radius: Float, theme: CityVisualTheme) {
    val hex = DrawScratchPaths.use(0) {
        for (k in 0 until 6) {
            val a = k * PI / 3.0 - PI / 6.0
            val px = center.x + (cos(a) * radius).toFloat()
            val py = center.y + (sin(a) * radius).toFloat()
            if (k == 0) moveTo(px, py) else lineTo(px, py)
        }
        close()
    }
    drawPath(hex, brush = Brush.linearGradient(listOf(theme.brassLight, theme.brassDark), start = center - Offset(radius, radius), end = center + Offset(radius, radius)))
    drawPath(hex, color = theme.brassLight, style = Stroke(width = 1.2f))
    drawAmberCabochon(center, radius * 0.48f, theme)
}

private fun DrawScope.drawChevronTriangle(
    center: Offset,
    halfBase: Float,
    height: Float,
    vertical: Boolean,
    pointInward: Boolean,
    color: Color
) {
    val dir = if (pointInward) 1f else -1f
    val path = DrawScratchPaths.use(0) {
        if (vertical) {
            moveTo(center.x - halfBase, center.y - height * dir * 0.5f)
            lineTo(center.x, center.y + height * dir * 0.5f)
            lineTo(center.x + halfBase, center.y - height * dir * 0.5f)
            close()
        } else {
            moveTo(center.x - height * dir * 0.5f, center.y - halfBase)
            lineTo(center.x + height * dir * 0.5f, center.y)
            lineTo(center.x - height * dir * 0.5f, center.y + halfBase)
            close()
        }
    }
    drawPath(path, color = color, style = Stroke(width = 1.2f))
}

private fun DrawScope.drawEightPointStar(center: Offset, radius: Float, theme: CityVisualTheme) {
    for (rot in 0..1) {
        val sq = DrawScratchPaths.use(0) {
            for (k in 0 until 4) {
                val a = k * PI / 2.0 + rot * PI / 4.0
                val px = center.x + (cos(a) * radius).toFloat()
                val py = center.y + (sin(a) * radius).toFloat()
                if (k == 0) moveTo(px, py) else lineTo(px, py)
            }
            close()
        }
        drawPath(sq, color = theme.brassMid.copy(alpha = 0.85f))
        drawPath(sq, color = theme.brassLight, style = Stroke(width = 1.1f))
    }
    drawCircle(color = theme.emerald.lightFacet, radius = radius * 0.28f, center = center)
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

    val scroll = DrawScratchPaths.use(0) {
        val a = p(0.08f, 0.62f)
        moveTo(a.x, a.y)
        val c1 = p(0.06f, 0.18f); val c2 = p(0.20f, 0.06f); val e1 = p(0.62f, 0.08f)
        cubicTo(c1.x, c1.y, c2.x, c2.y, e1.x, e1.y)
        val c3 = p(0.80f, 0.09f); val c4 = p(0.86f, 0.24f); val e2 = p(0.70f, 0.28f)
        cubicTo(c3.x, c3.y, c4.x, c4.y, e2.x, e2.y)
    }
    drawPath(scroll, color = Color.Black.copy(alpha = 0.35f), style = Stroke(width = 3.2f, cap = StrokeCap.Round))
    drawPath(scroll, color = theme.brassLight.copy(alpha = 0.92f), style = Stroke(width = 1.8f, cap = StrokeCap.Round))

    val inner = DrawScratchPaths.use(1) {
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
    val phaseState = rememberLoopingPhaseState(18000, "atmosphere")

    Canvas(modifier = modifier) {
        val phase = phaseState.value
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
            val ray = DrawScratchPaths.use(0) {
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
