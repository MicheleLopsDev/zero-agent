package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.core.Side
import kotlin.test.Test
import kotlin.test.assertEquals

class ElevatorMapTest {
    // Al piano 1 manca la stanza di sinistra.
    private val map = listOf(room(0, 0, Side.LEFT), room(1, 0, Side.RIGHT), room(2, 1, Side.RIGHT), room(3, 2, Side.LEFT))

    @Test
    fun theArrowsStayOnTheSameSideWhenTheyCan() {
        assertEquals(map[2], map.nextFloor(map[1], direction = 1))
        assertEquals(map[1], map.nextFloor(map[2], direction = -1))
    }

    @Test
    fun theArrowsNeverSkipAFloor() {
        assertEquals(map[2], map.nextFloor(map[0], direction = 1))
        assertEquals(map[3], map.nextFloor(map[2], direction = 1))
    }

    @Test
    fun theArrowsStopAtTheEdges() {
        assertEquals(map[0], map.nextFloor(map[0], direction = -1))
        assertEquals(map[2], map.across(map[2], Side.LEFT))
        assertEquals(map[1], map.across(map[0], Side.RIGHT))
    }

    private fun room(index: Int, floor: Int, side: Side) = MapRoom(index, "", floor, side, isVisited = false, RoomStatus.Terminals(0, 2, isFinished = false, bonuses = null))
}
