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

    val M2_DRAFT_POOL: List<RelicSpec> = listOf(
        BIG_BEN_CHIME,
        EIFFEL_SPIRE,
        BRANDENBURG_KEYSTONE,
        WARSAW_AMBER,
        BOSPHORUS_COMPASS,
        FLAME_TOWER_BEACON,
        TIDAL_TOTEM,
        SCARAB_SEAL
    )

    fun byId(id: String): RelicSpec? = M2_DRAFT_POOL.firstOrNull { it.id == id }
}
