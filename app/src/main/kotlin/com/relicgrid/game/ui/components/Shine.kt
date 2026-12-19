package com.relicgrid.game.ui.components

import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/**
 * Continuously looping 0 → 1 phase used to drive shimmer / sheen animations.
 */
@Composable
fun rememberLoopingPhase(
    durationMillis: Int,
    label: String,
    easing: Easing = LinearEasing
): Float {
    val transition = rememberInfiniteTransition(label = label)
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis, easing = easing),
            repeatMode = RepeatMode.Restart
        ),
        label = label
    )
    return phase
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
