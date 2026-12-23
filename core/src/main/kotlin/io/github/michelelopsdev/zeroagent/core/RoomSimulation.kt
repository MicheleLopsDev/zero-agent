package io.github.michelelopsdev.zeroagent.core

import kotlin.math.floor

/** Un passo della stanza: prima i robot e il rivale, poi il montacarichi o l'agente. [canDash]: X ha batteria per lo scatto. */
fun Room.step(input: GameInput, canDash: Boolean = false): Room =
    moveOthers().stayInvisible(input).moveAgentOrLift(input, canDash).rememberFooting()

/** L'invisibilità finisce appena si fa qualcosa. */
private fun Room.stayInvisible(input: GameInput): Room {
    if (!agent.isInvisible) return this
    val seconds = if (input.isIdle) (agent.invisibleSeconds - Game.STEP_SECONDS).coerceAtLeast(0f) else 0f
    return copy(agent = agent.copy(invisibleSeconds = seconds))
}

/** I montacarichi non contano: intanto potrebbero spostarsi. */
private fun Room.rememberFooting(): Room =
    if (agent.onGround && map.isSolid(floor(agent.x).toInt(), agent.y.toInt())) copy(lastFooting = agent) else this

private fun Room.moveAgentOrLift(input: GameInput, canDash: Boolean): Room {
    val lift = currentLift ?: return copy(agent = moveAgent(input, canDash))
    if (lift.isMoving) return rideLift(lift)

    val stop = if (input.vertical != 0 && input.horizontal == 0) lift.nextStop(input.vertical) else null
    return if (stop == null) copy(agent = moveAgent(input, canDash)) else rideLift(lift.copy(target = stop))
}

private fun Room.moveOthers(): Room = copy(
    robots = if (robotStopSeconds > 0f) robots else robots.map { it.step(agent, isCalm = calmSeconds > 0f) },
    robotStopSeconds = (robotStopSeconds - Game.STEP_SECONDS).coerceAtLeast(0f),
    calmSeconds = (calmSeconds - Game.STEP_SECONDS).coerceAtLeast(0f),
    safeSeconds = (safeSeconds - Game.STEP_SECONDS).coerceAtLeast(0f),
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
    get() = hasAgentFallen || catchingRobots.isNotEmpty()

/** Lo scudo spegne per un attimo i robot che toccano l'agente, invece della cattura. */
internal fun Room.pushRobotsBack(): Room {
    val touching = catchingRobots
    return copy(robots = robots.map { if (it in touching) it.turnedOff(Tuning.SHIELD_ROBOT_OFF_SECONDS) else it })
}

/** Il rampino riporta l'agente dove era in piedi prima di cadere. */
internal fun Room.pullAgentUp(): Room = copy(
    agent = Agent(lastFooting.x, lastFooting.y, agent.kind, facing = lastFooting.facing, jumpHeld = agent.jumpHeld),
    safeSeconds = Tuning.GRAPPLE_SAFE_SECONDS,
)
