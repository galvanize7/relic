package com.relicgrid.game.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import com.relicgrid.game.ui.icons.AutoAwesome
import com.relicgrid.game.ui.icons.GridView
import com.relicgrid.game.ui.icons.LocalFireDepartment
import com.relicgrid.game.ui.icons.RotateRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.model.RelicRarity
import com.relicgrid.engine.model.RelicSpec
import com.relicgrid.game.ui.components.drawSpecularSweep
import com.relicgrid.game.ui.components.drawObstacleStone
import com.relicgrid.game.ui.components.rememberLoopingPhase
import com.relicgrid.game.ui.i18n.AppLanguage
import com.relicgrid.game.ui.i18n.LocalAppLanguage
import com.relicgrid.game.ui.i18n.LocalStrings
import com.relicgrid.game.ui.theme.AtlasDisplayFont
import com.relicgrid.game.ui.theme.CityThemes
import com.relicgrid.game.ui.theme.CityVisualTheme
import java.util.Locale


// Ornate modal cards & overlays used by GameScreen and MainActivity (pause, settings, briefing,
// out-of-moves, Relic info, exit confirmations) plus their shared brass/gold building blocks.

@Composable
fun SettingsModalOverlay(
    musicEnabled: Boolean,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onClose: () -> Unit,
    theme: CityVisualTheme = CityThemes.LONDON,
    selectedLanguageCode: String = LocalAppLanguage.current.code,
    onSelectLanguage: (String) -> Unit = {}
) {
    OrnateModalOverlay(onDismiss = onClose) {
        SettingsCard(
            musicEnabled = musicEnabled,
            soundEnabled = soundEnabled,
            hapticsEnabled = hapticsEnabled,
            selectedLanguageCode = selectedLanguageCode,
            theme = theme,
            onToggleMusic = onToggleMusic,
            onToggleSound = onToggleSound,
            onToggleHaptics = onToggleHaptics,
            onSelectLanguage = onSelectLanguage,
            onClose = onClose
        )
    }
}

@Composable
internal fun OrnateModalOverlay(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x990D1224))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .clickable(enabled = false, onClick = {})
        ) {
            content()
        }
    }
}

@Composable
internal fun OrnateCard(
    theme: CityVisualTheme = CityThemes.LONDON,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(20.dp, shape)
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(theme.brassLight, theme.brassMid, theme.brassDark))
            )
            .padding(2.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(listOf(theme.plaqueTop, theme.plaqueBottom))
            )
            .padding(22.dp)
    ) {
        content()
    }
}

@Composable
internal fun GoldenActionButton(
    text: String,
    onClick: () -> Unit,
    secondary: Boolean = false,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    val shape = RoundedCornerShape(50)
    val sheenPhase = rememberLoopingPhase(2400, "btnSheen")
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .shadow(if (secondary) 3.dp else 10.dp, shape)
            .clip(shape)
            .background(
                if (secondary) {
                    Brush.verticalGradient(listOf(Color(0xFF2E3854), Color(0xFF192036)))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFFFFEA9E), Color(0xFFD9952B)))
                }
            )
            .border(1.5.dp, if (secondary) theme.brassMid else Color(0xFFFFF8D9), shape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (!secondary) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawSpecularSweep(phase = sheenPhase, alpha = 0.48f, halfWidth = 48f, overshoot = 0.4f)
            }
        }
        Text(
            text = text,
            color = if (secondary) theme.goldText else Color(0xFF1D1306),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.6.sp
        )
    }
}

@Composable
internal fun OutOfMovesCard(
    cityName: String,
    score: Int,
    targetScore: Int,
    canRevive: Boolean,
    theme: CityVisualTheme,
    onRevive: () -> Unit,
    onRetry: () -> Unit,
    onWorldMap: () -> Unit
) {
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        entrance.animateTo(1f, tween(240, easing = FastOutSlowInEasing))
    }
    val s = LocalStrings.current
    Box(
        modifier = Modifier.graphicsLayer {
            alpha = entrance.value
            val sc = 0.90f + 0.10f * entrance.value
            scaleX = sc
            scaleY = sc
        }
    ) {
        OrnateCard(theme = theme) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = s.noMovesLeftTitle,
                    color = theme.goldText,
                    fontFamily = AtlasDisplayFont,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.6.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = String.format(Locale.US, "%s · %,d / %,d", cityName, score, targetScore),
                    color = theme.warmCream,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(18.dp))
                if (canRevive) {
                    GoldenActionButton(text = s.centerBlastBtn, onClick = onRevive, theme = theme)
                    Spacer(modifier = Modifier.height(10.dp))
                }
                GoldenActionButton(
                    text = "${s.retryPrefix} $cityName",
                    onClick = onRetry,
                    secondary = canRevive,
                    theme = theme
                )
                Spacer(modifier = Modifier.height(10.dp))
                GoldenActionButton(
                    text = s.worldMapBtn,
                    onClick = onWorldMap,
                    secondary = true,
                    theme = theme
                )
            }
        }
    }
}

