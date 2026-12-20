package com.relicgrid.engine.model

enum class Continent(val label: String) {
    EUROPE("EUROPE"),
    ASIA("ASIA"),
    AFRICA("AFRICA"),
    AMERICA("AMERICA")
}

enum class DifficultyTier(val label: String) {
    EASY("EASY"),
    MEDIUM("MEDIUM"),
    HARD("HARD")
}

data class MapPoint(val xFraction: Float, val yFraction: Float)

enum class LandmarkId {
    LONDON,
    PARIS,
    BERLIN,
    WARSAW,
    ISTANBUL,
    BAKU,
    NEW_DELHI,
    BEIJING,
    HANOI,
    BALI,
    EGYPT,
    TOKYO,
    LOS_ANGELES,
    NEW_YORK
}

enum class ParticleStyle {
    MIST,
    SPARKLES,
    LEAVES,
    EMBERS,
    LANTERNS,
    PETALS,
    SAND,
    FIREWORKS
}

enum class StageModifier {
    NONE,
    STARLIGHT_CELLS,
    ARCHWAY_BONUS,
    MERMAID_SHIELD,
    CROSS_BRIDGE,
    EMBER_CELLS,
    DIYA_LAMPS,
    DRAGON_LINE,
    LANTERN_CHAIN,
    TIDAL_WAVE,
    PHARAOH_STONES,
    NEON_OVERDRIVE,
    SPOTLIGHT_PRESSURE,
    FINALE_RUSH
}

data class DestinationSpec(
    val id: String,
    val displayName: String,
    val country: String,
    val continent: Continent,
    val difficulty: DifficultyTier,
    val routeOrder: Int,
    val mapPosition: MapPoint,
    val targetScore: Int,
    val landmarkStyle: LandmarkId,
    val particleStyle: ParticleStyle,
    val boardModifier: StageModifier,
    val signatureRelicId: String,
    val twistTitle: String = "",
    val twistDescription: String = "",
    /** Number of carved stone obstacles pre-placed on the board (0 for Easy cities). */
    val obstacleCount: Int = 0
) {
    /** Formatted capsule displayed beneath the city name (never contains stage numbers). */
    val tierCapsule: String get() = "${continent.label} · ${difficulty.label}"
}

object DestinationCatalog {
    val LONDON = DestinationSpec(
        id = "london",
        displayName = "LONDON",
        country = "United Kingdom",
        continent = Continent.EUROPE,
        difficulty = DifficultyTier.EASY,
        routeOrder = 1,
        mapPosition = MapPoint(0.037f, 0.383f),
        targetScore = 5000,
        landmarkStyle = LandmarkId.LONDON,
        particleStyle = ParticleStyle.MIST,
        boardModifier = StageModifier.NONE,
        signatureRelicId = "big_ben_chime",
        twistTitle = "Classic Grid",
        twistDescription = "Clean 8×8 board with golden clear previews"
    )

    val PARIS = DestinationSpec(
        id = "paris",
        displayName = "PARIS",
        country = "France",
        continent = Continent.EUROPE,
        difficulty = DifficultyTier.EASY,
        routeOrder = 2,
        mapPosition = MapPoint(0.052f, 0.408f),
        targetScore = 7000,
        landmarkStyle = LandmarkId.PARIS,
        particleStyle = ParticleStyle.SPARKLES,
        boardModifier = StageModifier.STARLIGHT_CELLS,
        signatureRelicId = "eiffel_spire",
        twistTitle = "Starlight Cells",
        twistDescription = "Clear through glowing stars for ×1.5 flare"
    )

    val BERLIN = DestinationSpec(
        id = "berlin",
        displayName = "BERLIN",
        country = "Germany",
        continent = Continent.EUROPE,
        difficulty = DifficultyTier.EASY,
        routeOrder = 3,
        mapPosition = MapPoint(0.080f, 0.376f),
        targetScore = 9500,
        landmarkStyle = LandmarkId.BERLIN,
        particleStyle = ParticleStyle.SPARKLES,
        boardModifier = StageModifier.ARCHWAY_BONUS,
        signatureRelicId = "brandenburg_keystone",
        twistTitle = "Archway Bonus",
        twistDescription = "Clearing top or bottom row grants +120"
    )

