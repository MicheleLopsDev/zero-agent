package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.input.key.Key
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import io.github.michelelopsdev.zeroagent.core.AgentKind
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class UnlockTest {
    init {
        Dispatchers.setMain(Dispatchers.Unconfined)
    }

    /** Il gioco di chi ha già finito [levelsDone] livelli. */
    private fun modelAfter(levelsDone: Int, isTrial: Boolean = false): GameViewModel {
        val file = File.createTempFile("zero", ".preferences_pb").also { it.delete() }
        val data = PreferenceDataStoreFactory.create { file }
        runBlocking { data.edit { it[intPreferencesKey("levels_done")] = levelsDone } }
        return GameViewModel(data, InputDevice.KEYBOARD, isTrial) { SilentPlayer }
    }

    @Test
    fun `all'inizio c'è solo il primo livello, con Zero`() {
        val model = modelAfter(levelsDone = 0)
        assertEquals(1, model.levelsOpen)
        assertFalse(model.canChooseAgent)
        model.onKey(Key.DirectionRight, isDown = true)
        assertEquals(AgentKind.ZERO, model.agentKind)
    }

    @Test
    fun `ogni livello finito apre il successivo, il secondo agente solo alla fine`() {
        val halfway = modelAfter(levelsDone = 2)
        assertEquals(3, halfway.levelsOpen)
        assertFalse(halfway.canChooseAgent)

        val finished = modelAfter(levelsDone = 4)
        assertEquals(4, finished.levelsOpen)
        finished.onKey(Key.DirectionRight, isDown = true)
        assertEquals(AgentKind.X, finished.agentKind)
    }

    @Test
    fun `nella versione di prova è tutto aperto`() {
        val model = modelAfter(levelsDone = 0, isTrial = true)
        assertEquals(4, model.levelsOpen)
        assertTrue(model.canChooseAgent)
    }
}
