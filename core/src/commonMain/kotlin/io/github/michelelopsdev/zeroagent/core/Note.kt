package io.github.michelelopsdev.zeroagent.core

import kotlinx.serialization.Serializable

enum class NoteTip {
    /** Una spia in più, sopra un mobile che contiene tempo. */
    LAMP,

    /** Le trappole nascoste di una stanza, da adesso in vista. */
    TRAPS,
}

/** Il biglietto scritto a mano del livello: un consiglio vero su un'altra stanza. */
@Serializable
data class Note(val tip: NoteTip, val roomIndex: Int)

/** Sta nel primo mobile aperto dalla seconda stanza in poi, insieme al resto: così si trova sempre e c'è ancora il tempo di seguirlo. */
internal fun GameState.withNote(rooms: List<RoomMap>): GameState {
    if (note != null || visitedRooms.size < 2) return this
    val others = (rooms.indices - roomIndex - finishedRooms).sortedBy { it in visitedRooms }
    val trapRoom = others.find { index -> index !in foundTraps && rooms[index].electricTraps.any { it.isHidden } }
    if (trapRoom != null) return copy(note = Note(NoteTip.TRAPS, trapRoom), foundTraps = foundTraps + trapRoom)
    val time = others.firstNotNullOfOrNull { index -> contents.keys.find { it.roomIndex == index && contents[it] == Content.EXTRA_TIME && it !in lamps } }
    return if (time == null) this else copy(note = Note(NoteTip.LAMP, time.roomIndex), lamps = lamps + time)
}
