package com.relicgrid.game

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.relicgrid.data.InMemoryRunStateRepository
import com.relicgrid.feedback.AndroidHapticsController
import com.relicgrid.feedback.AndroidSoundController
import com.relicgrid.game.ui.components.BottomNavTab
import com.relicgrid.game.ui.screens.AppScreen
import com.relicgrid.game.ui.screens.GameScreen
import com.relicgrid.game.ui.screens.GameViewModel
import com.relicgrid.game.ui.screens.HomeHubScreen
import com.relicgrid.game.ui.screens.RelicCodexScreen
import com.relicgrid.game.ui.screens.SettingsModalOverlay
import com.relicgrid.game.ui.screens.WorldMapScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)

        val haptics = AndroidHapticsController(applicationContext)
        val sound = AndroidSoundController(applicationContext)
        val repository = InMemoryRunStateRepository()

        setContent {
            val gameViewModel: GameViewModel = viewModel(
                factory = viewModelFactory {
                    initializer {
                        GameViewModel(
                            repository = repository,
                            haptics = haptics,
                            sound = sound
                        )
                    }
                }
            )
            val uiState by gameViewModel.uiState.collectAsStateWithLifecycle()

            val onSelectTab: (BottomNavTab) -> Unit = { tab ->
                when (tab) {
                    BottomNavTab.HOME -> gameViewModel.navigateTo(AppScreen.HOME)
                    BottomNavTab.MAP -> gameViewModel.navigateTo(AppScreen.MAP)
                    BottomNavTab.RELICS -> gameViewModel.navigateTo(AppScreen.RELICS)
                }
            }

            Box(modifier = Modifier.fillMaxSize()) {
                when (uiState.currentScreen) {
                    AppScreen.HOME -> {
                        HomeHubScreen(
                            activeCity = uiState.gameState.destination,
                            hasStartedRun = uiState.hasStartedRun,
                            clearedCityBestScores = uiState.clearedCityBestScores,
                            onContinueClick = gameViewModel::continueExpedition,
                            onNewExpeditionClick = gameViewModel::startNewExpedition,
                            onOpenMap = { gameViewModel.navigateTo(AppScreen.MAP) },
                            onOpenSettings = { gameViewModel.setSettingsOpen(true) },
                            onSelectTab = onSelectTab
                        )
                        if (uiState.isSettingsOpen) {
                            SettingsModalOverlay(
                                soundEnabled = uiState.soundEnabled,
                                hapticsEnabled = uiState.hapticsEnabled,
                                onToggleSound = gameViewModel::toggleSound,
                                onToggleHaptics = gameViewModel::toggleHaptics,
                                onClose = { gameViewModel.setSettingsOpen(false) }
                            )
                        }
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
                            onSelectTab = onSelectTab
                        )
                    }

                    AppScreen.PLAY -> {
                        GameScreen(viewModel = gameViewModel)
                    }
                }
            }
        }
    }
}
