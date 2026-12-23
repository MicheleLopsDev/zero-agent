package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.core.GameInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TouchControlsTest {
    private val areas = ButtonLayout(width = 870f, height = 390f, unit = 1f).areas(emptyMap())
    private val controls = TouchControls()

    @Test
    fun `si corre e si salta con due dita insieme`() {
        controls.onTouch(listOf(center(GameButton.RIGHT), center(GameButton.JUMP)), areas)
        assertEquals(GameInput(horizontal = 1, jump = true), controls.read())
    }

    @Test
    fun `facendo scivolare il dito si cambia direzione`() {
        controls.onTouch(listOf(center(GameButton.LEFT)), areas)
        assertEquals(-1, controls.read().horizontal)
        controls.onTouch(listOf(center(GameButton.RIGHT)), areas)
        assertEquals(1, controls.read().horizontal)
    }

    @Test
    fun `un tocco brevissimo su JUMP non si perde`() {
        controls.onTouch(listOf(center(GameButton.JUMP)), areas)
        controls.onTouch(emptyList(), areas)
        assertTrue(controls.read().jump)
        assertEquals(GameInput(), controls.read())
    }

    private fun center(button: GameButton) = areas.getValue(button).center
}
