package io.github.michelelopsdev.zeroagent

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.data.GameJson
import kotlinx.coroutines.flow.first

// Il numero si aumenta quando le partite salvate prima non valgono più: per esempio se cambia la pianta di una stanza.
private val gameKey = stringPreferencesKey("game_3")
private val levelsDoneKey = intPreferencesKey("levels_done")
private val lossesKey = intPreferencesKey("losses")

/** Conserva la partita in corso, quanti livelli si sono finiti e quante volte di fila si è perso. */
class GameStore(private val data: DataStore<Preferences>, rooms: List<RoomMap>) {
    private val json = GameJson(rooms)

    suspend fun load(): GameState? = data.data.first()[gameKey]?.let(json::read)

    suspend fun loadLevelsDone(): Int = data.data.first()[levelsDoneKey] ?: 0

    suspend fun loadLosses(): Int = data.data.first()[lossesKey] ?: 0

    /** Una partita finita non si riprende. La vittoria si scrive insieme: non si può perdere né contare due volte. */
    suspend fun save(state: GameState) {
        data.edit { saved ->
            // Una sconfitta si conta una volta sola, quando c'è ancora la partita da togliere.
            if (state.phase == Phase.TIME_OVER && gameKey in saved) saved[lossesKey] = (saved[lossesKey] ?: 0) + 1
            if (state.phase == Phase.WON) saved -= lossesKey
            if (state.phase.isOver) saved -= gameKey else saved[gameKey] = json.write(state)
            if (state.phase == Phase.WON) saved[levelsDoneKey] = maxOf(saved[levelsDoneKey] ?: 0, state.level)
        }
    }
}
