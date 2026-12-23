package io.github.michelelopsdev.zeroagent.core

import kotlinx.serialization.Serializable

/** Un montacarichi: [column] è la prima delle sue due colonne, [stops] le righe a cui si ferma, dall'alto. */
@Serializable
data class LiftShaft(val column: Int, val stops: List<Int>, val start: Int)

@Serializable
data class Lift(val shaft: LiftShaft, val y: Float = shaft.start.toFloat(), val target: Int = shaft.start) {
    val isMoving: Boolean
        get() = y != target.toFloat()

    val box: Box
        get() = Box(shaft.column.toFloat(), y, shaft.column + WIDTH, y + 1)

    fun carries(agent: Agent): Boolean =
        agent.onGround && agent.y == y && agent.x >= shaft.column && agent.x <= shaft.column + WIDTH

    /** La fermata successiva verso l'alto (-1) o verso il basso (1), se c'è. */
    fun nextStop(direction: Int): Int? =
        if (direction < 0) shaft.stops.lastOrNull { it < target } else shaft.stops.firstOrNull { it > target }

    fun advance(distance: Float): Lift =
        copy(y = if (y < target) minOf(y + distance, target.toFloat()) else maxOf(y - distance, target.toFloat()))

    companion object {
        const val WIDTH = 2f
    }
}
