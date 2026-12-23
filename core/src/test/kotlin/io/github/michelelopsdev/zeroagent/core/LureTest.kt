package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class LureTest {
    private val room = room(16 to "....................R")
    private fun Room.thrown() = copy(lure = assertNotNull(lureThrown()))

    @Test
    fun `cade cinque caselle avanti, o prima di un muro`() {
        assertEquals(15.5f, assertNotNull(room.copy(agent = Agent(10.5f, 17f)).lureThrown()).x)
        val walled = room(15 to ".............=", 16 to ".............=").copy(agent = Agent(10.5f, 17f))
        assertEquals(13.5f, assertNotNull(walled.lureThrown()).x)
    }

    @Test
    fun `scende al piano di sotto, ma nel vuoto non si lancia`() {
        val balcony = room(9 to "==========").copy(agent = Agent(9.5f, 9f))
        assertEquals(17f, assertNotNull(balcony.lureThrown()).y)
        val nothing = room(9 to "==========", 17 to "").copy(agent = Agent(10.5f, 9f))
        assertEquals(10.5f, assertNotNull(nothing.lureThrown()).x)
        assertNull(nothing.copy(agent = Agent(11.5f, 9f)).lureThrown())
    }

    @Test
    fun `il robot smette di inseguire, la raggiunge e ci resta finché non si spegne`() {
        val chasing = room.copy(agent = Agent(room.robots.single().x + 4f, 17f, facing = 1), calmSeconds = 0f).after(40)
        assertEquals(RobotMode.CHASE, chasing.robots.single().mode)
        val lured = chasing.copy(agent = Agent(12.5f, 17f, facing = -1)).thrown()
        val arrived = lured.after(5 * Game.STEPS_PER_SECOND)
        assertEquals(lured.lure?.x, arrived.robots.single().x)
        assertTrue(arrived.robots.single().mode == RobotMode.PATROL)
        val after = arrived.copy(agent = arrived.agent.copy(x = 1.5f)).after(3 * Game.STEPS_PER_SECOND)
        assertNull(after.lure)
        assertTrue(abs(after.robots.single().x - arrived.robots.single().x) > 1f)
    }

    @Test
    fun `non la sentono i robot degli altri piani, quelli spenti e nessuno finché vola`() {
        val lured = room.copy(agent = Agent(10.5f, 17f)).thrown()
        val lure = assertNotNull(lured.lure)
        val robot = room.robots.single()
        assertFalse(lure.attracts(robot))
        val landed = lure.copy(seconds = Tuning.LURE_SECONDS)
        assertTrue(landed.attracts(robot))
        assertFalse(landed.attracts(robot.turnedOff(3f)))
        assertFalse(landed.attracts(robot.copy(patrol = robot.patrol.copy(y = 9f))))
    }

    @Test
    fun `si usa con POWER, e se non c'è dove lanciarla resta in mano`() {
        val start = Game(listOf(room.map, room.map), seed = 1).state.copy(phase = Phase.PLAYING, room = room, bonus = Bonus.LURE)
        val used = start.usePower(GameInput(power = true)).usePower(GameInput())
        assertNull(used.bonus)
        assertNotNull(used.room.lure)
        assertEquals(start.energy, used.energy)

        val edge = room(9 to "==========", 17 to "").copy(agent = Agent(11.5f, 9f))
        val kept = start.copy(room = edge).usePower(GameInput(power = true)).usePower(GameInput())
        assertEquals(Bonus.LURE, kept.bonus)
        assertEquals(Notice.LURE_USELESS, kept.notice)
    }
}