@Composable
internal fun PauseCard(
    cityName: String,
    twistTitle: String,
    twistDescription: String,
    theme: CityVisualTheme,
    onResume: () -> Unit,
    onHowToPlay: () -> Unit,
    onRestart: () -> Unit,
    onWorldMap: () -> Unit,
    onMainMenu: () -> Unit
) {
    val s = LocalStrings.current
    OrnateCard(theme = theme) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = s.pausedTitle,
                color = theme.goldText,
                fontFamily = AtlasDisplayFont,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = cityName,
                color = theme.warmCream,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp
            )
            if (twistTitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x66121A30))
                        .border(1.dp, theme.brassMid.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = twistTitle.uppercase(),
                            color = theme.brassLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = twistDescription,
                            color = theme.warmCream,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            GoldenActionButton(text = s.resumeBtn, onClick = onResume, theme = theme)
            Spacer(modifier = Modifier.height(10.dp))
            GoldenActionButton(text = s.howToPlayBtn, onClick = onHowToPlay, secondary = true, theme = theme)
            Spacer(modifier = Modifier.height(10.dp))
            GoldenActionButton(text = s.restartBtn, onClick = onRestart, secondary = true, theme = theme)
            Spacer(modifier = Modifier.height(10.dp))
            GoldenActionButton(text = s.worldMapBtn, onClick = onWorldMap, secondary = true, theme = theme)
            Spacer(modifier = Modifier.height(10.dp))
            GoldenActionButton(text = s.mainMenuBtn, onClick = onMainMenu, secondary = true, theme = theme)
        }
    }
}

@Composable
internal fun CityBriefingCard(
    cityName: String,
    targetScore: Int,
    twistTitle: String,
    twistDescription: String,
    obstacleCount: Int,
    equippedRelicIds: List<String>,
    theme: CityVisualTheme,
    onPlay: () -> Unit,
    dailyDateLabel: String? = null
) {
    val s = LocalStrings.current
    OrnateCard(theme = theme) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!dailyDateLabel.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x33FFE08A))
                        .border(1.dp, Color(0xCCFFE08A), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${s.dailySeed} · $dailyDateLabel",
                        color = Color(0xFFFFEFA8),
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.3.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
            }
            Text(
                text = cityName,
                color = theme.goldText,
                fontFamily = AtlasDisplayFont,
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.4.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xD815203A))
                    .border(1.2.dp, theme.brassLight, RoundedCornerShape(50))
                    .padding(horizontal = 14.dp, vertical = 4.dp)
            ) {
                Text(
                    text = String.format(Locale.US, s.goalPointsTemplate, String.format(Locale.US, "%,d", targetScore)),
                    color = Color(0xFFFFF5C7),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.4.sp
                )
            }

            if (obstacleCount > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x99242733))
                        .border(1.dp, Color(0xFFB9BDC8).copy(alpha = 0.7f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Canvas(modifier = Modifier.size(30.dp)) {
                        drawObstacleStone(topLeft = Offset.Zero, size = size.minDimension, seed = 3, theme = theme)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${s.stoneObstaclesCountPrefix}$obstacleCount",
                            color = Color(0xFFE4E7EE),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.1.sp
                        )
                        Text(
                            text = s.stoneObstaclesExplain,
                            color = theme.warmCream,
                            fontSize = 10.sp,
                            lineHeight = 13.sp
                        )
                    }
                }
            }

            if (twistTitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x88131D36))
                        .border(1.dp, theme.brassLight.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = twistTitle.uppercase(),
                            color = theme.brassLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = twistDescription,
                            color = theme.warmCream,
                            fontSize = 11.5.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            if (equippedRelicIds.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x70121C34))
                        .border(1.dp, theme.brassMid.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = s.activeRelicsLabel,
                            color = theme.brassLight,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            modifier = Modifier.align(Alignment.CenterHorizontally)
                        )
                        equippedRelicIds.take(4).forEach { id ->
                            val relic = RelicCatalog.byId(id) ?: return@forEach
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clip(CircleShape)
                                        .border(1.2.dp, theme.brassLight, CircleShape)
                                ) {
                                    Image(
                                        painter = painterResource(id = CityThemes.relicDrawableFor(relic.id)),
                                        contentDescription = s.relicName(relic.id),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .graphicsLayer {
                                                scaleX = 1.18f
                                                scaleY = 1.18f
                                            }
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.relicName(relic.id),
                                        color = theme.goldText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    )
                                    Text(
                                        text = s.relicShortEffect(relic.id),
                                        color = theme.warmCream,
                                        fontSize = 10.sp,
                                        lineHeight = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x6610182E))
                    .border(1.dp, theme.brassMid.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = s.howToPlayTitle,
                        color = theme.brassLight,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    BriefingRuleRow(Icons.Rounded.RotateRight, s.ruleRotate, theme)
                    BriefingRuleRow(Icons.Rounded.GridView, s.ruleDrag, theme)
                    BriefingRuleRow(
                        Icons.Rounded.AutoAwesome,
                        if (dailyDateLabel != null) s.ruleGoalDaily else s.ruleGoalExpedition,
                        theme
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            GoldenActionButton(
                text = if (dailyDateLabel != null) s.playDailySeedBtn else "${s.playCityPrefix} $cityName",
                onClick = onPlay,
                theme = theme
            )
        }
    }
}

