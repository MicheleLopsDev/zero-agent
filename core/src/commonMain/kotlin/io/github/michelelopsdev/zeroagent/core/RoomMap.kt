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
        .entries.sortedBy { it.key }.chunked(Lift.WIDTH.toInt()) { it.first() }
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
    val electricTraps: List<ElectricTrap> = listOf(Cell.TRAP, Cell.HIDDEN_TRAP).flatMap { kind ->
        cells { it == kind }.filter { (column, row) -> plan.cellAt(column - 1, row) != kind }.map { (column, row) ->
            val length = generateSequence(column) { it + 1 }.takeWhile { plan.cellAt(it, row) == kind }.count()
            ElectricTrap(column, row, length, isHidden = kind == Cell.HIDDEN_TRAP)
        }
    }

    /** Dove sta il rivale durante il percorso finale. Null nelle altre stanze. */
    val cabin: Spot? = spotsOf(Cell.CABIN).firstOrNull()

    /** Vero nelle stanze del percorso finale. */
    val isRun: Boolean = cabin != null

    /** Qui ci si ricarica, e da qui si riparte dopo un errore nel percorso finale. */
    val checkpoints: List<Spot> = spotsOf(Cell.CHECKPOINT)

    val traps: List<TrapSpot> = if (isRun) robotTraps() + trapdoors() + wallBeams() else emptyList()

    fun isSolid(column: Int, row: Int): Boolean = when {
        row >= RoomPlan.ROWS -> false
        row < 0 || column !in 0 until RoomPlan.COLUMNS -> true
        else -> plan.cellAt(column, row).let { it == Cell.WALL || it == Cell.PLATFORM || it == Cell.TRAPDOOR || it == Cell.GLASS }
    }

    fun liftsAtStart(): List<Lift> = shafts.map { Lift(it) }
    fun robotsAtStart(): List<Robot> = patrols.map { if (isRun) Robot(it).asleep() else Robot(it) }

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

    private fun spotsOf(kind: Cell): List<Spot> = cells { it == kind }.map { (column, row) -> Spot(kind, column, row) }

    private fun robotTraps(): List<TrapSpot> = patrols.mapIndexed { index, patrol ->
        TrapSpot(TrapKind.ROBOT, patrol.y, patrol.start - Robot.HALF_WIDTH, patrol.start + Robot.HALF_WIDTH, robotIndex = index)
    }

    /** Le caselle vicine formano una botola sola. */
    private fun trapdoors(): List<TrapSpot> = cells { it == Cell.TRAPDOOR }
        .filter { (column, row) -> plan.cellAt(column - 1, row) != Cell.TRAPDOOR }
        .map { (column, row) ->
            val end = (column until RoomPlan.COLUMNS).first { plan.cellAt(it, row) != Cell.TRAPDOOR }
            TrapSpot(TrapKind.TRAPDOOR, y = row.toFloat(), from = column.toFloat(), to = end.toFloat())
        }

    /** Il raggio va dal muro al primo ostacolo. */
    private fun wallBeams(): List<TrapSpot> = cells { it == Cell.BEAM_TO_LEFT || it == Cell.BEAM_TO_RIGHT }.map { (column, row) ->
        val step = if (plan.cellAt(column, row) == Cell.BEAM_TO_RIGHT) 1 else -1
        val end = generateSequence(column) { it + step }.first { it !in 0 until RoomPlan.COLUMNS || isSolid(it, row) }
        TrapSpot(TrapKind.BEAM, y = row + 1f, from = minOf(column, end + 1).toFloat(), to = maxOf(column + 1, end).toFloat())
    }

    private fun cells(matches: (Cell) -> Boolean): List<Pair<Int, Int>> =
        (0 until RoomPlan.ROWS).flatMap { row -> (0 until RoomPlan.COLUMNS).map { it to row } }
            .filter { (column, row) -> matches(plan.cellAt(column, row)) }

    private companion object {
        const val DOOR_GAP = 3.5f
    }
}
