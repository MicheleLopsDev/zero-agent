package io.github.michelelopsdev.zeroagent.core

/** L'Agente X scatta se in cima al salto si tiene ancora premuto JUMP, insieme a una direzione. */
internal fun Agent.dashIfPossible(input: GameInput, hasEnergy: Boolean, before: Agent): Agent {
    val isAtTop = !onGround && before.velocityY < 0f && velocityY >= 0f
    val wantsToDash = input.jump && input.horizontal != 0
    if (kind != AgentKind.X || !hasEnergy || hasUsedAirMove || !isAtTop || !wantsToDash) return this
    return copy(facing = input.horizontal, dashSeconds = Tuning.DASH_SECONDS, hasUsedAirMove = true, velocityY = 0f)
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
