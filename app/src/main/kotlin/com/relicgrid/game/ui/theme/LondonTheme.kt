package com.relicgrid.game.ui.theme

import androidx.compose.ui.graphics.Color
import com.relicgrid.engine.model.BlockColor

data class GemBlockStyle(
    val lightFacet: Color,
    val midFace: Color,
    val darkFacet: Color,
    val innerGlow: Color,
    val borderColor: Color
)

object LondonPalette {
    // Brightened antique brass & warm mahogany tokens matching docs/mockups/03_gameplay_london.jpg
    val TwilightDeep = Color(0xFF1A223B)
    val PlaqueNavyTop = Color(0xFF2D395E)
    val PlaqueNavyBottom = Color(0xFF1D2642)

    val BrassLight = Color(0xFFFFE9A8)
    val BrassMid = Color(0xFFD4A455)
    val BrassDark = Color(0xFF7C582B)
    val BrassRim = Color(0xFFF2CA7B)

    val MahoganyOuter = Color(0xFF6B462D)
    val MahoganyMid = Color(0xFF4B301F)
    val MahoganyInner = Color(0xFF2E2228)

    val EmptyCellTop = Color(0xFF3E3A4D)
    val EmptyCellBottom = Color(0xFF2E2B3D)
    val EmptyCellBorder = Color(0xFF756252)

    val GoldText = Color(0xFFFFECB5)
    val WarmCream = Color(0xFFF4E6C8)
    val GoldPreviewCore = Color(0xFFFFF2BE)
    val GoldPreviewGlow = Color(0xFFF5B83D)

    val Crimson = GemBlockStyle(
        lightFacet = Color(0xFFF58894),
        midFace = Color(0xFFD64556),
        darkFacet = Color(0xFF8B2432),
        innerGlow = Color(0xFFF26375),
        borderColor = Color(0xFF5E1621)
    )

    val Sapphire = GemBlockStyle(
        lightFacet = Color(0xFF80B8F2),
        midFace = Color(0xFF3E7BC2),
        darkFacet = Color(0xFF234B80),
        innerGlow = Color(0xFF5EA0EB),
        borderColor = Color(0xFF173259)
    )

    val Gold = GemBlockStyle(
        lightFacet = Color(0xFFFFE89E),
        midFace = Color(0xFFE6B044),
        darkFacet = Color(0xFF9C7022),
        innerGlow = Color(0xFFFFD46E),
        borderColor = Color(0xFF664715)
    )

    val Emerald = GemBlockStyle(
        lightFacet = Color(0xFF82E3B2),
        midFace = Color(0xFF3AA670),
        darkFacet = Color(0xFF1F6644),
        innerGlow = Color(0xFF57CC91),
        borderColor = Color(0xFF14452D)
    )

    fun styleFor(color: BlockColor): GemBlockStyle = when (color) {
        BlockColor.CRIMSON -> Crimson
        BlockColor.SAPPHIRE -> Sapphire
        BlockColor.GOLD -> Gold
        BlockColor.EMERALD -> Emerald
    }
}
