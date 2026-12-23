package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs
import kotlinx.serialization.Serializable

/** Il tratto di piattaforma che un robot percorre. [y] è l'altezza dei cingoli. Una sentinella resta ferma in [start] e si gira. */
@Serializable
data class Patrol(val y: Float, val from: Float, val to: Float, val start: Float, val isSentinel: Boolean = false)

enum class RobotMode { PATROL, WARNING, CHASE }

/** Un robot in ronda. Se vede l'agente avvisa, poi lo insegue senza mai lasciare la sua piattaforma. */
@Serializable
data class Robot(
    val patrol: Patrol,
    val x: Float = patrol.start,
    val facing: Int = 1,
    val mode: RobotMode = RobotMode.PATROL,
    /** Da quanto avvisa oppure, durante l'inseguimento, da quanto non vede più l'agente. Per una sentinella di guardia, da quanto non si gira. */
    val seconds: Float = 0f,
    val lastSeenX: Float = x,
    /** Per quanto resta spento, colpito dalla pistola EMP o respinto dallo scudo. */
    val offSeconds: Float = 0f,
) {
    val box: Box
        get() = Box(x - HALF_WIDTH, patrol.y - HEIGHT, x + HALF_WIDTH, patrol.y)

    val isOff: Boolean
        get() = offSeconds > 0f

    internal fun step(agent: Agent, isCalm: Boolean): Robot = when {
        isOff -> copy(offSeconds = (offSeconds - Game.STEP_SECONDS).coerceAtLeast(0f))
        mode == RobotMode.PATROL ->
            if (!isCalm && sees(agent)) copy(mode = RobotMode.WARNING, seconds = 0f, lastSeenX = agent.x) else if (patrol.isSentinel) keepWatch() else advance()
        mode == RobotMode.WARNING -> {
            val warned = seconds + Game.STEP_SECONDS
            if (warned < Tuning.ROBOT_WARNING_SECONDS) copy(seconds = warned) else copy(mode = RobotMode.CHASE, seconds = 0f)
        }
        else -> chase(agent)
    }

    fun turnedOff(seconds: Float) = calmed().copy(offSeconds = seconds)

    fun calmed() = copy(mode = RobotMode.PATROL, seconds = 0f)

    private fun advance(): Robot {
        val next = x + Tuning.ROBOT_SPEED * Game.STEP_SECONDS * facing
        return when {
            next > patrol.to -> copy(x = patrol.to, facing = -1)
            next < patrol.from -> copy(x = patrol.from, facing = 1)
            else -> copy(x = next)
        }
    }

    /** Dopo un inseguimento la sentinella torna al suo posto; lì si gira a intervalli. */
    private fun keepWatch(): Robot {
        val distance = Tuning.ROBOT_SPEED * Game.STEP_SECONDS
        val watched = seconds + Game.STEP_SECONDS
        return when {
            x != patrol.start -> copy(x = x + (patrol.start - x).coerceIn(-distance, distance), facing = if (patrol.start > x) 1 else -1)
            watched < Tuning.SENTINEL_TURN_SECONDS -> copy(seconds = watched)
            else -> copy(facing = -facing, seconds = 0f)
        }
    }

    /** Corre verso l'ultimo punto in cui ha visto l'agente. */
    private fun chase(agent: Agent): Robot {
        val isSeen = sees(agent)
        val unseen = if (isSeen) 0f else seconds + Game.STEP_SECONDS
        if (unseen >= Tuning.ROBOT_MEMORY_SECONDS) return calmed()
        val target = (if (isSeen) agent.x else lastSeenX).coerceIn(patrol.from, patrol.to)
        val distance = Tuning.ROBOT_CHASE_SPEED * Game.STEP_SECONDS
        return copy(x = x + (target - x).coerceIn(-distance, distance), seconds = unseen, lastSeenX = target)
    }

    /** Vede solo davanti a sé e lungo il suo tratto, che finisce dove c'è un muro. */
    fun sees(agent: Agent): Boolean {
        val ahead = (agent.x - x) * facing
        val isOnPatrol = agent.x in patrol.from - 0.5f..patrol.to + 0.5f
        return !agent.isHanging && !agent.isInvisible && isOnPatrol && ahead in 0f..Tuning.ROBOT_SIGHT && abs(agent.y - patrol.y) < 1f
    }

    companion object {
        const val HALF_WIDTH = 0.4f
        const val HEIGHT = 0.9f
    }
}
