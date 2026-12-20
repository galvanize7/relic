package com.relicgrid.game.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.GridPos
import com.relicgrid.game.ui.theme.BlockRenderStyle
import com.relicgrid.game.ui.theme.CityThemes
import com.relicgrid.game.ui.theme.CityVisualTheme
import com.relicgrid.game.ui.theme.EmptyCellMotif
import com.relicgrid.game.ui.theme.GemBlockStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a luminous recessed board slot with top inner glass edge and city-specific engraved relief.
 */
fun DrawScope.drawEmptyBoardCell(
    topLeft: Offset,
    size: Float,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    val inset = size * 0.04f
    val cellSize = size - inset * 2f
    val x = topLeft.x + inset
    val y = topLeft.y + inset
    val corner = CornerRadius(cellSize * theme.cellCornerFraction, cellSize * theme.cellCornerFraction)

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(theme.emptyCellBottom, theme.emptyCellTop),
            startY = y,
            endY = y + cellSize
        ),
        topLeft = Offset(x, y),
        size = Size(cellSize, cellSize),
        cornerRadius = corner
    )

    drawRoundRect(
        color = theme.emptyCellBorder.copy(alpha = 0.76f),
        topLeft = Offset(x, y),
        size = Size(cellSize, cellSize),
        cornerRadius = corner,
        style = Stroke(width = 1.35f)
    )

    // Bright glass top-edge reflection
    drawLine(
        color = Color.White.copy(alpha = 0.24f),
        start = Offset(x + cellSize * 0.14f, y + cellSize * 0.06f),
        end = Offset(x + cellSize * 0.86f, y + cellSize * 0.06f),
        strokeWidth = 1.3f
    )

    val cx = x + cellSize / 2f
    val cy = y + cellSize / 2f
    val r = cellSize * 0.21f
    val motifColor = theme.brassLight.copy(alpha = 0.36f)
    val motifStroke = Stroke(width = 1.25f)

    when (theme.cellMotif) {
        EmptyCellMotif.DIAMOND_CREST -> {
            val motif = DrawScratchPaths.use(0) {
                moveTo(cx, cy - r)
                lineTo(cx + r, cy)
                lineTo(cx, cy + r)
                lineTo(cx - r, cy)
                close()
            }
            drawPath(path = motif, color = motifColor, style = motifStroke)
            drawCircle(color = motifColor, radius = r * 0.18f, center = Offset(cx, cy))
        }
        EmptyCellMotif.FLEUR_STAR -> {
            val star = DrawScratchPaths.use(0) {
                moveTo(cx, cy - r * 1.15f)
                quadraticTo(cx, cy, cx + r * 1.15f, cy)
                quadraticTo(cx, cy, cx, cy + r * 1.15f)
                quadraticTo(cx, cy, cx - r * 1.15f, cy)
                quadraticTo(cx, cy, cx, cy - r * 1.15f)
                close()
            }
            drawPath(path = star, color = motifColor, style = motifStroke)
        }
        EmptyCellMotif.KEYSTONE_ARCH -> {
            val box = r * 1.3f
            drawRect(
                color = motifColor,
                topLeft = Offset(cx - box * 0.7f, cy - box * 0.45f),
                size = Size(box * 1.4f, box * 1.1f),
                style = motifStroke
            )
            drawArc(
                color = motifColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - box * 0.7f, cy - box * 1.05f),
                size = Size(box * 1.4f, box * 1.2f),
                style = motifStroke
            )
        }
        EmptyCellMotif.AMBER_HEX -> {
            val hex = DrawScratchPaths.use(0) {
                for (k in 0 until 6) {
                    val a = k * PI / 3.0 - PI / 6.0
                    val px = cx + (cos(a) * r).toFloat()
                    val py = cy + (sin(a) * r).toFloat()
                    if (k == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(path = hex, color = motifColor, style = motifStroke)
            drawCircle(color = motifColor, radius = r * 0.28f, center = Offset(cx, cy), style = motifStroke)
        }
        EmptyCellMotif.OTTOMAN_STAR -> {
            for (rot in 0..1) {
                val sq = DrawScratchPaths.use(0) {
                    for (k in 0 until 4) {
                        val a = k * PI / 2.0 + rot * PI / 4.0
                        val px = cx + (cos(a) * r).toFloat()
                        val py = cy + (sin(a) * r).toFloat()
                        if (k == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(path = sq, color = motifColor, style = Stroke(width = 1.05f))
            }
        }
        EmptyCellMotif.SANDSTONE_ANKH -> {
            drawCircle(color = motifColor, radius = r * 0.42f, center = Offset(cx, cy - r * 0.42f), style = motifStroke)
            drawLine(motifColor, Offset(cx, cy), Offset(cx, cy + r), strokeWidth = 1.25f)
            drawLine(motifColor, Offset(cx - r * 0.55f, cy + r * 0.2f), Offset(cx + r * 0.55f, cy + r * 0.2f), strokeWidth = 1.25f)
        }
        EmptyCellMotif.SAKURA_PETAL -> {
            for (k in 0 until 5) {
                val a = k * (2.0 * PI / 5.0) - PI / 2.0
                val px = cx + (cos(a) * r * 0.58f).toFloat()
                val py = cy + (sin(a) * r * 0.58f).toFloat()
                drawCircle(color = motifColor, radius = r * 0.34f, center = Offset(px, py), style = Stroke(width = 1f))
            }
        }
        EmptyCellMotif.ART_DECO_FAN -> {
            for (k in 0..2) {
                val fr = r * (0.55f + k * 0.35f)
                drawArc(
                    color = motifColor,
                    startAngle = 200f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(cx - fr, cy + r * 0.5f - fr),
                    size = Size(fr * 2f, fr * 2f),
                    style = Stroke(width = 1.1f)
                )
            }
        }
    }
}

/**
 * Renders a luminous pulsing Paris Starlight cell purely via additive stars (zero text overlay).
 */
fun DrawScope.drawStarlightTile(
    topLeft: Offset,
    size: Float,
    shimmerPhase: Float,
    theme: CityVisualTheme = CityThemes.PARIS
) {
    val cx = topLeft.x + size / 2f
    val cy = topLeft.y + size / 2f
    val pulse = 0.70f + 0.30f * sin(shimmerPhase * 2f * PI).toFloat()

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                theme.previewCore.copy(alpha = 0.42f * pulse),
                theme.previewGlow.copy(alpha = 0.18f * pulse),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = size * 0.56f
        ),
        radius = size * 0.56f,
        center = Offset(cx, cy),
        blendMode = BlendMode.Plus
    )

    drawRoundRect(
        color = theme.previewCore.copy(alpha = 0.55f * pulse),
        topLeft = Offset(topLeft.x + size * 0.10f, topLeft.y + size * 0.10f),
        size = Size(size * 0.80f, size * 0.80f),
        cornerRadius = CornerRadius(size * 0.14f, size * 0.14f),
        style = Stroke(width = 1.8f),
        blendMode = BlendMode.Plus
    )

    val outer = size * (0.28f + 0.06f * pulse)
    drawFourPointStar(
        center = Offset(cx, cy),
        outerRadius = outer,
        color = Color.White,
        alpha = 0.92f * pulse,
        rotationDeg = shimmerPhase * 36f
    )
    drawFourPointStar(
        center = Offset(cx, cy),
        outerRadius = outer * 0.70f,
        color = theme.previewCore,
        alpha = 0.85f * pulse,
        rotationDeg = shimmerPhase * 36f + 45f
    )
}

/**
 * Baku glowing fiery Ember diamond rune (zero text overlay).
 */
fun DrawScope.drawEmberTile(
    topLeft: Offset,
    size: Float,
    shimmerPhase: Float,
    theme: CityVisualTheme = CityThemes.BAKU
) {
    val cx = topLeft.x + size / 2f
    val cy = topLeft.y + size / 2f
    val pulse = 0.68f + 0.32f * sin(shimmerPhase * 2f * PI).toFloat()

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFB247).copy(alpha = 0.56f * pulse), Color(0xFFFF5E26).copy(alpha = 0.24f * pulse), Color.Transparent),
            center = Offset(cx, cy),
            radius = size * 0.58f
        ),
        radius = size * 0.58f,
        center = Offset(cx, cy),
        blendMode = BlendMode.Plus
    )
    drawRoundRect(
        color = Color(0xFFFF9C38).copy(alpha = 0.72f * pulse),
        topLeft = Offset(topLeft.x + size * 0.09f, topLeft.y + size * 0.09f),
        size = Size(size * 0.82f, size * 0.82f),
        cornerRadius = CornerRadius(size * 0.14f, size * 0.14f),
        style = Stroke(width = 2.0f),
        blendMode = BlendMode.Plus
    )
    val r = size * (0.24f + 0.04f * pulse)
    val diamond = DrawScratchPaths.use(0) {
        moveTo(cx, cy - r * 1.15f)
        lineTo(cx + r * 0.88f, cy)
        lineTo(cx, cy + r * 1.15f)
        lineTo(cx - r * 0.88f, cy)
        close()
    }
    drawPath(diamond, color = Color(0xFFFF7A2E).copy(alpha = 0.75f * pulse), blendMode = BlendMode.Plus)
    drawPath(diamond, color = theme.previewCore.copy(alpha = 0.92f), style = Stroke(width = 1.6f), blendMode = BlendMode.Plus)
    drawCircle(color = Color.White.copy(alpha = 0.92f * pulse), radius = size * 0.09f, center = Offset(cx, cy), blendMode = BlendMode.Plus)
}

