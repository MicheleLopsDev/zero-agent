package io.github.michelelopsdev.zeroagent

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RoomViewportTest {
    @Test
    fun `su un telefono largo restano due fasce uguali ai lati`() {
        assertEquals(RoomViewport(left = 240, top = 0, cell = 60), RoomViewport.fit(2400, 1080))
        assertEquals(RoomViewport(left = 0, top = 0, cell = 60), RoomViewport.fit(1920, 1080))
    }

    @Test
    fun `su ogni schermo la stanza è intera e centrata`() {
        for ((width, height) in listOf(2048 to 1536, 1600 to 720, 2208 to 1840, 1080 to 2400, 1001 to 777)) {
            val viewport = RoomViewport.fit(width, height)
            assertTrue(viewport.left >= 0 && viewport.top >= 0, "$width x $height")
            assertTrue(width - viewport.width - viewport.left * 2 in 0..1, "$width x $height")
            assertTrue(height - viewport.height - viewport.top * 2 in 0..1, "$width x $height")
        }
    }
}