@Composable
internal fun BriefingRuleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    theme: CityVisualTheme
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = theme.previewCore,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            color = theme.warmCream,
            fontSize = 10.5.sp,
            lineHeight = 14.sp
        )
    }
}

@Composable
internal fun RelicInfoCard(
    relic: RelicSpec,
    theme: CityVisualTheme,
    onClose: () -> Unit
) {
    val s = LocalStrings.current
    val originCity = s.cityName(relic.originCityId)
    val relicDisplayName = s.relicName(relic.id)
    val triggerText = s.relicTrigger(relic.id)
    val rarityColor = when (relic.rarity) {
        RelicRarity.COMMON -> Color(0xFFD4A265)
        RelicRarity.RARE -> Color(0xFF6BB5FF)
        RelicRarity.EPIC -> Color(0xFFFFA04D)
        RelicRarity.LEGENDARY -> Color(0xFFFFE585)
    }
    OrnateCard(theme = theme) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(rarityColor.copy(alpha = 0.22f))
                    .border(1.dp, rarityColor, RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${s.rarityLabel(relic.rarity)} · $originCity",
                    color = rarityColor,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .shadow(10.dp, CircleShape)
                    .clip(CircleShape)
                    .border(2.dp, rarityColor, CircleShape)
            ) {
                Image(
                    painter = painterResource(id = CityThemes.relicDrawableFor(relic.id)),
                    contentDescription = relicDisplayName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 1.18f
                            scaleY = 1.18f
                        }
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = relicDisplayName,
                color = theme.goldText,
                fontFamily = AtlasDisplayFont,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                textAlign = TextAlign.Center
            )
            if (triggerText.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x33FFE08A))
                        .border(1.dp, Color(0xCCFFE08A), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = triggerText,
                        color = Color(0xFFFFEFA8),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.1.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = s.relicDetailedEffect(relic.id),
                color = theme.warmCream,
                fontSize = 14.5.sp,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            GoldenActionButton(text = s.gotItBtn, onClick = onClose, theme = theme)
        }
    }
}

@Composable
fun AppExitConfirmModal(
    onStay: () -> Unit,
    onExitApp: () -> Unit,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    val s = LocalStrings.current
    OrnateModalOverlay(onDismiss = onStay) {
        OrnateCard(theme = theme) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = s.exitGameTitle,
                    color = theme.goldText,
                    fontFamily = AtlasDisplayFont,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = s.exitGameMessage,
                    color = theme.warmCream,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                GoldenActionButton(text = s.stayBtn, onClick = onStay, theme = theme)
                Spacer(modifier = Modifier.height(10.dp))
                GoldenActionButton(text = s.exitBtn, onClick = onExitApp, secondary = true, theme = theme)
            }
        }
    }
}

