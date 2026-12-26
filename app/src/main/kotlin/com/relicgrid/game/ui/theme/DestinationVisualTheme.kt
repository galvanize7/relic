package com.relicgrid.game.ui.theme

import androidx.compose.ui.graphics.Color
import com.relicgrid.engine.model.BlockColor
import com.relicgrid.game.R

enum class BoardFrameStyle {
    VICTORIAN_MAHOGANY,
    PARISIENNE_IRON,
    BERLIN_STONE,
    WARSAW_AMBER,
    ISTANBUL_IZNIK,
    BAKU_CARPET,
    CAIRO_SANDSTONE,
    TOKYO_CEDAR,
    NEW_YORK_DECO
}

enum class EmptyCellMotif {
    DIAMOND_CREST,
    FLEUR_STAR,
    KEYSTONE_ARCH,
    AMBER_HEX,
    OTTOMAN_STAR,
    SANDSTONE_ANKH,
    SAKURA_PETAL,
    ART_DECO_FAN
}

enum class BlockRenderStyle {
    GEM,
    CROWN,
    EIFFEL,
    GATE,
    SHIELD,
    TULIP,
    FLAME,
    LOTUS,
    LANTERN,
    PAGODA_STAR,
    WAVE_FLOWER,
    PYRAMID,
    MASK,
    LEAF,
    DIAMOND,
    BAOBAB,
    PENGUIN,
    OPERA_SAILS,
    SAKURA,
    STAR_REEL,
    TORCH
}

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
    val emerald: GemBlockStyle,
    val frameStyle: BoardFrameStyle = BoardFrameStyle.VICTORIAN_MAHOGANY,
    val cellMotif: EmptyCellMotif = EmptyCellMotif.DIAMOND_CREST,
    val frameCornerDp: Float = 14f,
    val cellCornerFraction: Float = 0.13f,
    val buttonFaceTop: Color = Color(0xFFA67D48),
    val buttonFaceBottom: Color = Color(0xFF6B4D29),
    val relicBarTop: Color = Color(0xFFE0BA74),
    val relicBarMid: Color = Color(0xFFA57C3F),
    val relicBarBottom: Color = Color(0xFF725228),
    val socketEmptyTop: Color = Color(0xFF55402E),
    val socketEmptyBottom: Color = Color(0xFF73573E),
    val progressStart: Color = Color(0xFFE09A34),
    val progressMid: Color = Color(0xFFFFD56B),
    val progressEnd: Color = Color(0xFFFFF2B8),
    val backdropTintTop: Color = Color(0x181F2D52),
    val backdropAlpha: Float = 1f,
    val blockRenderStyle: BlockRenderStyle = BlockRenderStyle.GEM
) {
    val emptyCellGradientColors: List<Color> = listOf(emptyCellBottom, emptyCellTop)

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
        emerald = LondonPalette.Emerald,
        frameStyle = BoardFrameStyle.VICTORIAN_MAHOGANY,
        cellMotif = EmptyCellMotif.DIAMOND_CREST,
        frameCornerDp = 14f,
        cellCornerFraction = 0.13f,
        buttonFaceTop = Color(0xFFA67D48),
        buttonFaceBottom = Color(0xFF6B4D29),
        relicBarTop = Color(0xFFE0BA74),
        relicBarMid = Color(0xFFA57C3F),
        relicBarBottom = Color(0xFF725228),
        socketEmptyTop = Color(0xFF55402E),
        socketEmptyBottom = Color(0xFF73573E),
        progressStart = Color(0xFFE09A34),
        progressMid = Color(0xFFFFD56B),
        progressEnd = Color(0xFFFFF2B8),
        backdropTintTop = Color(0x181F2D52)
    )

    val PARIS = CityVisualTheme(
        backdropRes = R.drawable.bg_paris,
        twilightDeep = Color(0xFF331B36),
        plaqueTop = Color(0xFF753C66),
        plaqueBottom = Color(0xFF492145),
        capsuleBg = Color(0xFF5B2C52),
        troughBg = Color(0xFF3F1D3B),
        brassLight = Color(0xFFFFF0EB),
        brassMid = Color(0xFFF2A499),
        brassDark = Color(0xFF9C5352),
        brassRim = Color(0xFFFFC9C2),
        frameOuter = Color(0xFF9E7891),
        frameMid = Color(0xFF6E4D68),
        frameInner = Color(0xFF422B45),
        emptyCellTop = Color(0xFF755A80),
        emptyCellBottom = Color(0xFF5B4368),
        emptyCellBorder = Color(0xFFD6A8BF),
        trayTop = Color(0xFF8C627D),
        trayBottom = Color(0xFF52344D),
        pedestalTop = Color(0xFFF2BDB4),
        pedestalBottom = Color(0xFFA66668),
        goldText = Color(0xFFFFF1EB),
        warmCream = Color(0xFFFFEFEB),
        previewCore = Color(0xFFFFF3F0),
        previewGlow = Color(0xFFFF9AB8),
        ambientHalo = Color(0x52FFD2E2),
        crimson = GemBlockStyle(
            lightFacet = Color(0xFFFFB0CE),
            midFace = Color(0xFFE34684),
            darkFacet = Color(0xFF961F52),
            innerGlow = Color(0xFFFF7DB0),
            borderColor = Color(0xFF631135)
        ),
        sapphire = GemBlockStyle(
            lightFacet = Color(0xFFB5C7FF),
            midFace = Color(0xFF5674EB),
            darkFacet = Color(0xFF2D419C),
            innerGlow = Color(0xFF849EFF),
            borderColor = Color(0xFF1A2869)
        ),
        gold = GemBlockStyle(
            lightFacet = Color(0xFFFFE7D1),
            midFace = Color(0xFFF5A97F),
            darkFacet = Color(0xFFB36542),
            innerGlow = Color(0xFFFFCCAE),
            borderColor = Color(0xFF753F27)
        ),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFFB3FAE0),
            midFace = Color(0xFF39C49B),
            darkFacet = Color(0xFF1B7A60),
            innerGlow = Color(0xFF6EE6C1),
            borderColor = Color(0xFF0E4F3E)
        ),
        frameStyle = BoardFrameStyle.PARISIENNE_IRON,
        cellMotif = EmptyCellMotif.FLEUR_STAR,
        frameCornerDp = 18f,
        cellCornerFraction = 0.22f,
        buttonFaceTop = Color(0xFFC97E82),
        buttonFaceBottom = Color(0xFF7D4450),
        relicBarTop = Color(0xFFF0B4AE),
        relicBarMid = Color(0xFFB86C74),
        relicBarBottom = Color(0xFF7A3E4C),
        socketEmptyTop = Color(0xFF4D2B42),
        socketEmptyBottom = Color(0xFF6E415C),
        progressStart = Color(0xFFE87498),
        progressMid = Color(0xFFF7B4B8),
        progressEnd = Color(0xFFFFF0EB),
        backdropTintTop = Color(0x284D1F45)
    )

    val BERLIN = CityVisualTheme(
        backdropRes = R.drawable.bg_berlin,
        twilightDeep = Color(0xFF182A33),
        plaqueTop = Color(0xFF315766),
        plaqueBottom = Color(0xFF1C3742),
        capsuleBg = Color(0xFF23424E),
        troughBg = Color(0xFF172D36),
        brassLight = Color(0xFFF4F8FB),
        brassMid = Color(0xFFBFCED9),
        brassDark = Color(0xFF637482),
        brassRim = Color(0xFFE3EEF5),
        frameOuter = Color(0xFFB5AC9B),
        frameMid = Color(0xFF8B8273),
        frameInner = Color(0xFF4F4B45),
        emptyCellTop = Color(0xFF556B75),
        emptyCellBottom = Color(0xFF3F535E),
        emptyCellBorder = Color(0xFFAAC2CC),
        trayTop = Color(0xFF9E9689),
        trayBottom = Color(0xFF635D53),
        pedestalTop = Color(0xFFD5E1E8),
        pedestalBottom = Color(0xFF7E919C),
        goldText = Color(0xFFF4F9FC),
        warmCream = Color(0xFFECF3F7),
        previewCore = Color(0xFFF0FBFF),
        previewGlow = Color(0xFF6ED4F5),
        ambientHalo = Color(0x46B8EBFF),
        crimson = GemBlockStyle(
            lightFacet = Color(0xFFFFB28F),
            midFace = Color(0xFFF05D2E),
            darkFacet = Color(0xFFA63414),
            innerGlow = Color(0xFFFF8863),
            borderColor = Color(0xFF6E2009)
        ),
        sapphire = GemBlockStyle(
            lightFacet = Color(0xFFB0F4FF),
            midFace = Color(0xFF2DB6D9),
            darkFacet = Color(0xFF14708A),
            innerGlow = Color(0xFF6CE0FC),
            borderColor = Color(0xFF0A4759)
        ),
        gold = GemBlockStyle(
            lightFacet = Color(0xFFFFF5B0),
            midFace = Color(0xFFEDC22B),
            darkFacet = Color(0xFFA37E0F),
            innerGlow = Color(0xFFFFE26B),
            borderColor = Color(0xFF6B5206)
        ),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFFB5F2D6),
            midFace = Color(0xFF36A87E),
            darkFacet = Color(0xFF1C6B4E),
            innerGlow = Color(0xFF64D6AA),
            borderColor = Color(0xFF0F4733)
        ),
        frameStyle = BoardFrameStyle.BERLIN_STONE,
        cellMotif = EmptyCellMotif.KEYSTONE_ARCH,
        frameCornerDp = 7f,
        cellCornerFraction = 0.06f,
        buttonFaceTop = Color(0xFF738A96),
        buttonFaceBottom = Color(0xFF3F515C),
        relicBarTop = Color(0xFFBFCFD9),
        relicBarMid = Color(0xFF788B96),
        relicBarBottom = Color(0xFF475761),
        socketEmptyTop = Color(0xFF32414A),
        socketEmptyBottom = Color(0xFF4C606B),
        progressStart = Color(0xFF4FA3C7),
        progressMid = Color(0xFF9CE0F5),
        progressEnd = Color(0xFFFFF6D6),
        backdropTintTop = Color(0x28153340)
    )

    val WARSAW = CityVisualTheme(
        backdropRes = R.drawable.bg_warsaw,
        twilightDeep = Color(0xFF36171C),
        plaqueTop = Color(0xFF802937),
        plaqueBottom = Color(0xFF521722),
        capsuleBg = Color(0xFF631E29),
        troughBg = Color(0xFF42121A),
        brassLight = Color(0xFFFFF3C2),
        brassMid = Color(0xFFFFA933),
        brassDark = Color(0xFFA85212),
        brassRim = Color(0xFFFFD37A),
        frameOuter = Color(0xFFB04E32),
        frameMid = Color(0xFF82341F),
        frameInner = Color(0xFF4A201B),
        emptyCellTop = Color(0xFF704C40),
        emptyCellBottom = Color(0xFF57382E),
        emptyCellBorder = Color(0xFFD99A6C),
        trayTop = Color(0xFF9C462D),
        trayBottom = Color(0xFF61281B),
        pedestalTop = Color(0xFFFFC163),
        pedestalBottom = Color(0xFFAD5D1A),
        goldText = Color(0xFFFFF3CF),
        warmCream = Color(0xFFFFF0DB),
        previewCore = Color(0xFFFFF6CC),
        previewGlow = Color(0xFFFFAA33),
        ambientHalo = Color(0x52FFD080),
        crimson = GemBlockStyle(
            lightFacet = Color(0xFFFF9EA6),
            midFace = Color(0xFFD62B47),
            darkFacet = Color(0xFF871326),
            innerGlow = Color(0xFFFF6173),
            borderColor = Color(0xFF590A17)
        ),
        sapphire = GemBlockStyle(
            lightFacet = Color(0xFF9CEFE8),
            midFace = Color(0xFF289EA6),
            darkFacet = Color(0xFF146269),
            innerGlow = Color(0xFF59D4DB),
            borderColor = Color(0xFF0A3E42)
        ),
        gold = GemBlockStyle(
            lightFacet = Color(0xFFFFEE99),
            midFace = Color(0xFFFFA41C),
            darkFacet = Color(0xFFB35F09),
            innerGlow = Color(0xFFFFCA52),
            borderColor = Color(0xFF753B03)
        ),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFFDCFA9E),
            midFace = Color(0xFF7CC234),
            darkFacet = Color(0xFF477D16),
            innerGlow = Color(0xFFA9E65C),
            borderColor = Color(0xFF2D540B)
        ),
        frameStyle = BoardFrameStyle.WARSAW_AMBER,
        cellMotif = EmptyCellMotif.AMBER_HEX,
        frameCornerDp = 12f,
        cellCornerFraction = 0.15f,
        buttonFaceTop = Color(0xFFC46B31),
        buttonFaceBottom = Color(0xFF7A3B18),
        relicBarTop = Color(0xFFFFBE66),
        relicBarMid = Color(0xFFBD6828),
        relicBarBottom = Color(0xFF753814),
        socketEmptyTop = Color(0xFF4A251B),
        socketEmptyBottom = Color(0xFF6B392A),
        progressStart = Color(0xFFE35B24),
        progressMid = Color(0xFFFFB338),
        progressEnd = Color(0xFFFFF3C2),
        backdropTintTop = Color(0x28541A24)
    )

    val ISTANBUL = CityVisualTheme(
        backdropRes = R.drawable.bg_istanbul,
        twilightDeep = Color(0xFF0B2F3B),
        plaqueTop = Color(0xFF127087),
        plaqueBottom = Color(0xFF0A4657),
        capsuleBg = Color(0xFF0E5A6E),
        troughBg = Color(0xFF093947),
        brassLight = Color(0xFFFFF5C4),
        brassMid = Color(0xFFF5BE42),
        brassDark = Color(0xFF9E6716),
        brassRim = Color(0xFFFFDF82),
        frameOuter = Color(0xFF1E879C),
        frameMid = Color(0xFF115B6E),
        frameInner = Color(0xFF0E3A4A),
        emptyCellTop = Color(0xFF2B7080),
        emptyCellBottom = Color(0xFF1D5363),
        emptyCellBorder = Color(0xFF78CDD9),
        trayTop = Color(0xFF1E7B8F),
        trayBottom = Color(0xFF0E4757),
        pedestalTop = Color(0xFFF5CA6B),
        pedestalBottom = Color(0xFF9E6D20),
        goldText = Color(0xFFFFF5CC),
        warmCream = Color(0xFFEBFCFF),
        previewCore = Color(0xFFFFF9D6),
        previewGlow = Color(0xFFFFCE47),
        ambientHalo = Color(0x5280F0FF),
        crimson = GemBlockStyle(
            lightFacet = Color(0xFFFFAC9E),
            midFace = Color(0xFFE84A4A),
            darkFacet = Color(0xFF992128),
            innerGlow = Color(0xFFFF7A73),
            borderColor = Color(0xFF661118)
        ),
        sapphire = GemBlockStyle(
            lightFacet = Color(0xFF9EC4FF),
            midFace = Color(0xFF2D6CE0),
            darkFacet = Color(0xFF163D94),
            innerGlow = Color(0xFF639CFF),
            borderColor = Color(0xFF0C2663)
        ),
        gold = GemBlockStyle(
            lightFacet = Color(0xFFFFF2A3),
            midFace = Color(0xFFF7BC28),
            darkFacet = Color(0xFFB3790E),
            innerGlow = Color(0xFFFFDA5C),
            borderColor = Color(0xFF784E06)
        ),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFF9EFFF0),
            midFace = Color(0xFF22CFAF),
            darkFacet = Color(0xFF0D826E),
            innerGlow = Color(0xFF5CF2D6),
            borderColor = Color(0xFF065448)
        ),
        frameStyle = BoardFrameStyle.ISTANBUL_IZNIK,
        cellMotif = EmptyCellMotif.OTTOMAN_STAR,
        frameCornerDp = 16f,
        cellCornerFraction = 0.19f,
        buttonFaceTop = Color(0xFF268396),
        buttonFaceBottom = Color(0xFF134D5E),
        relicBarTop = Color(0xFF45A8BA),
        relicBarMid = Color(0xFF1F7487),
        relicBarBottom = Color(0xFF104959),
        socketEmptyTop = Color(0xFF0D3D4A),
        socketEmptyBottom = Color(0xFF1B5D6E),
        progressStart = Color(0xFF21B5B8),
        progressMid = Color(0xFF7CE6D8),
        progressEnd = Color(0xFFFFE88A),
        backdropTintTop = Color(0x260A4A59)
    )

    val BAKU = ISTANBUL.copy(
        backdropRes = R.drawable.bg_baku,
        twilightDeep = Color(0xFF2B1C24),
        plaqueTop = Color(0xFF7A3832),
        plaqueBottom = Color(0xFF4A1F1E),
        capsuleBg = Color(0xFF612A26),
        troughBg = Color(0xFF381619),
        brassLight = Color(0xFFFFEDC2),
        brassMid = Color(0xFFE89B48),
        brassDark = Color(0xFF8F4E1E),
        frameOuter = Color(0xFFC29B78),
        frameMid = Color(0xFF8F6C50),
        frameInner = Color(0xFF4F382C),
        emptyCellTop = Color(0xFF664F46),
        emptyCellBottom = Color(0xFF4D3A34),
        emptyCellBorder = Color(0xFFD6A97E),
        trayTop = Color(0xFFB37B54),
        trayBottom = Color(0xFF69422B),
        previewCore = Color(0xFFFFF4D1),
        previewGlow = Color(0xFFFF9E45),
        ambientHalo = Color(0x52FFBD78),
        frameStyle = BoardFrameStyle.BAKU_CARPET,
        cellMotif = EmptyCellMotif.OTTOMAN_STAR,
        frameCornerDp = 10f,
        cellCornerFraction = 0.11f,
        buttonFaceTop = Color(0xFFC77942),
        buttonFaceBottom = Color(0xFF783F1D),
        relicBarTop = Color(0xFFE8AD76),
        relicBarMid = Color(0xFFA86A3B),
        relicBarBottom = Color(0xFF633A1D),
        socketEmptyTop = Color(0xFF472C1E),
        socketEmptyBottom = Color(0xFF694430),
        progressStart = Color(0xFFE65C2E),
        progressMid = Color(0xFFFFB247),
        progressEnd = Color(0xFFFFF0BD),
        backdropTintTop = Color(0x284A1E24)
    )

    val NEW_DELHI = WARSAW.copy(
        backdropRes = R.drawable.bg_new_delhi,
        twilightDeep = Color(0xFF331B26),
        plaqueTop = Color(0xFF8F3E3A),
        plaqueBottom = Color(0xFF572226),
        capsuleBg = Color(0xFF6E2E2E),
        troughBg = Color(0xFF42181E),
        brassLight = Color(0xFFFFF0C7),
        brassMid = Color(0xFFF5AA3D),
        brassDark = Color(0xFF9C5916),
        frameOuter = Color(0xFFBF6345),
        frameMid = Color(0xFF8C412B),
        frameInner = Color(0xFF4D2622),
        emptyCellTop = Color(0xFF6E4742),
        emptyCellBottom = Color(0xFF543330),
        emptyCellBorder = Color(0xFFE8A46F),
        trayTop = Color(0xFFA85139),
        trayBottom = Color(0xFF662E22),
        previewCore = Color(0xFFFFF4C9),
        previewGlow = Color(0xFFFFB842),
        ambientHalo = Color(0x52FFD27A),
        frameStyle = BoardFrameStyle.WARSAW_AMBER,
        cellMotif = EmptyCellMotif.FLEUR_STAR,
        frameCornerDp = 15f,
        cellCornerFraction = 0.17f,
        buttonFaceTop = Color(0xFFD98438),
        buttonFaceBottom = Color(0xFF85461B),
        relicBarTop = Color(0xFFFFCC78),
        relicBarMid = Color(0xFFC9782C),
        relicBarBottom = Color(0xFF7D4216),
        socketEmptyTop = Color(0xFF4F271E),
        socketEmptyBottom = Color(0xFF703B2C),
        progressStart = Color(0xFFFF7A26),
        progressMid = Color(0xFFFFC14D),
        progressEnd = Color(0xFFFFF5CC),
        backdropTintTop = Color(0x2659242B)
    )

    val BEIJING = WARSAW.copy(
        backdropRes = R.drawable.bg_beijing,
        twilightDeep = Color(0xFF2B1218),
        plaqueTop = Color(0xFF7D1F28),
        plaqueBottom = Color(0xFF4D1018),
        capsuleBg = Color(0xFF611720),
        troughBg = Color(0xFF380C12),
        brassLight = Color(0xFFFFF0BD),
        brassMid = Color(0xFFEBBA42),
        brassDark = Color(0xFF996B16),
        frameOuter = Color(0xFF9C2D30),
        frameMid = Color(0xFF6E1D21),
        frameInner = Color(0xFF3D171B),
        emptyCellTop = Color(0xFF5E393C),
        emptyCellBottom = Color(0xFF47292C),
        emptyCellBorder = Color(0xFFD9B266),
        trayTop = Color(0xFF8A292E),
        trayBottom = Color(0xFF52161B),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFFA6F5D4),
            midFace = Color(0xFF28B584),
            darkFacet = Color(0xFF126E50),
            innerGlow = Color(0xFF63DBB2),
            borderColor = Color(0xFF0A4532)
        ),
        frameStyle = BoardFrameStyle.BAKU_CARPET,
        cellMotif = EmptyCellMotif.DIAMOND_CREST,
        frameCornerDp = 11f,
        cellCornerFraction = 0.12f,
        buttonFaceTop = Color(0xFFC4493B),
        buttonFaceBottom = Color(0xFF73211D),
        relicBarTop = Color(0xFFF2C86B),
        relicBarMid = Color(0xFFB37D2B),
        relicBarBottom = Color(0xFF694316),
        socketEmptyTop = Color(0xFF42191C),
        socketEmptyBottom = Color(0xFF63282C),
        progressStart = Color(0xFFD93829),
        progressMid = Color(0xFFFFC13D),
        progressEnd = Color(0xFFFFF5CC),
        backdropTintTop = Color(0x2A471219)
    )

    val HANOI = ISTANBUL.copy(
        backdropRes = R.drawable.bg_hanoi,
        twilightDeep = Color(0xFF102924),
        plaqueTop = Color(0xFF1B574B),
        plaqueBottom = Color(0xFF0F3830),
        capsuleBg = Color(0xFF15473E),
        troughBg = Color(0xFF0C2B25),
        brassLight = Color(0xFFFFF4C9),
        brassMid = Color(0xFFE3B959),
        brassDark = Color(0xFF8C6720),
        frameOuter = Color(0xFF4F6B4E),
        frameMid = Color(0xFF334A34),
        frameInner = Color(0xFF1E3022),
        emptyCellTop = Color(0xFF325449),
        emptyCellBottom = Color(0xFF233D35),
        emptyCellBorder = Color(0xFF9AC2A6),
        trayTop = Color(0xFF436145),
        trayBottom = Color(0xFF263B29),
        previewCore = Color(0xFFFFF8D6),
        previewGlow = Color(0xFFFFC95C),
        ambientHalo = Color(0x4CB3FFD9),
        frameStyle = BoardFrameStyle.VICTORIAN_MAHOGANY,
        cellMotif = EmptyCellMotif.AMBER_HEX,
        frameCornerDp = 14f,
        cellCornerFraction = 0.16f,
        buttonFaceTop = Color(0xFF3E7866),
        buttonFaceBottom = Color(0xFF1E4539),
        relicBarTop = Color(0xFF8AB598),
        relicBarMid = Color(0xFF47735B),
        relicBarBottom = Color(0xFF234233),
        socketEmptyTop = Color(0xFF1A362C),
        socketEmptyBottom = Color(0xFF2D5447),
        progressStart = Color(0xFF2EB58A),
        progressMid = Color(0xFF9EE8C2),
        progressEnd = Color(0xFFFFF4C4),
        backdropTintTop = Color(0x260F382F)
    )

    val BALI = ISTANBUL.copy(
        backdropRes = R.drawable.bg_bali,
        twilightDeep = Color(0xFF1C2338),
        plaqueTop = Color(0xFF2D6673),
        plaqueBottom = Color(0xFF19404A),
        capsuleBg = Color(0xFF22505C),
        troughBg = Color(0xFF123038),
        brassLight = Color(0xFFFFF0D4),
        brassMid = Color(0xFFED9E66),
        brassDark = Color(0xFF965331),
        frameOuter = Color(0xFF876450),
        frameMid = Color(0xFF5C4438),
        frameInner = Color(0xFF382A2B),
        emptyCellTop = Color(0xFF43636B),
        emptyCellBottom = Color(0xFF314B52),
        emptyCellBorder = Color(0xFF9AC9CF),
        trayTop = Color(0xFF7A5645),
        trayBottom = Color(0xFF473129),
        crimson = GemBlockStyle(
            lightFacet = Color(0xFFFFBDA8),
            midFace = Color(0xFFFF6B57),
            darkFacet = Color(0xFFB33229),
            innerGlow = Color(0xFFFF9680),
            borderColor = Color(0xFF751D17)
        ),
        frameStyle = BoardFrameStyle.CAIRO_SANDSTONE,
        cellMotif = EmptyCellMotif.SAKURA_PETAL,
        frameCornerDp = 16f,
        cellCornerFraction = 0.19f,
        buttonFaceTop = Color(0xFFBA7C56),
        buttonFaceBottom = Color(0xFF6B4330),
        relicBarTop = Color(0xFFE0B28F),
        relicBarMid = Color(0xFF996B52),
        relicBarBottom = Color(0xFF593B2F),
        socketEmptyTop = Color(0xFF2C3E42),
        socketEmptyBottom = Color(0xFF425C61),
        progressStart = Color(0xFFFF7A5C),
        progressMid = Color(0xFFFFCA73),
        progressEnd = Color(0xFFFFF4D6),
        backdropTintTop = Color(0x261B3845)
    )

    val CAIRO = LONDON.copy(
        backdropRes = R.drawable.bg_egypt,
        twilightDeep = Color(0xFF382716),
        plaqueTop = Color(0xFF9C7240),
        plaqueBottom = Color(0xFF634522),
        capsuleBg = Color(0xFF78562C),
        troughBg = Color(0xFF473018),
        brassLight = Color(0xFFFFF4C9),
        brassMid = Color(0xFFE6B555),
        brassDark = Color(0xFF8F641D),
        frameOuter = Color(0xFFC9A673),
        frameMid = Color(0xFF99794E),
        frameInner = Color(0xFF57422A),
        emptyCellTop = Color(0xFF786245),
        emptyCellBottom = Color(0xFF5C4932),
        emptyCellBorder = Color(0xFFE3C48A),
        trayTop = Color(0xFFB5915E),
        trayBottom = Color(0xFF6E5432),
        frameStyle = BoardFrameStyle.CAIRO_SANDSTONE,
        cellMotif = EmptyCellMotif.SANDSTONE_ANKH,
        frameCornerDp = 9f,
        cellCornerFraction = 0.08f,
        buttonFaceTop = Color(0xFFC79B5A),
        buttonFaceBottom = Color(0xFF78582B),
        relicBarTop = Color(0xFFE8C88A),
        relicBarMid = Color(0xFFAB8549),
        relicBarBottom = Color(0xFF694D25),
        socketEmptyTop = Color(0xFF4A371E),
        socketEmptyBottom = Color(0xFF6E532F),
        progressStart = Color(0xFFD98F26),
        progressMid = Color(0xFFFFD166),
        progressEnd = Color(0xFFFFF6CC),
        backdropTintTop = Color(0x26593818)
    )

    val TOKYO = PARIS.copy(
        backdropRes = R.drawable.bg_tokyo,
        twilightDeep = Color(0xFF291B2E),
        plaqueTop = Color(0xFF6B3654),
        plaqueBottom = Color(0xFF3E1D33),
        capsuleBg = Color(0xFF522841),
        troughBg = Color(0xFF301628),
        brassLight = Color(0xFFFFECF2),
        brassMid = Color(0xFFF09EB5),
        brassDark = Color(0xFF944F67),
        frameOuter = Color(0xFF7A4842),
        frameMid = Color(0xFF542F2D),
        frameInner = Color(0xFF361F22),
        emptyCellTop = Color(0xFF5C404E),
        emptyCellBottom = Color(0xFF472F3C),
        emptyCellBorder = Color(0xFFDE9EB3),
        trayTop = Color(0xFF734440),
        trayBottom = Color(0xFF452627),
        sapphire = GemBlockStyle(
            lightFacet = Color(0xFFB0F8FF),
            midFace = Color(0xFF38C9E0),
            darkFacet = Color(0xFF19788F),
            innerGlow = Color(0xFF75EBFF),
            borderColor = Color(0xFF0E4A59)
        ),
        frameStyle = BoardFrameStyle.TOKYO_CEDAR,
        cellMotif = EmptyCellMotif.SAKURA_PETAL,
        frameCornerDp = 15f,
        cellCornerFraction = 0.20f,
        buttonFaceTop = Color(0xFFD17B93),
        buttonFaceBottom = Color(0xFF803E53),
        relicBarTop = Color(0xFFF5B3C4),
        relicBarMid = Color(0xFFB5677E),
        relicBarBottom = Color(0xFF703A4B),
        socketEmptyTop = Color(0xFF3D222D),
        socketEmptyBottom = Color(0xFF5E3646),
        progressStart = Color(0xFFFF6BA3),
        progressMid = Color(0xFFFFB5D1),
        progressEnd = Color(0xFFFFF2F7),
        backdropTintTop = Color(0x264D1E3B)
    )

    val LOS_ANGELES = PARIS.copy(
        backdropRes = R.drawable.bg_los_angeles,
        twilightDeep = Color(0xFF281938),
        plaqueTop = Color(0xFF6E3563),
        plaqueBottom = Color(0xFF3D1C3D),
        capsuleBg = Color(0xFF54284E),
        troughBg = Color(0xFF2E142E),
        brassLight = Color(0xFFFFF2CF),
        brassMid = Color(0xFFFFB36B),
        brassDark = Color(0xFFA85633),
        frameOuter = Color(0xFF8C5A73),
        frameMid = Color(0xFF5E3852),
        frameInner = Color(0xFF361F36),
        emptyCellTop = Color(0xFF593E63),
        emptyCellBottom = Color(0xFF432D4D),
        emptyCellBorder = Color(0xFFE3A8C4),
        trayTop = Color(0xFF7A4B63),
        trayBottom = Color(0xFF47293D),
        previewCore = Color(0xFFFFF5D4),
        previewGlow = Color(0xFFFF9BD6),
        ambientHalo = Color(0x52FFC78C),
        frameStyle = BoardFrameStyle.NEW_YORK_DECO,
        cellMotif = EmptyCellMotif.ART_DECO_FAN,
        frameCornerDp = 12f,
        cellCornerFraction = 0.14f,
        buttonFaceTop = Color(0xFFD9846B),
        buttonFaceBottom = Color(0xFF80423B),
        relicBarTop = Color(0xFFFFC999),
        relicBarMid = Color(0xFFBF6E5C),
        relicBarBottom = Color(0xFF753B38),
        socketEmptyTop = Color(0xFF3D2238),
        socketEmptyBottom = Color(0xFF5C3454),
        progressStart = Color(0xFFFF5E9A),
        progressMid = Color(0xFFFFB86B),
        progressEnd = Color(0xFFFFF4CC),
        backdropTintTop = Color(0x284A1E47)
    )

    val NEW_YORK = LONDON.copy(
        backdropRes = R.drawable.bg_new_york,
        twilightDeep = Color(0xFF141E2B),
        plaqueTop = Color(0xFF283B52),
        plaqueBottom = Color(0xFF162233),
        capsuleBg = Color(0xFF1F2F42),
        troughBg = Color(0xFF111A26),
        brassLight = Color(0xFFFFF4C4),
        brassMid = Color(0xFFE3B952),
        brassDark = Color(0xFF8C6B1F),
        frameOuter = Color(0xFF57606B),
        frameMid = Color(0xFF3A414A),
        frameInner = Color(0xFF232830),
        emptyCellTop = Color(0xFF3F4A59),
        emptyCellBottom = Color(0xFF2E3745),
        emptyCellBorder = Color(0xFFD4BA78),
        trayTop = Color(0xFF4D5663),
        trayBottom = Color(0xFF2B313B),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFFA8F2DE),
            midFace = Color(0xFF40B59A),
            darkFacet = Color(0xFF1F705E),
            innerGlow = Color(0xFF73DEC6),
            borderColor = Color(0xFF11473B)
        ),
        frameStyle = BoardFrameStyle.NEW_YORK_DECO,
        cellMotif = EmptyCellMotif.ART_DECO_FAN,
        frameCornerDp = 6f,
        cellCornerFraction = 0.05f,
        buttonFaceTop = Color(0xFFD9AE48),
        buttonFaceBottom = Color(0xFF7A5D1E),
        relicBarTop = Color(0xFFEBD082),
        relicBarMid = Color(0xFF9E803B),
        relicBarBottom = Color(0xFF59461E),
        socketEmptyTop = Color(0xFF242B36),
        socketEmptyBottom = Color(0xFF3B4554),
        progressStart = Color(0xFFC99628),
        progressMid = Color(0xFFFFDC73),
        progressEnd = Color(0xFFFFF9DB),
        backdropTintTop = Color(0x26122136)
    )

    val NIGERIA = BAKU.copy(
        backdropRes = R.drawable.bg_nigeria,
        twilightDeep = Color(0xFF2B1A12),
        plaqueTop = Color(0xFF8C421C),
        plaqueBottom = Color(0xFF542510),
        capsuleBg = Color(0xFF6E3316),
        troughBg = Color(0xFF3B1A0B),
        brassLight = Color(0xFFFFF0C2),
        brassMid = Color(0xFFE8A440),
        brassDark = Color(0xFF8F5519),
        frameOuter = Color(0xFFA65728),
        frameMid = Color(0xFF733919),
        frameInner = Color(0xFF45210F),
        emptyCellTop = Color(0xFF6B4229),
        emptyCellBottom = Color(0xFF52301C),
        emptyCellBorder = Color(0xFFE0AE68),
        trayTop = Color(0xFF8C4C26),
        trayBottom = Color(0xFF542C16),
        frameStyle = BoardFrameStyle.BAKU_CARPET,
        cellMotif = EmptyCellMotif.OTTOMAN_STAR,
        frameCornerDp = 12f,
        cellCornerFraction = 0.14f,
        buttonFaceTop = Color(0xFFD68635),
        buttonFaceBottom = Color(0xFF7A4115),
        relicBarTop = Color(0xFFF5C469),
        relicBarMid = Color(0xFFBA752B),
        relicBarBottom = Color(0xFF704114),
        socketEmptyTop = Color(0xFF472413),
        socketEmptyBottom = Color(0xFF69381E),
        progressStart = Color(0xFFD96926),
        progressMid = Color(0xFFFFBD4A),
        progressEnd = Color(0xFFFFF4C7),
        backdropTintTop = Color(0x264A210F)
    )

    val DR_CONGO = HANOI.copy(
        backdropRes = R.drawable.bg_dr_congo,
        twilightDeep = Color(0xFF0D241C),
        plaqueTop = Color(0xFF195C42),
        plaqueBottom = Color(0xFF0E3828),
        capsuleBg = Color(0xFF144A36),
        troughBg = Color(0xFF0A261B),
        brassLight = Color(0xFFFFF2BD),
        brassMid = Color(0xFFDEB24E),
        brassDark = Color(0xFF82601A),
        frameOuter = Color(0xFF286E4E),
        frameMid = Color(0xFF194D36),
        frameInner = Color(0xFF0F3022),
        emptyCellTop = Color(0xFF275943),
        emptyCellBottom = Color(0xFF1A4030),
        emptyCellBorder = Color(0xFF8FD4A8),
        trayTop = Color(0xFF256146),
        trayBottom = Color(0xFF133B2A),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFFB3FFD9),
            midFace = Color(0xFF22D485),
            darkFacet = Color(0xFF0D7D4C),
            innerGlow = Color(0xFF69F0B5),
            borderColor = Color(0xFF074F2F)
        ),
        frameStyle = BoardFrameStyle.VICTORIAN_MAHOGANY,
        cellMotif = EmptyCellMotif.AMBER_HEX,
        frameCornerDp = 15f,
        cellCornerFraction = 0.16f,
        buttonFaceTop = Color(0xFF33875F),
        buttonFaceBottom = Color(0xFF194D35),
        relicBarTop = Color(0xFF82C49A),
        relicBarMid = Color(0xFF3D7D5B),
        relicBarBottom = Color(0xFF1E4A33),
        socketEmptyTop = Color(0xFF123325),
        socketEmptyBottom = Color(0xFF22523E),
        progressStart = Color(0xFF1EBA74),
        progressMid = Color(0xFF8CF0BD),
        progressEnd = Color(0xFFFFF5C7),
        backdropTintTop = Color(0x280C2E20)
    )

    val SOUTH_AFRICA = NEW_YORK.copy(
        backdropRes = R.drawable.bg_south_africa,
        twilightDeep = Color(0xFF182238),
        plaqueTop = Color(0xFF2E4973),
        plaqueBottom = Color(0xFF1B2E4D),
        capsuleBg = Color(0xFF243B5E),
        troughBg = Color(0xFF132036),
        brassLight = Color(0xFFFFF4D1),
        brassMid = Color(0xFFEBA86E),
        brassDark = Color(0xFF965A33),
        frameOuter = Color(0xFF615C73),
        frameMid = Color(0xFF423F52),
        frameInner = Color(0xFF282736),
        emptyCellTop = Color(0xFF474E6B),
        emptyCellBottom = Color(0xFF343B54),
        emptyCellBorder = Color(0xFFD9C09E),
        trayTop = Color(0xFF5A536B),
        trayBottom = Color(0xFF353142),
        frameStyle = BoardFrameStyle.BERLIN_STONE,
        cellMotif = EmptyCellMotif.DIAMOND_CREST,
        frameCornerDp = 10f,
        cellCornerFraction = 0.10f,
        buttonFaceTop = Color(0xFFD49263),
        buttonFaceBottom = Color(0xFF7D4D2E),
        relicBarTop = Color(0xFFF2C8A0),
        relicBarMid = Color(0xFFA87752),
        relicBarBottom = Color(0xFF61422C),
        socketEmptyTop = Color(0xFF292E42),
        socketEmptyBottom = Color(0xFF404866),
        progressStart = Color(0xFF4A90E2),
        progressMid = Color(0xFFFFB880),
        progressEnd = Color(0xFFFFF6D6),
        backdropTintTop = Color(0x261B2A47)
    )

    val MADAGASCAR = CAIRO.copy(
        backdropRes = R.drawable.bg_madagascar,
        twilightDeep = Color(0xFF2E182B),
        plaqueTop = Color(0xFF7A3548),
        plaqueBottom = Color(0xFF4A1D2D),
        capsuleBg = Color(0xFF612839),
        troughBg = Color(0xFF361420),
        brassLight = Color(0xFFFFEFC2),
        brassMid = Color(0xFFE8A44A),
        brassDark = Color(0xFF8F561E),
        frameOuter = Color(0xFF964F33),
        frameMid = Color(0xFF6B3422),
        frameInner = Color(0xFF421F17),
        emptyCellTop = Color(0xFF693F3C),
        emptyCellBottom = Color(0xFF4F2C2D),
        emptyCellBorder = Color(0xFFE3AE7D),
        trayTop = Color(0xFF854430),
        trayBottom = Color(0xFF4D251C),
        frameStyle = BoardFrameStyle.CAIRO_SANDSTONE,
        cellMotif = EmptyCellMotif.SANDSTONE_ANKH,
        frameCornerDp = 15f,
        cellCornerFraction = 0.14f,
        buttonFaceTop = Color(0xFFD17A45),
        buttonFaceBottom = Color(0xFF783B1F),
        relicBarTop = Color(0xFFF2BE79),
        relicBarMid = Color(0xFFB57238),
        relicBarBottom = Color(0xFF693C1C),
        socketEmptyTop = Color(0xFF472026),
        socketEmptyBottom = Color(0xFF6B333B),
        progressStart = Color(0xFFD95B38),
        progressMid = Color(0xFFFFB54D),
        progressEnd = Color(0xFFFFF4C7),
        backdropTintTop = Color(0x26421728)
    )

    val SYDNEY = ISTANBUL.copy(
        backdropRes = R.drawable.bg_sydney,
        twilightDeep = Color(0xFF10253B),
        plaqueTop = Color(0xFF1B5778),
        plaqueBottom = Color(0xFF10374F),
        capsuleBg = Color(0xFF154763),
        troughBg = Color(0xFF0C2A3D),
        brassLight = Color(0xFFFFF7DC),
        brassMid = Color(0xFFE8C87E),
        brassDark = Color(0xFF8F743B),
        frameOuter = Color(0xFF4B7C96),
        frameMid = Color(0xFF2D556E),
        frameInner = Color(0xFF19364A),
        emptyCellTop = Color(0xFF2B5C78),
        emptyCellBottom = Color(0xFF1E445C),
        emptyCellBorder = Color(0xFFA8DDF0),
        trayTop = Color(0xFF3E6F8A),
        trayBottom = Color(0xFF204359),
        sapphire = GemBlockStyle(
            lightFacet = Color(0xFFB5F2FF),
            midFace = Color(0xFF22B5E8),
            darkFacet = Color(0xFF0D6894),
            innerGlow = Color(0xFF6EDBFF),
            borderColor = Color(0xFF074261)
        ),
        frameStyle = BoardFrameStyle.PARISIENNE_IRON,
        cellMotif = EmptyCellMotif.ART_DECO_FAN,
        frameCornerDp = 16f,
        cellCornerFraction = 0.16f,
        buttonFaceTop = Color(0xFF3885A8),
        buttonFaceBottom = Color(0xFF1C4F6B),
        relicBarTop = Color(0xFFA8D4E6),
        relicBarMid = Color(0xFF4D88A6),
        relicBarBottom = Color(0xFF244F69),
        socketEmptyTop = Color(0xFF133347),
        socketEmptyBottom = Color(0xFF23526E),
        progressStart = Color(0xFF22A6D9),
        progressMid = Color(0xFF8CE6FF),
        progressEnd = Color(0xFFFFF6D6),
        backdropTintTop = Color(0x260E2B45)
    )

    val ANTARCTICA = PARIS.copy(
        backdropRes = R.drawable.bg_antarctica,
        twilightDeep = Color(0xFF0C1E33),
        plaqueTop = Color(0xFF1E4E73),
        plaqueBottom = Color(0xFF11314D),
        capsuleBg = Color(0xFF184161),
        troughBg = Color(0xFF0D263B),
        brassLight = Color(0xFFE6FAFF),
        brassMid = Color(0xFF9AD9F0),
        brassDark = Color(0xFF4B84A3),
        brassRim = Color(0xFFC4F1FF),
        frameOuter = Color(0xFF6FAFD1),
        frameMid = Color(0xFF417B9E),
        frameInner = Color(0xFF1D4159),
        emptyCellTop = Color(0xFF33688A),
        emptyCellBottom = Color(0xFF234D6B),
        emptyCellBorder = Color(0xFFBDEEFF),
        trayTop = Color(0xFF4B87AB),
        trayBottom = Color(0xFF245170),
        pedestalTop = Color(0xFFD6F5FF),
        pedestalBottom = Color(0xFF6BA6C7),
        goldText = Color(0xFFF2FCFF),
        warmCream = Color(0xFFE3F6FF),
        previewCore = Color(0xFF9EFFEB),
        previewGlow = Color(0xFF47E0C4),
        ambientHalo = Color(0x4C7AFFEA),
        crimson = GemBlockStyle(
            lightFacet = Color(0xFFFFB5C5),
            midFace = Color(0xFFE84A6F),
            darkFacet = Color(0xFF991E3E),
            innerGlow = Color(0xFFFF85A1),
            borderColor = Color(0xFF611026)
        ),
        sapphire = GemBlockStyle(
            lightFacet = Color(0xFFBDF5FF),
            midFace = Color(0xFF2FB8EB),
            darkFacet = Color(0xFF146C99),
            innerGlow = Color(0xFF7AE2FF),
            borderColor = Color(0xFF0A4566)
        ),
        gold = GemBlockStyle(
            lightFacet = Color(0xFFFFF3B3),
            midFace = Color(0xFFFFC13B),
            darkFacet = Color(0xFFB3760E),
            innerGlow = Color(0xFFFFDC78),
            borderColor = Color(0xFF704606)
        ),
        emerald = GemBlockStyle(
            lightFacet = Color(0xFFB8FFE8),
            midFace = Color(0xFF24D6A1),
            darkFacet = Color(0xFF0E7D5E),
            innerGlow = Color(0xFF6EF5CA),
            borderColor = Color(0xFF074D3A)
        ),
        frameStyle = BoardFrameStyle.PARISIENNE_IRON,
        cellMotif = EmptyCellMotif.FLEUR_STAR,
        frameCornerDp = 16f,
        cellCornerFraction = 0.18f,
        buttonFaceTop = Color(0xFF4A92B8),
        buttonFaceBottom = Color(0xFF235675),
        relicBarTop = Color(0xFFB8E6F7),
        relicBarMid = Color(0xFF5D9FC2),
        relicBarBottom = Color(0xFF2B5E7D),
        socketEmptyTop = Color(0xFF14354D),
        socketEmptyBottom = Color(0xFF265678),
        progressStart = Color(0xFF2DD4BF),
        progressMid = Color(0xFF8CF7E8),
        progressEnd = Color(0xFFF2FFFF),
        backdropTintTop = Color(0x260A1E33),
        blockRenderStyle = BlockRenderStyle.PENGUIN
    )

    fun blockStyleFor(destinationId: String): BlockRenderStyle = when (destinationId) {
        "london" -> BlockRenderStyle.CROWN
        "paris" -> BlockRenderStyle.EIFFEL
        "berlin" -> BlockRenderStyle.GATE
        "warsaw" -> BlockRenderStyle.SHIELD
        "istanbul" -> BlockRenderStyle.TULIP
        "baku" -> BlockRenderStyle.FLAME
        "new_delhi" -> BlockRenderStyle.LOTUS
        "beijing" -> BlockRenderStyle.LANTERN
        "hanoi" -> BlockRenderStyle.PAGODA_STAR
        "bali" -> BlockRenderStyle.WAVE_FLOWER
        "egypt" -> BlockRenderStyle.PYRAMID
        "nigeria" -> BlockRenderStyle.MASK
        "dr_congo" -> BlockRenderStyle.LEAF
        "south_africa" -> BlockRenderStyle.DIAMOND
        "madagascar" -> BlockRenderStyle.BAOBAB
        "antarctica" -> BlockRenderStyle.PENGUIN
        "sydney" -> BlockRenderStyle.OPERA_SAILS
        "tokyo" -> BlockRenderStyle.SAKURA
        "los_angeles" -> BlockRenderStyle.STAR_REEL
        "new_york" -> BlockRenderStyle.TORCH
        else -> BlockRenderStyle.CROWN
    }

    fun themeFor(destinationId: String): CityVisualTheme {
        val base = when (destinationId) {
            "paris" -> PARIS
            "berlin" -> BERLIN
            "warsaw" -> WARSAW
            "istanbul" -> ISTANBUL
            "baku" -> BAKU
            "new_delhi" -> NEW_DELHI
            "beijing" -> BEIJING
            "hanoi" -> HANOI
            "bali" -> BALI
            "egypt" -> CAIRO
            "nigeria" -> NIGERIA
            "dr_congo" -> DR_CONGO
            "south_africa" -> SOUTH_AFRICA
            "madagascar" -> MADAGASCAR
            "antarctica" -> ANTARCTICA
            "sydney" -> SYDNEY
            "tokyo" -> TOKYO
            "los_angeles" -> LOS_ANGELES
            "new_york" -> NEW_YORK
            else -> LONDON
        }
        return base.copy(blockRenderStyle = blockStyleFor(destinationId))
    }

    fun backdropDrawableFor(destinationId: String): Int = when (destinationId) {
        "paris" -> R.drawable.bg_paris
        "berlin" -> R.drawable.bg_berlin
        "warsaw" -> R.drawable.bg_warsaw
        "istanbul" -> R.drawable.bg_istanbul
        "baku" -> R.drawable.bg_baku
        "new_delhi" -> R.drawable.bg_new_delhi
        "beijing" -> R.drawable.bg_beijing
        "hanoi" -> R.drawable.bg_hanoi
        "bali" -> R.drawable.bg_bali
        "egypt" -> R.drawable.bg_egypt
        "nigeria" -> R.drawable.bg_nigeria
        "dr_congo" -> R.drawable.bg_dr_congo
        "south_africa" -> R.drawable.bg_south_africa
        "madagascar" -> R.drawable.bg_madagascar
        "antarctica" -> R.drawable.bg_antarctica
        "sydney" -> R.drawable.bg_sydney
        "tokyo" -> R.drawable.bg_tokyo
        "los_angeles" -> R.drawable.bg_los_angeles
        "new_york" -> R.drawable.bg_new_york
        else -> R.drawable.bg_london
    }

    fun relicDrawableFor(relicId: String): Int = when (relicId) {
        "eiffel_spire" -> R.drawable.relic_eiffel_spire
        "brandenburg_keystone" -> R.drawable.relic_brandenburg_keystone
        "warsaw_amber" -> R.drawable.relic_warsaw_amber
        "bosphorus_compass" -> R.drawable.relic_bosphorus_compass
        "flame_tower_beacon" -> R.drawable.relic_flame_tower_beacon
        "lotus_medallion" -> R.drawable.relic_lotus_medallion
        "jade_dragon_seal" -> R.drawable.relic_jade_dragon_seal
        "hoan_kiem_lantern" -> R.drawable.relic_hoan_kiem_lantern
        "tidal_totem" -> R.drawable.relic_tidal_totem
        "scarab_seal" -> R.drawable.relic_scarab_seal
        "benin_bronze_mask" -> R.drawable.relic_benin_bronze_mask
        "congo_emerald_totem" -> R.drawable.relic_congo_emerald_totem
        "kimberley_diamond" -> R.drawable.relic_kimberley_diamond
        "baobab_heartwood" -> R.drawable.relic_baobab_heartwood
        "harbor_sail_opal" -> R.drawable.relic_harbor_sail_opal
        "aurora_penguin_charm" -> R.drawable.relic_aurora_penguin_charm
        "sakura_katana" -> R.drawable.relic_sakura_katana
        "golden_reel" -> R.drawable.relic_golden_reel
        "liberty_crown" -> R.drawable.relic_liberty_crown
        else -> R.drawable.relic_big_ben_chime
    }
}
