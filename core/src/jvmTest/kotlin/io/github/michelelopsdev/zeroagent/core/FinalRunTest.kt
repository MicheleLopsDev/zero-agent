package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FinalRunTest {
    private val first = room(4 to ".V", 16 to "P.....R.......................").map
    private val last = room(4 to ".V", 13 to "=====", 16 to "P....X", 17 to "============ooo======.========").map
    private val beamRoom = room(4 to ".V", 16 to "P............................<").map
    private val wait = GameInput()
    private val right = GameInput(horizontal = 1)

    @Test
    fun `il percorso ha il suo cronometro e quello del livello resta fermo`() {
        val game = run(first, last)
        val levelSteps = game.state.stepsLeft
        assertEquals(Tuning.RUN_SECONDS, game.state.secondsLeft)
        repeat(Game.STEPS_PER_SECOND) { game.step(wait) }
        assertEquals(Tuning.RUN_SECONDS - 1, game.state.secondsLeft)
        assertEquals(levelSteps, game.state.stepsLeft)
    }

    @Test
    fun `si entra con la batteria piena, senza bonus e senza poter tornare indietro`() {
        val state = run(first, last).state
        assertEquals(Tuning.MAX_ENERGY, state.energy)
        assertNull(state.bonus)
        assertEquals(setOf(Side.RIGHT), state.room.openSides)
    }

    @Test
    fun `uscendo a destra si passa alla stanza dopo, con lo stesso cronometro`() {
        val game = run(first.withoutTraps(), last)
        game.runUntil(right) { it.finalRun?.roomNumber == 1 }
        assertEquals(Phase.PLAYING, game.state.phase)
        assertTrue(game.state.secondsLeft < Tuning.RUN_SECONDS)
        assertEquals(emptySet(), game.state.room.openSides)
    }

    @Test
    fun `una trappola avvisa, scatta e torna a riposo`() {
        val game = run(first, last)
        game.runUntil(wait) { it.room.traps.isNotEmpty() }
        assertTrue(game.state.room.robots.single().isOff)
        game.runUntil(wait) { !it.room.robots.single().isOff }
        assertFalse(game.state.room.traps.single().isWarning)
    }

    @Test
    fun `un errore costa 10 secondi e riporta all'ultimo punto di ripresa`() {
        val game = run(beamRoom, last)
        val start = game.state.room.agent
        game.runUntil(wait) { it.phase == Phase.CAUGHT }
        assertTrue(game.state.room.isHitByTrap)
        assertEquals(-Tuning.RUN_PENALTY_SECONDS, game.state.timeChange)
        game.runUntil(wait) { it.phase == Phase.PLAYING }
        assertEquals(start.x, game.state.room.agent.x)
        assertEquals(emptyList(), game.state.room.traps)
    }

    @Test
    fun `appena ripartiti si è protetti per un attimo`() {
        val game = run(beamRoom, last)
        game.runUntil(wait) { it.phase == Phase.CAUGHT }
        game.runUntil(wait) { it.phase == Phase.PLAYING }
        val beam = Trap(index = 0, seconds = Tuning.TRAP_WARNING_SECONDS)
        assertFalse(game.state.room.copy(traps = listOf(beam)).isAgentCaught)
        repeat((Tuning.RUN_SAFE_SECONDS * Game.STEPS_PER_SECOND).toInt() + 1) { game.step(wait) }
        assertEquals(0f, game.state.room.safeSeconds)
    }

    @Test
    fun `una scossa costa 10 secondi e lascia sul posto`() {
        val game = run(room(4 to ".V", 16 to "P....Z........................").map, last)
        game.runUntil(right) { it.room.stunSeconds > 0f }
        assertEquals(Phase.PLAYING, game.state.phase)
        assertEquals(-Tuning.RUN_PENALTY_SECONDS, game.state.timeChange)
        assertTrue(game.state.room.agent.x > 5f)
    }

    @Test
    fun `il raggio delle trappole colpisce anche chi è invisibile`() {
        val trap = Trap(index = 0, seconds = Tuning.TRAP_WARNING_SECONDS)
        val agent = beamRoom.agentAt(Side.LEFT, AgentKind.X).copy(invisibleSeconds = 3f)
        assertTrue(Room(beamRoom, emptySet(), agent, traps = listOf(trap)).isAgentCaught)
    }

    @Test
    fun `una botola aperta non regge`() {
        val trapdoor = last.traps.indexOfFirst { it.kind == TrapKind.TRAPDOOR }
        val agent = Agent(x = last.traps[trapdoor].from + 1.5f, y = last.traps[trapdoor].y)
        fun fallen(trap: Trap): Boolean {
            var room = Room(last, emptySet(), agent, traps = listOf(trap))
            repeat(20) { room = room.step(GameInput()) }
            return room.agent.y > agent.y
        }
        assertFalse(fallen(Trap(trapdoor)))
        assertTrue(fallen(Trap(trapdoor, seconds = Tuning.TRAP_WARNING_SECONDS)))
    }

    @Test
    fun `a tempo scaduto si ritenta il solo percorso, con le trappole in un altro ordine`() {
        val game = run(first, last)
        val levelSteps = game.state.stepsLeft
        val seed = game.state.finalRun?.seed
        game.runUntil(wait) { it.phase == Phase.TIME_OVER }
        assertTrue(game.state.isRunLost)
        game.retryRun()
        assertEquals(Phase.PLAYING, game.state.phase)
        assertEquals(Tuning.RUN_SECONDS, game.state.secondsLeft)
        assertEquals(levelSteps, game.state.stepsLeft)
        assertNotEquals(seed, assertNotNull(game.state.finalRun).seed)
    }

    private fun run(vararg maps: RoomMap): Game {
        val rooms = List(6) { room(16 to "..MMMMM......T......T").map } + maps
        val state = Game(rooms, seed = 1).state
        val game = Game(rooms, state.copy(cipher = state.cipher.copy(solvedRings = Tuning.FRAGMENTS), bonus = Bonus.SHIELD, energy = 0))
        game.chooseRoom(rooms.finalRoom)
        game.runUntil(wait) { it.phase == Phase.PLAYING }
        return game
    }

    private fun RoomMap.withoutTraps() = room(4 to ".V", 16 to "P").map

    private fun Game.runUntil(input: GameInput, condition: (GameState) -> Boolean) {
        repeat(200 * Game.STEPS_PER_SECOND) { if (!condition(state)) step(input) }
        check(condition(state)) { "Non succede mai" }
    }
}
