package com.relicgrid.game.ui.components

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp

/**
 * Continuously looping 0 → 1 [State] used to drive shimmer / particle animations.
 * Reading `.value` only inside Draw / Layout scopes (Canvas, drawBehind, drawWithContent,
 * graphicsLayer) completely skips Composition on every animation frame.
 */
@Composable
fun rememberLoopingPhaseState(
    durationMillis: Int,
    label: String,
    easing: Easing = LinearEasing
): State<Float> {
    val transition = rememberInfiniteTransition(label = label)
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = easing),
            repeatMode = RepeatMode.Restart
        ),
        label = label
    )
}

/**
 * Draws an animated shimmering metallic border strictly in the Draw phase so parent composables
 * do not recompose 60–120 times per second.
 */
fun Modifier.drawShimmerBorder(
    phaseState: State<Float>,
    colors: List<Color>,
    width: Dp,
    cornerRadius: Dp,
    travelPx: Float = 900f,
    gradientEndY: Float = 280f
): Modifier = drawWithContent {
    drawContent()
    val strokePx = width.toPx()
    val halfStroke = strokePx / 2f
    val radiusPx = (cornerRadius.toPx() - halfStroke).coerceAtLeast(0f)
    val phase = phaseState.value
    drawRoundRect(
        brush = Brush.linearGradient(
            colors = colors,
            start = Offset(phase * travelPx - 220f, 0f),
            end = Offset(phase * travelPx + 200f, gradientEndY)
        ),
        topLeft = Offset(halfStroke, halfStroke),
        size = Size(
            (size.width - strokePx).coerceAtLeast(0f),
            (size.height - strokePx).coerceAtLeast(0f)
        ),
        cornerRadius = CornerRadius(radiusPx, radiusPx),
        style = Stroke(width = strokePx)
    )
}

/**
 * Additive diagonal specular highlight that sweeps left → right across the draw area as [phase]
 * goes 0 → 1. [overshoot] (fraction of width) lets the band fully enter and leave the surface.
 */
fun DrawScope.drawSpecularSweep(
    phase: Float,
    alpha: Float,
    halfWidth: Float,
    overshoot: Float = 0.4f
) {
    val sx = (phase * (1f + 2f * overshoot) - overshoot) * size.width
    drawRect(
        brush = Brush.linearGradient(
            colors = listOf(Color.Transparent, Color.White.copy(alpha = alpha), Color.Transparent),
            start = Offset(sx - halfWidth, 0f),
            end = Offset(sx + halfWidth, size.height)
        ),
        blendMode = BlendMode.Plus
    )
}

/**
 * Cached immutable backdrop ColorFilters shared across screens to avoid reallocating
 * 20-float ColorMatrix buffers during recomposition.
 */
internal object SharedBackdropFilters {
    val LuminousGameplay: ColorFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                1.18f, 0f, 0f, 0f, 22f,
                0f, 1.15f, 0f, 0f, 18f,
                0f, 0f, 1.14f, 0f, 14f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )

    val LuminousHome: ColorFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                1.18f, 0f, 0f, 0f, 22f,
                0f, 1.15f, 0f, 0f, 18f,
                0f, 0f, 1.14f, 0f, 16f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )

    val RelicDraftBackdrop: ColorFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                1.14f, 0f, 0f, 0f, 18f,
                0f, 1.12f, 0f, 0f, 14f,
                0f, 0f, 1.12f, 0f, 12f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )
}
