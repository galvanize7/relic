package com.relicgrid.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.GameStatus
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.model.RelicRarity
import com.relicgrid.engine.model.RelicSpec
import com.relicgrid.game.ui.components.AtmosphericLightRays
import com.relicgrid.game.ui.components.LondonAmbientParticles
import com.relicgrid.game.ui.components.drawObstacleStone
import com.relicgrid.game.ui.components.LondonHeaderPlaque
import com.relicgrid.game.ui.components.OrnateRelicBar
import com.relicgrid.game.ui.components.PlayableBoardAndTray
import com.relicgrid.game.ui.theme.CityThemes
import com.relicgrid.game.ui.theme.CityVisualTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val game = uiState.gameState
    val theme = CityThemes.themeFor(game.destination.id)
    var inspectedRelicId by remember { mutableStateOf<String?>(null) }

    BackHandler {
        when {
            inspectedRelicId != null -> inspectedRelicId = null
            uiState.showCityBriefing -> viewModel.dismissCityBriefing()
            uiState.isSettingsOpen -> viewModel.setSettingsOpen(false)
            uiState.isPaused -> viewModel.setPaused(false)
            uiState.isExitConfirmOpen -> viewModel.setExitConfirmOpen(false)
            else -> viewModel.setExitConfirmOpen(true)
        }
    }

    val headerAnim = remember { Animatable(0f) }
    val relicAnim = remember { Animatable(0f) }
    val boardAnim = remember { Animatable(0f) }
    val arrivalGlowAnim = remember { Animatable(0.42f) }

    LaunchedEffect(game.destination.id) {
        headerAnim.snapTo(0f)
        relicAnim.snapTo(0f)
        boardAnim.snapTo(0f)
        arrivalGlowAnim.snapTo(0.42f)
        launch {
            headerAnim.animateTo(1f, tween(340, easing = FastOutSlowInEasing))
        }
        launch {
            delay(80L)
            relicAnim.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
        }
        launch {
            delay(110L)
            boardAnim.animateTo(1f, tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            arrivalGlowAnim.animateTo(0f, tween(540, easing = FastOutSlowInEasing))
        }
    }

    var showCityClearedModal by remember { mutableStateOf(false) }
    LaunchedEffect(game.status) {
        if (game.status == GameStatus.CITY_CLEARED) {
            showCityClearedModal = false
            delay(700L)
            showCityClearedModal = true
        } else {
            showCityClearedModal = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.twilightDeep)
    ) {
        // Layer 1 & 2: Luminous illustrated city skyline (+18% warmth & radiant lift)
        val brightenFilter = ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    1.18f, 0f, 0f, 0f, 22f,
                    0f, 1.15f, 0f, 0f, 18f,
                    0f, 0f, 1.14f, 0f, 14f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
        Image(
            painter = painterResource(id = theme.backdropRes),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = brightenFilter,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(theme.ambientHalo, Color.Transparent),
                        radius = 900f
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color(0x181F2D52),
                        0.32f to Color.Transparent,
                        1f to Color.Transparent
                    )
                )
        )

        // Layer 3: City-specific ambient particles
        LondonAmbientParticles(
            modifier = Modifier.fillMaxSize(),
            particleStyle = game.destination.particleStyle,
            theme = theme
        )
        AtmosphericLightRays(modifier = Modifier.fillMaxSize(), theme = theme)

        // Layer 4 & 5: Unified ornate HUD + Relic bar + interactive 8x8 board & tray
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 8.dp, bottom = 8.dp)
        ) {
            val maxBoardByWidth = (maxWidth - 32.dp).coerceAtMost(460.dp)
            val maxBoardByHeight = (maxHeight - 360.dp).coerceAtLeast(220.dp)
            val boardFrameSize = minOf(maxBoardByWidth, maxBoardByHeight).coerceAtLeast(220.dp)

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LondonHeaderPlaque(
                    cityName = game.destination.displayName,
                    score = game.score,
                    targetScore = game.destination.targetScore,
                    streak = game.streak,
                    onPauseClick = { viewModel.setPaused(true) },
                    onSettingsClick = { viewModel.setSettingsOpen(true) },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .graphicsLayer {
                            alpha = headerAnim.value
                            translationY = (1f - headerAnim.value) * -20.dp.toPx()
                        },
                    theme = theme
                )

                Spacer(modifier = Modifier.height(10.dp))

                OrnateRelicBar(
                    equippedRelicIds = game.equippedRelicIds,
                    lastRelicTriggers = uiState.lastRelicTriggers,
                    lastMoveId = uiState.lastPopupId,
                    onRelicClick = { inspectedRelicId = it },
                    modifier = Modifier.graphicsLayer {
                        alpha = relicAnim.value
                        val scale = 0.90f + 0.10f * relicAnim.value
                        scaleX = scale
                        scaleY = scale
                    },
                    theme = theme
                )

                Spacer(modifier = Modifier.weight(1f))

                PlayableBoardAndTray(
                    state = game,
                    preview = uiState.preview,
                    lastPopupText = uiState.lastPopupText,
                    lastPopupId = uiState.lastPopupId,
                    onRotateTrayPiece = viewModel::rotateTrayPiece,
                    onHoverPreview = viewModel::updatePreview,
                    onClearPreview = viewModel::clearPreview,
                    onPlacePiece = viewModel::placePiece,
                    onPickupHaptic = viewModel::onPickupHaptic,
                    onUndo = viewModel::undo,
                    onSwap = viewModel::swapTray,
                    modifier = Modifier.graphicsLayer {
                        alpha = boardAnim.value
                        val scale = 0.94f + 0.06f * boardAnim.value
                        scaleX = scale
                        scaleY = scale
                        translationY = (1f - boardAnim.value) * 24.dp.toPx()
                    },
                    boardFrameSize = boardFrameSize,
                    isCelebratingWin = game.status == GameStatus.CITY_CLEARED && !showCityClearedModal,
                    secondaryCalloutText = uiState.lastSecondaryCallout,
                    theme = theme
                )

                Spacer(modifier = Modifier.weight(0.5f))
            }
        }

        // Subtle golden arrival sweep on entering a city (non-blocking)
        if (arrivalGlowAnim.value > 0.005f) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            theme.previewCore.copy(alpha = arrivalGlowAnim.value),
                            theme.previewGlow.copy(alpha = arrivalGlowAnim.value * 0.45f),
                            Color.Transparent
                        ),
                        center = Offset(size.width / 2f, size.height * 0.45f),
                        radius = size.maxDimension * (0.95f - arrivalGlowAnim.value * 0.45f)
                    ),
                    blendMode = BlendMode.Plus
                )
            }
        }

        // Overlays
        when {
            game.status == GameStatus.CITY_CLEARED && showCityClearedModal -> {
                val offer = uiState.activeDraftOffer
                if (offer != null) {
                    RelicDraftModal(
                        offer = offer,
                        equippedRelicIds = uiState.expeditionRelicIds,
                        pendingReplaceRelicId = uiState.pendingReplaceRelicId,
                        onPickRelic = viewModel::pickDraftRelic,
                        onConfirmReplaceSlot = viewModel::confirmReplaceSlot,
                        onCancelReplace = viewModel::cancelReplaceSlot,
                        onReroll = viewModel::rerollDraft,
                        onSkip = viewModel::skipDraft
                    )
                }
            }
            game.status == GameStatus.OUT_OF_MOVES -> {
                OrnateModalOverlay(onDismiss = {}) {
                    OutOfMovesCard(
                        cityName = game.destination.displayName,
                        score = game.score,
                        targetScore = game.destination.targetScore,
                        canRevive = game.canRevive,
                        theme = theme,
                        onRevive = viewModel::reviveCenterBlast,
                        onRetry = viewModel::restartCity,
                        onWorldMap = { viewModel.navigateTo(AppScreen.MAP) }
                    )
                }
            }
            inspectedRelicId != null -> {
                val relic = inspectedRelicId?.let { RelicCatalog.byId(it) }
                if (relic != null) {
                    OrnateModalOverlay(onDismiss = { inspectedRelicId = null }) {
                        RelicInfoCard(
                            relic = relic,
                            theme = theme,
                            onClose = { inspectedRelicId = null }
                        )
                    }
                }
            }
            uiState.showCityBriefing -> {
                OrnateModalOverlay(onDismiss = viewModel::dismissCityBriefing) {
                    CityBriefingCard(
                        cityName = game.destination.displayName,
                        targetScore = game.destination.targetScore,
                        twistTitle = game.destination.twistTitle,
                        twistDescription = game.destination.twistDescription,
                        obstacleCount = game.destination.obstacleCount,
                        equippedRelicIds = game.equippedRelicIds,
                        theme = theme,
                        onPlay = viewModel::dismissCityBriefing
                    )
                }
            }
            uiState.isExitConfirmOpen -> {
                OrnateModalOverlay(onDismiss = { viewModel.setExitConfirmOpen(false) }) {
                    ExitToMenuConfirmCard(
                        cityName = game.destination.displayName,
                        theme = theme,
                        onKeepPlaying = { viewModel.setExitConfirmOpen(false) },
                        onExitToMenu = viewModel::confirmExitToHome
                    )
                }
            }
            uiState.isPaused -> {
                OrnateModalOverlay(onDismiss = { viewModel.setPaused(false) }) {
                    PauseCard(
                        cityName = game.destination.displayName,
                        twistTitle = game.destination.twistTitle,
                        twistDescription = game.destination.twistDescription,
                        theme = theme,
                        onResume = { viewModel.setPaused(false) },
                        onHowToPlay = viewModel::openCityBriefing,
                        onRestart = viewModel::restartCity,
                        onWorldMap = { viewModel.navigateTo(AppScreen.MAP) },
                        onMainMenu = viewModel::confirmExitToHome
                    )
                }
            }
            uiState.isSettingsOpen -> {
                SettingsModalOverlay(
                    musicEnabled = uiState.musicEnabled,
                    soundEnabled = uiState.soundEnabled,
                    hapticsEnabled = uiState.hapticsEnabled,
                    theme = theme,
                    onToggleMusic = viewModel::toggleMusic,
                    onToggleSound = viewModel::toggleSound,
                    onToggleHaptics = viewModel::toggleHaptics,
                    onClose = { viewModel.setSettingsOpen(false) }
                )
            }
        }
    }
}