/**
 * New Delhi warm glowing Diya festival lamp tile (zero text overlay).
 */
fun DrawScope.drawDiyaLampTile(
    topLeft: Offset,
    size: Float,
    shimmerPhase: Float,
    theme: CityVisualTheme = CityThemes.NEW_DELHI
) {
    val cx = topLeft.x + size / 2f
    val cy = topLeft.y + size / 2f
    val pulse = 0.72f + 0.28f * sin(shimmerPhase * 2f * PI).toFloat()

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFE585).copy(alpha = 0.56f * pulse), Color(0xFFFF8F2B).copy(alpha = 0.24f * pulse), Color.Transparent),
            center = Offset(cx, cy),
            radius = size * 0.56f
        ),
        radius = size * 0.56f,
        center = Offset(cx, cy),
        blendMode = BlendMode.Plus
    )
    // Lamp bowl
    val bowl = DrawScratchPaths.use(0) {
        moveTo(cx - size * 0.28f, cy + size * 0.06f)
        quadraticTo(cx, cy + size * 0.30f, cx + size * 0.28f, cy + size * 0.06f)
        close()
    }
    drawPath(bowl, color = theme.brassMid.copy(alpha = 0.85f))
    // Glowing flame teardrop
    val fh = size * (0.28f + 0.04f * pulse)
    val flame = DrawScratchPaths.use(0) {
        moveTo(cx, cy - fh)
        quadraticTo(cx + size * 0.16f, cy - size * 0.02f, cx, cy + size * 0.08f)
        quadraticTo(cx - size * 0.16f, cy - size * 0.02f, cx, cy - fh)
        close()
    }
    drawPath(flame, color = Color(0xFFFFB838).copy(alpha = 0.90f), blendMode = BlendMode.Plus)
    drawCircle(color = Color.White.copy(alpha = 0.92f * pulse), radius = size * 0.08f, center = Offset(cx, cy - size * 0.04f), blendMode = BlendMode.Plus)
}

/**
 * Los Angeles Art Deco golden Spotlight tile (zero text overlay).
 */
fun DrawScope.drawSpotlightTile(
    topLeft: Offset,
    size: Float,
    shimmerPhase: Float,
    theme: CityVisualTheme = CityThemes.LOS_ANGELES
) {
    val cx = topLeft.x + size / 2f
    val cy = topLeft.y + size / 2f
    val pulse = 0.70f + 0.30f * sin(shimmerPhase * 2f * PI).toFloat()

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFFF6CC).copy(alpha = 0.56f * pulse), Color(0xFFFFB3E6).copy(alpha = 0.22f * pulse), Color.Transparent),
            center = Offset(cx, cy),
            radius = size * 0.58f
        ),
        radius = size * 0.58f,
        center = Offset(cx, cy),
        blendMode = BlendMode.Plus
    )
    drawCircle(
        color = theme.brassLight.copy(alpha = 0.82f * pulse),
        radius = size * 0.32f,
        center = Offset(cx, cy),
        style = Stroke(width = 1.9f),
        blendMode = BlendMode.Plus
    )
    drawFourPointStar(
        center = Offset(cx, cy),
        outerRadius = size * (0.24f + 0.05f * pulse),
        color = Color.White,
        alpha = 0.95f * pulse,
        rotationDeg = shimmerPhase * 45f
    )
}

