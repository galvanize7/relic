package com.relicgrid.data

import com.relicgrid.engine.model.GameState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persistence boundary for active Expedition runs.
 * M1 uses an in-memory implementation; M4 (#15) swaps in DataStore offline persistence.
 */
interface RunStateRepository {
    val activeRun: StateFlow<GameState?>
    fun save(state: GameState)
    fun clear()
}

class InMemoryRunStateRepository : RunStateRepository {
    private val _activeRun = MutableStateFlow<GameState?>(null)
    override val activeRun: StateFlow<GameState?> = _activeRun.asStateFlow()

    override fun save(state: GameState) {
        _activeRun.value = state
    }

    override fun clear() {
        _activeRun.value = null
    }
}
