package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RoomPlanTest {

    private val validRows = """
        ################################
        #..............................#
        #..............................#
        #..............................#
        #........M............M........#
        #.......=======ee=======.......#
        #..............................#
        #..............................#
        #..M.....R..................M..#
        #==============ee==============#
        #..............................#
        #..............................#
        #.......M.............R........#
        #.....=========EE=========.....#
        #..............................#
        D.==........................==.D
        D.==................T.......==.D
        #==============================#
    """.trimIndent().lines()

    @Test
    fun `una pianta corretta si legge casella per casella`() {
        val plan = RoomPlan.parse("protocollo", "Protocollo", validRows)

        assertEquals("protocollo", plan.id)
        assertEquals("Protocollo", plan.name)
        assertEquals(Cell.WALL, plan.cellAt(column = 0, row = 0))
        assertEquals(Cell.WALL, plan.cellAt(column = 31, row = 17))
        assertEquals(Cell.DOOR, plan.cellAt(column = 0, row = 15))
        assertEquals(Cell.DOOR, plan.cellAt(column = 31, row = 16))
        assertEquals(Cell.LIFT_STOP, plan.cellAt(column = 15, row = 5))
        assertEquals(Cell.LIFT_START, plan.cellAt(column = 16, row = 13))
        assertEquals(Cell.TERMINAL, plan.cellAt(column = 20, row = 16))
        assertEquals(Cell.EMPTY, plan.cellAt(column = 10, row = 10))
    }

    @Test
    fun `ogni simbolo corrisponde a una sola casella`() {
        assertEquals(Cell.entries.size, Cell.entries.distinctBy { it.symbol }.size)
    }

    @Test
    fun `una riga in più o in meno è rifiutata`() {
        assertProblem("Stanza Prova: ha 19 righe invece di 18", validRows + validRows.last())
        assertProblem("Stanza Prova: ha 17 righe invece di 18", validRows.dropLast(1))
    }

    @Test
    fun `una riga troppo corta o troppo lunga è rifiutata`() {
        assertProblem("Stanza Prova, riga 3: ha 31 caselle invece di 32", replaceRow(2) { it.dropLast(1) })
        assertProblem("Stanza Prova, riga 3: ha 33 caselle invece di 32", replaceRow(2) { "$it#" })
    }

    @Test
    fun `un simbolo sconosciuto è rifiutato con la sua posizione`() {
        assertProblem(
            "Stanza Prova, riga 5, colonna 10: simbolo sconosciuto '?'",
            replaceRow(4) { it.replaceFirst('M', '?') },
        )
    }

    @Test
    fun `serve un ingresso per lato`() {
        assertProblem("Stanza Prova: manca l'ingresso a sinistra", validRows.map { it.replaceRange(0, 1, "#") })
        assertProblem("Stanza Prova: manca l'ingresso a destra", validRows.map { it.replaceRange(31, 32, "#") })
    }

    @Test
    fun `un montacarichi non largo due caselle è rifiutato`() {
        assertProblem(
            "Stanza Prova, riga 14, colonna 16: larghezza del montacarichi 1 invece di 2",
            replaceRow(13) { it.replace("EE", "E=") },
        )
        assertProblem(
            "Stanza Prova, riga 14, colonna 16: larghezza del montacarichi 3 invece di 2",
            replaceRow(13) { it.replace("EE=", "EEE") },
        )
    }

    @Test
    fun `un montacarichi ha una sola posizione di partenza`() {
        assertProblem(
            "Stanza Prova, riga 6, colonna 16: il montacarichi ha 0 posizioni di partenza invece di 1",
            replaceRow(13) { it.replace("EE", "ee") },
        )
        assertProblem(
            "Stanza Prova, riga 6, colonna 16: il montacarichi ha 2 posizioni di partenza invece di 1",
            replaceRow(9) { it.replace("ee", "EE") },
        )
    }

    private fun replaceRow(row: Int, change: (String) -> String): List<String> =
        validRows.mapIndexed { index, line -> if (index == row) change(line) else line }

    private fun assertProblem(message: String, rows: List<String>) {
        val error = assertFailsWith<RoomFormatException> { RoomPlan.parse("prova", "Prova", rows) }
        assertEquals(message, error.message)
    }
}
