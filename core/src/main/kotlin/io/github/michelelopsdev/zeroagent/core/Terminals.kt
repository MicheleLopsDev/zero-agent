package io.github.michelelopsdev.zeroagent.core

/** Montacarichi a posto, con chi c'è sopra, e robot fermi. Con tutti i terminali sbloccati insieme la stanza è finita. */
internal fun unlockTerminal(current: GameState, id: SpotId): GameState {
    val lifts = current.room.map.liftsAtStart()
    val room = current.room.copy(
        lifts = lifts,
        robots = current.room.lifts.zip(lifts).fold(current.room.robots) { robots, (before, after) -> robots.carriedBy(before, after) }.map { it.calmed() },
        robotStopSeconds = Tuning.ROBOT_STOP_SECONDS,
    )
    val unlocked = current.copy(
        room = room,
        searchSeconds = current.searchSeconds - id,
        unlockedTerminals = current.unlockedTerminals - id + id,
        lockedTerminals = current.lockedTerminals - id,
        rivalSeconds = current.rivalSeconds + (current.roomIndex to maxOf(current.secondsToRival, Tuning.RIVAL_AFTER_UNLOCK_SECONDS)),
    )
    val terminals = room.map.spots.filter { it.kind == Cell.TERMINAL }.map { SpotId(current.roomIndex, it) }
    val isFinished = unlocked.unlockedTerminals.containsAll(terminals)
    if (!isFinished || current.roomIndex in current.finishedRooms) return unlocked.withNotice(Notice.TERMINAL_UNLOCKED)
    return unlocked.copy(room = room.copy(rival = room.rival?.leave()), finishedRooms = current.finishedRooms + current.roomIndex)
        .withNotice(Notice.ROOM_DONE)
}

/** Il passe-partout sblocca all'istante il terminale davanti all'agente. Altrove non si spreca. */
internal fun GameState.usePassKey(): GameState {
    val id = reachableSpot?.takeIf { it.kind == Cell.TERMINAL }?.let { SpotId(roomIndex, it) }
    return if (id == null || id in unlockedTerminals) withNotice(Notice.PASS_KEY_USELESS) else unlockTerminal(copy(bonus = null), id)
}
