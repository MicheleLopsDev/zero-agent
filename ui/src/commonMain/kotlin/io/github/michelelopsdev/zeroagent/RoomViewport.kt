package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.core.RoomPlan

/** Dove si disegna la stanza sullo schermo, in pixel. Il lato della casella è intero: niente fessure tra i blocchi. */
data class RoomViewport(val left: Int, val top: Int, val cell: Int) {
    val width get() = cell * RoomPlan.COLUMNS
    val height get() = cell * RoomPlan.ROWS

    fun x(column: Float): Float = left + column * cell
    fun y(row: Float): Float = top + row * cell

    companion object {
        /** La stanza sta al centro. Se a destra non restano [buttonSpace] pixel per i tasti, si sposta e se serve rimpicciolisce. */
        fun fit(width: Int, height: Int, buttonSpace: Int = 0): RoomViewport {
            val cell = minOf((width - buttonSpace) / RoomPlan.COLUMNS, height / RoomPlan.ROWS).coerceAtLeast(1)
            val sides = width - cell * RoomPlan.COLUMNS
            // Con i tasti la stanza sta in alto: più in basso la pausa finirebbe sopra di loro.
            val top = if (buttonSpace > 0) 0 else (height - cell * RoomPlan.ROWS) / 2
            return RoomViewport(minOf(sides / 2, sides - buttonSpace).coerceAtLeast(0), top, cell)
        }
    }
}
