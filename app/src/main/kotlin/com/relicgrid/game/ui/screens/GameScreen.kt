package com.relicgrid.game.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.relicgrid.engine.model.GameStatus
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.seed.DailyShareFormatter
import com.relicgrid.engine.seed.DailyShareLabels
import com.relicgrid.game.monetization.RewardedAdState
import com.relicgrid.game.ui.components.AtmosphericLightRays
import com.relicgrid.game.ui.components.CityAmbientParticles
import com.relicgrid.game.ui.components.CityHeaderPlaque
import com.relicgrid.game.ui.components.OrnateRelicBar
import com.relicgrid.game.ui.components.PlayableBoardAndTray
import com.relicgrid.game.ui.i18n.LocalAppLanguage
import com.relicgrid.game.ui.i18n.LocalStrings
import com.relicgrid.game.ui.theme.StandaloneThemes
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GameScreen(viewModel: GameViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val game = uiState.gameState
    val theme = StandaloneThemes.resolve(game.destination.id, uiState.selectedThemeId)
    val s = LocalStrings.current
    val activeLang = LocalAppLanguage.current
    val context = LocalContext.current
    val localizedCityName = s.cityName(game.destination.id)
    val localizedTwistTitle = s.twistTitle(game.destination)
    val localizedTwistDesc = s.twistDescription(game.destination)
    var inspectedRelicId by remember { mutableStateOf<String?>(null) }

    BackHandler {
        when {
            uiState.rewardedAdState is RewardedAdState.Showing -> viewModel.dismissActiveRewardedAd()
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
            alpha = theme.backdropAlpha,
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
                        0f to theme.backdropTintTop,
                        0.32f to Color.Transparent,
                        1f to Color.Transparent
                    )
                )
        )

        // Layer 3: City-specific ambient particles
        CityAmbientParticles(
            modifier = Modifier.fillMaxSize(),
            particleStyle = game.destination.particleStyle,
            theme = theme
        )
        AtmosphericLightRays(modifier = Modifier.fillMaxSize(), theme = theme)

        // Layer 4 & 5: Adaptive HUD + Relic bar + interactive 8x8 board & tray
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(top = 8.dp, bottom = 4.dp)
        ) {
            val isWideLandscape = maxWidth >= 680.dp && maxWidth > maxHeight
            val dailySubtitle = if (uiState.isDailyMode) {
                "${s.dailySeed} · ${uiState.activeDailySpec?.displayDate ?: ""}"
            } else {
                null
            }

            if (isWideLandscape) {
                val maxBoardByWidth = (maxWidth * 0.56f - 24.dp).coerceAtMost(480.dp)
                val maxBoardByHeight = (maxHeight - 210.dp).coerceAtLeast(220.dp)
                val boardFrameSize = minOf(maxBoardByWidth, maxBoardByHeight).coerceAtLeast(220.dp)

                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.42f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CityHeaderPlaque(
                            cityName = localizedCityName,
                            score = game.score,
                            targetScore = game.destination.targetScore,
                            streak = game.streak,
                            onPauseClick = { viewModel.setPaused(true) },
                            onSettingsClick = { viewModel.setSettingsOpen(true) },
                            modifier = Modifier
                                .widthIn(max = 380.dp)
                                .graphicsLayer {
                                    alpha = headerAnim.value
                                    translationY = (1f - headerAnim.value) * -16.dp.toPx()
                                },
                            theme = theme,
                            subtitle = dailySubtitle
                        )

                        Spacer(modifier = Modifier.height(18.dp))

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
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Box(
                        modifier = Modifier
                            .weight(0.58f)
                            .fillMaxHeight(),
                        contentAlignment = Alignment.Center
                    ) {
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
                            },
                            boardFrameSize = boardFrameSize,
                            isCelebratingWin = game.status == GameStatus.CITY_CLEARED && !showCityClearedModal,
                            secondaryCalloutText = uiState.lastSecondaryCallout,
                            theme = theme
                        )
                    }
                }
            } else {
                val maxBoardByWidth = (maxWidth - 32.dp).coerceAtMost(500.dp)
                val maxBoardByHeight = (maxHeight - 384.dp).coerceAtLeast(220.dp)
                val boardFrameSize = minOf(maxBoardByWidth, maxBoardByHeight).coerceAtLeast(220.dp)

                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CityHeaderPlaque(
                        cityName = localizedCityName,
                        score = game.score,
                        targetScore = game.destination.targetScore,
                        streak = game.streak,
                        onPauseClick = { viewModel.setPaused(true) },
                        onSettingsClick = { viewModel.setSettingsOpen(true) },
                        modifier = Modifier
                            .widthIn(max = 520.dp)
                            .padding(horizontal = 16.dp)
                            .graphicsLayer {
                                alpha = headerAnim.value
                                translationY = (1f - headerAnim.value) * -20.dp.toPx()
                            },
                        theme = theme,
                        subtitle = dailySubtitle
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

                    Spacer(modifier = Modifier.weight(0.85f))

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

                    Spacer(modifier = Modifier.weight(0.18f))
                }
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
        val activeAd = uiState.rewardedAdState as? RewardedAdState.Showing
        when {
            activeAd != null -> {
                TestRewardedAdOverlay(
                    showing = activeAd,
                    theme = theme,
                    onDismissWithoutReward = viewModel::dismissActiveRewardedAd
                )
            }
            game.status == GameStatus.CITY_CLEARED && showCityClearedModal -> {
                if (uiState.isDailyMode) {
                    val dailyDate = uiState.activeDailySpec?.displayDate ?: ""
                    OrnateModalOverlay(onDismiss = {}) {
                        DailyClearedCard(
                            displayDate = dailyDate,
                            cityName = localizedCityName,
                            score = game.score,
                            dailyStreak = uiState.dailyStreak,
                            theme = theme,
                            board = game.board,
                            specialTiles = game.specialTiles,
                            onShareResult = {
                                val text = DailyShareFormatter.formatShareText(
                                    displayDate = dailyDate,
                                    cityName = localizedCityName,
                                    score = game.score,
                                    movesCount = game.movesCount,
                                    bestStreak = game.bestStreak,
                                    dailyStreak = uiState.dailyStreak,
                                    board = game.board,
                                    specialTiles = game.specialTiles,
                                    labels = DailyShareLabels(
                                        dailySeedLabel = s.dailySeed,
                                        pointsSuffix = s.pointsSuffix,
                                        movesLabel = s.shareMovesLabel,
                                        bestStreakLabel = s.shareBestLabel,
                                        dayStreakSuffix = s.shareDayStreakSuffix
                                    )
                                )
                                shareDailySeedResult(context, text, s.shareChooserTitle)
                            },
                            onReplayDaily = viewModel::restartCity,
                            onMainMenu = viewModel::confirmExitToHome
                        )
                    }
                } else {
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
            }
            game.status == GameStatus.OUT_OF_MOVES -> {
                OrnateModalOverlay(onDismiss = {}) {
                    OutOfMovesCard(
                        cityName = localizedCityName,
                        score = game.score,
                        targetScore = game.destination.targetScore,
                        canRevive = game.canRevive,
                        hasWorldPass = uiState.hasWorldPass,
                        theme = theme,
                        onRevive = viewModel::requestReviveCenterBlast,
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
                        cityName = localizedCityName,
                        targetScore = game.destination.targetScore,
                        twistTitle = localizedTwistTitle,
                        twistDescription = localizedTwistDesc,
                        obstacleCount = game.destination.obstacleCount,
                        equippedRelicIds = game.equippedRelicIds,
                        theme = theme,
                        onPlay = viewModel::dismissCityBriefing,
                        dailyDateLabel = if (uiState.isDailyMode) uiState.activeDailySpec?.displayDate else null
                    )
                }
            }
            uiState.isExitConfirmOpen -> {
                OrnateModalOverlay(onDismiss = { viewModel.setExitConfirmOpen(false) }) {
                    ExitToMenuConfirmCard(
                        cityName = localizedCityName,
                        theme = theme,
                        onKeepPlaying = { viewModel.setExitConfirmOpen(false) },
                        onExitToMenu = viewModel::confirmExitToHome,
                        isDailyMode = uiState.isDailyMode
                    )
                }
            }
            uiState.isPaused -> {
                OrnateModalOverlay(onDismiss = { viewModel.setPaused(false) }) {
                    PauseCard(
                        cityName = localizedCityName,
                        twistTitle = localizedTwistTitle,
                        twistDescription = localizedTwistDesc,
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
                    selectedLanguageCode = activeLang.code,
                    theme = theme,
                    hasWorldPass = uiState.hasWorldPass,
                    worldPassPriceLabel = uiState.worldPassPriceLabel,
                    billingInProgress = uiState.billingInProgress,
                    onToggleMusic = viewModel::toggleMusic,
                    onToggleSound = viewModel::toggleSound,
                    onToggleHaptics = viewModel::toggleHaptics,
                    onSelectLanguage = viewModel::selectLanguage,
                    onPurchaseWorldPass = viewModel::purchaseWorldPass,
                    onRestorePurchases = viewModel::restorePurchases,
                    onClose = { viewModel.setSettingsOpen(false) }
                )
            }
        }
    }
}

