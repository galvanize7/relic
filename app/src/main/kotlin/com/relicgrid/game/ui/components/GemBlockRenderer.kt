package com.relicgrid.game.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.GridPos
import com.relicgrid.game.ui.theme.GemBlockStyle
import com.relicgrid.game.ui.theme.LondonPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Draws a luminous recessed board slot with top inner glass edge and golden diamond filigree.
 */
fun DrawScope.drawEmptyBoardCell(topLeft: Offset, size: Float) {
    val inset = size * 0.04f
    val cellSize = size - inset * 2f
    val x = topLeft.x + inset
    val y = topLeft.y + inset
    val corner = CornerRadius(cellSize * 0.12f, cellSize * 0.12f)

    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(LondonPalette.EmptyCellBottom, LondonPalette.EmptyCellTop),
            startY = y,
            endY = y + cellSize
        ),
        topLeft = Offset(x, y),
        size = Size(cellSize, cellSize),
        cornerRadius = corner
    )

    drawRoundRect(
        color = LondonPalette.EmptyCellBorder.copy(alpha = 0.72f),
        topLeft = Offset(x, y),
        size = Size(cellSize, cellSize),
        cornerRadius = corner,
        style = Stroke(width = 1.3f)
    )

    // Bright subtle inner top-edge glass highlight
    drawLine(
        color = Color.White.copy(alpha = 0.14f),
        start = Offset(x + cellSize * 0.16f, y + cellSize * 0.06f),
        end = Offset(x + cellSize * 0.84f, y + cellSize * 0.06f),
        strokeWidth = 1.1f
    )

    // Luminous inlaid golden diamond filigree
    val cx = x + cellSize / 2f
    val cy = y + cellSize / 2f
    val r = cellSize * 0.18f
    val motif = Path().apply {
        moveTo(cx, cy - r)
        lineTo(cx + r, cy)
        lineTo(cx, cy + r)
        lineTo(cx - r, cy)
        close()
    }
    drawPath(
        path = motif,
        color = LondonPalette.BrassLight.copy(alpha = 0.28f),
        style = Stroke(width = 1.1f)
    )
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
        val star = Path().apply {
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
 * Draws a luminous 4-facet chamfered 3D crystal gem block with drop shadow, radial jewel glow,
 * caustic bounce light, diagonal glossy sheen, and top-left 4-point sparkle glint.
 */
fun DrawScope.drawGemBlock(
    topLeft: Offset,
    size: Float,
    style: GemBlockStyle,
    alpha: Float = 1f,
    withShadow: Boolean = true
) {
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

    // Outer border base
    drawRoundRect(
        color = style.darkFacet.copy(alpha = alpha),
        topLeft = Offset(x, y),
        size = Size(s, s),
        cornerRadius = corner
    )

    // Top bright bevel facet
    val topFacet = Path().apply {
        moveTo(x, y)
        lineTo(x + s, y)
        lineTo(x + s - bevel, y + bevel)
        lineTo(x + bevel, y + bevel)
        close()
    }
    drawPath(topFacet, color = style.lightFacet.copy(alpha = 0.96f * alpha))

    // Left medium-bright bevel facet
    val leftFacet = Path().apply {
        moveTo(x, y)
        lineTo(x + bevel, y + bevel)
        lineTo(x + bevel, y + s - bevel)
        lineTo(x, y + s)
        close()
    }
    drawPath(leftFacet, color = style.lightFacet.copy(alpha = 0.64f * alpha))

    // Right shadow bevel facet
    val rightFacet = Path().apply {
        moveTo(x + s, y)
        lineTo(x + s, y + s)
        lineTo(x + s - bevel, y + s - bevel)
        lineTo(x + s - bevel, y + bevel)
        close()
    }
    drawPath(rightFacet, color = style.darkFacet.copy(alpha = 0.78f * alpha))

    // Bottom deep shadow bevel facet
    val bottomFacet = Path().apply {
        moveTo(x, y + s)
        lineTo(x + bevel, y + s - bevel)
        lineTo(x + s - bevel, y + s - bevel)
        lineTo(x + s, y + s)
        close()
    }
    drawPath(bottomFacet, color = style.borderColor.copy(alpha = 0.85f * alpha))

    // Center jewel face with radial inner glow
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

    // Lower-right crystal caustic bounce glow
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.24f * alpha),
                style.lightFacet.copy(alpha = 0.14f * alpha),
                Color.Transparent
            ),
            center = Offset(fx + faceSize * 0.78f, fy + faceSize * 0.80f),
            radius = faceSize * 0.62f
        ),
        topLeft = Offset(fx, fy),
        size = Size(faceSize, faceSize),
        blendMode = BlendMode.Plus
    )

    // Luminous glossy diagonal sheen across top-left corner of jewel face
    val gloss = Path().apply {
        moveTo(fx, fy)
        lineTo(fx + faceSize * 0.88f, fy)
        lineTo(fx, fy + faceSize * 0.68f)
        close()
    }
    drawPath(
        path = gloss,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.42f * alpha),
                Color.White.copy(alpha = 0f)
            ),
            start = Offset(fx, fy),
            end = Offset(fx + faceSize * 0.58f, fy + faceSize * 0.58f)
        )
    )

    // Crisp rim outline
    drawRoundRect(
        color = style.borderColor.copy(alpha = 0.82f * alpha),
        topLeft = Offset(x, y),
        size = Size(s, s),
        cornerRadius = corner,
        style = Stroke(width = 1.4f)
    )

    // Subtle top specular glint line
    drawLine(
        color = Color.White.copy(alpha = 0.62f * alpha),
        start = Offset(x + bevel * 0.75f, y + s * 0.06f),
        end = Offset(x + s * 0.76f, y + s * 0.06f),
        strokeWidth = (s * 0.036f).coerceAtLeast(1.2f)
    )

    // Miniature crisp 4-point sparkle glint on top-left bevel corner
    drawFourPointStar(
        center = Offset(x + bevel * 0.9f, y + bevel * 0.9f),
        outerRadius = (s * 0.14f).coerceAtLeast(3.2f),
        color = Color.White,
        alpha = 0.72f * alpha
    )
}

