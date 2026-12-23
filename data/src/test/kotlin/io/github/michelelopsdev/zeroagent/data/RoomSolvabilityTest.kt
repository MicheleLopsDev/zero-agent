package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.GameInput
import io.github.michelelopsdev.zeroagent.core.Lift
import io.github.michelelopsdev.zeroagent.core.Room
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.RoomPlan
import io.github.michelelopsdev.zeroagent.core.Side
import io.github.michelelopsdev.zeroagent.core.isAgentCaught
import io.github.michelelopsdev.zeroagent.core.isReachableBy
import io.github.michelelopsdev.zeroagent.core.step
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Esplora ogni stanza con i movimenti veri dell'agente, senza robot. La stanza può capitare da un lato o dall'altro
 * dell'ascensore: da ognuno dei due ingressi si deve raggiungere ogni punto e poter sempre tornare indietro.
 */
class RoomSolvabilityTest {

    @Test
    fun `da ogni ingresso si raggiunge tutto e si può sempre tornare in ascensore`() {
        for (map in RoomLibrary.load().map(::RoomMap)) {
            for (entrance in Side.entries) {
                val moves = explore(Position(Room(map, setOf(entrance), map.agentAt(entrance), robots = emptyList())))
                val missing = map.spots.filter { spot -> moves.keys.none { spot.isReachableBy(it.room.agent) } }
                assertEquals(emptyList(), missing, "${map.plan.id}, da $entrance: punti mai raggiunti")

                val reversed = moves.flatMap { (from, next) -> next.map { it to from } }.groupBy({ it.first }, { it.second })
                val safe = reachable(from = moves.keys.filter { it.isOutside }, reversed)
                val stuck = (moves.keys - safe).map { it.room.agent.x to it.room.agent.y }
                assertEquals(emptyList(), stuck, "${map.plan.id}, da $entrance: posizioni senza uscita")
            }
        }
    }

    /** Tutte le posizioni possibili, ognuna con quelle che si raggiungono con una mossa. */
    private fun explore(start: Position): Map<Position, List<Position>> {
        val known = mutableMapOf(start to start)
        val moves = mutableMapOf<Position, List<Position>>()
        val toVisit = ArrayDeque(known.keys)
        while (toVisit.isNotEmpty()) {
            val position = toVisit.removeFirst()
            val next = if (position.isOutside) emptyList() else nextPositions(position.room)
            moves[position] = next.map { found -> known.getOrPut(found) { found.also(toVisit::add) } }
        }
        return moves
    }

    private fun nextPositions(room: Room): List<Position> {
        val afterMoves = MOVES.mapNotNull { perform(room, it) }
        val isAtTerminal = room.map.spots.any { it.kind == Cell.TERMINAL && it.isReachableBy(room.agent) }
        // Il terminale riporta i montacarichi alla partenza.
        val afterTerminal = if (isAtTerminal) Position(room.copy(lifts = room.map.shafts.map { Lift(it) })) else null
        return (afterMoves + listOfNotNull(afterTerminal)).distinct()
    }

    private fun reachable(from: List<Position>, moves: Map<Position, List<Position>>): Set<Position> {
        val reached = from.toMutableSet()
        val toVisit = ArrayDeque(from)
        while (toVisit.isNotEmpty()) moves[toVisit.removeFirst()].orEmpty().filter(reached::add).forEach(toVisit::add)
        return reached
    }

    /** Esegue la mossa e aspetta che l'agente sia fermo. Null se è caduto nel vuoto. */
    private fun perform(start: Room, move: Move): Position? {
        var room = start
        for (step in 0 until MAX_STEPS) {
            val isHeld = step < move.heldSteps
            if (!isHeld && room.agent.onGround && room.currentLift?.isMoving != true) return Position(room)
            room = room.step(if (isHeld) move.inputAt(step) else GameInput())
            if (room.isAgentCaught) return null
            if (Position(room).isOutside) return Position(room)
        }
        error("La mossa $move non finisce mai")
    }

    private class Move(val direction: Int, val vertical: Int, val jumps: Boolean, val delay: Int, val heldSteps: Int) {
        fun inputAt(step: Int) = GameInput(if (step >= delay) direction else 0, vertical, jumps && step == 0)
    }

    /** Due posizioni quasi uguali contano come una sola. */
    private class Position(val room: Room) {
        private val key = "${(room.agent.x * 2).roundToInt()} ${room.agent.y} ${room.lifts.map { it.target }}"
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
    }
}
