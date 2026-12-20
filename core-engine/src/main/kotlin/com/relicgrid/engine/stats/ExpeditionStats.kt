package com.relicgrid.engine.stats

import com.relicgrid.engine.model.Continent
import com.relicgrid.engine.model.DestinationCatalog

/**
 * Cumulative player career telemetry persisted locally in DataStore.
 * Strictly pure Kotlin JVM — zero Android dependencies.
 */
data class ExpeditionStats(
    val totalGamesPlayed: Int = 0,
    val totalCitiesCleared: Int = 0,
    val totalLinesCleared: Int = 0,
    val totalBlocksPlaced: Int = 0,
    val bestSingleMoveScore: Int = 0,
    val bestStreakEver: Int = 0,
    val totalDailyChallengesCleared: Int = 0,
    val bestDailyStreak: Int = 0,
    val totalRelicTriggers: Int = 0,
    val highestCityScore: Int = 0
) {
    fun recordPlacement(
        placedTiles: Int,
        linesCleared: Int,
        pointsAwarded: Int,
        streakAfter: Int,
        relicTriggersCount: Int,
        newCityScore: Int,
        cityCleared: Boolean,
        isDailyMode: Boolean,
        dailyStreakAfter: Int
    ): ExpeditionStats = copy(
        totalCitiesCleared = totalCitiesCleared + if (cityCleared && !isDailyMode) 1 else 0,
        totalLinesCleared = totalLinesCleared + linesCleared.coerceAtLeast(0),
        totalBlocksPlaced = totalBlocksPlaced + placedTiles.coerceAtLeast(0),
        bestSingleMoveScore = maxOf(bestSingleMoveScore, pointsAwarded),
        bestStreakEver = maxOf(bestStreakEver, streakAfter),
        totalDailyChallengesCleared = totalDailyChallengesCleared + if (cityCleared && isDailyMode) 1 else 0,
        bestDailyStreak = maxOf(bestDailyStreak, dailyStreakAfter),
        totalRelicTriggers = totalRelicTriggers + relicTriggersCount.coerceAtLeast(0),
        highestCityScore = maxOf(highestCityScore, newCityScore)
    )

    fun recordGameStarted(): ExpeditionStats = copy(
        totalGamesPlayed = totalGamesPlayed + 1
    )
}

enum class AchievementCategory {
    EXPLORATION,
    MASTERY,
    RELICS,
    DAILY
}

data class AchievementSpec(
    val id: String,
    val defaultTitle: String,
    val defaultDescription: String,
    val category: AchievementCategory,
    val target: Int
)

data class AchievementProgress(
    val spec: AchievementSpec,
    val current: Int
) {
    val target: Int get() = spec.target
    val clampedCurrent: Int get() = current.coerceIn(0, spec.target)
    val unlocked: Boolean get() = current >= spec.target
    val progressFraction: Float get() = if (spec.target <= 0) 1f else (clampedCurrent.toFloat() / spec.target)
}

/**
 * 10 curated Expedition milestones spanning world exploration, line mastery, combos,
 * Relic synergies, and Daily Seed streaks.
 */
object AchievementCatalog {
    const val FIRST_STAMP = "first_stamp"
    const val EUROPE_VOYAGER = "europe_voyager"
    const val AFRICA_EXPLORER = "africa_explorer"
    const val ASIA_ODYSSEY = "asia_odyssey"
    const val WORLD_MASTER = "world_master"
    const val LINE_ARCHITECT = "line_architect"
    const val COMBO_VIRTUOSO = "combo_virtuoso"
    const val RELIC_ARTISAN = "relic_artisan"
    const val DAILY_NAVIGATOR = "daily_navigator"
    const val STREAK_KEEPER = "streak_keeper"

    private val europeCityIds: Set<String> by lazy {
        DestinationCatalog.ALL.filter { it.continent == Continent.EUROPE }.mapTo(mutableSetOf()) { it.id }
    }
    private val africaCityIds: Set<String> by lazy {
        DestinationCatalog.ALL.filter { it.continent == Continent.AFRICA }.mapTo(mutableSetOf()) { it.id }
    }
    private val asiaCityIds: Set<String> by lazy {
        DestinationCatalog.ALL.filter { it.continent == Continent.ASIA }.mapTo(mutableSetOf()) { it.id }
    }

