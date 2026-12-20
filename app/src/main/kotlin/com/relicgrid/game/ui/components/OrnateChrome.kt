package com.relicgrid.game.ui.components

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import com.relicgrid.game.ui.icons.AutoAwesome
import com.relicgrid.game.ui.icons.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import com.relicgrid.game.ui.icons.Palette
import com.relicgrid.game.ui.icons.Pause
import com.relicgrid.game.ui.icons.Public
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.engine.model.ParticleStyle
import com.relicgrid.engine.model.RelicTriggerEvent
import com.relicgrid.game.ui.i18n.LocalStrings
import com.relicgrid.game.ui.theme.AtlasDisplayFont
import com.relicgrid.game.ui.theme.CityThemes
import com.relicgrid.game.ui.theme.CityVisualTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.sin

enum class BottomNavTab { HOME, MAP, RELICS, THEMES }

/**
 * Ornate city header plaque matching docs/mockups/03_gameplay_london.jpg.
 * Displays ONLY the city name (never stage numbers, difficulty pills, or fake currencies).
 */
@Composable
fun CityHeaderPlaque(
    cityName: String,
    score: Int,
    targetScore: Int,
    streak: Int,
    onPauseClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    theme: CityVisualTheme = CityThemes.LONDON,
    subtitle: String? = null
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
    val sheenPhaseState = rememberLoopingPhaseState(3600, "plaqueShimmer", FastOutSlowInEasing)
    val plaqueBrassColors = remember(theme) {
        listOf(
            theme.brassLight,
            Color.White.copy(alpha = 0.85f),
            theme.brassMid,
            theme.brassDark
        )
    }
    val outerShape = RoundedCornerShape(theme.frameCornerDp.dp)
    val innerShape = RoundedCornerShape((theme.frameCornerDp - 3f).coerceAtLeast(4f).dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 500.dp)
            .shadow(14.dp, outerShape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(outerShape)
            .drawBehind {
                val sheenPhase = sheenPhaseState.value
                drawRect(
                    Brush.linearGradient(
                        colors = plaqueBrassColors,
                        start = Offset(sheenPhase * 1200f - 400f, 0f),
                        end = Offset(sheenPhase * 1200f + 160f, 220f)
                    )
                )
            }
            .padding(2.dp)
            .clip(innerShape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        theme.plaqueTop.copy(alpha = 0.86f),
                        theme.plaqueBottom.copy(alpha = 0.89f)
                    )
                )
            )
            .border(1.dp, theme.brassLight.copy(alpha = 0.65f), innerShape)
    ) {
        // Engraved brass filigree scrolls in the four plaque corners
        Canvas(modifier = Modifier.matchParentSize()) {
            val span = minOf(size.height * 0.55f, 46.dp.toPx())
            val m = 3.dp.toPx()
            drawFiligreeCorner(Offset(m, m), span, theme, flipX = false, flipY = false)
            drawFiligreeCorner(Offset(size.width - m, m), span, theme, flipX = true, flipY = false)
            drawFiligreeCorner(Offset(m, size.height - m), span, theme, flipX = false, flipY = true)
            drawFiligreeCorner(Offset(size.width - m, size.height - m), span, theme, flipX = true, flipY = true)
        }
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
                    onClick = onPauseClick,
                    theme = theme
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(1.5.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, theme.brassLight)
                                    )
                                )
                        )
                        Text(
                            text = cityName,
                            color = theme.goldText,
                            fontFamily = AtlasDisplayFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (cityName.length > 10) 19.sp else 23.sp,
                            letterSpacing = if (cityName.length > 10) 1.8.sp else 2.6.sp,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 10.dp)
                        )
                        Box(
                            modifier = Modifier
                                .width(22.dp)
                                .height(1.5.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(theme.brassLight, Color.Transparent)
                                    )
                                )
                        )
                    }
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            color = theme.brassLight,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp,
                            maxLines = 1
                        )
                    }
                }

                BrassIconCircle(
                    icon = Icons.Rounded.Settings,
                    contentDescription = "Settings",
                    onClick = onSettingsClick,
                    theme = theme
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
                        .background(theme.troughBg)
                        .border(
                            width = 1.5.dp,
                            color = if (targetReached) theme.previewCore else theme.brassLight.copy(alpha = 0.78f),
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
                                        theme.progressStart,
                                        theme.progressMid,
                                        theme.progressEnd
                                    )
                                )
                            )
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawSpecularSweep(phase = sheenPhaseState.value, alpha = 0.55f, halfWidth = 50f, overshoot = 0.2f)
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
                            tint = theme.brassLight,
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
                            .border(1.dp, theme.brassLight, RoundedCornerShape(50))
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
fun BrassIconCircle(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .shadow(6.dp, CircleShape)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(theme.brassLight, theme.brassMid, theme.brassDark)
                )
            )
            .clickable(onClick = onClick)
            .padding(2.dp)
            .clip(CircleShape)
            .background(
                Brush.verticalGradient(
                    listOf(theme.buttonFaceTop, theme.buttonFaceBottom)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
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
            tint = theme.goldText,
            modifier = Modifier.size(21.dp)
        )
    }
}

