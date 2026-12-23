package io.github.michelelopsdev.zeroagent.core

private const val LIFT_WIDTH = 2

/** Trasforma le righe di testo in caselle. Si ferma al primo errore. */
internal class RoomPlanParser(private val roomName: String, private val rows: List<String>) {

    fun parse(): List<List<Cell>> {
        checkSize()
        val cells = rows.mapIndexed { row, line ->
            line.mapIndexed { column, symbol ->
                Cell.fromSymbol(symbol) ?: fail("simbolo sconosciuto '$symbol'", row, column)
            }
        }
        checkDoors(cells)
        checkLifts(cells)
        return cells
    }

    private fun checkSize() {
        if (rows.size != RoomPlan.ROWS) fail("ha ${rows.size} righe invece di ${RoomPlan.ROWS}")
        rows.forEachIndexed { row, line ->
            if (line.length != RoomPlan.COLUMNS) {
                fail("ha ${line.length} caselle invece di ${RoomPlan.COLUMNS}", row)
            }
        }
    }

    private fun checkDoors(cells: List<List<Cell>>) {
        if (cells.none { it.first() == Cell.DOOR }) fail("manca l'ingresso a sinistra")
        if (cells.none { it.last() == Cell.DOOR }) fail("manca l'ingresso a destra")
    }

    private fun checkLifts(cells: List<List<Cell>>) {
        val stopsByColumn = cells.flatMapIndexed(::liftStopsInRow).groupBy { it.column }
        for ((column, stops) in stopsByColumn) {
            val starts = stops.count { it.cell == Cell.LIFT_START }
            if (starts != 1) {
                fail("il montacarichi ha $starts posizioni di partenza invece di 1", stops.first().row, column)
            }
        }
    }

    private fun liftStopsInRow(row: Int, line: List<Cell>): List<LiftStop> {
        val stops = mutableListOf<LiftStop>()
        var column = 0
        while (column < line.size) {
            val cell = line[column]
            if (!cell.isLift) {
                column++
                continue
            }
            val width = line.drop(column).takeWhile { it == cell }.size
            if (width != LIFT_WIDTH) fail("larghezza del montacarichi $width invece di $LIFT_WIDTH", row, column)
            stops += LiftStop(column, row, cell)
            column += width
        }
        return stops
    }

    // Nei messaggi righe e colonne partono da 1, come in un editor di testo.
    private fun fail(problem: String, row: Int? = null, column: Int? = null): Nothing {
        val position = listOfNotNull(row?.let { "riga ${it + 1}" }, column?.let { "colonna ${it + 1}" })
        throw RoomFormatException((listOf("Stanza $roomName") + position).joinToString(", ") + ": $problem")
    }

    private class LiftStop(val column: Int, val row: Int, val cell: Cell)
}
