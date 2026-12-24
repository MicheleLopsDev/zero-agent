package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.util.lerp
import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.FinalRun
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.LEVER_DISTANCE
import io.github.michelelopsdev.zeroagent.core.Robot
import io.github.michelelopsdev.zeroagent.core.Room
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.Trap
import io.github.michelelopsdev.zeroagent.core.TrapKind
import io.github.michelelopsdev.zeroagent.core.TrapSpot

// Il percorso finale: la cabina del rivale, i punti di ripresa e le trappole.

/** Le parti che cambiano: trappole e rivale alle leve. */
fun DrawScope.drawRun(state: GameState, before: Room, blend: Float, previous: FinalRun, rival: AgentSprites, viewport: RoomViewport, frameNanos: Long) {
    val run = state.finalRun ?: return
    val room = state.room
    room.map.traps.forEachIndexed { index, spot ->
        val trap = room.traps.find { it.index == index }
        when (spot.kind) {
            TrapKind.TRAPDOOR -> drawTrapdoor(spot, trap, viewport, frameNanos)
            TrapKind.BEAM -> if (trap != null) drawWallBeam(spot, trap, viewport, frameNanos)
            TrapKind.ROBOT -> if (trap?.isWarning == true && isBlinkOn(frameNanos)) drawWakeUp(room.robots[checkNotNull(spot.robotIndex)], viewport)
        }
    }
    val cabin = room.map.cabin ?: return
    val x = if (before.map === room.map) lerp(previous.rivalX, run.rivalX, blend) else run.rivalX
    val isRunning = run.rivalX != previous.rivalX
    val image = if (isRunning) rival.runAt(x) else rival.search[(frameNanos / SEARCH_POSE_NANOS % 2).toInt()]
    drawSprite(image, x, cabin.floor, AGENT_SCALE, viewport, isFlipped = run.rivalX < previous.rivalX)
}

/** Chiusa è un pezzo di pavimento con il bordo ambra; prima di aprirsi lampeggia, aperta resta solo il buco. */
private fun DrawScope.drawTrapdoor(spot: TrapSpot, trap: Trap?, viewport: RoomViewport, frameNanos: Long) {
    val cell = viewport.cell.toFloat()
    val topLeft = Offset(viewport.x(spot.from), viewport.y(spot.y))
    val size = Size((spot.to - spot.from) * cell, cell)
    if (trap != null && !trap.isWarning) {
        // Le due ante, aperte verso il basso.
        for (x in listOf(topLeft.x, topLeft.x + size.width - cell * 0.18f)) drawRect(BunkerColors.Amber, Offset(x, topLeft.y), Size(cell * 0.18f, cell * 1.2f))
        return
    }
    val isLit = trap != null && isBlinkOn(frameNanos)
    drawRect(if (isLit) BunkerColors.Alarm else BunkerColors.Steel, topLeft, size.copy(height = cell * 0.5f))
    drawRect(if (isLit) BunkerColors.Paper else BunkerColors.Amber, topLeft, size.copy(height = cell * 0.12f))
    val middle = topLeft.x + size.width / 2
    drawLine(BunkerColors.Outline, Offset(middle, topLeft.y), Offset(middle, topLeft.y + cell * 0.5f), cell * 0.08f)
}

private fun DrawScope.drawWallBeam(spot: TrapSpot, trap: Trap, viewport: RoomViewport, frameNanos: Long) {
    val cell = viewport.cell.toFloat()
    val y = viewport.y(spot.y - Robot.BEAM_HEIGHT)
    val from = Offset(viewport.x(spot.from), y)
    val to = Offset(viewport.x(spot.to), y)
    if (trap.isWarning) {
        if (isBlinkOn(frameNanos)) drawLine(BunkerColors.Alarm, from, to, cell * 0.06f, alpha = 0.7f)
        return
    }
    drawLine(BunkerColors.Alarm, from, to, cell * 0.34f, alpha = 0.5f)
    drawLine(BunkerColors.Paper, from, to, cell * 0.12f)
}

