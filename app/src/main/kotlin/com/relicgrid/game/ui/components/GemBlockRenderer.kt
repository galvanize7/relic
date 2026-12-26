package com.relicgrid.game.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.relicgrid.game.ui.theme.BlockRenderStyle
import com.relicgrid.game.ui.theme.CityThemes
import com.relicgrid.game.ui.theme.CityVisualTheme
import com.relicgrid.game.ui.theme.EmptyCellMotif
import com.relicgrid.game.ui.theme.GemBlockStyle
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Pre-allocated constant strokes & palettes to avoid per-cell GC churn in 60fps Canvas draws.
private val EMPTY_CELL_BORDER_STROKE = Stroke(width = 1.35f)
private val EMPTY_CELL_MOTIF_STROKE = Stroke(width = 1.25f)
private val OTTOMAN_STAR_STROKE = Stroke(width = 1.05f)
private val SAKURA_PETAL_STROKE = Stroke(width = 1.0f)
private val ART_DECO_FAN_STROKE = Stroke(width = 1.1f)
private val OBSTACLE_CRACK_STROKE = Stroke(width = 1.3f, cap = StrokeCap.Round)
private val OBSTACLE_CRACK_HIGHLIGHT_STROKE = Stroke(width = 0.6f)
private val OBSTACLE_RUNE_STROKE = Stroke(width = 1.1f)
private val OBSTACLE_BORDER_STROKE = Stroke(width = 1.3f)
private val GEM_BORDER_STROKE = Stroke(width = 1.4f)

private val OBSTACLE_GRADIENT_COLORS = listOf(
    Color(0xFF9EA3B0),
    Color(0xFF6E7383),
    Color(0xFF474B58)
)
private val GEM_GLOSS_COLORS_OPAQUE = listOf(
    Color.White.copy(alpha = 0.56f),
    Color.White.copy(alpha = 0f)
)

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
            colors = theme.emptyCellGradientColors,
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
        style = EMPTY_CELL_BORDER_STROKE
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

    when (theme.cellMotif) {
        EmptyCellMotif.DIAMOND_CREST -> {
            val motif = DrawScratchPaths.use(0) {
                moveTo(cx, cy - r)
                lineTo(cx + r, cy)
                lineTo(cx, cy + r)
                lineTo(cx - r, cy)
                close()
            }
            drawPath(path = motif, color = motifColor, style = EMPTY_CELL_MOTIF_STROKE)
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
            drawPath(path = star, color = motifColor, style = EMPTY_CELL_MOTIF_STROKE)
        }
        EmptyCellMotif.KEYSTONE_ARCH -> {
            val box = r * 1.3f
            drawRect(
                color = motifColor,
                topLeft = Offset(cx - box * 0.7f, cy - box * 0.45f),
                size = Size(box * 1.4f, box * 1.1f),
                style = EMPTY_CELL_MOTIF_STROKE
            )
            drawArc(
                color = motifColor,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - box * 0.7f, cy - box * 1.05f),
                size = Size(box * 1.4f, box * 1.2f),
                style = EMPTY_CELL_MOTIF_STROKE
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
            drawPath(path = hex, color = motifColor, style = EMPTY_CELL_MOTIF_STROKE)
            drawCircle(color = motifColor, radius = r * 0.28f, center = Offset(cx, cy), style = EMPTY_CELL_MOTIF_STROKE)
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
                drawPath(path = sq, color = motifColor, style = OTTOMAN_STAR_STROKE)
            }
        }
        EmptyCellMotif.SANDSTONE_ANKH -> {
            drawCircle(color = motifColor, radius = r * 0.42f, center = Offset(cx, cy - r * 0.42f), style = EMPTY_CELL_MOTIF_STROKE)
            drawLine(motifColor, Offset(cx, cy), Offset(cx, cy + r), strokeWidth = 1.25f)
            drawLine(motifColor, Offset(cx - r * 0.55f, cy + r * 0.2f), Offset(cx + r * 0.55f, cy + r * 0.2f), strokeWidth = 1.25f)
        }
        EmptyCellMotif.SAKURA_PETAL -> {
            for (k in 0 until 5) {
                val a = k * (2.0 * PI / 5.0) - PI / 2.0
                val px = cx + (cos(a) * r * 0.58f).toFloat()
                val py = cy + (sin(a) * r * 0.58f).toFloat()
                drawCircle(color = motifColor, radius = r * 0.34f, center = Offset(px, py), style = SAKURA_PETAL_STROKE)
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
                    style = ART_DECO_FAN_STROKE
                )
            }
        }
    }
}

