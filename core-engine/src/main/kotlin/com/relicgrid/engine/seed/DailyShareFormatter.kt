package com.relicgrid.engine.seed

import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.GridPos
import com.relicgrid.engine.model.SpecialTileType
import java.util.Locale

data class DailyShareLabels(
    val appTitle: String = "Atlas Grid",
    val dailySeedLabel: String = "DAILY SEED",
    val pointsSuffix: String = "PTS",
    val movesLabel: String = "moves",
    val bestStreakLabel: String = "best",
    val dayStreakSuffix: String = "d streak"
)

/**
 * Pure Kotlin Wordle-style share card formatter for completed Daily Seed runs.
 * Renders an 8x8 jewel emoji mosaic of the finishing board alongside score, moves, and streak.
 */
object DailyShareFormatter {
    fun formatBoardMosaic(
        board: BoardState,
        specialTiles: Map<GridPos, SpecialTileType> = emptyMap()
    ): String = buildString {
        for (row in 0 until BoardState.BOARD_SIZE) {
            if (row > 0) append('\n')
            for (col in 0 until BoardState.BOARD_SIZE) {
                val pos = GridPos(row, col)
                val glyph = when {
                    specialTiles[pos] == SpecialTileType.OBSTACLE -> "🪨"
                    else -> when (board.cellAt(row, col)) {
                        BlockColor.CRIMSON -> "🟥"
                        BlockColor.SAPPHIRE -> "🟦"
                        BlockColor.GOLD -> "🟨"
                        BlockColor.EMERALD -> "🟩"
                        null -> "⬛"
                    }
                }
                append(glyph)
            }
        }
    }

    fun formatShareText(
        displayDate: String,
        cityName: String,
        score: Int,
        movesCount: Int,
        bestStreak: Int,
        dailyStreak: Int,
        board: BoardState? = null,
        specialTiles: Map<GridPos, SpecialTileType> = emptyMap(),
        labels: DailyShareLabels = DailyShareLabels()
    ): String = buildString {
        append("🌍 ")
        append(labels.appTitle)
        append(" — ")
        append(labels.dailySeedLabel)
        append(" (")
        append(displayDate)
        append(")\n")

        append("📍 ")
        append(cityName)
        append(" · ")
        append(String.format(Locale.US, "%,d", score))
        append(' ')
        append(labels.pointsSuffix)
        append('\n')

        val metaParts = mutableListOf<String>()
        if (dailyStreak > 0) {
            metaParts.add("🔥 $dailyStreak${labels.dayStreakSuffix}")
        }
        if (movesCount > 0) {
            metaParts.add("🧩 $movesCount ${labels.movesLabel}")
        }
        if (bestStreak >= 2) {
            metaParts.add("⚡ ${labels.bestStreakLabel} ×$bestStreak")
        }
        if (metaParts.isNotEmpty()) {
            append(metaParts.joinToString(" · "))
            append('\n')
        }

        if (board != null) {
            append('\n')
            append(formatBoardMosaic(board, specialTiles))
        }
    }.trimEnd()
}
