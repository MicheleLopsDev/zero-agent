package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.Agent
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.GameInput
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.Room
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.RoomPlan
import io.github.michelelopsdev.zeroagent.core.Side
import io.github.michelelopsdev.zeroagent.core.TrapKind
import io.github.michelelopsdev.zeroagent.core.Tuning
import io.github.michelelopsdev.zeroagent.core.finalRoom
import io.github.michelelopsdev.zeroagent.core.isAgentCaught
import io.github.michelelopsdev.zeroagent.core.isAgentShocked
import io.github.michelelopsdev.zeroagent.core.isReachableBy
import io.github.michelelopsdev.zeroagent.core.step
import java.util.PriorityQueue
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Percorre le stanze del percorso finale con i movimenti veri di ogni agente, prima vuote e poi con le trappole accese. */
class FinalRunTest {
    private val levels = AgentKind.entries.associateWith { kind -> RoomLibrary.load(kind).last().map(::RoomMap) }

    @Test
    fun `ogni agente ha tre stanze sue, con cabina, punto di partenza e tutte le trappole`() {
        for ((kind, rooms) in levels) {
            val run = rooms.drop(rooms.finalRoom)
            assertEquals(3, run.size)
            assertEquals(listOf(1, 2, 2), run.map { it.electricTraps.size })
            assertTrue(run.none { map -> map.electricTraps.any { it.isHidden } })
            assertEquals(listOf(0, 0, 1), run.map { map -> map.spots.count { it.kind == Cell.CONSOLE } })
            for (map in run) {
                assertTrue(map.checkpoints.any { it.isReachableBy(map.agentAt(Side.LEFT, kind)) }, map.plan.id)
                assertEquals(TrapKind.entries.toSet(), map.traps.map { it.kind }.toSet(), map.plan.id)
            }
        }
        assertEquals(6, levels.values.flatMap { it.takeLast(3) }.distinctBy { it.plan.id }.size)
    }

    @Test
    fun `con i poteri si arriva in fondo, senza no`() = forEachRoom { map, kind, isLast ->
        val start = startRoom(map, kind, isLast)
        assertTrue(explore(start, powerMoves(kind)).values.any { it.isAtEnd }, "${map.plan.id}: non si arriva in fondo")
        assertTrue(explore(start, emptyList()).values.none { it.isAtEnd }, "${map.plan.id}: i poteri non servono")
    }

    @Test
    fun `senza batteria si torna sempre a un punto dove ricaricarsi, o si cade`() = forEachRoom { map, kind, isLast ->
        for (room in explore(startRoom(map, kind, isLast), powerMoves(kind)).values) {
            val hasWayOut = explore(room, emptyList(), stopAt = { it.isSafe }).values.any { it.isSafe }
            assertTrue(hasWayOut, "${map.plan.id}: bloccato in ${room.agent.x}, ${room.agent.y}")
        }
    }

    @Test
    fun `con le trappole accese si può vincere senza errori e con molto tempo di scarto`() {
        for ((kind, rooms) in levels) {
            var game = startRun(rooms, kind)
            while (game.state.phase != Phase.WON) game = assertNotNull(crossRoom(game, rooms, kind), "$kind: stanza ${game.state.roomIndex} impossibile")
            assertTrue(game.state.secondsLeft in 40..80, "$kind: ne avanzano ${game.state.secondsLeft}")
        }
    }

    private fun forEachRoom(check: (RoomMap, AgentKind, isLast: Boolean) -> Unit) {
        for ((kind, rooms) in levels) for (map in rooms.drop(rooms.finalRoom)) check(map, kind, map === rooms.last())
    }

    private fun startRoom(map: RoomMap, kind: AgentKind, isLast: Boolean) =
        Room(map, if (isLast) emptySet() else setOf(Side.RIGHT), map.agentAt(Side.LEFT, kind), robots = emptyList())

    private val Room.isAtEnd: Boolean
        get() = agent.x > RoomPlan.COLUMNS - 1f || map.spots.any { it.isReachableBy(agent) }

    /** Da qui si può andare avanti anche con la batteria scarica: cadere riporta a un punto di ripresa. */
    private val Room.isSafe: Boolean
        get() = isAtEnd || isAgentCaught || map.checkpoints.any { it.isReachableBy(agent) }

    /** Tutte le posizioni che si raggiungono con i movimenti normali e con i [powers], comprese le cadute. */
    private fun explore(start: Room, powers: List<Move>, stopAt: (Room) -> Boolean = { it.isAtEnd }): Map<String, Room> {
        val found = mutableMapOf(start.agent.key to start)
        val toVisit = ArrayDeque(listOf(start))
        while (toVisit.isNotEmpty()) {
            val room = toVisit.removeFirst()
            if (stopAt(room)) return found
            if (room.isAgentCaught) continue
            for (move in MOVES + powers) {
                val next = perform(room, move, hasEnergy = move in powers).first
                if (next.isAgentShocked) continue
                if (found.putIfAbsent(next.agent.key, next) == null) toVisit += next
            }
        }
        return found.filterValues { !it.isAgentCaught }
    }

    /** Esegue la mossa e aspetta che l'agente sia fermo. Dà anche i passi impiegati. */
    private fun perform(start: Room, move: Move, hasEnergy: Boolean): Pair<Room, Int> {
        var room = start.step(GameInput())
        for (step in 0 until MAX_STEPS) {
            if ((step >= move.steps && room.agent.isStill) || room.isAgentCaught || room.isAgentShocked || room.agent.x > RoomPlan.COLUMNS - 1f) return room to step + 1
            room = room.step(move.inputAt(step), hasEnergy)
        }
        error("La mossa $move non finisce mai")
    }

