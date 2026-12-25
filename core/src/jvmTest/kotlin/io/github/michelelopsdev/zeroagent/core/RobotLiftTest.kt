package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** I robot e i montacarichi. Al piano alto c'è un pavimento con il montacarichi in mezzo; in basso si fa la stessa cosa. */
class RobotLiftTest {
    private val room = room(8 to "...R", 9 to "======EEE=======", 17 to "======eee" + "=".repeat(21)).withAgentAt(28f, 17f)
    private val down = GameInput(vertical = 1)

    @Test
    fun `il robot attraversa il montacarichi fermo al suo piano e usa tutto il pavimento`() {
        val places = room.play(20 * Game.STEPS_PER_SECOND).map { it.robot.x }
        assertTrue(places.min() < 2f)
        assertTrue(places.max() > 16f)
    }

    @Test
    fun `se il montacarichi non c'è, si ferma al bordo e non cade`() {
        val away = room.copy(lifts = room.lifts.map { it.copy(y = 17f, target = 17) })
        for (step in away.play(20 * Game.STEPS_PER_SECOND)) {
            assertTrue(step.robot.x < 7f)
            assertEquals(9f, step.robot.floor.y)
        }
    }

    @Test
    fun `sul montacarichi va avanti e indietro, e scende all'altro piano`() {
        val aboard = room.play(20 * Game.STEPS_PER_SECOND).first { it.robot.x > 8f }
        val leaving = aboard.copy(lifts = aboard.lifts.map { it.copy(target = 17) })
        val ride = leaving.play(110)
        assertTrue(ride.all { it.robot.x in 7f..10f && it.robot.floor.y == it.lifts.single().y })
        assertEquals(setOf(-1, 1), ride.map { it.robot.facing }.toSet())
        val below = ride.last().withAgentAt(5f, 9f).play(10 * Game.STEPS_PER_SECOND)
        assertEquals(17f, below.last().robot.floor.y)
        assertTrue(below.any { it.robot.x !in 7f..10f })
    }

    @Test
    fun `chi è sul montacarichi fermo al piano del robot si vede, quando se ne va no`() {
        val near = room.withAgentAt(8f, 9f).copy(calmSeconds = 0f)
        assertTrue(near.play(60).any { it.robot.mode == RobotMode.WARNING })
        val ride = generateSequence(near.step(down)) { it.step(GameInput()) }.take(200).toList()
        assertFalse(ride.any { it.isAgentCaught })
    }

    @Test
    fun `il terminale riporta il montacarichi al suo posto, con il robot che c'è sopra`() {
        val map = room(8 to "...R", 9 to "======EEE=======", 16 to "............T", 17 to "======eee" + "=".repeat(21)).map
        val start = Game(listOf(map, map), seed = 1).state
        val below = Room(map, emptySet(), Agent(13f, 17f)).let { room ->
            val lift = room.lifts.single().copy(y = 17f, target = 17)
            room.copy(lifts = listOf(lift), robots = listOf(room.robot.copy(x = 8.5f, floor = lift.floor)))
        }
        val unlocked = unlockTerminal(start.copy(room = below, roomIndex = 0), SpotId(0, map.spots.single()))
        assertEquals(9f, unlocked.room.robot.floor.y)
    }

    @Test
    fun `davanti alla porta dell'ascensore i robot non arrivano`() {
        val guarded = room(16 to "........R").withAgentAt(1.5f, 17f).copy(calmSeconds = 0f)
        val hasDoor = guarded.map.plan.cellAt(0, 16) == Cell.DOOR
        assertTrue(hasDoor)
        assertTrue(guarded.play(20 * Game.STEPS_PER_SECOND).none { it.isAgentCaught || it.robot.x < 3.4f })
    }

    private val Room.robot get() = robots.single()
    private fun Room.withAgentAt(x: Float, y: Float) = copy(agent = Agent(x, y))
    private fun Room.play(steps: Int) = generateSequence(this) { it.step(GameInput()) }.take(steps + 1).toList()
}
