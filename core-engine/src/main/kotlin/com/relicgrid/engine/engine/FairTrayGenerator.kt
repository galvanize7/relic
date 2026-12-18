package com.relicgrid.engine.engine

import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.PieceCatalog
import com.relicgrid.engine.model.PieceShape
import com.relicgrid.engine.model.TrayPiece
import com.relicgrid.engine.seed.SeededRandom

class FairTrayGenerator(
    private val catalog: List<PieceShape> = PieceCatalog.ALL
) {
    /**
     * Generates a 3-piece tray deterministically.
     * Guarantees at least 1 piece has a legal placement whenever any shape in [catalog] fits [board].
     * Applies gentle anti-frustration weighting when board occupancy exceeds 65%.
     */
    fun generateTray(
        board: BoardState,
        rng: SeededRandom,
        nextInstanceId: Long
    ): Pair<List<TrayPiece>, Long> {
        val crowded = board.occupancyRatio() > CROWDED_THRESHOLD
        val colors = BlockColor.entries
        val shapes = MutableList(TRAY_SIZE) { pickWeightedShape(rng, crowded) }

        val anyAlreadyFits = shapes.any { board.hasAnyLegalPlacement(it) }
        if (!anyAlreadyFits) {
            val playableShapes = catalog.filter { board.hasAnyLegalPlacement(it) }
            if (playableShapes.isNotEmpty()) {
                val rescueShape = pickWeightedFrom(playableShapes, rng, preferSmall = true)
                val replaceIndex = rng.nextInt(TRAY_SIZE)
                shapes[replaceIndex] = rescueShape
            }
        }

        var idCursor = nextInstanceId
        val pieces = shapes.map { shape ->
            val color = colors[rng.nextInt(colors.size)]
            TrayPiece(instanceId = idCursor++, shape = shape, color = color)
        }
        return pieces to idCursor
    }

    private fun pickWeightedShape(rng: SeededRandom, crowded: Boolean): PieceShape =
        pickWeightedFrom(catalog, rng, preferSmall = crowded)

    private fun pickWeightedFrom(
        pool: List<PieceShape>,
        rng: SeededRandom,
        preferSmall: Boolean
    ): PieceShape {
        val totalWeight = pool.sumOf { effectiveWeight(it, preferSmall) }
        var ticket = rng.nextInt(totalWeight)
        for (shape in pool) {
            ticket -= effectiveWeight(shape, preferSmall)
            if (ticket < 0) return shape
        }
        return pool.last()
    }

    private fun effectiveWeight(shape: PieceShape, preferSmall: Boolean): Int {
        if (!preferSmall) return shape.weight
        return when {
            shape.tileCount <= 2 -> shape.weight * 3
            shape.tileCount == 3 -> shape.weight * 2
            shape.tileCount >= 6 -> maxOf(1, shape.weight / 2)
            else -> shape.weight
        }
    }

    companion object {
        const val TRAY_SIZE = 3
        const val CROWDED_THRESHOLD = 0.65f
    }
}