private fun DrawScope.drawWakeUp(robot: Robot, viewport: RoomViewport) {
    val center = Offset(viewport.x(robot.x), viewport.y(robot.patrol.y - 1.35f))
    drawCircle(BunkerColors.Alarm, viewport.cell * 0.4f, center, alpha = 0.35f)
    drawCircle(BunkerColors.Alarm, viewport.cell * 0.16f, center)
}

// Le parti ferme, disegnate una volta sola con lo sfondo.

internal fun DrawScope.drawGlass(column: Int, row: Int, viewport: RoomViewport) {
    val cell = viewport.cell.toFloat()
    val topLeft = Offset(viewport.x(column + 0.35f), viewport.y(row.toFloat()))
    drawRect(BunkerColors.Paper, topLeft, Size(cell * 0.3f, cell), alpha = 0.22f)
    drawLine(BunkerColors.Paper, topLeft, topLeft + Offset(0f, cell), cell * 0.06f, alpha = 0.7f)
}

/** Una pedana con un fulmine: qui ci si ricarica e da qui si riparte. */
internal fun DrawScope.drawCheckpoint(column: Int, row: Int, viewport: RoomViewport) {
    val cell = viewport.cell.toFloat()
    val floor = viewport.y(row + 1f)
    val left = viewport.x(column - 0.2f)
    drawRect(BunkerColors.Light, Offset(left, floor - cell * 0.14f), Size(cell * 1.4f, cell * 0.14f))
    drawRect(BunkerColors.Light, Offset(left, floor - cell * 1.9f), Size(cell * 1.4f, cell * 1.8f), alpha = 0.12f)
    val x = viewport.x(column + 0.5f)
    val y = floor - cell * 2.3f
    val bolt = Path().apply {
        moveTo(x + cell * 0.12f, y - cell * 0.35f)
        lineTo(x - cell * 0.2f, y + cell * 0.08f)
        lineTo(x - cell * 0.02f, y + cell * 0.08f)
        lineTo(x - cell * 0.12f, y + cell * 0.38f)
        lineTo(x + cell * 0.2f, y - cell * 0.06f)
        lineTo(x + cell * 0.02f, y - cell * 0.06f)
        close()
    }
    drawPath(bolt, BunkerColors.Light)
}

/** La bocca da cui parte il raggio, attaccata al muro. */
internal fun DrawScope.drawEmitter(column: Int, row: Int, map: RoomMap, viewport: RoomViewport) {
    val cell = viewport.cell.toFloat()
    val y = viewport.y(row + 1f - Robot.BEAM_HEIGHT)
    val isOnLeft = map.plan.cellAt(column, row) == Cell.BEAM_TO_RIGHT
    val left = if (isOnLeft) viewport.x(column.toFloat()) else viewport.x(column + 1f) - cell * 0.35f
    drawRect(BunkerColors.Steel, Offset(left, y - cell * 0.25f), Size(cell * 0.35f, cell * 0.5f))
    drawCircle(BunkerColors.Alarm, cell * 0.1f, Offset(if (isOnLeft) left + cell * 0.35f else left, y))
}

/** Le tre leve dietro al rivale, una per tipo di trappola, su un quadro acceso. */
internal fun DrawScope.drawLevers(column: Int, row: Int, viewport: RoomViewport) {
    val cell = viewport.cell.toFloat()
    val floor = viewport.y(row + 1f)
    for ((index, color) in listOf(BunkerColors.Alarm, BunkerColors.Amber, BunkerColors.Light).withIndex()) {
        val x = viewport.x(column + 0.5f + (index - 1) * LEVER_DISTANCE)
        drawRect(BunkerColors.Platform, Offset(x - cell * 0.28f, floor - cell * 1.5f), Size(cell * 0.56f, cell * 0.8f))
        drawLine(BunkerColors.Steel, Offset(x, floor - cell * 1.1f), Offset(x + cell * 0.2f, floor - cell * 1.7f), cell * 0.1f)
        drawCircle(color, cell * 0.14f, Offset(x + cell * 0.2f, floor - cell * 1.7f))
    }
}
