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

    /** Il gioco di chi ha già finito [levelsDone] livelli con Zero. */
    private fun modelAfter(levelsDone: Int, isTrial: Boolean = false): GameViewModel {
        val file = File.createTempFile("zero", ".preferences_pb").also { it.delete() }
        val data = PreferenceDataStoreFactory.create { file }
        runBlocking { data.edit { it[intPreferencesKey("levels_done")] = levelsDone } }
        return GameViewModel(data, InputDevice.KEYBOARD, isTrial) { SilentPlayer }
    }

    @Test
    fun `X resta bloccata finché non si finisce il gioco con Zero`() {
        val model = modelAfter(levelsDone = 3)
        model.onKey(Key.DirectionRight, isDown = true)
        assertTrue(model.isXLocked)
        assertTrue(model.isLockHintVisible)
        assertEquals(AgentKind.ZERO, model.agentKind)
    }

    @Test
    fun `X sbloccata parte dal suo primo livello`() {
        val model = modelAfter(levelsDone = 4)
        model.onKey(Key.DirectionRight, isDown = true)
        assertFalse(model.isLockHintVisible)
        assertEquals(AgentKind.X, model.agentKind)
        assertEquals(1, model.level)
        assertEquals(1, model.levelsOpen)
        model.onKey(Key.DirectionLeft, isDown = true)
        assertEquals(4, model.level)
    }

    @Test
    fun `nella versione di prova X è bloccata ma si può giocare`() {
        val model = modelAfter(levelsDone = 0, isTrial = true)
        model.onKey(Key.DirectionRight, isDown = true)
        assertTrue(model.isXLocked)
        assertTrue(model.isLockHintVisible)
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
