package io.github.michelelopsdev.zeroagent.core

import kotlin.math.floor

/** Un passo della stanza: prima i robot e il rivale, poi i montacarichi, infine l'agente. [canDash]: X ha batteria per lo scatto. */
fun Room.step(input: GameInput, canDash: Boolean = false): Room =
    moveOthers().stayInvisible(input).startLift(input).moveLifts().moveAgent(input, canDash).rememberFooting()

/** L'invisibilità finisce appena si fa qualcosa. */
private fun Room.stayInvisible(input: GameInput): Room {
    if (!agent.isInvisible) return this
    val seconds = if (input.isIdle) (agent.invisibleSeconds - Game.STEP_SECONDS).coerceAtLeast(0f) else 0f
    return copy(agent = agent.copy(invisibleSeconds = seconds))
}

/** I montacarichi non contano: intanto potrebbero spostarsi. */
private fun Room.rememberFooting(): Room =
    if (agent.onGround && map.isSolid(floor(agent.x).toInt(), agent.y.toInt())) copy(lastFooting = agent) else this

private fun Room.moveOthers(): Room = copy(
    robots = if (robotStopSeconds > 0f) robots else robots.map { it.step(agent, isCalm = calmSeconds > 0f) },
    robotStopSeconds = (robotStopSeconds - Game.STEP_SECONDS).coerceAtLeast(0f),
    calmSeconds = (calmSeconds - Game.STEP_SECONDS).coerceAtLeast(0f),
    safeSeconds = (safeSeconds - Game.STEP_SECONDS).coerceAtLeast(0f),
    shot = shot?.step(),
    rival = rival?.step(isTerminalGuarded = rival.terminal.isReachableBy(agent)),
)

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
