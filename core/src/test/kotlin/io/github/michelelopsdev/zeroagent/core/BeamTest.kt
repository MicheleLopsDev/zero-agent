package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BeamTest {
    private val room = room(16 to "...............L")
    private val Room.beamer get() = robots.single()

    /** Il primo istante in cui il raggio è acceso, verso destra. */
    private val firing = generateSequence(room) { it.step(GameInput()) }.first { it.beamer.beam != null }
    private val inFront = Agent(firing.beamer.x + 4f, 17f)

    @Test
    fun `cammina, si ferma a caricare, spara e riparte`() {
        val steps = generateSequence(room) { it.step(GameInput()) }.take(5 * Game.STEPS_PER_SECOND).toList()
        val seconds = { mode: RobotMode -> steps.takeWhile { it.beamer.mode != mode }.size / Game.STEPS_PER_SECOND.toFloat() }
        assertEquals(Tuning.BEAM_PAUSE_SECONDS, seconds(RobotMode.WARNING), 0.05f)
        assertEquals(Tuning.BEAM_PAUSE_SECONDS + Tuning.BEAM_CHARGE_SECONDS, seconds(RobotMode.FIRING), 0.05f)
        assertEquals(1, steps.filter { it.beamer.mode != RobotMode.PATROL }.distinctBy { it.beamer.x }.size)
        assertEquals(RobotMode.PATROL, steps.last().beamer.mode)
    }

    @Test
    fun `il raggio prende chi gli sta davanti, non chi è dietro, lontano o in salto`() {
        assertTrue(firing.copy(agent = inFront).isAgentCaught)
        assertFalse(firing.copy(agent = Agent(firing.beamer.x - 2f, 17f)).isAgentCaught)
        assertFalse(firing.copy(agent = Agent(firing.beamer.x + Tuning.BEAM_REACH + 1f, 17f)).isAgentCaught)
        assertFalse(firing.copy(agent = inFront.copy(y = 16f, onGround = false)).isAgentCaught)
    }

    @Test
    fun `saltando al momento giusto si evita tutta la scarica, anche con il soffitto basso`() {
        val corridor = room(13 to "=".repeat(30))
        for (map in listOf(room.map, corridor.map)) {
            val charging = firing.copy(map = map, agent = inFront, robots = listOf(firing.beamer.copy(mode = RobotMode.WARNING, seconds = 0f)))
            val goodMoments = (0..Game.STEPS_PER_SECOND).count { wait ->
                val steps = generateSequence(charging.after(wait)) { it.step(GameInput(jump = true)) }.takeWhile { it.beamer.mode != RobotMode.PATROL }
                steps.none { it.isAgentCaught }
            }
            assertTrue(goodMoments >= 7, "Solo $goodMoments istanti buoni per saltare")
        }
    }

    @Test
    fun `chi è invisibile non è preso né dal contatto né dal raggio`() {
        val invisible = inFront.copy(kind = AgentKind.X, invisibleSeconds = 3f)
        assertFalse(firing.copy(agent = invisible).isAgentCaught)
        assertFalse(room.copy(agent = invisible.copy(x = room.beamer.x)).isAgentCaught)
    }

    @Test
    fun `il raggio si spegne con la pistola, lo scudo e il terminale`() {
        val hit = firing.copy(agent = inFront.copy(facing = -1)).shoot(offSeconds = 5f)
        assertNull(hit.beamer.beam)
        assertFalse(hit.isAgentCaught)
        assertNull(firing.copy(agent = inFront).pushRobotsBack().beamer.beam)
        assertFalse(firing.copy(agent = inFront, robotStopSeconds = 1f).isAgentCaught)
    }

    @Test
    fun `non insegue nessuno`() {
        val near = room.copy(agent = Agent(room.beamer.x + 3f, 17f), calmSeconds = 0f)
        assertEquals(room.after(60).beamer, near.after(60).beamer)
    }

    @Test
    fun `il raggio non esce dalla piattaforma`() {
        val short = room(13 to "....========..", 12 to ".........L")
        val beam = assertNotNull(generateSequence(short) { it.step(GameInput()) }.firstNotNullOf { it.beamer.beam })
        assertTrue(beam.left >= 5f && beam.right <= 13f)
    }
}