/**
 * Ornate metallic 4-socket Relic bar matching docs/mockups/03_gameplay_london.jpg.
 * Zero slot numbers, zero padlocks, zero caption labels beneath medallions.
 * Pulses sequentially matching exact RelicTriggerEvent order!
 */
@Composable
fun OrnateRelicBar(
    equippedRelicIds: List<String>,
    modifier: Modifier = Modifier,
    lastRelicTriggers: List<RelicTriggerEvent> = emptyList(),
    lastMoveId: Long = 0L,
    onRelicClick: ((String) -> Unit)? = null,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    val transition = rememberInfiniteTransition(label = "relicGlow")
    val glowAlphaState = transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 0.98f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )
    val sheenPhaseState = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "relicBarSheen"
    )

    val slotPulses = remember { List(4) { Animatable(0f) } }
    LaunchedEffect(lastMoveId) {
        if (lastMoveId > 0L && lastRelicTriggers.isNotEmpty()) {
            lastRelicTriggers.forEachIndexed { order, trigger ->
                val slotIndex = equippedRelicIds.indexOf(trigger.relicId)
                if (slotIndex in 0..3) {
                    launch {
                        delay(order * 160L)
                        slotPulses[slotIndex].snapTo(1f)
                        slotPulses[slotIndex].animateTo(0f, tween(340, easing = FastOutSlowInEasing))
                    }
                }
            }
        }
    }

    val plaqueShape = RoundedCornerShape(theme.frameCornerDp.dp)

    Box(
        modifier = modifier
            .shadow(12.dp, plaqueShape)
            .clip(plaqueShape)
            .background(
                Brush.verticalGradient(
                    listOf(theme.relicBarTop, theme.relicBarMid, theme.relicBarBottom)
                )
            )
            .border(1.5.dp, theme.brassLight.copy(alpha = 0.88f), plaqueShape)
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.28f),
                        0.45f to Color.Transparent,
                        1f to Color.Transparent
                    )
                )
        )
        Canvas(modifier = Modifier.matchParentSize()) {
            drawSpecularSweep(phase = sheenPhaseState.value, alpha = 0.30f, halfWidth = 48f, overshoot = 0.3f)
        }
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(4) { index ->
                val relicId = equippedRelicIds.getOrNull(index)
                val pulseAnim = slotPulses[index]
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (relicId != null) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val pulse = pulseAnim.value
                            val glowAlpha = glowAlphaState.value
                            val haloAlpha = (0.65f * glowAlpha + 0.35f * pulse).coerceAtMost(1f)
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        theme.previewCore.copy(alpha = haloAlpha),
                                        theme.previewGlow.copy(alpha = 0.28f * haloAlpha),
                                        Color.Transparent
                                    )
                                ),
                                radius = size.minDimension * (0.60f + 0.16f * pulse),
                                blendMode = BlendMode.Plus
                            )
                            if (pulse > 0.02f) {
                                drawCircle(
                                    color = Color.White.copy(alpha = 0.92f * pulse),
                                    radius = size.minDimension * (0.46f + 0.22f * (1f - pulse)),
                                    style = Stroke(width = 3.2f * pulse),
                                    blendMode = BlendMode.Plus
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .graphicsLayer {
                                    val s = 1f + 0.26f * pulseAnim.value
                                    scaleX = s
                                    scaleY = s
                                }
                                .shadow(6.dp, CircleShape)
                                .clip(CircleShape)
                                .then(
                                    if (onRelicClick != null) {
                                        Modifier.clickable { onRelicClick(relicId) }
                                    } else {
                                        Modifier
                                    }
                                )
                                .border(
                                    width = 2.dp,
                                    color = theme.brassLight,
                                    shape = CircleShape
                                )
                        ) {
                            Image(
                                painter = painterResource(id = CityThemes.relicDrawableFor(relicId)),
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
                        // Clean recessed empty socket (no numbers, no locks, no captions)
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(theme.socketEmptyTop, theme.socketEmptyBottom)
                                    )
                                )
                                .border(
                                    width = 2.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(theme.brassDark, theme.brassLight.copy(alpha = 0.85f))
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
    buttonSize: Dp = 44.dp,
    theme: CityVisualTheme = CityThemes.LONDON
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
                                theme.brassLight.copy(alpha = contentAlpha),
                                theme.brassMid.copy(alpha = contentAlpha),
                                theme.brassDark.copy(alpha = contentAlpha)
                            )
                        )
                    )
                    .clickable(enabled = enabled, onClick = onClick)
                    .padding(2.5.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(theme.buttonFaceTop, theme.buttonFaceBottom)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .height(buttonSize * 0.45f)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.42f * contentAlpha), Color.Transparent)
                            )
                        )
                )
                if (enabled) {
                    val glintState = rememberLoopingPhaseState(2900, "brassBtnGlint", FastOutSlowInEasing)
                    Canvas(modifier = Modifier.matchParentSize()) {
                        drawSpecularSweep(phase = glintState.value, alpha = 0.32f, halfWidth = 18f, overshoot = 0.5f)
                    }
                }
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = theme.goldText.copy(alpha = contentAlpha),
                    modifier = Modifier.size(buttonSize * 0.50f)
                )
            }

            if (chargesRemaining > 0) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(theme.brassLight)
                        .border(1.dp, theme.brassDark, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = chargesRemaining.toString(),
                        color = theme.frameInner,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            color = theme.warmCream.copy(alpha = if (enabled) 1f else 0.72f),
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.1.sp,
            style = TextStyle(
                shadow = Shadow(
                    color = Color(0xEE090B12),
                    offset = Offset(0f, 1.5f),
                    blurRadius = 6f
                )
            )
        )
    }
}

