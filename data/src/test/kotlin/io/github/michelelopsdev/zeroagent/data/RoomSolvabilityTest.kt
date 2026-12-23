package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.GameInput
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
import kotlin.test.assertTrue

/**
 * Esplora ogni stanza con i movimenti veri dell'agente, senza robot: ogni punto si deve raggiungere da
 * entrambi gli ingressi e non si deve mai restare bloccati.
 */
class RoomSolvabilityTest {

    @Test
    fun `da ogni ingresso si raggiunge tutto e si può sempre uscire`() {
        for (map in RoomLibrary.load().map(::RoomMap)) {
            val moves = explore(map)
            for (side in Side.entries) {
                val reached = reachable(from = listOf(start(map, side)), moves)
                val missing = map.spots.filter { spot -> reached.none { spot.isReachableBy(it.room.agent) } }
                assertEquals(emptyList(), missing, "${map.plan.id}, da $side: punti mai raggiunti")
                assertTrue(reached.any { it.isAtDoor(Side.LEFT) }, "${map.plan.id}, da $side: porta sinistra")
                assertTrue(reached.any { it.isAtDoor(Side.RIGHT) }, "${map.plan.id}, da $side: porta destra")
            }
            val reversed = moves.flatMap { (from, next) -> next.map { it to from } }.groupBy({ it.first }, { it.second })
            val safe = reachable(from = moves.keys.filter { it.isAtAnyDoor }, reversed)
            val stuck = (moves.keys - safe).map { it.room.agent.x to it.room.agent.y }
            assertEquals(emptyList(), stuck, "${map.plan.id}: posizioni senza uscita")
        }
    }

    private fun start(map: RoomMap, side: Side) =
        Position(Room(map, openSides = Side.entries.toSet(), agent = map.agentAt(side), robots = emptyList()))

    /** Tutte le posizioni possibili, ognuna con quelle che si raggiungono con una mossa. */
    private fun explore(map: RoomMap): Map<Position, List<Position>> {
        val known = Side.entries.map { start(map, it) }.associateWith { it }.toMutableMap()
        val moves = mutableMapOf<Position, List<Position>>()
        val toVisit = ArrayDeque(known.keys)
        while (toVisit.isNotEmpty()) {
            val position = toVisit.removeFirst()
            val next = if (position.isAtAnyDoor) emptyList() else MOVES.mapNotNull { perform(position.room, it) }.distinct()
            moves[position] = next.map { found -> known.getOrPut(found) { found.also(toVisit::add) } }
        }
        return moves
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
            if (Position(room).isAtAnyDoor) return Position(room)
        }
        error("La mossa $move non finisce mai")
    }

    private class Move(val direction: Int, val vertical: Int, val jumps: Boolean, val delay: Int, val heldSteps: Int) {
        fun inputAt(step: Int) = GameInput(if (step >= delay) direction else 0, vertical, jumps && step == 0)
    }

    /** Due posizioni quasi uguali contano come una sola. */
    private class Position(val room: Room) {
        private val key = "${(room.agent.x * 2).roundToInt()} ${room.agent.y} ${room.lifts.map { it.target }}"
        val isAtAnyDoor get() = isAtDoor(Side.LEFT) || isAtDoor(Side.RIGHT)

        fun isAtDoor(side: Side): Boolean =
            if (side == Side.LEFT) room.agent.x < 1f else room.agent.x > RoomPlan.COLUMNS - 1f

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