    /** Cerca una strada fino alla stanza dopo, o alla vittoria, senza farsi mai prendere. */
    private fun crossRoom(start: Game, rooms: List<RoomMap>, kind: AgentKind): Game? {
        val roomIndex = start.state.roomIndex
        val stepsToEnd = stepsToEnd(startRoom(rooms[roomIndex], kind, isLast = roomIndex == rooms.lastIndex), powerMoves(kind))
        val tried = mutableSetOf<Any>()
        val toTry = PriorityQueue<Pair<Float, Game>>(compareBy { it.first }).apply { add(0f to start) }
        while (toTry.isNotEmpty()) {
            val state = toTry.poll().second.state
            if (state.roomIndex != roomIndex || state.phase == Phase.WON) return Game(rooms, state)
            val steps = checkNotNull(start.state.finalRun).stepsLeft - checkNotNull(state.finalRun).stepsLeft
            if (!tried.add(Triple(state.room.agent.key, state.energy, steps / 15))) continue
            for (move in MOVES + powerMoves(kind) + WAIT + SEARCH) {
                val game = Game(rooms, state).apply { perform(move) }
                val isDone = game.state.roomIndex != roomIndex || game.state.phase == Phase.WON
                if (game.state.phase != Phase.PLAYING && !isDone || game.state.room.stunSeconds > 0f) continue
                val left = if (isDone) 0 else stepsToEnd.near(game.state.room.agent) ?: continue
                val searched = game.state.searchSeconds.values.sum() * Game.STEPS_PER_SECOND
                toTry += steps + move.steps + 1.3f * left - 1.2f * searched to game
            }
        }
        return null
    }

    private fun Game.perform(move: Move) {
        val roomIndex = state.roomIndex
        step(GameInput())
        for (step in 0 until MAX_STEPS) {
            if ((step >= move.steps && state.room.agent.isStill) || state.phase != Phase.PLAYING || state.room.stunSeconds > 0f || state.roomIndex != roomIndex) return
            step(move.inputAt(step))
        }
    }

    /** Quanti passi mancano alla fine da ogni posizione della stanza vuota. */
    private fun stepsToEnd(start: Room, powers: List<Move>): Map<String, Int> {
        val previous = mutableMapOf<String, MutableMap<String, Int>>()
        val rooms = explore(start, powers, stopAt = { false })
        for ((key, room) in rooms) if (!room.isAtEnd) for (move in MOVES + powers) {
            val (next, steps) = perform(room, move, hasEnergy = true)
            if (next.isAgentShocked) continue
            previous.getOrPut(next.agent.key) { mutableMapOf() }.merge(key, steps, ::minOf)
        }
        val best = rooms.filterValues { it.isAtEnd }.mapValues { 0 }.toMutableMap()
        val toVisit = PriorityQueue<Pair<Int, String>>(compareBy { it.first }).apply { best.keys.forEach { add(0 to it) } }
        while (toVisit.isNotEmpty()) {
            val (steps, key) = toVisit.poll()
            for ((before, cost) in previous[key].orEmpty()) {
                if (steps + cost >= (best[before] ?: Int.MAX_VALUE)) continue
                best[before] = steps + cost
                toVisit += steps + cost to before
            }
        }
        return best
    }

    private fun Map<String, Int>.near(agent: Agent): Int? =
        (0..8).firstNotNullOfOrNull { distance -> this[agent.keyAt(-distance)] ?: this[agent.keyAt(distance)] }

    private fun startRun(rooms: List<RoomMap>, kind: AgentKind): Game {
        val state = Game(rooms, seed = 1, kind, level = 4).state
        val game = Game(rooms, state.copy(cipher = state.cipher.copy(solvedRings = Tuning.FRAGMENTS)))
        game.chooseRoom(rooms.finalRoom)
        while (game.state.finalRun == null) game.step(GameInput())
        return game
    }

    private val Agent.isStill: Boolean
        get() = onGround || (isHanging && climbSeconds == 0f)

    /** Due posizioni a meno di un quarto di casella contano come una sola. */
    private val Agent.key: String
        get() = keyAt(0)

    private fun Agent.keyAt(shift: Int) = "${(x * 4).roundToInt() + shift} $y $ledge"

    private data class Move(
        val steps: Int,
        val direction: Int = 0,
        val vertical: Int = 0,
        val jumpAt: Int? = null,
        val secondJumpAt: Int? = null,
        val isJumpHeld: Boolean = false,
        val isSearch: Boolean = false,
    ) {
        fun inputAt(step: Int): GameInput {
            if (step >= steps) return GameInput()
            val isJump = jumpAt != null && (step == jumpAt || step == secondJumpAt || isJumpHeld)
            return GameInput(direction, vertical, isJump, isSearch)
        }
    }

    private companion object {
        const val MAX_STEPS = 400
        val WAIT = Move(steps = 10)
        val SEARCH = Move(steps = 20, isSearch = true)
        val MOVES = listOf(-1, 1).flatMap { direction ->
            listOf(4, 12).map { Move(it, direction) } +
                listOf(16, 24, 32, 45).map { Move(it, direction, jumpAt = 0) } + Move(30, direction, jumpAt = 6)
        } + Move(steps = 4, vertical = -1)
        val SOMERSAULTS = listOf(-1, 1).flatMap { direction ->
            listOf(8, 14, 22, 30).flatMap { second -> listOf(40, 60).map { Move(it, direction, jumpAt = 0, secondJumpAt = second) } }
        }
        val DASHES = listOf(-1, 1).flatMap { direction -> listOf(30, 45, 60).map { Move(it, direction, jumpAt = 0, isJumpHeld = true) } }

        fun powerMoves(kind: AgentKind) = if (kind == AgentKind.ZERO) SOMERSAULTS else DASHES
    }
}
