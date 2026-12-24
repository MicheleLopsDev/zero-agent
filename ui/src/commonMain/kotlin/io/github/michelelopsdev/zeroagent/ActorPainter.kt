package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.util.lerp
import io.github.michelelopsdev.zeroagent.core.Agent
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Bonus
import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.Content
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.Ledge
import io.github.michelelopsdev.zeroagent.core.Lure
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.Rival
import io.github.michelelopsdev.zeroagent.core.RivalAction
import io.github.michelelopsdev.zeroagent.core.Robot
import io.github.michelelopsdev.zeroagent.core.RobotKind
import io.github.michelelopsdev.zeroagent.core.RobotMode
import io.github.michelelopsdev.zeroagent.core.Shot
import io.github.michelelopsdev.zeroagent.core.Spot
import io.github.michelelopsdev.zeroagent.core.SpotId
import io.github.michelelopsdev.zeroagent.core.Tuning
import kotlin.math.floor

internal const val AGENT_SCALE = 1 / 92f
private const val ROBOT_SCALE = 1 / 150f
private const val EMPTY_ALPHA = 0.35f
private const val INVISIBLE_ALPHA = 0.4f
private const val BLINK_NANOS = 100_000_000L
internal const val SEARCH_POSE_NANOS = 250_000_000L
const val RUN_POSES_PER_CELL = 2.4f
private const val GUN_LENGTH = 0.65f
private const val GUN_RISE = 0.25f
private const val LURE_ARC = 1f
private const val LURE_WAVE_NANOS = 900_000_000L
private const val STOP_WARNING_SECONDS = 3f
private const val EMP_WARNING_SECONDS = 1f
private const val INVISIBLE_WARNING_SECONDS = 1f

/** Tutto ciò che cambia a ogni fotogramma: mobili, montacarichi, robot e agente. */
fun DrawScope.drawActors(loop: GameLoop, sprites: Sprites, icons: Map<Content, Painter>, viewport: RoomViewport, frameNanos: Long) {
    val state = loop.current
    val previous = loop.previous
    // Entrando in una stanza non c'è una posizione precedente da cui partire.
    val before = if (previous.room.map === state.room.map && previous.phase == state.phase) previous.room else state.room

    for (trap in state.room.map.electricTraps) drawElectricTrap(trap, state.isVisible(trap), viewport, frameNanos)
    if (state.finalRun != null) drawRun(state, before, loop.blend, previous.finalRun ?: state.finalRun!!, sprites.of(state.agentKind.rival), viewport, frameNanos)
    state.room.map.spots.forEachIndexed { index, spot -> drawSpot(spot, index, state, sprites, icons, viewport) }
    state.room.lifts.forEachIndexed { index, lift ->
        drawLift(lift.shaft.column, lerp(before.lifts[index].y, lift.y, loop.blend), viewport)
    }
    state.room.robots.forEachIndexed { index, now ->
        val x = lerp(before.robots[index].x, now.x, loop.blend)
        val robot = now.copy(floor = now.floor.copy(y = lerp(before.robots[index].floor.y, now.floor.y, loop.blend)))
        val hasLight = hasLight(state.room.robotStopSeconds, STOP_WARNING_SECONDS, frameNanos) &&
            hasLight(robot.offSeconds, EMP_WARNING_SECONDS, frameNanos)
        val isBeamer = robot.patrol.kind == RobotKind.BEAMER
        val isSparker = robot.patrol.kind == RobotKind.SPARKER
        val isStopped = state.room.robotStopSeconds > 0f
        // Prima di sparare si illumina tutto, sempre di più.
        if ((isBeamer || isSparker) && robot.mode == RobotMode.WARNING && !isStopped && !robot.isOff) drawChargeGlow(robot, x, viewport)
        // Chi va verso un'esca non guarda nient'altro.
        if (hasLight && !isBeamer && !isSparker && state.room.lure?.attracts(robot) != true) drawSight(robot, x, isAlarmed = robot.mode != RobotMode.PATROL, viewport)
        val image = if (robot.patrol.kind == RobotKind.SENTINEL) sprites.sentinel else sprites.robot
        drawSprite(image, x, robot.floor.y, ROBOT_SCALE, viewport, isFlipped = robot.facing > 0)
        if (isBeamer) drawBeamer(robot, x, hasLight, isStopped, viewport, frameNanos)
        if (isSparker) drawCoils(robot, x, hasLight, isStopped, viewport, frameNanos)
    }
    state.room.lure?.let { drawLure(it, icons.getValue(Content.LURE), viewport, frameNanos) }
    state.room.rival?.let { rival ->
        drawRival(rival, x = lerp(before.rival?.x ?: rival.x, rival.x, loop.blend), sprites.of(state.agentKind.rival), viewport, frameNanos)
    }
    val agent = state.room.agent
    val x = lerp(before.agent.x, agent.x, loop.blend)
    val y = lerp(before.agent.y, agent.y, loop.blend)
    // Lampeggia dopo una cattura, finché non si riparte, e quando il rampino lo ha appena salvato.
    val isBlinking = state.phase == Phase.CAUGHT || state.room.safeSeconds > 0f
    val isVisible = !isBlinking || isBlinkOn(frameNanos)
    if (state.bonus == Bonus.SHIELD) drawShield(x, y, viewport)
    if (isVisible) drawAgent(agent.copy(x = x, y = y), state, loop.stillSeconds, sprites, viewport, frameNanos)
    state.room.shot?.let { drawShot(it, viewport) }
}

