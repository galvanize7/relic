package com.relicgrid.engine

import com.relicgrid.engine.engine.GameEngine
import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.GameStatus
import com.relicgrid.engine.model.PieceCatalog
import com.relicgrid.engine.model.TrayPiece
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GameEngineTest {

    private val engine = GameEngine()

    @Test
    fun `newGame starts London with clean stage-free capsule and one free utility each`() {
        val state = engine.newGame(DestinationCatalog.LONDON, seed = 1001L)
        assertEquals("LONDON", state.destination.displayName)
        assertEquals("EUROPE · EASY", state.destination.tierCapsule)
        assertEquals(5000, state.destination.targetScore)
        assertEquals(GameStatus.PLAYING, state.status)
        assertEquals(1, state.freeUndosRemaining)
        assertEquals(1, state.freeSwapsRemaining)
        assertEquals(1, state.freeRevivesRemaining)
        assertEquals(listOf("big_ben_chime"), state.equippedRelicIds)
        assertEquals(3, state.tray.size)
    }

    @Test
    fun `placing pieces clears lines, awards streak bonus, and supports undo`() {
        val board = BoardState.fromRows(
            listOf(
                "RRRRRRR.",
                "BBBBBBB.",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val initial = engine.newGame(DestinationCatalog.LONDON, seed = 7L, initialBoard = board).copy(
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.EMERALD),
                TrayPiece(3L, PieceCatalog.DOMINO_H, BlockColor.CRIMSON)
            )
        )

        val move1 = engine.placePiece(initial, trayIndex = 0, anchorRow = 0, anchorCol = 7)
        assertTrue(move1.accepted)
        assertEquals(1, move1.event?.linesCleared)
        assertEquals(110, move1.state.score) // 10 base + 100 line
        assertEquals(1, move1.state.streak)
        assertEquals(1, move1.state.movesCount)

        // Second consecutive clearing move triggers x1.25 streak multiplier on line points
        val move2 = engine.placePiece(move1.state, trayIndex = 1, anchorRow = 1, anchorCol = 7)
        assertTrue(move2.accepted)
        assertEquals(2, move2.state.streak)
        assertEquals(110 + 10 + 125, move2.state.score)

        // Undo reverts strictly to move1 state and consumes the free undo
        val undone = engine.undo(move2.state)
        assertEquals(move1.state.score, undone.score)
        assertEquals(move1.state.streak, undone.streak)
        assertEquals(move1.state.board, undone.board)
        assertEquals(0, undone.freeUndosRemaining)
        assertFalse(undone.canUndo)
    }

    @Test
    fun `swapTray replaces tray and decrements free swaps`() {
        val state = engine.newGame(DestinationCatalog.LONDON, seed = 55L)
        val swapped = engine.swapTray(state)
        assertEquals(0, swapped.freeSwapsRemaining)
        assertFalse(swapped.canSwap)
        assertEquals(3, swapped.tray.size)
        assertTrue(swapped.tray.none { it.isPlaced })
    }

    @Test
    fun `reaching London target score transitions to CITY_CLEARED`() {
        val board = BoardState.fromRows(
            listOf(
                "RRRRRRR.",
                "BBBBBBB.",
                "GGGGGGG.",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val state = engine.newGame(DestinationCatalog.LONDON, seed = 9L, initialBoard = board).copy(
            tray = listOf(
                TrayPiece(1L, PieceCatalog.LINE_3_V, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.EMERALD)
            )
        )
        val result = engine.placePiece(state, trayIndex = 0, anchorRow = 0, anchorCol = 7)
        assertTrue(result.accepted)
        // 30 base + (3*100 + 2*60) = 450 < 5000 (stays PLAYING)
        assertEquals(450, result.state.score)
        assertEquals(GameStatus.PLAYING, result.state.status)
        assertEquals(false, result.event?.cityCleared)
        assertEquals(24, result.event?.clearedCellColors?.size)

        val nearWinState = state.copy(score = 4600)
        val winResult = engine.placePiece(nearWinState, trayIndex = 0, anchorRow = 0, anchorCol = 7)
        assertTrue(winResult.accepted)
        // 4600 + 450 = 5050 >= 5000
        assertEquals(5050, winResult.state.score)
        assertEquals(GameStatus.CITY_CLEARED, winResult.state.status)
        assertEquals(true, winResult.event?.cityCleared)
    }

    @Test
    fun `out of moves state recovers cleanly via reviveCenterBlast`() {
        val almostFull = BoardState(List(64) { if (it == 0) null else BlockColor.SAPPHIRE })
        val stuck = engine.newGame(DestinationCatalog.LONDON, seed = 3L, initialBoard = almostFull).copy(
            tray = listOf(
                TrayPiece(1L, PieceCatalog.SQUARE_3X3, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.LINE_4_H, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.LINE_4_V, BlockColor.EMERALD)
            ),
            status = GameStatus.OUT_OF_MOVES
        )
        assertTrue(stuck.canRevive)
        val revived = engine.reviveCenterBlast(stuck)
        assertEquals(GameStatus.PLAYING, revived.status)
        assertEquals(0, revived.freeRevivesRemaining)
        assertEquals(47, revived.board.occupiedCount())
    }
}
