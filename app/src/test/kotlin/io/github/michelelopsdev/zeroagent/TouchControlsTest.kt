package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.core.GameInput
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TouchControlsTest {
    private val areas = buttonAreas(width = 870f, height = 390f, unit = 1f)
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

    @Test
    fun `i pulsanti non si sovrappongono e stanno nello schermo`() {
        for ((width, height) in listOf(640f to 360f, 870f to 390f, 1280f to 800f)) {
            val all = buttonAreas(width, height, unit = 1f).values.toList()
            for (area in all) {
                assertTrue(area.center.x - area.radius >= 0 && area.center.x + area.radius <= width)
                assertTrue(area.center.y - area.radius >= 0 && area.center.y + area.radius <= height)
            }
            for (a in all) for (b in all) if (a !== b) assertTrue((a.center - b.center).getDistance() >= a.radius + b.radius)
        }
    }

    private fun center(button: GameButton) = areas.getValue(button).center
}
