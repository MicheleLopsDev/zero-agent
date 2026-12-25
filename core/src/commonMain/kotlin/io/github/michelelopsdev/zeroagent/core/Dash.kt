package io.github.michelelopsdev.zeroagent.core

/** L'Agente X scatta se dal salto non ha più lasciato JUMP e tiene una direzione: in cima, o appena dopo se un soffitto basso ha accorciato la salita. */
internal fun Agent.dashIfPossible(input: GameInput, hasEnergy: Boolean, before: Agent): Agent {
    val startsNow = canDash && !before.canDash
    if (kind != AgentKind.X || !hasEnergy || hasUsedAirMove || !startsNow || input.horizontal == 0) return this
    return copy(facing = input.horizontal, dashSeconds = Tuning.DASH_SECONDS, hasUsedAirMove = true, velocityY = 0f)
}

private val Agent.canDash: Boolean
    get() {
        val secondsSinceJump = secondsSinceGround - Agent.NEVER
        val isHeldSinceJump = secondsSinceJump >= 0f && jumpHeldSeconds >= maxOf(Tuning.DASH_HOLD_SECONDS, secondsSinceJump)
        return !onGround && !isHanging && velocityY >= 0f && isHeldSinceJump
    }

/** Resta alla stessa altezza; alla fine, o contro un muro, ricomincia a cadere. */
internal fun Agent.dash(room: Room): Agent {
    val next = copy(
        x = x + facing * Tuning.DASH_DISTANCE / Tuning.DASH_SECONDS * Game.STEP_SECONDS,
        velocityX = facing * Tuning.RUN_SPEED,
        dashSeconds = (dashSeconds - Game.STEP_SECONDS).coerceAtLeast(0f),
    )
    return if (room.isBlocked(next.box)) copy(velocityX = 0f, dashSeconds = 0f) else next
}
