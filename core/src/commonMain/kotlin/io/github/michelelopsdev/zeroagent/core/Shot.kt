package io.github.michelelopsdev.zeroagent.core

import kotlinx.serialization.Serializable

/** Il lampo di un colpo della pistola EMP, che resta visibile per un attimo. */
@Serializable
data class Shot(val fromX: Float, val toX: Float, val y: Float, val seconds: Float = Tuning.SHOT_SECONDS) {
    internal fun step(): Shot? = copy(seconds = seconds - Game.STEP_SECONDS).takeIf { it.seconds > 0f }
}

/** L'impulso parte in orizzontale e si ferma al primo robot, che resta spento per [offSeconds], o al primo muro. */
internal fun Room.shoot(offSeconds: Float): Room {
    val y = agent.y - GUN_HEIGHT
    val reach = generateSequence(0f) { it + REACH_STEP }
        .takeWhile { it <= Tuning.EMP_REACH && !isBlocked(pointAt(agent.x + it * agent.facing, y)) }.last()
    val beam = Box(
        left = if (agent.facing > 0) agent.x else agent.x - reach,
        top = y - BEAM_HALF_HEIGHT,
        right = if (agent.facing > 0) agent.x + reach else agent.x,
        bottom = y + BEAM_HALF_HEIGHT,
    )
    val target = robots.filter { !it.isOff && it.box.overlaps(beam) }.minByOrNull { (it.x - agent.x) * agent.facing }
    return copy(
        robots = robots.map { if (it === target) it.turnedOff(offSeconds) else it },
        shot = Shot(agent.x, target?.x ?: (agent.x + reach * agent.facing), y),
    )
}

private fun pointAt(x: Float, y: Float) = Box(x - 0.01f, y - 0.01f, x + 0.01f, y + 0.01f)

private const val GUN_HEIGHT = 1f
private const val BEAM_HALF_HEIGHT = 0.4f
private const val REACH_STEP = 0.1f
