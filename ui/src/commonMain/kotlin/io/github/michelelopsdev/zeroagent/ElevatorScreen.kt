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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.Side
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.map_bonuses
import io.github.michelelopsdev.zeroagent.resources.map_done
import io.github.michelelopsdev.zeroagent.resources.map_open
import io.github.michelelopsdev.zeroagent.resources.map_sealed
import io.github.michelelopsdev.zeroagent.resources.map_terminals
import kotlin.math.abs
import kotlin.math.sign
import org.jetbrains.compose.resources.stringResource

/** Una stanza sulla mappa. Finché non ci si entra, resta sconosciuta. */
data class MapRoom(val index: Int, val id: String, val floor: Int, val side: Side, val isVisited: Boolean, val status: RoomStatus)

sealed interface RoomStatus {
    /** [bonuses] sono i mobili con ancora qualcosa di utile; si sa solo con la mappa. */
    data class Terminals(val unlocked: Int, val total: Int, val isFinished: Boolean, val bonuses: Int?) : RoomStatus
    data class Final(val isOpen: Boolean) : RoomStatus
}

/** [rooms] sono le stanze del livello; quella senza terminali è la sala finale. */
fun GameState.toMap(rooms: List<RoomMap>): List<MapRoom> = places.mapIndexed { index, place ->
    val total = rooms[index].spots.count { it.kind == Cell.TERMINAL }
    val status = if (total == 0) {
        RoomStatus.Final(isOpen = cipher.isSolved)
    } else {
        RoomStatus.Terminals(
            unlocked = unlockedTerminals.count { it.roomIndex == index },
            total,
            isFinished = index in finishedRooms,
            bonuses = contents.keys.count { it.roomIndex == index && isMarkedOnMap(it) }.takeIf { hasMap },
        )
    }
    MapRoom(index, rooms[index].plan.id, place.floor, place.side, index in visitedRooms, status)
}

/** La stanza da evidenziare premendo una freccia verso l'alto (-1) o il basso (1): la più vicina, se possibile dallo stesso lato. */
fun List<MapRoom>.nextFloor(from: MapRoom, direction: Int): MapRoom =
    filter { (it.floor - from.floor).sign == direction }
        .minWithOrNull(compareBy({ abs(it.floor - from.floor) }, { it.side != from.side })) ?: from

fun List<MapRoom>.across(from: MapRoom, side: Side): MapRoom = find { it.floor == from.floor && it.side == side } ?: from

/**
 * L'ascensore: la mappa del bunker è lo schermo del pad che tiene in mano [agent], disegnato accanto se c'è posto.
 * Si tocca una stanza per andarci. Con la tastiera [selected] è quella evidenziata.
 */
