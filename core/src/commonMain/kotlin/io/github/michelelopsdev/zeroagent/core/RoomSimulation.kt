package io.github.michelelopsdev.zeroagent.core

import kotlin.math.floor

/** Un passo della stanza: prima le trappole, i robot e il rivale, poi i montacarichi, infine l'agente. [hasEnergy]: la batteria basta per doppia capriola, scatto o invisibilità. */
fun Room.step(input: GameInput, hasEnergy: Boolean = true): Room =
    stepTraps().moveOthers().stayInvisible(input, hasEnergy).startLift(input).moveLifts().moveAgent(input, hasEnergy).rememberFooting()

/** L'invisibilità dura finché X resta ferma e c'è batteria: finita una tacca se ne usa un'altra. */
private fun Room.stayInvisible(input: GameInput, hasEnergy: Boolean): Room {
    if (!agent.isInvisible) return this
    val left = agent.invisibleSeconds - Game.STEP_SECONDS
    val seconds = when {
        !input.isIdle -> 0f
        left > 0f -> left
        hasEnergy -> Tuning.INVISIBLE_SECONDS
        else -> 0f
    }
    return copy(agent = agent.copy(invisibleSeconds = seconds))
}

/** I montacarichi non contano: intanto potrebbero spostarsi. */
private fun Room.rememberFooting(): Room =
    if (agent.onGround && map.isSolid(floor(agent.x).toInt(), agent.y.toInt())) copy(lastFooting = agent) else this

private fun Room.moveOthers(): Room = copy(
    robots = if (robotStopSeconds > 0f) robots else robots.map { moveRobot(it) },
    robotStopSeconds = (robotStopSeconds - Game.STEP_SECONDS).coerceAtLeast(0f),
    calmSeconds = (calmSeconds - Game.STEP_SECONDS).coerceAtLeast(0f),
    safeSeconds = (safeSeconds - Game.STEP_SECONDS).coerceAtLeast(0f),
    stunSeconds = (stunSeconds - Game.STEP_SECONDS).coerceAtLeast(0f),
    shot = shot?.step(),
    lure = lure?.step(),
    rival = rival?.step(isTerminalGuarded = rival.terminal.isReachableBy(agent)),
)

private fun Room.moveRobot(placed: Robot): Robot {
    val robot = placed.copy(floor = floorUnder(placed))
    return if (lure?.attracts(robot) == true) robot.goTo(lure.x, robotPace) else robot.step(agent, isCalm = calmSeconds > 0f, robotPace)
}

val Room.isAgentCaught: Boolean
    get() = hasAgentFallen || isHitByTrap || catchingRobots.isNotEmpty()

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
