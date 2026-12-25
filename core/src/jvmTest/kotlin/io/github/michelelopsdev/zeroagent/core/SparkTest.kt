package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SparkTest {
    private val room = room(16 to "...............F")
    private val Room.sparker get() = robots.single()

    /** L'agente è davanti, a [distance] caselle dal robot. */
    private fun near(distance: Float) = room.copy(agent = Agent(room.sparker.x + distance, 17f))
    private fun Room.untilMode(mode: RobotMode) = generateSequence(this) { it.step(GameInput()) }.take(120).first { it.sparker.mode == mode }

    @Test
    fun `da lontano cammina, da vicino si ferma, si illumina e scarica`() {
        assertEquals(RobotMode.PATROL, near(8f).step(GameInput()).sparker.mode)
        val steps = generateSequence(near(2f)) { it.step(GameInput()) }.take(120).toList()
        val warned = steps.count { it.sparker.mode == RobotMode.WARNING } / Game.STEPS_PER_SECOND.toFloat()
        assertEquals(Tuning.SPARK_CHARGE_SECONDS, warned, 0.05f)
        assertTrue(steps.first { it.sparker.mode != RobotMode.PATROL }.sparker.mode == RobotMode.WARNING)
        assertTrue(steps.any { it.isAgentShocked })
        assertTrue(steps.takeWhile { !it.isAgentShocked }.none { it.isAgentCaught })
    }

    @Test
    fun `durante l'avviso si fa in tempo ad allontanarsi`() {
        val steps = generateSequence(near(2f)) { it.step(GameInput(horizontal = 1)) }.take(60)
        assertTrue(steps.none { it.isAgentShocked })
    }

    @Test
    fun `dopo la scarica resta scarico per 2 secondi`() {
        val rested = near(2.4f).untilMode(RobotMode.FIRING).untilMode(RobotMode.PATROL)
        val next = generateSequence(rested) { it.copy(agent = Agent(it.sparker.x + it.sparker.facing * 2f, 17f)).step(GameInput()) }
        val seconds = next.takeWhile { it.sparker.mode == RobotMode.PATROL }.count() / Game.STEPS_PER_SECOND.toFloat()
        assertEquals(Tuning.SPARK_REST_SECONDS, seconds, 0.05f)
    }

    @Test
    fun `non scarica su chi è invisibile o gli sta dietro, e la scarica si salta`() {
        val invisible = Agent(room.sparker.x + 2f, 17f, AgentKind.X, invisibleSeconds = 3f)
        assertEquals(RobotMode.PATROL, room.copy(agent = invisible).step(GameInput()).sparker.mode)
        assertEquals(RobotMode.PATROL, near(-2f).step(GameInput()).sparker.mode)
        val firing = near(2f).untilMode(RobotMode.FIRING)
        assertTrue(firing.isAgentShocked)
        assertFalse(firing.copy(agent = invisible).isAgentShocked)
        assertFalse(firing.copy(agent = firing.agent.copy(y = 16f, onGround = false)).isAgentShocked)
    }

    @Test
    fun `si spegne con la pistola e con il terminale, e toccarlo costa una cattura`() {
        val firing = near(2f).untilMode(RobotMode.FIRING)
        assertNull(firing.sparker.turnedOff(3f).beam)
        assertFalse(firing.copy(robotStopSeconds = 5f).isAgentShocked)
        assertTrue(near(0f).isAgentCaught)
    }
}
