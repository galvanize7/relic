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
 * 1. OnPiecePlaced      -> base points + flat per-tile bonuses + turn-counter triggers
 * 2. OnLinesCleared     -> location twists + line-clear Relic bonuses & multipliers
 * 3. OnScoreCompute     -> additive bonuses BEFORE multiplicative multipliers, then streak
 * 4. OnPostClearEffects -> single-pass secondary board blasts + special-tile respawn
 * 5. OnDestinationCheck -> handled by GameEngine right after this result
 */
class RelicPipeline {

    fun spawnInitialSpecialTiles(
        destination: DestinationSpec,
        board: BoardState,
        rng: SeededRandom
    ): Map<GridPos, SpecialTileType> = when (destination.boardModifier) {
        StageModifier.STARLIGHT_CELLS -> refillSpecialTiles(emptyMap(), board, rng, SpecialTileType.STARLIGHT, STARLIGHT_TARGET_COUNT)
        StageModifier.EMBER_CELLS -> refillSpecialTiles(emptyMap(), board, rng, SpecialTileType.EMBER, EMBER_TARGET_COUNT)
        StageModifier.DIYA_LAMPS -> refillSpecialTiles(emptyMap(), board, rng, SpecialTileType.DIYA_LAMP, DIYA_TARGET_COUNT)
        StageModifier.SPOTLIGHT_PRESSURE -> refillSpecialTiles(emptyMap(), board, rng, SpecialTileType.SPOTLIGHT, SPOTLIGHT_TARGET_COUNT)
        else -> emptyMap()
    }