/** Il contorno chiaro di chi ha uno scudo in mano. */
private fun DrawScope.drawShield(x: Float, y: Float, viewport: RoomViewport) {
    val cell = viewport.cell
    val size = Size(cell * 1.5f, cell * 2.3f)
    val topLeft = Offset(viewport.x(x) - size.width / 2, viewport.y(y - Agent.HEIGHT / 2) - size.height / 2)
    drawOval(BunkerColors.Light, topLeft, size, alpha = 0.15f)
    drawOval(BunkerColors.Light, topLeft, size, alpha = 0.7f, style = Stroke(cell * 0.06f))
}

/** I robot fermi o spenti non hanno luce; prima di ripartire lampeggia, per avvisare. */
private fun hasLight(stopSeconds: Float, warningSeconds: Float, frameNanos: Long) =
    stopSeconds == 0f || (stopSeconds < warningSeconds && isBlinkOn(frameNanos))

/** Il lampo della pistola EMP, dalla canna fino a dove arriva. */
private fun DrawScope.drawShot(shot: Shot, viewport: RoomViewport) {
    val cell = viewport.cell.toFloat()
    val direction = if (shot.toX > shot.fromX) 1 else -1
    val from = Offset(viewport.x(shot.fromX + direction * GUN_LENGTH), viewport.y(shot.y - GUN_RISE))
    val to = Offset(viewport.x(shot.toX), from.y)
    val strength = shot.seconds / Tuning.SHOT_SECONDS
    drawLine(BunkerColors.PlatformTop, from, to, cell * 0.3f * strength)
    drawLine(BunkerColors.Paper, from, to, cell * 0.1f * strength)
    drawCircle(BunkerColors.Paper, cell * 0.35f * strength, to, alpha = 0.7f)
}

