package io.github.michelelopsdev.zeroagent

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.data.GameJson
import kotlinx.coroutines.flow.first

// Il numero si aumenta quando le partite salvate prima non valgono più: per esempio se cambia la pianta di una stanza.
private val gameKey = stringPreferencesKey("game_6")
private val lossesKey = intPreferencesKey("losses")

// Ogni agente ha il suo percorso; quello di Zero tiene il nome di quando ce n'era uno solo.
private fun levelsDoneKey(agentKind: AgentKind) = intPreferencesKey(if (agentKind == AgentKind.ZERO) "levels_done" else "levels_done_$agentKind")

private fun introKey(agentKind: AgentKind) = booleanPreferencesKey("intro_read_$agentKind")

private fun recordKey(agentKind: AgentKind, level: Int) = intPreferencesKey("record_${agentKind}_$level")

/** Conserva la partita in corso, i livelli finiti, i record e quante volte di fila si è perso. */
class GameStore(private val data: DataStore<Preferences>, rooms: List<RoomMap>) {
    private val json = GameJson(rooms)

    suspend fun load(): GameState? = data.data.first()[gameKey]?.let(json::read)

    /** Quanti livelli sono stati finiti con quell'agente. */
    suspend fun loadLevelsDone(agentKind: AgentKind): Int = data.data.first()[levelsDoneKey(agentKind)] ?: 0

    suspend fun loadLosses(): Int = data.data.first()[lossesKey] ?: 0

    /** Il miglior punteggio, o null se quel livello non è mai stato vinto con quell'agente. */
    suspend fun loadRecord(agentKind: AgentKind, level: Int): Int? = data.data.first()[recordKey(agentKind, level)]

    /** Gli agenti di cui si è già letta l'introduzione. */
    suspend fun loadIntrosRead(): Set<AgentKind> = data.data.first().let { saved -> AgentKind.entries.filter { saved[introKey(it)] == true }.toSet() }

    suspend fun saveIntroRead(agentKind: AgentKind) {
        data.edit { it[introKey(agentKind)] = true }
    }

    /** Una partita finita non si riprende. La vittoria si scrive insieme: non si può perdere né contare due volte. */
    suspend fun save(state: GameState) {
        data.edit { saved ->
            // Il percorso finale perso si può ritentare: la partita resta.
            val isOver = state.phase.isOver && !state.isRunLost
            // Una sconfitta si conta una volta sola, quando c'è ancora la partita da togliere.
            if (isOver && state.phase == Phase.TIME_OVER && gameKey in saved) saved[lossesKey] = (saved[lossesKey] ?: 0) + 1
            if (isOver) saved -= gameKey else saved[gameKey] = json.write(state)
            if (state.phase == Phase.WON) {
                val levelsDoneKey = levelsDoneKey(state.agentKind)
                val recordKey = recordKey(state.agentKind, state.level)
                saved -= lossesKey
                saved[levelsDoneKey] = maxOf(saved[levelsDoneKey] ?: 0, state.level)
                saved[recordKey] = maxOf(saved[recordKey] ?: 0, state.score)
            }
        }
    }
}
