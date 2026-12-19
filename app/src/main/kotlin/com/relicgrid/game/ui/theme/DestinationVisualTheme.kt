package com.relicgrid.game.ui.theme

import androidx.compose.ui.graphics.Color
import com.relicgrid.engine.model.BlockColor
import com.relicgrid.game.R

data class CityVisualTheme(
    val backdropRes: Int,
    val twilightDeep: Color,
    val plaqueTop: Color,
    val plaqueBottom: Color,
    val capsuleBg: Color,
    val troughBg: Color,
    val brassLight: Color,
    val brassMid: Color,
    val brassDark: Color,
    val brassRim: Color,
    val frameOuter: Color,
    val frameMid: Color,
    val frameInner: Color,
    val emptyCellTop: Color,
    val emptyCellBottom: Color,
    val emptyCellBorder: Color,
    val trayTop: Color,
    val trayBottom: Color,
    val pedestalTop: Color,
    val pedestalBottom: Color,
    val goldText: Color,
    val warmCream: Color,
    val previewCore: Color,
    val previewGlow: Color,
    val ambientHalo: Color,
    val crimson: GemBlockStyle,
    val sapphire: GemBlockStyle,
    val gold: GemBlockStyle,
    val emerald: GemBlockStyle
) {
    fun styleFor(color: BlockColor): GemBlockStyle = when (color) {
        BlockColor.CRIMSON -> crimson
        BlockColor.SAPPHIRE -> sapphire
        BlockColor.GOLD -> gold
        BlockColor.EMERALD -> emerald
    }
}

object CityThemes {
    val LONDON = CityVisualTheme(
        backdropRes = R.drawable.bg_london,
        twilightDeep = LondonPalette.TwilightDeep,
        plaqueTop = LondonPalette.PlaqueNavyTop,
        plaqueBottom = LondonPalette.PlaqueNavyBottom,
        capsuleBg = Color(0xFF28375E),
        troughBg = Color(0xFF243052),
        brassLight = LondonPalette.BrassLight,
        brassMid = LondonPalette.BrassMid,
        brassDark = LondonPalette.BrassDark,
        brassRim = LondonPalette.BrassRim,
        frameOuter = LondonPalette.MahoganyOuter,
        frameMid = LondonPalette.MahoganyMid,
        frameInner = LondonPalette.MahoganyInner,
        emptyCellTop = LondonPalette.EmptyCellTop,
        emptyCellBottom = LondonPalette.EmptyCellBottom,
        emptyCellBorder = LondonPalette.EmptyCellBorder,
        trayTop = Color(0xFF7D5E40),
        trayBottom = Color(0xFF513B2A),
        pedestalTop = Color(0xFFE0BC78),
        pedestalBottom = Color(0xFF8C693B),
        goldText = LondonPalette.GoldText,
        warmCream = LondonPalette.WarmCream,
        previewCore = LondonPalette.GoldPreviewCore,
        previewGlow = LondonPalette.GoldPreviewGlow,
        ambientHalo = Color(0x4CFFEBA8),
        crimson = LondonPalette.Crimson,
        sapphire = LondonPalette.Sapphire,
        gold = LondonPalette.Gold,
        emerald = LondonPalette.Emerald
    )

