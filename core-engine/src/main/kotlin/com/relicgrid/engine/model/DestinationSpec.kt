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
    val signatureRelicId: String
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
        mapPosition = MapPoint(0.11f, 0.27f),
        targetScore = 5000,
        landmarkStyle = LandmarkId.LONDON,
        particleStyle = ParticleStyle.MIST,
        boardModifier = StageModifier.NONE,
        signatureRelicId = "big_ben_chime"
    )
}
