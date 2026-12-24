package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.geometry.Offset
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ControlLayoutTest {
    private val withStick = ControlSettings(hasStick = true)
    private val phone = ControlLayout(width = 870f, height = 390f, unit = 1f, withStick)

    @Test
    fun `all'inizio i comandi non si sovrappongono e stanno nello schermo`() {
        for (layout in listOf(ControlLayout(640f, 360f, 1f, withStick), phone, ControlLayout(1280f, 800f, 1f, withStick))) {
            val all = layout.areas.values.toList()
            assertEquals(4, all.size)
            all.forEach { assertInside(it, layout) }
            for (a in all) for (b in all) if (a !== b) assertTrue((a.center - b.center).getDistance() >= a.radius + b.radius)
        }
    }

    @Test
    fun `i tasti non coprono la stanza su nessuno schermo, nemmeno accanto alla fotocamera`() {
        for ((width, height) in listOf(640 to 360, 870 to 390, 997 to 408, 1280 to 800)) for (camera in listOf(0, 40)) {
            val room = RoomViewport.fit(width, height, ControlLayout.BUTTON_SPACE + camera)
            val layout = ControlLayout(width - camera.toFloat(), height.toFloat(), unit = 1f, ControlSettings())
            for (area in layout.areas.values) assertTrue(area.center.x - area.radius >= room.left + room.width, "$width x $height")
        }
    }

    @Test
    fun `trascinando un comando si sposta solo quello`() {
        val drag = Offset(-100f, -50f)
        val after = phone.copy(settings = phone.move(GameButton.JUMP, drag)).areas
        val distance = phone.areas.getValue(GameButton.JUMP).center + drag - after.getValue(GameButton.JUMP).center
        assertTrue(distance.getDistance() < 0.01f)
        assertEquals(phone.areas - GameButton.JUMP, after - GameButton.JUMP)
    }

    @Test
    fun `un comando non esce dallo schermo, nemmeno se la misura cambia`() {
        val chosen = phone.move(GameButton.STICK, Offset(-5000f, 5000f))
        for (layout in listOf(phone.copy(settings = chosen), ControlLayout(400f, 300f, 1f, chosen))) {
            assertInside(layout.areas.getValue(GameButton.STICK), layout)
        }
    }

    private fun assertInside(area: ButtonArea, layout: ControlLayout) {
        val tolerance = 0.01f
        assertTrue(area.center.x >= area.radius - tolerance && area.center.x <= layout.width - area.radius + tolerance)
        assertTrue(area.center.y >= area.radius - tolerance && area.center.y <= layout.height - area.radius + tolerance)
    }
}
