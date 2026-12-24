package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import io.github.michelelopsdev.zeroagent.core.Robot
import io.github.michelelopsdev.zeroagent.core.RobotKind
import io.github.michelelopsdev.zeroagent.core.RobotMode
import io.github.michelelopsdev.zeroagent.core.ElectricTrap
import io.github.michelelopsdev.zeroagent.core.Tuning

private const val ARC_NANOS = 90_000_000L
private const val SPARK_EVERY_NANOS = 1_000_000_000L
private const val SPARK_NANOS = 180_000_000L

/** Una trappola visibile è una piastra percorsa da archi; una nascosta si tradisce con una scintilla al secondo. */
fun DrawScope.drawElectricTrap(trap: ElectricTrap, isVisible: Boolean, viewport: RoomViewport, frameNanos: Long) {
    val cell = viewport.cell.toFloat()
    val floor = viewport.y(trap.floor)
    if (!isVisible) {
        val spark = Offset(viewport.x(trap.column + 0.35f), floor)
        if (frameNanos % SPARK_EVERY_NANOS < SPARK_NANOS) drawArc(spark, spark + Offset(cell * 0.3f, 0f), cell * 0.3f, cell * 0.06f, frameNanos)
        return
    }
    val left = viewport.x(trap.column + 0.05f)
    val right = viewport.x(trap.column + trap.length - 0.05f)
    drawRect(BunkerColors.Outline, Offset(left, floor), Size(right - left, cell * 0.22f))
    drawRect(BunkerColors.Electric, Offset(left, floor - cell * 0.1f), Size(right - left, cell * 0.5f), alpha = 0.18f)
    // Un morsetto a ogni estremità, e fra i due l'arco.
    for (x in listOf(left, right - cell * 0.14f)) drawRect(BunkerColors.Electric, Offset(x, floor - cell * 0.28f), Size(cell * 0.14f, cell * 0.36f))
    val from = Offset(left + cell * 0.1f, floor - cell * 0.2f)
    drawArc(from, Offset(right - cell * 0.1f, from.y), cell * 0.36f, cell * 0.07f, frameNanos)
}

/** L'alone di un robot che sta per sparare: cresce finché parte il colpo. */
fun DrawScope.drawChargeGlow(robot: Robot, x: Float, viewport: RoomViewport) {
    val isSparker = robot.patrol.kind == RobotKind.SPARKER
    val color = if (isSparker) BunkerColors.Electric else BunkerColors.Alarm
    val charge = robot.seconds / if (isSparker) Tuning.SPARK_CHARGE_SECONDS else Tuning.BEAM_CHARGE_SECONDS
    val center = Offset(viewport.x(x), viewport.y(robot.patrol.y - 0.6f))
    val radius = viewport.cell * (0.9f + 0.6f * charge)
    drawCircle(Brush.radialGradient(listOf(color.copy(alpha = 0.35f + 0.6f * charge), Color.Transparent), center, radius), radius, center)
}

/** Le due bobine del robot elettrificato. Da scarico sono spente; quando scarica l'arco parte da qui. */
fun DrawScope.drawCoils(robot: Robot, x: Float, hasLight: Boolean, isStopped: Boolean, viewport: RoomViewport, frameNanos: Long) {
    val cell = viewport.cell.toFloat()
    val isCharged = hasLight && !isStopped && (robot.mode != RobotMode.PATROL || robot.seconds == 0f)
    val tops = listOf(-0.32f, 0.32f).map { Offset(viewport.x(x + it), viewport.y(robot.patrol.y - 1.3f)) }
    for (top in tops) {
        drawLine(BunkerColors.Platform, top + Offset(0f, cell * 0.45f), top, cell * 0.1f)
        drawCircle(if (isCharged) BunkerColors.Electric else BunkerColors.Platform, cell * 0.13f, top)
    }
    if (isCharged) drawArc(tops.first(), tops.last(), cell * 0.25f, cell * 0.04f, frameNanos)
    if (robot.beam == null || isStopped) return
    val from = Offset(viewport.x(x + robot.facing * Robot.HALF_WIDTH), viewport.y(robot.patrol.y - Robot.BEAM_HEIGHT))
    drawArc(from, Offset(viewport.x(robot.beamEnd), from.y), cell * 0.5f, cell * 0.1f, frameNanos)
}

/** Un arco a zig-zag, che cambia forma di continuo senza lampeggiare. */
fun DrawScope.drawArc(from: Offset, to: Offset, height: Float, width: Float, frameNanos: Long) {
    val steps = ((to.x - from.x) / height * 2.5f).let { if (it < 0) -it else it }.toInt().coerceAtLeast(3)
    val shape = (frameNanos / ARC_NANOS).toInt()
    val path = Path().apply {
        moveTo(from.x, from.y)
        for (step in 1 until steps) {
            val bend = ((step * 7 + shape * 5) % 9 / 8f - 0.5f) * height
            lineTo(from.x + (to.x - from.x) * step / steps, from.y + (to.y - from.y) * step / steps + bend)
        }
        lineTo(to.x, to.y)
    }
    drawPath(path, BunkerColors.Electric, alpha = 0.45f, style = Stroke(width * 2.6f))
    drawPath(path, BunkerColors.Paper, style = Stroke(width))
}
