package com.relicgrid.engine.model

enum class GameStatus {
    PLAYING,
    CITY_CLEARED,
    OUT_OF_MOVES
}

enum class SpecialTileType {
    STARLIGHT,
    EMBER,
    DIYA_LAMP,
    SPOTLIGHT,

    /** Carved stone obstacle: blocks placement, counts as filled, shatters when its row/column clears. */
    OBSTACLE
}

data class UndoSnapshot(
    val board: BoardState,
    val tray: List<TrayPiece>,
    val score: Int,
    val streak: Int,
    val bestStreak: Int,
    val movesCount: Int,
    val rngState: Long,
    val nextPieceId: Long,
    val status: GameStatus,
    val specialTiles: Map<GridPos, SpecialTileType> = emptyMap(),
    val clearTurnsCount: Int = 0
)

data class MoveEvent(
    val placedCells: Set<GridPos>,
    val clearingRows: Set<Int>,
    val clearingCols: Set<Int>,
    val clearedCells: Set<GridPos>,
    val pointsAwarded: Int,
    val streakAfter: Int,
    val cityCleared: Boolean,
    val clearedCellColors: Map<GridPos, BlockColor> = emptyMap(),
    val relicTriggers: List<RelicTriggerEvent> = emptyList(),
    val twistCallout: String? = null,
    val extraBlastedCells: Set<GridPos> = emptySet()
) {
    val linesCleared: Int = clearingRows.size + clearingCols.size
}

data class MoveResult(
    val state: GameState,
    val accepted: Boolean,
    val event: MoveEvent? = null
)

data class GameState(
    val destination: DestinationSpec,
    val board: BoardState,
    val tray: List<TrayPiece>,
    val score: Int,
    val streak: Int,
    val bestStreak: Int,
    val movesCount: Int,
    val status: GameStatus,
    val freeUndosRemaining: Int,
    val freeSwapsRemaining: Int,
    val freeRevivesRemaining: Int,
    val equippedRelicIds: List<String>,
    val rngState: Long,
    val nextPieceId: Long,
    val undoSnapshot: UndoSnapshot? = null,
    val lastMoveEvent: MoveEvent? = null,
    val specialTiles: Map<GridPos, SpecialTileType> = emptyMap(),
    val clearTurnsCount: Int = 0
) {
    val canUndo: Boolean
        get() = undoSnapshot != null && freeUndosRemaining > 0 && status != GameStatus.CITY_CLEARED

    val canSwap: Boolean
        get() = freeSwapsRemaining > 0 && status == GameStatus.PLAYING

    val canRevive: Boolean
        get() = freeRevivesRemaining > 0 && status == GameStatus.OUT_OF_MOVES

    /** Active golden bonus row index (0..7) for Beijing (every 5th move) & New York (rotates every 3 moves). */
    fun activeGoldenRow(): Int? = when (destination.boardModifier) {
        StageModifier.DRAGON_LINE -> {
            if (movesCount > 0 && movesCount % 5 == 4) ((movesCount / 5) * 3 + 2) % BoardState.BOARD_SIZE else null
        }
        StageModifier.FINALE_RUSH -> ((movesCount / 3) * 3 + 3) % BoardState.BOARD_SIZE
        else -> null
    }
}
