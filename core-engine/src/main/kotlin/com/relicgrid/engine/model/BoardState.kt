package com.relicgrid.engine.model

data class ClearPreview(
    val isValid: Boolean,
    val anchorRow: Int,
    val anchorCol: Int,
    val placedCells: Set<GridPos>,
    val clearingRows: Set<Int>,
    val clearingCols: Set<Int>,
    val clearingCells: Set<GridPos>
) {
    val linesCleared: Int = clearingRows.size + clearingCols.size

    companion object {
        fun invalid(anchorRow: Int, anchorCol: Int): ClearPreview = ClearPreview(
            isValid = false,
            anchorRow = anchorRow,
            anchorCol = anchorCol,
            placedCells = emptySet(),
            clearingRows = emptySet(),
            clearingCols = emptySet(),
            clearingCells = emptySet()
        )
    }
}

data class PlacementOutcome(
    val boardAfter: BoardState,
    val placedCells: Set<GridPos>,
    val clearingRows: Set<Int>,
    val clearingCols: Set<Int>,
    val clearedCells: Set<GridPos>,
    val clearedCellColors: Map<GridPos, BlockColor> = emptyMap()
) {
    val linesCleared: Int = clearingRows.size + clearingCols.size
}

data class BoardState(
    val cells: List<BlockColor?> = List(BOARD_SIZE * BOARD_SIZE) { null }
) {
    init {
        require(cells.size == BOARD_SIZE * BOARD_SIZE) {
            "BoardState must contain exactly ${BOARD_SIZE * BOARD_SIZE} cells."
        }
    }

    fun isInBounds(row: Int, col: Int): Boolean =
        row in 0 until BOARD_SIZE && col in 0 until BOARD_SIZE

    fun cellAt(row: Int, col: Int): BlockColor? {
        require(isInBounds(row, col)) { "Out of bounds: ($row, $col)" }
        return cells[row * BOARD_SIZE + col]
    }

    fun occupiedCount(): Int = cells.count { it != null }

    fun occupancyRatio(): Float = occupiedCount().toFloat() / (BOARD_SIZE * BOARD_SIZE)

    fun canPlace(shape: PieceShape, anchorRow: Int, anchorCol: Int): Boolean {
        val offsets = shape.cells
        for (i in offsets.indices) {
            val offset = offsets[i]
            val r = anchorRow + offset.row
            val c = anchorCol + offset.col
            if (r !in 0 until BOARD_SIZE || c !in 0 until BOARD_SIZE) return false
            if (cells[r * BOARD_SIZE + c] != null) return false
        }
        return true
    }

    fun previewClears(shape: PieceShape, anchorRow: Int, anchorCol: Int): ClearPreview {
        if (!canPlace(shape, anchorRow, anchorCol)) {
            return ClearPreview.invalid(anchorRow, anchorCol)
        }

        // Pack 8x8 occupancy + newly placed piece into a single 64-bit Long bitmask
        // so row/column completion checks execute in O(1) bit ops with zero GridPos allocations.
        var mask = 0L
        for (idx in cells.indices) {
            if (cells[idx] != null) {
                mask = mask or (1L shl idx)
            }
        }
        val placed = LinkedHashSet<GridPos>(shape.cells.size * 2)
        for (i in shape.cells.indices) {
            val offset = shape.cells[i]
            val r = anchorRow + offset.row
            val c = anchorCol + offset.col
            placed.add(GridPos(r, c))
            mask = mask or (1L shl (r * BOARD_SIZE + c))
        }

        val fullRows = LinkedHashSet<Int>()
        val fullCols = LinkedHashSet<Int>()

        for (r in 0 until BOARD_SIZE) {
            val rowMask = ROW0_MASK shl (r * BOARD_SIZE)
            if ((mask and rowMask) == rowMask) fullRows.add(r)
        }

        for (c in 0 until BOARD_SIZE) {
            val colMask = COL0_MASK shl c
            if ((mask and colMask) == colMask) fullCols.add(c)
        }

        val clearingCells = if (fullRows.isEmpty() && fullCols.isEmpty()) {
            emptySet()
        } else {
            val set = LinkedHashSet<GridPos>((fullRows.size + fullCols.size) * BOARD_SIZE)
            for (r in fullRows) {
                for (c in 0 until BOARD_SIZE) set.add(GridPos(r, c))
            }
            for (c in fullCols) {
                for (r in 0 until BOARD_SIZE) set.add(GridPos(r, c))
            }
            set
        }

        return ClearPreview(
            isValid = true,
            anchorRow = anchorRow,
            anchorCol = anchorCol,
            placedCells = placed,
            clearingRows = fullRows,
            clearingCols = fullCols,
            clearingCells = clearingCells
        )
    }

    fun placeAndClear(
        shape: PieceShape,
        color: BlockColor,
        anchorRow: Int,
        anchorCol: Int
    ): PlacementOutcome {
        val preview = previewClears(shape, anchorRow, anchorCol)
        require(preview.isValid) {
            "Illegal placement for shape '${shape.id}' at ($anchorRow, $anchorCol)."
        }

        val next = cells.toMutableList()
        for (pos in preview.placedCells) {
            next[pos.row * BOARD_SIZE + pos.col] = color
        }
        val clearedColors = buildMap {
            for (pos in preview.clearingCells) {
                next[pos.row * BOARD_SIZE + pos.col]?.let { put(pos, it) }
            }
        }
        for (pos in preview.clearingCells) {
            next[pos.row * BOARD_SIZE + pos.col] = null
        }

        return PlacementOutcome(
            boardAfter = BoardState(next),
            placedCells = preview.placedCells,
            clearingRows = preview.clearingRows,
            clearingCols = preview.clearingCols,
            clearedCells = preview.clearingCells,
            clearedCellColors = clearedColors
        )
    }

    fun allValidAnchors(shape: PieceShape): List<GridPos> {
        val result = mutableListOf<GridPos>()
        for (r in 0..BOARD_SIZE - shape.height) {
            for (c in 0..BOARD_SIZE - shape.width) {
                if (canPlace(shape, r, c)) {
                    result.add(GridPos(r, c))
                }
            }
        }
        return result
    }

    fun hasAnyLegalPlacement(shape: PieceShape): Boolean {
        for (r in 0..BOARD_SIZE - shape.height) {
            for (c in 0..BOARD_SIZE - shape.width) {
                if (canPlace(shape, r, c)) return true
            }
        }
        return false
    }

    fun clearCenter4x4(): BoardState {
        val next = cells.toMutableList()
        for (r in 2..5) {
            for (c in 2..5) {
                next[r * BOARD_SIZE + c] = null
            }
        }
        return BoardState(next)
    }

    companion object {
        const val BOARD_SIZE = 8
        private const val ROW0_MASK = 0xFFL
        private const val COL0_MASK = 0x0101010101010101L

        fun fromRows(rows: List<String>, color: BlockColor = BlockColor.GOLD): BoardState {
            require(rows.size == BOARD_SIZE) { "Expected $BOARD_SIZE rows." }
            val list = MutableList<BlockColor?>(BOARD_SIZE * BOARD_SIZE) { null }
            rows.forEachIndexed { r, line ->
                require(line.length == BOARD_SIZE) { "Row $r must have length $BOARD_SIZE." }
                line.forEachIndexed { c, ch ->
                    if (ch != '.' && ch != ' ') {
                        list[r * BOARD_SIZE + c] = when (ch) {
                            'R' -> BlockColor.CRIMSON
                            'B' -> BlockColor.SAPPHIRE
                            'G' -> BlockColor.EMERALD
                            'Y' -> BlockColor.GOLD
                            else -> color
                        }
                    }
                }
            }
            return BoardState(list)
        }
    }
}
