package com.relicgrid.engine.engine

import com.relicgrid.engine.model.BlockColor
import com.relicgrid.engine.model.BoardState
import com.relicgrid.engine.model.DestinationSpec
import com.relicgrid.engine.model.GridPos
import com.relicgrid.engine.model.PlacementOutcome
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.model.RelicTriggerEvent
import com.relicgrid.engine.model.SpecialTileType
import com.relicgrid.engine.model.StageModifier
import com.relicgrid.engine.seed.SeededRandom
import kotlin.math.roundToInt

data class PipelineResult(
    val boardAfter: BoardState,
    val specialTilesAfter: Map<GridPos, SpecialTileType>,
    val pointsAwarded: Int,
    val relicTriggers: List<RelicTriggerEvent>,
    val twistCallout: String?,
    val extraBlastedCells: Set<GridPos>,
    val mergedClearedColors: Map<GridPos, BlockColor>
)

/**
 * Deterministic 5-stage Relic & Destination Twist scoring pipeline:
 * 1. OnPiecePlaced  -> base points + flat per-tile bonuses + turn-counter triggers
 * 2. OnLinesCleared -> location twists + line-clear Relic bonuses & multipliers
 * 3. OnScoreCompute -> additive bonuses BEFORE multiplicative multipliers, then streak
 * 4. OnPostClearEffects -> single-pass secondary board blasts + special-tile respawn
 * 5. OnDestinationCheck -> handled by GameEngine right after this result
 */
class RelicPipeline {

    fun spawnInitialSpecialTiles(
        destination: DestinationSpec,
        board: BoardState,
        rng: SeededRandom
    ): Map<GridPos, SpecialTileType> {
        if (destination.boardModifier != StageModifier.STARLIGHT_CELLS) return emptyMap()
        return refillStarlightTiles(existing = emptyMap(), board = board, rng = rng)
    }