/**
 * Unobstructed shimmering golden bonus row frame for Beijing Dragon Line & New York Finale Rush.
 * Pure additive light & sparkles — zero text overlay across playable board cells.
 */
fun DrawScope.drawGoldenBonusRow(
    row: Int,
    boardWidth: Float,
    cellSize: Float,
    shimmerPhase: Float,
    theme: CityVisualTheme
) {
    val y = row * cellSize
    val pulse = 0.65f + 0.35f * sin(shimmerPhase * 2f * PI).toFloat()
    val sweepX = ((shimmerPhase * 1.4f) - 0.2f) * boardWidth

    drawRoundRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                theme.previewGlow.copy(alpha = 0.14f * pulse),
                theme.previewCore.copy(alpha = 0.32f * pulse),
                theme.previewGlow.copy(alpha = 0.14f * pulse)
            ),
            startX = sweepX - boardWidth * 0.32f,
            endX = sweepX + boardWidth * 0.32f
        ),
        topLeft = Offset(2f, y + 2f),
        size = Size(boardWidth - 4f, cellSize - 4f),
        cornerRadius = CornerRadius(cellSize * 0.18f, cellSize * 0.18f),
        blendMode = BlendMode.Plus
    )
    drawRoundRect(
        color = theme.previewCore.copy(alpha = 0.78f * pulse),
        topLeft = Offset(2f, y + 2f),
        size = Size(boardWidth - 4f, cellSize - 4f),
        cornerRadius = CornerRadius(cellSize * 0.18f, cellSize * 0.18f),
        style = Stroke(width = 2.6f),
        blendMode = BlendMode.Plus
    )
    for (i in 0 until 4) {
        val sx = ((i * 0.24f + shimmerPhase * 0.35f) % 1f) * boardWidth
        val sy = y + cellSize * (0.2f + (i % 2) * 0.6f)
        drawFourPointStar(
            center = Offset(sx, sy),
            outerRadius = cellSize * 0.16f * pulse,
            color = Color.White,
            alpha = 0.90f * pulse,
            rotationDeg = shimmerPhase * 60f + i * 35f
        )
    }
}

/**
 * Draws a crisp 4-point additive diamond star glint.
 */
private fun DrawScope.drawFourPointStar(
    center: Offset,
    outerRadius: Float,
    color: Color,
    alpha: Float,
    rotationDeg: Float = 0f
) {
    if (alpha <= 0.01f || outerRadius <= 0.5f) return
    val inner = outerRadius * 0.24f
    withTransform({
        rotate(degrees = rotationDeg, pivot = center)
    }) {
        val star = DrawScratchPaths.use(1) {
            moveTo(center.x, center.y - outerRadius)
            lineTo(center.x + inner, center.y - inner)
            lineTo(center.x + outerRadius, center.y)
            lineTo(center.x + inner, center.y + inner)
            lineTo(center.x, center.y + outerRadius)
            lineTo(center.x - inner, center.y + inner)
            lineTo(center.x - outerRadius, center.y)
            lineTo(center.x - inner, center.y - inner)
            close()
        }
        drawPath(
            path = star,
            color = color.copy(alpha = alpha),
            blendMode = BlendMode.Plus
        )
    }
}

/**
 * Carved granite obstacle stone: beveled slate block, chiselled cracks, engraved brass
 * compass rune and four iron rivets. Clearly reads as "cannot place here".
 */
fun DrawScope.drawObstacleStone(
    topLeft: Offset,
    size: Float,
    seed: Int,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    val pad = size * 0.045f
    val x = topLeft.x + pad
    val y = topLeft.y + pad
    val s = size - pad * 2f
    val bevel = s * 0.14f
    val corner = CornerRadius(s * 0.10f, s * 0.10f)

    drawRoundRect(
        color = Color.Black.copy(alpha = 0.40f),
        topLeft = Offset(x + s * 0.04f, y + s * 0.08f),
        size = Size(s, s),
        cornerRadius = corner
    )
    drawRoundRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF9EA3B0), Color(0xFF6E7383), Color(0xFF474B58)),
            startY = y,
            endY = y + s
        ),
        topLeft = Offset(x, y),
        size = Size(s, s),
        cornerRadius = corner
    )
    // Light top/left and dark bottom/right bevels
    val top = DrawScratchPaths.use(0) {
        moveTo(x, y); lineTo(x + s, y); lineTo(x + s - bevel, y + bevel); lineTo(x + bevel, y + bevel); close()
    }
    drawPath(top, color = Color(0xFFD5D8E0).copy(alpha = 0.70f))
    val left = DrawScratchPaths.use(0) {
        moveTo(x, y); lineTo(x + bevel, y + bevel); lineTo(x + bevel, y + s - bevel); lineTo(x, y + s); close()
    }
    drawPath(left, color = Color(0xFFB9BDC8).copy(alpha = 0.45f))
    val bottom = DrawScratchPaths.use(0) {
        moveTo(x, y + s); lineTo(x + bevel, y + s - bevel); lineTo(x + s - bevel, y + s - bevel); lineTo(x + s, y + s); close()
    }
    drawPath(bottom, color = Color(0xFF2B2E38).copy(alpha = 0.80f))
    val right = DrawScratchPaths.use(0) {
        moveTo(x + s, y); lineTo(x + s, y + s); lineTo(x + s - bevel, y + s - bevel); lineTo(x + s - bevel, y + bevel); close()
    }
    drawPath(right, color = Color(0xFF353844).copy(alpha = 0.70f))

    // Deterministic chiselled cracks
    val crackColor = Color(0xFF22242C).copy(alpha = 0.75f)
    val r1 = ((seed * 37) % 100) / 100f
    val r2 = ((seed * 71 + 19) % 100) / 100f
    val crack = DrawScratchPaths.use(0) {
        moveTo(x + bevel + (s - bevel * 2f) * r1, y + bevel)
        lineTo(x + s * 0.48f, y + s * 0.42f)
        lineTo(x + s * (0.30f + 0.3f * r2), y + s * 0.64f)
        lineTo(x + s * 0.36f, y + s - bevel)
    }
    drawPath(crack, color = crackColor, style = Stroke(width = 1.3f, cap = androidx.compose.ui.graphics.StrokeCap.Round))
    drawPath(crack, color = Color.White.copy(alpha = 0.16f), style = Stroke(width = 0.6f))

    // Engraved brass compass rune
    val cx = x + s / 2f
    val cy = y + s / 2f
    val rr = s * 0.17f
    val rune = DrawScratchPaths.use(0) {
        moveTo(cx, cy - rr); lineTo(cx + rr * 0.35f, cy); lineTo(cx, cy + rr); lineTo(cx - rr * 0.35f, cy); close()
        moveTo(cx - rr, cy); lineTo(cx, cy - rr * 0.35f); lineTo(cx + rr, cy); lineTo(cx, cy + rr * 0.35f); close()
    }
    drawPath(rune, color = theme.brassMid.copy(alpha = 0.55f), style = Stroke(width = 1.1f))
    drawCircle(color = theme.brassLight.copy(alpha = 0.6f), radius = rr * 0.18f, center = Offset(cx, cy))

    // Iron rivets (zero List/Iterator allocation)
    val rv = s * 0.055f
    val ri = bevel * 0.55f
    val rivetShine = Offset(rv * 0.3f, rv * 0.3f)
    fun drawRivet(rx: Float, ry: Float) {
        val p = Offset(rx, ry)
        drawCircle(color = Color(0xFF2A2C33), radius = rv, center = p)
        drawCircle(color = Color.White.copy(alpha = 0.55f), radius = rv * 0.4f, center = p - rivetShine)
    }
    drawRivet(x + ri, y + ri)
    drawRivet(x + s - ri, y + ri)
    drawRivet(x + ri, y + s - ri)
    drawRivet(x + s - ri, y + s - ri)

    drawRoundRect(
        color = Color(0xFF1E2028).copy(alpha = 0.85f),
        topLeft = Offset(x, y),
        size = Size(s, s),
        cornerRadius = corner,
        style = Stroke(width = 1.3f)
    )
}

