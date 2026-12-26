package com.relicgrid.game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.relicgrid.game.ui.theme.BlockRenderStyle
import com.relicgrid.game.ui.theme.CityThemes
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val GATE_COL_X = floatArrayOf(-0.74f, -0.37f, 0f, 0.37f, 0.74f)
private val LOTUS_DIRS = intArrayOf(-1, 1)
private val MASK_CROWN_DX = floatArrayOf(-0.34f, 0f, 0.34f)

/**
 * Draws a crisp, luminous embossed city emblem centered on a 3D crystal gem block face.
 * Renders a soft recessed drop shadow first, then a bright pearlescent ivory-gold silhouette
 * so every city's icon pops clearly across crimson, sapphire, gold, and emerald blocks.
 */
internal fun DrawScope.drawCityBlockEmblem(
    center: Offset,
    faceSize: Float,
    style: BlockRenderStyle,
    alpha: Float
) {
    if (style == BlockRenderStyle.GEM || style == BlockRenderStyle.PENGUIN) return
    val r = faceSize * 0.42f
    val shadowOffset = Offset(faceSize * 0.03f, faceSize * 0.045f)
    val shadowColor = Color(0xFF10131F).copy(alpha = 0.34f * alpha)
    val fillColor = Color(0xFFFFFCEB).copy(alpha = 0.90f * alpha)

    drawEmblemShape(center + shadowOffset, r, style, shadowColor, isShadow = true, alpha = alpha)
    drawEmblemShape(center, r, style, fillColor, isShadow = false, alpha = alpha)
}