/**
 * Draws shimmering golden clear-preview beam using additive BlendMode.Plus lighting
 * with animated sparkle motes (zero text banners covering cells).
 */
fun DrawScope.drawGoldenClearBeam(
    rect: Rect,
    shimmerPhase: Float,
    intensity: Float = 1f
) {
    val k = intensity.coerceIn(0f, 1f)
    if (k <= 0.001f) return
    val pulse = 0.74f + 0.26f * sin(shimmerPhase * 2f * PI).toFloat()

    // Soft outer additive glow
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                LondonPalette.GoldPreviewGlow.copy(alpha = 0.38f * pulse * k),
                LondonPalette.GoldPreviewCore.copy(alpha = 0.26f * pulse * k),
                LondonPalette.GoldPreviewGlow.copy(alpha = 0.38f * pulse * k)
            ),
            startY = rect.top,
            endY = rect.bottom
        ),
        topLeft = rect.topLeft,
        size = rect.size,
        cornerRadius = CornerRadius(10f, 10f),
        blendMode = BlendMode.Plus
    )

    // Crisp luminous golden frame border
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = listOf(
                LondonPalette.GoldPreviewCore.copy(alpha = 0.98f * pulse * k),
                LondonPalette.GoldPreviewGlow.copy(alpha = 0.98f * k),
                LondonPalette.GoldPreviewCore.copy(alpha = 0.98f * pulse * k)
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

    // Sparkling star motes travelling along the line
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
 * Dazzling 640ms multi-stage shiny line-clear celebration effect (zero text over cells):
 * 1. Incandescent diamond-white + champagne-gold ignition flash (t = 0f..0.24f)
 * 2. Twin-wave sweeping plasma ribbons + pearl-gold edge rails (t = 0f..0.75f)
 * 3. Double-ring cross-clear shockwaves + rotating 8-ray starburst (t = 0f..0.78f)
 * 4. Crystal-flash domino pop + per-cell 4-point diamond glints (t = 0f..0.55f)
 * 5. 5 glinting jewel shards + 4 twinkling 4-point star sparkles per cleared cell (t = 0.10f..1.0f)
 */
fun DrawScope.drawLineClearBurst(
    cellSize: Float,
    boardSize: Int,
    clearingRows: Set<Int>,
    clearingCols: Set<Int>,
    clearedCellColors: Map<GridPos, BlockColor>,
    progress: Float,
    shimmerPhase: Float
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
                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.52f * flashAlpha),
                        Color.White.copy(alpha = 0.92f * flashAlpha),
                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.52f * flashAlpha)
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
                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.52f * flashAlpha),
                        Color.White.copy(alpha = 0.92f * flashAlpha),
                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.52f * flashAlpha)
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
                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.80f * beamFade),
                        LondonPalette.GoldPreviewCore.copy(alpha = 0.98f * beamFade),
                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.80f * beamFade),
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
            // White-hot inner core
            drawRoundRect(
                color = Color.White.copy(alpha = 0.96f * beamFade),
                topLeft = Offset(left, cy - coreH / 2f),
                size = Size(width, coreH),
                cornerRadius = CornerRadius(coreH * 0.5f, coreH * 0.5f),
                blendMode = BlendMode.Plus
            )
            // Shimmering pearl-gold edge rails
            val railStroke = (2.4f * beamFade).coerceAtLeast(0.8f)
            drawLine(
                color = LondonPalette.GoldPreviewCore.copy(alpha = 0.88f * beamFade),
                start = Offset(left, top + 2f),
                end = Offset(left + width, top + 2f),
                strokeWidth = railStroke,
                blendMode = BlendMode.Plus
            )
            drawLine(
                color = LondonPalette.GoldPreviewCore.copy(alpha = 0.88f * beamFade),
                start = Offset(left, top + cellSize - 2f),
                end = Offset(left + width, top + cellSize - 2f),
                strokeWidth = railStroke,
                blendMode = BlendMode.Plus
            )
            // Twin racing specular wave crests outward from center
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
                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.80f * beamFade),
                        LondonPalette.GoldPreviewCore.copy(alpha = 0.98f * beamFade),
                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.80f * beamFade),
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
                color = LondonPalette.GoldPreviewCore.copy(alpha = 0.88f * beamFade),
                start = Offset(leftCol + 2f, top),
                end = Offset(leftCol + 2f, top + height),
                strokeWidth = railStroke,
                blendMode = BlendMode.Plus
            )
            drawLine(
                color = LondonPalette.GoldPreviewCore.copy(alpha = 0.88f * beamFade),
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
                // Outer champagne-gold shockwave ring
                drawCircle(
                    color = LondonPalette.GoldPreviewGlow.copy(alpha = 0.88f * fade),
                    radius = cellSize * (0.35f + 1.95f * itProgress),
                    center = Offset(ix, iy),
                    style = Stroke(width = (cellSize * 0.16f * fade).coerceAtLeast(1.5f)),
                    blendMode = BlendMode.Plus
                )
                // Inner white-hot shockwave ring
                drawCircle(
                    color = Color.White.copy(alpha = 0.96f * fade),
                    radius = cellSize * (0.18f + 1.15f * itProgress),
                    center = Offset(ix, iy),
                    style = Stroke(width = (cellSize * 0.09f * fade).coerceAtLeast(1.2f)),
                    blendMode = BlendMode.Plus
                )
                // Rotating 8-ray starburst flare (two overlaid 4-point stars offset by 45°)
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
                    color = LondonPalette.GoldPreviewCore,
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
            val style = LondonPalette.styleFor(blockColor)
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
                    withShadow = false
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

            // Flashing 4-point diamond star glint directly on each popping tile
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
            val style = LondonPalette.styleFor(blockColor)
            val shardAlpha = (1f - st * st).coerceIn(0f, 1f)
            val sizeScale = (1f - 0.58f * st).coerceAtLeast(0.28f)

            // 5 glinting tinted jewel shards with additive specular edges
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
                    val diamond = Path().apply {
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

            // 4 twinkling 4-point star sparkles with warm additive glow halos
            for (j in 0 until 4) {
                val sparkAngle = ((hash * 0.7 + j * (PI / 2.0) + shimmerPhase * 0.35) % (2.0 * PI))
                val sparkSpeed = cellSize * (1.15f + j * 0.55f)
                val mx = cx + (cos(sparkAngle) * sparkSpeed * st).toFloat()
                val my = cy + (sin(sparkAngle) * sparkSpeed * st).toFloat() + gravity * st * st * 0.22f
                val twinkle = 0.45f + 0.55f * ((sin(t * 18f + hash + j * 2.3f) + 1f) * 0.5f).toFloat()
                val haloR = (cellSize * (0.11f + (j % 2) * 0.04f) * (1f - st * 0.45f)).coerceAtLeast(2.2f)

                drawCircle(
                    color = LondonPalette.GoldPreviewCore.copy(alpha = 0.55f * shardAlpha * twinkle),
                    radius = haloR * 1.8f,
                    center = Offset(mx, my),
                    blendMode = BlendMode.Plus
                )
                drawFourPointStar(
                    center = Offset(mx, my),
                    outerRadius = haloR * 1.9f,
                    color = if (j % 2 == 0) Color.White else LondonPalette.GoldPreviewCore,
                    alpha = 0.96f * shardAlpha * twinkle,
                    rotationDeg = (hash * 13 + j * 45) + st * 90f
                )
            }
        }
    }
}