/**
 * Draws a luminous 4-facet chamfered 3D crystal gem block with drop shadow, radial jewel glow,
 * caustic bounce light, diagonal glossy sheen, and top-left 4-point sparkle glint.
 */
fun DrawScope.drawGemBlock(
    topLeft: Offset,
    size: Float,
    style: GemBlockStyle,
    alpha: Float = 1f,
    withShadow: Boolean = true,
    blockStyle: BlockRenderStyle = BlockRenderStyle.GEM
) {
    if (blockStyle == BlockRenderStyle.PENGUIN) {
        drawPenguinBlock(topLeft, size, style, alpha, withShadow)
        return
    }
    val pad = size * 0.045f
    val x = topLeft.x + pad
    val y = topLeft.y + pad
    val s = size - pad * 2f
    val bevel = s * 0.16f
    val corner = CornerRadius(s * 0.14f, s * 0.14f)

    if (withShadow) {
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.34f * alpha),
            topLeft = Offset(x + s * 0.04f, y + s * 0.07f),
            size = Size(s, s),
            cornerRadius = corner
        )
    }

    drawRoundRect(
        color = style.darkFacet.copy(alpha = alpha),
        topLeft = Offset(x, y),
        size = Size(s, s),
        cornerRadius = corner
    )

    val topFacet = DrawScratchPaths.use(0) {
        moveTo(x, y)
        lineTo(x + s, y)
        lineTo(x + s - bevel, y + bevel)
        lineTo(x + bevel, y + bevel)
        close()
    }
    drawPath(topFacet, color = style.lightFacet.copy(alpha = 0.96f * alpha))

    val leftFacet = DrawScratchPaths.use(0) {
        moveTo(x, y)
        lineTo(x + bevel, y + bevel)
        lineTo(x + bevel, y + s - bevel)
        lineTo(x, y + s)
        close()
    }
    drawPath(leftFacet, color = style.lightFacet.copy(alpha = 0.64f * alpha))

    val rightFacet = DrawScratchPaths.use(0) {
        moveTo(x + s, y)
        lineTo(x + s, y + s)
        lineTo(x + s - bevel, y + s - bevel)
        lineTo(x + s - bevel, y + bevel)
        close()
    }
    drawPath(rightFacet, color = style.darkFacet.copy(alpha = 0.78f * alpha))

    val bottomFacet = DrawScratchPaths.use(0) {
        moveTo(x, y + s)
        lineTo(x + bevel, y + s - bevel)
        lineTo(x + s - bevel, y + s - bevel)
        lineTo(x + s, y + s)
        close()
    }
    drawPath(bottomFacet, color = style.borderColor.copy(alpha = 0.85f * alpha))

    val faceSize = s - bevel * 2f
    val fx = x + bevel
    val fy = y + bevel
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                style.innerGlow.copy(alpha = alpha),
                style.midFace.copy(alpha = alpha)
            ),
            center = Offset(fx + faceSize * 0.34f, fy + faceSize * 0.32f),
            radius = faceSize * 0.94f
        ),
        topLeft = Offset(fx, fy),
        size = Size(faceSize, faceSize)
    )

    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.34f * alpha),
                style.lightFacet.copy(alpha = 0.22f * alpha),
                Color.Transparent
            ),
            center = Offset(fx + faceSize * 0.78f, fy + faceSize * 0.80f),
            radius = faceSize * 0.66f
        ),
        topLeft = Offset(fx, fy),
        size = Size(faceSize, faceSize),
        blendMode = BlendMode.Plus
    )

    // Crisp top-left inner rim bevel gleam
    drawLine(
        color = Color.White.copy(alpha = 0.42f * alpha),
        start = Offset(fx + 1f, fy + 1f),
        end = Offset(fx + faceSize * 0.90f, fy + 1f),
        strokeWidth = 1.4f,
        blendMode = BlendMode.Plus
    )
    drawLine(
        color = Color.White.copy(alpha = 0.30f * alpha),
        start = Offset(fx + 1f, fy + 1f),
        end = Offset(fx + 1f, fy + faceSize * 0.78f),
        strokeWidth = 1.3f,
        blendMode = BlendMode.Plus
    )

    val gloss = DrawScratchPaths.use(0) {
        moveTo(fx, fy)
        lineTo(fx + faceSize * 0.92f, fy)
        lineTo(fx, fy + faceSize * 0.72f)
        close()
    }
    drawPath(
        path = gloss,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.56f * alpha),
                Color.White.copy(alpha = 0f)
            ),
            start = Offset(fx, fy),
            end = Offset(fx + faceSize * 0.62f, fy + faceSize * 0.62f)
        )
    )

    drawCityBlockEmblem(
        center = Offset(fx + faceSize / 2f, fy + faceSize / 2f),
        faceSize = faceSize,
        style = blockStyle,
        alpha = alpha
    )

    drawRoundRect(
        color = style.borderColor.copy(alpha = 0.78f * alpha),
        topLeft = Offset(x, y),
        size = Size(s, s),
        cornerRadius = corner,
        style = Stroke(width = 1.4f)
    )

    drawLine(
        color = Color.White.copy(alpha = 0.78f * alpha),
        start = Offset(x + bevel * 0.70f, y + s * 0.06f),
        end = Offset(x + s * 0.80f, y + s * 0.06f),
        strokeWidth = (s * 0.042f).coerceAtLeast(1.4f),
        blendMode = BlendMode.Plus
    )

    drawFourPointStar(
        center = Offset(x + bevel * 0.9f, y + bevel * 0.9f),
        outerRadius = (s * 0.17f).coerceAtLeast(3.8f),
        color = Color.White,
        alpha = 0.88f * alpha
    )
}

