package com.relicgrid.game.ui.screens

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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.game.R
import com.relicgrid.game.ui.components.BottomNavTab
import com.relicgrid.game.ui.components.OrnateBottomNavBar
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.roundToInt

/**
 * Interactive 14-city World Expedition Map matching docs/mockups/02_world_map.jpg.
 * Uses Pacific-centered bg_world_map.jpg (London→Paris→...→Baku→...→Tokyo→LA→New York).
 */
@Composable
fun WorldMapScreen(
    selectedFilter: MapTierFilter,
    selectedCityId: String,
    unlockedCityIds: Set<String>,
    clearedCityBestScores: Map<String, Int>,
    onSelectFilter: (MapTierFilter) -> Unit,
    onSelectCity: (String) -> Unit,
    onFlyToCity: (String) -> Unit,
    onSelectTab: (BottomNavTab) -> Unit
) {
    val hScrollState = rememberScrollState()
    val vScrollState = rememberScrollState()
    val density = LocalDensity.current

    val pulseTransition = rememberInfiniteTransition(label = "pinPulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    val selectedCity = DestinationCatalog.byId(selectedCityId)
    val frontierCityId = DestinationCatalog.EUROPE_EASY.firstOrNull {
        it.id in unlockedCityIds && it.id !in clearedCityBestScores
    }?.id ?: DestinationCatalog.BAKU.id

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF10192D))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 12.dp, bottom = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "WORLD EXPEDITION",
                color = Color(0xFFFFF2C2),
                fontFamily = FontFamily.Serif,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.4.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xCC1E2C4D))
                    .border(1.dp, Color(0xFFE0B866), RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${clearedCityBestScores.size} / 14 STAMPS",
                    color = Color(0xFFFFF4D6),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.6.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Continent chapter filter pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MapTierFilter.entries.forEach { filter ->
                    val active = filter == selectedFilter
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (active) {
                                    Brush.verticalGradient(listOf(Color(0xFFFFDE85), Color(0xFFD9982E)))
                                } else {
                                    Brush.verticalGradient(listOf(Color(0xFF223052), Color(0xFF17213B)))
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = if (active) Color(0xFFFFF6D6) else Color(0xFF6B5B3E),
                                shape = RoundedCornerShape(50)
                            )
                            .clickable { onSelectFilter(filter) }
                            .padding(vertical = 7.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = filter.label,
                            color = if (active) Color(0xFF1E1406) else Color(0xFFEADFC6),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.7.sp,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // Scrollable 14-city Cartographic World Map (locked to exact 4:3 aspect ratio)
        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val mapHeightDp = maxOf(maxHeight, 900.dp)
            val mapWidthDp = mapHeightDp * (4f / 3f)
            val mapWidthPx = with(density) { mapWidthDp.toPx() }
            val mapHeightPx = with(density) { mapHeightDp.toPx() }
            val viewportWidthPx = constraints.maxWidth.toFloat()
            val viewportHeightPx = constraints.maxHeight.toFloat()
            val pinHalfWidthPx = with(density) { 42.dp.roundToPx() }
            val pinCenterYAbovePx = with(density) { 40.dp.roundToPx() }
            val pinCenterYBelowPx = with(density) { 27.dp.roundToPx() }
            val labelAboveCities = setOf("london", "berlin", "beijing")

            LaunchedEffect(selectedFilter, mapWidthPx, mapHeightPx, viewportWidthPx, viewportHeightPx) {
                val (focusX, focusY) = when (selectedFilter) {
                    MapTierFilter.EUROPE -> 0.095f to 0.415f
                    MapTierFilter.ASIA_AFRICA -> 0.305f to 0.515f
                    MapTierFilter.AMERICA -> 0.855f to 0.455f
                }
                val targetX = (focusX * mapWidthPx - viewportWidthPx / 2f)
                    .roundToInt()
                    .coerceIn(0, hScrollState.maxValue)
                val targetY = (focusY * mapHeightPx - viewportHeightPx / 2f)
                    .roundToInt()
                    .coerceIn(0, vScrollState.maxValue)
                launch { hScrollState.animateScrollTo(targetX) }
                launch { vScrollState.animateScrollTo(targetY) }
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(hScrollState)
                    .verticalScroll(vScrollState),
                contentAlignment = Alignment.TopStart
            ) {
                Box(
                    modifier = Modifier
                        .width(mapWidthDp)
                        .height(mapHeightDp)
                ) {
                    val mapWarmFilter = ColorFilter.colorMatrix(
                        ColorMatrix(
                            floatArrayOf(
                                1.12f, 0f, 0f, 0f, 14f,
                                0f, 1.10f, 0f, 0f, 12f,
                                0f, 0f, 1.08f, 0f, 10f,
                                0f, 0f, 0f, 1f, 0f
                            )
                        )
                    )
                    Image(
                        painter = painterResource(id = R.drawable.bg_world_map),
                        contentDescription = "World Expedition Map",
                        contentScale = ContentScale.FillBounds,
                        colorFilter = mapWarmFilter,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Glowing flight arcs connecting all 14 cities in route order
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cities = DestinationCatalog.ALL
                        val dashEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                        for (i in 0 until cities.lastIndex) {
                            val a = cities[i]
                            val b = cities[i + 1]
                            val start = Offset(a.mapPosition.xFraction * size.width, a.mapPosition.yFraction * size.height)
                            val end = Offset(b.mapPosition.xFraction * size.width, b.mapPosition.yFraction * size.height)
                            val ctrl = Offset((start.x + end.x) / 2f, minOf(start.y, end.y) - 34f)
                            val path = Path().apply {
                                moveTo(start.x, start.y)
                                quadraticTo(ctrl.x, ctrl.y, end.x, end.y)
                            }
                            val legDone = a.id in clearedCityBestScores
                            if (legDone) {
                                drawPath(
                                    path = path,
                                    color = Color(0xBBFFE68E),
                                    style = Stroke(width = 9f, cap = StrokeCap.Round),
                                    blendMode = BlendMode.Plus
                                )
                                drawPath(
                                    path = path,
                                    color = Color(0xFFFFF6CC),
                                    style = Stroke(width = 3.2f, cap = StrokeCap.Round)
                                )
                            } else {
                                drawPath(
                                    path = path,
                                    color = Color(0xDCF7D88A),
                                    style = Stroke(width = 2.8f, cap = StrokeCap.Round, pathEffect = dashEffect)
                                )
                            }
                        }
                    }

                    // Interactive 14 city pins anchored squarely on their exact geographic coordinates
                    DestinationCatalog.ALL.forEach { city ->
                        val isCleared = city.id in clearedCityBestScores
                        val isPlayable = city.id in DestinationCatalog.PLAYABLE_M2_IDS
                        val isUnlocked = isPlayable && city.id in unlockedCityIds
                        val isSelected = city.id == selectedCityId
                        val isFrontier = city.id == frontierCityId

                        val px = (city.mapPosition.xFraction * mapWidthPx).roundToInt()
                        val py = (city.mapPosition.yFraction * mapHeightPx).roundToInt()
                        val placeLabelAbove = city.id in labelAboveCities
                        val pinCenterYPx = if (placeLabelAbove) pinCenterYAbovePx else pinCenterYBelowPx
                        val badgeLabel = when {
                            city.id == DestinationCatalog.LONDON.id && clearedCityBestScores.isEmpty() -> "START"
                            isFrontier -> "NEXT"
                            city.id == DestinationCatalog.NEW_YORK.id -> "FINISH"
                            else -> null
                        }

                        Box(
                            modifier = Modifier
                                .zIndex(if (isSelected) 2f else if (isFrontier) 1f else 0f)
                                .offset { IntOffset(px - pinHalfWidthPx, py - pinCenterYPx) }
                                .size(width = 84.dp, height = 56.dp)
                                .clickable { onSelectCity(city.id) },
                            contentAlignment = Alignment.TopCenter
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    modifier = Modifier.height(13.dp),
                                    contentAlignment = Alignment.BottomCenter
                                ) {
                                    if (badgeLabel != null) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(
                                                    when (badgeLabel) {
                                                        "START" -> Color(0xFF39A66B)
                                                        "NEXT" -> Color(0xFFF09D38)
                                                        else -> Color(0xFFE0B445)
                                                    }
                                                )
                                                .padding(horizontal = 5.dp, vertical = 1.dp)
                                        ) {
                                            Text(
                                                text = badgeLabel,
                                                color = Color(0xFF141824),
                                                fontSize = 7.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.6.sp
                                            )
                                        }
                                    }
                                }

                                val pinLabelSlot: @Composable () -> Unit = {
                                    Box(
                                        modifier = Modifier.height(13.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = city.displayName,
                                            color = if (isSelected || isUnlocked || isCleared) Color(0xFFFFF5D4) else Color(0xFFC2CADB),
                                            fontSize = 8.5.sp,
                                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Bold,
                                            letterSpacing = 0.5.sp,
                                            maxLines = 1,
                                            style = TextStyle(
                                                shadow = Shadow(color = Color(0xF0080C17), offset = Offset(0f, 1.5f), blurRadius = 4f)
                                            )
                                        )
                                    }
                                }

                                val pinCircleSlot: @Composable () -> Unit = {
                                    Box(
                                        modifier = Modifier.size(28.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (isSelected || isFrontier) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                drawCircle(
                                                    color = Color(0xFFFFE599).copy(alpha = (1f - pulse) * 0.72f),
                                                    radius = size.minDimension * (0.42f + 0.35f * pulse),
                                                    blendMode = BlendMode.Plus
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(if (isSelected) 21.dp else 15.dp)
                                                .shadow(if (isSelected) 8.dp else 3.dp, CircleShape)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        isCleared -> Brush.verticalGradient(listOf(Color(0xFFFFE58F), Color(0xFF39A66B)))
                                                        isUnlocked -> Brush.verticalGradient(listOf(Color(0xFFFFF2B8), Color(0xFFE09A34)))
                                                        else -> Brush.verticalGradient(listOf(Color(0xFF5A6B8A), Color(0xFF2D3852)))
                                                    }
                                                )
                                                .border(
                                                    width = if (isSelected) 2.dp else 1.2.dp,
                                                    color = if (isSelected) Color.White else Color(0xFFFFE4A3),
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isCleared) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Cleared",
                                                    tint = Color(0xFF0E2116),
                                                    modifier = Modifier.size(11.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (placeLabelAbove) {
                                    pinLabelSlot()
                                    pinCircleSlot()
                                } else {
                                    pinCircleSlot()
                                    pinLabelSlot()
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom City Preview Card matching docs/mockups/02_world_map.jpg
        val isPlayable = selectedCity.id in DestinationCatalog.PLAYABLE_M2_IDS
        val isUnlocked = isPlayable && selectedCity.id in unlockedCityIds
        val bestScore = clearedCityBestScores[selectedCity.id]
        val prevCity = DestinationCatalog.ALL.getOrNull(selectedCity.routeOrder - 2)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .shadow(16.dp, RoundedCornerShape(16.dp))
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF28375E), Color(0xFF161F38))))
                .border(1.5.dp, Color(0xFFE5BA66), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${selectedCity.displayName}, ${selectedCity.country.uppercase()}",
                        color = Color(0xFFFFF4CC),
                        fontFamily = FontFamily.Serif,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF16213B))
                            .border(1.dp, Color(0xFFD9AE5F), RoundedCornerShape(50))
                            .padding(horizontal = 9.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = selectedCity.continent.label,
                            color = Color(0xFFFFF0C9),
                            fontSize = 8.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.9.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${selectedCity.twistTitle}: ${selectedCity.twistDescription}",
                    color = Color(0xFFD9D0BC),
                    fontSize = 11.sp
                )
                if (selectedCity.obstacleCount > 0) {
                    Text(
                        text = "◆ ${selectedCity.obstacleCount} STONE OBSTACLES ON THE BOARD",
                        color = Color(0xFFC9CDD8),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = Color(0xFFFFD86B),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = String.format(Locale.US, "TARGET: %,d", selectedCity.targetScore),
                                color = Color(0xFFFFF4CC),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        if (bestScore != null) {
                            Text(
                                text = String.format(Locale.US, "BEST: %,d", bestScore),
                                color = Color(0xFF8CE6B4),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    val ctaShape = RoundedCornerShape(50)
                    when {
                        isUnlocked -> Box(
                            modifier = Modifier
                                .shadow(10.dp, ctaShape)
                                .clip(ctaShape)
                                .background(Brush.verticalGradient(listOf(Color(0xFFFFECA3), Color(0xFFD9952B))))
                                .border(1.5.dp, Color(0xFFFFFBE0), ctaShape)
                                .clickable { onFlyToCity(selectedCity.id) }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Canvas(modifier = Modifier.matchParentSize()) {
                                val sx = (pulse * 1.8f - 0.4f) * size.width
                                drawRect(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.42f), Color.Transparent),
                                        start = Offset(sx - 36f, 0f),
                                        end = Offset(sx + 36f, size.height)
                                    ),
                                    blendMode = BlendMode.Plus
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FlightTakeoff,
                                    contentDescription = null,
                                    tint = Color(0xFF1E1406),
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "FLY TO ${selectedCity.displayName}",
                                    color = Color(0xFF1E1406),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        isPlayable -> Box(
                            modifier = Modifier
                                .clip(ctaShape)
                                .background(Color(0xFF283452))
                                .border(1.dp, Color(0xFF7D6E52), ctaShape)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "CLEAR ${prevCity?.displayName ?: "PREVIOUS"}",
                                color = Color(0xFFC2B7A1),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            )
                        }

                        else -> Box(
                            modifier = Modifier
                                .clip(ctaShape)
                                .background(Color(0xFF23304C))
                                .border(1.dp, Color(0xFF7A6D53), ctaShape)
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = "NEXT EXPEDITION",
                                color = Color(0xFFD8CBAE),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.9.sp
                            )
                        }
                    }
                }
            }
        }

        OrnateBottomNavBar(currentTab = BottomNavTab.MAP, onSelectTab = onSelectTab)
    }
}