/**
 * Draws a crisp 4-point additive diamond star glint.
 */
internal fun DrawScope.drawFourPointStar(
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
            colors = OBSTACLE_GRADIENT_COLORS,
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
    drawPath(crack, color = crackColor, style = OBSTACLE_CRACK_STROKE)
    drawPath(crack, color = Color.White.copy(alpha = 0.16f), style = OBSTACLE_CRACK_HIGHLIGHT_STROKE)

    // Engraved brass compass rune
    val cx = x + s / 2f
    val cy = y + s / 2f
    val rr = s * 0.17f
    val rune = DrawScratchPaths.use(0) {
        moveTo(cx, cy - rr); lineTo(cx + rr * 0.35f, cy); lineTo(cx, cy + rr); lineTo(cx - rr * 0.35f, cy); close()
        moveTo(cx - rr, cy); lineTo(cx, cy - rr * 0.35f); lineTo(cx + rr, cy); lineTo(cx, cy + rr * 0.35f); close()
    }
    drawPath(rune, color = theme.brassMid.copy(alpha = 0.55f), style = OBSTACLE_RUNE_STROKE)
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
        style = OBSTACLE_BORDER_STROKE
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
    val isOpaque = alpha >= 0.999f

    if (withShadow) {
        drawRoundRect(
            color = Color.Black.copy(alpha = 0.34f * alpha),
            topLeft = Offset(x + s * 0.04f, y + s * 0.07f),
            size = Size(s, s),
            cornerRadius = corner
        )
    }

    drawRoundRect(
        color = if (isOpaque) style.darkFacet else style.darkFacet.copy(alpha = alpha),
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
    val faceColors = if (isOpaque) {
        style.faceGradientColors
    } else {
        listOf(style.innerGlow.copy(alpha = alpha), style.midFace.copy(alpha = alpha))
    }
    drawRect(
        brush = Brush.radialGradient(
            colors = faceColors,
            center = Offset(fx + faceSize * 0.34f, fy + faceSize * 0.32f),
            radius = faceSize * 0.94f
        ),
        topLeft = Offset(fx, fy),
        size = Size(faceSize, faceSize)
    )

    val bounceColors = if (isOpaque) {
        style.bounceGradientColors
    } else {
        listOf(
            Color.White.copy(alpha = 0.34f * alpha),
            style.lightFacet.copy(alpha = 0.22f * alpha),
            Color.Transparent
        )
    }
    drawRect(
        brush = Brush.radialGradient(
            colors = bounceColors,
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
    val glossColors = if (isOpaque) {
        GEM_GLOSS_COLORS_OPAQUE
    } else {
        listOf(Color.White.copy(alpha = 0.56f * alpha), Color.White.copy(alpha = 0f))
    }
    drawPath(
        path = gloss,
        brush = Brush.linearGradient(
            colors = glossColors,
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
        style = GEM_BORDER_STROKE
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
        style = GEM_BORDER_STROKE
    )
    drawFourPointStar(
        center = Offset(x + s * 0.15f, y + s * 0.15f),
        outerRadius = (s * 0.13f).coerceAtLeast(3.0f),
        color = Color.White,
        alpha = 0.85f * alpha
    )
}
