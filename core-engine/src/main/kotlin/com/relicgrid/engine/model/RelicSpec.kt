package com.relicgrid.engine.model

enum class RelicRarity(val label: String) {
    COMMON("COMMON"),
    RARE("RARE"),
    EPIC("EPIC"),
    LEGENDARY("LEGENDARY")
}

data class RelicSpec(
    val id: String,
    val name: String,
    val rarity: RelicRarity,
    val shortEffect: String,
    val originCityId: String,
    val synergyModifiers: Set<StageModifier> = emptySet(),
    val triggerLabel: String = "",
    val detailedEffect: String = shortEffect
)

data class RelicTriggerEvent(
    val relicId: String,
    val displayName: String,
    val callout: String,
    val bonusPoints: Int = 0,
    val multiplier: Float = 1f,
    val extraClearedCells: Set<GridPos> = emptySet()
)

object RelicCatalog {
    val BIG_BEN_CHIME = RelicSpec(
        id = "big_ben_chime",
        name = "BIG BEN CHIME",
        rarity = RelicRarity.COMMON,
        shortEffect = "+80 bonus pts & zaps 1 random block",
        originCityId = "london",
        triggerLabel = "EVERY 4TH MOVE",
        detailedEffect = "Every 4 pieces you place, Big Ben chimes: grants +80 bonus points and clears 1 random block on the board to open space."
    )

    val EIFFEL_SPIRE = RelicSpec(
        id = "eiffel_spire",
        name = "EIFFEL SPIRE",
        rarity = RelicRarity.RARE,
        shortEffect = "Column clears score ×2 points",
        originCityId = "paris",
        synergyModifiers = setOf(StageModifier.STARLIGHT_CELLS, StageModifier.CROSS_BRIDGE),
        triggerLabel = "VERTICAL COLUMN",
        detailedEffect = "Whenever you complete a full vertical column, that line clear earns double (×2) points."
    )

    val BRANDENBURG_KEYSTONE = RelicSpec(
        id = "brandenburg_keystone",
        name = "BRANDENBURG KEYSTONE",
        rarity = RelicRarity.COMMON,
        shortEffect = "+150 pts on top or bottom row",
        originCityId = "berlin",
        synergyModifiers = setOf(StageModifier.ARCHWAY_BONUS, StageModifier.PHARAOH_STONES),
        triggerLabel = "TOP / BOTTOM ROW",
        detailedEffect = "Clearing the very top or bottom row of the 8×8 grid grants +150 extra points."
    )

    val WARSAW_AMBER = RelicSpec(
        id = "warsaw_amber",
        name = "WARSAW AMBER",
        rarity = RelicRarity.RARE,
        shortEffect = "+100 pts per line on multi-clears",
        originCityId = "warsaw",
        synergyModifiers = setOf(StageModifier.MERMAID_SHIELD, StageModifier.EMBER_CELLS),
        triggerLabel = "2+ LINES AT ONCE",
        detailedEffect = "Clear 2 or more rows or columns in a single move to earn +100 bonus points for every line cleared."
    )

    val BOSPHORUS_COMPASS = RelicSpec(
        id = "bosphorus_compass",
        name = "BOSPHORUS COMPASS",
        rarity = RelicRarity.EPIC,
        shortEffect = "Cross-clears score ×2.5 points",
        originCityId = "istanbul",
        synergyModifiers = setOf(StageModifier.CROSS_BRIDGE, StageModifier.STARLIGHT_CELLS),
        triggerLabel = "ROW + COLUMN",
        detailedEffect = "Clear both a horizontal row and a vertical column in the same move to multiply the clear score by ×2.5."
    )

    val FLAME_TOWER_BEACON = RelicSpec(
        id = "flame_tower_beacon",
        name = "FLAME BEACON",
        rarity = RelicRarity.EPIC,
        shortEffect = "Multi-clears ×2 & blast 2 blocks",
        originCityId = "baku",
        synergyModifiers = setOf(StageModifier.EMBER_CELLS, StageModifier.MERMAID_SHIELD),
        triggerLabel = "2+ LINES AT ONCE",
        detailedEffect = "Clear 2 or more lines in one move to score ×2 points AND blast 2 extra blocks off the board."
    )

