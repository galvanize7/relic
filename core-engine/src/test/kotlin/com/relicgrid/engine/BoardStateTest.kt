package com.relicgrid.engine

import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.GridPos
import com.relicgrid.engine.model.PieceCatalog
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class BoardStateTest {

    @Test
    fun `canPlace validates bounds and overlap`() {
        val board = BoardState.fromRows(
            listOf(
                "........",
                "........",
                "........",
                "...R....",
                "........",
                "........",
                "........",
                "........"
            )
        )
        assertTrue(board.canPlace(PieceCatalog.LINE_3_H, 0, 5))
        assertFalse(board.canPlace(PieceCatalog.LINE_3_H, 0, 6))
        assertFalse(board.canPlace(PieceCatalog.DOMINO_H, 3, 2))
        assertFalse(board.canPlace(PieceCatalog.DOT_1, -1, 0))
        assertFalse(board.canPlace(PieceCatalog.DOT_1, 8, 0))
    }

    @Test
    fun `previewClears and placeAndClear handle simultaneous row and column clear`() {
        val board = BoardState.fromRows(
            listOf(
                "....B...",
                "....B...",
                "....B...",
                "RRRR.RRR",
                "....B...",
                "....B...",
                "....B...",
                "....B..."
            )
        )

        val preview = board.previewClears(PieceCatalog.DOT_1, 3, 4)
        assertTrue(preview.isValid)
        assertEquals(setOf(3), preview.clearingRows)
        assertEquals(setOf(4), preview.clearingCols)
        assertEquals(2, preview.linesCleared)
        assertEquals(15, preview.clearingCells.size) // 8 + 8 - 1 intersection

        val outcome = board.placeAndClear(PieceCatalog.DOT_1, BlockColor.GOLD, 3, 4)
        assertEquals(2, outcome.linesCleared)
        assertEquals(0, outcome.boardAfter.occupiedCount())
        assertNull(outcome.boardAfter.cellAt(3, 4))
    }

    @Test
    fun `clearCenter4x4 clears only inner 2 to 5 region`() {
        val full = BoardState(List(64) { BlockColor.SAPPHIRE })
        val blasted = full.clearCenter4x4()

        assertEquals(48, blasted.occupiedCount())
        for (r in 2..5) {
            for (c in 2..5) {
                assertNull(blasted.cellAt(r, c), "Expected ($r,$c) to be cleared")
            }
        }
        assertEquals(BlockColor.SAPPHIRE, blasted.cellAt(0, 0))
        assertEquals(BlockColor.SAPPHIRE, blasted.cellAt(1, 3))
        assertEquals(BlockColor.SAPPHIRE, blasted.cellAt(6, 4))
        assertEquals(GridPos(2, 2), GridPos(2, 2))
    }
}
