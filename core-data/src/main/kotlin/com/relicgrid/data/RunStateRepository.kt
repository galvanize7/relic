package com.relicgrid.data

/**
 * Persistence boundary for active Expedition runs, Passport progress, Relics, and settings.
 */
interface ExpeditionRepository {
    suspend fun load(): ExpeditionSaveData?
    fun save(data: ExpeditionSaveData)
    fun clear()
}

class InMemoryExpeditionRepository(
    initialData: ExpeditionSaveData? = null
) : ExpeditionRepository {
    @Volatile
    private var cached: ExpeditionSaveData? = initialData

    override suspend fun load(): ExpeditionSaveData? = cached

    override fun save(data: ExpeditionSaveData) {
        cached = data
    }

    override fun clear() {
        cached = null
    }
}
