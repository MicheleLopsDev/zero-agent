package io.github.michelelopsdev.zeroagent.core

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class GameTest {
    /** Quattro stanze con tre mobili vicini all'ingresso, più quella finale con la console. */
    private val rooms = List(4) { room(16 to "MMM").map } + room(16 to "..X").map
    private val run = GameInput(horizontal = 1)
    private val search = GameInput(search = true)

    @Test
    fun `i frammenti sono 12, da 1 a 3 per stanza, uguali con lo stesso seed`() {
        val six = List(6) { room(16 to "MMMMM").map }
        for (seed in 1..200) {
            val fragments = placeFragments(six, Random(seed))
            assertEquals(12, fragments.size)
            assertTrue(fragments.groupBy { it.roomIndex }.values.all { it.size in 1..3 })
        }
        assertEquals(placeFragments(six, Random(7)), placeFragments(six, Random(7)))
        assertNotEquals(placeFragments(six, Random(7)), placeFragments(six, Random(8)))
    }

    @Test
    fun `una ricerca interrotta riprende da dove era`() {
        val game = Game(rooms, seed = 1)
        game.repeat(100, search)
        game.repeat(30, GameInput())
        assertEquals(0, game.state.fragmentsFound)
        game.repeat(85, search)
        assertEquals(1, game.state.fragmentsFound)
        assertEquals(Notice.FRAGMENT_FOUND, game.state.notice)
    }

    @Test
    fun `una cattura toglie un minuto e riporta all'ingresso, senza perdere i frammenti`() {
        val withHole = room(16 to "MMM", 17 to "=====.").map
        val game = Game(listOf(withHole) + rooms.drop(1), seed = 1)
        game.repeat(185, search)
        val before = game.state
        game.stepUntil(run) { it.phase == Phase.CAUGHT }
        game.stepUntil(GameInput()) { it.phase == Phase.PLAYING }
        assertEquals(1, game.state.captures)
        assertEquals(before.fragmentsFound, game.state.fragmentsFound)
        assertEquals(1.5f, game.state.room.agent.x, 0.01f)
        assertTrue(before.secondsLeft - game.state.secondsLeft in 60..66)
    }

    @Test
    fun `a tempo scaduto la partita è persa`() {
        val game = Game(rooms, seed = 1)
        game.stepUntil(GameInput()) { it.phase != Phase.PLAYING }
        assertEquals(Phase.TIME_OVER, game.state.phase)
        assertEquals(0, game.state.score)
    }

    @Test
    fun `senza tutti i frammenti la sala finale resta chiusa`() {
        val game = Game(rooms, seed = 1)
        game.repeat(3000, run)
        assertEquals(3, game.state.roomIndex)
        assertEquals(Notice.DOOR_LOCKED, game.state.notice)
    }

    @Test
    fun `con 12 frammenti si entra nella sala finale e si trasmette`() {
        val game = Game(rooms, seed = 1)
        for (roomIndex in 0..3) {
            repeat(3) { index ->
                game.stepUntil(run) { it.room.agent.x >= 1.5f + index }
                game.stepUntil(search) { it.emptySpots.size == roomIndex * 3 + index + 1 }
            }
            game.stepUntil(run) { it.roomIndex == roomIndex + 1 }
        }
        game.stepUntil(run) { it.reachableSpot != null }
        game.stepUntil(search) { it.phase == Phase.WON }
        assertEquals(1200 + game.state.secondsLeft, game.state.score)
    }

    private fun Game.repeat(steps: Int, input: GameInput) = repeat(steps) { step(input) }

    private fun Game.stepUntil(input: GameInput, isDone: (GameState) -> Boolean) {
        repeat(100_000) {
            if (isDone(state)) return
            step(input)
        }
        error("Non succede mai: ${state.phase}, stanza ${state.roomIndex}, x ${state.room.agent.x}")
    }
}
