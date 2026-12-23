package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.core.RoomPlan

/** Dove si disegna la stanza sullo schermo, in pixel. Il lato della casella è intero: niente fessure tra i blocchi. */
data class RoomViewport(val left: Int, val top: Int, val cell: Int) {
    val width get() = cell * RoomPlan.COLUMNS
    val height get() = cell * RoomPlan.ROWS

    fun x(column: Float): Float = left + column * cell
    fun y(row: Float): Float = top + row * cell

    companion object {
        fun fit(width: Int, height: Int): RoomViewport {
            val cell = minOf(width / RoomPlan.COLUMNS, height / RoomPlan.ROWS).coerceAtLeast(1)
            return RoomViewport((width - cell * RoomPlan.COLUMNS) / 2, (height - cell * RoomPlan.ROWS) / 2, cell)
        }
    }
}
