package io.github.michelelopsdev.zeroagent

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.data.RoomLibrary
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlinx.coroutines.runBlocking

class GameStoreTest {
    @Test
    fun aWonLevelStaysDoneAndTheGameIsCleared() = runBlocking {
        val levels = RoomLibrary.load().map { it.map(::RoomMap) }
        val file = File.createTempFile("zero", ".preferences_pb").also { it.delete() }
        val store = GameStore(PreferenceDataStoreFactory.create { file }, levels.flatten())
        val game = Game(levels[1], seed = 1, level = 2).state

        store.save(game)
        assertEquals(game, store.load())
        assertEquals(0, store.loadLevelsDone())

        store.save(game.copy(phase = Phase.TIME_OVER))
        assertNull(store.load())
        assertEquals(0, store.loadLevelsDone())

        store.save(game.copy(phase = Phase.WON))
        store.save(game.copy(phase = Phase.WON, level = 1))
        assertEquals(2, store.loadLevelsDone())
    }
}
