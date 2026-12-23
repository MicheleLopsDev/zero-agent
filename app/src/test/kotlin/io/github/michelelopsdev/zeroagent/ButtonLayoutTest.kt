package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ButtonLayoutTest {
    private val phone = ButtonLayout(width = 870f, height = 390f, unit = 1f)

    @Test
    fun `all'inizio i pulsanti non si sovrappongono e stanno nello schermo`() {
        for (layout in listOf(ButtonLayout(640f, 360f, 1f), phone, ButtonLayout(1280f, 800f, 1f))) {
            val all = layout.areas(emptyMap()).values.toList()
            all.forEach { assertInside(it, layout) }
            for (a in all) for (b in all) if (a !== b) assertTrue((a.center - b.center).getDistance() >= a.radius + b.radius)
        }
    }

    @Test
    fun `trascinando un pulsante si sposta solo quello`() {
        val before = phone.areas(emptyMap())
        val after = phone.areas(phone.move(emptyMap(), GameButton.JUMP, Offset(-100f, -50f)))
        assertTrue((before.getValue(GameButton.JUMP).center + Offset(-100f, -50f) - after.getValue(GameButton.JUMP).center).getDistance() < 0.01f)
        assertEquals(before - GameButton.JUMP, after - GameButton.JUMP)
    }

    @Test
    fun `un pulsante non esce dallo schermo`() {
        val chosen = phone.move(emptyMap(), GameButton.LEFT, Offset(-5000f, 5000f))
        assertInside(phone.areas(chosen).getValue(GameButton.LEFT), phone)
    }

    @Test
    fun `le posizioni scelte valgono anche su uno schermo di altra misura`() {
        val chosen = phone.move(emptyMap(), GameButton.JUMP, Offset(5000f, 5000f))
        val small = ButtonLayout(400f, 300f, 1f)
        assertInside(small.areas(chosen).getValue(GameButton.JUMP), small)
    }

    private fun assertInside(area: ButtonArea, layout: ButtonLayout) {
        val tolerance = 0.01f
        assertTrue(area.center.x >= area.radius - tolerance && area.center.x <= layout.width - area.radius + tolerance)
        assertTrue(area.center.y >= area.radius - tolerance && area.center.y <= layout.height - area.radius + tolerance)
    }
}
