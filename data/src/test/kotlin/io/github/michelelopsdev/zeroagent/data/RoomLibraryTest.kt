package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.RoomPlan
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RoomLibraryTest {
    private val rooms = RoomLibrary.load()
    private val gameRooms = rooms.dropLast(1)

    @Test
    fun `ci sono sette stanze con identificativi diversi`() {
        assertEquals(7, rooms.distinctBy { it.id }.size)
        assertEquals("sala-trasmissioni", rooms.last().id)
    }

    @Test
    fun `le sei stanze di gioco hanno 30 mobili, 12 terminali e 15 robot`() {
        assertEquals(30, gameRooms.sumOf { it.count(Cell.FURNITURE) })
        assertEquals(12, gameRooms.sumOf { it.count(Cell.TERMINAL) })
        assertEquals(15, gameRooms.sumOf { it.count(Cell.ROBOT) })
    }

    @Test
    fun `solo la sala trasmissioni ha la console`() {
        assertEquals(0, gameRooms.sumOf { it.count(Cell.CONSOLE) })
        assertEquals(1, rooms.last().count(Cell.CONSOLE))
    }

    private fun RoomPlan.count(cell: Cell): Int =
        (0 until RoomPlan.ROWS).sumOf { row -> (0 until RoomPlan.COLUMNS).count { cellAt(it, row) == cell } }

    @Test
    fun `in ogni stanza l'Agente X ha spazio per correre fino al terminale`() {
        for (map in RoomLibrary.load().map(::RoomMap)) {
            for (terminal in map.spots.filter { it.kind == Cell.TERMINAL }) {
                assertTrue(abs(map.serviceDoorFor(terminal) - terminal.x) >= 2.5f, map.plan.id)
            }
        }
    }
}
