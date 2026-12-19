package com.relicgrid.game.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.game.R
import com.relicgrid.game.ui.theme.LondonPalette
import java.util.Locale

/**
 * Ornate antique-brass & dark-navy header plaque matching docs/mockups/03_gameplay_london.jpg.
 * Displays ONLY the city name + continent/difficulty capsule (never stage numbers or fake currencies).
 */
@Composable
fun LondonHeaderPlaque(
    cityName: String,
    tierCapsule: String,
    score: Int,
    targetScore: Int,
    streak: Int,
    onPauseClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val progress = (score.toFloat() / targetScore.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "scoreBarProgress"
    )
    val animatedScore by animateIntAsState(
        targetValue = score,
        animationSpec = tween(380, easing = FastOutSlowInEasing),
        label = "scoreCounter"
    )
    val targetReached = score >= targetScore
    val trophyScale by animateFloatAsState(
        targetValue = if (targetReached) 1.32f else 1f,
        animationSpec = tween(320, easing = FastOutSlowInEasing),
        label = "trophyScale"
    )
    val shimmerTransition = rememberInfiniteTransition(label = "plaqueShimmer")
    val sheenPhase by shimmerTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sheenPhase"
    )
    val outerShape = RoundedCornerShape(16.dp)
    val innerShape = RoundedCornerShape(13.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 500.dp)
            .shadow(14.dp, outerShape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(outerShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        LondonPalette.BrassLight,
                        Color.White.copy(alpha = 0.85f),
                        LondonPalette.BrassMid,
                        LondonPalette.BrassDark
                    ),
                    start = Offset(sheenPhase * 1200f - 400f, 0f),
                    end = Offset(sheenPhase * 1200f + 160f, 220f)
                )
            )
            .padding(2.dp)
            .clip(innerShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        LondonPalette.PlaqueNavyTop.copy(alpha = 0.86f),
                        LondonPalette.PlaqueNavyBottom.copy(alpha = 0.89f)
                    )
                )
            )
            .border(1.dp, LondonPalette.BrassLight.copy(alpha = 0.65f), innerShape)
    ) {
        // Glossy top glass reflection across upper half of plaque
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.14f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                BrassIconCircle(
                    icon = Icons.Rounded.Pause,
                    contentDescription = "Pause",
                    onClick = onPauseClick
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(1.5.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, LondonPalette.BrassLight)
                                    )
                                )
                        )
                        Text(
                            text = cityName,
                            color = LondonPalette.GoldText,
                            fontFamily = FontFamily.Serif,
                            fontWeight = FontWeight.Bold,
                            fontSize = 23.sp,
                            letterSpacing = 2.6.sp,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(1.5.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(LondonPalette.BrassLight, Color.Transparent)
                                    )
                                )
                        )
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF28375E).copy(alpha = 0.85f))
                            .border(1.dp, LondonPalette.BrassLight.copy(alpha = 0.72f), RoundedCornerShape(50))
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = tierCapsule,
                            color = LondonPalette.WarmCream,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.6.sp
                        )
                    }
                }

                BrassIconCircle(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    onClick = onSettingsClick
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(22.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF243052))
                        .border(
                            width = 1.5.dp,
                            color = if (targetReached) LondonPalette.GoldPreviewCore else LondonPalette.BrassLight.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(50)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(animatedProgress.coerceAtLeast(if (score > 0) 0.04f else 0f))
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFE09A34),
                                        Color(0xFFFFD56B),
                                        Color(0xFFFFF2B8)
                                    )
                                )
                            )
                    ) {
                        // Continuous glossy white specular sweep across filled bar
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val sx = (sheenPhase * 1.4f - 0.2f) * size.width
                            drawRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.55f),
                                        Color.Transparent
                                    ),
                                    start = Offset(sx - 50f, 0f),
                                    end = Offset(sx + 50f, size.height)
                                ),
                                blendMode = BlendMode.Plus
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = String.format(Locale.US, "%,d / %,d", animatedScore, targetScore),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp,
                            style = TextStyle(
                                shadow = Shadow(
                                    color = Color(0xCC0A0D16),
                                    offset = Offset(0f, 1.5f),
                                    blurRadius = 4f
                                )
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = LondonPalette.BrassLight,
                            modifier = Modifier
                                .size(14.dp)
                                .graphicsLayer {
                                    scaleX = trophyScale
                                    scaleY = trophyScale
                                }
                        )
                    }
                }

                if (streak >= 2) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFF9838), Color(0xFFD94A1E))
                                )
                            )
                            .border(1.dp, LondonPalette.BrassLight, RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "×$streak",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrassIconCircle(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(LondonPalette.BrassLight, LondonPalette.BrassMid, LondonPalette.BrassDark)
                )
            )
            .clickable(onClick = onClick)
            .padding(2.dp)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFA67D48), Color(0xFF6B4D29))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Specular dome gloss highlight
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .height(19.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.28f), Color.Transparent)
                    )
                )
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = LondonPalette.GoldText,
            modifier = Modifier.size(21.dp)
        )
    }
}

/**
 * Ornate antique-brass 4-socket Relic bar matching docs/mockups/03_gameplay_london.jpg.
 * Zero slot numbers, zero padlocks, zero caption labels beneath medallions.
 */
