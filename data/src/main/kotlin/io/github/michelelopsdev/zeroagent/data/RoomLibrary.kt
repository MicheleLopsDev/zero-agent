package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.RoomPlan
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Le stanze del gioco, lette da rooms.json: una lista per livello, con in fondo la sala finale. */
object RoomLibrary {
    fun load(): List<List<RoomPlan>> {
        val text = checkNotNull(javaClass.getResource("/rooms.json")) { "Manca rooms.json" }.readText()
        return Json.decodeFromString<RoomsFile>(text).levels.map { level -> level.rooms.map { RoomPlan.parse(it.id, it.rows) } }
    }
}

@Serializable
private class RoomsFile(val version: Int, val levels: List<StoredLevel>)

@Serializable
private class StoredLevel(val rooms: List<StoredRoom>)

@Serializable
private class StoredRoom(val id: String, val rows: List<String>)
