package com.relicgrid.game.ui.theme

import androidx.compose.ui.graphics.Color

data class BoardThemePreset(
    val id: String,
    val name: String,
    val subtitle: String,
    val description: String,
    val previewTheme: CityVisualTheme
)

object StandaloneThemes {
    const val EXPEDITION_ID = "expedition"
    const val SCANDINAVIAN_WOOD_ID = "scandinavian_wood"
    const val OLED_OBSIDIAN_ID = "oled_obsidian"
    const val ROYAL_EMERALD_ID = "royal_emerald"

    val SCANDINAVIAN_WOOD = CityThemes.LONDON.copy(
        twilightDeep = Color(0xFF473A2E),
        plaqueTop = Color(0xFF8C6B4F),
        plaqueBottom = Color(0xFF634834),
        capsuleBg = Color(0xFF70533C),
        troughBg = Color(0xFF4D3828),
        brassLight = Color(0xFFFFFBF2),
        brassMid = Color(0xFFE6CFAF),
        brassDark = Color(0xFF9C7E5D),
        brassRim = Color(0xFFF7E8D0),
        frameOuter = Color(0xFFEBDAC2),
        frameMid = Color(0xFFD4BC9A),
        frameInner = Color(0xFFB59B79),
        emptyCellTop = Color(0xFFF2EAE0),
        emptyCellBottom = Color(0xFFE3D7C8),
        emptyCellBorder = Color(0xFFC2AE95),
        trayTop = Color(0xFFE3CFB4),
        trayBottom = Color(0xFFB89E7C),
        pedestalTop = Color(0xFFFFF6E8),
        pedestalBottom = Color(0xFFC9AE8B),
        goldText = Color(0xFFFFFBF0),
        warmCream = Color(0xFFFFF7EB),
        previewCore = Color(0xFFFFFBE6),
        previewGlow = Color(0xFFF5B85D),
        ambientHalo = Color(0x48FFF3D6),
        crimson = GemBlockStyle(
            lightFacet = Color(0xFFFFB8A8),
            midFace = Color(0xFFD96452),
            darkFacet = Color(0xFF94392C),
            innerGlow = Color(0xFFFF9180),
            borderColor = Color(0xFF63231A)
        ),
        sapphire = GemBlockStyle(
            lightFacet = Color(0xFFA8DFE6),
            midFace = Color(0xFF3E8E9E),
            darkFacet = Color(0xFF215B69),
            innerGlow = Color(0xFF6FC1CF),
            borderColor = Color(0xFF133B45)
        ),
        gold = GemBlockStyle(
            lightFacet = Color(0xFFFFEAB0),
            midFace = Color(0xFFE6AD45),
            darkFacet = Color(0xFFA1711E),
            innerGlow = Color(0xFFFFCF75),
            borderColor = Color(0xFF6B4910)
        ),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFFBBE6C8),
            midFace = Color(0xFF569E73),
            darkFacet = Color(0xFF2F6947),
            innerGlow = Color(0xFF83C79D),
            borderColor = Color(0xFF1D452D)
        ),
        frameStyle = BoardFrameStyle.TOKYO_CEDAR,
        cellMotif = EmptyCellMotif.DIAMOND_CREST,
        frameCornerDp = 16f,
        cellCornerFraction = 0.20f,
        buttonFaceTop = Color(0xFF9C7A5B),
        buttonFaceBottom = Color(0xFF634935),
        relicBarTop = Color(0xFFD9C0A0),
        relicBarMid = Color(0xFF9E7F60),
        relicBarBottom = Color(0xFF694F3A),
        socketEmptyTop = Color(0xFF574231),
        socketEmptyBottom = Color(0xFF785C46),
        progressStart = Color(0xFFD98A45),
        progressMid = Color(0xFFF5C678),
        progressEnd = Color(0xFFFFF6DE),
        backdropTintTop = Color(0x285E4B38),
        backdropAlpha = 0.72f
    )

    val OLED_OBSIDIAN = CityThemes.NEW_YORK.copy(
        twilightDeep = Color(0xFF000000),
        plaqueTop = Color(0xFF141418),
        plaqueBottom = Color(0xFF050507),
        capsuleBg = Color(0xFF0D0D11),
        troughBg = Color(0xFF000000),
        brassLight = Color(0xFFFFF3B8),
        brassMid = Color(0xFFE5B94C),
        brassDark = Color(0xFF82621A),
        brassRim = Color(0xFFFFDF82),
        frameOuter = Color(0xFF24242A),
        frameMid = Color(0xFF111115),
        frameInner = Color(0xFF040406),
        emptyCellTop = Color(0xFF111116),
        emptyCellBottom = Color(0xFF07070A),
        emptyCellBorder = Color(0xFF574A2E),
        trayTop = Color(0xFF17171C),
        trayBottom = Color(0xFF07070A),
        pedestalTop = Color(0xFFE5B94C),
        pedestalBottom = Color(0xFF6E531A),
        goldText = Color(0xFFFFF4C7),
        warmCream = Color(0xFFF2ECE0),
        previewCore = Color(0xFFFFF7CC),
        previewGlow = Color(0xFFFFC83D),
        ambientHalo = Color(0x18FFD56B),
        crimson = GemBlockStyle(
            lightFacet = Color(0xFFFF8AA6),
            midFace = Color(0xFFFF2B5E),
            darkFacet = Color(0xFFA60F38),
            innerGlow = Color(0xFFFF5983),
            borderColor = Color(0xFF660620)
        ),
        sapphire = GemBlockStyle(
            lightFacet = Color(0xFF8CE6FF),
            midFace = Color(0xFF1FA6FF),
            darkFacet = Color(0xFF0B58A6),
            innerGlow = Color(0xFF54C6FF),
            borderColor = Color(0xFF053366)
        ),
        gold = GemBlockStyle(
            lightFacet = Color(0xFFFFF49E),
            midFace = Color(0xFFFFC11F),
            darkFacet = Color(0xFFB37607),
            innerGlow = Color(0xFFFFDB59),
            borderColor = Color(0xFF704802)
        ),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFF8CFFCE),
            midFace = Color(0xFF14DE8D),
            darkFacet = Color(0xFF078754),
            innerGlow = Color(0xFF4FF2AE),
            borderColor = Color(0xFF035433)
        ),
        frameStyle = BoardFrameStyle.NEW_YORK_DECO,
        cellMotif = EmptyCellMotif.ART_DECO_FAN,
        frameCornerDp = 8f,
        cellCornerFraction = 0.08f,
        buttonFaceTop = Color(0xFF2B271F),
        buttonFaceBottom = Color(0xFF12100C),
        relicBarTop = Color(0xFF26221A),
        relicBarMid = Color(0xFF14120F),
        relicBarBottom = Color(0xFF070708),
        socketEmptyTop = Color(0xFF050507),
        socketEmptyBottom = Color(0xFF141419),
        progressStart = Color(0xFFC49223),
        progressMid = Color(0xFFFFD863),
        progressEnd = Color(0xFFFFF8DB),
        backdropTintTop = Color(0xCC000000),
        backdropAlpha = 0.08f
    )

    val ROYAL_EMERALD = CityThemes.HANOI.copy(
        twilightDeep = Color(0xFF09211A),
        plaqueTop = Color(0xFF155442),
        plaqueBottom = Color(0xFF0B3328),
        capsuleBg = Color(0xFF104234),
        troughBg = Color(0xFF07241C),
        brassLight = Color(0xFFFFF5C7),
        brassMid = Color(0xFFE8C158),
        brassDark = Color(0xFF8F6A1D),
        brassRim = Color(0xFFFFE18A),
        frameOuter = Color(0xFF1F6652),
        frameMid = Color(0xFF124537),
        frameInner = Color(0xFF0A2921),
        emptyCellTop = Color(0xFF194F40),
        emptyCellBottom = Color(0xFF10382D),
        emptyCellBorder = Color(0xFF8CC4A8),
        trayTop = Color(0xFF1A5746),
        trayBottom = Color(0xFF0D3329),
        frameStyle = BoardFrameStyle.VICTORIAN_MAHOGANY,
        cellMotif = EmptyCellMotif.OTTOMAN_STAR,
        frameCornerDp = 14f,
        cellCornerFraction = 0.14f,
        buttonFaceTop = Color(0xFF236E59),
        buttonFaceBottom = Color(0xFF103D30),
        relicBarTop = Color(0xFF2E7A64),
        relicBarMid = Color(0xFF185242),
        relicBarBottom = Color(0xFF0B2E24),
        socketEmptyTop = Color(0xFF09261E),
        socketEmptyBottom = Color(0xFF144235),
        progressStart = Color(0xFF1E9E75),
        progressMid = Color(0xFF7BE8BC),
        progressEnd = Color(0xFFFFF2B8),
        backdropTintTop = Color(0x3608291F),
        backdropAlpha = 0.65f
    )

    val ALL_PRESETS: List<BoardThemePreset> = listOf(
        BoardThemePreset(
            id = EXPEDITION_ID,
            name = "CITY EXPEDITION",
            subtitle = "ADAPTIVE · ${com.relicgrid.engine.model.DestinationCatalog.ALL.size} STYLES",
            description = "Transforms frames, cell motifs, and gems automatically for every world city.",
            previewTheme = CityThemes.LONDON
        ),
        BoardThemePreset(
            id = SCANDINAVIAN_WOOD_ID,
            name = "NORDIC BIRCH",
            subtitle = "LIGHT · CERAMIC",
            description = "Sunlit Scandinavian birch frame, warm porcelain cells, and cozy matte gems.",
            previewTheme = SCANDINAVIAN_WOOD
        ),
        BoardThemePreset(
            id = OLED_OBSIDIAN_ID,
            name = "OLED OBSIDIAN",
            subtitle = "TRUE BLACK · 24K GOLD",
            description = "Pitch-black battery-saving OLED canvas with razor-sharp gold trim and neon gems.",
            previewTheme = OLED_OBSIDIAN
        ),
        BoardThemePreset(
            id = ROYAL_EMERALD_ID,
            name = "ROYAL EMERALD",
            subtitle = "VELVET · ANTIQUE GOLD",
            description = "Plush emerald-velvet board, Victorian filigree rosettes, and crown jewels.",
            previewTheme = ROYAL_EMERALD
        )
    )

    fun resolve(destinationId: String, selectedThemeId: String): CityVisualTheme {
        val cityTheme = CityThemes.themeFor(destinationId)
        return when (selectedThemeId) {
            SCANDINAVIAN_WOOD_ID -> SCANDINAVIAN_WOOD.copy(
                backdropRes = cityTheme.backdropRes,
                blockRenderStyle = cityTheme.blockRenderStyle
            )
            OLED_OBSIDIAN_ID -> OLED_OBSIDIAN.copy(
                backdropRes = cityTheme.backdropRes,
                blockRenderStyle = cityTheme.blockRenderStyle
            )
            ROYAL_EMERALD_ID -> ROYAL_EMERALD.copy(
                backdropRes = cityTheme.backdropRes,
                blockRenderStyle = cityTheme.blockRenderStyle
            )
            else -> cityTheme
        }
    }
}
