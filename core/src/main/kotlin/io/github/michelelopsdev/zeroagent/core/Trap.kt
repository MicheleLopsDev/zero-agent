package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs
import kotlinx.serialization.Serializable

enum class TrapKind(internal val activeSeconds: Float) {
    /** Un robot spento che si sveglia. */
    ROBOT(Tuning.TRAP_ROBOT_SECONDS),

    /** Un pezzo di pavimento che si apre. */
    TRAPDOOR(Tuning.TRAPDOOR_SECONDS),

    /** Un raggio basso che parte dal muro. Non mira nessuno, quindi colpisce anche chi è invisibile. */
    BEAM(Tuning.BEAM_SECONDS),
}

/**
 * Una trappola del percorso finale, ricavata dalla pianta. Occupa il pavimento alto [y] da [from] a [to].
 * [robotIndex] è il robot da svegliare.
 */
data class TrapSpot(val kind: TrapKind, val y: Float, val from: Float, val to: Float, val robotIndex: Int? = null) {
    /** Il raggio di una trappola [TrapKind.BEAM]. */
    val beam: Box
        get() = Box(from, y - Robot.BEAM_HEIGHT - Robot.BEAM_HALF, to, y - Robot.BEAM_HEIGHT + Robot.BEAM_HALF)
}

/** Una trappola in funzione: [index] è il suo posto in [RoomMap.traps]. Prima avvisa, poi scatta. */
@Serializable
data class Trap(val index: Int, val seconds: Float = 0f) {
    val isWarning: Boolean
        get() = seconds < Tuning.TRAP_WARNING_SECONDS
}

val Room.activeTraps: List<TrapSpot>
    get() = traps.filter { !it.isWarning }.map { map.traps[it.index] }

/** Fa scorrere le trappole in funzione: sveglia i robot e li riaddormenta. */
internal fun Room.stepTraps(): Room {
    if (traps.isEmpty()) return this
    val next = traps.map { it.copy(seconds = it.seconds + Game.STEP_SECONDS) }
    val (running, finished) = next.partition { it.seconds < Tuning.TRAP_WARNING_SECONDS + map.traps[it.index].kind.activeSeconds }
    val starting = running.filter { !it.isWarning && traps.any { before -> before.index == it.index && before.isWarning } }
    val waking = starting.mapNotNull { map.traps[it.index].robotIndex }
    val sleeping = finished.mapNotNull { map.traps[it.index].robotIndex }
    return copy(
        traps = running,
        robots = robots.mapIndexed { index, robot ->
            when (index) {
                in waking -> robot.copy(offSeconds = 0f)
                in sleeping -> robot.asleep()
                else -> robot
            }
        },
    )
}

/**
 * Le trappole che si possono accendere adesso: sul piano dell'agente e davanti a lui, abbastanza lontane da poter reagire.
 * Chi sta usando la console è fermo: vale tutto il piano.
 */
internal fun Room.trapsAhead(isSearching: Boolean): List<Int> = map.traps.indices.filter { index ->
    val spot = map.traps[index]
    val distances = listOf((spot.from - agent.x) * agent.facing, (spot.to - agent.x) * agent.facing)
    val isAhead = isSearching || distances.max() > 0f && distances.min() in Tuning.TRAP_NEAREST..Tuning.TRAP_FARTHEST
    val isOnFloor = abs(spot.y - agent.y) < SAME_FLOOR
    isOnFloor && (spot.kind == TrapKind.BEAM || isAhead) && traps.none { it.index == index } && !isRobotOnTrapdoor(spot)
}

/** Un robot sospeso sopra una botola aperta non avrebbe senso: né uno sveglio che ci può passare, né uno spento che ci sta sopra. */
private fun Room.isRobotOnTrapdoor(trapdoor: TrapSpot): Boolean = trapdoor.kind == TrapKind.TRAPDOOR && robots.any {
    val isThere = if (it.isOff) it.box.right > trapdoor.from && it.box.left < trapdoor.to else trapdoor.from in it.patrol.from..it.patrol.to
    it.patrol.y == trapdoor.y && isThere
}

/** Un piano è alto 4 caselle: anche in salto si resta sul proprio. */
private const val SAME_FLOOR = 2.5f
