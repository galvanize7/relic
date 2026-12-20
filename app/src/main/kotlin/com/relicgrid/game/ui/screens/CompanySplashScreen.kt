package com.relicgrid.game.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.game.R
import com.relicgrid.game.ui.components.drawSpecularSweep
import com.relicgrid.game.ui.components.rememberLoopingPhase
import com.relicgrid.game.ui.theme.AtlasDisplayFont
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Animated company intro splash screen for SanTech Games shown briefly on launch (tap to skip).
 */
@Composable
fun CompanySplashScreen(
    onFinished: () -> Unit,
    autoAdvanceMillis: Long = 2_200L
) {
    val isPreview = LocalInspectionMode.current
    val logoAnim = remember { Animatable(if (isPreview) 1f else 0f) }
    val textAnim = remember { Animatable(if (isPreview) 1f else 0f) }
    val sheenPhase = rememberLoopingPhase(2200, "splashSheen")
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(Unit) {
        if (isPreview) return@LaunchedEffect
        launch {
            logoAnim.animateTo(1f, tween(680, easing = FastOutSlowInEasing))
        }
        launch {
            delay(280L)
            textAnim.animateTo(1f, tween(620, easing = FastOutSlowInEasing))
        }
        delay(autoAdvanceMillis)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1A2442),
                        Color(0xFF0E1528),
                        Color(0xFF080C18)
                    ),
                    radius = 1200f
                )
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        // Warm golden atmospheric halo behind the studio crest
        Canvas(modifier = Modifier.fillMaxSize()) {
            val alpha = 0.24f * logoAnim.value
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFD878).copy(alpha = alpha),
                        Color(0xFF8C6324).copy(alpha = alpha * 0.45f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.44f),
                    radius = size.minDimension * 0.52f
                ),
                radius = size.minDimension * 0.52f,
                center = Offset(size.width / 2f, size.height * 0.44f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            val crestShape = RoundedCornerShape(34.dp)
            Box(
                modifier = Modifier
                    .size(188.dp)
                    .graphicsLayer {
                        val s = 0.84f + 0.16f * logoAnim.value
                        scaleX = s
                        scaleY = s
                        alpha = logoAnim.value
                    }
                    .shadow(28.dp, crestShape, ambientColor = Color(0xFFFFD470), spotColor = Color(0xFFFFD470))
                    .clip(crestShape)
                    .border(
                        width = 2.dp,
                        brush = Brush.linearGradient(
                            listOf(Color(0xFFFFF4C8), Color(0xFFD7A03E), Color(0xFF7B561B), Color(0xFFFFE7A3))
                        ),
                        shape = crestShape
                    )
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_santech_games),
                    contentDescription = "SanTech Games",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Canvas(modifier = Modifier.matchParentSize()) {
                    drawSpecularSweep(phase = sheenPhase, alpha = 0.28f, halfWidth = 48f, overshoot = 0.45f)
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textAnim.value
                    translationY = (1f - textAnim.value) * 18.dp.toPx()
                }
            ) {
                Text(
                    text = "SANTECH GAMES",
                    color = Color(0xFFFFF3C7),
                    fontFamily = AtlasDisplayFont,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.6.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFD8AF61)))
                            )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "PRESENTS",
                        color = Color(0xFFD9C69D),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 3.4.sp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .width(34.dp)
                            .height(1.dp)
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFFD8AF61), Color.Transparent))
                            )
                    )
                }
            }
        }
    }
}
