package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.GameInput
import io.github.michelelopsdev.zeroagent.core.Lift
import io.github.michelelopsdev.zeroagent.core.RobotMode
import io.github.michelelopsdev.zeroagent.core.Room
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.RoomPlan
import io.github.michelelopsdev.zeroagent.core.Side
import io.github.michelelopsdev.zeroagent.core.Tuning
import io.github.michelelopsdev.zeroagent.core.isAgentCaught
import io.github.michelelopsdev.zeroagent.core.isAgentShocked
import io.github.michelelopsdev.zeroagent.core.step
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RoomLibraryTest {
    private val levels = RoomLibrary.load(AgentKind.ZERO)

    @Test
    fun `ci sono 22 stanze, 3 sale finali e le 3 stanze del percorso finale, tutte con identificativi diversi`() {
        assertEquals(listOf(6, 5, 5, 6), levels.map { it.searchRooms.size })
        assertEquals(listOf(7, 6, 6, 9), levels.map { it.size })
        assertEquals(28, levels.flatten().distinctBy { it.id }.size)
    }

    @Test
    fun `ogni stanza ha 5 mobili, e ogni livello 12 terminali come i frammenti del cifrario`() {
        for (level in levels) {
            val rooms = level.searchRooms
            for (room in rooms) assertEquals(5, room.count(Cell.FURNITURE), room.id)
            assertEquals(Tuning.FRAGMENTS, rooms.sumOf { it.count(Cell.TERMINAL) })
        }
    }

    @Test
    fun `le sentinelle arrivano nel secondo livello e i raggi nel terzo, uno per stanza, i robot elettrificati nel quarto`() {
        fun robots(cell: Cell) = levels.map { rooms -> rooms.searchRooms.sumOf { it.count(cell) } }
        assertEquals(listOf(15, 10, 10, 8), robots(Cell.ROBOT))
        assertEquals(listOf(0, 0, 0, 4), robots(Cell.SPARKER))
        assertEquals(listOf(0, 5, 5, 6), robots(Cell.SENTINEL))
        assertEquals(listOf(0, 0, 5, 6), robots(Cell.BEAMER))
        for (room in levels[2] + levels[3].searchRooms) assertEquals(1, room.count(Cell.BEAMER), room.id)
    }

    @Test
    fun `fuori dal percorso finale le trappole arrivano nel secondo livello, quelle nascoste nel terzo e mai più di una per stanza`() {
        val traps = levels.map { plans -> plans.map(::RoomMap).filter { !it.isRun }.flatMap { it.electricTraps } }
        assertEquals(listOf(0, 5, 5, 6), traps.map { level -> level.count { !it.isHidden } })
        assertEquals(listOf(0, 0, 2, 3), traps.map { level -> level.count { it.isHidden } })
        for (plan in levels.flatten()) assertTrue(RoomMap(plan).electricTraps.count { it.isHidden } <= 1, plan.id)
    }

    @Test
    fun `le trappole stanno lontane da ingressi, montacarichi, mobili e terminali`() {
        for (map in levels.flatten().map(::RoomMap)) for (trap in map.electricTraps) {
            fun cells(distance: Int) = (trap.column - distance until trap.column + trap.length + distance)
                .filter { it in 0 until RoomPlan.COLUMNS }.map { map.plan.cellAt(it, trap.row) to map.plan.cellAt(it, trap.row + 1) }
            assertTrue(cells(if (trap.isHidden) 6 else 3).none { it.first == Cell.DOOR }, "${map.plan.id}: $trap")
            assertTrue(cells(2).none { it.first in listOf(Cell.FURNITURE, Cell.TERMINAL) || it.second.isLift }, "${map.plan.id}: $trap")
        }
    }

    /** Il terminale riporta le pedane al loro posto: chi lo usa non deve stare sopra una di loro. */
    @Test
    fun `le pedane hanno colonne loro e nessun terminale accanto`() {
        for (map in levels.flatten().map(::RoomMap)) {
            val columns = map.shafts.flatMap { shaft -> List(Lift.WIDTH.toInt()) { shaft.column + it } }
            assertEquals(columns.distinct(), columns, map.plan.id)
            for (terminal in map.spots.filter { it.kind == Cell.TERMINAL }) {
                assertTrue((-1..1).none { map.plan.cellAt(terminal.column + it, terminal.row + 1).isLift }, "${map.plan.id}: $terminal")
            }
        }
    }

    @Test
    fun `solo la sala finale ha la console, e nient'altro da cercare`() {
        for (level in levels) {
            assertEquals(listOf(level.last()), level.filter { it.count(Cell.CONSOLE) == 1 })
            assertEquals(1, RoomMap(level.last()).spots.size)
        }
    }

    @Test
    fun `ogni robot ha almeno 6 caselle da percorrere`() {
        for (map in levels.flatten().map(::RoomMap).filter { !it.isRun }) for (patrol in map.patrols) assertTrue(patrol.to - patrol.from >= 5f, "${map.plan.id}: $patrol")
    }

    @Test
    fun `in ogni stanza il rivale ha spazio per correre fino al terminale`() {
        for (map in levels.flatten().map(::RoomMap)) {
            for (terminal in map.spots.filter { it.kind == Cell.TERMINAL }) {
                assertTrue(abs(map.serviceDoorFor(terminal) - terminal.x) >= 2.5f, "${map.plan.id}: $terminal")
            }
        }
    }

    @Test
    fun `chi resta fermo all'ingresso non viene catturato`() {
        for ((level, plans) in levels.withIndex()) for (map in plans.map(::RoomMap)) for (entrance in Side.entries) {
            var room = Room(map, setOf(entrance), map.agentAt(entrance), robotPace = Tuning.LEVELS[level].robotPace)
            repeat(60 * Game.STEPS_PER_SECOND) { room = room.step(GameInput()) }
            assertFalse(room.isAgentCaught || room.isAgentShocked, "${map.plan.id}, da $entrance")
            assertTrue(room.robots.none { it.mode == RobotMode.CHASE }, "${map.plan.id}, da $entrance: inseguito")
        }
    }

    /** Le stanze con mobili e terminali: tutte tranne quelle finali. */
    private val List<RoomPlan>.searchRooms: List<RoomPlan>
        get() = filter { it.count(Cell.CONSOLE) == 0 && it.count(Cell.CABIN) == 0 }

    private fun RoomPlan.count(cell: Cell): Int =
        (0 until RoomPlan.ROWS).sumOf { row -> (0 until RoomPlan.COLUMNS).count { cellAt(it, row) == cell } }
}