    val WARSAW = DestinationSpec(
        id = "warsaw",
        displayName = "WARSAW",
        country = "Poland",
        continent = Continent.EUROPE,
        difficulty = DifficultyTier.EASY,
        routeOrder = 4,
        mapPosition = MapPoint(0.106f, 0.378f),
        targetScore = 12500,
        landmarkStyle = LandmarkId.WARSAW,
        particleStyle = ParticleStyle.LEAVES,
        boardModifier = StageModifier.MERMAID_SHIELD,
        signatureRelicId = "warsaw_amber",
        twistTitle = "Mermaid Shield",
        twistDescription = "+1 extra free Undo & ×1.25 multi-line clears"
    )

    val ISTANBUL = DestinationSpec(
        id = "istanbul",
        displayName = "ISTANBUL",
        country = "Türkiye",
        continent = Continent.EUROPE,
        difficulty = DifficultyTier.EASY,
        routeOrder = 5,
        mapPosition = MapPoint(0.127f, 0.446f),
        targetScore = 16000,
        landmarkStyle = LandmarkId.ISTANBUL,
        particleStyle = ParticleStyle.EMBERS,
        boardModifier = StageModifier.CROSS_BRIDGE,
        signatureRelicId = "bosphorus_compass",
        twistTitle = "Two-Continents Cross",
        twistDescription = "Clearing row + column together scores ×2"
    )

    val BAKU = DestinationSpec(
        id = "baku",
        displayName = "BAKU",
        country = "Azerbaijan",
        continent = Continent.ASIA,
        difficulty = DifficultyTier.MEDIUM,
        routeOrder = 6,
        mapPosition = MapPoint(0.193f, 0.448f),
        targetScore = 20000,
        obstacleCount = 2,
        landmarkStyle = LandmarkId.BAKU,
        particleStyle = ParticleStyle.EMBERS,
        boardModifier = StageModifier.EMBER_CELLS,
        signatureRelicId = "flame_tower_beacon",
        twistTitle = "Land of Fire Embers",
        twistDescription = "Ember clears scorch adjacent cells"
    )

    val NEW_DELHI = DestinationSpec(
        id = "new_delhi",
        displayName = "NEW DELHI",
        country = "India",
        continent = Continent.ASIA,
        difficulty = DifficultyTier.MEDIUM,
        routeOrder = 7,
        mapPosition = MapPoint(0.277f, 0.508f),
        targetScore = 24500,
        obstacleCount = 2,
        landmarkStyle = LandmarkId.NEW_DELHI,
        particleStyle = ParticleStyle.LANTERNS,
        boardModifier = StageModifier.DIYA_LAMPS,
        signatureRelicId = "lotus_medallion",
        twistTitle = "Festival Lamps",
        twistDescription = "Light 3 Diya lamps for a +350 burst"
    )

    val BEIJING = DestinationSpec(
        id = "beijing",
        displayName = "BEIJING",
        country = "China",
        continent = Continent.ASIA,
        difficulty = DifficultyTier.MEDIUM,
        routeOrder = 8,
        mapPosition = MapPoint(0.398f, 0.440f),
        targetScore = 29500,
        obstacleCount = 3,
        landmarkStyle = LandmarkId.BEIJING,
        particleStyle = ParticleStyle.LANTERNS,
        boardModifier = StageModifier.DRAGON_LINE,
        signatureRelicId = "jade_dragon_seal",
        twistTitle = "Dragon Line",
        twistDescription = "Every 5th turn gilds a ×2 line"
    )

    val HANOI = DestinationSpec(
        id = "hanoi",
        displayName = "HANOI",
        country = "Vietnam",
        continent = Continent.ASIA,
        difficulty = DifficultyTier.MEDIUM,
        routeOrder = 9,
        mapPosition = MapPoint(0.369f, 0.556f),
        targetScore = 35000,
        obstacleCount = 3,
        landmarkStyle = LandmarkId.HANOI,
        particleStyle = ParticleStyle.MIST,
        boardModifier = StageModifier.LANTERN_CHAIN,
        signatureRelicId = "hoan_kiem_lantern",
        twistTitle = "Lantern Chain",
        twistDescription = "Clear streaks ramp 20% faster"
    )

