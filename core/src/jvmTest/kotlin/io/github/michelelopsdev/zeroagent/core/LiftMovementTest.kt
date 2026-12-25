package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LiftMovementTest {
    private val wait = GameInput()
    private val right = GameInput(horizontal = 1)
    private val jump = GameInput(jump = true)

    /** Un montacarichi tra il pavimento e un piano 8 caselle più in alto, con una piattaforma a metà strada sulla destra. */
    private val shaft = room(9 to "=====eee======", 13 to "........======", 17 to "=====EEE" + "=".repeat(22))
        .let { it.copy(agent = Agent(x = 7.5f, y = 17f)) }
    private val riding = shaft.step(GameInput(vertical = -1))

    @Test
    fun `mentre sale si cammina, ma non oltre le pareti del pozzo`() {
        val steps = riding.play(right, 10)
        assertTrue(steps.last().agent.x > riding.agent.x + 0.5f)
        assertTrue(steps.all { it.agent.y == it.lifts.single().y })
        assertTrue(steps.last().agent.y < riding.agent.y)
    }

    @Test
    fun `a metà strada si può scendere su una piattaforma, e il montacarichi arriva da solo`() {
        val steps = riding.play(wait, 45).last().play(right, 60)
        assertEquals(13f, steps.last { it.agent.x in 9.5f..14f && it.agent.onGround }.agent.y)
        assertEquals(9f, steps.last().play(wait, 60).last().lifts.single().y)
    }

    @Test
    fun `si salta dal montacarichi in salita e ci si ricade sopra`() {
        val steps = riding.play(wait, 5).last().play(jump, 90)
        assertTrue(steps.any { !it.agent.onGround })
        assertTrue(steps.all { it.agent.y <= it.lifts.single().y })
        assertEquals(steps.last().lifts.single().y, steps.last().agent.y)
        assertTrue(steps.last().agent.onGround)
    }

    @Test
    fun `si salta anche mentre scende`() {
        val top = riding.play(wait, 150).last()
        assertEquals(9f, top.agent.y)
        val steps = top.step(GameInput(vertical = 1)).play(wait, 10).last().play(jump, 200)
        assertTrue(steps.any { !it.agent.onGround })
        assertEquals(17f, steps.last().agent.y)
    }

    @Test
    fun `chi sporge dal montacarichi viene scostato, non fermato, dalle piattaforme`() {
        val edge = shaft.copy(agent = shaft.agent.copy(x = 8.95f)).step(GameInput(vertical = -1)).play(wait, 150).last()
        assertEquals(9f, edge.agent.y)
        assertEquals(8.7f, edge.agent.x, 0.02f)
    }

    @Test
    fun `un montacarichi che scende non schiaccia chi è sotto, aspetta che si sposti`() {
        val lift = shaft.lifts.single()
        val above = lift.copy(y = 14f, target = 17)
        val floor = shaft.copy(lifts = listOf(above), agent = Agent(x = 8.9f, y = 17f, ledge = Ledge(9, 15, 1)))
        val stuck = floor.moveLifts().play(wait, 0).last()
        assertTrue(stuck.lifts.single().y in 14f..15.2f)
        val waiting = generateSequence(floor) { it.moveLifts() }.take(120).last()
        assertTrue(waiting.lifts.single().y <= 14.3f)
        assertFalse(waiting.lifts.single().box.overlaps(waiting.agent.box))
        val away = waiting.copy(agent = Agent(x = 20f, y = 17f))
        assertEquals(17f, generateSequence(away) { it.moveLifts() }.take(120).last().lifts.single().y)
    }

    private fun Room.play(input: GameInput, steps: Int) = generateSequence(this) { it.step(input) }.take(steps + 1).toList()
}
