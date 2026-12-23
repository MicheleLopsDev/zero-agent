package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.geometry.Offset
import io.github.michelelopsdev.zeroagent.core.GameInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TouchControlsTest {
    private val free = ControlLayout(width = 870f, height = 390f, unit = 1f, ControlSettings())
    private val stick = free.copy(settings = ControlSettings(hasStick = true))
    private val jump = free.areas.getValue(GameButton.JUMP).center
    private val thumb = Offset(200f, 200f)
    private val controls = TouchControls()

    @Test
    fun `scorrendo a sinistra dello schermo si corre, e con l'altro dito si salta`() {
        controls.onTouch(mapOf(1L to thumb), free)
        assertEquals(GameInput(), controls.read())
        controls.onTouch(mapOf(1L to thumb + Offset(20f, 5f), 2L to jump), free)
        assertEquals(GameInput(horizontal = 1, jump = true), controls.read())
    }

    @Test
    fun `dopo una lunga corsa basta poco per cambiare verso`() {
        controls.onTouch(mapOf(1L to thumb), free)
        controls.onTouch(mapOf(1L to thumb + Offset(150f, 0f)), free)
        assertEquals(1, controls.read().horizontal)
        controls.onTouch(mapOf(1L to thumb + Offset(110f, 0f)), free)
        assertEquals(-1, controls.read().horizontal)
    }

    @Test
    fun `su e giù vogliono un gesto deciso`() {
        controls.onTouch(mapOf(1L to thumb), free)
        controls.onTouch(mapOf(1L to thumb + Offset(0f, -12f)), free)
        assertEquals(GameInput(), controls.read())
        controls.onTouch(mapOf(1L to thumb + Offset(4f, -25f)), free)
        assertEquals(GameInput(vertical = -1), controls.read())
    }

    @Test
    fun `lo stick risponde solo se il dito parte da lì, poi lo segue ovunque`() {
        controls.onTouch(mapOf(1L to Offset(400f, 60f)), stick)
        controls.onTouch(mapOf(1L to Offset(440f, 60f)), stick)
        assertEquals(GameInput(), controls.read())
        val center = stick.areas.getValue(GameButton.STICK).center
        controls.onTouch(mapOf(2L to center), stick)
        controls.onTouch(mapOf(2L to center + Offset(300f, 0f)), stick)
        assertEquals(GameInput(horizontal = 1), controls.read())
    }

    @Test
    fun `si salta e si spara nello stesso momento`() {
        controls.onTouch(mapOf(1L to jump, 2L to free.areas.getValue(GameButton.POWER).center), free)
        assertEquals(GameInput(jump = true, power = true), controls.read())
    }

    @Test
    fun `un tocco brevissimo su JUMP non si perde`() {
        controls.onTouch(mapOf(1L to jump), free)
        controls.onTouch(emptyMap(), free)
        assertTrue(controls.read().jump)
        assertEquals(GameInput(), controls.read())
    }
}
