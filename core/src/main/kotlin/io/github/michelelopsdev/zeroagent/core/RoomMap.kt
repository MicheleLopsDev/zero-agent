package io.github.michelelopsdev.zeroagent.core

import kotlinx.serialization.Serializable

enum class Side { LEFT, RIGHT }

/** Un mobile, un terminale o la console: qualcosa che si usa tenendo premuto SEARCH. */
@Serializable
data class Spot(val kind: Cell, val column: Int, val row: Int) {
    val x: Float
        get() = column + 0.5f

    val floor: Float
        get() = row + 1f
}

/** Tutto ciò che si ricava una volta sola dalla pianta di una stanza. */
class RoomMap(val plan: RoomPlan) {
    val spots: List<Spot> = cells { it == Cell.FURNITURE || it == Cell.TERMINAL || it == Cell.CONSOLE }
        .map { (column, row) -> Spot(plan.cellAt(column, row), column, row) }

    val shafts: List<LiftShaft> = cells { it.isLift }
        .groupBy({ it.first }, { it.second })
        .toSortedMap().entries.chunked(Lift.WIDTH.toInt()) { it.first() }
        .map { (column, rows) -> LiftShaft(column, rows, rows.first { plan.cellAt(column, it) == Cell.LIFT_START }) }

    /** Vero se da qualche parte si può cadere fuori dalla stanza. */
    val hasVoid: Boolean = (0 until RoomPlan.COLUMNS).any { plan.cellAt(it, RoomPlan.ROWS - 1) == Cell.EMPTY }

    val patrols: List<Patrol> = cells { it == Cell.ROBOT || it == Cell.SENTINEL || it == Cell.BEAMER || it == Cell.SPARKER }.map { (column, row) ->
        val kind = when (plan.cellAt(column, row)) {
            Cell.SENTINEL -> RobotKind.SENTINEL
            Cell.BEAMER -> RobotKind.BEAMER
            Cell.SPARKER -> RobotKind.SPARKER
            else -> RobotKind.PATROL
        }
        patrolFrom(column, row).copy(kind = kind)
    }

    /** Le caselle vicine dello stesso tipo sono una trappola sola. */
    val traps: List<ElectricTrap> = listOf(Cell.TRAP, Cell.HIDDEN_TRAP).flatMap { kind ->
        cells { it == kind }.filter { (column, row) -> plan.cellAt(column - 1, row) != kind }.map { (column, row) ->
            val length = generateSequence(column) { it + 1 }.takeWhile { plan.cellAt(it, row) == kind }.count()
            ElectricTrap(column, row, length, isHidden = kind == Cell.HIDDEN_TRAP)
        }
    }

    fun isSolid(column: Int, row: Int): Boolean = when {
        row >= RoomPlan.ROWS -> false
        row < 0 || column !in 0 until RoomPlan.COLUMNS -> true
        else -> plan.cellAt(column, row).let { it == Cell.WALL || it == Cell.PLATFORM }
    }

    fun liftsAtStart(): List<Lift> = shafts.map { Lift(it) }
    fun robotsAtStart(): List<Robot> = patrols.map { Robot(it) }

    /** L'agente appena entrato dalla porta di quel lato. */
    fun agentAt(side: Side, kind: AgentKind = AgentKind.ZERO): Agent {
        val column = if (side == Side.LEFT) 0 else RoomPlan.COLUMNS - 1
        val doorRow = (0 until RoomPlan.ROWS).last { plan.cellAt(column, it) == Cell.DOOR }
        return if (side == Side.LEFT) {
            Agent(x = 1.5f, y = doorRow + 1f, kind)
        } else {
            Agent(x = RoomPlan.COLUMNS - 1.5f, y = doorRow + 1f, kind, facing = -1)
        }
    }

    /** Da dove entra il rivale: l'estremità più lontana del piano su cui si trova il terminale. */
    fun serviceDoorFor(terminal: Spot): Float {
        val floor = patrolFrom(terminal.column, terminal.row)
        val farthest = if (terminal.x - floor.from > floor.to - terminal.x) floor.from else floor.to
        // Se lì c'è la porta dell'ascensore, sta un po' più in qua: le due non si devono confondere.
        val isElevatorDoor = plan.cellAt(farthest.toInt(), terminal.row) == Cell.DOOR
        return if (isElevatorDoor) farthest.coerceIn(DOOR_GAP, RoomPlan.COLUMNS - DOOR_GAP) else farthest
    }

    private fun patrolFrom(column: Int, row: Int): Patrol {
        fun walkable(it: Int) = !isSolid(it, row) && isSolid(it, row + 1)
        val from = generateSequence(column) { it - 1 }.takeWhile(::walkable).last()
        val to = generateSequence(column) { it + 1 }.takeWhile(::walkable).last()
        return Patrol(y = row + 1f, from = from + 0.5f, to = to + 0.5f, start = column + 0.5f)
    }

    private fun cells(matches: (Cell) -> Boolean): List<Pair<Int, Int>> =
        (0 until RoomPlan.ROWS).flatMap { row -> (0 until RoomPlan.COLUMNS).map { it to row } }
            .filter { (column, row) -> matches(plan.cellAt(column, row)) }

    private companion object {
        const val DOOR_GAP = 3.5f
    }
}