/** L'antenna che distingue il robot con il raggio. Mentre carica si accende e una linea sottile mostra dove colpirà. */
private fun DrawScope.drawBeamer(robot: Robot, x: Float, hasLight: Boolean, isStopped: Boolean, viewport: RoomViewport, frameNanos: Long) {
    val cell = viewport.cell.toFloat()
    val top = Offset(viewport.x(x), viewport.y(robot.floor.y - 1.45f))
    val isCharging = robot.mode == RobotMode.WARNING && hasLight && !isStopped
    val beam = robot.beam.takeIf { !isStopped }
    val isLit = beam != null || (isCharging && isBlinkOn(frameNanos))
    drawLine(BunkerColors.Platform, top + Offset(0f, cell * 0.55f), top, cell * 0.08f)
    drawCircle(if (isLit) BunkerColors.Alarm else BunkerColors.Platform, cell * 0.16f, top)
    if (isLit) drawCircle(BunkerColors.Alarm, cell * 0.36f, top, alpha = 0.35f)

    val from = Offset(viewport.x(x + robot.facing * Robot.HALF_WIDTH), viewport.y(robot.floor.y - Robot.BEAM_HEIGHT))
    val to = Offset(viewport.x(robot.beamEnd), from.y)
    if (isCharging) drawLine(BunkerColors.Alarm, from, to, cell * 0.04f, alpha = 0.6f)
    if (beam != null) {
        drawLine(BunkerColors.Alarm, from, to, cell * 0.34f, alpha = 0.5f)
        drawLine(BunkerColors.Paper, from, to, cell * 0.12f)
    }
}

/** L'esca: prima vola ad arco, poi manda onde da dove è caduta. */
private fun DrawScope.drawLure(lure: Lure, icon: Painter, viewport: RoomViewport, frameNanos: Long) {
    val cell = viewport.cell.toFloat()
    val arc = LURE_ARC * 4 * lure.flight * (1 - lure.flight)
    val center = Offset(viewport.x(lerp(lure.fromX, lure.x, lure.flight)), viewport.y(lerp(lure.fromY, lure.y - 0.45f, lure.flight) - arc))
    if (lure.flight == 1f) {
        val wave = frameNanos % LURE_WAVE_NANOS / LURE_WAVE_NANOS.toFloat()
        drawCircle(BunkerColors.Light, cell * (0.4f + wave), center, alpha = 0.7f * (1 - wave), style = Stroke(cell * 0.06f))
    }
    translate(center.x - cell * 0.45f, center.y - cell * 0.45f) { with(icon) { draw(Size(cell * 0.9f, cell * 0.9f)) } }
}

internal fun isBlinkOn(frameNanos: Long) = frameNanos / BLINK_NANOS % 2 == 0L

/** Il rivale e la porta di servizio da cui passa, che lampeggia finché si apre. */
private fun DrawScope.drawRival(rival: Rival, x: Float, sprites: AgentSprites, viewport: RoomViewport, frameNanos: Long) {
    val cell = viewport.cell.toFloat()
    val topLeft = Offset(viewport.x(rival.doorX - 0.6f), viewport.y(rival.terminal.floor - 2f))
    val size = Size(cell * 1.2f, cell * 2f)
    val isArriving = rival.action == RivalAction.ARRIVING
    drawRect(BunkerColors.Outline, topLeft, size)
    if (!isArriving || isBlinkOn(frameNanos)) drawRect(BunkerColors.Alarm, topLeft, size, style = Stroke(cell * 0.08f))
    if (isArriving) return

    val image = when (rival.action) {
        RivalAction.LOCKING -> sprites.search[(frameNanos / SEARCH_POSE_NANOS % 2).toInt()]
        else -> sprites.runAt(x)
    }
    drawSprite(image, x, rival.terminal.floor, AGENT_SCALE, viewport, isFlipped = rival.facing < 0)
}

internal fun AgentSprites.runAt(x: Float) = run[floor(x * RUN_POSES_PER_CELL).toInt().mod(run.size)]