/**
 * Antarctica special tile: frosty jewel-beveled ice crystal housing an adorable chibi penguin
 * wearing a color-matched scarf so all 4 block colors remain instantly distinguishable.
 */
private fun DrawScope.drawPenguinBlock(
    topLeft: Offset,
    size: Float,
    style: GemBlockStyle,
    alpha: Float,
    withShadow: Boolean
) {
    val pad = size * 0.045f
    val x = topLeft.x + pad
    val y = topLeft.y + pad
    val s = size - pad * 2f
    val corner = CornerRadius(s * 0.22f, s * 0.22f)
    val cx = x + s * 0.50f
    val cy = y + s * 0.50f

    if (withShadow) {
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.30f * alpha),
            topLeft = Offset(x + s * 0.04f, y + s * 0.07f),
            size = Size(s, s),
            cornerRadius = corner
        )
    }

    // Frosty color-tinted crystal ice block background
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                style.lightFacet.copy(alpha = 0.96f * alpha),
                style.midFace.copy(alpha = 0.96f * alpha),
                style.darkFacet.copy(alpha = 0.96f * alpha)
            ),
            startY = y,
            endY = y + s
        ),
        topLeft = Offset(x, y),
        size = Size(s, s),
        cornerRadius = corner
    )
    drawRoundRect(
        color = Color.White.copy(alpha = 0.55f * alpha),
        topLeft = Offset(x + s * 0.04f, y + s * 0.04f),
        size = Size(s * 0.92f, s * 0.92f),
        cornerRadius = CornerRadius(s * 0.19f, s * 0.19f),
        style = Stroke(width = (s * 0.032f).coerceAtLeast(1.1f))
    )

    // Tiny orange webbed feet at bottom
    val footColor = Color(0xFFFF962E).copy(alpha = alpha)
    drawOval(
        color = footColor,
        topLeft = Offset(cx - s * 0.22f, y + s * 0.78f),
        size = Size(s * 0.16f, s * 0.09f)
    )
    drawOval(
        color = footColor,
        topLeft = Offset(cx + s * 0.06f, y + s * 0.78f),
        size = Size(s * 0.16f, s * 0.09f)
    )

    val plumage = Color(0xFF17223B).copy(alpha = alpha)
    val plumageHighlight = Color(0xFF334A73).copy(alpha = 0.85f * alpha)

    // Left & right cute penguin flippers
    withTransform({ rotate(degrees = 20f, pivot = Offset(cx - s * 0.28f, cy + s * 0.06f)) }) {
        drawOval(
            color = plumage,
            topLeft = Offset(cx - s * 0.37f, cy - s * 0.06f),
            size = Size(s * 0.16f, s * 0.30f)
        )
    }
    withTransform({ rotate(degrees = -20f, pivot = Offset(cx + s * 0.28f, cy + s * 0.06f)) }) {
        drawOval(
            color = plumage,
            topLeft = Offset(cx + s * 0.21f, cy - s * 0.06f),
            size = Size(s * 0.16f, s * 0.30f)
        )
    }

    // Plump penguin body & head
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(plumageHighlight, plumage),
            startY = y + s * 0.14f,
            endY = y + s * 0.84f
        ),
        topLeft = Offset(cx - s * 0.29f, y + s * 0.14f),
        size = Size(s * 0.58f, s * 0.69f)
    )

    // Snowy white belly
    val snowWhite = Color(0xFFF7FCFF).copy(alpha = alpha)
    drawOval(
        color = snowWhite,
        topLeft = Offset(cx - s * 0.20f, y + s * 0.44f),
        size = Size(s * 0.40f, s * 0.36f)
    )

    // Heart-like white penguin face mask (two soft overlapping cheeks)
    drawCircle(
        color = snowWhite,
        radius = s * 0.135f,
        center = Offset(cx - s * 0.085f, y + s * 0.37f)
    )
    drawCircle(
        color = snowWhite,
        radius = s * 0.135f,
        center = Offset(cx + s * 0.085f, y + s * 0.37f)
    )

    // Color-coded cozy winter scarf matching block's GemBlockStyle
    drawRoundRect(
        color = style.darkFacet.copy(alpha = alpha),
        topLeft = Offset(cx - s * 0.24f, y + s * 0.49f),
        size = Size(s * 0.48f, s * 0.11f),
        cornerRadius = CornerRadius(s * 0.055f, s * 0.055f)
    )
    drawRoundRect(
        color = style.lightFacet.copy(alpha = 0.95f * alpha),
        topLeft = Offset(cx - s * 0.22f, y + s * 0.505f),
        size = Size(s * 0.44f, s * 0.065f),
        cornerRadius = CornerRadius(s * 0.04f, s * 0.04f)
    )
    // Fluttery scarf tail
    drawRoundRect(
        color = style.midFace.copy(alpha = alpha),
        topLeft = Offset(cx + s * 0.09f, y + s * 0.55f),
        size = Size(s * 0.10f, s * 0.15f),
        cornerRadius = CornerRadius(s * 0.04f, s * 0.04f)
    )

    // Shiny eyes + bright catchlights
    val eyeY = y + s * 0.355f
    val eyeR = (s * 0.048f).coerceAtLeast(1.4f)
    val eyeDark = Color(0xFF0E1424).copy(alpha = alpha)
    drawCircle(color = eyeDark, radius = eyeR, center = Offset(cx - s * 0.095f, eyeY))
    drawCircle(color = eyeDark, radius = eyeR, center = Offset(cx + s * 0.095f, eyeY))
    val catchR = (eyeR * 0.42f).coerceAtLeast(0.8f)
    drawCircle(color = Color.White.copy(alpha = alpha), radius = catchR, center = Offset(cx - s * 0.108f, eyeY - eyeR * 0.35f))
    drawCircle(color = Color.White.copy(alpha = alpha), radius = catchR, center = Offset(cx + s * 0.082f, eyeY - eyeR * 0.35f))

    // Soft rosy cheeks
    val blush = Color(0xFFFF96B2).copy(alpha = 0.65f * alpha)
    drawOval(color = blush, topLeft = Offset(cx - s * 0.18f, y + s * 0.405f), size = Size(s * 0.085f, s * 0.048f))
    drawOval(color = blush, topLeft = Offset(cx + s * 0.095f, y + s * 0.405f), size = Size(s * 0.085f, s * 0.048f))

    // Cute bright orange beak
    val beak = DrawScratchPaths.use(0) {
        moveTo(cx - s * 0.075f, y + s * 0.39f)
        lineTo(cx + s * 0.075f, y + s * 0.39f)
        lineTo(cx, y + s * 0.47f)
        close()
    }
    drawPath(beak, color = Color(0xFFFF9626).copy(alpha = alpha))
    drawLine(
        color = Color(0xFFFFD88A).copy(alpha = 0.85f * alpha),
        start = Offset(cx - s * 0.045f, y + s * 0.405f),
        end = Offset(cx + s * 0.045f, y + s * 0.405f),
        strokeWidth = (s * 0.022f).coerceAtLeast(1f)
    )

    // Frosted outer border & top-left crystal gleam
    drawRoundRect(
        color = style.borderColor.copy(alpha = 0.72f * alpha),
        topLeft = Offset(x, y),
        size = Size(s, s),
        cornerRadius = corner,
        style = Stroke(width = 1.4f)
    )
    drawFourPointStar(
        center = Offset(x + s * 0.15f, y + s * 0.15f),
        outerRadius = (s * 0.13f).coerceAtLeast(3.0f),
        color = Color.White,
        alpha = 0.85f * alpha
    )
}

