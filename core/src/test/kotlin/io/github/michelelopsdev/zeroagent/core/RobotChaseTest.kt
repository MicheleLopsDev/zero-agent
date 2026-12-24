package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RobotChaseTest {
    /** Un robot al centro, rivolto a destra, su un pavimento senza ostacoli. */
    private val room = room(16 to "..............R")
    private val robotX = room.robots.single().x

    @Test
    fun `quando vede l'agente si ferma mezzo secondo, poi lo raggiunge`() {
        val seen = room.withAgentAt(robotX + 4f).after(1)
        assertEquals(RobotMode.WARNING, seen.robot.mode)
        assertEquals(seen.robot.x, seen.after(28).robot.x)
        assertTrue(seen.after(120).isAgentCaught)
    }

    @Test
    fun `chi scappa correndo non viene raggiunto`() {
        val escaping = generateSequence(room.withAgentAt(robotX + 2f)) { it.step(GameInput(horizontal = 1)) }.take(120)
        assertTrue(escaping.any { it.robot.mode == RobotMode.CHASE })
        assertFalse(escaping.any { it.isAgentCaught })
    }

    @Test
    fun `se lo perde lo cerca avanti e indietro lì intorno per 5 secondi, poi torna in ronda`() {
        val chasing = room.withAgentAt(robotX + 4f).after(45)
        assertEquals(RobotMode.CHASE, chasing.robot.mode)
        val steps = generateSequence(chasing.withAgentAt(2f)) { it.step(GameInput()) }.take(420).map { it.robot }.toList()
        val searching = steps.filter { it.mode == RobotMode.SEARCH }
        assertEquals(5f, searching.size * Game.STEP_SECONDS, 0.1f)
        assertTrue(searching.all { it.x in chasing.robot.lastSeenX - 3.1f..chasing.robot.lastSeenX + 3.1f })
        assertEquals(setOf(-1, 1), searching.map { it.facing }.toSet())
        assertEquals(RobotMode.PATROL, steps.last().mode)
    }

    @Test
    fun `non cade mai dalla sua piattaforma`() {
        val platform = room(12 to "..R", 13 to "======")
        val chasing = generateSequence(platform.copy(agent = Agent(x = 6.5f, y = 13f))) { now ->
            // L'agente corre oltre il bordo e cade.
            now.step(GameInput(horizontal = 1))
        }.take(300).toList()
        assertTrue(chasing.any { it.robot.mode == RobotMode.CHASE })
        assertTrue(chasing.all { it.robot.x in it.robot.floor.from..it.robot.floor.to && it.robot.floor.y == 13f })
    }

    @Test
    fun `appena entrati nella stanza i robot non inseguono`() {
        val calm = room.withAgentAt(robotX + 4f).copy(calmSeconds = Tuning.ROBOT_CALM_SECONDS)
        assertEquals(RobotMode.PATROL, calm.after(30).robot.mode)
    }

    @Test
    fun `la pistola spegne il primo robot per 5 secondi, poi riparte in ronda`() {
        val aiming = room(16 to "..........R...R").withAgentAt(5f)
        val hit = aiming.shoot(offSeconds = 5f)
        assertEquals(listOf(true, false), hit.robots.map { it.isOff })
        assertFalse(hit.withAgentAt(hit.robots.first().x).isAgentCaught)
        assertTrue(hit.after(295).robots.first().isOff)
        assertFalse(hit.after(305).robots.first().isOff)
    }

    @Test
    fun `il colpo non passa i muri, non va oltre 8 caselle e segue lo sguardo`() {
        val behindWall = room(15 to "........#", 16 to "........#..R").withAgentAt(5f)
        assertFalse(behindWall.shoot(offSeconds = 5f).robots.single().isOff)
        assertFalse(room.withAgentAt(robotX - 9f).shoot(offSeconds = 5f).robot.isOff)
        assertTrue(room.withAgentAt(robotX - 7f).shoot(offSeconds = 5f).robot.isOff)
        val turned = room.withAgentAt(robotX - 5f).let { it.copy(agent = it.agent.copy(facing = -1)) }
        assertFalse(turned.shoot(offSeconds = 5f).robot.isOff)
    }

    private val Room.robot get() = robots.single()
    private fun Room.withAgentAt(x: Float) = copy(agent = Agent(x = x, y = 17f))
}
