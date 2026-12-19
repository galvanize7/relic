package com.relicgrid.engine

import com.relicgrid.engine.engine.FairTrayGenerator
import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.PieceCatalog
import com.relicgrid.engine.seed.DailySeed
import com.relicgrid.engine.seed.SeededRandom
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FairTrayGeneratorTest {

    @Test
    fun `seeded generator produces deterministic identical trays`() {
        val gen = FairTrayGenerator()
        val board = BoardState()
        val seed = DailySeed.forDate(2026, 12, 18)

        val (trayA, nextA) = gen.generateTray(board, SeededRandom(seed), 1L)
        val (trayB, nextB) = gen.generateTray(board, SeededRandom(seed), 1L)

        assertEquals(trayA, trayB)
        assertEquals(nextA, nextB)

        val (trayDifferent, _) = gen.generateTray(board, SeededRandom(DailySeed.forDate(2026, 12, 19)), 1L)
        assertNotEquals(trayA.map { it.shape.id to it.color }, trayDifferent.map { it.shape.id to it.color })
    }

    @Test
    fun `fair tray guarantees at least one playable piece on crowded boards`() {
        val gen = FairTrayGenerator()
        val rng = SeededRandom(42L)

        repeat(200) { idx ->
            // Create a board with 1 to 3 isolated single holes
            val cells = MutableList<BlockColor?>(64) { BlockColor.EMERALD }
            cells[0] = null
            if (idx % 2 == 0) cells[27] = null
            if (idx % 3 == 0) cells[63] = null
            val crowdedBoard = BoardState(cells)

            val (tray, _) = gen.generateTray(crowdedBoard, rng, idx * 10L + 1L)
            assertEquals(3, tray.size)
            assertTrue(
                tray.any { crowdedBoard.hasAnyLegalPlacement(it.shape) },
                "Tray $idx failed solvability guarantee on crowded board"
            )
            assertTrue(
                tray.any { it.shape.id == PieceCatalog.DOT_1.id },
                "Isolated-hole board must receive DOT_1 rescue piece"
            )
        }
    }

    @Test
    fun `generateReplacementPiece is deterministic and returns an unplaced piece`() {
        val gen = FairTrayGenerator()
        val board = BoardState()
        val (tray, nextId) = gen.generateTray(board, SeededRandom(123L), 1L)
        val otherPieces = tray.drop(1)

        val repA = gen.generateReplacementPiece(board, otherPieces, SeededRandom(999L), nextId)
        val repB = gen.generateReplacementPiece(board, otherPieces, SeededRandom(999L), nextId)

        assertEquals(repA, repB)
        assertEquals(nextId, repA.instanceId)
        assertEquals(false, repA.isPlaced)
    }
}
