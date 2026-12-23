package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs
import kotlin.math.floor
import kotlinx.serialization.Serializable

/** Un'esca lanciata da ([fromX], [fromY]) e caduta sulla piattaforma in ([x], [y]). [seconds] è quanto manca perché si spenga, volo compreso. */
@Serializable
data class Lure(
    val fromX: Float,
    val fromY: Float,
    val x: Float,
    val y: Float,
    val seconds: Float = Tuning.LURE_FLIGHT_SECONDS + Tuning.LURE_SECONDS,
) {
    /** A che punto è il volo, da 0 a 1. */
    val flight: Float
        get() = (1f - (seconds - Tuning.LURE_SECONDS) / Tuning.LURE_FLIGHT_SECONDS).coerceAtMost(1f)

    /** La sentono solo i robot della piattaforma su cui è caduta. */
    fun attracts(robot: Robot): Boolean =
        flight == 1f && !robot.isOff && abs(robot.patrol.y - y) < 0.5f && x in robot.patrol.from - 0.5f..robot.patrol.to + 0.5f

    internal fun step(): Lure? = copy(seconds = seconds - Game.STEP_SECONDS).takeIf { it.seconds > 0f }
}

/** L'esca vola in avanti fino al primo muro e cade nel punto più lontano che ha una piattaforma sotto. Null se non ce n'è. */
internal fun Room.lureThrown(): Lure? {
    val row = floor(agent.y - THROW_HEIGHT).toInt()
    val column = floor(agent.x).toInt()
    return (0..Tuning.LURE_REACH).map { column + it * agent.facing }
        .takeWhile { it in 1 until RoomPlan.COLUMNS - 1 && !map.isSolid(it, row) }
        .mapNotNull { landing -> (row + 1 until RoomPlan.ROWS).find { map.isSolid(landing, it) }?.let { landing to it } }
        .lastOrNull()
        ?.let { (landing, floor) -> Lure(agent.x, agent.y - THROW_HEIGHT, x = landing + 0.5f, y = floor.toFloat()) }
}

private const val THROW_HEIGHT = 1f
