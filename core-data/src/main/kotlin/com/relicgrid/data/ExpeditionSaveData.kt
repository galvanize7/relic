package com.relicgrid.data

import com.relicgrid.engine.engine.RelicDraftOffer
import com.relicgrid.engine.model.GameState
import com.relicgrid.engine.stats.ExpeditionStats

data class ExpeditionSaveData(
    val gameState: GameState,
    val hasStartedRun: Boolean,
    val unlockedCityIds: Set<String>,
    val clearedCityBestScores: Map<String, Int>,
    val expeditionRelicIds: List<String>,
    val activeDraftOffer: RelicDraftOffer?,
    val soundEnabled: Boolean,
    val hapticsEnabled: Boolean,
    val musicEnabled: Boolean = true,
    val selectedThemeId: String = "expedition",
    val dailyStreak: Int = 0,
    val lastDailyClearedDateKey: Int = 0,
    val dailyBestScores: Map<Int, Int> = emptyMap(),
    val languageCode: String = "",
    val stats: ExpeditionStats = ExpeditionStats(),
    val hasWorldPass: Boolean = false
)
