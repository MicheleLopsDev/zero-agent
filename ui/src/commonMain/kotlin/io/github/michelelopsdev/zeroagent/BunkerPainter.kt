package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.Lift
import io.github.michelelopsdev.zeroagent.core.LiftShaft
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.RoomPlan
import io.github.michelelopsdev.zeroagent.core.Side

/** La parte ferma della stanza: si disegna una volta sola, quando si entra o si apre una porta. */
fun DrawScope.drawBunker(map: RoomMap, openSides: Set<Side>, viewport: RoomViewport) {
    drawRect(BunkerColors.Background)
    drawBackWall(viewport)
    map.shafts.forEach { drawShaft(it, viewport) }
    for (row in 0 until RoomPlan.ROWS) for (column in 0 until RoomPlan.COLUMNS) {
        when (map.plan.cellAt(column, row)) {
            Cell.WALL -> drawRock(column, row, viewport)
            Cell.PLATFORM -> drawPlatform(map, column, row, viewport)
            Cell.GLASS -> drawGlass(column, row, viewport)
            Cell.CHECKPOINT -> drawCheckpoint(column, row, viewport)
            Cell.BEAM_TO_LEFT, Cell.BEAM_TO_RIGHT -> drawEmitter(column, row, map, viewport)
            Cell.CABIN -> drawLevers(column, row, viewport)
            Cell.DOOR -> drawDoor(column, row, isOpen = sideOf(column) in openSides, viewport)
            else -> Unit
        }
    }
}

private fun sideOf(column: Int) = if (column == 0) Side.LEFT else Side.RIGHT

private fun DrawScope.drawBackWall(viewport: RoomViewport) {
    val topLeft = Offset(viewport.left.toFloat(), viewport.top.toFloat())
    val size = Size(viewport.width.toFloat(), viewport.height.toFloat())
    drawRect(BunkerColors.Wall, topLeft, size)
    val glow = listOf(BunkerColors.PlatformTop.copy(alpha = 0.35f), Color.Transparent)
    drawRect(Brush.radialGradient(glow, center = topLeft + Offset(size.width / 2, size.height * 0.6f), radius = size.width * 0.5f), topLeft, size)
    val seam = viewport.cell * 0.05f
    for (column in 4 until RoomPlan.COLUMNS step 4) {
        drawLine(BunkerColors.Outline, Offset(viewport.x(column.toFloat()), viewport.y(1f)), Offset(viewport.x(column.toFloat()), viewport.y(RoomPlan.ROWS.toFloat())), seam)
    }
}

private fun DrawScope.drawShaft(shaft: LiftShaft, viewport: RoomViewport) {
    val width = viewport.cell * 0.06f
    for (side in listOf(0.15f, Lift.WIDTH - 0.15f)) {
        val x = viewport.x(shaft.column + side)
        drawLine(BunkerColors.Steel, Offset(x, viewport.y(shaft.stops.first().toFloat())), Offset(x, viewport.y(shaft.stops.last() + 1f)), width)
    }
}

private fun DrawScope.drawRock(column: Int, row: Int, viewport: RoomViewport) {
    val cell = viewport.cell.toFloat()
    val topLeft = Offset(viewport.x(column.toFloat()), viewport.y(row.toFloat()))
    // I muri dentro la stanza sono più chiari: devono staccare dallo sfondo.
    val isInside = row > 0 && column in 1 until RoomPlan.COLUMNS - 1
    drawRect(if (isInside) BunkerColors.PlatformTop else BunkerColors.Rock, topLeft, Size(cell, cell))
    drawLine(BunkerColors.Outline, topLeft, topLeft + Offset(cell, 0f), cell * 0.05f)
}

private fun DrawScope.drawPlatform(map: RoomMap, column: Int, row: Int, viewport: RoomViewport) {
    val cell = viewport.cell.toFloat()
    val topLeft = Offset(viewport.x(column.toFloat()), viewport.y(row.toFloat()))
    if (row > 0 && map.plan.cellAt(column, row - 1) == Cell.PLATFORM) {
        drawRect(BunkerColors.Steel, topLeft, Size(cell, cell))
        return
    }
    drawRect(BunkerColors.Platform, topLeft, Size(cell, cell))
    clipRect(topLeft.x, topLeft.y, topLeft.x + cell, topLeft.y + cell) {
        drawPath(slantedStripe(topLeft + Offset(cell * 0.1f, cell * 0.5f), cell * 0.55f, cell * 0.32f), BunkerColors.Rock)
    }
    drawRect(BunkerColors.PlatformTop, topLeft, Size(cell, cell * 0.33f))
    val line = cell * 0.05f
    for (y in listOf(0f, 0.33f, 1f)) drawLine(BunkerColors.Outline, topLeft + Offset(0f, cell * y), topLeft + Offset(cell, cell * y), line)
}

/** Aperta: un passaggio buio con una freccia. Chiusa: una lastra d'acciaio. */
private fun DrawScope.drawDoor(column: Int, row: Int, isOpen: Boolean, viewport: RoomViewport) {
    val cell = viewport.cell.toFloat()
    val topLeft = Offset(viewport.x(column.toFloat()), viewport.y(row.toFloat()))
    drawRect(if (isOpen) BunkerColors.Outline else BunkerColors.Steel, topLeft, Size(cell, cell))
    if (!isOpen) {
        drawRect(BunkerColors.Outline, topLeft, Size(cell, cell), style = Stroke(cell * 0.08f))
        return
    }
    val direction = if (column == 0) -1 else 1
    val center = topLeft + Offset(cell / 2, cell / 2)
    val arrow = Path().apply {
        moveTo(center.x - direction * cell * 0.18f, center.y - cell * 0.25f)
        lineTo(center.x + direction * cell * 0.2f, center.y)
        lineTo(center.x - direction * cell * 0.18f, center.y + cell * 0.25f)
        close()
    }
    drawPath(arrow, BunkerColors.Amber)
}

/** Il montacarichi è ambra: è l'unica piattaforma che si muove. */
fun DrawScope.drawLift(column: Int, row: Float, viewport: RoomViewport) {
    val cell = viewport.cell.toFloat()
    val topLeft = Offset(viewport.x(column.toFloat()), viewport.y(row))
    val size = Size(cell * Lift.WIDTH, cell * 0.7f)
    drawRect(BunkerColors.Amber, topLeft, size)
    clipRect(topLeft.x, topLeft.y, topLeft.x + size.width, topLeft.y + size.height) {
        for (index in 0..5) drawPath(slantedStripe(topLeft + Offset(cell * (index * 0.55f), 0f), cell * 0.5f, size.height), BunkerColors.Rock)
    }
    drawRoundRect(BunkerColors.Outline, topLeft, size, CornerRadius(cell * 0.05f), Stroke(cell * 0.06f))
}

private fun slantedStripe(topLeft: Offset, width: Float, height: Float) = Path().apply {
    moveTo(topLeft.x + width * 0.35f, topLeft.y)
    lineTo(topLeft.x + width, topLeft.y)
    lineTo(topLeft.x + width * 0.65f, topLeft.y + height)
    lineTo(topLeft.x, topLeft.y + height)
    close()
}