/**
 * Draws shimmering golden clear-preview beam using additive BlendMode.Plus lighting
 * with animated sparkle motes (zero text banners covering cells).
 */
fun DrawScope.drawGoldenClearBeam(
    rect: Rect,
    shimmerPhase: Float,
    intensity: Float = 1f,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    val k = intensity.coerceIn(0f, 1f)
    if (k <= 0.001f) return
    val pulse = 0.74f + 0.26f * sin(shimmerPhase * 2f * PI).toFloat()

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                theme.previewGlow.copy(alpha = 0.38f * pulse * k),
                theme.previewCore.copy(alpha = 0.26f * pulse * k),
                theme.previewGlow.copy(alpha = 0.38f * pulse * k)
            ),
            startY = rect.top,
            endY = rect.bottom
        ),
        topLeft = rect.topLeft,
        size = rect.size,
        cornerRadius = CornerRadius(10f, 10f),
        blendMode = BlendMode.Plus
    )

    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                theme.previewCore.copy(alpha = 0.98f * pulse * k),
                theme.previewGlow.copy(alpha = 0.98f * k),
                theme.previewCore.copy(alpha = 0.98f * pulse * k)
            ),
            start = rect.topLeft,
            end = rect.bottomRight
        ),
        topLeft = rect.topLeft,
        size = rect.size,
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 4.4f),
        blendMode = BlendMode.Plus
    )

    val sparkCount = 6
    val horizontal = rect.width >= rect.height
    for (i in 0 until sparkCount) {
        val t = ((shimmerPhase + i * (1f / sparkCount)) % 1f)
        val sx = if (horizontal) rect.left + rect.width * t else rect.left + rect.width * (0.2f + 0.6f * ((i * 37 % 10) / 10f))
        val sy = if (horizontal) rect.top + rect.height * (0.2f + 0.6f * ((i * 53 % 10) / 10f)) else rect.top + rect.height * t
        val r = 3.0f + 3.0f * sin((t * PI)).toFloat()
        drawFourPointStar(
            center = Offset(sx, sy),
            outerRadius = r * 1.4f,
            color = Color.White,
            alpha = 0.90f * sin((t * PI)).toFloat() * k
        )
    }
}

/**
 * Dazzling 640ms multi-stage shiny line-clear & secondary-blast celebration effect (zero text over cells).
 */
