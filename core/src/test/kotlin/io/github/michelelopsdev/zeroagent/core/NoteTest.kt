package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NoteTest {
    private val plain = room(16 to "..MMMMM......T......T").map
    private val trapped = room(16 to "..MMMMM...zz.T......T").map
    private val last = room(16 to "..X").map
    private val rooms = List(6) { plain } + last

    private fun start(rooms: List<RoomMap>) = Game(rooms, seed = 1).state.copy(roomIndex = 1, visitedRooms = setOf(0, 1))

    @Test
    fun `nella prima stanza il biglietto non c'è, dalla seconda sì e uno solo`() {
        val before = start(rooms)
        assertNull(before.copy(visitedRooms = setOf(1)).withNote(rooms).note)
        val found = before.withNote(rooms)
        assertEquals(NoteTip.LAMP, found.note?.tip)
        assertEquals(found, found.withNote(rooms))
    }

    @Test
    fun `la spia in più è su un mobile con il tempo, in una stanza ancora da visitare`() {
        val before = start(rooms)
        val found = before.withNote(rooms)
        val lamp = (found.lamps - before.lamps).single()
        assertEquals(Content.EXTRA_TIME, found.contents[lamp])
        assertEquals(found.note?.roomIndex, lamp.roomIndex)
        assertTrue(lamp.roomIndex !in before.visitedRooms)
    }

    @Test
    fun `se ci sono trappole nascoste il biglietto le mostra`() {
        val withTraps = List(5) { plain } + trapped + last
        val found = start(withTraps).withNote(withTraps)
        assertEquals(Note(NoteTip.TRAPS, 5), found.note)
        assertTrue(5 in found.foundTraps)
        assertEquals(NoteTip.LAMP, start(withTraps).copy(foundTraps = setOf(5)).withNote(withTraps).note?.tip)
    }

    @Test
    fun `senza più niente da consigliare il biglietto non c'è`() {
        assertNull(start(rooms).copy(finishedRooms = (0..5).toSet()).withNote(rooms).note)
    }
}
