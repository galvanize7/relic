package com.relicgrid.game.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Share
import com.relicgrid.game.ui.icons.CalendarToday
import com.relicgrid.game.ui.icons.EmojiEvents
import com.relicgrid.game.ui.icons.Explore
import com.relicgrid.game.ui.icons.LocalFireDepartment
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.DestinationSpec
import com.relicgrid.engine.model.ParticleStyle
import com.relicgrid.engine.seed.DailyChallengeSpec
import com.relicgrid.game.R
import com.relicgrid.game.ui.components.AtmosphericLightRays
import com.relicgrid.game.ui.components.BottomNavTab
import com.relicgrid.game.ui.components.BrassIconCircle
import com.relicgrid.game.ui.components.CityAmbientParticles
import com.relicgrid.game.ui.components.OrnateBottomNavBar
import com.relicgrid.game.ui.components.drawGemBlock
import com.relicgrid.game.ui.components.drawSpecularSweep
import com.relicgrid.game.ui.components.rememberLoopingPhase
import com.relicgrid.game.ui.i18n.LocalStrings
import com.relicgrid.game.ui.theme.AtlasDisplayFont
import com.relicgrid.game.ui.theme.CityThemes

/**
 * Ornate Atlas Grid Home Hub (Main Menu) matching docs/mockups/01_home_hub.jpg.
 * Zero fake F2P clutter (no coins, energy, tickets, XP, fake streaks, or fake ad pills).
 */
