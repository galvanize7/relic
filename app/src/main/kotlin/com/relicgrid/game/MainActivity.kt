package com.relicgrid.game

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.relicgrid.data.DataStoreExpeditionRepository
import com.relicgrid.engine.seed.DailySeed
import com.relicgrid.engine.seed.DailyShareFormatter
import com.relicgrid.engine.seed.DailyShareLabels
import com.relicgrid.feedback.AndroidHapticsController
import com.relicgrid.feedback.AndroidMusicController
import com.relicgrid.feedback.AndroidSoundController
import com.relicgrid.game.ui.components.BottomNavTab
import com.relicgrid.game.ui.i18n.AppLanguage
import com.relicgrid.game.ui.i18n.LocalAppLanguage
import com.relicgrid.game.ui.i18n.LocalStrings
import com.relicgrid.game.ui.i18n.stringsFor
import com.relicgrid.game.ui.screens.AppExitConfirmModal
import com.relicgrid.game.ui.screens.AppScreen
import com.relicgrid.game.ui.screens.CompanySplashScreen
import com.relicgrid.game.ui.screens.GameScreen
import com.relicgrid.game.ui.screens.GameViewModel
import com.relicgrid.game.ui.screens.HomeHubScreen
import com.relicgrid.game.ui.screens.RelicCodexScreen
import com.relicgrid.game.ui.screens.SettingsModalOverlay
import com.relicgrid.game.ui.screens.StatsAchievementsModalOverlay
import com.relicgrid.game.ui.screens.ThemesScreen
import com.relicgrid.game.ui.screens.WorldMapScreen
import com.relicgrid.game.ui.screens.shareDailySeedResult
import com.relicgrid.game.ui.theme.AtlasGridTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        setContent {
            val gameViewModel: GameViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        val appContext = applicationContext
                        GameViewModel(
                            repository = DataStoreExpeditionRepository.getInstance(appContext),
                            haptics = AndroidHapticsController(appContext),
                            sound = AndroidSoundController(appContext),
                            music = AndroidMusicController()
                        )
                    }
                }
            )
            val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()
            var showAppExitConfirm by remember { mutableStateOf(false) }
            var showCompanySplash by rememberSaveable { mutableStateOf(true) }
            val lifecycleOwner = LocalLifecycleOwner.current
            var isActivityStarted by remember {
                mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED))
            }

            LaunchedEffect(uiState.currentScreen) {
                if (uiState.currentScreen != AppScreen.HOME) {
                    showAppExitConfirm = false
                }
            }

            // Delay music until after the SanTech Games splash finishes and Main Menu is loaded
            LaunchedEffect(isActivityStarted, showCompanySplash) {
                gameViewModel.setAppForeground(isActivityStarted && !showCompanySplash)
            }

            DisposableEffect(lifecycleOwner, gameViewModel) {
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> isActivityStarted = true
                        Lifecycle.Event.ON_STOP -> isActivityStarted = false
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    gameViewModel.setAppForeground(false)
                }
            }

            BackHandler(enabled = uiState.currentScreen == AppScreen.HOME) {
                when {
                    uiState.isStatsOpen -> gameViewModel.setStatsOpen(false)
                    uiState.isSettingsOpen -> gameViewModel.setSettingsOpen(false)
                    showAppExitConfirm -> showAppExitConfirm = false
                    else -> showAppExitConfirm = true
                }
            }
            BackHandler(
                enabled = uiState.currentScreen == AppScreen.MAP ||
                    uiState.currentScreen == AppScreen.RELICS ||
                    uiState.currentScreen == AppScreen.THEMES
            ) {
                gameViewModel.navigateTo(AppScreen.HOME)
            }

            val onSelectTab: (BottomNavTab) -> Unit = { tab ->
                showAppExitConfirm = false
                when (tab) {
                    BottomNavTab.HOME -> gameViewModel.navigateTo(AppScreen.HOME)
                    BottomNavTab.MAP -> gameViewModel.navigateTo(AppScreen.MAP)
                    BottomNavTab.RELICS -> gameViewModel.navigateTo(AppScreen.RELICS)
                    BottomNavTab.THEMES -> gameViewModel.navigateTo(AppScreen.THEMES)
                }
            }

            val todayKey = DailySeed.todayDateKey()
            val todayDaily = remember(todayKey) { DailySeed.challengeForDate(todayKey) }
            val visibleDailyStreak = DailySeed.effectiveStreak(
                lastClearedDateKey = uiState.lastDailyClearedDateKey,
                storedStreak = uiState.dailyStreak,
                todayDateKey = todayKey
            )
            val isDailyClearedToday = uiState.lastDailyClearedDateKey == todayKey
            val todayDailyBestScore = uiState.dailyBestScores[todayKey]

            val activeLanguage = remember(uiState.languageCode) {
                AppLanguage.resolve(uiState.languageCode)
            }
            val localizedStrings = remember(activeLanguage) { stringsFor(activeLanguage) }

            CompositionLocalProvider(
                LocalAppLanguage provides activeLanguage,
                LocalStrings provides localizedStrings
            ) {
            AtlasGridTheme {
                Crossfade(
                    targetState = showCompanySplash,
                    animationSpec = tween(480, easing = FastOutSlowInEasing),
                    label = "companySplashTransition"
                ) { inSplash ->
                    if (inSplash) {
                        CompanySplashScreen(onFinished = { showCompanySplash = false })
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            AnimatedContent(
                                targetState = uiState.currentScreen,
                                label = "screenTransition",
                                transitionSpec = {
                                    when {
                                        targetState == AppScreen.PLAY -> {
                                            (fadeIn(tween(420, easing = FastOutSlowInEasing)) +
                                                scaleIn(initialScale = 0.92f, animationSpec = tween(460, easing = FastOutSlowInEasing))) togetherWith
                                                (fadeOut(tween(300)) + scaleOut(targetScale = 1.07f, animationSpec = tween(360)))
                                        }
                                        initialState == AppScreen.PLAY -> {
                                            (fadeIn(tween(300)) +
                                                scaleIn(initialScale = 1.04f, animationSpec = tween(320))) togetherWith
                                                (fadeOut(tween(260)) + scaleOut(targetScale = 0.95f, animationSpec = tween(280)))
                                        }
                                        else -> fadeIn(tween(220)) togetherWith fadeOut(tween(180))
                                    }
                                }
                            ) { screen ->
                                when (screen) {
                                    AppScreen.HOME -> {
                                        HomeHubScreen(
                                            activeCity = uiState.gameState.destination,
                                            hasStartedRun = uiState.hasStartedRun,
                                            clearedCityBestScores = uiState.clearedCityBestScores,
                                            todayDaily = todayDaily,
                                            dailyStreak = visibleDailyStreak,
                                            isDailyClearedToday = isDailyClearedToday,
                                            todayDailyBestScore = todayDailyBestScore,
                                            onContinueClick = gameViewModel::continueExpedition,
                                            onNewExpeditionClick = gameViewModel::startNewExpedition,
                                            onPlayDailyClick = gameViewModel::startDailyChallenge,
                                            onShareDailyClick = {
                                                val best = todayDailyBestScore ?: todayDaily.targetScore
                                                val text = DailyShareFormatter.formatShareText(
                                                    displayDate = todayDaily.displayDate,
                                                    cityName = localizedStrings.cityName(todayDaily.destination.id),
                                                    score = best,
                                                    movesCount = 0,
                                                    bestStreak = 0,
                                                    dailyStreak = visibleDailyStreak,
                                                    labels = DailyShareLabels(
                                                        dailySeedLabel = localizedStrings.dailySeed,
                                                        pointsSuffix = localizedStrings.pointsSuffix,
                                                        movesLabel = localizedStrings.shareMovesLabel,
                                                        bestStreakLabel = localizedStrings.shareBestLabel,
                                                        dayStreakSuffix = localizedStrings.shareDayStreakSuffix
                                                    )
                                                )
                                                shareDailySeedResult(
                                                    this@MainActivity,
                                                    text,
                                                    localizedStrings.shareChooserTitle
                                                )
                                            },
                                            onOpenStats = { gameViewModel.setStatsOpen(true) },
                                            onOpenMap = { gameViewModel.navigateTo(AppScreen.MAP) },
                                            onOpenSettings = { gameViewModel.setSettingsOpen(true) },
                                            onSelectTab = onSelectTab
                                        )
                                    }

                                    AppScreen.MAP -> {
                                        WorldMapScreen(
                                            selectedFilter = uiState.selectedMapFilter,
                                            selectedCityId = uiState.selectedMapCityId,
                                            unlockedCityIds = uiState.unlockedCityIds,
                                            clearedCityBestScores = uiState.clearedCityBestScores,
                                            onSelectFilter = gameViewModel::selectMapFilter,
                                            onSelectCity = gameViewModel::selectMapCity,
                                            onFlyToCity = { cityId -> gameViewModel.flyToCity(cityId) },
                                            onSelectTab = onSelectTab
                                        )
                                    }

                                    AppScreen.RELICS -> {
                                        RelicCodexScreen(
                                            equippedRelicIds = uiState.expeditionRelicIds,
                                            clearedCityIds = uiState.clearedCityBestScores.keys,
                                            onSelectTab = onSelectTab
                                        )
                                    }

                                    AppScreen.THEMES -> {
                                        ThemesScreen(
                                            selectedThemeId = uiState.selectedThemeId,
                                            onSelectTheme = gameViewModel::selectTheme,
                                            onSelectTab = onSelectTab
                                        )
                                    }

                                    AppScreen.PLAY -> {
                                        GameScreen(viewModel = gameViewModel)
                                    }
                                }
                            }

                            if (uiState.currentScreen == AppScreen.HOME && uiState.isStatsOpen) {
                                StatsAchievementsModalOverlay(
                                    stats = uiState.stats,
                                    clearedCityIds = uiState.clearedCityBestScores.keys,
                                    currentDailyStreak = visibleDailyStreak,
                                    onClose = { gameViewModel.setStatsOpen(false) }
                                )
                            } else if (uiState.currentScreen == AppScreen.HOME && uiState.isSettingsOpen) {
                                SettingsModalOverlay(
                                    musicEnabled = uiState.musicEnabled,
                                    soundEnabled = uiState.soundEnabled,
                                    hapticsEnabled = uiState.hapticsEnabled,
                                    selectedLanguageCode = activeLanguage.code,
                                    showWorldPass = uiState.isMonetizationEnabled,
                                    hasWorldPass = uiState.hasWorldPass,
                                    worldPassPriceLabel = uiState.worldPassPriceLabel,
                                    billingInProgress = uiState.billingInProgress,
                                    onToggleMusic = gameViewModel::toggleMusic,
                                    onToggleSound = gameViewModel::toggleSound,
                                    onToggleHaptics = gameViewModel::toggleHaptics,
                                    onSelectLanguage = gameViewModel::selectLanguage,
                                    onPurchaseWorldPass = gameViewModel::purchaseWorldPass,
                                    onRestorePurchases = gameViewModel::restorePurchases,
                                    onClose = { gameViewModel.setSettingsOpen(false) }
                                )
                            } else if (uiState.currentScreen == AppScreen.HOME && showAppExitConfirm) {
                                AppExitConfirmModal(
                                    onStay = { showAppExitConfirm = false },
                                    onExitApp = { finish() }
                                )
                            }
                        }
                    }
                }
            }
            }
        }
    }
}
