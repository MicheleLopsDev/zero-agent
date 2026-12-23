package io.github.michelelopsdev.zeroagent.core

/** Un passo della stanza: prima i robot e l'Agente X, poi il montacarichi o l'agente. */
fun Room.step(input: GameInput): Room {
    val room = moveOthers()
    val lift = room.currentLift ?: return room.copy(agent = room.moveAgent(input))
    if (lift.isMoving) return room.rideLift(lift)

    val stop = if (input.vertical != 0 && input.horizontal == 0) lift.nextStop(input.vertical) else null
    return if (stop == null) room.copy(agent = room.moveAgent(input)) else room.rideLift(lift.copy(target = stop))
}

private fun Room.moveOthers(): Room = copy(
    robots = if (robotStopSeconds > 0f) robots else robots.map { it.step(agent, isCalm = calmSeconds > 0f) },
    robotStopSeconds = (robotStopSeconds - Game.STEP_SECONDS).coerceAtLeast(0f),
    calmSeconds = (calmSeconds - Game.STEP_SECONDS).coerceAtLeast(0f),
    shot = shot?.step(),
    rival = rival?.step(isTerminalGuarded = rival.terminal.isReachableBy(agent)),
)

/** Durante il viaggio l'agente resta fermo sul montacarichi, lontano dalle pareti del pozzo. */
private fun Room.rideLift(lift: Lift): Room {
    val moved = lift.advance(Tuning.LIFT_SPEED * Game.STEP_SECONDS)
    val from = lift.shaft.column + Agent.HALF_WIDTH
    val to = lift.shaft.column + Lift.WIDTH - Agent.HALF_WIDTH
    return copy(
        lifts = lifts.map { if (it.shaft === lift.shaft) moved else it },
        agent = agent.copy(x = agent.x.coerceIn(from, to), y = moved.y, velocityX = 0f, velocityY = 0f),
    )
}

val Room.isAgentCaught: Boolean
    get() = agent.y > RoomPlan.ROWS + Agent.HEIGHT ||
        (robotStopSeconds == 0f && robots.any { !it.isOff && it.box.overlaps(agent.box) })
