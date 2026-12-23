package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.Side
import io.github.michelelopsdev.zeroagent.core.SpotId
import io.github.michelelopsdev.zeroagent.core.Tuning

/** Una stanza sulla mappa. Finché non ci si entra, resta sconosciuta. */
data class MapRoom(val index: Int, val id: String, val floor: Int, val side: Side, val isVisited: Boolean, val status: RoomStatus)

sealed interface RoomStatus {
    data class Searched(val done: Int, val total: Int) : RoomStatus
    data class Final(val isOpen: Boolean) : RoomStatus
}

/** [furnitureCounts] dice quanti mobili ci sono in ogni stanza; quella senza mobili è la sala finale. */
fun GameState.toMap(roomIds: List<String>, furnitureCounts: List<Int>): List<MapRoom> = places.mapIndexed { index, place ->
    val total = furnitureCounts[index]
    val status = if (total == 0) {
        RoomStatus.Final(isOpen = fragmentsFound == Tuning.FRAGMENTS)
    } else {
        RoomStatus.Searched(done = emptySpots.count { id: SpotId -> id.roomIndex == index }, total)
    }
    MapRoom(index, roomIds[index], place.floor, place.side, index in visitedRooms, status)
}

/** L'ascensore con la mappa del bunker: si tocca una stanza per andarci. */
@Composable
fun ElevatorScreen(
    rooms: List<MapRoom>,
    help: String,
    readFloor: () -> Float,
    onChoose: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.padding(top = 36.dp, bottom = 12.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        GameText(help, color = BunkerColors.Light, maxLines = 2)
        val floors = rooms.maxOf { it.floor } + 1
        Row(Modifier.weight(1f).widthOfMap(), Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f), Arrangement.spacedBy(FLOOR_GAP.dp)) { Floors(rooms, floors, Side.LEFT, onChoose) }
            Shaft(floors, readFloor)
            Column(Modifier.weight(1f), Arrangement.spacedBy(FLOOR_GAP.dp)) { Floors(rooms, floors, Side.RIGHT, onChoose) }
        }
    }
}

private const val FLOOR_GAP = 6

// Ai lati resta lo spazio per pausa e lucchetto.
private fun Modifier.widthOfMap() = padding(horizontal = 72.dp).fillMaxWidth()

@Composable
private fun ColumnScope.Floors(rooms: List<MapRoom>, floors: Int, side: Side, onChoose: (Int) -> Unit) {
    for (floor in 0 until floors) {
        val room = rooms.find { it.floor == floor && it.side == side }
        val place = Modifier.weight(1f).fillMaxWidth()
        if (room == null) Box(place.background(BunkerColors.Outline)) else RoomBox(room, place) { onChoose(room.index) }
    }
}

@Composable
private fun RoomBox(room: MapRoom, modifier: Modifier, onClick: () -> Unit) {
    val isKnown = room.isVisited || room.status is RoomStatus.Final
    Column(
        modifier.background(if (room.isVisited) BunkerColors.Steel else BunkerColors.Wall)
            .border(1.dp, if (isKnown) BunkerColors.Platform else BunkerColors.Steel)
            .clickable(onClick = onClick).padding(horizontal = 8.dp),
        Arrangement.Center, Alignment.CenterHorizontally,
    ) {
        GameText(if (isKnown) stringResource(roomName(room.id)) else "?", size = 16.sp)
        if (isKnown) RoomStatusText(room.status)
    }
}

@Composable
private fun RoomStatusText(status: RoomStatus) = when (status) {
    is RoomStatus.Searched -> GameText(
        stringResource(R.string.map_searched, status.done, status.total),
        color = if (status.done == status.total) BunkerColors.Label else BunkerColors.Light, size = 12.sp,
    )
    is RoomStatus.Final -> GameText(
        stringResource(if (status.isOpen) R.string.map_open else R.string.map_sealed),
        color = if (status.isOpen) BunkerColors.Light else BunkerColors.Alarm, size = 12.sp,
    )
}

/** Il pozzo con la cabina, che scorre leggendo il piano a ogni fotogramma. */
@Composable
private fun Shaft(floors: Int, readFloor: () -> Float) {
    BoxWithConstraints(Modifier.width(64.dp).fillMaxHeight().background(BunkerColors.Outline).border(1.dp, BunkerColors.Steel)) {
        val floorHeight = (maxHeight + FLOOR_GAP.dp) / floors
        Box(
            Modifier.offset { IntOffset(0, (floorHeight.toPx() * readFloor()).toInt()) }
                .fillMaxWidth().height(floorHeight - FLOOR_GAP.dp).padding(6.dp).background(BunkerColors.Amber),
        ) {
            Box(Modifier.fillMaxSize().padding(5.dp).background(BunkerColors.Rock))
            Box(Modifier.align(Alignment.Center).width(3.dp).fillMaxHeight().background(BunkerColors.Amber))
        }
    }
}
