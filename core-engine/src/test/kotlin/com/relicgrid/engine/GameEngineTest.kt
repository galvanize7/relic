package com.relicgrid.engine

import com.relicgrid.engine.engine.FairTrayGenerator
import com.relicgrid.engine.engine.GameEngine
import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.GameStatus
import com.relicgrid.engine.model.GridPos
import com.relicgrid.engine.model.PieceCatalog
import com.relicgrid.engine.model.SpecialTileType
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

    @Test
    fun `piece rotation 90 cw and horizontal mirror produce exact expected shapes`() {
        val rotated = PieceCatalog.L_4_RIGHT.rotated90Cw()
        assertEquals(PieceCatalog.L_4_DOWN.cells.toSet(), rotated.cells.toSet())

        val fullCycle = PieceCatalog.L_4_RIGHT
            .rotated90Cw().rotated90Cw().rotated90Cw().rotated90Cw()
        assertEquals(PieceCatalog.L_4_RIGHT.cells.toSet(), fullCycle.cells.toSet())

        assertEquals(
            PieceCatalog.S_4.cells.toSet(),
            PieceCatalog.Z_4.mirroredHorizontal().cells.toSet()
        )
        assertEquals(
            PieceCatalog.L_4_LEFT.cells.toSet(),
            PieceCatalog.L_4_RIGHT.mirroredHorizontal().cells.toSet()
        )
        assertEquals(
            PieceCatalog.L_4_RIGHT.cells.toSet(),
            PieceCatalog.L_4_RIGHT.mirroredHorizontal().mirroredHorizontal().cells.toSet()
        )
    }

    @Test
    fun `rotateTrayPiece updates targeted unplaced slot without changing score`() {
        val initial = engine.newGame(DestinationCatalog.LONDON, seed = 21L).copy(
            score = 120,
            movesCount = 2,
            tray = listOf(
                TrayPiece(1L, PieceCatalog.L_4_RIGHT, BlockColor.GOLD, isPlaced = false),
                TrayPiece(2L, PieceCatalog.Z_4, BlockColor.CRIMSON, isPlaced = true),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.EMERALD, isPlaced = false)
            )
        )

        val rotated = engine.rotateTrayPiece(initial, trayIndex = 0)
        assertEquals(PieceCatalog.L_4_DOWN.cells.toSet(), rotated.tray[0].shape.cells.toSet())
        assertEquals(1L, rotated.tray[0].instanceId)
        assertEquals(BlockColor.GOLD, rotated.tray[0].color)
        assertEquals(120, rotated.score)
        assertEquals(2, rotated.movesCount)

        // Placed piece is untouched
        val ignored = engine.rotateTrayPiece(initial, trayIndex = 1)
        assertEquals(initial, ignored)
    }

    @Test
    fun `horizontal line piece stays playable when only vertical 4x1 gap exists`() {
        val verticalOnlyBoard = BoardState.fromRows(
            listOf(
                "RRR.BBBB",
                "GGG.YYYY",
                "RRR.BBBB",
                "GGG.YYYY",
                ".R.RBBBB",
                "G.GG.YYY",
                "RRRRB..B",
                ".GGGYYY."
            )
        )
        val state = engine.newGame(
            DestinationCatalog.LONDON,
            seed = 11L,
            initialBoard = verticalOnlyBoard
        ).copy(
            tray = listOf(
                TrayPiece(10L, PieceCatalog.DOT_1, BlockColor.EMERALD),
                TrayPiece(11L, PieceCatalog.LINE_4_H, BlockColor.SAPPHIRE),
                TrayPiece(12L, PieceCatalog.SQUARE_3X3, BlockColor.GOLD)
            )
        )
        // Place DOT_1 at (4, 0); no lines clear, and unrotated LINE_4_H / SQUARE_3X3 do not fit,
        // yet status must stay PLAYING because LINE_4_H rotated 90° fits at (0, 3).
        val afterDot = engine.placePiece(state, trayIndex = 0, anchorRow = 4, anchorCol = 0)
        assertTrue(afterDot.accepted)
        assertFalse(afterDot.state.board.hasAnyLegalPlacement(PieceCatalog.LINE_4_H))
        assertEquals(GameStatus.PLAYING, afterDot.state.status)

        val rotated = engine.rotateTrayPiece(afterDot.state, trayIndex = 1)
        val placeResult = engine.placePiece(rotated, trayIndex = 1, anchorRow = 0, anchorCol = 3)
        assertTrue(placeResult.accepted)
        assertEquals(setOf(0, 1, 2, 3), placeResult.event?.clearingRows)
        assertEquals(setOf(3), placeResult.event?.clearingCols)
        assertEquals(5, placeResult.event?.linesCleared)
    }

    @Test
    fun `placing a piece immediately replaces only that slot and undo restores previous tray`() {
        val initial = engine.newGame(DestinationCatalog.LONDON, seed = 33L)
        val originalSlot0 = initial.tray[0]
        val originalSlot2 = initial.tray[2]
        val expectedNewId = initial.nextPieceId

        val move = engine.placePiece(initial, trayIndex = 1, anchorRow = 0, anchorCol = 0)
        assertTrue(move.accepted)
        assertEquals(originalSlot0, move.state.tray[0])
        assertEquals(originalSlot2, move.state.tray[2])
        assertEquals(expectedNewId, move.state.tray[1].instanceId)
        assertFalse(move.state.tray[1].isPlaced)
        assertEquals(expectedNewId + 1L, move.state.nextPieceId)

        val undone = engine.undo(move.state)
        assertEquals(initial.tray, undone.tray)
        assertEquals(initial.nextPieceId, undone.nextPieceId)
    }

    @Test
    fun `tapping a tray piece cycles through all unique rotations and mirrored orientations`() {
        // Board contains only a Z_4-shaped opening at rows 0..1, cols 0..2.
        // S_4 cannot match Z_4 through any 90° rotation alone, but CAN match after mirroring!
        val zOpeningBoard = BoardState.fromRows(
            listOf(
                "..BBBBBB",
                "B..BBBBB",
                "BBBBBBBB",
                "BBBBBBBB",
                "BBBBBBBB",
                "BBBBBBBB",
                "BBBBBBBB",
                "BBBBBBBB"
            )
        )
        assertFalse(PieceCatalog.S_4.allUniqueRotations().any { zOpeningBoard.hasAnyLegalPlacement(it) })
        assertTrue(PieceCatalog.S_4.allUniqueOrientations().any { zOpeningBoard.hasAnyLegalPlacement(it) })

        val sOnlyEngine = GameEngine(trayGenerator = FairTrayGenerator(catalog = listOf(PieceCatalog.S_4)))
        var state = sOnlyEngine.newGame(
            DestinationCatalog.LONDON,
            seed = 77L,
            initialBoard = zOpeningBoard
        )
        // Playable because tapping S_4 rotates back to initial then mirrors to Z_4
        assertEquals(GameStatus.PLAYING, state.status)

        // S_4 has 2 unique rotations: click 1 -> 90°, click 2 -> back to S_4 (0°), click 3 -> mirrors to Z_4!
        val sStart = PieceCatalog.S_4.cells.toSet()
        val s90 = PieceCatalog.S_4.rotated90Cw().cells.toSet()
        val zStart = PieceCatalog.S_4.mirroredHorizontal().cells.toSet()

        state = sOnlyEngine.rotateTrayPiece(state, trayIndex = 0)
        assertEquals(s90, state.tray[0].shape.cells.toSet())
        state = sOnlyEngine.rotateTrayPiece(state, trayIndex = 0)
        assertEquals(sStart, state.tray[0].shape.cells.toSet())
        state = sOnlyEngine.rotateTrayPiece(state, trayIndex = 0)
        assertEquals(zStart, state.tray[0].shape.cells.toSet())

        // L_4_RIGHT has 4 unique rotations: clicks 1..4 rotate 90° CW returning to initial on click 4,
        // then click 5 mirrors it cleanly in place!
        var lPiece = TrayPiece(99L, PieceCatalog.L_4_RIGHT, BlockColor.GOLD)
        val l0 = PieceCatalog.L_4_RIGHT.cells.toSet()
        val l90 = PieceCatalog.L_4_RIGHT.rotated90Cw().cells.toSet()
        val l180 = PieceCatalog.L_4_RIGHT.rotated90Cw().rotated90Cw().cells.toSet()
        val l270 = PieceCatalog.L_4_RIGHT.rotated90Cw().rotated90Cw().rotated90Cw().cells.toSet()
        val lMirrored0 = PieceCatalog.L_4_RIGHT.mirroredHorizontal().cells.toSet()

        lPiece = lPiece.nextTapTransform(); assertEquals(l90, lPiece.shape.cells.toSet())
        lPiece = lPiece.nextTapTransform(); assertEquals(l180, lPiece.shape.cells.toSet())
        lPiece = lPiece.nextTapTransform(); assertEquals(l270, lPiece.shape.cells.toSet())
        lPiece = lPiece.nextTapTransform(); assertEquals(l0, lPiece.shape.cells.toSet()) // returned to initial!
        lPiece = lPiece.nextTapTransform(); assertEquals(lMirrored0, lPiece.shape.cells.toSet()) // mirrored in place!
        // 4 more rotations return to mirrored initial, then click 10 mirrors back to original l0
        repeat(4) { lPiece = lPiece.nextTapTransform() }
        assertEquals(lMirrored0, lPiece.shape.cells.toSet())
        lPiece = lPiece.nextTapTransform()
        assertEquals(l0, lPiece.shape.cells.toSet())
    }

    @Test
    fun `medium and hard cities start with spread-out stone obstacles while easy cities have none`() {
        assertTrue(DestinationCatalog.EUROPE_EASY.all { it.obstacleCount == 0 })
        assertTrue(engine.newGame(DestinationCatalog.LONDON, seed = 5L).specialTiles.isEmpty())

        for (city in listOf(DestinationCatalog.BAKU, DestinationCatalog.EGYPT, DestinationCatalog.NEW_YORK)) {
            val state = engine.newGame(city, seed = 5L)
            val stones = state.specialTiles.filterValues { it == SpecialTileType.OBSTACLE }.keys
            assertEquals(city.obstacleCount, stones.size)
            assertEquals(city.obstacleCount, state.board.occupiedCount())
            assertTrue(stones.all { state.board.cellAt(it.row, it.col) != null })
            assertEquals(stones.size, stones.map { it.row }.toSet().size)
            assertEquals(stones.size, stones.map { it.col }.toSet().size)
            assertEquals(GameStatus.PLAYING, state.status)
        }
    }

    @Test
    fun `clearing a line through a stone shatters it and awards the stone bonus`() {
        val board = BoardState.fromRows(
            listOf(
                "RRRBRRR.",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........",
                "........"
            )
        )
        val state = engine.newGame(
            DestinationCatalog.LONDON,
            seed = 3L,
            initialBoard = board,
            initialRelics = emptyList()
        ).copy(
            specialTiles = mapOf(GridPos(0, 3) to SpecialTileType.OBSTACLE),
            tray = listOf(
                TrayPiece(1L, PieceCatalog.DOT_1, BlockColor.GOLD),
                TrayPiece(2L, PieceCatalog.DOT_1, BlockColor.CRIMSON),
                TrayPiece(3L, PieceCatalog.DOT_1, BlockColor.EMERALD)
            )
        )
        assertFalse(state.board.canPlace(PieceCatalog.DOT_1, 0, 3))

        val result = engine.placePiece(state, trayIndex = 0, anchorRow = 0, anchorCol = 7)
        assertTrue(result.accepted)
        assertEquals(10 + 100 + 60, result.state.score)
        assertTrue(result.state.specialTiles.isEmpty())
        assertEquals("+60 STONE!", result.event?.twistCallout)
    }
}
