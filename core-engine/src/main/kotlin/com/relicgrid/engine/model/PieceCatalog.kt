package com.relicgrid.engine.model

data class PieceShape(
    val id: String,
    val cells: List<GridPos>,
    val weight: Int
) {
    init {
        require(cells.isNotEmpty()) { "PieceShape '$id' must have at least one cell." }
        require(cells.all { it.row >= 0 && it.col >= 0 }) {
            "PieceShape '$id' cells must be normalized to non-negative coordinates."
        }
        require(cells.distinct().size == cells.size) {
            "PieceShape '$id' must not contain duplicate cells."
        }
        require(weight > 0) { "PieceShape '$id' weight must be positive." }
    }

    val tileCount: Int = cells.size
    val height: Int = cells.maxOf { it.row } + 1
    val width: Int = cells.maxOf { it.col } + 1

    fun rotated90Cw(): PieceShape = normalizedCopy(
        cells.map { GridPos(row = it.col, col = height - 1 - it.row) }
    )

    fun mirroredHorizontal(): PieceShape = normalizedCopy(
        cells.map { GridPos(row = it.row, col = width - 1 - it.col) }
    )

    /**
     * Advances to the next distinct orientation reachable by 90° CW rotation and horizontal
     * mirroring (all rotations first, then mirrored rotations, deduplicated).
     * Anchors the cycle to the canonical [PieceCatalog] shape so repeated taps visit every
     * unique orientation—including mirrored forms of chiral pieces like L/J/S/Z—before looping.
     */
    fun nextOrientation(): PieceShape {
        val canonical = PieceCatalog.byId(id) ?: this
        val cycle = canonical.allUniqueOrientations()
        if (cycle.size <= 1) return this
        val currentKey = cells.toSet()
        val idx = cycle.indexOfFirst { it.cells.toSet() == currentKey }
        return if (idx >= 0) cycle[(idx + 1) % cycle.size] else rotated90Cw()
    }

    fun allUniqueOrientations(): List<PieceShape> {
        val seen = LinkedHashSet<Set<GridPos>>()
        val result = mutableListOf<PieceShape>()

        fun addCycle(start: PieceShape) {
            var current = start
            repeat(4) {
                val key = current.cells.toSet()
                if (seen.add(key)) {
                    result.add(current)
                }
                current = current.rotated90Cw()
            }
        }

        addCycle(this)
        addCycle(mirroredHorizontal())
        return result
    }

    /** Unique shapes reachable via 90° CW rotations only (without horizontal mirroring). */
    fun allUniqueRotations(): List<PieceShape> {
        val seen = LinkedHashSet<Set<GridPos>>()
        val result = mutableListOf<PieceShape>()
        var current = this
        repeat(4) {
            val key = current.cells.toSet()
            if (seen.add(key)) {
                result.add(current)
            }
            current = current.rotated90Cw()
        }
        return result
    }

    private fun normalizedCopy(rawCells: List<GridPos>): PieceShape {
        val minRow = rawCells.minOf { it.row }
        val minCol = rawCells.minOf { it.col }
        val normalized = rawCells
            .map { GridPos(it.row - minRow, it.col - minCol) }
            .sortedWith(compareBy<GridPos> { it.row }.thenBy { it.col })
        return copy(cells = normalized)
    }
}

data class TrayPiece(
    val instanceId: Long,
    val shape: PieceShape,
    val color: BlockColor,
    val isPlaced: Boolean = false
)

object PieceCatalog {
    private fun shape(id: String, weight: Int, vararg coords: Pair<Int, Int>): PieceShape =
        PieceShape(
            id = id,
            cells = coords.map { (r, c) -> GridPos(r, c) },
            weight = weight
        )

    val DOT_1 = shape("dot_1", 14, 0 to 0)
    val DOMINO_H = shape("domino_h", 14, 0 to 0, 0 to 1)
    val DOMINO_V = shape("domino_v", 14, 0 to 0, 1 to 0)

    val LINE_3_H = shape("line_3_h", 16, 0 to 0, 0 to 1, 0 to 2)
    val LINE_3_V = shape("line_3_v", 16, 0 to 0, 1 to 0, 2 to 0)

    val LINE_4_H = shape("line_4_h", 10, 0 to 0, 0 to 1, 0 to 2, 0 to 3)
    val LINE_4_V = shape("line_4_v", 10, 0 to 0, 1 to 0, 2 to 0, 3 to 0)

    val LINE_5_H = shape("line_5_h", 6, 0 to 0, 0 to 1, 0 to 2, 0 to 3, 0 to 4)
    val LINE_5_V = shape("line_5_v", 6, 0 to 0, 1 to 0, 2 to 0, 3 to 0, 4 to 0)

    val SQUARE_2X2 = shape("square_2x2", 16, 0 to 0, 0 to 1, 1 to 0, 1 to 1)
    val SQUARE_3X3 = shape(
        "square_3x3", 5,
        0 to 0, 0 to 1, 0 to 2,
        1 to 0, 1 to 1, 1 to 2,
        2 to 0, 2 to 1, 2 to 2
    )

    val CORNER_3_TL = shape("corner_3_tl", 10, 0 to 0, 0 to 1, 1 to 0)
    val CORNER_3_TR = shape("corner_3_tr", 10, 0 to 0, 0 to 1, 1 to 1)
    val CORNER_3_BL = shape("corner_3_bl", 10, 0 to 0, 1 to 0, 1 to 1)
    val CORNER_3_BR = shape("corner_3_br", 10, 0 to 1, 1 to 0, 1 to 1)

    val L_4_RIGHT = shape("l_4_right", 9, 0 to 0, 1 to 0, 2 to 0, 2 to 1)
    val L_4_LEFT = shape("l_4_left", 9, 0 to 1, 1 to 1, 2 to 0, 2 to 1)
    val L_4_UP = shape("l_4_up", 9, 0 to 2, 1 to 0, 1 to 1, 1 to 2)
    val L_4_DOWN = shape("l_4_down", 9, 0 to 0, 0 to 1, 0 to 2, 1 to 0)

    val T_4_DOWN = shape("t_4_down", 9, 0 to 0, 0 to 1, 0 to 2, 1 to 1)
    val T_4_UP = shape("t_4_up", 9, 0 to 1, 1 to 0, 1 to 1, 1 to 2)

    val Z_4 = shape("z_4", 7, 0 to 0, 0 to 1, 1 to 1, 1 to 2)
    val S_4 = shape("s_4", 7, 0 to 1, 0 to 2, 1 to 0, 1 to 1)

    val RECT_2X3 = shape("rect_2x3", 5, 0 to 0, 0 to 1, 0 to 2, 1 to 0, 1 to 1, 1 to 2)
    val RECT_3X2 = shape("rect_3x2", 5, 0 to 0, 0 to 1, 1 to 0, 1 to 1, 2 to 0, 2 to 1)

    val ALL: List<PieceShape> = listOf(
        DOT_1, DOMINO_H, DOMINO_V,
        LINE_3_H, LINE_3_V,
        LINE_4_H, LINE_4_V,
        LINE_5_H, LINE_5_V,
        SQUARE_2X2, SQUARE_3X3,
        CORNER_3_TL, CORNER_3_TR, CORNER_3_BL, CORNER_3_BR,
        L_4_RIGHT, L_4_LEFT, L_4_UP, L_4_DOWN,
        T_4_DOWN, T_4_UP,
        Z_4, S_4,
        RECT_2X3, RECT_3X2
    )

    private val byIdMap: Map<String, PieceShape> = ALL.associateBy { it.id }

    fun byId(id: String): PieceShape? = byIdMap[id]
}
