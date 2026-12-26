package com.relicgrid.engine

import com.relicgrid.engine.engine.GameEngine
import com.relicgrid.engine.engine.RelicPipeline
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.DestinationSpec
import com.relicgrid.engine.model.DifficultyTier
import com.relicgrid.engine.model.GameStatus
import com.relicgrid.engine.model.RelicCatalog
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

/**
 * Pure-JVM Monte Carlo balance simulator validating progression curves across all 14 cities
 * (Europe Easy -> Asia/Africa Medium -> America Hard) plus Fair Tray & overflow invariants.
 */
class BalanceSimulatorTest {

    private val engine = GameEngine()

    private fun loadoutFor(city: DestinationSpec): List<String> = when (city.id) {
        DestinationCatalog.LONDON.id -> listOf(RelicCatalog.BIG_BEN_CHIME.id)
        DestinationCatalog.PARIS.id -> listOf(RelicCatalog.BIG_BEN_CHIME.id, RelicCatalog.EIFFEL_SPIRE.id)
        DestinationCatalog.BERLIN.id -> listOf(RelicCatalog.BIG_BEN_CHIME.id, RelicCatalog.EIFFEL_SPIRE.id, RelicCatalog.BRANDENBURG_KEYSTONE.id)
        DestinationCatalog.WARSAW.id -> listOf(RelicCatalog.BIG_BEN_CHIME.id, RelicCatalog.EIFFEL_SPIRE.id, RelicCatalog.WARSAW_AMBER.id)
        DestinationCatalog.ISTANBUL.id -> listOf(RelicCatalog.EIFFEL_SPIRE.id, RelicCatalog.WARSAW_AMBER.id, RelicCatalog.BOSPHORUS_COMPASS.id)
        DestinationCatalog.BAKU.id -> listOf(RelicCatalog.EIFFEL_SPIRE.id, RelicCatalog.WARSAW_AMBER.id, RelicCatalog.FLAME_TOWER_BEACON.id)
        DestinationCatalog.NEW_DELHI.id -> listOf(RelicCatalog.EIFFEL_SPIRE.id, RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.LOTUS_MEDALLION.id)
        DestinationCatalog.BEIJING.id -> listOf(RelicCatalog.EIFFEL_SPIRE.id, RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.JADE_DRAGON_SEAL.id)
        DestinationCatalog.HANOI.id -> listOf(RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.JADE_DRAGON_SEAL.id, RelicCatalog.HOAN_KIEM_LANTERN.id)
        DestinationCatalog.BALI.id -> listOf(RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.TIDAL_TOTEM.id, RelicCatalog.HOAN_KIEM_LANTERN.id)
        DestinationCatalog.EGYPT.id -> listOf(RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.SCARAB_SEAL.id, RelicCatalog.TIDAL_TOTEM.id)
        DestinationCatalog.NIGERIA.id -> listOf(RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.BENIN_BRONZE_MASK.id, RelicCatalog.HOAN_KIEM_LANTERN.id, RelicCatalog.TIDAL_TOTEM.id)
        DestinationCatalog.DR_CONGO.id -> listOf(RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.CONGO_EMERALD_TOTEM.id, RelicCatalog.BENIN_BRONZE_MASK.id, RelicCatalog.TIDAL_TOTEM.id)
        DestinationCatalog.SOUTH_AFRICA.id -> listOf(RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.KIMBERLEY_DIAMOND.id, RelicCatalog.BENIN_BRONZE_MASK.id, RelicCatalog.TIDAL_TOTEM.id)
        DestinationCatalog.MADAGASCAR.id -> listOf(RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.BAOBAB_HEARTWOOD.id, RelicCatalog.EIFFEL_SPIRE.id, RelicCatalog.TIDAL_TOTEM.id)
        DestinationCatalog.ANTARCTICA.id -> listOf(RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.AURORA_PENGUIN_CHARM.id, RelicCatalog.BENIN_BRONZE_MASK.id, RelicCatalog.TIDAL_TOTEM.id)
        DestinationCatalog.SYDNEY.id -> listOf(RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.HARBOR_SAIL_OPAL.id, RelicCatalog.AURORA_PENGUIN_CHARM.id, RelicCatalog.TIDAL_TOTEM.id)
        DestinationCatalog.TOKYO.id -> listOf(RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.HOAN_KIEM_LANTERN.id, RelicCatalog.SAKURA_KATANA.id, RelicCatalog.AURORA_PENGUIN_CHARM.id)
        DestinationCatalog.LOS_ANGELES.id -> listOf(RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.JADE_DRAGON_SEAL.id, RelicCatalog.GOLDEN_REEL.id, RelicCatalog.AURORA_PENGUIN_CHARM.id)
        else -> listOf(RelicCatalog.FLAME_TOWER_BEACON.id, RelicCatalog.LIBERTY_CROWN.id, RelicCatalog.GOLDEN_REEL.id, RelicCatalog.AURORA_PENGUIN_CHARM.id)
    }

