package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.RoomPlan
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Le stanze del gioco, lette da rooms.json nell'ordine del file. */
object RoomLibrary {
    fun load(): List<RoomPlan> {
        val text = checkNotNull(javaClass.getResource("/rooms.json")) { "Manca rooms.json" }.readText()
        return Json.decodeFromString<RoomsFile>(text).rooms.map { RoomPlan.parse(it.id, it.name, it.rows) }
    }
}

@Serializable
private class RoomsFile(val version: Int, val rooms: List<StoredRoom>)

@Serializable
private class StoredRoom(val id: String, val name: String, val rows: List<String>)
