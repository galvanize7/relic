package com.relicgrid.game.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.game.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Clean, game-agnostic studio splash screen for SanTech Games shown briefly on launch (tap to skip).
 */
@Composable
fun CompanySplashScreen(
    onFinished: () -> Unit,
    autoAdvanceMillis: Long = 2_200L
) {
    val isPreview = LocalInspectionMode.current
    val logoAnim = remember { Animatable(if (isPreview) 1f else 0f) }
    val textAnim = remember { Animatable(if (isPreview) 1f else 0f) }
    val interactionSource = remember { MutableInteractionSource() }

    LaunchedEffect(Unit) {
        if (isPreview) return@LaunchedEffect
        launch {
            logoAnim.animateTo(1f, tween(650, easing = FastOutSlowInEasing))
        }
        launch {
            delay(260L)
            textAnim.animateTo(1f, tween(580, easing = FastOutSlowInEasing))
        }
        delay(autoAdvanceMillis)
        onFinished()
    }

    val studioBg = Color(0xFF111520)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(studioBg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        // Subtle cool cyan studio ambient glow behind the ST monogram
        Canvas(modifier = Modifier.fillMaxSize()) {
            val alpha = 0.16f * logoAnim.value
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF1CC8FF).copy(alpha = alpha),
                        Color(0xFF0E4D8C).copy(alpha = alpha * 0.45f),
                        Color.Transparent
                    ),
                    center = Offset(size.width / 2f, size.height * 0.44f),
                    radius = size.minDimension * 0.48f
                ),
                radius = size.minDimension * 0.48f,
                center = Offset(size.width / 2f, size.height * 0.44f)
            )
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Soft radial vignette mask blends the logo seamlessly into the matte charcoal canvas
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .graphicsLayer {
                        val s = 0.86f + 0.14f * logoAnim.value
                        scaleX = s
                        scaleY = s
                        alpha = logoAnim.value
                        compositingStrategy = CompositingStrategy.Offscreen
                    }
                    .drawWithContent {
                        drawContent()
                        drawRect(
                            brush = Brush.radialGradient(
                                0.0f to Color.White,
                                0.72f to Color.White,
                                1.0f to Color.Transparent
                            ),
                            blendMode = BlendMode.DstIn
                        )
                    }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_santech_games),
                    contentDescription = "SanTech Games",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer {
                    alpha = textAnim.value
                    translationY = (1f - textAnim.value) * 16.dp.toPx()
                }
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = Color(0xFFEAF2FA))) {
                            append("SAN")
                        }
                        withStyle(SpanStyle(color = Color(0xFF22C6FF))) {
                            append("TECH")
                        }
                    },
                    fontFamily = FontFamily.SansSerif,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 5.5.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(1.5.dp)
                            .background(
                                Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFF22C6FF)))
                            )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "GAMES",
                        color = Color(0xFFAAB8CC),
                        fontFamily = FontFamily.SansSerif,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 5.sp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(1.5.dp)
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF22C6FF), Color.Transparent))
                            )
                    )
                }
            }
        }
    }
}
