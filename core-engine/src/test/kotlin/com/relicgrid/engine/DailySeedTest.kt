package com.relicgrid.engine

import com.relicgrid.engine.engine.GameEngine
import com.relicgrid.engine.seed.DailySeed
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DailySeedTest {

    @Test
    fun `daily challenge is 100 percent deterministic for a given date key`() {
        val a = DailySeed.challengeForDate(20261220)
        val b = DailySeed.challengeForDate(20261220)

        assertEquals(a, b)
        assertEquals("DEC 20", a.displayDate)
        assertEquals(DailySeed.DAILY_RELIC_COUNT, a.loadoutRelicIds.size)
        assertEquals(DailySeed.DAILY_RELIC_COUNT, a.loadoutRelicIds.distinct().size)
        assertTrue(a.targetScore in DailySeed.MIN_DAILY_TARGET..DailySeed.MAX_DAILY_TARGET)

        val engine = GameEngine()
        val gameA = engine.newGame(a.destination, seed = a.seed, initialRelics = a.loadoutRelicIds)
        val gameB = engine.newGame(b.destination, seed = b.seed, initialRelics = b.loadoutRelicIds)
        assertEquals(gameA, gameB)
    }

    @Test
    fun `different dates produce distinct seeds and varied destinations`() {
        val challenges = (1..14).map { day -> DailySeed.challengeForDate(20261200 + day) }
        assertEquals(14, challenges.map { it.seed }.distinct().size)
        assertTrue(challenges.map { it.destination.id }.distinct().size >= 5)
        assertNotEquals(challenges[0].seed, challenges[1].seed)
    }

    @Test
    fun `daily streak increments across month and year boundaries, is idempotent same day, and resets on gaps`() {
        // First clear ever
        assertEquals(20261231 to 1, DailySeed.updateDailyStreak(0, 0, 20261231))
        // Replay same day does not double-increment
        assertEquals(20261231 to 1, DailySeed.updateDailyStreak(20261231, 1, 20261231))
        // Consecutive day across New Year's boundary (Dec 31 -> Jan 1)
        assertEquals(20270101 to 2, DailySeed.updateDailyStreak(20261231, 1, 20270101))
        // Leap year boundary (Feb 29 -> Mar 1)
        assertEquals(20280301 to 5, DailySeed.updateDailyStreak(20280229, 4, 20280301))
        // Missed a day resets to 1
        assertEquals(20270103 to 1, DailySeed.updateDailyStreak(20270101, 2, 20270103))

        // Effective visible streak stays alive today and yesterday, expires after a 2-day gap
        assertEquals(4, DailySeed.effectiveStreak(20261220, 4, todayDateKey = 20261220))
        assertEquals(4, DailySeed.effectiveStreak(20261219, 4, todayDateKey = 20261220))
        assertEquals(0, DailySeed.effectiveStreak(20261218, 4, todayDateKey = 20261220))
    }
}
