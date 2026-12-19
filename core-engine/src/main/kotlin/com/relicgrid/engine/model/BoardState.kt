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

    fun canPlace(shape: PieceShape, anchorRow: Int, anchorCol: Int): Boolean =
        shape.cells.all { offset ->
            val r = anchorRow + offset.row
            val c = anchorCol + offset.col
            isInBounds(r, c) && cellAt(r, c) == null
        }

    fun previewClears(shape: PieceShape, anchorRow: Int, anchorCol: Int): ClearPreview {
        if (!canPlace(shape, anchorRow, anchorCol)) {
            return ClearPreview.invalid(anchorRow, anchorCol)
        }
        val placed = shape.cells.mapTo(mutableSetOf()) { GridPos(anchorRow + it.row, anchorCol + it.col) }
        val fullRows = mutableSetOf<Int>()
        val fullCols = mutableSetOf<Int>()

        for (r in 0 until BOARD_SIZE) {
            val rowFull = (0 until BOARD_SIZE).all { c ->
                val pos = GridPos(r, c)
                pos in placed || cellAt(r, c) != null
            }
            if (rowFull) fullRows.add(r)
        }

        for (c in 0 until BOARD_SIZE) {
            val colFull = (0 until BOARD_SIZE).all { r ->
                val pos = GridPos(r, c)
                pos in placed || cellAt(r, c) != null
            }
            if (colFull) fullCols.add(c)
        }

        val clearingCells = mutableSetOf<GridPos>()
        for (r in fullRows) {
            for (c in 0 until BOARD_SIZE) clearingCells.add(GridPos(r, c))
        }
        for (c in fullCols) {
            for (r in 0 until BOARD_SIZE) clearingCells.add(GridPos(r, c))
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