@Composable
fun HomeHubScreen(
    activeCity: DestinationSpec,
    hasStartedRun: Boolean,
    clearedCityBestScores: Map<String, Int>,
    todayDaily: DailyChallengeSpec,
    dailyStreak: Int,
    isDailyClearedToday: Boolean,
    todayDailyBestScore: Int?,
    onContinueClick: () -> Unit,
    onNewExpeditionClick: () -> Unit,
    onPlayDailyClick: () -> Unit,
    onShareDailyClick: () -> Unit = {},
    onOpenStats: () -> Unit = {},
    onOpenMap: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectTab: (BottomNavTab) -> Unit
) {
    val s = LocalStrings.current
    val activeCityName = s.cityName(activeCity.id)
    val dailyCityName = s.cityName(todayDaily.destination.id)
    val dailyTwistTitle = s.twistTitle(todayDaily.destination)
    val sheenPhase = rememberLoopingPhase(2600, "homeShimmer")
    val brightenFilter = ColorFilter.colorMatrix(
        ColorMatrix(
            floatArrayOf(
                1.18f, 0f, 0f, 0f, 22f,
                0f, 1.15f, 0f, 0f, 18f,
                0f, 0f, 1.14f, 0f, 16f,
                0f, 0f, 0f, 1f, 0f
            )
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF141D36))
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            Image(
                painter = painterResource(id = R.drawable.bg_london),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                colorFilter = brightenFilter,
                modifier = Modifier.fillMaxSize()
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color(0x9E111A33),
                            0.42f to Color(0x52172342),
                            1f to Color(0xAE111930)
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.radialGradient(
                            colors = listOf(Color(0x4CFFE8A6), Color.Transparent),
                            center = Offset(540f, 700f),
                            radius = 860f
                        )
                    )
            )

            CityAmbientParticles(
                modifier = Modifier.fillMaxSize(),
                particleStyle = ParticleStyle.SPARKLES,
                theme = CityThemes.LONDON
            )
            AtmosphericLightRays(modifier = Modifier.fillMaxSize(), theme = CityThemes.LONDON, intensity = 1.2f)

            Column(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .statusBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BrassIconCircle(
                        icon = Icons.Rounded.EmojiEvents,
                        contentDescription = s.expeditionJournalTitle,
                        onClick = onOpenStats
                    )
                    BrassIconCircle(
                        icon = Icons.Rounded.Settings,
                        contentDescription = s.settingsTitle,
                        onClick = onOpenSettings
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Ornate Title Crest
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(1.5.dp)
                            .background(Brush.horizontalGradient(listOf(Color.Transparent, Color(0xFFFFE59E))))
                    )
                    Text(
                        text = s.worldExpedition,
                        color = Color(0xFFFFF0C7),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 3.2.sp,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(26.dp)
                            .height(1.5.dp)
                            .background(Brush.horizontalGradient(listOf(Color(0xFFFFE59E), Color.Transparent)))
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "ATLAS GRID",
                    color = Color(0xFFFFF2C2),
                    fontFamily = AtlasDisplayFont,
                    fontSize = 40.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 3.8.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Frosted-gold Daily Seed challenge strip (real streak only, zero fake clutter)
                val dailyShape = RoundedCornerShape(18.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(14.dp, dailyShape)
                        .clip(dailyShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xDD2B3D6B), Color(0xDD1A284A))
                            )
                        )
                        .border(1.6.dp, Color(0xFFFFE18A), dailyShape)
                        .clickable(onClick = onPlayDailyClick)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarToday,
                                    contentDescription = null,
                                    tint = Color(0xFFFFE18A),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${s.dailySeed} · ${todayDaily.displayDate}",
                                    color = Color(0xFFFFEEAA),
                                    fontFamily = AtlasDisplayFont,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                )
                                if (dailyStreak > 0) {
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(Brush.horizontalGradient(listOf(Color(0xFFFF9838), Color(0xFFD94A1E))))
                                            .padding(horizontal = 6.dp, vertical = 1.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalFireDepartment,
                                            contentDescription = null,
                                            tint = Color(0xFFFFF6CC),
                                            modifier = Modifier.size(10.dp)
                                        )
                                        Text(
                                            text = "${dailyStreak}${s.dayShortSuffix}",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = if (isDailyClearedToday && todayDailyBestScore != null) {
                                    "$dailyCityName · ${String.format(java.util.Locale.US, "%,d", todayDailyBestScore)} ${s.pointsSuffix}"
                                } else {
                                    "$dailyCityName · $dailyTwistTitle"
                                },
                                color = Color(0xFFF3E8D2),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isDailyClearedToday) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xCC243459))
                                        .border(1.dp, Color(0xFFFFE599), CircleShape)
                                        .clickable(onClick = onShareDailyClick),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = s.shareResultBtn,
                                        tint = Color(0xFFFFF3C6),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (isDailyClearedToday) {
                                            Brush.verticalGradient(listOf(Color(0xFF42BA7E), Color(0xFF22784E)))
                                        } else {
                                            Brush.verticalGradient(listOf(Color(0xFFFFE58F), Color(0xFFD9952B)))
                                        }
                                    )
                                    .border(1.dp, Color(0xFFFFF6D6), RoundedCornerShape(50))
                                    .padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isDailyClearedToday) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                                Text(
                                    text = if (isDailyClearedToday) s.replayBtn else s.playBtn,
                                    color = if (isDailyClearedToday) Color.White else Color(0xFF1F1406),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.1.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Main Expedition Card
                val cardShape = RoundedCornerShape(20.dp)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(20.dp, cardShape)
                        .clip(cardShape)
                        .background(Brush.verticalGradient(listOf(Color(0xCC2C3D66), Color(0xDD182442))))
                        .border(
                            width = 2.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(Color(0xFFFFF8DB), Color(0xFFEBC066), Color.White, Color(0xFFD99D3B)),
                                start = Offset(sheenPhase * 900f - 250f, 0f),
                                end = Offset(sheenPhase * 900f + 200f, 320f)
                            ),
                            shape = cardShape
                        )
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MiniatureGridCrest()

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = activeCityName,
                        color = Color(0xFFFFF4D6),
                        fontFamily = AtlasDisplayFont,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.4.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    val ctaShape = RoundedCornerShape(50)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .shadow(12.dp, ctaShape)
                            .clip(ctaShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFFFFECA3), Color(0xFFD9942A))))
                            .border(1.8.dp, Color(0xFFFFFBE0), ctaShape)
                            .clickable(onClick = onContinueClick),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawSpecularSweep(phase = sheenPhase, alpha = 0.50f, halfWidth = 56f, overshoot = 0.4f)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (hasStartedRun) "${s.continueCityPrefix} · $activeCityName" else s.startExpedition,
                                color = Color(0xFF1F1406),
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.3.sp,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = Icons.Rounded.Explore,
                                contentDescription = null,
                                tint = Color(0xFF1F1406),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                            .clip(ctaShape)
                            .background(Color(0xFF233254))
                            .border(1.2.dp, Color(0xFFD1A658), ctaShape)
                            .clickable(
                                onClick = if (hasStartedRun) onNewExpeditionClick else onOpenMap
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (hasStartedRun) s.newExpedition else s.worldMapBtn,
                            color = Color(0xFFFFF2C2),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.6.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // WORLD PASSPORT Card
                val passportShape = RoundedCornerShape(16.dp)
                val totalCities = DestinationCatalog.ALL.size
                val stampCount = clearedCityBestScores.size
                val stampProgress = (stampCount.toFloat() / totalCities.coerceAtLeast(1)).coerceIn(0f, 1f)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, passportShape)
                        .clip(passportShape)
                        .background(Brush.verticalGradient(listOf(Color(0xD8212D4D), Color(0xE8131B32))))
                        .border(1.2.dp, Color(0xFFC9A056), passportShape)
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = s.worldPassport,
                            color = Color(0xFFFFF2C2),
                            fontFamily = AtlasDisplayFont,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.4.sp
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "$stampCount / $totalCities ${s.stampsSuffix}",
                                color = Color(0xFFF0DFBF),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(72.dp)
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color(0xFF10172B))
                                    .border(0.6.dp, Color(0xFF9C7E46), RoundedCornerShape(50))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(stampProgress.coerceAtLeast(if (stampCount > 0) 0.08f else 0f))
                                        .background(Color(0xFFFFD86B))
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        DestinationCatalog.ALL.forEach { city ->
                            val stamped = city.id in clearedCityBestScores
                            Column(
                                modifier = Modifier
                                    .width(56.dp)
                                    .clickable(onClick = onOpenMap),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (stamped) Color(0xFF33261A) else Color(0xFF19223B)
                                        )
                                        .border(
                                            width = if (stamped) 2.dp else 1.2.dp,
                                            color = if (stamped) Color(0xFFFFDC7A) else Color(0xFF5D5342),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = CityThemes.relicDrawableFor(city.signatureRelicId)),
                                        contentDescription = city.displayName,
                                        contentScale = ContentScale.Crop,
                                        alpha = if (stamped) 1f else 0.28f,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                scaleX = 1.18f
                                                scaleY = 1.18f
                                            }
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = s.cityName(city.id),
                                    color = if (stamped) Color(0xFFFFF2C2) else Color(0xFF9EA6B8),
                                    fontSize = 7.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        OrnateBottomNavBar(currentTab = BottomNavTab.HOME, onSelectTab = onSelectTab)
    }
}

