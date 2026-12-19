package com.relicgrid.game

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.compose.viewModel
import com.relicgrid.data.InMemoryRunStateRepository
import com.relicgrid.feedback.AndroidHapticsController
import com.relicgrid.feedback.AndroidSoundController
import com.relicgrid.game.ui.screens.GameScreen
import com.relicgrid.game.ui.screens.GameViewModel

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
            GameScreen(viewModel = gameViewModel)
        }
    }
}
