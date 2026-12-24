package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.input.key.Key
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import io.github.michelelopsdev.zeroagent.core.AgentKind
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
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
    fun `all'inizio c'è solo il primo livello, con l'agente che si vuole`() {
        val model = modelAfter(levelsDone = 0)
        assertEquals(1, model.levelsOpen)
        assertEquals(AgentKind.ZERO, model.agentKind)
        model.onKey(Key.DirectionRight, isDown = true)
        assertEquals(AgentKind.X, model.agentKind)
    }

    @Test
    fun `ogni livello finito apre il successivo`() {
        assertEquals(3, modelAfter(levelsDone = 2).levelsOpen)
        assertEquals(4, modelAfter(levelsDone = 4).levelsOpen)
    }

    @Test
    fun `nella versione di prova i livelli sono tutti aperti`() {
        assertEquals(4, modelAfter(levelsDone = 0, isTrial = true).levelsOpen)
    }
}
