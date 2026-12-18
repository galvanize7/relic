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
    // Ornate antique brass & mahogany tokens matching docs/mockups/03_gameplay_london.jpg
    val TwilightDeep = Color(0xFF12172A)
    val PlaqueNavyTop = Color(0xFF1F2740)
    val PlaqueNavyBottom = Color(0xFF121829)

    val BrassLight = Color(0xFFF6D98C)
    val BrassMid = Color(0xFFB98B45)
    val BrassDark = Color(0xFF5D401E)
    val BrassRim = Color(0xFFE0B86A)

    val MahoganyOuter = Color(0xFF422A1B)
    val MahoganyMid = Color(0xFF2B1A12)
    val MahoganyInner = Color(0xFF1A100D)

    val EmptyCellTop = Color(0xFF26232D)
    val EmptyCellBottom = Color(0xFF191722)
    val EmptyCellBorder = Color(0xFF4A3D34)

    val GoldText = Color(0xFFF7E0A3)
    val WarmCream = Color(0xFFE9D8B4)
    val GoldPreviewCore = Color(0xFFFFF2BE)
    val GoldPreviewGlow = Color(0xFFF5B83D)

    val Crimson = GemBlockStyle(
        lightFacet = Color(0xFFE26A75),
        midFace = Color(0xFFB03544),
        darkFacet = Color(0xFF6B1B26),
        innerGlow = Color(0xFFD94A5A),
        borderColor = Color(0xFF4A1018)
    )

    val Sapphire = GemBlockStyle(
        lightFacet = Color(0xFF5D92CC),
        midFace = Color(0xFF2F5E96),
        darkFacet = Color(0xFF1B355C),
        innerGlow = Color(0xFF457FC2),
        borderColor = Color(0xFF11233F)
    )

    val Gold = GemBlockStyle(
        lightFacet = Color(0xFFF7D77B),
        midFace = Color(0xFFC9983A),
        darkFacet = Color(0xFF7D5A1C),
        innerGlow = Color(0xFFEFBD55),
        borderColor = Color(0xFF4E3710)
    )

    val Emerald = GemBlockStyle(
        lightFacet = Color(0xFF66C292),
        midFace = Color(0xFF2F855A),
        darkFacet = Color(0xFF194E34),
        innerGlow = Color(0xFF45AD78),
        borderColor = Color(0xFF0E3321)
    )

    fun styleFor(color: BlockColor): GemBlockStyle = when (color) {
        BlockColor.CRIMSON -> Crimson
        BlockColor.SAPPHIRE -> Sapphire
        BlockColor.GOLD -> Gold
        BlockColor.EMERALD -> Emerald
    }
}
