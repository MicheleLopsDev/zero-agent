package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs

enum class Phase {
    IN_ELEVATOR, PLAYING, CAUGHT, WON, TIME_OVER;

    val isOver get() = this == WON || this == TIME_OVER
}

enum class Notice {
    FRAGMENT_FOUND, EXTRA_TIME, BATTERY_FOUND, BATTERY_FULL, BATTERY_EMPTY, ALARM, NOTHING_FOUND,
    TERMINAL_UNLOCKED, TERMINAL_LOCKED, RIVAL_COMING, DOOR_LOCKED, CAUGHT,
}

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
    /** Le tacche della batteria: ogni colpo della pistola EMP ne usa una. */
    val energy: Int = Tuning.START_ENERGY,
    /** Tenendo premuto POWER si spara una volta sola. */
    val isPowerHeld: Boolean = false,
    val visitedRooms: Set<Int> = emptySet(),
    /** Secondi già passati a cercare in ogni punto: se ci si interrompe, il progresso resta. */
    val searchSeconds: Map<SpotId, Float> = emptyMap(),
    val emptySpots: Set<SpotId> = emptySet(),
    /** I terminali richiusi dall'Agente X: sbloccarli di nuovo richiede più tempo. */
    val lockedTerminals: Set<SpotId> = emptySet(),
    /** L'ultima stanza in cui è comparsa: non torna due volte di fila nella stessa. */
    val lastRivalRoom: Int? = null,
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
        get() = searching?.let { SpotId(roomIndex, it) }?.let { (searchSeconds[it] ?: 0f) / secondsNeeded(it) } ?: 0f

    /** Il mobile, terminale o console che l'agente può usare da dove si trova. */
    val reachableSpot: Spot?
        get() = room.map.spots.find { it.isReachableBy(room.agent) && SpotId(roomIndex, it) !in emptySpots }

    internal fun secondsNeeded(id: SpotId): Float = when {
        id.spot.kind == Cell.FURNITURE -> Tuning.SEARCH_SECONDS
        id in lockedTerminals -> Tuning.LOCKED_TERMINAL_SECONDS
        else -> Tuning.TERMINAL_SECONDS
    }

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

fun Spot.isReachableBy(agent: Agent): Boolean =
    agent.onGround && agent.y == floor && abs(agent.x - x) <= Tuning.SEARCH_REACH
