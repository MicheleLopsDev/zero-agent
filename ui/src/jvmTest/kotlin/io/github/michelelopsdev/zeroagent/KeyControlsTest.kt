package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.input.key.Key
import io.github.michelelopsdev.zeroagent.core.GameInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KeyControlsTest {
    private val keys = KeyControls()

    @Test
    fun arrowsAndLettersMoveTheAgent() {
        keys.onKey(Key.DirectionRight, isDown = true)
        assertEquals(GameInput(horizontal = 1), keys.read())
        keys.onKey(Key.DirectionRight, isDown = false)
        keys.onKey(Key.A, isDown = true)
        keys.onKey(Key.W, isDown = true)
        assertEquals(GameInput(horizontal = -1, vertical = -1), keys.read())
    }

    @Test
    fun oppositeDirectionsCancelEachOther() {
        keys.onKey(Key.A, isDown = true)
        keys.onKey(Key.D, isDown = true)
        assertEquals(GameInput(), keys.read())
    }

    @Test
    fun aVeryShortPressStillJumpsOnce() {
        keys.onKey(Key.Spacebar, isDown = true)
        keys.onKey(Key.Spacebar, isDown = false)
        assertTrue(keys.read().jump)
        assertFalse(keys.read().jump)
    }

    @Test
    fun aVeryShortPressStillUsesThePowerOnce() {
        keys.onKey(Key.Q, isDown = true)
        keys.onKey(Key.Q, isDown = false)
        assertEquals(GameInput(power = true), keys.read())
        assertEquals(GameInput(), keys.read())
    }

    @Test
    fun aRepeatedKeyIsNotANewPress() {
        assertTrue(keys.onKey(Key.Enter, isDown = true))
        assertFalse(keys.onKey(Key.Enter, isDown = true))
        keys.onKey(Key.Enter, isDown = false)
        assertTrue(keys.onKey(Key.Enter, isDown = true))
    }

    @Test
    fun losingTheWindowReleasesEveryKey() {
        keys.onKey(Key.D, isDown = true)
        keys.release()
        assertEquals(GameInput(), keys.read())
    }
}
