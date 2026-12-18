package com.relicgrid.game.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.game.R
import com.relicgrid.game.ui.theme.LondonPalette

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
    val outerShape = RoundedCornerShape(16.dp)
    val innerShape = RoundedCornerShape(13.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(14.dp, outerShape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(outerShape)
            .background(
                Brush.verticalGradient(
                    listOf(LondonPalette.BrassLight, LondonPalette.BrassMid, LondonPalette.BrassDark)
                )
            )
            .padding(2.dp)
            .clip(innerShape)
            .background(
                Brush.verticalGradient(
                    listOf(LondonPalette.PlaqueNavyTop.copy(alpha = 0.96f), LondonPalette.PlaqueNavyBottom.copy(alpha = 0.97f))
                )
            )
            .border(1.dp, LondonPalette.BrassRim.copy(alpha = 0.45f), innerShape)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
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
                            .background(Color(0xFF0E1322).copy(alpha = 0.85f))
                            .border(1.dp, LondonPalette.BrassRim.copy(alpha = 0.55f), RoundedCornerShape(50))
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
                        .background(Color(0xFF0D111C))
                        .border(1.5.dp, LondonPalette.BrassMid, RoundedCornerShape(50))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress.coerceAtLeast(if (score > 0) 0.04f else 0f))
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        Color(0xFFC47D27),
                                        Color(0xFFF3C45B),
                                        Color(0xFFFFE599)
                                    )
                                )
                            )
                    )

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "$score / $targetScore",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = LondonPalette.BrassLight,
                            modifier = Modifier.size(14.dp)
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
                    listOf(Color(0xFF6B4C2B), Color(0xFF3E2A17))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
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
                    listOf(Color(0xFF9C7644), Color(0xFF5D4325), Color(0xFF3D2A17))
                )
            )
            .border(1.5.dp, LondonPalette.BrassLight.copy(alpha = 0.72f), plaqueShape)
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Row(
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
                                        LondonPalette.GoldPreviewCore.copy(alpha = 0.55f * glowAlpha),
                                        LondonPalette.GoldPreviewGlow.copy(alpha = 0.18f * glowAlpha),
                                        Color.Transparent
                                    )
                                ),
                                radius = size.minDimension * 0.58f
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
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    } else {
                        // Clean recessed empty bronze socket (no numbers, no locks)
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF281B12), Color(0xFF3E2A1B))
                                    )
                                )
                                .border(
                                    width = 2.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(LondonPalette.BrassDark, LondonPalette.BrassMid.copy(alpha = 0.7f))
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
 * Embossed circular brass action button (UNDO / SWAP) matching docs/mockups/03_gameplay_london.jpg.
 */
@Composable
fun EmbossedBrassActionButton(
    icon: ImageVector,
    label: String,
    chargesRemaining: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentAlpha = if (enabled) 1f else 0.42f

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.TopEnd) {
            Box(
                modifier = Modifier
                    .size(48.dp)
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
                            listOf(Color(0xFF6E4F2C), Color(0xFF3B2816))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = LondonPalette.GoldText.copy(alpha = contentAlpha),
                    modifier = Modifier.size(24.dp)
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
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.4.sp
        )
    }
}

/**
 * Subtle drifting warm lantern motes & evening mist layered over bg_london.webp.
 */
@Composable
fun LondonAmbientParticles(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "londonMotes")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "motePhase"
    )

    Canvas(modifier = modifier) {
        val count = 18
        for (i in 0 until count) {
            val seedX = ((i * 73 + 19) % 100) / 100f
            val baseY = ((i * 41 + 11) % 100) / 100f
            val y = (baseY - phase * (0.25f + (i % 3) * 0.08f) + 2f) % 1f
            val drift = kotlin.math.sin((phase * 6.28f + i).toDouble()).toFloat() * 14f
            val x = size.width * seedX + drift
            val alpha = 0.14f + 0.28f * ((i % 4) / 3f)
            val radius = 1.5f + (i % 3) * 1.1f
            drawCircle(
                color = LondonPalette.GoldPreviewCore.copy(alpha = alpha),
                radius = radius,
                center = Offset(x, size.height * y)
            )
            if (i % 5 == 0) {
                drawLine(
                    color = LondonPalette.WarmCream.copy(alpha = 0.05f),
                    start = Offset(x - 24f, size.height * y),
                    end = Offset(x + 24f, size.height * y),
                    strokeWidth = 10f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
