package io.github.michelelopsdev.zeroagent

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.data.GameJson
import kotlinx.coroutines.flow.first

// Il numero si aumenta quando le partite salvate prima non valgono più: per esempio se cambia la pianta di una stanza.
private val gameKey = stringPreferencesKey("game_1")

/** Conserva la partita in corso. */
class GameStore(private val data: DataStore<Preferences>, rooms: List<RoomMap>) {
    private val json = GameJson(rooms)

    suspend fun load(): GameState? = data.data.first()[gameKey]?.let(json::read)

    /** Una partita finita non si riprende. */
    suspend fun save(state: GameState) {
        data.edit { saved -> if (state.phase.isOver) saved -= gameKey else saved[gameKey] = json.write(state) }
    }
}