private fun DrawScope.drawSpot(spot: Spot, index: Int, state: GameState, sprites: Sprites, icons: Map<Content, Painter>, viewport: RoomViewport) {
    val image = if (spot.kind == Cell.FURNITURE) sprites.furniture[index % sprites.furniture.size] else sprites.terminal
    val id = SpotId(state.roomIndex, spot)
    val isEmpty = id in state.emptySpots
    drawSprite(image, spot.x, spot.floor, AGENT_SCALE, viewport, alpha = if (isEmpty) EMPTY_ALPHA else 1f)
    val cell = viewport.cell.toFloat()
    val isReachable = spot == state.reachableSpot
    when {
        spot.kind == Cell.TERMINAL -> drawLamp(spot, if (id in state.unlockedTerminals) BunkerColors.Paper else BunkerColors.Alarm, viewport)
        isEmpty -> Unit
        state.visibleContent(id) != null -> icons[state.visibleContent(id)]?.let { icon ->
            // Più in alto quando sotto c'è la barra della ricerca.
            val rise = if (isReachable) 3.3f else 2.6f
            translate(viewport.x(spot.x) - cell * 0.42f, viewport.y(spot.floor - rise)) { with(icon) { draw(Size(cell * 0.84f, cell * 0.84f)) } }
        }
        else -> {
            if (state.isMarkedOnMap(id)) drawMark(spot, viewport)
            if (id in state.lamps) drawLamp(spot, BunkerColors.Light, viewport)
        }
    }
    if (!isReachable) return

    val topLeft = Offset(viewport.x(spot.x) - cell * 0.6f, viewport.y(spot.floor - 2.35f))
    val size = Size(cell * 1.2f, cell * 0.22f)
    drawRect(BunkerColors.Outline, topLeft, size)
    drawRect(BunkerColors.Light, topLeft, size.copy(width = size.width * state.searchProgress.coerceIn(0f, 1f)))
    drawRect(BunkerColors.Light, topLeft, size, style = Stroke(cell * 0.04f))
}

/** Una spia accesa sopra un mobile o un terminale. */
private fun DrawScope.drawLamp(spot: Spot, color: Color, viewport: RoomViewport) {
    val center = Offset(viewport.x(spot.x), viewport.y(spot.floor - 1.75f))
    drawCircle(color, viewport.cell * 0.4f, center, alpha = 0.25f)
    drawCircle(color, viewport.cell * 0.14f, center)
}

/** Il segno della mappa: qui c'è ancora qualcosa di utile. */
private fun DrawScope.drawMark(spot: Spot, viewport: RoomViewport) {
    val cell = viewport.cell.toFloat()
    val size = Size(cell * 1.3f, cell * 1.7f)
    drawRect(BunkerColors.Light, Offset(viewport.x(spot.x) - size.width / 2, viewport.y(spot.floor) - size.height), size, style = Stroke(cell * 0.06f))
}

private fun DrawScope.drawSight(robot: Robot, x: Float, isAlarmed: Boolean, viewport: RoomViewport) {
    val eye = Offset(viewport.x(x + robot.facing * 0.2f), viewport.y(robot.floor.y - 0.95f))
    val end = viewport.x(x + robot.facing * Tuning.ROBOT_SIGHT)
        .coerceIn(viewport.x(robot.floor.from - 0.5f), viewport.x(robot.floor.to + 0.5f))
    val cone = Path().apply {
        moveTo(eye.x, eye.y)
        lineTo(end, viewport.y(robot.floor.y - 1.2f))
        lineTo(end, viewport.y(robot.floor.y))
        close()
    }
    val color = if (isAlarmed) BunkerColors.Alarm else BunkerColors.Light
    val fade = eye.x + robot.facing * Tuning.ROBOT_SIGHT * viewport.cell
    drawPath(cone, Brush.horizontalGradient(0f to color.copy(alpha = 0.6f), 1f to Color.Transparent, startX = eye.x, endX = fade))
}

