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

    val SMALL_RESCUE: List<PieceShape> = ALL.filter { it.tileCount <= 3 }
}
