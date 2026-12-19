package com.relicgrid.engine.engine

import com.relicgrid.engine.model.DestinationCatalog
import com.relicgrid.engine.model.DestinationSpec
import com.relicgrid.engine.model.RelicCatalog
import com.relicgrid.engine.model.RelicSpec
import com.relicgrid.engine.seed.SeededRandom

data class RelicDraftOffer(
    val clearedCity: DestinationSpec,
    val nextCity: DestinationSpec?,
    val options: List<RelicSpec>,
    val rerollsRemaining: Int = 1
)

class RelicDraftEngine(
    private val pool: List<RelicSpec> = RelicCatalog.M2_DRAFT_POOL
) {
    fun createOffer(
        clearedCity: DestinationSpec,
        equippedRelicIds: List<String>,
        rng: SeededRandom,
        excludeIds: Set<String> = emptySet(),
        rerollsRemaining: Int = 1
    ): RelicDraftOffer {
        val equippedSet = equippedRelicIds.toSet()
        val unownedFresh = pool.filter { it.id !in equippedSet && it.id !in excludeIds }
        val unownedAny = pool.filter { it.id !in equippedSet }

        val picked = mutableListOf<RelicSpec>()

        // Ensure next city's signature Relic (if in the pool and unowned) shows up when fresh
        val nextCity = DestinationCatalog.nextAfter(clearedCity.id)
        val signatureCandidate = nextCity?.let { city ->
            unownedFresh.firstOrNull { it.id == city.signatureRelicId }
        }
        if (signatureCandidate != null) {
            picked.add(signatureCandidate)
        }

        val candidates = (unownedFresh.filter { it !in picked }).toMutableList()
        while (picked.size < DRAFT_SIZE && candidates.isNotEmpty()) {
            picked.add(candidates.removeAt(rng.nextInt(candidates.size)))
        }

        // Backfill from unowned relics (if reroll excluded too many)
        val backfill = (unownedAny.filter { it !in picked }).toMutableList()
        while (picked.size < DRAFT_SIZE && backfill.isNotEmpty()) {
            picked.add(backfill.removeAt(rng.nextInt(backfill.size)))
        }

        return RelicDraftOffer(
            clearedCity = clearedCity,
            nextCity = nextCity,
            options = picked,
            rerollsRemaining = rerollsRemaining
        )
    }

    fun rerollOffer(
        current: RelicDraftOffer,
        equippedRelicIds: List<String>,
        rng: SeededRandom
    ): RelicDraftOffer {
        if (current.rerollsRemaining <= 0) return current
        val prevIds = current.options.mapTo(mutableSetOf()) { it.id }
        return createOffer(
            clearedCity = current.clearedCity,
            equippedRelicIds = equippedRelicIds,
            rng = rng,
            excludeIds = prevIds,
            rerollsRemaining = current.rerollsRemaining - 1
        )
    }

    fun equipRelic(
        currentRelics: List<String>,
        newRelicId: String,
        replaceSlotIndex: Int? = null
    ): List<String> {
        if (newRelicId in currentRelics) return currentRelics
        if (currentRelics.size < MAX_EQUIPPED_RELICS) {
            return currentRelics + newRelicId
        }
        val targetIndex = replaceSlotIndex ?: return currentRelics
        if (targetIndex !in currentRelics.indices) return currentRelics
        return currentRelics.mapIndexed { idx, existing ->
            if (idx == targetIndex) newRelicId else existing
        }
    }

    companion object {
        const val DRAFT_SIZE = 3
        const val MAX_EQUIPPED_RELICS = 4
    }
}
