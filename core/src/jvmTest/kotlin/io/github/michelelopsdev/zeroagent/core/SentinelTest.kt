package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SentinelTest {
    private val room = room(16 to "...............S").copy(calmSeconds = 0f)
    private val Room.sentinel get() = robots.single()
    private val post = room.sentinel.x

    @Test
    fun `di guardia resta ferma e si gira a intervalli`() {
        val far = room.copy(agent = room.agent.copy(x = 1.5f))
        assertEquals(1, far.after(170).sentinel.facing)
        assertEquals(-1, far.after(190).sentinel.facing)
        assertEquals(1, far.after(370).sentinel.facing)
        assertEquals(post, far.after(370).sentinel.x)
    }

    @Test
    fun `se vede l'agente lo insegue, poi torna al suo posto`() {
        val seen = room.copy(agent = room.agent.copy(x = post + 4.5f)).after(60)
        assertEquals(RobotMode.CHASE, seen.sentinel.mode)
        assertTrue(seen.sentinel.x > post)

        val escaped = seen.copy(agent = seen.agent.copy(x = 1.5f)).after(600)
        assertEquals(RobotMode.PATROL, escaped.sentinel.mode)
        assertEquals(post, escaped.sentinel.x)
    }

    private fun Room.after(steps: Int) = (1..steps).fold(this) { room, _ -> room.step(GameInput()) }
}
