package io.github.michelelopsdev.zeroagent

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.FinalRun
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
        val levels = RoomLibrary.load(AgentKind.ZERO).map { it.map(::RoomMap) }
        val file = File.createTempFile("zero", ".preferences_pb").also { it.delete() }
        val store = GameStore(PreferenceDataStoreFactory.create { file }, levels.flatten())
        val game = Game(levels[1], seed = 1, level = 2).state

        store.save(game)
        assertEquals(game, store.load())
        assertEquals(0, store.loadLevelsDone(AgentKind.ZERO))

        store.save(game.copy(phase = Phase.TIME_OVER))
        assertNull(store.load())
        assertEquals(0, store.loadLevelsDone(AgentKind.ZERO))

        store.save(game.copy(phase = Phase.WON))
        store.save(game.copy(phase = Phase.WON, level = 1))
        assertEquals(2, store.loadLevelsDone(AgentKind.ZERO))
        assertEquals(0, store.loadLevelsDone(AgentKind.X))
    }

    @Test
    fun theGameStaysWhenOnlyTheFinalRunIsLost() = runBlocking {
        val rooms = RoomLibrary.load(AgentKind.X).last().map(::RoomMap)
        val file = File.createTempFile("zero", ".preferences_pb").also { it.delete() }
        val store = GameStore(PreferenceDataStoreFactory.create { file }, rooms)
        val game = Game(rooms, seed = 1, agentKind = AgentKind.X, level = 4).state
        val lost = game.copy(phase = Phase.TIME_OVER, finalRun = FinalRun(seed = 1, checkpoint = game.room.agent, rivalX = 5f))
        store.save(lost)
        assertEquals(lost, store.load())
        assertEquals(0, store.loadLosses())
    }

    @Test
    fun lossesInARowAreCountedOnceAndAWinClearsThem() = runBlocking {
        val rooms = RoomLibrary.load(AgentKind.ZERO).first().map(::RoomMap)
        val file = File.createTempFile("zero", ".preferences_pb").also { it.delete() }
        val store = GameStore(PreferenceDataStoreFactory.create { file }, rooms)
        val game = Game(rooms, seed = 1).state
        repeat(2) {
            store.save(game)
            repeat(3) { store.save(game.copy(phase = Phase.TIME_OVER)) }
        }
        assertEquals(2, store.loadLosses())
        store.save(game)
        store.save(game.copy(phase = Phase.WON))
        assertEquals(0, store.loadLosses())
    }

    @Test
    fun theBestScoreIsKeptForEachAgentAndLevel() = runBlocking {
        val rooms = RoomLibrary.load(AgentKind.ZERO).first().map(::RoomMap)
        val file = File.createTempFile("zero", ".preferences_pb").also { it.delete() }
        val store = GameStore(PreferenceDataStoreFactory.create { file }, rooms)
        val won = Game(rooms, seed = 1).state.copy(phase = Phase.WON)
        store.save(won)
        store.save(won.copy(stepsLeft = won.stepsLeft / 2))
        assertEquals(won.score, store.loadRecord(AgentKind.ZERO, level = 1))
        assertNull(store.loadRecord(AgentKind.X, level = 1))
        assertNull(store.loadRecord(AgentKind.ZERO, level = 2))
    }
}
