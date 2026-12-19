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
 * Draws a recessed dark board slot with subtle antique geometric corner etchings
 * matching docs/mockups/03_gameplay_london.jpg.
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
        color = LondonPalette.EmptyCellBorder.copy(alpha = 0.62f),
        topLeft = Offset(x, y),
        size = Size(cellSize, cellSize),
        cornerRadius = corner,
        style = Stroke(width = 1.2f)
    )

    // Subtle recessed inner diamond etching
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
        color = LondonPalette.BrassMid.copy(alpha = 0.20f),
        style = Stroke(width = 1f)
    )
}

/**
 * Draws a rich 4-facet chamfered 3D gem block with drop shadow, radial inner jewel glow,
 * and crisp top-left specular gleam.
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
            color = Color.Black.copy(alpha = 0.42f * alpha),
            topLeft = Offset(x + s * 0.04f, y + s * 0.08f),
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
    drawPath(topFacet, color = style.lightFacet.copy(alpha = 0.92f * alpha))

    // Left medium-bright bevel facet
    val leftFacet = Path().apply {
        moveTo(x, y)
        lineTo(x + bevel, y + bevel)
        lineTo(x + bevel, y + s - bevel)
        lineTo(x, y + s)
        close()
    }
    drawPath(leftFacet, color = style.lightFacet.copy(alpha = 0.56f * alpha))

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
    drawPath(bottomFacet, color = style.borderColor.copy(alpha = 0.88f * alpha))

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
            radius = faceSize * 0.92f
        ),
        topLeft = Offset(fx, fy),
        size = Size(faceSize, faceSize)
    )

    // Soft glossy diagonal sheen across top-left corner of jewel face
    val gloss = Path().apply {
        moveTo(fx, fy)
        lineTo(fx + faceSize * 0.82f, fy)
        lineTo(fx, fy + faceSize * 0.62f)
        close()
    }
    drawPath(
        path = gloss,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.28f * alpha),
                Color.White.copy(alpha = 0f)
            ),
            start = Offset(fx, fy),
            end = Offset(fx + faceSize * 0.55f, fy + faceSize * 0.55f)
        )
    )

    // Crisp rim outline
    drawRoundRect(
        color = style.borderColor.copy(alpha = 0.85f * alpha),
        topLeft = Offset(x, y),
        size = Size(s, s),
        cornerRadius = corner,
        style = Stroke(width = 1.5f)
    )

    // Subtle top specular glint line
    drawLine(
        color = Color.White.copy(alpha = 0.5f * alpha),
        start = Offset(x + bevel * 0.8f, y + s * 0.06f),
        end = Offset(x + s * 0.72f, y + s * 0.06f),
        strokeWidth = (s * 0.032f).coerceAtLeast(1.2f)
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
    val pulse = 0.72f + 0.28f * sin(shimmerPhase * 2f * PI).toFloat()

    // Soft outer additive glow
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                LondonPalette.GoldPreviewGlow.copy(alpha = 0.34f * pulse * k),
                LondonPalette.GoldPreviewCore.copy(alpha = 0.22f * pulse * k),
                LondonPalette.GoldPreviewGlow.copy(alpha = 0.34f * pulse * k)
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
                LondonPalette.GoldPreviewCore.copy(alpha = 0.95f * pulse * k),
                LondonPalette.GoldPreviewGlow.copy(alpha = 0.95f * k),
                LondonPalette.GoldPreviewCore.copy(alpha = 0.95f * pulse * k)
            ),
            start = rect.topLeft,
            end = rect.bottomRight
        ),
        topLeft = rect.topLeft,
        size = rect.size,
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(width = 4.2f),
        blendMode = BlendMode.Plus
    )

    // Sparkling star motes travelling along the line
    val sparkCount = 6
    val horizontal = rect.width >= rect.height
    for (i in 0 until sparkCount) {
        val t = ((shimmerPhase + i * (1f / sparkCount)) % 1f)
        val sx = if (horizontal) rect.left + rect.width * t else rect.left + rect.width * (0.2f + 0.6f * ((i * 37 % 10) / 10f))
        val sy = if (horizontal) rect.top + rect.height * (0.2f + 0.6f * ((i * 53 % 10) / 10f)) else rect.top + rect.height * t
        val r = 2.5f + 2.5f * sin((t * PI)).toFloat()
        drawCircle(
            color = Color.White.copy(alpha = 0.85f * sin((t * PI)).toFloat() * k),
            radius = r,
            center = Offset(sx, sy),
            blendMode = BlendMode.Plus
        )
    }
}

/**
 * Multi-stage tactile line-clear celebration effect:
 * 1. Sweeping golden plasma energy ribbons along each cleared row/column
 * 2. Expanding additive starburst shockwaves at row×column intersections
 * 3. Domino-staggered gem supercharge, scale-pop, and twist-dissolve
 * 4. Tinted faceted jewel shards + white-gold sparkles bursting with gravity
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

    // 1. Sweeping golden energy ribbons (t = 0f..0.68f)
    if (t < 0.68f) {
        val rt = (t / 0.68f).coerceIn(0f, 1f)
        val sweep = (1f - (1f - rt) * (1f - rt)).coerceIn(0f, 1f)
        val beamFade = (1f - rt * rt).coerceIn(0f, 1f)
        val halfSpan = (boardSpan * 0.52f) * sweep
        val center = boardSpan / 2f

        for (row in clearingRows) {
            val top = row * cellSize
            val cy = top + cellSize / 2f
            val ribbonH = cellSize * (0.94f - 0.55f * rt)
            val coreH = cellSize * (0.34f - 0.22f * rt)
            val left = (center - halfSpan).coerceAtLeast(0f)
            val width = (halfSpan * 2f).coerceAtMost(boardSpan - left)

            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.72f * beamFade),
                        LondonPalette.GoldPreviewCore.copy(alpha = 0.92f * beamFade),
                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.72f * beamFade),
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
                color = Color.White.copy(alpha = 0.92f * beamFade),
                topLeft = Offset(left, cy - coreH / 2f),
                size = Size(width, coreH),
                cornerRadius = CornerRadius(coreH * 0.5f, coreH * 0.5f),
                blendMode = BlendMode.Plus
            )
        }

        for (col in clearingCols) {
            val cx = col * cellSize + cellSize / 2f
            val ribbonW = cellSize * (0.94f - 0.55f * rt)
            val coreW = cellSize * (0.34f - 0.22f * rt)
            val top = (center - halfSpan).coerceAtLeast(0f)
            val height = (halfSpan * 2f).coerceAtMost(boardSpan - top)

            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        Color.Transparent,
                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.72f * beamFade),
                        LondonPalette.GoldPreviewCore.copy(alpha = 0.92f * beamFade),
                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.72f * beamFade),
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
                color = Color.White.copy(alpha = 0.92f * beamFade),
                topLeft = Offset(cx - coreW / 2f, top),
                size = Size(coreW, height),
                cornerRadius = CornerRadius(coreW * 0.5f, coreW * 0.5f),
                blendMode = BlendMode.Plus
            )
        }
    }

    // 2. Cross-clear intersection starbursts & expanding shockwave rings (t = 0f..0.72f)
    if (t < 0.72f && clearingRows.isNotEmpty() && clearingCols.isNotEmpty()) {
        val itProgress = (t / 0.72f).coerceIn(0f, 1f)
        val fade = (1f - itProgress).coerceIn(0f, 1f)
        for (row in clearingRows) {
            for (col in clearingCols) {
                val ix = (col + 0.5f) * cellSize
                val iy = (row + 0.5f) * cellSize
                val ringRadius = cellSize * (0.28f + 1.55f * itProgress)
                drawCircle(
                    color = LondonPalette.GoldPreviewCore.copy(alpha = 0.88f * fade),
                    radius = ringRadius,
                    center = Offset(ix, iy),
                    style = Stroke(width = (cellSize * 0.14f * fade).coerceAtLeast(1.5f)),
                    blendMode = BlendMode.Plus
                )
                val flareLen = cellSize * (0.55f + 1.35f * sin(itProgress * PI).toFloat())
                val flareW = cellSize * 0.18f * fade
                val star = Path().apply {
                    moveTo(ix, iy - flareLen)
                    lineTo(ix + flareW, iy - flareW)
                    lineTo(ix + flareLen, iy)
                    lineTo(ix + flareW, iy + flareW)
                    lineTo(ix, iy + flareLen)
                    lineTo(ix - flareW, iy + flareW)
                    lineTo(ix - flareLen, iy)
                    lineTo(ix - flareW, iy - flareW)
                    close()
                }
                drawPath(
                    path = star,
                    color = Color.White.copy(alpha = 0.92f * fade),
                    blendMode = BlendMode.Plus
                )
            }
        }
    }

    // 3. Domino-staggered gem supercharge & pop-dissolve (t = 0f..0.52f)
    if (t < 0.54f) {
        for ((pos, blockColor) in clearedCellColors) {
            val delay = ((pos.row + pos.col) % 8) * 0.022f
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
                gemScale = 1f + 0.15f * p
                gemAlpha = 1f
                gemRotation = 0f
                flashSheen = 0.75f * p
            } else {
                val p = (lt - 0.32f) / 0.68f
                gemScale = (1.15f - 1.03f * p).coerceAtLeast(0.12f)
                gemAlpha = (1f - p * p).coerceIn(0f, 1f)
                gemRotation = rotDir * 16f * p
                flashSheen = 0.55f * (1f - p)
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
                    val pad = cellSize * 0.06f
                    drawRoundRect(
                        color = LondonPalette.GoldPreviewCore.copy(alpha = flashSheen * gemAlpha),
                        topLeft = Offset(pos.col * cellSize + pad, pos.row * cellSize + pad),
                        size = Size(cellSize - pad * 2f, cellSize - pad * 2f),
                        cornerRadius = CornerRadius(cellSize * 0.14f, cellSize * 0.14f),
                        blendMode = BlendMode.Plus
                    )
                }
            }
        }
    }

    // 4. Faceted jewel shards & additive golden sparkles bursting outward (t = 0.12f..1f)
    if (t > 0.10f) {
        val gravity = cellSize * 2.15f
        for ((pos, blockColor) in clearedCellColors) {
            val hash = (pos.row * 31 + pos.col * 17 + 7)
            val delay = 0.12f + ((pos.row + pos.col) % 8) * 0.015f
            val st = ((t - delay) / (1f - delay)).coerceIn(0f, 1f)
            if (st <= 0.001f || st >= 0.999f) continue

            val cx = (pos.col + 0.5f) * cellSize
            val cy = (pos.row + 0.5f) * cellSize
            val style = LondonPalette.styleFor(blockColor)
            val shardAlpha = (1f - st * st).coerceIn(0f, 1f)
            val sizeScale = (1f - 0.65f * st).coerceAtLeast(0.25f)

            // 4 tinted jewel diamond shards
            for (i in 0 until 4) {
                val baseAngle = (i * (PI / 2.0)) + ((hash % 11) * 0.14) + ((i * 7 + hash) % 5) * 0.08
                val speed = cellSize * (1.25f + (((hash + i * 13) % 7) * 0.22f))
                val sx = cx + (cos(baseAngle) * speed * st).toFloat()
                val sy = cy + (sin(baseAngle) * speed * st).toFloat() + gravity * st * st * 0.55f
                val shardR = cellSize * 0.14f * sizeScale
                val spin = ((hash + i * 29) % 360) + (if (i % 2 == 0) 1f else -1f) * 210f * st
                val shardColor = if (i % 2 == 0) style.lightFacet else style.innerGlow

                withTransform({
                    rotate(degrees = spin, pivot = Offset(sx, sy))
                }) {
                    val diamond = Path().apply {
                        moveTo(sx, sy - shardR * 1.2f)
                        lineTo(sx + shardR * 0.8f, sy)
                        lineTo(sx, sy + shardR * 1.2f)
                        lineTo(sx - shardR * 0.8f, sy)
                        close()
                    }
                    drawPath(path = diamond, color = shardColor.copy(alpha = shardAlpha))
                    drawPath(
                        path = diamond,
                        color = Color.White.copy(alpha = 0.55f * shardAlpha),
                        style = Stroke(width = 1f)
                    )
                }
            }

            // 2 white-gold additive spark motes
            for (j in 0 until 2) {
                val sparkAngle = ((hash * 0.7 + j * 2.8 + shimmerPhase * 0.4) % (2.0 * PI))
                val sparkSpeed = cellSize * (1.6f + j * 0.75f)
                val mx = cx + (cos(sparkAngle) * sparkSpeed * st).toFloat()
                val my = cy + (sin(sparkAngle) * sparkSpeed * st).toFloat() + gravity * st * st * 0.25f
                val mr = (cellSize * (0.065f + (j * 0.02f)) * (1f - st * 0.5f)).coerceAtLeast(1.6f)
                drawCircle(
                    color = LondonPalette.GoldPreviewCore.copy(alpha = 0.92f * shardAlpha),
                    radius = mr * 1.55f,
                    center = Offset(mx, my),
                    blendMode = BlendMode.Plus
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.95f * shardAlpha),
                    radius = mr,
                    center = Offset(mx, my),
                    blendMode = BlendMode.Plus
                )
            }
        }
    }
}
