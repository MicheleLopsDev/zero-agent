package io.github.michelelopsdev.zeroagent.core

/** La pianta fissa di una stanza. Righe e colonne partono da 0, dall'angolo in alto a sinistra. */
class RoomPlan private constructor(
    val id: String,
    val name: String,
    private val cells: List<List<Cell>>,
) {
    fun cellAt(column: Int, row: Int): Cell = cells[row][column]

    companion object {
        const val COLUMNS = 32
        const val ROWS = 18

        /** Controlla solo la forma della pianta, non se la stanza si può completare. */
        fun parse(id: String, name: String, rows: List<String>): RoomPlan =
            RoomPlan(id, name, RoomPlanParser(name, rows).parse())
    }
}
