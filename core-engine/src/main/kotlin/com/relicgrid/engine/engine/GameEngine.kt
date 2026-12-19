package com.relicgrid.engine.engine

import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.GridPos
import com.relicgrid.engine.model.SpecialTileType
import com.relicgrid.engine.model.ClearPreview
import com.relicgrid.engine.model.DestinationSpec
import com.relicgrid.engine.model.GameState
import com.relicgrid.engine.model.GameStatus
import com.relicgrid.engine.model.MoveEvent
import com.relicgrid.engine.model.MoveResult
import com.relicgrid.engine.model.PieceShape
import com.relicgrid.engine.model.StageModifier
import com.relicgrid.engine.model.TrayPiece
import com.relicgrid.engine.model.UndoSnapshot
import com.relicgrid.engine.seed.SeededRandom
import kotlin.math.roundToInt

class GameEngine(
    private val trayGenerator: FairTrayGenerator = FairTrayGenerator(),
    private val relicPipeline: RelicPipeline = RelicPipeline()
) {
    fun newGame(
        destination: DestinationSpec,
        seed: Long,
        initialBoard: BoardState = BoardState(),
        initialRelics: List<String> = listOf(destination.signatureRelicId),
        initialFreeUndos: Int = INITIAL_FREE_UNDOS,
        initialFreeSwaps: Int = INITIAL_FREE_SWAPS,
        initialFreeRevives: Int = INITIAL_FREE_REVIVES
    ): GameState {
        val rng = SeededRandom(seed)
        val (startBoard, obstacleTiles) = placeObstacles(initialBoard, destination.obstacleCount, rng)
        val (tray, nextId) = trayGenerator.generateTray(startBoard, rng, nextInstanceId = 1L)
        val specialTiles = relicPipeline.spawnInitialSpecialTiles(destination, startBoard, rng) + obstacleTiles
        val freeUndos = if (destination.boardModifier == StageModifier.MERMAID_SHIELD) {
            initialFreeUndos + 1
        } else {
            initialFreeUndos
        }
        val status = computeStatus(startBoard, tray, score = 0, targetScore = destination.targetScore)

        return GameState(
            destination = destination,
            board = startBoard,
            tray = tray,
            score = 0,
            streak = 0,
            bestStreak = 0,
            movesCount = 0,
            status = status,
            freeUndosRemaining = freeUndos,
            freeSwapsRemaining = initialFreeSwaps,
            freeRevivesRemaining = initialFreeRevives,
            equippedRelicIds = initialRelics,
            rngState = rng.snapshot(),
            nextPieceId = nextId,
            undoSnapshot = null,
            lastMoveEvent = null,
            specialTiles = specialTiles
        )
    }

    /**
     * Places [count] carved stone obstacles on empty interior cells, never sharing a row or column,
     * so no line is pre-completed and the board stays fair. Consumes no RNG when [count] is 0.
     */
    private fun placeObstacles(
        board: BoardState,
        count: Int,
        rng: SeededRandom
    ): Pair<BoardState, Map<GridPos, SpecialTileType>> {
        if (count <= 0) return board to emptyMap()
        val cells = board.cells.toMutableList()
        val placed = linkedMapOf<GridPos, SpecialTileType>()
        val usedRows = mutableSetOf<Int>()
        val usedCols = mutableSetOf<Int>()
        val candidates = mutableListOf<GridPos>()
        for (r in 1 until BoardState.BOARD_SIZE - 1) {
            for (c in 1 until BoardState.BOARD_SIZE - 1) {
                if (board.cellAt(r, c) == null) candidates.add(GridPos(r, c))
            }
        }
        while (placed.size < count && candidates.isNotEmpty()) {
            val pick = candidates.removeAt(rng.nextInt(candidates.size))
            if (pick.row in usedRows || pick.col in usedCols) continue
            usedRows.add(pick.row)
            usedCols.add(pick.col)
            cells[pick.row * BoardState.BOARD_SIZE + pick.col] = OBSTACLE_COLOR
            placed[pick] = SpecialTileType.OBSTACLE
        }
        return BoardState(cells) to placed
    }

    fun previewPlacement(
        state: GameState,
        trayIndex: Int,
        anchorRow: Int,
        anchorCol: Int
    ): ClearPreview {
        if (state.status != GameStatus.PLAYING) return ClearPreview.invalid(anchorRow, anchorCol)
        val piece = state.tray.getOrNull(trayIndex) ?: return ClearPreview.invalid(anchorRow, anchorCol)
        if (piece.isPlaced) return ClearPreview.invalid(anchorRow, anchorCol)
        return state.board.previewClears(piece.shape, anchorRow, anchorCol)
    }

    fun placePiece(
        state: GameState,
        trayIndex: Int,
        anchorRow: Int,
        anchorCol: Int
    ): MoveResult {
        if (state.status != GameStatus.PLAYING) return MoveResult(state, accepted = false)
        val piece = state.tray.getOrNull(trayIndex) ?: return MoveResult(state, accepted = false)
        if (piece.isPlaced) return MoveResult(state, accepted = false)
        if (!state.board.canPlace(piece.shape, anchorRow, anchorCol)) {
            return MoveResult(state, accepted = false)
        }

        val undo = UndoSnapshot(
            board = state.board,
            tray = state.tray,
            score = state.score,
            streak = state.streak,
            bestStreak = state.bestStreak,
            movesCount = state.movesCount,
            rngState = state.rngState,
            nextPieceId = state.nextPieceId,
            status = state.status,
            specialTiles = state.specialTiles
        )

        val outcome = state.board.placeAndClear(piece.shape, piece.color, anchorRow, anchorCol)
        val nextStreak = if (outcome.linesCleared > 0) state.streak + 1 else 0
        val nextBestStreak = maxOf(state.bestStreak, nextStreak)
        val nextMovesCount = state.movesCount + 1

        val rng = SeededRandom.fromRawState(state.rngState)
        val pipelineResult = relicPipeline.evaluateMove(
            destination = state.destination,
            equippedRelicIds = state.equippedRelicIds,
            tilesPlaced = piece.shape.tileCount,
            nextMovesCount = nextMovesCount,
            outcome = outcome,
            specialTiles = state.specialTiles,
            streakAfter = nextStreak,
            rng = rng
        )

        val nextScore = state.score + pipelineResult.pointsAwarded

        val otherPieces = state.tray.filterIndexed { idx, _ -> idx != trayIndex }
        val replacement = trayGenerator.generateReplacementPiece(
            board = pipelineResult.boardAfter,
            otherPieces = otherPieces,
            rng = rng,
            instanceId = state.nextPieceId
        )
        val nextTray = state.tray.mapIndexed { idx, existing ->
            if (idx == trayIndex) replacement else existing
        }
        val nextPieceId = state.nextPieceId + 1L

        val nextStatus = computeStatus(
            board = pipelineResult.boardAfter,
            tray = nextTray,
            score = nextScore,
            targetScore = state.destination.targetScore
        )

        val event = MoveEvent(
            placedCells = outcome.placedCells,
            clearingRows = outcome.clearingRows,
            clearingCols = outcome.clearingCols,
            clearedCells = outcome.clearedCells,
            pointsAwarded = pipelineResult.pointsAwarded,
            streakAfter = nextStreak,
            cityCleared = nextStatus == GameStatus.CITY_CLEARED,
            clearedCellColors = pipelineResult.mergedClearedColors,
            relicTriggers = pipelineResult.relicTriggers,
            twistCallout = pipelineResult.twistCallout,
            extraBlastedCells = pipelineResult.extraBlastedCells
        )

        val nextState = state.copy(
            board = pipelineResult.boardAfter,
            tray = nextTray,
            score = nextScore,
            streak = nextStreak,
            bestStreak = nextBestStreak,
            movesCount = nextMovesCount,
            status = nextStatus,
            rngState = rng.snapshot(),
            nextPieceId = nextPieceId,
            undoSnapshot = undo,
            lastMoveEvent = event,
            specialTiles = pipelineResult.specialTilesAfter
        )

        return MoveResult(state = nextState, accepted = true, event = event)
    }

    fun undo(state: GameState): GameState {
        val snapshot = state.undoSnapshot ?: return state
        if (!state.canUndo) return state

        return state.copy(
            board = snapshot.board,
            tray = snapshot.tray,
            score = snapshot.score,
            streak = snapshot.streak,
            bestStreak = snapshot.bestStreak,
            movesCount = snapshot.movesCount,
            rngState = snapshot.rngState,
            nextPieceId = snapshot.nextPieceId,
            status = snapshot.status,
            specialTiles = snapshot.specialTiles,
            freeUndosRemaining = state.freeUndosRemaining - 1,
            undoSnapshot = null,
            lastMoveEvent = null
        )
    }

    fun rotateTrayPiece(state: GameState, trayIndex: Int): GameState =
        transformTrayPiece(state, trayIndex) { it.rotated90Cw() }

    fun mirrorTrayPiece(state: GameState, trayIndex: Int): GameState =
        transformTrayPiece(state, trayIndex) { it.mirroredHorizontal() }

    private fun transformTrayPiece(
        state: GameState,
        trayIndex: Int,
        transform: (PieceShape) -> PieceShape
    ): GameState {
        if (state.status != GameStatus.PLAYING) return state
        val piece = state.tray.getOrNull(trayIndex) ?: return state
        if (piece.isPlaced) return state

        val updatedTray = state.tray.mapIndexed { idx, existing ->
            if (idx == trayIndex) existing.copy(shape = transform(existing.shape)) else existing
        }
        return state.copy(tray = updatedTray)
    }

    fun swapTray(state: GameState): GameState {
        if (!state.canSwap) return state
        val rng = SeededRandom.fromRawState(state.rngState)
        val (freshTray, nextId) = trayGenerator.generateTray(state.board, rng, state.nextPieceId)
        val nextStatus = computeStatus(state.board, freshTray, state.score, state.destination.targetScore)

        return state.copy(
            tray = freshTray,
            status = nextStatus,
            freeSwapsRemaining = state.freeSwapsRemaining - 1,
            rngState = rng.snapshot(),
            nextPieceId = nextId,
            lastMoveEvent = null
        )
    }

    fun reviveCenterBlast(state: GameState): GameState {
        if (!state.canRevive) return state
        val blasted = state.board.clearCenter4x4()
        val rng = SeededRandom.fromRawState(state.rngState)
        val hasMove = hasAnyPlayableTrayPiece(blasted, state.tray)
        val (nextTray, nextId) = if (hasMove) {
            state.tray to state.nextPieceId
        } else {
            trayGenerator.generateTray(blasted, rng, state.nextPieceId)
        }
        val nextStatus = computeStatus(blasted, nextTray, state.score, state.destination.targetScore)
        val survivingSpecials = state.specialTiles.filter { (pos, type) ->
            type != SpecialTileType.OBSTACLE || blasted.cellAt(pos.row, pos.col) != null
        }

        return state.copy(
            board = blasted,
            specialTiles = survivingSpecials,
            tray = nextTray,
            status = nextStatus,
            freeRevivesRemaining = state.freeRevivesRemaining - 1,
            rngState = rng.snapshot(),
            nextPieceId = nextId,
            undoSnapshot = null,
            lastMoveEvent = null
        )
    }

    fun computeScore(tilesPlaced: Int, linesCleared: Int, streakAfter: Int): Int {
        val basePoints = tilesPlaced * POINTS_PER_TILE
        if (linesCleared <= 0) return basePoints
        val multiLineBonus = if (linesCleared >= 2) (linesCleared - 1) * MULTI_LINE_BONUS else 0
        val rawLinePoints = linesCleared * POINTS_PER_LINE + multiLineBonus
        val streakMultiplier = when {
            streakAfter <= 1 -> 1.0f
            streakAfter == 2 -> 1.25f
            streakAfter == 3 -> 1.5f
            else -> 1.75f
        }
        return basePoints + (rawLinePoints * streakMultiplier).roundToInt()
    }

    private fun computeStatus(
        board: BoardState,
        tray: List<TrayPiece>,
        score: Int,
        targetScore: Int
    ): GameStatus = when {
        score >= targetScore -> GameStatus.CITY_CLEARED
        hasAnyPlayableTrayPiece(board, tray) -> GameStatus.PLAYING
        else -> GameStatus.OUT_OF_MOVES
    }

    private fun hasAnyPlayableTrayPiece(board: BoardState, tray: List<TrayPiece>): Boolean =
        tray.any { piece ->
            !piece.isPlaced && piece.shape.allUniqueRotations().any { oriented ->
                board.hasAnyLegalPlacement(oriented)
            }
        }

    companion object {
        const val POINTS_PER_TILE = 10
        const val POINTS_PER_LINE = 100
        const val MULTI_LINE_BONUS = 60
        const val INITIAL_FREE_UNDOS = 1
        const val INITIAL_FREE_SWAPS = 1
        const val INITIAL_FREE_REVIVES = 1
        val OBSTACLE_COLOR = BlockColor.SAPPHIRE
    }
}
