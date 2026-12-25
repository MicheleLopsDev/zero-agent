package io.github.michelelopsdev.zeroagent

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import io.github.michelelopsdev.zeroagent.core.GameInput
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class GamepadTest {
    init {
        Dispatchers.setMain(Dispatchers.Unconfined)
    }

    private val file = File.createTempFile("zero", ".preferences_pb").also { it.delete() }
    private val model = GameViewModel(PreferenceDataStoreFactory.create { file }, InputDevice.TOUCH) { SilentPlayer }
    private val gamepad = Gamepad(model)

    @Test
    fun `un tasto chiude l'intro e basta`() {
        // C'è solo se il gioco è compilato con la storia.
        if (!model.isOpeningVisible) return
        assertTrue(model.canGoBack)
        press(PadButton.A)
        assertFalse(model.isOpeningVisible)
        assertTrue(model.isIntroVisible)
    }

    @Test
    fun `si gioca dall'inizio alla mappa e al cifrario senza tastiera`() {
        model.closeOpening()
        press(PadButton.A)
        assertFalse(model.isIntroVisible)
        assertEquals(InputDevice.GAMEPAD, model.device)
        // C'è solo se il gioco è compilato con la storia.
        if (model.reader != null) press(PadButton.B)
        assertNull(model.reader)
        // La prima volta si leggono i comandi.
        assertEquals(MenuPage.HELP, model.page)
        press(PadButton.B)
        assertNull(model.page)
        press(PadButton.Y)
        assertTrue(model.isCipherOpen)
        press(PadButton.B)
        assertFalse(model.isCipherOpen)
        press(PadButton.START)
        assertTrue(model.isPaused)
        press(PadButton.Y)
        assertTrue(model.isIntroVisible)
    }

    @Test
    fun `i crediti si aprono solo dalla schermata iniziale`() {
        model.closeOpening()
        press(PadButton.VIEW)
        assertEquals(MenuPage.CREDITS, model.page)
        press(PadButton.B)
        assertNull(model.page)
        assertTrue(model.isIntroVisible)
        press(PadButton.A)
        model.closePage()
        model.open(MenuPage.CREDITS)
        assertNull(model.page)
    }

    @Test
    fun `un tasto tenuto premuto resta premuto finché non si lascia`() {
        model.closeOpening()
        press(PadButton.A)
        model.keys.read()
        gamepad.update(setOf(PadButton.RIGHT, PadButton.X))
        gamepad.update(setOf(PadButton.RIGHT, PadButton.X))
        assertEquals(GameInput(horizontal = 1, search = true), model.keys.read())
        gamepad.update(setOf(PadButton.X))
        assertEquals(GameInput(search = true), model.keys.read())
        model.useTouch()
        assertEquals(GameInput(), model.keys.read())
    }

    @Test
    fun `la levetta conta solo se è ben inclinata`() {
        assertEquals(emptySet(), stickDirections(0.3f, -0.4f))
        assertEquals(setOf(PadButton.LEFT, PadButton.UP), stickDirections(-0.8f, -0.9f))
    }

    private fun press(button: PadButton) {
        gamepad.update(setOf(button))
        gamepad.update(emptySet())
    }
}

internal object SilentPlayer : AudioPlayer {
    override fun play(sound: Sound) = Unit
    override fun playMusic(music: Music?) = Unit
    override fun release() = Unit
}
