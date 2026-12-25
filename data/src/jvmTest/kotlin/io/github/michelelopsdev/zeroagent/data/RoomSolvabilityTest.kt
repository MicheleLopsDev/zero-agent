package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.GameInput
import io.github.michelelopsdev.zeroagent.core.Lift
import io.github.michelelopsdev.zeroagent.core.Room
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.RoomPlan
import io.github.michelelopsdev.zeroagent.core.Side
import io.github.michelelopsdev.zeroagent.core.callLift
import io.github.michelelopsdev.zeroagent.core.callableLift
import io.github.michelelopsdev.zeroagent.core.isAgentCaught
import io.github.michelelopsdev.zeroagent.core.isAgentShocked
import io.github.michelelopsdev.zeroagent.core.isReachableBy
import io.github.michelelopsdev.zeroagent.core.step
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Esplora ogni stanza con i movimenti veri dell'agente, senza robot. La stanza può capitare da un lato o dall'altro
 * dell'ascensore: da ognuno dei due ingressi si deve raggiungere ogni punto e poter sempre tornare indietro.
 * Deve valere per tutti e due gli agenti, e per l'Agente X anche con la batteria scarica.
 */
class RoomSolvabilityTest {

    @Test
    fun `con Zero si raggiunge tutto e si può sempre tornare in ascensore`() = checkRooms(AgentKind.ZERO, MOVES + DOUBLE_JUMPS + RIDES)

    @Test
    fun `con Zero senza batteria si raggiunge tutto e si può sempre tornare in ascensore`() = checkRooms(AgentKind.ZERO, MOVES)

    @Test
    fun `con l'Agente X senza batteria si raggiunge tutto e si può sempre tornare in ascensore`() = checkRooms(AgentKind.X, MOVES)

    @Test
    fun `con l'Agente X e lo scatto non si resta mai bloccati`() = checkRooms(AgentKind.X, MOVES + DASHES + RIDES)

    /** Le stanze non dipendono una dall'altra: si controllano insieme, o servirebbero molti minuti. */
    private fun checkRooms(kind: AgentKind, allMoves: List<Move>) =
        RoomLibrary.load(kind).flatten().map(::RoomMap).filter { !it.isRun }.parallelStream().forEach { map ->
            for (entrance in Side.entries) checkRoom(map, entrance, kind, allMoves)
        }

    private fun checkRoom(map: RoomMap, entrance: Side, kind: AgentKind, allMoves: List<Move>) {
        val start = Position(Room(map, setOf(entrance), map.agentAt(entrance, kind), robots = emptyList()))
        val moves = explore(start) { room -> allMoves.mapNotNull { perform(room, it) } }
        val missing = map.spots.filter { spot -> moves.keys.none { spot.isReachableBy(it.room.agent) } }
        assertEquals(emptyList(), missing, "${map.plan.id}, da $entrance: punti mai raggiunti")

        val reversed = moves.flatMap { (from, next) -> next.map { it to from } }.groupBy({ it.first }, { it.second })
        val safe = reachable(from = moves.keys.filter { it.isOutside }, reversed)
        val stuck = (moves.keys - safe).map { it.room.agent.x to it.room.agent.y }
        assertEquals(emptyList(), stuck, "${map.plan.id}, da $entrance: posizioni senza uscita")
    }

    /** Tutte le posizioni possibili, ognuna con quelle che si raggiungono con una mossa. */
    private fun explore(start: Position, performAll: (Room) -> List<Position>): Map<Position, List<Position>> {
        val known = mutableMapOf(start to start)
        val moves = mutableMapOf<Position, List<Position>>()
        val toVisit = ArrayDeque(known.keys)
        while (toVisit.isNotEmpty()) {
            val position = toVisit.removeFirst()
            val next = if (position.isOutside) emptyList() else performAll(position.room) + listOfNotNull(afterTerminal(position.room), afterCall(position.room))
            moves[position] = next.distinct().map { found -> known.getOrPut(found) { found.also(toVisit::add) } }
        }
        return moves
    }

    /** Il terminale riporta i montacarichi alla partenza. */
    private fun afterTerminal(room: Room): Position? {
        val isAtTerminal = room.map.spots.any { it.kind == Cell.TERMINAL && it.isReachableBy(room.agent) }
        return if (isAtTerminal) Position(room.copy(lifts = room.map.shafts.map { Lift(it) })) else null
    }

