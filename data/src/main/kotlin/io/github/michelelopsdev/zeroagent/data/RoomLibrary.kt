package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.RoomPlan
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Le stanze del gioco, lette da rooms.json: una lista per livello, con in fondo la sala finale o il percorso finale. */
object RoomLibrary {
    /** Il percorso finale è diverso per ogni agente: sfrutta i suoi poteri. */
    fun load(agentKind: AgentKind): List<List<RoomPlan>> {
        val text = checkNotNull(javaClass.getResource("/rooms.json")) { "Manca rooms.json" }.readText()
        return Json.decodeFromString<RoomsFile>(text).levels.map { level ->
            val run = if (agentKind == AgentKind.ZERO) level.zeroRun else level.xRun
            (level.rooms + run).map { RoomPlan.parse(it.id, it.rows) }
        }
    }
}

@Serializable
private class RoomsFile(val version: Int, val levels: List<StoredLevel>)

@Serializable
private class StoredLevel(
    val rooms: List<StoredRoom>,
    val zeroRun: List<StoredRoom> = emptyList(),
    val xRun: List<StoredRoom> = emptyList(),
)

@Serializable
private class StoredRoom(val id: String, val rows: List<String>)