@Composable
private fun MiniatureGridCrest() {
    Box(
        modifier = Modifier
            .size(72.dp)
            .shadow(10.dp, RoundedCornerShape(12.dp))
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFFFFF2C2), Color(0xFFC9943E), Color(0xFF7A5622)))
            )
            .padding(2.5.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF232C47)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(58.dp)) {
            val cell = size.minDimension / 4f
            val theme = CityThemes.LONDON
            val styles = listOf(theme.crimson, theme.sapphire, theme.gold, theme.emerald)
            for (r in 0..3) {
                for (c in 0..3) {
                    val topLeft = Offset(c * cell, r * cell)
                    val lit = (r + c) % 3 == 0 || (r == 1 && c == 2) || (r == 2 && c == 1)
                    if (lit) {
                        drawGemBlock(
                            topLeft = topLeft,
                            size = cell,
                            style = styles[(r * 3 + c) % styles.size],
                            withShadow = false
                        )
                    } else {
                        drawRoundRect(
                            color = Color(0xFF3E4B70),
                            topLeft = Offset(topLeft.x + 1.5f, topLeft.y + 1.5f),
                            size = Size(cell - 3f, cell - 3f),
                            cornerRadius = CornerRadius(3f, 3f)
                        )
                        drawRoundRect(
                            color = Color(0x55FFE8A6),
                            topLeft = Offset(topLeft.x + 1.5f, topLeft.y + 1.5f),
                            size = Size(cell - 3f, cell - 3f),
                            cornerRadius = CornerRadius(3f, 3f),
                            style = Stroke(width = 0.8f)
                        )
                    }
                }
            }
        }
    }
}
