package io.github.michelelopsdev.zeroagent.core

import kotlin.math.floor

/** Le caselle davanti alla porta dell'ascensore: i robot non ci vanno, così chi entra non trova qualcuno addosso. */
private const val DOOR_ZONE = 3

/** Dove può camminare adesso un robot: tutto il pavimento alla sua altezza, montacarichi allineati compresi. Durante un viaggio, solo il montacarichi. */
internal fun Room.floorUnder(robot: Robot): Floor {
    lifts.find { it.isMoving && it.carries(robot) }?.let { return it.floor }
    val row = robot.floor.y.toInt() - 1
    val column = floor(robot.x).toInt()
    var from = column
    while (canRobotWalk(from - 1, row)) from--
    var to = column
    while (canRobotWalk(to + 1, row)) to++
    return Floor(robot.floor.y, from + 0.5f, to + 0.5f)
}

private fun Room.canRobotWalk(column: Int, row: Int): Boolean =
    !map.isSolid(column, row) && !map.isNearDoor(column, row) && (map.isSolid(column, row + 1) || isLiftReady(column, row + 1))

private fun Room.isLiftReady(column: Int, row: Int): Boolean =
    lifts.any { !it.isMoving && it.y == row.toFloat() && column in it.shaft.column until it.shaft.column + Lift.WIDTH.toInt() }

/** Nel percorso finale si passa di corsa, e la regola non serve. */
private fun RoomMap.isNearDoor(column: Int, row: Int): Boolean = !isRun &&
    (column < DOOR_ZONE && plan.cellAt(0, row) == Cell.DOOR || column >= RoomPlan.COLUMNS - DOOR_ZONE && plan.cellAt(RoomPlan.COLUMNS - 1, row) == Cell.DOOR)

/** Il montacarichi è passato da [before] a [after]: chi c'era sopra lo segue. */
internal fun List<Robot>.carriedBy(before: Lift, after: Lift): List<Robot> =
    map { if (before.carries(it)) it.copy(floor = after.floor) else it }
