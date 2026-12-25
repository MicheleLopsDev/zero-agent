package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ElectricTrapTest {
    private val room = room(16 to "..........ZZ........z")
    private val right = GameInput(horizontal = 1)

    /** Una partita già dentro la stanza, con l'agente sulla prima trappola. */
    private fun shockedGame(change: GameState.() -> GameState = { this }): Game {
        val state = Game(listOf(room.map, room.map), seed = 1).state
        return Game(listOf(room.map, room.map), state.copy(phase = Phase.PLAYING, visitedRooms = setOf(0), room = room.copy(agent = Agent(12f, 17f))).change())
    }

    @Test
    fun `le caselle vicine sono una trappola sola`() {
        assertEquals(listOf(ElectricTrap(11, 16, 2, isHidden = false), ElectricTrap(21, 16, 1, isHidden = true)), room.map.electricTraps)
    }

    @Test
    fun `chi corre prende la scossa, chi salta in tempo no, anche con il soffitto basso`() {
        val near = room.copy(agent = Agent(9f, 17f))
        assertTrue(generateSequence(near) { it.step(right) }.take(60).any { it.isAgentShocked })

        val low = room(13 to "=".repeat(30), 16 to "..........Z").copy(agent = Agent(8f, 17f))
        for ((map, wanted) in listOf(near to 12, low to 5)) {
            val goodMoments = (0..40).count { wait ->
                val steps = generateSequence(0 to map) { (step, now) -> step + 1 to now.step(right.copy(jump = step >= wait)) }.take(70)
                steps.none { it.second.isAgentShocked } && steps.last().second.agent.x > 13f
            }
            assertTrue(goodMoments >= wanted, "Solo $goodMoments istanti buoni per saltare")
        }
    }

    @Test
    fun `la scossa costa 15 secondi e blocca, ma si resta lì e si fa in tempo a scendere`() {
        val game = shockedGame()
        val seconds = game.state.secondsLeft
        game.step(right)
        assertEquals(Notice.SHOCKED, game.state.notice)
        assertEquals(-Tuning.SHOCK_PENALTY_SECONDS, game.state.timeChange)
        assertEquals(Phase.PLAYING, game.state.phase)
        val stopped = game.state.room.agent.x
        repeat(20) { game.step(right) }
        assertEquals(stopped, game.state.room.agent.x, 0.01f)
        repeat(100) { game.step(right) }
        assertTrue(game.state.room.agent.x > 14f)
        assertEquals(seconds - Tuning.SHOCK_PENALTY_SECONDS - 2, game.state.secondsLeft)
        assertEquals(0, game.state.captures)
    }

    @Test
    fun `lo scudo assorbe la scossa e si consuma`() {
        val game = shockedGame { copy(bonus = Bonus.SHIELD) }
        game.step(GameInput())
        assertNull(game.state.bonus)
        assertEquals(Notice.SHIELD_USED, game.state.notice)
        assertEquals(0f, game.state.room.stunSeconds)
    }

    @Test
    fun `l'invisibilità non protegge`() {
        val invisible = Agent(12f, 17f, AgentKind.X, invisibleSeconds = 3f)
        assertTrue(room.copy(agent = invisible).isAgentShocked)
    }

    @Test
    fun `lo scanner e la prima scossa mostrano la trappola nascosta`() {
        val hidden = room.map.electricTraps.last()
        val game = shockedGame { copy(room = room.copy(agent = Agent(5f, 17f)), bonus = Bonus.SCANNER) }
        assertFalse(game.state.isVisible(hidden))
        assertTrue(game.state.isVisible(room.map.electricTraps.first()))
        game.step(GameInput(power = true))
        game.step(GameInput())
        assertTrue(game.state.isVisible(hidden))

        val elsewhere = shockedGame()
        elsewhere.step(GameInput())
        assertFalse(elsewhere.state.isVisible(hidden))

        val shocked = shockedGame { copy(room = room.copy(agent = Agent(21.5f, 17f))) }
        shocked.step(GameInput())
        assertTrue(shocked.state.isVisible(hidden))
    }
}
