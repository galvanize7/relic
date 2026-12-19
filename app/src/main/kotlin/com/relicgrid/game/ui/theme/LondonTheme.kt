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
    // Luminous sunlit-twilight champagne brass & warm mahogany palette
    val TwilightDeep = Color(0xFF233054)
    val PlaqueNavyTop = Color(0xFF3B4E80)
    val PlaqueNavyBottom = Color(0xFF293860)

    val BrassLight = Color(0xFFFFF8DB)
    val BrassMid = Color(0xFFEBC066)
    val BrassDark = Color(0xFF946D35)
    val BrassRim = Color(0xFFFFDF94)

    val MahoganyOuter = Color(0xFF875C3B)
    val MahoganyMid = Color(0xFF65432B)
    val MahoganyInner = Color(0xFF43343E)

    val EmptyCellTop = Color(0xFF57526B)
    val EmptyCellBottom = Color(0xFF464159)
    val EmptyCellBorder = Color(0xFF9A846E)

    val GoldText = Color(0xFFFFF4CC)
    val WarmCream = Color(0xFFFFF4DF)
    val GoldPreviewCore = Color(0xFFFFF9DA)
    val GoldPreviewGlow = Color(0xFFFFCA4D)

    val Crimson = GemBlockStyle(
        lightFacet = Color(0xFFFF9CA8),
        midFace = Color(0xFFE64B5E),
        darkFacet = Color(0xFF9E2838),
        innerGlow = Color(0xFFFF7082),
        borderColor = Color(0xFF6E1A27)
    )

    val Sapphire = GemBlockStyle(
        lightFacet = Color(0xFF99CCFF),
        midFace = Color(0xFF498CE0),
        darkFacet = Color(0xFF295899),
        innerGlow = Color(0xFF6EB2FF),
        borderColor = Color(0xFF1A3C6E)
    )

    val Gold = GemBlockStyle(
        lightFacet = Color(0xFFFFF2B5),
        midFace = Color(0xFFF5BF4A),
        darkFacet = Color(0xFFB38024),
        innerGlow = Color(0xFFFFDF7A),
        borderColor = Color(0xFF785316)
    )

    val Emerald = GemBlockStyle(
        lightFacet = Color(0xFF99F2C4),
        midFace = Color(0xFF42BA7E),
        darkFacet = Color(0xFF22784E),
        innerGlow = Color(0xFF66DF9F),
        borderColor = Color(0xFF165235)
    )

    fun styleFor(color: BlockColor): GemBlockStyle = when (color) {
        BlockColor.CRIMSON -> Crimson
        BlockColor.SAPPHIRE -> Sapphire
        BlockColor.GOLD -> Gold
        BlockColor.EMERALD -> Emerald
    }
}
