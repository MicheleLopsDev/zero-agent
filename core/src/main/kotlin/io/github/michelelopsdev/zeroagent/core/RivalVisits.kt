package io.github.michelelopsdev.zeroagent.core

/** Nella prima stanza del primo livello si impara a giocare, e in quelle finite non ha più niente da chiudere. */
internal val GameState.canRivalCome: Boolean
    get() = finalRun == null && (level > 1 || roomIndex != visitedRooms.first()) && roomIndex !in finishedRooms

internal val GameState.secondsToRival: Float
    get() = rivalSeconds[roomIndex] ?: Tuning.RIVAL_FIRST_SECONDS

/** Fa scorrere l'attesa del rivale. Quando finisce, compare appena c'è un terminale sbloccato. */
internal fun GameState.expectRival(): GameState {
    if (!canRivalCome || room.rival != null) return this
    val seconds = secondsToRival - Game.STEP_SECONDS
    val waiting = copy(rivalSeconds = rivalSeconds + (roomIndex to seconds))
    val isNear = secondsToRival > Tuning.RIVAL_WARNING_SECONDS && seconds <= Tuning.RIVAL_WARNING_SECONDS
    val terminal = unlockedTerminals.lastOrNull { it.roomIndex == roomIndex }?.spot
    return when {
        isNear -> waiting.withNotice(Notice.RIVAL_NEAR)
        seconds > 0f || terminal == null -> waiting
        else -> copy(
            room = room.copy(rival = Rival(terminal, doorX = room.map.serviceDoorFor(terminal))),
            rivalSeconds = rivalSeconds + (roomIndex to Tuning.RIVAL_NEXT_SECONDS),
            rivalVisits = rivalVisits + 1,
        ).withNotice(Notice.RIVAL_COMING)
    }
}

/** Il rivale ha appena richiuso il terminale: i robot ripartono. */
internal fun GameState.lockedByRival(before: Rival?): GameState {
    val rival = room.rival ?: return this
    if (!rival.hasLocked || before?.hasLocked == true) return this
    val id = SpotId(roomIndex, rival.terminal)
    return copy(
        room = room.copy(robotStopSeconds = 0f),
        unlockedTerminals = unlockedTerminals - id,
        lockedTerminals = lockedTerminals + id,
    ).withNotice(Notice.TERMINAL_LOCKED)
}