    val TIDAL_TOTEM = RelicSpec(
        id = "tidal_totem",
        name = "TIDAL TOTEM",
        rarity = RelicRarity.RARE,
        shortEffect = "+15 pts/block; 3+ lines +300 pts",
        originCityId = "bali",
        synergyModifiers = setOf(StageModifier.TIDAL_WAVE, StageModifier.MERMAID_SHIELD),
        triggerLabel = "EVERY MOVE",
        detailedEffect = "Awards +15 bonus points for every single block you place, plus a +300 bonus whenever you clear 3+ lines at once."
    )

    val SCARAB_SEAL = RelicSpec(
        id = "scarab_seal",
        name = "SCARAB SEAL",
        rarity = RelicRarity.EPIC,
        shortEffect = "Outer edge clears score ×2.5",
        originCityId = "egypt",
        synergyModifiers = setOf(StageModifier.ARCHWAY_BONUS, StageModifier.PHARAOH_STONES),
        triggerLabel = "BOARD EDGE LINE",
        detailedEffect = "Clearing any outer edge line (top row, bottom row, left column, or right column) multiplies the score by ×2.5."
    )

    val LOTUS_MEDALLION = RelicSpec(
        id = "lotus_medallion",
        name = "LOTUS MEDALLION",
        rarity = RelicRarity.RARE,
        shortEffect = "Every 3rd clear blooms +200 pts",
        originCityId = "new_delhi",
        synergyModifiers = setOf(StageModifier.DIYA_LAMPS, StageModifier.LANTERN_CHAIN),
        triggerLabel = "EVERY 3RD CLEAR",
        detailedEffect = "Every 3rd move that clears a line blooms with a +200 festival bonus."
    )

    val JADE_DRAGON_SEAL = RelicSpec(
        id = "jade_dragon_seal",
        name = "JADE DRAGON SEAL",
        rarity = RelicRarity.EPIC,
        shortEffect = "4+ tile pieces ×2 & +40/line",
        originCityId = "beijing",
        synergyModifiers = setOf(StageModifier.DRAGON_LINE, StageModifier.FINALE_RUSH),
        triggerLabel = "4+ BLOCK PIECE",
        detailedEffect = "Placing a piece with 4 or more blocks doubles its placement points and adds +40 bonus points per line cleared."
    )

    val HOAN_KIEM_LANTERN = RelicSpec(
        id = "hoan_kiem_lantern",
        name = "HOAN KIEM LANTERN",
        rarity = RelicRarity.RARE,
        shortEffect = "Streaks ramp 1.5× faster",
        originCityId = "hanoi",
        synergyModifiers = setOf(StageModifier.LANTERN_CHAIN, StageModifier.NEON_OVERDRIVE),
        triggerLabel = "CLEAR STREAK",
        detailedEffect = "Consecutive turns with line clears gain +0.25× extra streak multiplier per step."
    )

    val SAKURA_KATANA = RelicSpec(
        id = "sakura_katana",
        name = "SAKURA KATANA",
        rarity = RelicRarity.EPIC,
        shortEffect = "Slices a half-full line & +120 pts",
        originCityId = "tokyo",
        synergyModifiers = setOf(StageModifier.NEON_OVERDRIVE, StageModifier.TIDAL_WAVE),
        triggerLabel = "3+ CLEAR STREAK",
        detailedEffect = "Reach a 3+ clear streak to slice away a row or column with 4+ blocks and earn +120 bonus points."
    )

    val GOLDEN_REEL = RelicSpec(
        id = "golden_reel",
        name = "GOLDEN REEL",
        rarity = RelicRarity.EPIC,
        shortEffect = "+0.5× per other Relic triggered",
        originCityId = "los_angeles",
        synergyModifiers = setOf(StageModifier.SPOTLIGHT_PRESSURE, StageModifier.FINALE_RUSH),
        triggerLabel = "RELIC COMBO",
        detailedEffect = "Each other Relic that activates on the same move adds +0.5× to your line clear multiplier."
    )

    val LIBERTY_CROWN = RelicSpec(
        id = "liberty_crown",
        name = "LIBERTY CROWN",
        rarity = RelicRarity.LEGENDARY,
        shortEffect = "+0.5× clear mult; multi +250 pts",
        originCityId = "new_york",
        synergyModifiers = setOf(StageModifier.FINALE_RUSH, StageModifier.SPOTLIGHT_PRESSURE),
        triggerLabel = "ANY LINE CLEAR",
        detailedEffect = "Adds +0.5× to every line clear multiplier (stacking with all Relics) and grants +250 bonus points on multi-line clears."
    )

