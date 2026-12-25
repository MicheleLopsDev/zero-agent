package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.input.key.Key
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.GameInput
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.data.RoomLibrary
import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class NoteTest {
    init {
        Dispatchers.setMain(Dispatchers.Unconfined)
    }

    private val rooms = RoomLibrary.load(AgentKind.ZERO).first().map(::RoomMap)

    /** Davanti a un mobile della seconda stanza visitata, con i robot spenti. */
    private val start = Game(rooms, seed = 1).state.let { state ->
        val spot = rooms[1].spots.first { it.kind == Cell.FURNITURE }
        val room = state.room.copy(map = rooms[1], robots = emptyList(), agent = state.room.agent.copy(x = spot.x, y = spot.floor))
        state.copy(phase = Phase.PLAYING, roomIndex = 1, visitedRooms = setOf(0, 1), room = room)
    }

    @Test
    fun `aprendo un mobile il biglietto ferma il gioco, e dalla pausa si rilegge`() {
        val file = File.createTempFile("zero", ".preferences_pb").also { it.delete() }
        val data = PreferenceDataStoreFactory.create { file }
        runBlocking { GameStore(data, rooms).save(start) }
        val model = GameViewModel(data, InputDevice.KEYBOARD) { SilentPlayer }.apply { closeOpening() }
        waitUntil { !model.isIntroVisible }
        model.confirm()
        for (frame in 0L..600L) if (!model.isNoteOpen) model.loop.advanceTo(frame * 16_666_667L) { GameInput(search = true) }

        assertNotNull(model.loop.current.note)
        assertTrue(model.isNoteOpen && model.isPaused)
        model.press(Key.Enter)
        assertFalse(model.isNoteOpen || model.isPaused)

        model.press(Key.P)
        model.press(Key.I)
        assertTrue(model.isNoteOpen)
        model.press(Key.Escape)
        assertTrue(!model.isNoteOpen && model.isPaused)
    }

    private fun GameViewModel.press(key: Key) {
        onKey(key, isDown = true)
        onKey(key, isDown = false)
    }

    private fun waitUntil(condition: () -> Boolean) {
        val end = System.nanoTime() + 5_000_000_000L
        while (!condition() && System.nanoTime() < end) Thread.sleep(5)
        assertTrue(condition())
    }
}