private fun DrawScope.drawAgent(agent: Agent, state: GameState, stillSeconds: Float, sprites: Sprites, viewport: RoomViewport, frameNanos: Long) {
    agent.ledge?.let { return drawHangingAgent(agent, it, sprites, viewport) }
    val poses = sprites.of(agent.kind)
    val isNervous = state.secondsLeft < NERVOUS_SECONDS
    val rotation = if (agent.kind != AgentKind.ZERO || agent.onGround || state.room.shot != null) null else agent.rollDegrees()
    val image = when {
        state.searching != null -> poses.search[(frameNanos / SEARCH_POSE_NANOS % 2).toInt()]
        state.room.shot != null -> sprites.shoot
        rotation != null -> sprites.roll
        agent.isDashing -> sprites.dash
        !agent.onGround -> poses.jump
        agent.velocityX != 0f -> poses.runAt(agent.x)
        isWaiting(stillSeconds, isNervous) -> poses.wait.waitingAt(frameNanos, isNervous)
        else -> poses.idle
    }
    if (agent.isDashing) drawDashTrail(agent, viewport)
    // Quando la batteria sta per finire lampeggia, per avvisare.
    val isEnding = state.energy == 0 && agent.invisibleSeconds < INVISIBLE_WARNING_SECONDS
    val isTransparent = agent.isInvisible && (!isEnding || isBlinkOn(frameNanos))
    val alpha = if (isTransparent) INVISIBLE_ALPHA else 1f
    drawSprite(image, agent.x, agent.y, AGENT_SCALE, viewport, alpha, isFlipped = agent.facing < 0, rotation = rotation ?: 0f)
}

/** Le scie dietro all'Agente X mentre scatta. */
private fun DrawScope.drawDashTrail(agent: Agent, viewport: RoomViewport) {
    val cell = viewport.cell.toFloat()
    for ((height, length) in listOf(0.55f to 1.6f, 0.8f to 2.2f, 1.05f to 1.4f)) {
        val from = Offset(viewport.x(agent.x - agent.facing * 0.8f), viewport.y(agent.y - height))
        drawLine(BunkerColors.PlatformTop, from, from - Offset(agent.facing * length * cell, 0f), cell * 0.08f, alpha = 0.7f)
    }
}

/** Sospeso al bordo; mentre si arrampica prima sale, poi si sposta sopra la piattaforma. */
private fun DrawScope.drawHangingAgent(agent: Agent, ledge: Ledge, sprites: Sprites, viewport: RoomViewport) {
    val progress = agent.climbSeconds / Tuning.CLIMB_SECONDS
    val x = lerp(agent.x, ledge.column + 0.5f, ((progress - CLIMB_TURN) / (1 - CLIMB_TURN)).coerceAtLeast(0f))
    val y = lerp(agent.y, ledge.row.toFloat(), (progress / CLIMB_TURN).coerceAtMost(1f))
    val image = if (progress < CLIMB_TURN) sprites.hang else sprites.climb
    drawSprite(image, x, y, AGENT_SCALE, viewport, isFlipped = ledge.side < 0)
}

private const val CLIMB_TURN = 0.6f

/** Il giro della capriola, nella parte centrale di un salto. Null se l'agente è disteso o sta solo cadendo. */
private fun Agent.rollDegrees(): Float? {
    val hasJumped = secondsSinceGround >= Agent.NEVER
    val progress = (secondsSinceGround - Agent.NEVER) / Tuning.JUMP_SECONDS
    return if (hasJumped && progress in 0.15f..0.85f) (progress - 0.15f) / 0.7f * 360f else null
}

internal fun DrawScope.drawSprite(
    image: ImageBitmap,
    x: Float,
    floor: Float,
    scale: Float,
    viewport: RoomViewport,
    alpha: Float = 1f,
    isFlipped: Boolean = false,
    rotation: Float = 0f,
) {
    val unit = viewport.cell * scale
    val size = (Sprites.SIZE * unit).toInt()
    val pivot = Offset(viewport.x(x), viewport.y(floor))
    withTransform({
        if (isFlipped) scale(-1f, 1f, pivot)
        if (rotation != 0f) rotate(rotation, pivot - Offset(0f, ROLL_CENTER * unit))
        translate(pivot.x - Sprites.SIZE / 2 * unit, pivot.y - Sprites.FEET * unit)
    }) {
        drawImage(image, dstOffset = IntOffset.Zero, dstSize = IntSize(size, size), alpha = alpha, filterQuality = FilterQuality.Medium)
    }
}

private const val ROLL_CENTER = 48f
