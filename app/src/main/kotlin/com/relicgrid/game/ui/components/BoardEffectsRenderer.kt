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
import com.relicgrid.game.ui.theme.CityThemes
import com.relicgrid.game.ui.theme.CityVisualTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val STARLIGHT_BORDER_STROKE = Stroke(width = 1.8f)
private val EMBER_BORDER_STROKE = Stroke(width = 2.0f)
private val EMBER_DIAMOND_STROKE = Stroke(width = 1.6f)
private val SPOTLIGHT_RING_STROKE = Stroke(width = 1.9f)
private val BONUS_ROW_BORDER_STROKE = Stroke(width = 2.6f)
private val CLEAR_BEAM_BORDER_STROKE = Stroke(width = 4.4f)
private val SHARD_GLINT_STROKE = Stroke(width = 1.2f)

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
        style = STARLIGHT_BORDER_STROKE,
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
            colors = listOf(
                Color(0xFFFFB247).copy(alpha = 0.56f * pulse),
                Color(0xFFFF5E26).copy(alpha = 0.24f * pulse),
                Color.Transparent
            ),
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
        style = EMBER_BORDER_STROKE,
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
    drawPath(diamond, color = theme.previewCore.copy(alpha = 0.92f), style = EMBER_DIAMOND_STROKE, blendMode = BlendMode.Plus)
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
            colors = listOf(
                Color(0xFFFFE585).copy(alpha = 0.56f * pulse),
                Color(0xFFFF8F2B).copy(alpha = 0.24f * pulse),
                Color.Transparent
            ),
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
    drawCircle(
        color = Color.White.copy(alpha = 0.92f * pulse),
        radius = size * 0.08f,
        center = Offset(cx, cy - size * 0.04f),
        blendMode = BlendMode.Plus
    )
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
            colors = listOf(
                Color(0xFFFFF6CC).copy(alpha = 0.56f * pulse),
                Color(0xFFFFB3E6).copy(alpha = 0.22f * pulse),
                Color.Transparent
            ),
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
        style = SPOTLIGHT_RING_STROKE,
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
        style = BONUS_ROW_BORDER_STROKE,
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
        style = CLEAR_BEAM_BORDER_STROKE,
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
        val railStroke = (2.4f * beamFade).coerceAtLeast(0.8f)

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
            val leftFlareX = (center - waveTravel).coerceIn(0f, boardSpan)
            val rightFlareX = (center + waveTravel).coerceIn(0f, boardSpan)
            drawFourPointStar(
                center = Offset(leftFlareX, cy),
                outerRadius = cellSize * 0.62f * beamFade,
                color = Color.White,
                alpha = 0.95f * beamFade
            )
            drawFourPointStar(
                center = Offset(rightFlareX, cy),
                outerRadius = cellSize * 0.62f * beamFade,
                color = Color.White,
                alpha = 0.95f * beamFade
            )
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
            val topFlareY = (center - waveTravel).coerceIn(0f, boardSpan)
            val bottomFlareY = (center + waveTravel).coerceIn(0f, boardSpan)
            drawFourPointStar(
                center = Offset(cx, topFlareY),
                outerRadius = cellSize * 0.62f * beamFade,
                color = Color.White,
                alpha = 0.95f * beamFade
            )
            drawFourPointStar(
                center = Offset(cx, bottomFlareY),
                outerRadius = cellSize * 0.62f * beamFade,
                color = Color.White,
                alpha = 0.95f * beamFade
            )
        }
    }

    // 3. Double-ring cross-clear shockwaves & rotating 8-ray starburst (t = 0f..0.78f)
    if (t < 0.78f && clearingRows.isNotEmpty() && clearingCols.isNotEmpty()) {
        val itProgress = (t / 0.78f).coerceIn(0f, 1f)
        val fade = (1f - itProgress).coerceIn(0f, 1f)
        val outerRingStroke = Stroke(width = (cellSize * 0.16f * fade).coerceAtLeast(1.5f))
        val innerRingStroke = Stroke(width = (cellSize * 0.09f * fade).coerceAtLeast(1.2f))
        for (row in clearingRows) {
            for (col in clearingCols) {
                val ix = (col + 0.5f) * cellSize
                val iy = (row + 0.5f) * cellSize
                drawCircle(
                    color = theme.previewGlow.copy(alpha = 0.88f * fade),
                    radius = cellSize * (0.35f + 1.95f * itProgress),
                    center = Offset(ix, iy),
                    style = outerRingStroke,
                    blendMode = BlendMode.Plus
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.96f * fade),
                    radius = cellSize * (0.18f + 1.15f * itProgress),
                    center = Offset(ix, iy),
                    style = innerRingStroke,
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
                        style = SHARD_GLINT_STROKE,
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