    fun evaluateMove(
        destination: DestinationSpec,
        equippedRelicIds: List<String>,
        tilesPlaced: Int,
        nextMovesCount: Int,
        outcome: PlacementOutcome,
        specialTiles: Map<GridPos, SpecialTileType>,
        streakAfter: Int,
        rng: SeededRandom,
        clearTurnsBefore: Int = 0,
        goldenRow: Int? = null
    ): PipelineResult {
        val linesCleared = outcome.linesCleared
        val nextClearTurns = if (linesCleared > 0) clearTurnsBefore + 1 else clearTurnsBefore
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
        var extraStreakBonus = 0.0f
        val triggers = mutableListOf<RelicTriggerEvent>()
        val pendingBlasts = mutableListOf<Pair<Int, Int>>() // (triggerIndex, blastCount)
        var jadeDragonTriggerIdx = -1
        var triggerKatanaSlice = false
        var triggerTidalWave = false
        var clearedEmberPositions = emptySet<GridPos>()
        var clearedStarlightPositions = emptySet<GridPos>()
        var clearedDiyaPositions = emptySet<GridPos>()
        var clearedSpotlightPositions = emptySet<GridPos>()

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

                RelicCatalog.JADE_DRAGON_SEAL.id -> {
                    if (tilesPlaced >= 4) {
                        placementAdditive += basePoints
                        jadeDragonTriggerIdx = triggers.size
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.JADE_DRAGON_SEAL.name,
                                callout = "+$basePoints DRAGON!",
                                bonusPoints = basePoints
                            )
                        )
                    }
                }

                RelicCatalog.KIMBERLEY_DIAMOND.id -> {
                    if (tilesPlaced >= 5) {
                        val diamondBonus = (basePoints * 1.5f).roundToInt()
                        placementAdditive += diamondBonus
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.KIMBERLEY_DIAMOND.name,
                                callout = "+$diamondBonus DIAMOND!",
                                bonusPoints = diamondBonus
                            )
                        )
                    }
                }

                RelicCatalog.BAOBAB_HEARTWOOD.id -> {
                    if (nextMovesCount > 0 && nextMovesCount % 3 == 0) {
                        placementAdditive += 100
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.BAOBAB_HEARTWOOD.name,
                                callout = "+100 BAOBAB!",
                                bonusPoints = 100
                            )
                        )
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
        var respawnAllDiyas = false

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

                StageModifier.EMBER_CELLS -> {
                    clearedEmberPositions = specialTiles
                        .filterValues { it == SpecialTileType.EMBER }
                        .keys
                        .intersect(outcome.clearedCells)
                    if (clearedEmberPositions.isNotEmpty()) {
                        val emberBonus = clearedEmberPositions.size * EMBER_BONUS
                        lineAdditive += emberBonus
                        twistCallouts.add("+$emberBonus EMBER!")
                    }
                }

                StageModifier.DIYA_LAMPS -> {
                    val allDiyas = specialTiles.filterValues { it == SpecialTileType.DIYA_LAMP }.keys
                    clearedDiyaPositions = allDiyas.intersect(outcome.clearedCells)
                    if (clearedDiyaPositions.isNotEmpty()) {
                        val remaining = allDiyas.size - clearedDiyaPositions.size
                        val litBonus = clearedDiyaPositions.size * DIYA_BONUS
                        lineAdditive += litBonus
                        if (remaining == 0) {
                            lineAdditive += DIWALI_BURST_BONUS
                            respawnAllDiyas = true
                            twistCallouts.add("+$DIWALI_BURST_BONUS DIWALI!")
                        } else {
                            twistCallouts.add("+$litBonus DIYA!")
                        }
                    }
                }

                StageModifier.DRAGON_LINE -> {
                    if (goldenRow != null && goldenRow in outcome.clearingRows) {
                        totalLineMultiplier *= 2.0f
                        twistCallouts.add("×2 DRAGON!")
                    }
                }

                StageModifier.LANTERN_CHAIN -> {
                    if (streakAfter >= 2) {
                        extraStreakBonus += 0.20f * (streakAfter - 1)
                        twistCallouts.add("LANTERN CHAIN!")
                    }
                }

                StageModifier.TIDAL_WAVE -> {
                    if (linesCleared >= 3) {
                        lineAdditive += 120
                        triggerTidalWave = true
                        twistCallouts.add("TIDAL WAVE!")
                    }
                }

                StageModifier.NEON_OVERDRIVE -> {
                    if (streakAfter >= 3) {
                        totalLineMultiplier *= 2.0f
                        twistCallouts.add("×2 OVERDRIVE!")
                    }
                }

                StageModifier.SPOTLIGHT_PRESSURE -> {
                    clearedSpotlightPositions = specialTiles
                        .filterValues { it == SpecialTileType.SPOTLIGHT }
                        .keys
                        .intersect(outcome.clearedCells)
                    if (clearedSpotlightPositions.isNotEmpty()) {
                        totalLineMultiplier *= 2.5f
                        twistCallouts.add("×2.5 SPOTLIGHT!")
                    }
                }

                StageModifier.FINALE_RUSH -> {
                    if (goldenRow != null && goldenRow in outcome.clearingRows) {
                        totalLineMultiplier *= 2.0f
                        twistCallouts.add("×2 FINALE!")
                    }
                }

                StageModifier.LAGOS_RHYTHM -> {
                    if (streakAfter >= 2 && streakAfter % 2 == 0) {
                        lineAdditive += 180
                        twistCallouts.add("+180 RHYTHM!")
                    }
                }

                StageModifier.RAINFOREST_CANOPY -> {
                    if (linesCleared >= 2) {
                        totalLineMultiplier *= 1.5f
                        pendingBlasts.add(-1 to 2)
                        twistCallouts.add("×1.5 CANOPY!")
                    }
                }

                StageModifier.DIAMOND_REEF -> {
                    val hasCenterClear = outcome.clearingRows.any { it in 2..5 } ||
                        outcome.clearingCols.any { it in 2..5 }
                    if (hasCenterClear) {
                        totalLineMultiplier *= 1.5f
                        twistCallouts.add("×1.5 DIAMOND!")
                    }
                }

                StageModifier.BAOBAB_GROVE -> {
                    if (outcome.clearingCols.isNotEmpty()) {
                        val bonus = outcome.clearingCols.size * 140
                        lineAdditive += bonus
                        extraStreakBonus += 0.15f
                        twistCallouts.add("+$bonus BAOBAB!")
                    }
                }

                StageModifier.GLACIER_MARCH -> {
                    if (linesCleared >= 2) {
                        lineAdditive += 160
                        pendingBlasts.add(-1 to 2)
                        twistCallouts.add("+160 GLACIER!")
                    }
                }

                StageModifier.HARBOR_SAILS -> {
                    if (isCrossClear) {
                        totalLineMultiplier *= 1.75f
                        twistCallouts.add("×1.75 HARBOR!")
                    }
                }

                else -> Unit
            }

            // Collect line-clear Relic bonuses & multipliers in equipped slot order (GOLDEN_REEL evaluated last)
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

                    RelicCatalog.LOTUS_MEDALLION.id -> if (nextClearTurns % 3 == 0) {
                        lineAdditive += 200
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.LOTUS_MEDALLION.name,
                                callout = "+200 LOTUS!",
                                bonusPoints = 200
                            )
                        )
                    }

                    RelicCatalog.JADE_DRAGON_SEAL.id -> if (jadeDragonTriggerIdx >= 0) {
                        val lineBonus = linesCleared * 40
                        lineAdditive += lineBonus
                        val prev = triggers[jadeDragonTriggerIdx]
                        triggers[jadeDragonTriggerIdx] = prev.copy(
                            callout = "+${prev.bonusPoints + lineBonus} DRAGON!",
                            bonusPoints = prev.bonusPoints + lineBonus
                        )
                    }

                    RelicCatalog.HOAN_KIEM_LANTERN.id -> if (streakAfter >= 2) {
                        extraStreakBonus += 0.25f * (streakAfter - 1)
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.HOAN_KIEM_LANTERN.name,
                                callout = "LANTERN STREAK!"
                            )
                        )
                    }

                    RelicCatalog.SAKURA_KATANA.id -> if (streakAfter >= 3) {
                        lineAdditive += 120
                        triggerKatanaSlice = true
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.SAKURA_KATANA.name,
                                callout = "+120 KATANA!",
                                bonusPoints = 120
                            )
                        )
                    }

                    RelicCatalog.LIBERTY_CROWN.id -> {
                        totalLineMultiplier += 0.5f
                        val multiBonus = if (linesCleared >= 2) 250 else 0
                        lineAdditive += multiBonus
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.LIBERTY_CROWN.name,
                                callout = if (multiBonus > 0) "+250 & +0.5× CROWN!" else "+0.5× CROWN!",
                                bonusPoints = multiBonus,
                                multiplier = 1.5f
                            )
                        )
                    }

                    RelicCatalog.BENIN_BRONZE_MASK.id -> if (outcome.clearingRows.isNotEmpty()) {
                        totalLineMultiplier *= 1.8f
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.BENIN_BRONZE_MASK.name,
                                callout = "×1.8 MASK!",
                                multiplier = 1.8f
                            )
                        )
                    }

                    RelicCatalog.CONGO_EMERALD_TOTEM.id -> if (linesCleared >= 2) {
                        lineAdditive += 180
                        val idx = triggers.size
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.CONGO_EMERALD_TOTEM.name,
                                callout = "+180 EMERALD!",
                                bonusPoints = 180
                            )
                        )
                        pendingBlasts.add(idx to 1)
                    }

                    RelicCatalog.KIMBERLEY_DIAMOND.id -> if (tilesPlaced >= 5) {
                        lineAdditive += 140
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.KIMBERLEY_DIAMOND.name,
                                callout = "+140 DIAMOND!",
                                bonusPoints = 140
                            )
                        )
                    }

                    RelicCatalog.BAOBAB_HEARTWOOD.id -> if (outcome.clearingCols.isNotEmpty()) {
                        lineAdditive += 80
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.BAOBAB_HEARTWOOD.name,
                                callout = "+80 HEARTWOOD!",
                                bonusPoints = 80
                            )
                        )
                    }

                    RelicCatalog.HARBOR_SAIL_OPAL.id -> if (isCrossClear) {
                        lineAdditive += 220
                        val idx = triggers.size
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.HARBOR_SAIL_OPAL.name,
                                callout = "+220 OPAL!",
                                bonusPoints = 220
                            )
                        )
                        pendingBlasts.add(idx to 2)
                    }

                    RelicCatalog.AURORA_PENGUIN_CHARM.id -> {
                        lineAdditive += 150
                        totalLineMultiplier += 0.4f
                        triggers.add(
                            RelicTriggerEvent(
                                relicId = relicId,
                                displayName = RelicCatalog.AURORA_PENGUIN_CHARM.name,
                                callout = "+150 AURORA!",
                                bonusPoints = 150,
                                multiplier = 1.4f
                            )
                        )
                    }
                }
            }

            if (RelicCatalog.GOLDEN_REEL.id in equippedRelicIds) {
                val otherCount = triggers.mapTo(mutableSetOf()) { it.relicId }.count { it != RelicCatalog.GOLDEN_REEL.id }
                if (otherCount > 0) {
                    val boost = otherCount * 0.5f
                    totalLineMultiplier += boost
                    val boostLabel = if (boost % 1f == 0f) boost.toInt().toString() else boost.toString()
                    triggers.add(
                        RelicTriggerEvent(
                            relicId = RelicCatalog.GOLDEN_REEL.id,
                            displayName = RelicCatalog.GOLDEN_REEL.name,
                            callout = "+${boostLabel}× REEL!",
                            multiplier = 1f + boost
                        )
                    )
                }
            }
        }

        // Stage 3: OnScoreCompute (strictly additive BEFORE multiplicative, then streak multiplier)
        val baseStreakMultiplier = when {
            streakAfter <= 1 -> 1.0f
            streakAfter == 2 -> 1.25f
            streakAfter == 3 -> 1.5f
            else -> 1.75f
        }
        val streakMultiplier = (baseStreakMultiplier + extraStreakBonus).coerceAtMost(MAX_STREAK_MULTIPLIER)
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

        fun blastCell(target: GridPos): Boolean {
            val idx = target.row * BoardState.BOARD_SIZE + target.col
            val color = nextCells[idx] ?: return false
            nextCells[idx] = null
            extraBlasted.add(target)
            mergedColors[target] = color
            return true
        }

        if (pendingBlasts.isNotEmpty() || triggerTidalWave) {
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
                        val target = occupiedPool.removeAt(rng.nextInt(occupiedPool.size))
                        if (blastCell(target)) clearedByTrigger.add(target)
                    }
                }
                if (triggerIndex in triggers.indices) {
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

            if (triggerTidalWave) {
                repeat(TIDAL_WAVE_BLAST_COUNT) {
                    if (occupiedPool.isNotEmpty()) {
                        blastCell(occupiedPool.removeAt(rng.nextInt(occupiedPool.size)))
                    }
                }
            }
        }

        // Baku Ember scorch: clear 1 adjacent occupied neighbor per cleared Ember tile
        if (clearedEmberPositions.isNotEmpty()) {
            val dirs = listOf(-1 to 0, 1 to 0, 0 to -1, 0 to 1)
            for (ember in clearedEmberPositions) {
                val neighbors = dirs.mapNotNull { (dr, dc) ->
                    val nr = ember.row + dr
                    val nc = ember.col + dc
                    if (nr in 0 until BoardState.BOARD_SIZE && nc in 0 until BoardState.BOARD_SIZE &&
                        nextCells[nr * BoardState.BOARD_SIZE + nc] != null
                    ) GridPos(nr, nc) else null
                }
                if (neighbors.isNotEmpty()) {
                    blastCell(neighbors[rng.nextInt(neighbors.size)])
                }
            }
        }

        // Sakura Katana slice: clear fullest remaining row/col that has >= 4 blocks
        if (triggerKatanaSlice) {
            var bestCells: List<GridPos> = emptyList()
            for (r in 0 until BoardState.BOARD_SIZE) {
                val filled = (0 until BoardState.BOARD_SIZE).mapNotNull { c ->
                    if (nextCells[r * BoardState.BOARD_SIZE + c] != null) GridPos(r, c) else null
                }
                if (filled.size > bestCells.size) bestCells = filled
            }
            for (c in 0 until BoardState.BOARD_SIZE) {
                val filled = (0 until BoardState.BOARD_SIZE).mapNotNull { r ->
                    if (nextCells[r * BoardState.BOARD_SIZE + c] != null) GridPos(r, c) else null
                }
                if (filled.size > bestCells.size) bestCells = filled
            }
            if (bestCells.size >= 4) {
                bestCells.forEach { blastCell(it) }
            }
        }

        val finalBoard = if (extraBlasted.isEmpty()) outcome.boardAfter else BoardState(nextCells)

        // Stone obstacles shatter once their cell is cleared (Cairo awards +150 each; others +60)
        val stoneTiles = specialTiles.filterValues { it == SpecialTileType.OBSTACLE }
        val survivingStones = stoneTiles.filterKeys { finalBoard.cellAt(it.row, it.col) != null }
        val shatteredStones = stoneTiles.size - survivingStones.size
        val perStoneBonus = if (destination.boardModifier == StageModifier.PHARAOH_STONES) {
            PHARAOH_STONE_BONUS
        } else {
            STONE_SHATTER_BONUS
        }
        val stoneBonus = shatteredStones * perStoneBonus
        if (shatteredStones > 0) {
            val stoneLabel = if (destination.boardModifier == StageModifier.PHARAOH_STONES) "PHARAOH" else "STONE"
            twistCallouts.add("+$stoneBonus $stoneLabel!")
        }

        val modifierSpecials = when (destination.boardModifier) {
            StageModifier.STARLIGHT_CELLS -> {
                val surviving = specialTiles.filterValues { it == SpecialTileType.STARLIGHT } - clearedStarlightPositions
                refillSpecialTiles(surviving, finalBoard, rng, SpecialTileType.STARLIGHT, STARLIGHT_TARGET_COUNT, survivingStones.keys)
            }
            StageModifier.EMBER_CELLS -> {
                val surviving = specialTiles.filterValues { it == SpecialTileType.EMBER } - clearedEmberPositions
                refillSpecialTiles(surviving, finalBoard, rng, SpecialTileType.EMBER, EMBER_TARGET_COUNT, survivingStones.keys)
            }
            StageModifier.DIYA_LAMPS -> {
                if (respawnAllDiyas) {
                    refillSpecialTiles(emptyMap(), finalBoard, rng, SpecialTileType.DIYA_LAMP, DIYA_TARGET_COUNT, survivingStones.keys)
                } else {
                    specialTiles.filterValues { it == SpecialTileType.DIYA_LAMP } - clearedDiyaPositions
                }
            }
            StageModifier.SPOTLIGHT_PRESSURE -> {
                val surviving = specialTiles.filterValues { it == SpecialTileType.SPOTLIGHT } - clearedSpotlightPositions
                refillSpecialTiles(surviving, finalBoard, rng, SpecialTileType.SPOTLIGHT, SPOTLIGHT_TARGET_COUNT, survivingStones.keys)
            }
            else -> emptyMap()
        }

        val nextSpecialTiles = modifierSpecials + survivingStones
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

    private fun refillSpecialTiles(
        existing: Map<GridPos, SpecialTileType>,
        board: BoardState,
        rng: SeededRandom,
        type: SpecialTileType,
        targetCount: Int,
        blocked: Set<GridPos> = emptySet()
    ): Map<GridPos, SpecialTileType> {
        val result = existing.toMutableMap()
        if (result.size >= targetCount) return result

        val interiorEmpty = mutableListOf<GridPos>()
        for (r in 1..6) {
            for (c in 1..6) {
                val pos = GridPos(r, c)
                if (pos !in result && pos !in blocked && board.cellAt(r, c) == null) {
                    interiorEmpty.add(pos)
                }
            }
        }
        val candidates = if (interiorEmpty.isNotEmpty()) {
            interiorEmpty
        } else {
            val allEmpty = mutableListOf<GridPos>()
            for (r in 0 until BoardState.BOARD_SIZE) {
                for (c in 0 until BoardState.BOARD_SIZE) {
                    val pos = GridPos(r, c)
                    if (pos !in result && pos !in blocked && board.cellAt(r, c) == null) allEmpty.add(pos)
                }
            }
            allEmpty
        }

        while (result.size < targetCount && candidates.isNotEmpty()) {
            val chosen = candidates.removeAt(rng.nextInt(candidates.size))
            result[chosen] = type
        }
        return result
    }

    companion object {
        const val STARLIGHT_TARGET_COUNT = 2
        const val EMBER_TARGET_COUNT = 2
        const val DIYA_TARGET_COUNT = 3
        const val SPOTLIGHT_TARGET_COUNT = 2
        const val EMBER_BONUS = 75
        const val DIYA_BONUS = 80
        const val DIWALI_BURST_BONUS = 350
        const val TIDAL_WAVE_BLAST_COUNT = 3
        const val STONE_SHATTER_BONUS = 60
        const val PHARAOH_STONE_BONUS = 150
        const val MAX_STREAK_MULTIPLIER = 4.0f
        const val MAX_RELIC_MULTIPLIER = 25.0f
        const val MAX_POINTS_PER_MOVE = 1_000_000
    }
}