@Composable
fun ElevatorScreen(
    rooms: List<MapRoom>,
    selected: Int?,
    help: String,
    readFloor: () -> Float,
    agent: (@Composable (Modifier) -> Unit)?,
    onChoose: (Int) -> Unit,
    modifier: Modifier = Modifier,
    cipherButton: @Composable () -> Unit,
) {
    Column(modifier.padding(top = 36.dp, bottom = 12.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        Row(Modifier.widthOfMap(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            GameText(help, Modifier.weight(1f), color = BunkerColors.Light, maxLines = 2)
            cipherButton()
        }
        BoxWithConstraints(Modifier.weight(1f).widthOfMap()) {
            val hasPlaceForAgent = maxWidth >= MIN_WIDTH_WITH_AGENT
            val cabinWidth = maxWidth * 0.21f
            Row(Modifier.fillMaxSize(), Arrangement.spacedBy(12.dp)) {
                if (agent != null && hasPlaceForAgent) Cabin(agent, Modifier.width(cabinWidth))
                PadScreen(rooms, selected, readFloor, onChoose, Modifier.weight(1f))
            }
        }
    }
}

/** L'interno della cabina: pannelli, corrimano e l'agente che aspetta. */
@Composable
private fun Cabin(agent: @Composable (Modifier) -> Unit, modifier: Modifier) {
    Box(
        modifier.fillMaxHeight().background(BunkerColors.Wall).border(2.dp, BunkerColors.Steel).drawBehind {
            val panel = size.width / 3
            for (index in 1..2) drawLine(BunkerColors.Outline, Offset(panel * index, 0f), Offset(panel * index, size.height), 2.dp.toPx())
            val rail = size.height * 0.62f
            drawLine(BunkerColors.Platform, Offset(0f, rail), Offset(size.width, rail), 4.dp.toPx())
            val floor = 10.dp.toPx()
            drawRect(BunkerColors.Amber, Offset(0f, size.height - floor), Size(size.width, floor))
        },
        Alignment.BottomCenter,
    ) {
        agent(Modifier.padding(bottom = 4.dp).fillMaxWidth().fillMaxHeight(0.85f))
    }
}

@Composable
private fun PadScreen(rooms: List<MapRoom>, selected: Int?, readFloor: () -> Float, onChoose: (Int) -> Unit, modifier: Modifier) {
    val floors = rooms.maxOf { it.floor } + 1
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier.fillMaxHeight().background(BunkerColors.Outline, shape).border(4.dp, BunkerColors.Steel, shape).padding(12.dp),
        Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f), Arrangement.spacedBy(FLOOR_GAP.dp)) { Floors(rooms, selected, floors, Side.LEFT, onChoose) }
        Shaft(floors, readFloor)
        Column(Modifier.weight(1f), Arrangement.spacedBy(FLOOR_GAP.dp)) { Floors(rooms, selected, floors, Side.RIGHT, onChoose) }
    }
}

private const val FLOOR_GAP = 6
private val MIN_WIDTH_WITH_AGENT = 640.dp

// Ai lati resta lo spazio per pausa e lucchetto.
private fun Modifier.widthOfMap() = padding(horizontal = 72.dp).fillMaxWidth()

@Composable
private fun ColumnScope.Floors(rooms: List<MapRoom>, selected: Int?, floors: Int, side: Side, onChoose: (Int) -> Unit) {
    for (floor in 0 until floors) {
        val room = rooms.find { it.floor == floor && it.side == side }
        val place = Modifier.weight(1f).fillMaxWidth()
        if (room == null) Box(place.background(BunkerColors.Outline)) else RoomBox(room, isSelected = room.index == selected, place) { onChoose(room.index) }
    }
}

@Composable
private fun RoomBox(room: MapRoom, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val isKnown = room.isVisited || room.status is RoomStatus.Final
    val borderColor = when {
        isSelected -> BunkerColors.Amber
        isKnown -> BunkerColors.Platform
        else -> BunkerColors.Steel
    }
    Column(
        modifier.background(if (room.isVisited) BunkerColors.Steel else BunkerColors.Wall)
            .border(if (isSelected) 3.dp else 1.dp, borderColor)
            .clickable(onClick = onClick).padding(horizontal = 8.dp),
        Arrangement.Center, Alignment.CenterHorizontally,
    ) {
        // I nomi lunghi si rimpiccioliscono, invece di finire con i puntini.
        BasicText(
            if (isKnown) stringResource(roomName(room.id)) else "?", style = gameTextStyle(BunkerColors.Paper, 16.sp),
            maxLines = 1, autoSize = TextAutoSize.StepBased(minFontSize = 9.sp, maxFontSize = 16.sp, stepSize = 1.sp),
        )
        // La mappa dice dove cercare anche nelle stanze mai viste.
        if (isKnown || (room.status as? RoomStatus.Terminals)?.bonuses != null) RoomStatusText(room.status)
    }
}

@Composable
private fun RoomStatusText(status: RoomStatus) = when (status) {
    is RoomStatus.Terminals -> {
        val terminals = if (status.isFinished) stringResource(Res.string.map_done) else stringResource(Res.string.map_terminals, status.unlocked, status.total)
        val bonuses = status.bonuses?.let { " · " + stringResource(Res.string.map_bonuses, it) }.orEmpty()
        GameText(terminals + bonuses, color = if (status.isFinished) BunkerColors.Label else BunkerColors.Light, size = 12.sp)
    }
    is RoomStatus.Final -> GameText(
        stringResource(if (status.isOpen) Res.string.map_open else Res.string.map_sealed),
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