@Composable
fun SettingsModalOverlay(
    musicEnabled: Boolean,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onClose: () -> Unit,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    OrnateModalOverlay(onDismiss = onClose) {
        SettingsCard(
            musicEnabled = musicEnabled,
            soundEnabled = soundEnabled,
            hapticsEnabled = hapticsEnabled,
            theme = theme,
            onToggleMusic = onToggleMusic,
            onToggleSound = onToggleSound,
            onToggleHaptics = onToggleHaptics,
            onClose = onClose
        )
    }
}

@Composable
private fun OrnateModalOverlay(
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
private fun OrnateCard(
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
private fun GoldenActionButton(
    text: String,
    onClick: () -> Unit,
    secondary: Boolean = false,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    val shape = RoundedCornerShape(50)
    val sheenTransition = rememberInfiniteTransition(label = "btnSheen")
    val sheenPhase by sheenTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "btnSheenPhase"
    )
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
                val sx = (sheenPhase * 1.8f - 0.4f) * size.width
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.48f), Color.Transparent),
                        start = Offset(sx - 48f, 0f),
                        end = Offset(sx + 48f, size.height)
                    ),
                    blendMode = BlendMode.Plus
                )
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
private fun OutOfMovesCard(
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
    Box(
        modifier = Modifier.graphicsLayer {
            alpha = entrance.value
            val s = 0.90f + 0.10f * entrance.value
            scaleX = s
            scaleY = s
        }
    ) {
        OrnateCard(theme = theme) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "NO MOVES LEFT",
                    color = theme.goldText,
                    fontFamily = FontFamily.Serif,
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
                    GoldenActionButton(text = "4×4 CENTER BLAST", onClick = onRevive, theme = theme)
                    Spacer(modifier = Modifier.height(10.dp))
                }
                GoldenActionButton(
                    text = "RETRY $cityName",
                    onClick = onRetry,
                    secondary = canRevive,
                    theme = theme
                )
                Spacer(modifier = Modifier.height(10.dp))
                GoldenActionButton(
                    text = "WORLD MAP",
                    onClick = onWorldMap,
                    secondary = true,
                    theme = theme
                )
            }
        }
    }
}

