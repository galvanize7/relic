package com.relicgrid.engine.seed

/**
 * Deterministic XorShift64* PRNG for reproducible runs, Undo snapshots, and Daily Seed.
 * Pure Kotlin with zero platform dependencies.
 */
class SeededRandom(seed: Long) {
    private var state: Long = mix64(if (seed == 0L) DEFAULT_SEED else seed)

    fun nextLong(): Long {
        var x = state
        x = x xor (x ushr 12)
        x = x xor (x shl 25)
        x = x xor (x ushr 27)
        state = x
        return x * 0x2545F4914F6CDD1DL
    }

    fun nextInt(bound: Int): Int {
        require(bound > 0) { "bound must be positive: $bound" }
        val raw = nextLong() and Long.MAX_VALUE
        return (raw % bound.toLong()).toInt()
    }

    fun nextFloat(): Float {
        val raw = (nextLong() ushr 40).toInt()
        return raw / (1 shl 24).toFloat()
    }

    fun snapshot(): Long = state

    companion object {
        private const val DEFAULT_SEED = 0x5EED_CAFE_BABE_1234L

        fun fromRawState(rawState: Long): SeededRandom =
            SeededRandom(DEFAULT_SEED).also { it.state = if (rawState == 0L) DEFAULT_SEED else rawState }

        private fun mix64(z0: Long): Long {
            var z = z0
            z = (z xor (z ushr 30)) * -4658895280553007687L
            z = (z xor (z ushr 27)) * -7723592293110705685L
            return z xor (z ushr 31)
        }
    }
}

object DailySeed {
    fun forDate(year: Int, month: Int, day: Int): Long {
        require(month in 1..12) { "Invalid month: $month" }
        require(day in 1..31) { "Invalid day: $day" }
        val compact = year.toLong() * 10_000L + month.toLong() * 100L + day.toLong()
        return compact * 0x9E3779B97F4A7C15UL.toLong()
    }
}