    val BENIN_BRONZE_MASK = RelicSpec(
        id = "benin_bronze_mask",
        name = "BENIN BRONZE MASK",
        rarity = RelicRarity.RARE,
        shortEffect = "Horizontal row clears score ×1.8",
        originCityId = "nigeria",
        synergyModifiers = setOf(StageModifier.LAGOS_RHYTHM, StageModifier.DRAGON_LINE),
        triggerLabel = "HORIZONTAL ROW",
        detailedEffect = "Whenever you complete a full horizontal row, that line clear earns ×1.8 points."
    )

    val CONGO_EMERALD_TOTEM = RelicSpec(
        id = "congo_emerald_totem",
        name = "CONGO EMERALD TOTEM",
        rarity = RelicRarity.EPIC,
        shortEffect = "2+ lines: +180 pts & zaps 1 block",
        originCityId = "dr_congo",
        synergyModifiers = setOf(StageModifier.RAINFOREST_CANOPY, StageModifier.TIDAL_WAVE),
        triggerLabel = "2+ LINES AT ONCE",
        detailedEffect = "Clearing 2 or more lines at once blooms with +180 bonus points and clears 1 extra crowded block."
    )

    val KIMBERLEY_DIAMOND = RelicSpec(
        id = "kimberley_diamond",
        name = "KIMBERLEY DIAMOND",
        rarity = RelicRarity.EPIC,
        shortEffect = "5+ tile pieces ×2.5 & +140 on clear",
        originCityId = "south_africa",
        synergyModifiers = setOf(StageModifier.DIAMOND_REEF, StageModifier.FINALE_RUSH),
        triggerLabel = "5+ BLOCK PIECE",
        detailedEffect = "Placing a large 5+ block piece awards ×2.5 placement points plus +140 bonus points when it clears a line."
    )

    val BAOBAB_HEARTWOOD = RelicSpec(
        id = "baobab_heartwood",
        name = "BAOBAB HEARTWOOD",
        rarity = RelicRarity.RARE,
        shortEffect = "Every 3rd move +100 pts; col +80",
        originCityId = "madagascar",
        synergyModifiers = setOf(StageModifier.BAOBAB_GROVE, StageModifier.ARCHWAY_BONUS),
        triggerLabel = "EVERY 3RD MOVE",
        detailedEffect = "Every 3rd move grants +100 heartwood points, plus +80 extra points whenever you clear a vertical column."
    )

    val HARBOR_SAIL_OPAL = RelicSpec(
        id = "harbor_sail_opal",
        name = "HARBOR SAIL OPAL",
        rarity = RelicRarity.EPIC,
        shortEffect = "Cross-clear +220 pts & blasts 2 blocks",
        originCityId = "sydney",
        synergyModifiers = setOf(StageModifier.HARBOR_SAILS, StageModifier.CROSS_BRIDGE),
        triggerLabel = "ROW + COLUMN",
        detailedEffect = "Clearing a row and column together grants +220 bonus points and washes away 2 extra blocks."
    )

    val AURORA_PENGUIN_CHARM = RelicSpec(
        id = "aurora_penguin_charm",
        name = "AURORA PENGUIN",
        rarity = RelicRarity.LEGENDARY,
        shortEffect = "Every clear +150 pts & +0.4× mult",
        originCityId = "antarctica",
        synergyModifiers = setOf(StageModifier.GLACIER_MARCH, StageModifier.NEON_OVERDRIVE),
        triggerLabel = "ANY LINE CLEAR",
        detailedEffect = "Every line clear dances with aurora magic: grants +150 bonus points and +0.4× extra clear multiplier."
    )

    val ALL: List<RelicSpec> = listOf(
        BIG_BEN_CHIME,
        EIFFEL_SPIRE,
        BRANDENBURG_KEYSTONE,
        WARSAW_AMBER,
        BOSPHORUS_COMPASS,
        FLAME_TOWER_BEACON,
        LOTUS_MEDALLION,
        JADE_DRAGON_SEAL,
        HOAN_KIEM_LANTERN,
        TIDAL_TOTEM,
        SCARAB_SEAL,
        BENIN_BRONZE_MASK,
        CONGO_EMERALD_TOTEM,
        KIMBERLEY_DIAMOND,
        BAOBAB_HEARTWOOD,
        AURORA_PENGUIN_CHARM,
        HARBOR_SAIL_OPAL,
        SAKURA_KATANA,
        GOLDEN_REEL,
        LIBERTY_CROWN
    )

    val M2_DRAFT_POOL: List<RelicSpec> = ALL

    fun byId(id: String): RelicSpec? = ALL.firstOrNull { it.id == id }
}