@Composable
internal fun ExitToMenuConfirmCard(
    cityName: String,
    theme: CityVisualTheme,
    onKeepPlaying: () -> Unit,
    onExitToMenu: () -> Unit,
    isDailyMode: Boolean = false
) {
    val s = LocalStrings.current
    OrnateCard(theme = theme) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = s.leaveGameTitle,
                color = theme.goldText,
                fontFamily = AtlasDisplayFont,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isDailyMode) {
                    s.leaveDailyMessage
                } else {
                    String.format(Locale.US, s.leaveCityMessageTemplate, cityName)
                },
                color = theme.warmCream,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            GoldenActionButton(text = s.keepPlayingBtn, onClick = onKeepPlaying, theme = theme)
            Spacer(modifier = Modifier.height(10.dp))
            GoldenActionButton(text = s.mainMenuBtn, onClick = onExitToMenu, secondary = true, theme = theme)
        }
    }
}

@Composable
internal fun SettingsCard(
    musicEnabled: Boolean,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    selectedLanguageCode: String,
    theme: CityVisualTheme,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onClose: () -> Unit
) {
    val s = LocalStrings.current
    OrnateCard(theme = theme) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = s.settingsTitle,
                color = theme.goldText,
                fontFamily = AtlasDisplayFont,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = s.musicLabel,
                    color = theme.warmCream,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = musicEnabled,
                    onCheckedChange = { onToggleMusic() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = theme.previewCore,
                        checkedTrackColor = theme.brassMid
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = s.soundLabel,
                    color = theme.warmCream,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = soundEnabled,
                    onCheckedChange = { onToggleSound() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = theme.previewCore,
                        checkedTrackColor = theme.brassMid
                    )
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = s.vibrationLabel,
                    color = theme.warmCream,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = hapticsEnabled,
                    onCheckedChange = { onToggleHaptics() },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = theme.previewCore,
                        checkedTrackColor = theme.brassMid
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = s.languageLabel.uppercase(Locale.forLanguageTag(s.language.code)),
                color = theme.brassLight,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.4.sp,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))
            val languages = AppLanguage.entries
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                languages.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        pair.forEach { lang ->
                            val selected = lang.code.equals(selectedLanguageCode, ignoreCase = true)
                            val pillShape = RoundedCornerShape(10.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(pillShape)
                                    .background(
                                        if (selected) {
                                            Brush.verticalGradient(listOf(Color(0xFFFFE591), Color(0xFFD9952B)))
                                        } else {
                                            Brush.verticalGradient(listOf(Color(0xFF283452), Color(0xFF19223B)))
                                        }
                                    )
                                    .border(
                                        width = if (selected) 1.4.dp else 1.dp,
                                        color = if (selected) Color(0xFFFFF8DB) else theme.brassMid.copy(alpha = 0.55f),
                                        shape = pillShape
                                    )
                                    .clickable { onSelectLanguage(lang.code) }
                                    .padding(vertical = 7.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lang.nativeName,
                                    color = if (selected) Color(0xFF1D1306) else theme.warmCream,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            GoldenActionButton(text = s.doneBtn, onClick = onClose, theme = theme)
        }
    }
}

@Composable
internal fun DailyClearedCard(
    displayDate: String,
    cityName: String,
    score: Int,
    dailyStreak: Int,
    theme: CityVisualTheme,
    onReplayDaily: () -> Unit,
    onMainMenu: () -> Unit
) {
    val s = LocalStrings.current
    OrnateCard(theme = theme) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0x33FFE08A))
                    .border(1.dp, Color(0xCCFFE08A), RoundedCornerShape(50))
                    .padding(horizontal = 12.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "${s.dailySeed} · $displayDate",
                    color = Color(0xFFFFEFA8),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.3.sp
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = s.dailyClearedTitle,
                color = theme.goldText,
                fontFamily = AtlasDisplayFont,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = cityName,
                color = theme.warmCream,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = String.format(Locale.US, "%,d %s", score, s.pointsSuffix),
                color = theme.previewCore,
                fontFamily = AtlasDisplayFont,
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold
            )
            if (dailyStreak > 0) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF9838), Color(0xFFD94A1E))))
                        .border(1.2.dp, Color(0xFFFFF0B8), RoundedCornerShape(50))
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFFFF6CC),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (dailyStreak == 1) s.oneDayStreak else String.format(Locale.US, s.multiDayStreakTemplate, dailyStreak),
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.1.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            GoldenActionButton(text = s.mainMenuBtn, onClick = onMainMenu, theme = theme)
            Spacer(modifier = Modifier.height(10.dp))
            GoldenActionButton(text = s.replayTodaysSeedBtn, onClick = onReplayDaily, secondary = true, theme = theme)
        }
    }
}
