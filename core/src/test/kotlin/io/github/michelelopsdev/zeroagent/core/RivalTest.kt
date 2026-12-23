package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RivalTest {
    private val map = room(16 to "...T....................").map
    private val terminal = map.spots.single()
    private val rival = Rival(terminal, map.serviceDoorFor(terminal))

    @Test
    fun `entra dal lato più lontano, richiude il terminale ed esce`() {
        assertEquals(RoomPlan.COLUMNS - 3.5f, rival.doorX)
        val steps = generateSequence(rival) { it.step(isTerminalGuarded = false) }.toList()
        assertEquals(RivalAction.entries, steps.map { it.action }.distinct())
        assertTrue(steps.last().hasLocked)
        assertEquals(terminal.x + 1.2f, steps.minOf { it.x }, absoluteTolerance = 0.01f)
    }

    @Test
    fun `se Zero resta davanti al terminale rinuncia`() {
        val steps = generateSequence(rival) { it.step(isTerminalGuarded = true) }.toList()
        assertFalse(steps.last().hasLocked)
        val waited = steps.count { it.action == RivalAction.LOCKING } * Game.STEP_SECONDS
        assertEquals(Tuning.RIVAL_PATIENCE_SECONDS, waited, absoluteTolerance = 0.1f)
    }

    @Test
    fun `i robot fermi non catturano, poi ripartono`() {
        val room = room(16 to "..........R", 17 to "=".repeat(30))
        val stopped = room.copy(robotStopSeconds = 1f, agent = room.agent.copy(x = room.robots.single().x))
        assertFalse(stopped.isAgentCaught)
        val later = (1..61).fold(stopped) { now, _ -> now.step(GameInput()) }
        assertTrue(later.isAgentCaught)
    }
}