    val BALI = DestinationSpec(
        id = "bali",
        displayName = "BALI",
        country = "Indonesia",
        continent = Continent.ASIA,
        difficulty = DifficultyTier.MEDIUM,
        routeOrder = 10,
        mapPosition = MapPoint(0.405f, 0.672f),
        targetScore = 41000,
        obstacleCount = 3,
        landmarkStyle = LandmarkId.BALI,
        particleStyle = ParticleStyle.PETALS,
        boardModifier = StageModifier.TIDAL_WAVE,
        signatureRelicId = "tidal_totem",
        twistTitle = "Tidal Wave",
        twistDescription = "3+ line clears wash away 3 crowded cells"
    )

    val EGYPT = DestinationSpec(
        id = "egypt",
        displayName = "CAIRO",
        country = "Egypt",
        continent = Continent.AFRICA,
        difficulty = DifficultyTier.MEDIUM,
        routeOrder = 11,
        mapPosition = MapPoint(0.141f, 0.502f),
        targetScore = 48000,
        obstacleCount = 4,
        landmarkStyle = LandmarkId.EGYPT,
        particleStyle = ParticleStyle.SAND,
        boardModifier = StageModifier.PHARAOH_STONES,
        signatureRelicId = "scarab_seal",
        twistTitle = "Pharaoh Stones",
        twistDescription = "Clear carved stones for +150 each"
    )

    val TOKYO = DestinationSpec(
        id = "tokyo",
        displayName = "TOKYO",
        country = "Japan",
        continent = Continent.ASIA,
        difficulty = DifficultyTier.MEDIUM,
        routeOrder = 12,
        mapPosition = MapPoint(0.468f, 0.464f),
        targetScore = 56000,
        obstacleCount = 4,
        landmarkStyle = LandmarkId.TOKYO,
        particleStyle = ParticleStyle.PETALS,
        boardModifier = StageModifier.NEON_OVERDRIVE,
        signatureRelicId = "sakura_katana",
        twistTitle = "Neon Overdrive",
        twistDescription = "3+ clear streak triggers ×2 Overdrive"
    )

    val LOS_ANGELES = DestinationSpec(
        id = "los_angeles",
        displayName = "LOS ANGELES",
        country = "United States",
        continent = Continent.AMERICA,
        difficulty = DifficultyTier.HARD,
        routeOrder = 13,
        mapPosition = MapPoint(0.779f, 0.468f),
        targetScore = 66000,
        obstacleCount = 5,
        landmarkStyle = LandmarkId.LOS_ANGELES,
        particleStyle = ParticleStyle.SPARKLES,
        boardModifier = StageModifier.SPOTLIGHT_PRESSURE,
        signatureRelicId = "golden_reel",
        twistTitle = "Spotlight Pressure",
        twistDescription = "Obstacle blocks & ×2.5 spotlight tiles"
    )

    val NEW_YORK = DestinationSpec(
        id = "new_york",
        displayName = "NEW YORK",
        country = "United States",
        continent = Continent.AMERICA,
        difficulty = DifficultyTier.HARD,
        routeOrder = 14,
        mapPosition = MapPoint(0.916f, 0.442f),
        targetScore = 78000,
        obstacleCount = 6,
        landmarkStyle = LandmarkId.NEW_YORK,
        particleStyle = ParticleStyle.FIREWORKS,
        boardModifier = StageModifier.FINALE_RUSH,
        signatureRelicId = "liberty_crown",
        twistTitle = "Grand Finale Rush",
        twistDescription = "Rotating golden line & high combo ceiling"
    )

    val ALL: List<DestinationSpec> = listOf(
        LONDON,
        PARIS,
        BERLIN,
        WARSAW,
        ISTANBUL,
        BAKU,
        NEW_DELHI,
        BEIJING,
        HANOI,
        BALI,
        EGYPT,
        TOKYO,
        LOS_ANGELES,
        NEW_YORK
    )

    val EUROPE_EASY: List<DestinationSpec> = listOf(LONDON, PARIS, BERLIN, WARSAW, ISTANBUL)

    val PLAYABLE_IDS: Set<String> = ALL.mapTo(mutableSetOf()) { it.id }

    val PLAYABLE_M2_IDS: Set<String> = PLAYABLE_IDS

    fun byId(id: String): DestinationSpec = ALL.firstOrNull { it.id == id } ?: LONDON

    fun nextAfter(id: String): DestinationSpec? {
        val idx = ALL.indexOfFirst { it.id == id }
        return if (idx in 0 until ALL.lastIndex) ALL[idx + 1] else null
    }
}
