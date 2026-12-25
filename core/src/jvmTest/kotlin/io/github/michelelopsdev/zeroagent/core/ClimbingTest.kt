package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ClimbingTest {
    /** Un pavimento e, un piano più su, una piattaforma che comincia alla colonna 11. */
    private val room = room(13 to "..........=====").copy(agent = Agent(x = 9.5f, y = 17f))
    private val right = GameInput(horizontal = 1)

    @Test
    fun `la doppia capriola porta a 3,2 caselle in qualsiasi momento della salita, una volta sola`() {
        for (delay in 1..18) {
            val rising = room.after(1, GameInput(jump = true)).after(delay)
            val steps = rising.step(GameInput(jump = true)).untilLanded()
            assertEquals(3.2f, 17f - steps.minOf { it.agent.y }, 0.25f, "dopo $delay passi")
            val third = rising.step(GameInput(jump = true)).after(5).step(GameInput(jump = true)).untilLanded()
            assertEquals(steps.minOf { it.agent.y }, third.minOf { it.agent.y }, 0.01f)
        }
    }

    @Test
    fun `con la doppia capriola si afferra un bordo alto un piano, con il salto normale no`() {
        assertTrue(room.hang().agent.isHanging)
        assertFalse(room.step(GameInput(horizontal = 1, jump = true)).untilLanded(right).any { it.agent.isHanging })
    }

    @Test
    fun `su si sale, e poi si è in piedi sulla piattaforma`() {
        val climbed = room.hang().after(1, GameInput(vertical = -1)).after(60)
        assertEquals(13f, climbed.agent.y)
        assertTrue(climbed.agent.onGround)
        assertNull(climbed.agent.ledge)
    }

    @Test
    fun `restando sospesi non ci si muove`() {
        val hanging = room.hang()
        assertEquals(hanging.agent.y, hanging.after(600, right).agent.y)
    }

    @Test
    fun `lasciandosi cadere non si riafferra lo stesso bordo`() {
        val dropped = room.hang().step(GameInput(vertical = 1)).untilLanded(right)
        assertTrue(dropped.none { it.agent.isHanging })
        assertNull(dropped.last().step(right).agent.releasedLedge)
    }

    @Test
    fun `saltando ci si stacca dalla parete`() {
        val hanging = room.hang()
        val jumped = hanging.step(GameInput(jump = true)).after(10)
        assertTrue(jumped.agent.x < hanging.agent.x - 0.5f)
        assertTrue(jumped.agent.y < hanging.agent.y)
    }

    @Test
    fun `anche il bordo di un vuoto in fondo alla stanza si afferra, ma solo saltando`() {
        for (kind in AgentKind.entries) {
            val falls = List(20) { room(17 to "=====....======").copy(agent = Agent(x = 4f + it * 0.1f, y = 17f, kind = kind)) }
            assertTrue(falls.none { it.hangsAfter(right) }, "$kind cammina")
            assertTrue(falls.any { it.hangsAfter(GameInput(horizontal = 1, jump = true)) }, "$kind salta")
        }
    }

    /** Se si aggrappa facendo [first] una volta sola e poi continuando verso destra. */
    private fun Room.hangsAfter(first: GameInput): Boolean =
        generateSequence(step(first)) { it.step(right) }.take(100).any { it.agent.isHanging }

    @Test
    fun `un robot non vede chi è sospeso`() {
        val agent = room(16 to "....R").agent.copy(x = 6f)
        val robot = room(16 to "....R").robots.single()
        assertTrue(robot.sees(agent))
        assertFalse(robot.sees(agent.copy(ledge = Ledge(7, 13, 1))))
    }

    private fun Room.hang(): Room =
        step(GameInput(horizontal = 1, jump = true)).after(12, right).step(GameInput(horizontal = 1, jump = true)).after(40, right)

    private fun Room.untilLanded(input: GameInput = GameInput()): List<Room> =
        generateSequence(this) { it.step(input) }.take(300).toList().let { all ->
            val landed = all.indexOfFirst { it.agent.onGround }
            if (landed < 0) all else all.take(landed + 1)
        }
}
