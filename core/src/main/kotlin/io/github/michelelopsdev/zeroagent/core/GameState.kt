package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs

enum class Phase { PLAYING, CAUGHT, WON, TIME_OVER }

enum class Notice { FRAGMENT_FOUND, NOTHING_FOUND, LIFTS_RESET, DOOR_LOCKED, CAUGHT }

data class GameState(
    val roomIndex: Int,
    val entrance: Side,
    val room: Room,
    val phase: Phase = Phase.PLAYING,
    val stepsLeft: Int = Tuning.GAME_SECONDS * Game.STEPS_PER_SECOND,
    val fragmentsFound: Int = 0,
    val captures: Int = 0,
    /** Secondi già passati a cercare in ogni punto: se ci si interrompe, il progresso resta. */
    val searchSeconds: Map<SpotId, Float> = emptyMap(),
    val emptySpots: Set<SpotId> = emptySet(),
    val searching: Spot? = null,
    val notice: Notice? = null,
    val noticeSeconds: Float = 0f,
    val pauseSeconds: Float = 0f,
) {
    val secondsLeft: Int
        get() = (stepsLeft + Game.STEPS_PER_SECOND - 1) / Game.STEPS_PER_SECOND

    val score: Int
        get() = fragmentsFound * Tuning.POINTS_PER_FRAGMENT + if (phase == Phase.WON) secondsLeft else 0

    /** Quanto manca, da 0 a 1, alla fine della ricerca in corso. */
    val searchProgress: Float
        get() = searching?.let { (searchSeconds[SpotId(roomIndex, it)] ?: 0f) / it.secondsNeeded } ?: 0f

    /** Il mobile, terminale o console che l'agente può usare da dove si trova. */
    val reachableSpot: Spot?
        get() = room.map.spots.find { it.isReachableBy(room.agent) && SpotId(roomIndex, it) !in emptySpots }

    internal fun withNotice(notice: Notice) = copy(notice = notice, noticeSeconds = Tuning.NOTICE_SECONDS)
}

internal val Spot.secondsNeeded: Float
    get() = if (kind == Cell.FURNITURE) Tuning.SEARCH_SECONDS else Tuning.TERMINAL_SECONDS

fun Spot.isReachableBy(agent: Agent): Boolean =
    agent.onGround && agent.y == floor && abs(agent.x - x) <= Tuning.SEARCH_REACH
