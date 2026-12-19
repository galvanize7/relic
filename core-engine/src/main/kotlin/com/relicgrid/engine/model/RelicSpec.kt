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
    val synergyModifiers: Set<StageModifier> = emptySet()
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
        shortEffect = "Every 4th move: +80 pts & clears 1 block",
        originCityId = "london"
    )

    val EIFFEL_SPIRE = RelicSpec(
        id = "eiffel_spire",
        name = "EIFFEL SPIRE",
        rarity = RelicRarity.RARE,
        shortEffect = "Column clears score ×2",
        originCityId = "paris",
        synergyModifiers = setOf(StageModifier.STARLIGHT_CELLS, StageModifier.CROSS_BRIDGE)
    )

    val BRANDENBURG_KEYSTONE = RelicSpec(
        id = "brandenburg_keystone",
        name = "BRANDENBURG KEYSTONE",
        rarity = RelicRarity.COMMON,
        shortEffect = "Outer-row clears give +150 pts",
        originCityId = "berlin",
        synergyModifiers = setOf(StageModifier.ARCHWAY_BONUS, StageModifier.PHARAOH_STONES)
    )

    val WARSAW_AMBER = RelicSpec(
        id = "warsaw_amber",
        name = "WARSAW AMBER",
        rarity = RelicRarity.RARE,
        shortEffect = "Multi-line clears gain +100 pts per line",
        originCityId = "warsaw",
        synergyModifiers = setOf(StageModifier.MERMAID_SHIELD, StageModifier.EMBER_CELLS)
    )

    val BOSPHORUS_COMPASS = RelicSpec(
        id = "bosphorus_compass",
        name = "BOSPHORUS COMPASS",
        rarity = RelicRarity.EPIC,
        shortEffect = "Row + column cross-clears score ×2.5",
        originCityId = "istanbul",
        synergyModifiers = setOf(StageModifier.CROSS_BRIDGE, StageModifier.STARLIGHT_CELLS)
    )

    val FLAME_TOWER_BEACON = RelicSpec(
        id = "flame_tower_beacon",
        name = "FLAME BEACON",
        rarity = RelicRarity.EPIC,
        shortEffect = "Multi-line clears blast +2 cells & ×2",
        originCityId = "baku",
        synergyModifiers = setOf(StageModifier.EMBER_CELLS, StageModifier.MERMAID_SHIELD)
    )

    val TIDAL_TOTEM = RelicSpec(
        id = "tidal_totem",
        name = "TIDAL TOTEM",
        rarity = RelicRarity.RARE,
        shortEffect = "+15 pts per block; 3+ lines +300 pts",
        originCityId = "bali",
        synergyModifiers = setOf(StageModifier.TIDAL_WAVE, StageModifier.MERMAID_SHIELD)
    )

    val SCARAB_SEAL = RelicSpec(
        id = "scarab_seal",
        name = "SCARAB SEAL",
        rarity = RelicRarity.EPIC,
        shortEffect = "Outer edge line clears score ×2.5",
        originCityId = "egypt",
        synergyModifiers = setOf(StageModifier.ARCHWAY_BONUS, StageModifier.PHARAOH_STONES)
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
