package com.relicgrid.engine.seed

import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.DestinationSpec
import com.relicgrid.engine.model.RelicCatalog
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

data class DailyChallengeSpec(
    val dateKey: Int,
    val displayDate: String,
    val seed: Long,
    val destination: DestinationSpec,
    val loadoutRelicIds: List<String>,
    val targetScore: Int
)

/**
 * Deterministic daily puzzle generator keyed by calendar date (YYYYMMDD).
 * Every player on the same calendar date gets the exact same city, curated 3-Relic loadout,
 * obstacle layout, and tray sequence without needing a backend server.
 */
object DailySeed {
    private val displayFormatter: DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMM d", Locale.US)

    fun forDate(year: Int, month: Int, day: Int): Long {
        require(month in 1..12) { "Invalid month: $month" }
        require(day in 1..31) { "Invalid day: $day" }
        val compact = year.toLong() * 10_000L + month.toLong() * 100L + day.toLong()
        return compact * 0x9E3779B97F4A7C15UL.toLong()
    }

    fun todayDateKey(today: LocalDate = LocalDate.now()): Int =
        today.year * 10_000 + today.monthValue * 100 + today.dayOfMonth

    fun toLocalDate(dateKey: Int): LocalDate {
        val year = (dateKey / 10_000).coerceIn(2000, 9999)
        val month = ((dateKey / 100) % 100).coerceIn(1, 12)
        val day = (dateKey % 100).coerceIn(1, 31)
        return runCatching { LocalDate.of(year, month, day) }
            .getOrElse { LocalDate.of(2026, 1, 1) }
    }

    fun formatDateKey(dateKey: Int): String =
        toLocalDate(dateKey).format(displayFormatter).uppercase(Locale.US)

    fun previousDateKey(dateKey: Int): Int =
        todayDateKey(toLocalDate(dateKey).minusDays(1))

    /**
     * Computes updated (lastClearedDateKey, dailyStreak) when a player clears [clearedDateKey].
     * Replaying the same day preserves the current streak; consecutive days increment it; gaps reset to 1.
     */
    fun updateDailyStreak(
        lastClearedDateKey: Int,
        currentStreak: Int,
        clearedDateKey: Int
    ): Pair<Int, Int> = when {
        lastClearedDateKey == clearedDateKey -> clearedDateKey to currentStreak.coerceAtLeast(1)
        lastClearedDateKey == previousDateKey(clearedDateKey) -> clearedDateKey to (currentStreak.coerceAtLeast(0) + 1)
        else -> clearedDateKey to 1
    }

    /**
     * Returns the player's effective visible streak on [todayDateKey] (0 if the streak expired before yesterday).
     */
    fun effectiveStreak(
        lastClearedDateKey: Int,
        storedStreak: Int,
        todayDateKey: Int
    ): Int {
        if (storedStreak <= 0 || lastClearedDateKey <= 0) return 0
        return if (lastClearedDateKey == todayDateKey || lastClearedDateKey == previousDateKey(todayDateKey)) {
            storedStreak
        } else {
            0
        }
    }

    fun challengeForDate(dateKey: Int): DailyChallengeSpec {
        val date = toLocalDate(dateKey)
        val mixedSeed = forDate(date.year, date.monthValue, date.dayOfMonth) xor 0x517CC1B727220A95L
        val rng = SeededRandom(mixedSeed)

        val cities = DestinationCatalog.ALL
        val city = cities[rng.nextInt(cities.size)]

        val pickedRelics = mutableListOf<String>()
        if (RelicCatalog.byId(city.signatureRelicId) != null) {
            pickedRelics.add(city.signatureRelicId)
        }
        val synergyPool = RelicCatalog.ALL
            .filter { it.id !in pickedRelics && city.boardModifier in it.synergyModifiers }
            .toMutableList()
        if (synergyPool.isNotEmpty() && pickedRelics.size < DAILY_RELIC_COUNT) {
            pickedRelics.add(synergyPool.removeAt(rng.nextInt(synergyPool.size)).id)
        }
        val remaining = RelicCatalog.ALL.filter { it.id !in pickedRelics }.toMutableList()
        while (pickedRelics.size < DAILY_RELIC_COUNT && remaining.isNotEmpty()) {
            pickedRelics.add(remaining.removeAt(rng.nextInt(remaining.size)).id)
        }

        // Brisk, rewarding 4-6 minute daily target tailored to the city's tier
        val dailyTarget = city.targetScore.coerceIn(MIN_DAILY_TARGET, MAX_DAILY_TARGET)

        return DailyChallengeSpec(
            dateKey = dateKey,
            displayDate = formatDateKey(dateKey),
            seed = rng.snapshot(),
            destination = city.copy(targetScore = dailyTarget),
            loadoutRelicIds = pickedRelics,
            targetScore = dailyTarget
        )
    }

    const val DAILY_RELIC_COUNT = 3
    const val MIN_DAILY_TARGET = 8_000
    const val MAX_DAILY_TARGET = 24_000
}
