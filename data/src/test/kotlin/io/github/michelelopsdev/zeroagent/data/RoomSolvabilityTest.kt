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
 * Deve valere anche senza doppia capriola e bordi, che saranno solo di Zero.
 */
class RoomSolvabilityTest {

    @Test
    fun `con il solo salto normale si raggiunge tutto e si può sempre tornare in ascensore`() = checkRooms(MOVES, canHang = false)

    @Test
    fun `con doppia capriola e bordi non si resta mai bloccati`() = checkRooms(MOVES + DOUBLE_JUMPS, canHang = true)

    private fun checkRooms(allMoves: List<Move>, canHang: Boolean) {
        for (map in RoomLibrary.load().map(::RoomMap)) {
            for (entrance in Side.entries) {
                val start = Position(Room(map, setOf(entrance), map.agentAt(entrance), robots = emptyList()))
                val moves = explore(start) { room -> allMoves.mapNotNull { perform(room, it, canHang) } }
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
    private fun explore(start: Position, performAll: (Room) -> List<Position>): Map<Position, List<Position>> {
        val known = mutableMapOf(start to start)
        val moves = mutableMapOf<Position, List<Position>>()
        val toVisit = ArrayDeque(known.keys)
        while (toVisit.isNotEmpty()) {
            val position = toVisit.removeFirst()
            val next = if (position.isOutside) emptyList() else performAll(position.room) + listOfNotNull(afterTerminal(position.room))
            moves[position] = next.distinct().map { found -> known.getOrPut(found) { found.also(toVisit::add) } }
        }
        return moves
    }

    /** Il terminale riporta i montacarichi alla partenza. */
    private fun afterTerminal(room: Room): Position? {
        val isAtTerminal = room.map.spots.any { it.kind == Cell.TERMINAL && it.isReachableBy(room.agent) }
        return if (isAtTerminal) Position(room.copy(lifts = room.map.shafts.map { Lift(it) })) else null
    }

    private fun reachable(from: List<Position>, moves: Map<Position, List<Position>>): Set<Position> {
        val reached = from.toMutableSet()
        val toVisit = ArrayDeque(from)
        while (toVisit.isNotEmpty()) moves[toVisit.removeFirst()].orEmpty().filter(reached::add).forEach(toVisit::add)
        return reached
    }

    /** Esegue la mossa e aspetta che l'agente sia fermo. Null se è caduto nel vuoto. Se [canHang] è falso lascia subito i bordi. */
    private fun perform(start: Room, move: Move, canHang: Boolean): Position? {
        var room = start
        for (step in 0 until MAX_STEPS) {
            val isHeld = step < move.heldSteps
            val isHanging = room.agent.isHanging && room.agent.climbSeconds == 0f
            val isStill = room.agent.onGround && room.currentLift?.isMoving != true
            if (!isHeld && (isStill || (isHanging && canHang))) return Position(room)
            val input = if (isHeld) move.inputAt(step) else GameInput()
            room = room.step(if (isHanging && !canHang) GameInput(vertical = 1) else input)
            if (room.isAgentCaught) return null
            if (Position(room).isOutside) return Position(room)
        }
        error("La mossa $move non finisce mai")
    }

    private class Move(val direction: Int, val vertical: Int, val jumps: Boolean, val delay: Int, val heldSteps: Int, val secondJump: Int? = null) {
        fun inputAt(step: Int) = GameInput(if (step >= delay) direction else 0, vertical, jumps && (step == 0 || step == secondJump))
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
    }
}