    @Test
    fun `monte carlo 20-city expedition balance curves and invariants hold`() {
        val runsPerCity = 20
        val sb = StringBuilder()
        sb.appendLine("\n=== ATLAS GRID 20-CITY BALANCE SIMULATION ($runsPerCity runs/city) ===")
        sb.appendLine("%-13s | %-6s | %7s | %6s | %7s | %9s".format("CITY", "TIER", "TARGET", "CLEAR%", "MED_TRN", "MAX_MOVE"))
        sb.appendLine("-".repeat(62))

        for (city in DestinationCatalog.ALL) {
            var clears = 0
            val turnCounts = mutableListOf<Int>()
            var maxMoveScore = 0
            val relics = loadoutFor(city)

            for (seedOffset in 1..runsPerCity) {
                var state = engine.newGame(
                    destination = city,
                    seed = city.routeOrder * 1000L + seedOffset,
                    initialRelics = relics
                )
                var guard = 0
                while (state.status != GameStatus.CITY_CLEARED && guard < 400) {
                    guard++
                    if (state.status == GameStatus.OUT_OF_MOVES) {
                        if (state.canRevive) {
                            state = engine.reviveCenterBlast(state)
                            continue
                        } else {
                            break
                        }
                    }

                    val best = pickBestMove(state.board, state.tray)
                    if (best == null) {
                        if (state.canSwap) {
                            state = engine.swapTray(state)
                            continue
                        }
                        break
                    }
                    var rotatedState = state
                    repeat(best.rotations) {
                        rotatedState = engine.rotateTrayPiece(rotatedState, best.trayIndex)
                    }
                    val result = engine.placePiece(rotatedState, best.trayIndex, best.row, best.col)
                    assertTrue(result.accepted, "Heuristic selected illegal move in ${city.displayName}")
                    val pts = result.event?.pointsAwarded ?: 0
                    assertTrue(pts in 0..RelicPipeline.MAX_POINTS_PER_MOVE, "Out-of-range score $pts in ${city.displayName}")
                    if (pts > maxMoveScore) maxMoveScore = pts
                    state = result.state
                }

                if (state.status == GameStatus.CITY_CLEARED) {
                    clears++
                    turnCounts.add(state.movesCount)
                }
            }

            turnCounts.sort()
            val medianTurns = if (turnCounts.isNotEmpty()) turnCounts[turnCounts.size / 2] else -1
            val clearPct = clears * 100.0 / runsPerCity
            sb.appendLine(
                "%-13s | %-6s | %7d | %5.0f%% | %7d | %9d".format(
                    city.displayName,
                    city.difficulty.label,
                    city.targetScore,
                    clearPct,
                    medianTurns,
                    maxMoveScore
                )
            )
            val minExpectedClears = when (city.difficulty) {
                DifficultyTier.EASY -> (runsPerCity * 0.6).toInt()
                DifficultyTier.MEDIUM -> (runsPerCity * 0.4).toInt()
                DifficultyTier.HARD -> (runsPerCity * 0.2).toInt()
            }
            assertTrue(
                clears >= minExpectedClears,
                "${city.displayName} clear rate too low: $clears/$runsPerCity (expected >= $minExpectedClears)"
            )
        }
        println(sb.toString())
    }

    private data class CandidateMove(val trayIndex: Int, val rotations: Int, val row: Int, val col: Int, val heuristic: Int)

    private fun pickBestMove(board: BoardState, tray: List<com.relicgrid.engine.model.TrayPiece>): CandidateMove? {
        var best: CandidateMove? = null
        for ((idx, piece) in tray.withIndex()) {
            if (piece.isPlaced) continue
            var currentPiece = piece
            val maxTaps = piece.fullTapCycleLength()
            for (rot in 0 until maxTaps) {
                val shape = currentPiece.shape
                for (r in 0 until BoardState.BOARD_SIZE) {
                    for (c in 0 until BoardState.BOARD_SIZE) {
                        if (!board.canPlace(shape, r, c)) continue
                        val preview = board.previewClears(shape, r, c)
                        val score = preview.linesCleared * 250 +
                            shape.tileCount * 12 +
                            (if (preview.clearingRows.isNotEmpty() && preview.clearingCols.isNotEmpty()) 160 else 0) +
                            (if (preview.clearingRows.any { it == 0 || it == 7 }) 45 else 0) -
                            (if (board.occupancyRatio() > 0.65f && preview.linesCleared == 0) shape.tileCount * 18 else 0)
                        if (best == null || score > best.heuristic) {
                            best = CandidateMove(idx, rot, r, c, score)
                        }
                    }
                }
                currentPiece = currentPiece.nextTapTransform()
            }
        }
        return best
    }
}