/**
 * Shared ornate bottom navigation bar for Home Hub, World Map, and Relic Codex.
 */
@Composable
fun OrnateBottomNavBar(
    currentTab: BottomNavTab,
    onSelectTab: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val s = LocalStrings.current
    val items = listOf(
        Triple(BottomNavTab.HOME, s.navHome, Icons.Rounded.Home),
        Triple(BottomNavTab.MAP, s.navMap, Icons.Rounded.Public),
        Triple(BottomNavTab.RELICS, s.navRelics, Icons.Rounded.AutoAwesome),
        Triple(BottomNavTab.THEMES, s.navThemes, Icons.Rounded.Palette)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1F2B49).copy(alpha = 0.96f), Color(0xFF121A30))
                )
            )
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF9C783B), Color(0xFFFFF4C7), Color(0xFF9C783B))
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(14.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.14f), Color.Transparent)
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (tab, label, icon) ->
                val selected = tab == currentTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(
                            if (selected) {
                                Brush.verticalGradient(
                                    listOf(Color(0x44FFE59A), Color.Transparent)
                                )
                            } else {
                                Brush.verticalGradient(listOf(Color.Transparent, Color.Transparent))
                            }
                        )
                        .clickable { onSelectTab(tab) },
                    contentAlignment = Alignment.Center
                ) {
                    if (selected) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .fillMaxWidth(0.55f)
                                .height(3.dp)
                                .background(Color(0xFFFFE59A), RoundedCornerShape(bottomStart = 3.dp, bottomEnd = 3.dp))
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (selected) Color(0xFFFFECAF) else Color(0xFFB3A998),
                            modifier = Modifier.size(23.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            color = if (selected) Color(0xFFFFECAF) else Color(0xFFB3A998),
                            fontSize = 9.5.sp,
                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                            letterSpacing = 0.8.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Multi-city ambient particle emitter (mist, sparkles, drifting autumn leaves, rising embers).
 */
@Composable
fun CityAmbientParticles(
    modifier: Modifier = Modifier,
    particleStyle: ParticleStyle = ParticleStyle.MIST,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    val phaseState = rememberLoopingPhaseState(14000, "cityParticles", FastOutSlowInEasing)

    Canvas(modifier = modifier) {
        val phase = phaseState.value
        val count = when (particleStyle) {
            ParticleStyle.SPARKLES, ParticleStyle.SNOWFLAKES -> 26
            ParticleStyle.LEAVES -> 16
            else -> 22
        }

        for (i in 0 until count) {
            val seedX = ((i * 73 + 19) % 100) / 100f
            val baseY = ((i * 41 + 11) % 100) / 100f
            val speed = 0.24f + (i % 3) * 0.08f
            val y = if (particleStyle == ParticleStyle.LEAVES ||
                particleStyle == ParticleStyle.PETALS ||
                particleStyle == ParticleStyle.SNOWFLAKES
            ) {
                (baseY + phase * speed) % 1f
            } else {
                (baseY - phase * speed + 2f) % 1f
            }
            val drift = sin((phase * 6.28f + i).toDouble()).toFloat() * (if (particleStyle == ParticleStyle.LEAVES || particleStyle == ParticleStyle.SNOWFLAKES) 22f else 14f)
            val x = size.width * seedX + drift
            val center = Offset(x, size.height * y)
            val twinkle = 0.55f + 0.45f * sin((phase * 12.56f + i * 1.7f).toDouble()).toFloat()
            val alpha = (0.22f + 0.34f * ((i % 4) / 3f)) * twinkle
            val radius = 1.8f + (i % 3) * 1.2f

            when (particleStyle) {
                ParticleStyle.LEAVES -> {
                    val leafColor = if (i % 2 == 0) Color(0xFFF2B644) else Color(0xFFE07D38)
                    val angle = (phase * 180f + i * 47f) % 360f
                    withTransform({
                        rotate(degrees = angle, pivot = center)
                    }) {
                        val leaf = DrawScratchPaths.use(0) {
                            moveTo(center.x, center.y - 7f)
                            quadraticTo(center.x + 6f, center.y, center.x, center.y + 7f)
                            quadraticTo(center.x - 6f, center.y, center.x, center.y - 7f)
                            close()
                        }
                        drawPath(leaf, color = leafColor.copy(alpha = 0.58f))
                    }
                }

                ParticleStyle.LANTERNS -> {
                    val glowColor = if (i % 2 == 0) Color(0xFFFF8C3A) else Color(0xFFFFD86B)
                    drawCircle(
                        color = glowColor.copy(alpha = alpha * 0.65f),
                        radius = radius * 3.6f,
                        center = center,
                        blendMode = BlendMode.Plus
                    )
                    drawRoundRect(
                        color = glowColor.copy(alpha = (alpha + 0.25f).coerceAtMost(0.92f)),
                        topLeft = Offset(center.x - radius * 1.1f, center.y - radius * 1.4f),
                        size = androidx.compose.ui.geometry.Size(radius * 2.2f, radius * 2.8f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius * 0.9f, radius * 0.9f)
                    )
                }

                ParticleStyle.PETALS -> {
                    val petalColor = if (i % 2 == 0) Color(0xFFFFB5D1) else Color(0xFFFFEAF2)
                    val angle = (phase * 220f + i * 53f) % 360f
                    withTransform({
                        rotate(degrees = angle, pivot = center)
                    }) {
                        drawOval(
                            color = petalColor.copy(alpha = 0.62f),
                            topLeft = Offset(center.x - 4.5f, center.y - 2.6f),
                            size = androidx.compose.ui.geometry.Size(9f, 5.2f)
                        )
                    }
                }

                ParticleStyle.SAND -> {
                    val sx = (x + phase * 80f) % size.width
                    drawCircle(
                        color = Color(0xFFFFE19E).copy(alpha = alpha * 0.72f),
                        radius = radius * 1.1f,
                        center = Offset(sx, center.y),
                        blendMode = BlendMode.Plus
                    )
                }

                ParticleStyle.SNOWFLAKES -> {
                    val snowAlpha = (alpha + 0.22f).coerceAtMost(0.85f)
                    val flakeR = radius * 1.6f
                    drawCircle(
                        color = Color(0xFFBDF5FF).copy(alpha = snowAlpha * 0.45f),
                        radius = flakeR * 1.6f,
                        center = center,
                        blendMode = BlendMode.Plus
                    )
                    for (arm in 0 until 3) {
                        val a = arm * (kotlin.math.PI / 3.0) + phase * 1.6 + i
                        val dx = (kotlin.math.cos(a) * flakeR).toFloat()
                        val dy = (sin(a) * flakeR).toFloat()
                        drawLine(
                            color = Color.White.copy(alpha = snowAlpha),
                            start = Offset(center.x - dx, center.y - dy),
                            end = Offset(center.x + dx, center.y + dy),
                            strokeWidth = 1.2f
                        )
                    }
                }

                ParticleStyle.FIREWORKS -> {
                    if (center.y < size.height * 0.42f && i % 4 == 0) {
                        val burst = ((phase * 3f + i * 0.37f) % 1f)
                        val br = (10f + burst * 34f)
                        val ba = (1f - burst).coerceAtLeast(0f) * 0.85f
                        val fc = if (i % 8 == 0) Color(0xFFFFE68F) else Color(0xFF8FE8FF)
                        for (k in 0 until 8) {
                            val a = k * (kotlin.math.PI / 4.0)
                            drawCircle(
                                color = fc.copy(alpha = ba),
                                radius = 2.6f,
                                center = Offset(
                                    center.x + (kotlin.math.cos(a) * br).toFloat(),
                                    center.y + (sin(a) * br).toFloat()
                                ),
                                blendMode = BlendMode.Plus
                            )
                        }
                    } else {
                        drawCircle(
                            color = theme.previewCore.copy(alpha = alpha * 0.65f),
                            radius = radius * 2.0f,
                            center = center,
                            blendMode = BlendMode.Plus
                        )
                    }
                }

                ParticleStyle.EMBERS -> {
                    val emberColor = if (i % 2 == 0) Color(0xFFFFB247) else Color(0xFFFF6D38)
                    drawCircle(
                        color = emberColor.copy(alpha = alpha * 0.72f),
                        radius = radius * 2.3f,
                        center = center,
                        blendMode = BlendMode.Plus
                    )
                    drawCircle(
                        color = Color(0xFFFFE59E).copy(alpha = alpha.coerceAtMost(0.9f)),
                        radius = radius * 0.9f,
                        center = center,
                        blendMode = BlendMode.Plus
                    )
                }

                else -> {
                    drawCircle(
                        color = theme.previewCore.copy(alpha = alpha * 0.65f),
                        radius = radius * 2.2f,
                        center = center,
                        blendMode = BlendMode.Plus
                    )
                    if (particleStyle == ParticleStyle.SPARKLES || i % 3 == 0) {
                        val r = radius * 2.4f
                        val inner = r * 0.25f
                        val star = DrawScratchPaths.use(0) {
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
                    if (particleStyle == ParticleStyle.MIST && i % 6 == 0) {
                        drawLine(
                            color = theme.warmCream.copy(alpha = 0.06f),
                            start = Offset(x - 26f, center.y),
                            end = Offset(x + 26f, center.y),
                            strokeWidth = 10f,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
        }
    }
}
