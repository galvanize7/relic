package com.relicgrid.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.io.IOException

private val Context.expeditionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "atlas_grid_expedition"
)

class DataStoreExpeditionRepository internal constructor(
    private val dataStore: DataStore<Preferences>,
    scope: CoroutineScope
) : ExpeditionRepository {

    private sealed interface SaveCommand {
        data class Write(val data: ExpeditionSaveData) : SaveCommand
        data object Clear : SaveCommand
        data class Flush(val deferred: CompletableDeferred<Unit>) : SaveCommand
    }

    private val commandChannel = Channel<SaveCommand>(Channel.UNLIMITED)

    init {
        scope.launch {
            for (first in commandChannel) {
                var latestWriteOrClear: SaveCommand? = null
                val flushes = mutableListOf<CompletableDeferred<Unit>>()

                fun absorb(cmd: SaveCommand) {
                    when (cmd) {
                        is SaveCommand.Write, SaveCommand.Clear -> latestWriteOrClear = cmd
                        is SaveCommand.Flush -> flushes.add(cmd.deferred)
                    }
                }

                absorb(first)
                while (true) {
                    val next = commandChannel.tryReceive().getOrNull() ?: break
                    absorb(next)
                }

                try {
                    when (val pending = latestWriteOrClear) {
                        is SaveCommand.Write -> {
                            val encoded = ExpeditionSaveCodec.encode(pending.data)
                            dataStore.edit { prefs ->
                                prefs[KEY_EXPEDITION_STATE] = encoded
                            }
                        }

                        SaveCommand.Clear -> {
                            dataStore.edit { prefs ->
                                prefs.remove(KEY_EXPEDITION_STATE)
                            }
                        }

                        is SaveCommand.Flush, null -> Unit
                    }
                } catch (e: IOException) {
                    // Best-effort offline save; drop failed write rather than crashing gameplay.
                } finally {
                    for (flush in flushes) {
                        flush.complete(Unit)
                    }
                }
            }
        }
    }

    override suspend fun load(): ExpeditionSaveData? {
        val raw = dataStore.data
            .catch { error ->
                if (error is IOException) {
                    emit(emptyPreferences())
                } else {
                    throw error
                }
            }
            .first()[KEY_EXPEDITION_STATE]
            ?: return null
        return ExpeditionSaveCodec.decode(raw)
    }

    override fun save(data: ExpeditionSaveData) {
        commandChannel.trySend(SaveCommand.Write(data))
    }

    override fun clear() {
        commandChannel.trySend(SaveCommand.Clear)
    }

    internal suspend fun awaitSaved() {
        val done = CompletableDeferred<Unit>()
        commandChannel.send(SaveCommand.Flush(done))
        done.await()
    }

    companion object {
        internal val KEY_EXPEDITION_STATE = stringPreferencesKey("expedition_state_json")

        @Volatile
        private var instance: DataStoreExpeditionRepository? = null

        fun getInstance(context: Context): DataStoreExpeditionRepository =
            instance ?: synchronized(this) {
                instance ?: DataStoreExpeditionRepository(
                    dataStore = context.applicationContext.expeditionDataStore,
                    scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
                ).also { instance = it }
            }
    }
}