@Composable
private fun PauseCard(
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
    OrnateCard(theme = theme) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "PAUSED",
                color = theme.goldText,
                fontFamily = FontFamily.Serif,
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
            GoldenActionButton(text = "RESUME", onClick = onResume, theme = theme)
            Spacer(modifier = Modifier.height(10.dp))
            GoldenActionButton(text = "HOW TO PLAY", onClick = onHowToPlay, secondary = true, theme = theme)
            Spacer(modifier = Modifier.height(10.dp))
            GoldenActionButton(text = "RESTART", onClick = onRestart, secondary = true, theme = theme)
            Spacer(modifier = Modifier.height(10.dp))
            GoldenActionButton(text = "WORLD MAP", onClick = onWorldMap, secondary = true, theme = theme)
            Spacer(modifier = Modifier.height(10.dp))
            GoldenActionButton(text = "MAIN MENU", onClick = onMainMenu, secondary = true, theme = theme)
        }
    }
}

@Composable
private fun CityBriefingCard(
    cityName: String,
    targetScore: Int,
    twistTitle: String,
    twistDescription: String,
    obstacleCount: Int,
    equippedRelicIds: List<String>,
    theme: CityVisualTheme,
    onPlay: () -> Unit
) {
    OrnateCard(theme = theme) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = cityName,
                color = theme.goldText,
                fontFamily = FontFamily.Serif,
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
                    text = String.format(Locale.US, "GOAL: %,d PTS", targetScore),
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
                            text = "STONE OBSTACLES ×$obstacleCount",
                            color = Color(0xFFE4E7EE),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.1.sp
                        )
                        Text(
                            text = "Pieces can't be placed on stones. Clear their row or column to shatter them for +60 each.",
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
                            text = "ACTIVE RELICS",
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
                                        contentDescription = relic.name,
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
                                        text = relic.name,
                                        color = theme.goldText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.6.sp
                                    )
                                    Text(
                                        text = relic.shortEffect,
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
                        text = "HOW TO PLAY",
                        color = theme.brassLight,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.2.sp,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    BriefingRuleRow(Icons.Rounded.RotateRight, "Tap a piece in the tray to rotate 90°", theme)
                    BriefingRuleRow(Icons.Rounded.GridView, "Drag pieces onto the 8×8 grid to clear rows & columns", theme)
                    BriefingRuleRow(Icons.Rounded.AutoAwesome, "Hit the goal score to clear the city & draft a Relic", theme)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            GoldenActionButton(text = "PLAY $cityName", onClick = onPlay, theme = theme)
        }
    }
}