    /** Dal bordo del pozzo si chiama il montacarichi, anche senza telecomando. Null se l'agente sporge e gli sbarra la strada. */
    private fun afterCall(room: Room): Position? {
        val lift = room.callableLift(isRemote = false) ?: return null
        return generateSequence(room.callLift(lift)) { it.step(GameInput()) }.take(MAX_STEPS)
            .firstOrNull { next -> next.lifts.none { it.isMoving } }?.let(::Position)
    }

    private fun reachable(from: List<Position>, moves: Map<Position, List<Position>>): Set<Position> {
        val reached = from.toMutableSet()
        val toVisit = ArrayDeque(from)
        while (toVisit.isNotEmpty()) moves[toVisit.removeFirst()].orEmpty().filter(reached::add).forEach(toVisit::add)
        return reached
    }

    /** Esegue la mossa e aspetta che l'agente sia fermo. Null se è caduto nel vuoto o ha preso la scossa. */
    private fun perform(start: Room, move: Move): Position? {
        var room = start.step(GameInput()) // tra una mossa e l'altra si lasciano i tasti
        for (step in 0 until MAX_STEPS) {
            val isHeld = step < move.heldSteps
            val isHanging = room.agent.isHanging && room.agent.climbSeconds == 0f
            val isStill = room.agent.onGround && room.lifts.none { it.isMoving }
            if (!isHeld && (isStill || isHanging)) return Position(room)
            room = room.step(if (isHeld) move.inputAt(step) else GameInput(), hasEnergy = move.isJumpHeld || move.secondJump != null)
            if (room.isAgentCaught || room.isAgentShocked) return null
            if (Position(room).isOutside) return Position(room)
        }
        error("La mossa $move non finisce mai")
    }

    private class Move(val direction: Int, val vertical: Int, val jumps: Boolean, val delay: Int, val heldSteps: Int, val secondJump: Int? = null, val isJumpHeld: Boolean = false) {
        // Sul montacarichi si parte da fermi: direzione e salto arrivano dopo.
        private val firstJump = if (vertical == 0) 0 else delay

        fun inputAt(step: Int) = GameInput(if (step >= delay) direction else 0, vertical, jumps && (step == firstJump || step == secondJump || isJumpHeld))
    }

    /** Due posizioni quasi uguali contano come una sola. */
    private class Position(val room: Room) {
        private val key = "${(room.agent.x * 2).roundToInt()} ${room.agent.y} ${room.lifts.map { it.target }} ${room.agent.ledge}"
        val isOutside get() = room.agent.x < 1f || room.agent.x > RoomPlan.COLUMNS - 1f

        override fun equals(other: Any?) = other is Position && other.key == key
        override fun hashCode() = key.hashCode()
    }

    private companion object {
        const val MAX_STEPS = 600
        val MOVES = buildList {
            for (direction in listOf(-1, 1)) {
                for (steps in listOf(3, 12)) add(Move(direction, 0, jumps = false, delay = 0, heldSteps = steps))
                for (steps in listOf(14, 28, 45)) add(Move(direction, 0, jumps = true, delay = 0, heldSteps = steps))
                add(Move(direction, 0, jumps = true, delay = 12, heldSteps = 30))
                add(Move(0, direction, jumps = false, delay = 0, heldSteps = 2))
            }
        }
        val DOUBLE_JUMPS = listOf(-1, 1).flatMap { direction ->
            listOf(0, 12, 24).map { delay -> Move(direction, 0, jumps = true, delay, heldSteps = 60, secondJump = 12) }
        }
        // Scendere o saltare dal montacarichi mentre viaggia.
        val RIDES = listOf(-1, 1).flatMap { vertical ->
            listOf(-1, 1).flatMap { direction ->
                listOf(12, 24, 36, 48).flatMap { delay ->
                    listOf(false, true).map { Move(direction, vertical, jumps = it, delay, heldSteps = delay + 30) }
                }
            }
        }
        // Lo scatto parte in cima al salto; poi si può lasciare la direzione subito o continuare.
        val DASHES = listOf(-1, 1).flatMap { direction ->
            listOf(0, 12).flatMap { delay -> listOf(30, 60).map { Move(direction, 0, jumps = true, delay, heldSteps = it, isJumpHeld = true) } }
        }
    }
}