private fun DrawScope.drawEmblemShape(
    c: Offset,
    r: Float,
    style: BlockRenderStyle,
    color: Color,
    isShadow: Boolean,
    alpha: Float
) {
    val cx = c.x
    val cy = c.y
    val strokeW = (r * 0.16f).coerceAtLeast(1.1f)

    when (style) {
        BlockRenderStyle.CROWN -> {
            // London: Royal Victorian Crown
            val p = DrawScratchPaths.use(2) {
                moveTo(cx - r * 0.85f, cy + r * 0.55f)
                lineTo(cx - r * 0.95f, cy - r * 0.35f)
                lineTo(cx - r * 0.40f, cy + r * 0.05f)
                lineTo(cx, cy - r * 0.65f)
                lineTo(cx + r * 0.40f, cy + r * 0.05f)
                lineTo(cx + r * 0.95f, cy - r * 0.35f)
                lineTo(cx + r * 0.85f, cy + r * 0.55f)
                close()
            }
            drawPath(p, color = color)
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.85f, cy + r * 0.62f),
                size = Size(r * 1.70f, r * 0.22f),
                cornerRadius = CornerRadius(r * 0.1f, r * 0.1f)
            )
            drawCircle(color, radius = r * 0.13f, center = Offset(cx, cy - r * 0.78f))
        }

        BlockRenderStyle.EIFFEL -> {
            // Paris: Iconic Eiffel Tower
            val tower = DrawScratchPaths.use(2) {
                moveTo(cx, cy - r * 0.98f)
                lineTo(cx + r * 0.16f, cy - r * 0.20f)
                quadraticTo(cx + r * 0.36f, cy + r * 0.45f, cx + r * 0.78f, cy + r * 0.88f)
                lineTo(cx + r * 0.40f, cy + r * 0.88f)
                quadraticTo(cx, cy + r * 0.30f, cx - r * 0.40f, cy + r * 0.88f)
                lineTo(cx - r * 0.78f, cy + r * 0.88f)
                quadraticTo(cx - r * 0.36f, cy + r * 0.45f, cx - r * 0.16f, cy - r * 0.20f)
                close()
            }
            drawPath(tower, color = color)
            drawLine(color, Offset(cx - r * 0.42f, cy + r * 0.28f), Offset(cx + r * 0.42f, cy + r * 0.28f), strokeW * 1.1f)
            drawLine(color, Offset(cx - r * 0.26f, cy - r * 0.15f), Offset(cx + r * 0.26f, cy - r * 0.15f), strokeW)
        }

        BlockRenderStyle.GATE -> {
            // Berlin: Brandenburg Gate
            drawRect(color, Offset(cx - r * 0.92f, cy - r * 0.46f), Size(r * 1.84f, r * 0.24f))
            drawRect(color, Offset(cx - r * 0.50f, cy - r * 0.74f), Size(r * 1.00f, r * 0.24f))
            drawCircle(color, radius = r * 0.16f, center = Offset(cx, cy - r * 0.82f))
            for (fx in GATE_COL_X) {
                drawRect(color, Offset(cx + r * fx - r * 0.10f, cy - r * 0.22f), Size(r * 0.20f, r * 0.94f))
            }
            drawRect(color, Offset(cx - r * 0.95f, cy + r * 0.70f), Size(r * 1.90f, r * 0.18f))
        }

        BlockRenderStyle.SHIELD -> {
            // Warsaw: Royal Crest Shield with Star
            val shield = DrawScratchPaths.use(2) {
                moveTo(cx, cy - r * 0.92f)
                lineTo(cx + r * 0.78f, cy - r * 0.62f)
                lineTo(cx + r * 0.68f, cy + r * 0.18f)
                quadraticTo(cx + r * 0.42f, cy + r * 0.72f, cx, cy + r * 0.95f)
                quadraticTo(cx - r * 0.42f, cy + r * 0.72f, cx - r * 0.68f, cy + r * 0.18f)
                lineTo(cx - r * 0.78f, cy - r * 0.62f)
                close()
            }
            drawPath(shield, color = color, style = Stroke(width = strokeW * 1.35f))
            val inner = DrawScratchPaths.use(2) {
                moveTo(cx, cy - r * 0.50f)
                lineTo(cx + r * 0.42f, cy)
                lineTo(cx, cy + r * 0.50f)
                lineTo(cx - r * 0.42f, cy)
                close()
            }
            drawPath(inner, color = color)
        }

        BlockRenderStyle.TULIP -> {
            // Istanbul: Ottoman Tulip Blossom
            val tulip = DrawScratchPaths.use(2) {
                moveTo(cx, cy + r * 0.56f)
                cubicTo(cx - r * 0.82f, cy + r * 0.46f, cx - r * 0.85f, cy - r * 0.36f, cx - r * 0.56f, cy - r * 0.74f)
                quadraticTo(cx - r * 0.26f, cy - r * 0.44f, cx - r * 0.16f, cy - r * 0.22f)
                quadraticTo(cx - r * 0.08f, cy - r * 0.72f, cx, cy - r * 0.94f)
                quadraticTo(cx + r * 0.08f, cy - r * 0.72f, cx + r * 0.16f, cy - r * 0.22f)
                quadraticTo(cx + r * 0.26f, cy - r * 0.44f, cx + r * 0.56f, cy - r * 0.74f)
                cubicTo(cx + r * 0.85f, cy - r * 0.36f, cx + r * 0.82f, cy + r * 0.46f, cx, cy + r * 0.56f)
                close()
            }
            drawPath(tulip, color = color)
            drawLine(color, Offset(cx, cy + r * 0.50f), Offset(cx, cy + r * 0.92f), strokeW * 1.15f, cap = StrokeCap.Round)
        }

        BlockRenderStyle.FLAME -> {
            // Baku: Dynamic 3-tongue licking fire flame with carved inner core (clearly fire, never egg)
            val outer = DrawScratchPaths.use(2) {
                moveTo(cx, cy + r * 0.90f)
                // Left lower belly curving out to sharp left flame tongue
                cubicTo(cx - r * 0.72f, cy + r * 0.86f, cx - r * 0.96f, cy + r * 0.24f, cx - r * 0.66f, cy - r * 0.38f)
                // Dip inward from left tongue into notch before central peak
                quadraticTo(cx - r * 0.50f, cy - r * 0.08f, cx - r * 0.34f, cy - r * 0.14f)
                // Tall sweeping S-curved central flame peak
                cubicTo(cx - r * 0.44f, cy - r * 0.56f, cx - r * 0.12f, cy - r * 0.82f, cx + r * 0.10f, cy - r * 0.98f)
                // Right flank of central flame curling down to right notch
                cubicTo(cx + r * 0.04f, cy - r * 0.64f, cx + r * 0.30f, cy - r * 0.46f, cx + r * 0.34f, cy - r * 0.16f)
                // Lively right side-tongue flaring upward
                quadraticTo(cx + r * 0.56f, cy - r * 0.34f, cx + r * 0.70f, cy - r * 0.56f)
                // Right lower belly curving smoothly back to base
                cubicTo(cx + r * 0.96f, cy - r * 0.02f, cx + r * 0.76f, cy + r * 0.84f, cx, cy + r * 0.90f)
                close()
            }
            drawPath(outer, color = color)

            if (!isShadow) {
                // Carved contrasting inner flame cutout so the fire reads crisply at any size
                val innerCutout = DrawScratchPaths.use(3) {
                    moveTo(cx, cy + r * 0.76f)
                    cubicTo(cx - r * 0.38f, cy + r * 0.72f, cx - r * 0.44f, cy + r * 0.28f, cx - r * 0.08f, cy - r * 0.14f)
                    quadraticTo(cx - r * 0.02f, cy + r * 0.12f, cx + r * 0.14f, cy + r * 0.04f)
                    cubicTo(cx + r * 0.42f, cy + r * 0.32f, cx + r * 0.36f, cy + r * 0.72f, cx, cy + r * 0.76f)
                    close()
                }
                drawPath(innerCutout, color = Color(0xFF4A180B).copy(alpha = 0.52f * alpha))
            }
        }

        BlockRenderStyle.LOTUS -> {
            // New Delhi: Blooming Diwali Lotus
            val centerPetal = DrawScratchPaths.use(2) {
                moveTo(cx, cy - r * 0.88f)
                quadraticTo(cx + r * 0.42f, cy - r * 0.10f, cx, cy + r * 0.58f)
                quadraticTo(cx - r * 0.42f, cy - r * 0.10f, cx, cy - r * 0.88f)
                close()
            }
            drawPath(centerPetal, color = color)
            for (dir in LOTUS_DIRS) {
                val side = DrawScratchPaths.use(2) {
                    moveTo(cx, cy + r * 0.56f)
                    quadraticTo(cx + dir * r * 0.85f, cy + r * 0.28f, cx + dir * r * 0.78f, cy - r * 0.42f)
                    quadraticTo(cx + dir * r * 0.28f, cy - r * 0.14f, cx, cy + r * 0.56f)
                    close()
                }
                drawPath(side, color = color)
            }
            drawLine(color, Offset(cx - r * 0.70f, cy + r * 0.74f), Offset(cx + r * 0.70f, cy + r * 0.74f), strokeW * 1.15f, cap = StrokeCap.Round)
        }

        BlockRenderStyle.LANTERN -> {
            // Beijing: Imperial Palace Lantern
            drawRect(color, Offset(cx - r * 0.34f, cy - r * 0.80f), Size(r * 0.68f, r * 0.18f))
            drawOval(color, Offset(cx - r * 0.72f, cy - r * 0.60f), Size(r * 1.44f, r * 1.12f))
            drawRect(color, Offset(cx - r * 0.34f, cy + r * 0.52f), Size(r * 0.68f, r * 0.16f))
            drawLine(color, Offset(cx, cy + r * 0.68f), Offset(cx, cy + r * 0.96f), strokeW * 1.2f, cap = StrokeCap.Round)
            drawLine(color, Offset(cx - r * 0.18f, cy + r * 0.68f), Offset(cx - r * 0.22f, cy + r * 0.90f), strokeW * 0.85f, cap = StrokeCap.Round)
            drawLine(color, Offset(cx + r * 0.18f, cy + r * 0.68f), Offset(cx + r * 0.22f, cy + r * 0.90f), strokeW * 0.85f, cap = StrokeCap.Round)
        }

        BlockRenderStyle.PAGODA_STAR -> {
            // Hanoi: Graceful Tiered Pagoda Roof
            val roof1 = DrawScratchPaths.use(2) {
                moveTo(cx, cy - r * 0.90f)
                quadraticTo(cx + r * 0.38f, cy - r * 0.42f, cx + r * 0.74f, cy - r * 0.26f)
                lineTo(cx - r * 0.74f, cy - r * 0.26f)
                quadraticTo(cx - r * 0.38f, cy - r * 0.42f, cx, cy - r * 0.90f)
                close()
            }
            drawPath(roof1, color = color)
            val roof2 = DrawScratchPaths.use(2) {
                moveTo(cx - r * 0.52f, cy - r * 0.12f)
                lineTo(cx + r * 0.52f, cy - r * 0.12f)
                quadraticTo(cx + r * 0.78f, cy + r * 0.20f, cx + r * 0.92f, cy + r * 0.32f)
                lineTo(cx - r * 0.92f, cy + r * 0.32f)
                quadraticTo(cx - r * 0.78f, cy + r * 0.20f, cx - r * 0.52f, cy - r * 0.12f)
                close()
            }
            drawPath(roof2, color = color)
            drawRect(color, Offset(cx - r * 0.48f, cy + r * 0.36f), Size(r * 0.96f, r * 0.44f))
        }

        BlockRenderStyle.WAVE_FLOWER -> {
            // Bali: Tropical 5-Petal Frangipani Flower
            for (k in 0 until 5) {
                val deg = k * 72f
                withTransform({ rotate(degrees = deg, pivot = c) }) {
                    drawOval(
                        color = color,
                        topLeft = Offset(cx - r * 0.26f, cy - r * 0.88f),
                        size = Size(r * 0.52f, r * 0.74f)
                    )
                }
            }
        }

        BlockRenderStyle.PYRAMID -> {
            // Cairo: Great Pyramid & Golden Sun Disk
            drawCircle(color, radius = r * 0.25f, center = Offset(cx, cy - r * 0.62f))
            val pyr = DrawScratchPaths.use(2) {
                moveTo(cx, cy - r * 0.22f)
                lineTo(cx + r * 0.92f, cy + r * 0.78f)
                lineTo(cx - r * 0.92f, cy + r * 0.78f)
                close()
            }
            drawPath(pyr, color = color)
        }

        BlockRenderStyle.MASK -> {
            // Abuja: Royal Benin Stylized Mask Crest
            val mask = DrawScratchPaths.use(2) {
                moveTo(cx - r * 0.56f, cy - r * 0.62f)
                quadraticTo(cx, cy - r * 0.96f, cx + r * 0.56f, cy - r * 0.62f)
                lineTo(cx + r * 0.62f, cy + r * 0.16f)
                quadraticTo(cx + r * 0.42f, cy + r * 0.78f, cx, cy + r * 0.92f)
                quadraticTo(cx - r * 0.42f, cy + r * 0.78f, cx - r * 0.62f, cy + r * 0.16f)
                close()
            }
            drawPath(mask, color = color, style = Stroke(width = strokeW * 1.35f))
            // Crown pips
            for (dx in MASK_CROWN_DX) {
                drawCircle(color, radius = r * 0.11f, center = Offset(cx + r * dx, cy - r * 0.78f))
            }
            // Stylized almond eyes + bridge
            drawOval(color, Offset(cx - r * 0.40f, cy - r * 0.18f), Size(r * 0.30f, r * 0.18f))
            drawOval(color, Offset(cx + r * 0.10f, cy - r * 0.18f), Size(r * 0.30f, r * 0.18f))
            drawLine(color, Offset(cx, cy - r * 0.16f), Offset(cx, cy + r * 0.36f), strokeW * 1.0f, cap = StrokeCap.Round)
            drawLine(color, Offset(cx - r * 0.22f, cy + r * 0.54f), Offset(cx + r * 0.22f, cy + r * 0.54f), strokeW * 1.1f, cap = StrokeCap.Round)
        }

        BlockRenderStyle.LEAF -> {
            // Kinshasa: Lush Emerald Rainforest Leaf
            val leaf = DrawScratchPaths.use(2) {
                moveTo(cx + r * 0.66f, cy - r * 0.76f)
                cubicTo(cx - r * 0.65f, cy - r * 0.65f, cx - r * 0.84f, cy + r * 0.34f, cx - r * 0.28f, cy + r * 0.68f)
                cubicTo(cx + r * 0.38f, cy + r * 0.86f, cx + r * 0.86f, cy + r * 0.18f, cx + r * 0.66f, cy - r * 0.76f)
                close()
            }
            drawPath(leaf, color = color)
            drawLine(color, Offset(cx - r * 0.68f, cy + r * 0.82f), Offset(cx - r * 0.22f, cy + r * 0.44f), strokeW * 1.2f, cap = StrokeCap.Round)
        }

        BlockRenderStyle.DIAMOND -> {
            // South Africa: Radiant Faceted Kimberley Diamond
            val diamond = DrawScratchPaths.use(2) {
                moveTo(cx - r * 0.54f, cy - r * 0.64f)
                lineTo(cx + r * 0.54f, cy - r * 0.64f)
                lineTo(cx + r * 0.90f, cy - r * 0.12f)
                lineTo(cx, cy + r * 0.86f)
                lineTo(cx - r * 0.90f, cy - r * 0.12f)
                close()
            }
            drawPath(diamond, color = color, style = Stroke(width = strokeW * 1.35f))
            drawLine(color, Offset(cx - r * 0.84f, cy - r * 0.12f), Offset(cx + r * 0.84f, cy - r * 0.12f), strokeW)
            drawLine(color, Offset(cx - r * 0.34f, cy - r * 0.62f), Offset(cx, cy + r * 0.82f), strokeW * 0.85f)
            drawLine(color, Offset(cx + r * 0.34f, cy - r * 0.62f), Offset(cx, cy + r * 0.82f), strokeW * 0.85f)
        }

        BlockRenderStyle.BAOBAB -> {
            // Madagascar: Iconic Ancient Baobab Tree
            val trunk = DrawScratchPaths.use(2) {
                moveTo(cx - r * 0.34f, cy + r * 0.86f)
                quadraticTo(cx - r * 0.26f, cy + r * 0.16f, cx - r * 0.22f, cy - r * 0.26f)
                lineTo(cx + r * 0.22f, cy - r * 0.26f)
                quadraticTo(cx + r * 0.26f, cy + r * 0.16f, cx + r * 0.34f, cy + r * 0.86f)
                close()
            }
            drawPath(trunk, color = color)
            // Wide flat-topped Baobab crown clouds
            drawOval(color, Offset(cx - r * 0.88f, cy - r * 0.72f), Size(r * 0.96f, r * 0.50f))
            drawOval(color, Offset(cx - r * 0.08f, cy - r * 0.72f), Size(r * 0.96f, r * 0.50f))
            drawOval(color, Offset(cx - r * 0.54f, cy - r * 0.90f), Size(r * 1.08f, r * 0.52f))
        }

        BlockRenderStyle.OPERA_SAILS -> {
            // Sydney: Opera House Billowing Sails
            val sail1 = DrawScratchPaths.use(2) {
                moveTo(cx - r * 0.88f, cy + r * 0.58f)
                quadraticTo(cx - r * 0.58f, cy - r * 0.56f, cx - r * 0.04f, cy - r * 0.78f)
                quadraticTo(cx - r * 0.18f, cy + r * 0.12f, cx - r * 0.06f, cy + r * 0.58f)
                close()
            }
            drawPath(sail1, color = color)
            val sail2 = DrawScratchPaths.use(2) {
                moveTo(cx - r * 0.14f, cy + r * 0.58f)
                quadraticTo(cx + r * 0.16f, cy - r * 0.36f, cx + r * 0.56f, cy - r * 0.52f)
                quadraticTo(cx + r * 0.44f, cy + r * 0.16f, cx + r * 0.48f, cy + r * 0.58f)
                close()
            }
            drawPath(sail2, color = color)
            val sail3 = DrawScratchPaths.use(2) {
                moveTo(cx + r * 0.42f, cy + r * 0.58f)
                quadraticTo(cx + r * 0.62f, cy - r * 0.08f, cx + r * 0.90f, cy - r * 0.18f)
                lineTo(cx + r * 0.86f, cy + r * 0.58f)
                close()
            }
            drawPath(sail3, color = color)
            drawLine(color, Offset(cx - r * 0.92f, cy + r * 0.72f), Offset(cx + r * 0.92f, cy + r * 0.72f), strokeW * 1.15f, cap = StrokeCap.Round)
        }

        BlockRenderStyle.SAKURA -> {
            // Tokyo: 5-Petal Cherry Blossom
            for (k in 0 until 5) {
                val deg = k * 72f - 18f
                withTransform({ rotate(degrees = deg, pivot = c) }) {
                    val petal = DrawScratchPaths.use(2) {
                        moveTo(cx, cy - r * 0.08f)
                        quadraticTo(cx - r * 0.36f, cy - r * 0.48f, cx - r * 0.14f, cy - r * 0.88f)
                        lineTo(cx, cy - r * 0.72f)
                        lineTo(cx + r * 0.14f, cy - r * 0.88f)
                        quadraticTo(cx + r * 0.36f, cy - r * 0.48f, cx, cy - r * 0.08f)
                        close()
                    }
                    drawPath(petal, color = color)
                }
            }
        }

        BlockRenderStyle.STAR_REEL -> {
            // Los Angeles: Radiant 5-Point Hollywood Star
            val star = DrawScratchPaths.use(2) {
                for (i in 0 until 10) {
                    val a = -PI / 2.0 + i * (PI / 5.0)
                    val rad = if (i % 2 == 0) r * 0.94f else r * 0.42f
                    val px = cx + (cos(a) * rad).toFloat()
                    val py = cy + (sin(a) * rad).toFloat()
                    if (i == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            drawPath(star, color = color)
        }

        BlockRenderStyle.TORCH -> {
            // New York: Statue of Liberty Torch & Flame
            val flame = DrawScratchPaths.use(2) {
                moveTo(cx, cy - r * 0.96f)
                quadraticTo(cx + r * 0.42f, cy - r * 0.56f, cx + r * 0.24f, cy - r * 0.22f)
                lineTo(cx - r * 0.24f, cy - r * 0.22f)
                quadraticTo(cx - r * 0.42f, cy - r * 0.56f, cx, cy - r * 0.96f)
                close()
            }
            drawPath(flame, color = color)
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.44f, cy - r * 0.20f),
                size = Size(r * 0.88f, r * 0.22f),
                cornerRadius = CornerRadius(r * 0.08f, r * 0.08f)
            )
            val handle = DrawScratchPaths.use(2) {
                moveTo(cx - r * 0.26f, cy + r * 0.04f)
                lineTo(cx + r * 0.26f, cy + r * 0.04f)
                lineTo(cx + r * 0.14f, cy + r * 0.92f)
                lineTo(cx - r * 0.14f, cy + r * 0.92f)
                close()
            }
            drawPath(handle, color = color)
        }

        else -> Unit
    }
}

@Preview(name = "Baku Fire Emblem Blocks")
@Composable
private fun BakuFlameBlocksPreview() {
    val theme = CityThemes.themeFor("baku")
    val styles = listOf(theme.crimson, theme.sapphire, theme.gold, theme.emerald)
    Canvas(modifier = Modifier.size(width = 256.dp, height = 64.dp)) {
        val cell = size.height
        styles.forEachIndexed { idx, style ->
            drawGemBlock(
                topLeft = Offset(idx * cell, 0f),
                size = cell,
                style = style,
                blockStyle = theme.blockRenderStyle
            )
        }
    }
}
