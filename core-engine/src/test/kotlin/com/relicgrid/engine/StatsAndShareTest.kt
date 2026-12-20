package com.relicgrid.engine

import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.Continent
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.GridPos
import com.relicgrid.engine.model.SpecialTileType
import com.relicgrid.engine.seed.DailyShareFormatter
import com.relicgrid.engine.seed.DailyShareLabels
import com.relicgrid.engine.stats.AchievementCatalog
import com.relicgrid.engine.stats.ExpeditionStats
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class StatsAndShareTest {

    @Test
    fun `expedition stats accumulate placements, clears, daily streaks, and peak records`() {
        var stats = ExpeditionStats().recordGameStarted()
        assertEquals(1, stats.totalGamesPlayed)

        stats = stats.recordPlacement(
            placedTiles = 4,
            linesCleared = 2,
            pointsAwarded = 850,
            streakAfter = 3,
            relicTriggersCount = 2,
            newCityScore = 5100,
            cityCleared = true,
            isDailyMode = false,
            dailyStreakAfter = 0
        )

        assertEquals(1, stats.totalCitiesCleared)
        assertEquals(2, stats.totalLinesCleared)
        assertEquals(4, stats.totalBlocksPlaced)
        assertEquals(850, stats.bestSingleMoveScore)
        assertEquals(3, stats.bestStreakEver)
        assertEquals(2, stats.totalRelicTriggers)
        assertEquals(5100, stats.highestCityScore)
        assertEquals(0, stats.totalDailyChallengesCleared)

        stats = stats.recordPlacement(
            placedTiles = 3,
            linesCleared = 1,
            pointsAwarded = 420,
            streakAfter = 2,
            relicTriggersCount = 1,
            newCityScore = 8400,
            cityCleared = true,
            isDailyMode = true,
            dailyStreakAfter = 4
        )

        assertEquals(1, stats.totalCitiesCleared)
        assertEquals(1, stats.totalDailyChallengesCleared)
        assertEquals(4, stats.bestDailyStreak)
        assertEquals(850, stats.bestSingleMoveScore)
        assertEquals(8400, stats.highestCityScore)
        assertEquals(3, stats.totalRelicTriggers)
    }

    @Test
    fun `achievement catalog evaluates all 10 milestones and continent completions accurately`() {
        val europeIds = DestinationCatalog.ALL
            .filter { it.continent == Continent.EUROPE }
            .mapTo(mutableSetOf()) { it.id }

        val stats = ExpeditionStats(
            totalGamesPlayed = 12,
            totalCitiesCleared = europeIds.size,
            totalLinesCleared = 105,
            totalBlocksPlaced = 900,
            bestSingleMoveScore = 2400,
            bestStreakEver = 5,
            totalDailyChallengesCleared = 3,
            bestDailyStreak = 7,
            totalRelicTriggers = 55,
            highestCityScore = 18000
        )

        val evaluated = AchievementCatalog.evaluateAll(
            stats = stats,
            clearedCityIds = europeIds,
            currentDailyStreak = 7
        ).associateBy { it.spec.id }

        assertEquals(10, evaluated.size)
        assertTrue(evaluated.getValue(AchievementCatalog.FIRST_STAMP).unlocked)
        assertTrue(evaluated.getValue(AchievementCatalog.EUROPE_VOYAGER).unlocked)
        assertFalse(evaluated.getValue(AchievementCatalog.AFRICA_EXPLORER).unlocked)
        assertFalse(evaluated.getValue(AchievementCatalog.WORLD_MASTER).unlocked)
        assertTrue(evaluated.getValue(AchievementCatalog.LINE_ARCHITECT).unlocked)
        assertTrue(evaluated.getValue(AchievementCatalog.COMBO_VIRTUOSO).unlocked)
        assertTrue(evaluated.getValue(AchievementCatalog.RELIC_ARTISAN).unlocked)
        assertTrue(evaluated.getValue(AchievementCatalog.DAILY_NAVIGATOR).unlocked)
        assertTrue(evaluated.getValue(AchievementCatalog.STREAK_KEEPER).unlocked)
    }

    @Test
    fun `daily share formatter renders exact 8x8 jewel mosaic and localized summary`() {
        val cells = MutableList<BlockColor?>(BoardState.BOARD_SIZE * BoardState.BOARD_SIZE) { null }
        cells[0] = BlockColor.CRIMSON
        cells[1] = BlockColor.SAPPHIRE
        cells[2] = BlockColor.GOLD
        cells[3] = BlockColor.EMERALD
        val specials = mapOf(GridPos(0, 4) to SpecialTileType.OBSTACLE)

        val mosaic = DailyShareFormatter.formatBoardMosaic(BoardState(cells), specials)
        val lines = mosaic.lines()
        assertEquals(BoardState.BOARD_SIZE, lines.size)
        assertTrue(lines[0].startsWith("🟥🟦🟨🟩🪨⬛⬛⬛"))

        val share = DailyShareFormatter.formatShareText(
            displayDate = "DEC 20",
            cityName = "PARIS",
            score = 14820,
            movesCount = 34,
            bestStreak = 4,
            dailyStreak = 5,
            board = BoardState(cells),
            specialTiles = specials,
            labels = DailyShareLabels()
        )
        assertTrue(share.contains("Atlas Grid"))
        assertTrue(share.contains("DEC 20"))
        assertTrue(share.contains("PARIS"))
        assertTrue(share.contains("14,820 PTS"))
        assertTrue(share.contains("5d streak"))
        assertTrue(share.contains("34 moves"))
        assertTrue(share.contains("×4"))
        assertTrue(share.contains("🟥🟦🟨🟩🪨"))
    }
}