    val PARIS = CityVisualTheme(
        backdropRes = R.drawable.bg_paris,
        twilightDeep = Color(0xFF2D2542),
        plaqueTop = Color(0xFF4F3E68),
        plaqueBottom = Color(0xFF332747),
        capsuleBg = Color(0xFF423259),
        troughBg = Color(0xFF33284A),
        brassLight = Color(0xFFFFF8DB),
        brassMid = Color(0xFFE6C075),
        brassDark = Color(0xFF94703E),
        brassRim = Color(0xFFFFE0A3),
        frameOuter = Color(0xFF806C7C),
        frameMid = Color(0xFF5E4E5E),
        frameInner = Color(0xFF3F3444),
        emptyCellTop = Color(0xFF63576E),
        emptyCellBottom = Color(0xFF50455C),
        emptyCellBorder = Color(0xFFA891A0),
        trayTop = Color(0xFF7A6373),
        trayBottom = Color(0xFF4F3E4E),
        pedestalTop = Color(0xFFE8C88E),
        pedestalBottom = Color(0xFF947349),
        goldText = Color(0xFFFFF5D4),
        warmCream = Color(0xFFFFF2E6),
        previewCore = Color(0xFFFFFBE0),
        previewGlow = Color(0xFFFFCB69),
        ambientHalo = Color(0x52FFD6B8),
        crimson = GemBlockStyle(
            lightFacet = Color(0xFFFFA3B8),
            midFace = Color(0xFFD94A6E),
            darkFacet = Color(0xFF912744),
            innerGlow = Color(0xFFFF7A9A),
            borderColor = Color(0xFF61192E)
        ),
        sapphire = GemBlockStyle(
            lightFacet = Color(0xFF9EC7FF),
            midFace = Color(0xFF4B7FD9),
            darkFacet = Color(0xFF284D94),
            innerGlow = Color(0xFF73A8FF),
            borderColor = Color(0xFF1A356B)
        ),
        gold = GemBlockStyle(
            lightFacet = Color(0xFFFFF4C4),
            midFace = Color(0xFFF0BE62),
            darkFacet = Color(0xFFAD7F32),
            innerGlow = Color(0xFFFFE08F),
            borderColor = Color(0xFF73521E)
        ),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFFA3F7D4),
            midFace = Color(0xFF42BA8D),
            darkFacet = Color(0xFF227858),
            innerGlow = Color(0xFF6AE0B4),
            borderColor = Color(0xFF15523C)
        )
    )

    val BERLIN = CityVisualTheme(
        backdropRes = R.drawable.bg_berlin,
        twilightDeep = Color(0xFF252D46),
        plaqueTop = Color(0xFF3E4A6D),
        plaqueBottom = Color(0xFF2A324D),
        capsuleBg = Color(0xFF313D5C),
        troughBg = Color(0xFF262F48),
        brassLight = Color(0xFFFFF8DB),
        brassMid = Color(0xFFDDBA7E),
        brassDark = Color(0xFF876F48),
        brassRim = Color(0xFFF2D89E),
        frameOuter = Color(0xFF7E726A),
        frameMid = Color(0xFF5E544E),
        frameInner = Color(0xFF3D383D),
        emptyCellTop = Color(0xFF5A5766),
        emptyCellBottom = Color(0xFF494656),
        emptyCellBorder = Color(0xFF9C9084),
        trayTop = Color(0xFF70655E),
        trayBottom = Color(0xFF49413D),
        pedestalTop = Color(0xFFDEC38C),
        pedestalBottom = Color(0xFF8A7249),
        goldText = Color(0xFFFFF3D1),
        warmCream = Color(0xFFF8EFE0),
        previewCore = Color(0xFFFFFAE0),
        previewGlow = Color(0xFFFFC757),
        ambientHalo = Color(0x50FFCF94),
        crimson = GemBlockStyle(
            lightFacet = Color(0xFFFF9E94),
            midFace = Color(0xFFE04D42),
            darkFacet = Color(0xFF992920),
            innerGlow = Color(0xFFFF756B),
            borderColor = Color(0xFF661A14)
        ),
        sapphire = GemBlockStyle(
            lightFacet = Color(0xFF9AD0FF),
            midFace = Color(0xFF3E84D6),
            darkFacet = Color(0xFF21518F),
            innerGlow = Color(0xFF69B0FF),
            borderColor = Color(0xFF163866)
        ),
        gold = GemBlockStyle(
            lightFacet = Color(0xFFFFEEAA),
            midFace = Color(0xFFEBAB38),
            darkFacet = Color(0xFFA8711D),
            innerGlow = Color(0xFFFFD366),
            borderColor = Color(0xFF704910)
        ),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFF94F0C8),
            midFace = Color(0xFF36B381),
            darkFacet = Color(0xFF1D7351),
            innerGlow = Color(0xFF5CD9A7),
            borderColor = Color(0xFF124D35)
        )
    )

    val WARSAW = CityVisualTheme(
        backdropRes = R.drawable.bg_warsaw,
        twilightDeep = Color(0xFF342736),
        plaqueTop = Color(0xFF593E4F),
        plaqueBottom = Color(0xFF3A2936),
        capsuleBg = Color(0xFF4A3140),
        troughBg = Color(0xFF362430),
        brassLight = Color(0xFFFFF8DB),
        brassMid = Color(0xFFEDB859),
        brassDark = Color(0xFF9C6928),
        brassRim = Color(0xFFFFD987),
        frameOuter = Color(0xFF8F5844),
        frameMid = Color(0xFF6A3E2F),
        frameInner = Color(0xFF452F34),
        emptyCellTop = Color(0xFF61545A),
        emptyCellBottom = Color(0xFF4F434A),
        emptyCellBorder = Color(0xFFB08E78),
        trayTop = Color(0xFF855644),
        trayBottom = Color(0xFF54352B),
        pedestalTop = Color(0xFFEBC073),
        pedestalBottom = Color(0xFF996C30),
        goldText = Color(0xFFFFF3C7),
        warmCream = Color(0xFFFFF0DA),
        previewCore = Color(0xFFFFF9D6),
        previewGlow = Color(0xFFFFC145),
        ambientHalo = Color(0x52FFD48F),
        crimson = GemBlockStyle(
            lightFacet = Color(0xFFFF9C99),
            midFace = Color(0xFFD93F48),
            darkFacet = Color(0xFF942029),
            innerGlow = Color(0xFFFF6D73),
            borderColor = Color(0xFF63131B)
        ),
        sapphire = GemBlockStyle(
            lightFacet = Color(0xFF94E3ED),
            midFace = Color(0xFF3499AD),
            darkFacet = Color(0xFF1D6270),
            innerGlow = Color(0xFF5CC4D6),
            borderColor = Color(0xFF12414D)
        ),
        gold = GemBlockStyle(
            lightFacet = Color(0xFFFFF0AD),
            midFace = Color(0xFFF5B236),
            darkFacet = Color(0xFFB07219),
            innerGlow = Color(0xFFFFD466),
            borderColor = Color(0xFF754A0F)
        ),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFFA2F2BF),
            midFace = Color(0xFF42B571),
            darkFacet = Color(0xFF237345),
            innerGlow = Color(0xFF68DB97),
            borderColor = Color(0xFF174F2F)
        )
    )

    val ISTANBUL = CityVisualTheme(
        backdropRes = R.drawable.bg_istanbul,
        twilightDeep = Color(0xFF1E324D),
        plaqueTop = Color(0xFF2F537D),
        plaqueBottom = Color(0xFF203A5C),
        capsuleBg = Color(0xFF254569),
        troughBg = Color(0xFF1D3552),
        brassLight = Color(0xFFFFF8DB),
        brassMid = Color(0xFFEFC25C),
        brassDark = Color(0xFF997028),
        brassRim = Color(0xFFFFDE8A),
        frameOuter = Color(0xFF3E6A8C),
        frameMid = Color(0xFF2B4E6B),
        frameInner = Color(0xFF24374D),
        emptyCellTop = Color(0xFF4C5E78),
        emptyCellBottom = Color(0xFF3D4D63),
        emptyCellBorder = Color(0xFF8AA8BD),
        trayTop = Color(0xFF3E6685),
        trayBottom = Color(0xFF28455C),
        pedestalTop = Color(0xFFE6C275),
        pedestalBottom = Color(0xFF947032),
        goldText = Color(0xFFFFF4C9),
        warmCream = Color(0xFFFFF3DE),
        previewCore = Color(0xFFFFF9D6),
        previewGlow = Color(0xFFFFC845),
        ambientHalo = Color(0x54FFE3A3),
        crimson = GemBlockStyle(
            lightFacet = Color(0xFFFF9EB0),
            midFace = Color(0xFFD93F5E),
            darkFacet = Color(0xFF911F37),
            innerGlow = Color(0xFFFF6E8B),
            borderColor = Color(0xFF611224)
        ),
        sapphire = GemBlockStyle(
            lightFacet = Color(0xFF94C8FF),
            midFace = Color(0xFF357ED9),
            darkFacet = Color(0xFF1E4F94),
            innerGlow = Color(0xFF61A8FF),
            borderColor = Color(0xFF133666)
        ),
        gold = GemBlockStyle(
            lightFacet = Color(0xFFFFF0A8),
            midFace = Color(0xFFF5B731),
            darkFacet = Color(0xFFB37918),
            innerGlow = Color(0xFFFFD861),
            borderColor = Color(0xFF78500E)
        ),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFF8CF5EB),
            midFace = Color(0xFF2CB5AA),
            darkFacet = Color(0xFF18736D),
            innerGlow = Color(0xFF52D9CE),
            borderColor = Color(0xFF0E4D49)
        )
    )

    fun themeFor(destinationId: String): CityVisualTheme = when (destinationId) {
        "paris" -> PARIS
        "berlin" -> BERLIN
        "warsaw" -> WARSAW
        "istanbul" -> ISTANBUL
        else -> LONDON
    }

    fun backdropDrawableFor(destinationId: String): Int = when (destinationId) {
        "paris" -> R.drawable.bg_paris
        "berlin" -> R.drawable.bg_berlin
        "warsaw" -> R.drawable.bg_warsaw
        "istanbul" -> R.drawable.bg_istanbul
        else -> R.drawable.bg_london
    }

    fun relicDrawableFor(relicId: String): Int = when (relicId) {
        "eiffel_spire" -> R.drawable.relic_eiffel_spire
        "brandenburg_keystone" -> R.drawable.relic_brandenburg_keystone
        "warsaw_amber" -> R.drawable.relic_warsaw_amber
        "bosphorus_compass" -> R.drawable.relic_bosphorus_compass
        "flame_tower_beacon" -> R.drawable.relic_flame_tower_beacon
        "tidal_totem" -> R.drawable.relic_tidal_totem
        "scarab_seal" -> R.drawable.relic_scarab_seal
        else -> R.drawable.relic_big_ben_chime
    }
}