@Composable
fun OrnateRelicBar(
    equippedRelicIds: List<String>,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "relicGlow")
    val glowAlpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    val plaqueShape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .shadow(12.dp, plaqueShape)
            .clip(plaqueShape)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE0BA74), Color(0xFFA57C3F), Color(0xFF725228))
                )
            )
            .border(1.5.dp, LondonPalette.BrassLight.copy(alpha = 0.88f), plaqueShape)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.20f),
                        0.45f to Color.Transparent,
                        1f to Color.Transparent
                    )
                )
        )
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(4) { index ->
                val relicId = equippedRelicIds.getOrNull(index)
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (relicId != null) {
                        // Subtle pulsing golden halo behind equipped medallion
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        LondonPalette.GoldPreviewCore.copy(alpha = 0.65f * glowAlpha),
                                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.24f * glowAlpha),
                                        Color.Transparent
                                    )
                                ),
                                radius = size.minDimension * 0.60f,
                                blendMode = BlendMode.Plus
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .shadow(6.dp, CircleShape)
                                .clip(CircleShape)
                                .border(2.dp, LondonPalette.BrassLight, CircleShape)
                        ) {
                            Image(
                                painter = painterResource(
                                    id = if (relicId == "big_ben_chime") {
                                        R.drawable.relic_big_ben_chime
                                    } else {
                                        R.drawable.relic_big_ben_chime
                                    }
                                ),
                                contentDescription = "Equipped Relic",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = 1.18f
                                        scaleY = 1.18f
                                    }
                            )
                        }
                    } else {
                        // Clean recessed warm bronze-ivory empty socket (no numbers, no locks, no captions)
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF55402E), Color(0xFF73573E))
                                    )
                                )
                                .border(
                                    width = 2.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(LondonPalette.BrassDark, LondonPalette.BrassLight.copy(alpha = 0.85f))
                                    ),
                                    shape = CircleShape
                                )
                        )
                    }
                }
            }
        }
    }
}

/**
 * Embossed circular brass action button (UNDO / ROTATE / MIRROR / SWAP).
 */
@Composable
fun EmbossedBrassActionButton(
    icon: ImageVector,
    label: String,
    chargesRemaining: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 44.dp
) {
    val contentAlpha = if (enabled) 1f else 0.42f

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(buttonSize)
                    .shadow(if (enabled) 8.dp else 2.dp, CircleShape)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                LondonPalette.BrassLight.copy(alpha = contentAlpha),
                                LondonPalette.BrassMid.copy(alpha = contentAlpha),
                                LondonPalette.BrassDark.copy(alpha = contentAlpha)
                            )
                        )
                    )
                    .clickable(enabled = enabled, onClick = onClick)
                    .padding(2.5.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFFA67D48), Color(0xFF6B4D29))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Glossy dome specular highlight in top half
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(buttonSize * 0.45f)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.30f * contentAlpha), Color.Transparent)
                            )
                        )
                )
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = LondonPalette.GoldText.copy(alpha = contentAlpha),
                    modifier = Modifier.size(buttonSize * 0.50f)
                )
            }

            if (chargesRemaining > 0) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(LondonPalette.BrassLight)
                        .border(1.dp, LondonPalette.BrassDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = chargesRemaining.toString(),
                        color = LondonPalette.MahoganyInner,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = LondonPalette.WarmCream.copy(alpha = contentAlpha),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.1.sp,
            style = TextStyle(
                shadow = Shadow(
                    color = Color(0xDD090B12),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 4f
                )
            )
        )
    }
}

/**
 * Luminous drifting champagne-gold lantern motes & twinkling 4-point stars over bg_london.webp.
 */
@Composable
fun LondonAmbientParticles(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "londonMotes")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "motePhase"
    )

    Canvas(modifier = modifier) {
        val count = 22
        for (i in 0 until count) {
            val seedX = ((i * 73 + 19) % 100) / 100f
            val baseY = ((i * 41 + 11) % 100) / 100f
            val y = (baseY - phase * (0.24f + (i % 3) * 0.08f) + 2f) % 1f
            val drift = kotlin.math.sin((phase * 6.28f + i).toDouble()).toFloat() * 14f
            val x = size.width * seedX + drift
            val twinkle = 0.55f + 0.45f * kotlin.math.sin((phase * 12.56f + i * 1.7f).toDouble()).toFloat()
            val alpha = (0.22f + 0.34f * ((i % 4) / 3f)) * twinkle
            val radius = 1.8f + (i % 3) * 1.2f
            val center = Offset(x, size.height * y)

            drawCircle(
                color = LondonPalette.GoldPreviewCore.copy(alpha = alpha * 0.65f),
                radius = radius * 2.2f,
                center = center,
                blendMode = BlendMode.Plus
            )
            if (i % 3 == 0) {
                val r = radius * 2.4f
                val inner = r * 0.25f
                val star = Path().apply {
                    moveTo(center.x, center.y - r)
                    lineTo(center.x + inner, center.y - inner)
                    lineTo(center.x + r, center.y)
                    lineTo(center.x + inner, center.y + inner)
                    lineTo(center.x, center.y + r)
                    lineTo(center.x - inner, center.y + inner)
                    lineTo(center.x - r, center.y)
                    lineTo(center.x - inner, center.y - inner)
                    close()
                }
                drawPath(
                    path = star,
                    color = Color.White.copy(alpha = alpha.coerceAtMost(0.88f)),
                    blendMode = BlendMode.Plus
                )
            } else {
                drawCircle(
                    color = Color.White.copy(alpha = alpha.coerceAtMost(0.82f)),
                    radius = radius,
                    center = center,
                    blendMode = BlendMode.Plus
                )
            }
            if (i % 6 == 0) {
                drawLine(
                    color = LondonPalette.WarmCream.copy(alpha = 0.06f),
                    start = Offset(x - 26f, center.y),
                    end = Offset(x + 26f, center.y),
                    strokeWidth = 10f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
