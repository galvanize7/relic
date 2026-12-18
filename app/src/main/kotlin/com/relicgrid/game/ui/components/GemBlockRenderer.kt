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
import com.relicgrid.game.ui.theme.GemBlockStyle
import com.relicgrid.game.ui.theme.LondonPalette
import kotlin.math.PI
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
        color = LondonPalette.EmptyCellBorder.copy(alpha = 0.52f),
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
        color = LondonPalette.BrassMid.copy(alpha = 0.11f),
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
fun DrawScope.drawGoldenClearBeam(rect: Rect, shimmerPhase: Float) {
    val pulse = 0.72f + 0.28f * sin(shimmerPhase * 2f * PI).toFloat()

    // Soft outer additive glow
    drawRoundRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                LondonPalette.GoldPreviewGlow.copy(alpha = 0.34f * pulse),
                LondonPalette.GoldPreviewCore.copy(alpha = 0.22f * pulse),
                LondonPalette.GoldPreviewGlow.copy(alpha = 0.34f * pulse)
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
                LondonPalette.GoldPreviewCore.copy(alpha = 0.95f * pulse),
                LondonPalette.GoldPreviewGlow.copy(alpha = 0.95f),
                LondonPalette.GoldPreviewCore.copy(alpha = 0.95f * pulse)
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
            color = Color.White.copy(alpha = 0.85f * sin((t * PI)).toFloat()),
            radius = r,
            center = Offset(sx, sy),
            blendMode = BlendMode.Plus
        )
    }
}
