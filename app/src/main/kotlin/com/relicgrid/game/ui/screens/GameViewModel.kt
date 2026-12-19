package com.relicgrid.game.ui.screens

import androidx.lifecycle.ViewModel
import com.relicgrid.data.InMemoryRunStateRepository
import com.relicgrid.data.RunStateRepository
import com.relicgrid.engine.engine.GameEngine
import com.relicgrid.engine.model.ClearPreview
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.GameState
import com.relicgrid.engine.model.GameStatus
import com.relicgrid.feedback.HapticsController
import com.relicgrid.feedback.SoundController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.concurrent.atomic.AtomicLong

data class GameUiState(
    val gameState: GameState,
    val selectedTrayIndex: Int? = null,
    val preview: ClearPreview? = null,
    val isPaused: Boolean = false,
    val isSettingsOpen: Boolean = false,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val lastPopupText: String? = null,
    val lastPopupId: Long = 0L
)

class GameViewModel(
    private val engine: GameEngine = GameEngine(),
    private val repository: RunStateRepository = InMemoryRunStateRepository(),
    private val haptics: HapticsController? = null,
    private val sound: SoundController? = null
) : ViewModel() {

    private val popupCounter = AtomicLong(0L)
    private var runCounter = System.currentTimeMillis()

    private val _uiState = MutableStateFlow(
        GameUiState(
            gameState = engine.newGame(DestinationCatalog.LONDON, seed = runCounter).also {
                repository.save(it)
            }
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun selectTrayPiece(index: Int?) {
        _uiState.update { it.copy(selectedTrayIndex = index, preview = null) }
    }

    fun onPickupHaptic() {
        haptics?.onPiecePickup()
        sound?.onPiecePickup()
    }

    fun updatePreview(trayIndex: Int, anchorRow: Int, anchorCol: Int) {
        val current = _uiState.value
        val nextPreview = engine.previewPlacement(current.gameState, trayIndex, anchorRow, anchorCol)
        if (nextPreview.isValid && nextPreview != current.preview) {
            haptics?.onSnapHover()
        }
        _uiState.update {
            it.copy(preview = if (nextPreview.isValid) nextPreview else null)
        }
    }

    fun clearPreview() {
        _uiState.update { it.copy(preview = null) }
    }

    fun placePiece(trayIndex: Int, anchorRow: Int, anchorCol: Int) {
        val current = _uiState.value
        val result = engine.placePiece(current.gameState, trayIndex, anchorRow, anchorCol)
        if (!result.accepted) {
            haptics?.onError()
            sound?.onError()
            _uiState.update { it.copy(preview = null) }
            return
        }

        val event = result.event
        if (event != null) {
            sound?.onPiecePlaced(event.placedCells.size)
            when {
                event.cityCleared -> {
                    haptics?.onCityCleared()
                    sound?.onCityCleared()
                }
                event.linesCleared > 0 -> {
                    haptics?.onLineCleared(event.linesCleared)
                    sound?.onLineCleared(event.linesCleared, event.streakAfter)
                }
                else -> haptics?.onPiecePlaced()
            }
        }
        repository.save(result.state)

        val popupText = when {
            event == null -> null
            event.linesCleared >= 2 && event.streakAfter >= 2 -> "+${event.pointsAwarded}  ×${event.streakAfter}!"
            event.linesCleared >= 2 -> "+${event.pointsAwarded}  COMBO!"
            event.linesCleared == 1 && event.streakAfter >= 2 -> "+${event.pointsAwarded}  ×${event.streakAfter}"
            else -> "+${event.pointsAwarded}"
        }

        _uiState.update {
            it.copy(
                gameState = result.state,
                selectedTrayIndex = null,
                preview = null,
                lastPopupText = popupText,
                lastPopupId = popupCounter.incrementAndGet()
            )
        }
    }

    fun undo() {
        val current = _uiState.value
        if (!current.gameState.canUndo) return
        val next = engine.undo(current.gameState)
        repository.save(next)
        haptics?.onPiecePickup()
        sound?.onPiecePickup()
        _uiState.update {
            it.copy(gameState = next, selectedTrayIndex = null, preview = null)
        }
    }

    fun swapTray() {
        val current = _uiState.value
        if (!current.gameState.canSwap) return
        val next = engine.swapTray(current.gameState)
        repository.save(next)
        haptics?.onPiecePickup()
        sound?.onPiecePickup()
        _uiState.update {
            it.copy(gameState = next, selectedTrayIndex = null, preview = null)
        }
    }

    fun rotateSelectedPiece() {
        transformSelectedPiece(engine::rotateTrayPiece)
    }

    fun mirrorSelectedPiece() {
        transformSelectedPiece(engine::mirrorTrayPiece)
    }

    private fun transformSelectedPiece(transform: (GameState, Int) -> GameState) {
        val current = _uiState.value
        if (current.gameState.status != GameStatus.PLAYING) return
        val selected = current.selectedTrayIndex
        val targetIndex = if (selected != null && current.gameState.tray.getOrNull(selected)?.isPlaced == false) {
            selected
        } else {
            current.gameState.tray.indexOfFirst { !it.isPlaced }
        }
        if (targetIndex < 0) return

        val next = transform(current.gameState, targetIndex)
        repository.save(next)
        haptics?.onPiecePickup()
        sound?.onPieceRotate()
        _uiState.update {
            it.copy(gameState = next, selectedTrayIndex = targetIndex, preview = null)
        }
    }

    fun reviveCenterBlast() {
        val current = _uiState.value
        if (!current.gameState.canRevive) return
        val next = engine.reviveCenterBlast(current.gameState)
        repository.save(next)
        haptics?.onLineCleared(3)
        sound?.onLineCleared(lines = 3, streak = 1)
        _uiState.update {
            it.copy(
                gameState = next,
                selectedTrayIndex = null,
                preview = null,
                lastPopupText = "4×4 BLAST!",
                lastPopupId = popupCounter.incrementAndGet()
            )
        }
    }

    fun restartCity() {
        runCounter += 1L
        val fresh = engine.newGame(DestinationCatalog.LONDON, seed = runCounter)
        repository.save(fresh)
        _uiState.value = GameUiState(
            gameState = fresh,
            soundEnabled = _uiState.value.soundEnabled,
            hapticsEnabled = _uiState.value.hapticsEnabled
        )
    }

    fun setPaused(paused: Boolean) {
        _uiState.update { it.copy(isPaused = paused, isSettingsOpen = false) }
    }

    fun setSettingsOpen(open: Boolean) {
        _uiState.update { it.copy(isSettingsOpen = open, isPaused = false) }
    }

    fun toggleSound() {
        val next = !_uiState.value.soundEnabled
        sound?.enabled = next
        _uiState.update { it.copy(soundEnabled = next) }
    }

    fun toggleHaptics() {
        val next = !_uiState.value.hapticsEnabled
        haptics?.enabled = next
        _uiState.update { it.copy(hapticsEnabled = next) }
    }

    fun dismissOverlays() {
        val status = _uiState.value.gameState.status
        if (status == GameStatus.PLAYING) {
            _uiState.update { it.copy(isPaused = false, isSettingsOpen = false) }
        }
    }

    override fun onCleared() {
        sound?.release()
        super.onCleared()
    }
}
