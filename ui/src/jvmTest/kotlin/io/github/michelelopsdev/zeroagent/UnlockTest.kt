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
    private fun modelAfter(levelsDone: Int): GameViewModel {
        val file = File.createTempFile("zero", ".preferences_pb").also { it.delete() }
        val data = PreferenceDataStoreFactory.create { file }
        runBlocking { data.edit { it[intPreferencesKey("levels_done")] = levelsDone } }
        return GameViewModel(data, InputDevice.KEYBOARD) { SilentPlayer }.apply { closeOpening() }
    }

    @Test
    fun `i due agenti si scelgono da subito e ognuno ha i suoi livelli`() {
        val model = modelAfter(levelsDone = 3)
        assertEquals(4, model.level)
        model.onKey(Key.DirectionRight, isDown = true)
        assertEquals(AgentKind.X, model.agentKind)
        assertEquals(1, model.level)
        assertEquals(1, model.levelsOpen)
        model.onKey(Key.DirectionLeft, isDown = true)
        assertEquals(4, model.level)
    }

    @Test
    fun `ogni livello finito apre il successivo`() {
        assertEquals(1, modelAfter(levelsDone = 0).levelsOpen)
        assertEquals(3, modelAfter(levelsDone = 2).levelsOpen)
        assertEquals(4, modelAfter(levelsDone = 4).levelsOpen)
    }

    @Test
    fun `un livello bloccato non si sceglie e lo si dice`() {
        val model = modelAfter(levelsDone = 1)
        model.chooseLevel(3)
        assertEquals(2, model.level)
        assertTrue(model.isLockHintVisible)
        model.chooseLevel(1)
        assertEquals(1, model.level)
        assertFalse(model.isLockHintVisible)
    }
}
