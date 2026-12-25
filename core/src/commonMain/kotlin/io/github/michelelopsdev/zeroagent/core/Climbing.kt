package io.github.michelelopsdev.zeroagent.core

import kotlin.math.ceil
import kotlin.math.floor

/** Spazio tra l'agente sospeso e la parete. */
private const val WALL_GAP = 0.05f

/**
 * Il bordo che si può afferrare adesso: dopo un salto o uno scatto si sta scendendo, spingendo verso la piattaforma, con le mani alla sua altezza.
 * Chi cammina nel vuoto invece cade.
 * Se il bordo è ancora più vicino ai piedi l'agente ci sale direttamente: vedi `grabLedge`.
 */
internal fun Agent.hangIfPossible(input: GameInput, room: Room): Agent {
    if (!hasJumped || velocityY < 0f || input.horizontal == 0) return this
    val side = input.horizontal
    val column = floor(x + side * HALF_REACH).toInt()
    val row = ceil(y - Tuning.HANG_HEIGHT).toInt()
    val ledge = Ledge(column, row, side)
    val isAtHands = y - row > Tuning.LEDGE_GRAB
    val isEdge = room.map.isSolid(column, row) && !room.isBlocked(ledge.standingBox) && !room.isBlocked(ledge.hangingBox)
    if (!isAtHands || !isEdge || ledge == releasedLedge) return this
    return copy(x = ledge.hangingX, y = row + Tuning.HANG_HEIGHT, velocityX = 0f, velocityY = 0f, facing = side, ledge = ledge)
}

/** Su per salire, giù per lasciarsi cadere, salto per staccarsi dalla parete. */
internal fun Agent.hang(input: GameInput, ledge: Ledge): Agent = when {
    climbSeconds > 0f || input.vertical < 0 -> climb(ledge)
    input.vertical > 0 -> release(ledge)
    secondsSinceJumpPress == 0f -> release(ledge).copy(facing = -ledge.side, velocityX = -ledge.side * Tuning.RUN_SPEED).takeOff()
    else -> this
}

private fun Agent.climb(ledge: Ledge): Agent {
    val seconds = climbSeconds + Game.STEP_SECONDS
    if (seconds < Tuning.CLIMB_SECONDS) return copy(climbSeconds = seconds)
    return copy(x = ledge.column + 0.5f, y = ledge.row.toFloat(), ledge = null, climbSeconds = 0f).landed()
}

private fun Agent.release(ledge: Ledge) =
    copy(ledge = null, releasedLedge = ledge, hasUsedAirMove = false, secondsSinceGround = 2 * Tuning.LATE_JUMP_SECONDS)

private val Ledge.hangingX: Float
    get() = if (side > 0) column - Agent.HALF_WIDTH - WALL_GAP else column + 1 + Agent.HALF_WIDTH + WALL_GAP

private val Ledge.hangingBox: Box
    get() = Agent.boxAt(hangingX, row + Tuning.HANG_HEIGHT)

private val Ledge.standingBox: Box
    get() = Agent.boxAt(column + 0.5f, row.toFloat())

private const val HALF_REACH = Agent.HALF_WIDTH + 0.15f
