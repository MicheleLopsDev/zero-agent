package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs

enum class Phase { IN_ELEVATOR, PLAYING, CAUGHT, WON, TIME_OVER }

enum class Notice { FRAGMENT_FOUND, EXTRA_TIME, ALARM, NOTHING_FOUND, LIFTS_RESET, DOOR_LOCKED, CAUGHT }

data class GameState(
    /** La posizione di ogni stanza nel bunker, nell'ordine delle stanze. */
    val places: List<RoomPlace>,
    val elevator: Elevator,
    /** La stanza in cui si è; in ascensore, l'ultima visitata. */
    val roomIndex: Int,
    val room: Room,
    val phase: Phase = Phase.IN_ELEVATOR,
    val stepsLeft: Int = Tuning.GAME_SECONDS * Game.STEPS_PER_SECOND,
    val stepsPlayed: Int = 0,
    val fragmentsFound: Int = 0,
    val captures: Int = 0,
    val visitedRooms: Set<Int> = emptySet(),
    /** Secondi già passati a cercare in ogni punto: se ci si interrompe, il progresso resta. */
    val searchSeconds: Map<SpotId, Float> = emptyMap(),
    val emptySpots: Set<SpotId> = emptySet(),
    val searching: Spot? = null,
    val notice: Notice? = null,
    val noticeSeconds: Float = 0f,
    /** I secondi guadagnati o persi con l'ultimo avviso. */
    val timeChange: Int = 0,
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

    internal fun withNotice(notice: Notice) =
        copy(notice = notice, noticeSeconds = Tuning.NOTICE_SECONDS, timeChange = 0)

    /** Un minuto guadagnato non può allungare la partita oltre la durata massima. */
    internal fun withTimeChange(notice: Notice, seconds: Int): GameState {
        val longest = Tuning.MAX_GAME_SECONDS * Game.STEPS_PER_SECOND - stepsPlayed
        val steps = (stepsLeft + seconds * Game.STEPS_PER_SECOND).coerceAtMost(longest).coerceAtLeast(0)
        val change = (steps - stepsLeft) / Game.STEPS_PER_SECOND
        return withNotice(notice).copy(stepsLeft = steps, timeChange = change)
    }
}

internal val Spot.secondsNeeded: Float
    get() = if (kind == Cell.FURNITURE) Tuning.SEARCH_SECONDS else Tuning.TERMINAL_SECONDS

fun Spot.isReachableBy(agent: Agent): Boolean =
    agent.onGround && agent.y == floor && abs(agent.x - x) <= Tuning.SEARCH_REACH