    fun evaluateMove(
        destination: DestinationSpec,
        equippedRelicIds: List<String>,
        tilesPlaced: Int,
        nextMovesCount: Int,
        outcome: PlacementOutcome,
        specialTiles: Map<GridPos, SpecialTileType>,
        streakAfter: Int,
        rng: SeededRandom
    ): PipelineResult {
        val linesCleared = outcome.linesCleared
        val isCrossClear = outcome.clearingRows.isNotEmpty() && outcome.clearingCols.isNotEmpty()
        val outerRowsClearedCount = outcome.clearingRows.count { it == 0 || it == BoardState.BOARD_SIZE - 1 }
        val hasOuterRowClear = outerRowsClearedCount > 0
        val hasOuterEdgeClear = hasOuterRowClear || outcome.clearingCols.any {
            it == 0 || it == BoardState.BOARD_SIZE - 1
        }

        // Stage 1: OnPiecePlaced
        val basePoints = tilesPlaced * GameEngine.POINTS_PER_TILE
        var placementAdditive = 0
        var lineAdditive = 0
        var totalLineMultiplier = 1.0f
        val triggers = mutableListOf<RelicTriggerEvent>()
        val pendingBlasts = mutableListOf<Pair<Int, Int>>() // (triggerIndex, blastCount)

        for (relicId in equippedRelicIds) {
            when (relicId) {
                RelicCatalog.TIDAL_TOTEM.id -> {
                    val bonus = tilesPlaced * 15
                    placementAdditive += bonus
                    triggers.add(
                        RelicTriggerEvent(
                            relicId = relicId,
                            displayName = RelicCatalog.TIDAL_TOTEM.name,
                            callout = "+$bonus TOTEM!",
                            bonusPoints = bonus
                        )
                    )
                }

                RelicCatalog.BIG_BEN_CHIME.id -> {
                    if (nextMovesCount > 0 && nextMovesCount % 4 == 0) {
                        placementAdditive += 80
                        val idx = triggers.size
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.BIG_BEN_CHIME.name,
                                callout = "+80 CHIME!",
                                bonusPoints = 80
                            )
                        )
                        pendingBlasts.add(idx to 1)
                    }
                }
            }
        }

        // Stage 2: OnLinesCleared (destination twists first, then Relic effects in equipped order)
        val rawLinePoints = if (linesCleared > 0) {
            val multiLineBonus = (linesCleared - 1).coerceAtLeast(0) * GameEngine.MULTI_LINE_BONUS
            linesCleared * GameEngine.POINTS_PER_LINE + multiLineBonus
        } else {
            0
        }

        val twistCallouts = mutableListOf<String>()
        var clearedStarlightPositions = emptySet<GridPos>()

        if (linesCleared > 0) {
            when (destination.boardModifier) {
                StageModifier.STARLIGHT_CELLS -> {
                    clearedStarlightPositions = specialTiles
                        .filterValues { it == SpecialTileType.STARLIGHT }
                        .keys
                        .intersect(outcome.clearedCells)
                    if (clearedStarlightPositions.isNotEmpty()) {
                        totalLineMultiplier *= 1.5f
                        twistCallouts.add("×1.5 STARLIGHT!")
                    }
                }

                StageModifier.ARCHWAY_BONUS -> {
                    if (outerRowsClearedCount > 0) {
                        val archBonus = outerRowsClearedCount * 120
                        lineAdditive += archBonus
                        twistCallouts.add("+$archBonus ARCHWAY!")
                    }
                }

                StageModifier.MERMAID_SHIELD -> {
                    if (linesCleared >= 2) {
                        totalLineMultiplier *= 1.25f
                        twistCallouts.add("×1.25 MERMAID!")
                    }
                }

                StageModifier.CROSS_BRIDGE -> {
                    if (isCrossClear) {
                        totalLineMultiplier *= 2.0f
                        twistCallouts.add("×2 BRIDGE!")
                    }
                }

                else -> Unit
            }

            // Collect line-clear Relic bonuses & multipliers in equipped slot order
            for (relicId in equippedRelicIds) {
                when (relicId) {
                    RelicCatalog.BRANDENBURG_KEYSTONE.id -> if (hasOuterRowClear) {
                        lineAdditive += 150
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.BRANDENBURG_KEYSTONE.name,
                                callout = "+150 KEYSTONE!",
                                bonusPoints = 150
                            )
                        )
                    }

                    RelicCatalog.WARSAW_AMBER.id -> if (linesCleared >= 2) {
                        val bonus = linesCleared * 100
                        lineAdditive += bonus
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.WARSAW_AMBER.name,
                                callout = "+$bonus AMBER!",
                                bonusPoints = bonus
                            )
                        )
                    }

                    RelicCatalog.TIDAL_TOTEM.id -> if (linesCleared >= 3) {
                        lineAdditive += 300
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.TIDAL_TOTEM.name,
                                callout = "+300 TIDAL!",
                                bonusPoints = 300
                            )
                        )
                    }

                    RelicCatalog.EIFFEL_SPIRE.id -> if (outcome.clearingCols.isNotEmpty()) {
                        totalLineMultiplier *= 2.0f
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.EIFFEL_SPIRE.name,
                                callout = "×2 SPIRE!",
                                multiplier = 2.0f
                            )
                        )
                    }

                    RelicCatalog.BOSPHORUS_COMPASS.id -> if (isCrossClear) {
                        totalLineMultiplier *= 2.5f
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.BOSPHORUS_COMPASS.name,
                                callout = "×2.5 COMPASS!",
                                multiplier = 2.5f
                            )
                        )
                    }

                    RelicCatalog.FLAME_TOWER_BEACON.id -> if (linesCleared >= 2) {
                        totalLineMultiplier *= 2.0f
                        val idx = triggers.size
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.FLAME_TOWER_BEACON.name,
                                callout = "×2 BEACON!",
                                multiplier = 2.0f
                            )
                        )
                        pendingBlasts.add(idx to 2)
                    }

                    RelicCatalog.SCARAB_SEAL.id -> if (hasOuterEdgeClear) {
                        totalLineMultiplier *= 2.5f
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.SCARAB_SEAL.name,
                                callout = "×2.5 SCARAB!",
                                multiplier = 2.5f
                            )
                        )
                    }
                }
            }
        }

        // Stage 3: OnScoreCompute (strictly additive BEFORE multiplicative, then streak multiplier)
        val streakMultiplier = when {
            streakAfter <= 1 -> 1.0f
            streakAfter == 2 -> 1.25f
            streakAfter == 3 -> 1.5f
            else -> 1.75f
        }
        val cappedMultiplier = totalLineMultiplier.coerceAtMost(MAX_RELIC_MULTIPLIER)
        val placementSubtotal = basePoints + placementAdditive
        val lineSubtotal = if (linesCleared > 0) {
            ((rawLinePoints + lineAdditive) * cappedMultiplier * streakMultiplier).roundToInt()
        } else {
            0
        }
        val totalPoints = (placementSubtotal + lineSubtotal).coerceIn(0, MAX_POINTS_PER_MOVE)

        // Stage 4: OnPostClearEffects (single-pass, loop-safe secondary blasts + special tile respawn)
        val nextCells = outcome.boardAfter.cells.toMutableList()
        val extraBlasted = linkedSetOf<GridPos>()
        val mergedColors = outcome.clearedCellColors.toMutableMap()

        if (pendingBlasts.isNotEmpty()) {
            val occupiedPool = mutableListOf<GridPos>()
            for (r in 0 until BoardState.BOARD_SIZE) {
                for (c in 0 until BoardState.BOARD_SIZE) {
                    val pos = GridPos(r, c)
                    if (nextCells[r * BoardState.BOARD_SIZE + c] != null && pos !in outcome.clearedCells) {
                        occupiedPool.add(pos)
                    }
                }
            }

            for ((triggerIndex, blastCount) in pendingBlasts) {
                val clearedByTrigger = linkedSetOf<GridPos>()
                repeat(blastCount) {
                    if (occupiedPool.isNotEmpty()) {
                        val pickIdx = rng.nextInt(occupiedPool.size)
                        val target = occupiedPool.removeAt(pickIdx)
                        val cellIdx = target.row * BoardState.BOARD_SIZE + target.col
                        val color = nextCells[cellIdx]
                        if (color != null) {
                            nextCells[cellIdx] = null
                            clearedByTrigger.add(target)
                            extraBlasted.add(target)
                            mergedColors[target] = color
                        }
                    }
                }
                val prev = triggers[triggerIndex]
                val updatedCallout = if (prev.relicId == RelicCatalog.BIG_BEN_CHIME.id) {
                    if (clearedByTrigger.isNotEmpty()) "BIG BEN · +80 & 1 BLOCK" else "BIG BEN · +80"
                } else {
                    prev.callout
                }
                if (clearedByTrigger.isNotEmpty() || updatedCallout != prev.callout) {
                    triggers[triggerIndex] = prev.copy(
                        callout = updatedCallout,
                        extraClearedCells = clearedByTrigger
                    )
                }
            }
        }

        val finalBoard = if (extraBlasted.isEmpty()) outcome.boardAfter else BoardState(nextCells)

        // Stone obstacles shatter once their cell is cleared (by a line or a Relic blast)
        val stoneTiles = specialTiles.filterValues { it == SpecialTileType.OBSTACLE }
        val survivingStones = stoneTiles.filterKeys { finalBoard.cellAt(it.row, it.col) != null }
        val shatteredStones = stoneTiles.size - survivingStones.size
        val stoneBonus = shatteredStones * STONE_SHATTER_BONUS
        if (shatteredStones > 0) {
            twistCallouts.add("+$stoneBonus STONE!")
        }

        val starlightTiles = if (destination.boardModifier == StageModifier.STARLIGHT_CELLS) {
            val surviving = specialTiles.filterValues { it == SpecialTileType.STARLIGHT } - clearedStarlightPositions
            refillStarlightTiles(existing = surviving, board = finalBoard, rng = rng)
        } else {
            emptyMap()
        }
        val nextSpecialTiles = starlightTiles + survivingStones
        val finalPoints = (totalPoints + stoneBonus).coerceIn(0, MAX_POINTS_PER_MOVE)

        return PipelineResult(
            boardAfter = finalBoard,
            specialTilesAfter = nextSpecialTiles,
            pointsAwarded = finalPoints,
            relicTriggers = triggers,
            twistCallout = twistCallouts.firstOrNull(),
            extraBlastedCells = extraBlasted,
            mergedClearedColors = mergedColors
        )
    }

    private fun refillStarlightTiles(
        existing: Map<GridPos, SpecialTileType>,
        board: BoardState,
        rng: SeededRandom
    ): Map<GridPos, SpecialTileType> {
        val result = existing.toMutableMap()
        if (result.size >= STARLIGHT_TARGET_COUNT) return result

        val interiorEmpty = mutableListOf<GridPos>()
        for (r in 1..6) {
            for (c in 1..6) {
                val pos = GridPos(r, c)
                if (pos !in result && board.cellAt(r, c) == null) {
                    interiorEmpty.add(pos)
                }
            }
        }
        // Fallback to any empty cell if interior is completely filled
        val candidates = if (interiorEmpty.isNotEmpty()) {
            interiorEmpty
        } else {
            val allEmpty = mutableListOf<GridPos>()
            for (r in 0 until BoardState.BOARD_SIZE) {
                for (c in 0 until BoardState.BOARD_SIZE) {
                    val pos = GridPos(r, c)
                    if (pos !in result && board.cellAt(r, c) == null) allEmpty.add(pos)
                }
            }
            allEmpty
        }

        while (result.size < STARLIGHT_TARGET_COUNT && candidates.isNotEmpty()) {
            val idx = rng.nextInt(candidates.size)
            val chosen = candidates.removeAt(idx)
            result[chosen] = SpecialTileType.STARLIGHT
        }
        return result
    }

    companion object {
        const val STARLIGHT_TARGET_COUNT = 2
        const val STONE_SHATTER_BONUS = 60
        const val MAX_RELIC_MULTIPLIER = 25.0f
        const val MAX_POINTS_PER_MOVE = 1_000_000
    }
}
