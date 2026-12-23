package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs

/** Il tratto di piattaforma che un robot percorre. [y] è l'altezza dei cingoli. */
class Patrol(val y: Float, val from: Float, val to: Float, val start: Float)

data class Robot(val patrol: Patrol, val x: Float = patrol.start, val facing: Int = 1) {
    val box: Box
        get() = Box(x - HALF_WIDTH, patrol.y - HEIGHT, x + HALF_WIDTH, patrol.y)

    fun advance(distance: Float): Robot {
        val next = x + distance * facing
        return when {
            next > patrol.to -> copy(x = patrol.to, facing = -1)
            next < patrol.from -> copy(x = patrol.from, facing = 1)
            else -> copy(x = next)
        }
    }

    /** Vede solo lungo il suo tratto, che finisce dove c'è un muro. Per ora serve ad avvisare il giocatore. */
    fun sees(agent: Agent): Boolean {
        val ahead = (agent.x - x) * facing
        val isOnPatrol = agent.x in patrol.from - 0.5f..patrol.to + 0.5f
        return isOnPatrol && ahead in 0f..Tuning.ROBOT_SIGHT && abs(agent.y - patrol.y) < 1f
    }

    companion object {
        const val HALF_WIDTH = 0.4f
        const val HEIGHT = 0.9f
    }
}