    val ALL: List<AchievementSpec> by lazy {
        listOf(
            AchievementSpec(
                id = FIRST_STAMP,
                defaultTitle = "First Stamp",
                defaultDescription = "Clear your first world destination",
                category = AchievementCategory.EXPLORATION,
                target = 1
            ),
            AchievementSpec(
                id = EUROPE_VOYAGER,
                defaultTitle = "European Voyager",
                defaultDescription = "Stamp every European destination",
                category = AchievementCategory.EXPLORATION,
                target = europeCityIds.size
            ),
            AchievementSpec(
                id = AFRICA_EXPLORER,
                defaultTitle = "African Explorer",
                defaultDescription = "Stamp every African destination",
                category = AchievementCategory.EXPLORATION,
                target = africaCityIds.size
            ),
            AchievementSpec(
                id = ASIA_ODYSSEY,
                defaultTitle = "Asian Odyssey",
                defaultDescription = "Stamp every Asian destination",
                category = AchievementCategory.EXPLORATION,
                target = asiaCityIds.size
            ),
            AchievementSpec(
                id = WORLD_MASTER,
                defaultTitle = "World Master",
                defaultDescription = "Collect all 20 World Passport stamps",
                category = AchievementCategory.EXPLORATION,
                target = DestinationCatalog.ALL.size
            ),
            AchievementSpec(
                id = LINE_ARCHITECT,
                defaultTitle = "Line Architect",
                defaultDescription = "Clear 100 rows or columns in total",
                category = AchievementCategory.MASTERY,
                target = 100
            ),
            AchievementSpec(
                id = COMBO_VIRTUOSO,
                defaultTitle = "Combo Virtuoso",
                defaultDescription = "Reach a ×5 consecutive clear streak",
                category = AchievementCategory.MASTERY,
                target = 5
            ),
            AchievementSpec(
                id = RELIC_ARTISAN,
                defaultTitle = "Relic Artisan",
                defaultDescription = "Activate Relics 50 times across runs",
                category = AchievementCategory.RELICS,
                target = 50
            ),
            AchievementSpec(
                id = DAILY_NAVIGATOR,
                defaultTitle = "Daily Navigator",
                defaultDescription = "Complete 3 Daily Seed challenges",
                category = AchievementCategory.DAILY,
                target = 3
            ),
            AchievementSpec(
                id = STREAK_KEEPER,
                defaultTitle = "Streak Keeper",
                defaultDescription = "Build a 7-day Daily Seed streak",
                category = AchievementCategory.DAILY,
                target = 7
            )
        )
    }

    fun evaluateAll(
        stats: ExpeditionStats,
        clearedCityIds: Set<String>,
        currentDailyStreak: Int
    ): List<AchievementProgress> {
        val uniqueCleared = clearedCityIds.size
        val europeCleared = clearedCityIds.count { it in europeCityIds }
        val africaCleared = clearedCityIds.count { it in africaCityIds }
        val asiaCleared = clearedCityIds.count { it in asiaCityIds }
        val peakDailyStreak = maxOf(stats.bestDailyStreak, currentDailyStreak)

        return ALL.map { spec ->
            val progress = when (spec.id) {
                FIRST_STAMP -> maxOf(uniqueCleared, stats.totalCitiesCleared)
                EUROPE_VOYAGER -> europeCleared
                AFRICA_EXPLORER -> africaCleared
                ASIA_ODYSSEY -> asiaCleared
                WORLD_MASTER -> uniqueCleared
                LINE_ARCHITECT -> stats.totalLinesCleared
                COMBO_VIRTUOSO -> stats.bestStreakEver
                RELIC_ARTISAN -> stats.totalRelicTriggers
                DAILY_NAVIGATOR -> stats.totalDailyChallengesCleared
                STREAK_KEEPER -> peakDailyStreak
                else -> 0
            }
            AchievementProgress(spec = spec, current = progress)
        }
    }
}
