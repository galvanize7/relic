package com.relicgrid.game.ui.components

import androidx.compose.ui.graphics.Path

/**
 * Thread-local pool of reusable Compose [Path] buffers for hot 60fps Canvas draw loops.
 * Uses [Path.rewind] rather than [Path.reset] to retain native Skia vertex buffers across frames
 * and eliminate per-cell / per-particle Path allocations.
 */
internal object DrawScratchPaths {
    private const val SLOT_COUNT = 6

    private val localPool = ThreadLocal.withInitial {
        Array(SLOT_COUNT) { Path() }
    }

    fun acquire(slot: Int = 0): Path {
        val pool = localPool.get() ?: Array(SLOT_COUNT) { Path() }.also { localPool.set(it) }
        return pool[slot].apply { rewind() }
    }

    inline fun use(slot: Int = 0, block: Path.() -> Unit): Path =
        acquire(slot).apply(block)
}