@Composable
private fun BriefingRuleRow(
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
private fun RelicInfoCard(
    relic: RelicSpec,
    theme: CityVisualTheme,
    onClose: () -> Unit
) {
    val originCity = DestinationCatalog.byId(relic.originCityId).displayName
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
                    text = "${relic.rarity.label} · $originCity",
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
                    contentDescription = relic.name,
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
                text = relic.name,
                color = theme.goldText,
                fontFamily = FontFamily.Serif,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = relic.shortEffect,
                color = theme.warmCream,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            GoldenActionButton(text = "GOT IT", onClick = onClose, theme = theme)
        }
    }
}

@Composable
fun AppExitConfirmModal(
    onStay: () -> Unit,
    onExitApp: () -> Unit,
    theme: CityVisualTheme = CityThemes.LONDON
) {
    OrnateModalOverlay(onDismiss = onStay) {
        OrnateCard(theme = theme) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "EXIT GAME?",
                    color = theme.goldText,
                    fontFamily = FontFamily.Serif,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Are you sure you want to exit the game?",
                    color = theme.warmCream,
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                GoldenActionButton(text = "STAY", onClick = onStay, theme = theme)
                Spacer(modifier = Modifier.height(10.dp))
                GoldenActionButton(text = "EXIT", onClick = onExitApp, secondary = true, theme = theme)
            }
        }
    }
}

@Composable
private fun ExitToMenuConfirmCard(
    cityName: String,
    theme: CityVisualTheme,
    onKeepPlaying: () -> Unit,
    onExitToMenu: () -> Unit
) {
    OrnateCard(theme = theme) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "LEAVE GAME?",
                color = theme.goldText,
                fontFamily = FontFamily.Serif,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Return to the Main Menu?\nYour progress in $cityName is automatically saved.",
                color = theme.warmCream,
                fontSize = 13.5.sp,
                lineHeight = 19.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))
            GoldenActionButton(text = "KEEP PLAYING", onClick = onKeepPlaying, theme = theme)
            Spacer(modifier = Modifier.height(10.dp))
            GoldenActionButton(text = "MAIN MENU", onClick = onExitToMenu, secondary = true, theme = theme)
        }
    }
}

@Composable
private fun SettingsCard(
    musicEnabled: Boolean,
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    theme: CityVisualTheme,
    onToggleMusic: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleHaptics: () -> Unit,
    onClose: () -> Unit
) {
    OrnateCard(theme = theme) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "SETTINGS",
                color = theme.goldText,
                fontFamily = FontFamily.Serif,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Music",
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
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sound",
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
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Vibration",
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
            Spacer(modifier = Modifier.height(18.dp))
            GoldenActionButton(text = "DONE", onClick = onClose, theme = theme)
        }
    }
}