fun DrawScope.drawLineClearBurst(
    cellSize: Float,
    boardSize: Int,
    clearingRows: Set<Int>,
    clearingCols: Set<Int>,
    clearedCellColors: Map<GridPos, BlockColor>,
    progress: Float,
    shimmerPhase: Float,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    val t = progress.coerceIn(0f, 1f)
    val boardSpan = cellSize * boardSize
    val center = boardSpan / 2f

    // 1. Incandescent white-gold ignition flash (t = 0f..0.24f)
    if (t < 0.24f) {
        val flashAlpha = sin((t / 0.24f) * PI).toFloat()
        for (row in clearingRows) {
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        theme.previewGlow.copy(alpha = 0.52f * flashAlpha),
                        Color.White.copy(alpha = 0.92f * flashAlpha),
                        theme.previewGlow.copy(alpha = 0.52f * flashAlpha)
                    ),
                    startY = row * cellSize,
                    endY = (row + 1) * cellSize
                ),
                topLeft = Offset(0f, row * cellSize),
                size = Size(boardSpan, cellSize),
                cornerRadius = CornerRadius(cellSize * 0.16f, cellSize * 0.16f),
                blendMode = BlendMode.Plus
            )
        }
        for (col in clearingCols) {
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        theme.previewGlow.copy(alpha = 0.52f * flashAlpha),
                        Color.White.copy(alpha = 0.92f * flashAlpha),
                        theme.previewGlow.copy(alpha = 0.52f * flashAlpha)
                    ),
                    startX = col * cellSize,
                    endX = (col + 1) * cellSize
                ),
                topLeft = Offset(col * cellSize, 0f),
                size = Size(cellSize, boardSpan),
                cornerRadius = CornerRadius(cellSize * 0.16f, cellSize * 0.16f),
                blendMode = BlendMode.Plus
            )
        }
    }

    // 2. Twin-wave sweeping champagne-gold ribbons + pearl-gold edge rails (t = 0f..0.75f)
    if (t < 0.75f) {
        val rt = (t / 0.75f).coerceIn(0f, 1f)
        val sweep = (1f - (1f - rt) * (1f - rt)).coerceIn(0f, 1f)
        val beamFade = (1f - rt * rt).coerceIn(0f, 1f)
        val halfSpan = (boardSpan * 0.54f) * sweep
        val waveTravel = boardSpan * 0.50f * sweep

        for (row in clearingRows) {
            val top = row * cellSize
            val cy = top + cellSize / 2f
            val ribbonH = cellSize * (1.02f - 0.52f * rt)
            val coreH = cellSize * (0.38f - 0.24f * rt)
            val left = (center - halfSpan).coerceAtLeast(0f)
            val width = (halfSpan * 2f).coerceAtMost(boardSpan - left)

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        theme.previewGlow.copy(alpha = 0.80f * beamFade),
                        theme.previewCore.copy(alpha = 0.98f * beamFade),
                        theme.previewGlow.copy(alpha = 0.80f * beamFade),
                        Color.Transparent
                    ),
                    startY = cy - ribbonH / 2f,
                    endY = cy + ribbonH / 2f
                ),
                topLeft = Offset(left, cy - ribbonH / 2f),
                size = Size(width, ribbonH),
                cornerRadius = CornerRadius(ribbonH * 0.3f, ribbonH * 0.3f),
                blendMode = BlendMode.Plus
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.96f * beamFade),
                topLeft = Offset(left, cy - coreH / 2f),
                size = Size(width, coreH),
                cornerRadius = CornerRadius(coreH * 0.5f, coreH * 0.5f),
                blendMode = BlendMode.Plus
            )
            val railStroke = (2.4f * beamFade).coerceAtLeast(0.8f)
            drawLine(
                color = theme.previewCore.copy(alpha = 0.88f * beamFade),
                start = Offset(left, top + 2f),
                end = Offset(left + width, top + 2f),
                strokeWidth = railStroke,
                blendMode = BlendMode.Plus
            )
            drawLine(
                color = theme.previewCore.copy(alpha = 0.88f * beamFade),
                start = Offset(left, top + cellSize - 2f),
                end = Offset(left + width, top + cellSize - 2f),
                strokeWidth = railStroke,
                blendMode = BlendMode.Plus
            )
            for (dir in listOf(-1f, 1f)) {
                val wx = (center + dir * waveTravel).coerceIn(0f, boardSpan)
                drawFourPointStar(
                    center = Offset(wx, cy),
                    outerRadius = cellSize * 0.62f * beamFade,
                    color = Color.White,
                    alpha = 0.95f * beamFade
                )
            }
        }

        for (col in clearingCols) {
            val leftCol = col * cellSize
            val cx = leftCol + cellSize / 2f
            val ribbonW = cellSize * (1.02f - 0.52f * rt)
            val coreW = cellSize * (0.38f - 0.24f * rt)
            val top = (center - halfSpan).coerceAtLeast(0f)
            val height = (halfSpan * 2f).coerceAtMost(boardSpan - top)

            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        theme.previewGlow.copy(alpha = 0.80f * beamFade),
                        theme.previewCore.copy(alpha = 0.98f * beamFade),
                        theme.previewGlow.copy(alpha = 0.80f * beamFade),
                        Color.Transparent
                    ),
                    startX = cx - ribbonW / 2f,
                    endX = cx + ribbonW / 2f
                ),
                topLeft = Offset(cx - ribbonW / 2f, top),
                size = Size(ribbonW, height),
                cornerRadius = CornerRadius(ribbonW * 0.3f, ribbonW * 0.3f),
                blendMode = BlendMode.Plus
            )
            drawRoundRect(
                color = Color.White.copy(alpha = 0.96f * beamFade),
                topLeft = Offset(cx - coreW / 2f, top),
                size = Size(coreW, height),
                cornerRadius = CornerRadius(coreW * 0.5f, coreW * 0.5f),
                blendMode = BlendMode.Plus
            )
            val railStroke = (2.4f * beamFade).coerceAtLeast(0.8f)
            drawLine(
                color = theme.previewCore.copy(alpha = 0.88f * beamFade),
                start = Offset(leftCol + 2f, top),
                end = Offset(leftCol + 2f, top + height),
                strokeWidth = railStroke,
                blendMode = BlendMode.Plus
            )
            drawLine(
                color = theme.previewCore.copy(alpha = 0.88f * beamFade),
                start = Offset(leftCol + cellSize - 2f, top),
                end = Offset(leftCol + cellSize - 2f, top + height),
                strokeWidth = railStroke,
                blendMode = BlendMode.Plus
            )
            for (dir in listOf(-1f, 1f)) {
                val wy = (center + dir * waveTravel).coerceIn(0f, boardSpan)
                drawFourPointStar(
                    center = Offset(cx, wy),
                    outerRadius = cellSize * 0.62f * beamFade,
                    color = Color.White,
                    alpha = 0.95f * beamFade
                )
            }
        }
    }

    // 3. Double-ring cross-clear shockwaves & rotating 8-ray starburst (t = 0f..0.78f)
    if (t < 0.78f && clearingRows.isNotEmpty() && clearingCols.isNotEmpty()) {
        val itProgress = (t / 0.78f).coerceIn(0f, 1f)
        val fade = (1f - itProgress).coerceIn(0f, 1f)
        for (row in clearingRows) {
            for (col in clearingCols) {
                val ix = (col + 0.5f) * cellSize
                val iy = (row + 0.5f) * cellSize
                drawCircle(
                    color = theme.previewGlow.copy(alpha = 0.88f * fade),
                    radius = cellSize * (0.35f + 1.95f * itProgress),
                    center = Offset(ix, iy),
                    style = Stroke(width = (cellSize * 0.16f * fade).coerceAtLeast(1.5f)),
                    blendMode = BlendMode.Plus
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.96f * fade),
                    radius = cellSize * (0.18f + 1.15f * itProgress),
                    center = Offset(ix, iy),
                    style = Stroke(width = (cellSize * 0.09f * fade).coerceAtLeast(1.2f)),
                    blendMode = BlendMode.Plus
                )
                val flareLen = cellSize * (0.65f + 1.60f * sin(itProgress * PI).toFloat())
                val spin = itProgress * 45f
                drawFourPointStar(
                    center = Offset(ix, iy),
                    outerRadius = flareLen,
                    color = Color.White,
                    alpha = 0.95f * fade,
                    rotationDeg = spin
                )
                drawFourPointStar(
                    center = Offset(ix, iy),
                    outerRadius = flareLen * 0.76f,
                    color = theme.previewCore,
                    alpha = 0.92f * fade,
                    rotationDeg = spin + 45f
                )
            }
        }
    }

    // 4. Crystal-flash domino pop + per-cell 4-point diamond glints (t = 0f..0.55f)
    if (t < 0.56f) {
        for ((pos, blockColor) in clearedCellColors) {
            val delay = ((pos.row + pos.col) % 8) * 0.020f
            val lt = ((t - delay) / 0.36f).coerceIn(0f, 1f)
            if (lt >= 0.99f) continue

            val cx = (pos.col + 0.5f) * cellSize
            val cy = (pos.row + 0.5f) * cellSize
            val style = theme.styleFor(blockColor)
            val rotDir = if ((pos.row + pos.col) % 2 == 0) 1f else -1f

            val gemScale: Float
            val gemAlpha: Float
            val gemRotation: Float
            val flashSheen: Float
            if (lt < 0.32f) {
                val p = lt / 0.32f
                gemScale = 1f + 0.18f * p
                gemAlpha = 1f
                gemRotation = 0f
                flashSheen = 0.88f * p
            } else {
                val p = (lt - 0.32f) / 0.68f
                gemScale = (1.18f - 1.06f * p).coerceAtLeast(0.12f)
                gemAlpha = (1f - p * p).coerceIn(0f, 1f)
                gemRotation = rotDir * 18f * p
                flashSheen = 0.70f * (1f - p)
            }

            withTransform({
                rotate(degrees = gemRotation, pivot = Offset(cx, cy))
                scale(scaleX = gemScale, scaleY = gemScale, pivot = Offset(cx, cy))
            }) {
                drawGemBlock(
                    topLeft = Offset(pos.col * cellSize, pos.row * cellSize),
                    size = cellSize,
                    style = style,
                    alpha = gemAlpha,
                    withShadow = false,
                    blockStyle = theme.blockRenderStyle
                )
                if (flashSheen > 0.02f) {
                    val pad = cellSize * 0.05f
                    drawRoundRect(
                        color = Color.White.copy(alpha = flashSheen * gemAlpha),
                        topLeft = Offset(pos.col * cellSize + pad, pos.row * cellSize + pad),
                        size = Size(cellSize - pad * 2f, cellSize - pad * 2f),
                        cornerRadius = CornerRadius(cellSize * 0.14f, cellSize * 0.14f),
                        blendMode = BlendMode.Plus
                    )
                }
            }

            val glintAlpha = sin(lt * PI).toFloat()
            drawFourPointStar(
                center = Offset(cx, cy),
                outerRadius = cellSize * (0.28f + 0.36f * glintAlpha),
                color = Color.White,
                alpha = 0.92f * glintAlpha,
                rotationDeg = rotDir * 22f * lt
            )
        }
    }

    // 5. 5 glinting faceted jewel shards + 4 twinkling 4-point star sparkles (t = 0.10f..1.0f)
    if (t > 0.09f) {
        val gravity = cellSize * 2.0f
        for ((pos, blockColor) in clearedCellColors) {
            val hash = (pos.row * 31 + pos.col * 17 + 7)
            val delay = 0.10f + ((pos.row + pos.col) % 8) * 0.014f
            val st = ((t - delay) / (1f - delay)).coerceIn(0f, 1f)
            if (st <= 0.001f || st >= 0.999f) continue

            val cx = (pos.col + 0.5f) * cellSize
            val cy = (pos.row + 0.5f) * cellSize
            val style = theme.styleFor(blockColor)
            val shardAlpha = (1f - st * st).coerceIn(0f, 1f)
            val sizeScale = (1f - 0.58f * st).coerceAtLeast(0.28f)

            for (i in 0 until 5) {
                val baseAngle = (i * (2.0 * PI / 5.0)) + ((hash % 11) * 0.14) + ((i * 7 + hash) % 5) * 0.08
                val speed = cellSize * (1.30f + (((hash + i * 13) % 7) * 0.24f))
                val sx = cx + (cos(baseAngle) * speed * st).toFloat()
                val sy = cy + (sin(baseAngle) * speed * st).toFloat() + gravity * st * st * 0.50f
                val shardR = cellSize * 0.135f * sizeScale
                val spin = ((hash + i * 29) % 360) + (if (i % 2 == 0) 1f else -1f) * 240f * st
                val shardColor = if (i % 2 == 0) style.lightFacet else style.innerGlow
                val glint = 0.5f + 0.5f * sin(t * 20f + hash + i * 1.9f)

                withTransform({
                    rotate(degrees = spin, pivot = Offset(sx, sy))
                }) {
                    val diamond = DrawScratchPaths.use(0) {
                        moveTo(sx, sy - shardR * 1.25f)
                        lineTo(sx + shardR * 0.8f, sy)
                        lineTo(sx, sy + shardR * 1.25f)
                        lineTo(sx - shardR * 0.8f, sy)
                        close()
                    }
                    drawPath(path = diamond, color = shardColor.copy(alpha = shardAlpha))
                    drawPath(
                        path = diamond,
                        color = Color.White.copy(alpha = (0.55f + 0.40f * glint) * shardAlpha),
                        style = Stroke(width = 1.2f),
                        blendMode = BlendMode.Plus
                    )
                }
            }

            for (j in 0 until 4) {
                val sparkAngle = ((hash * 0.7 + j * (PI / 2.0) + shimmerPhase * 0.35) % (2.0 * PI))
                val sparkSpeed = cellSize * (1.15f + j * 0.55f)
                val mx = cx + (cos(sparkAngle) * sparkSpeed * st).toFloat()
                val my = cy + (sin(sparkAngle) * sparkSpeed * st).toFloat() + gravity * st * st * 0.22f
                val twinkle = 0.45f + 0.55f * ((sin(t * 18f + hash + j * 2.3f) + 1f) * 0.5f)
                val haloR = (cellSize * (0.11f + (j % 2) * 0.04f) * (1f - st * 0.45f)).coerceAtLeast(2.2f)

                drawCircle(
                    color = theme.previewCore.copy(alpha = 0.55f * shardAlpha * twinkle),
                    radius = haloR * 1.8f,
                    center = Offset(mx, my),
                    blendMode = BlendMode.Plus
                )
                drawFourPointStar(
                    center = Offset(mx, my),
                    outerRadius = haloR * 1.9f,
                    color = if (j % 2 == 0) Color.White else theme.previewCore,
                    alpha = 0.96f * shardAlpha * twinkle,
                    rotationDeg = (hash * 13 + j * 45) + st * 90f
                )
            }
        }
    }
}
