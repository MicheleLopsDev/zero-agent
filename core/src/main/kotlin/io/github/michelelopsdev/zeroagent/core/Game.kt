package io.github.michelelopsdev.zeroagent.core

import kotlin.random.Random

/**
 * Una partita. Avanza a passi fissi: stesse stanze, stesso seed e stessi comandi danno sempre la stessa partita.
 * Nel prototipo le stanze sono in fila, da sinistra a destra, e l'ultima si apre con tutti i frammenti.
 */
class Game(private val rooms: List<RoomMap>, seed: Long) {
    private val fragments = placeFragments(rooms, Random(seed))

    var state: GameState = enter(roomIndex = 0, entrance = Side.LEFT, from = null)
        private set

    fun step(input: GameInput) {
        state = when (state.phase) {
            Phase.PLAYING -> play(state.tick(), input)
            Phase.CAUGHT -> waitAfterCapture(state)
            Phase.WON, Phase.TIME_OVER -> state
        }
    }

    private fun play(current: GameState, input: GameInput): GameState {
        if (current.stepsLeft <= 0) return current.copy(phase = Phase.TIME_OVER, stepsLeft = 0)
        val moved = current.copy(room = current.room.step(input), searching = null)
        return when {
            moved.room.isAgentCaught -> capture(moved)
            moved.room.agent.x < DOOR_DEPTH -> enter(moved.roomIndex - 1, Side.RIGHT, moved)
            moved.room.agent.x > RoomPlan.COLUMNS - DOOR_DEPTH -> enter(moved.roomIndex + 1, Side.LEFT, moved)
            input.search && input.horizontal == 0 -> search(moved)
            isPushingLockedDoor(moved, input) -> moved.withNotice(Notice.DOOR_LOCKED)
            else -> moved
        }
    }

    private fun GameState.tick(): GameState {
        val seconds = (noticeSeconds - STEP_SECONDS).coerceAtLeast(0f)
        return copy(stepsLeft = stepsLeft - 1, noticeSeconds = seconds, notice = notice.takeIf { seconds > 0f })
    }

    /** Entrando, montacarichi e robot tornano al punto di partenza; le ricerche già fatte restano. */
    private fun enter(roomIndex: Int, entrance: Side, from: GameState?): GameState {
        val map = rooms[roomIndex]
        val room = Room(map, openSides(roomIndex, from?.fragmentsFound ?: 0), map.agentAt(entrance))
        return from?.copy(roomIndex = roomIndex, entrance = entrance, room = room, notice = null)
            ?: GameState(roomIndex, entrance, room)
    }

    private fun openSides(roomIndex: Int, fragmentsFound: Int): Set<Side> = buildSet {
        val leadsToLastRoom = roomIndex == rooms.lastIndex - 1
        if (roomIndex > 0) add(Side.LEFT)
        if (roomIndex < rooms.lastIndex && (!leadsToLastRoom || fragmentsFound == Tuning.FRAGMENTS)) add(Side.RIGHT)
    }

    private fun isPushingLockedDoor(current: GameState, input: GameInput): Boolean =
        input.horizontal == 1 && current.roomIndex == rooms.lastIndex - 1 &&
            Side.RIGHT !in current.room.openSides && current.room.agent.x > RoomPlan.COLUMNS - 1 - Agent.HALF_WIDTH * 2

    private fun capture(current: GameState): GameState = current.copy(
        phase = Phase.CAUGHT,
        captures = current.captures + 1,
        stepsLeft = (current.stepsLeft - Tuning.CAPTURE_PENALTY_SECONDS * STEPS_PER_SECOND).coerceAtLeast(0),
        pauseSeconds = Tuning.CAPTURE_PAUSE_SECONDS,
    ).withNotice(Notice.CAUGHT)

    private fun waitAfterCapture(current: GameState): GameState {
        val seconds = current.pauseSeconds - STEP_SECONDS
        if (seconds > 0f) return current.copy(pauseSeconds = seconds)
        if (current.stepsLeft == 0) return current.copy(phase = Phase.TIME_OVER)
        return enter(current.roomIndex, current.entrance, current).copy(phase = Phase.PLAYING, pauseSeconds = 0f)
    }

    private fun search(current: GameState): GameState {
        val spot = current.reachableSpot ?: return current
        val id = SpotId(current.roomIndex, spot)
        val seconds = (current.searchSeconds[id] ?: 0f) + STEP_SECONDS
        val searched = current.copy(searching = spot, searchSeconds = current.searchSeconds + (id to seconds))
        return if (seconds < spot.secondsNeeded) searched else finishSearch(searched, id)
    }

    private fun finishSearch(current: GameState, id: SpotId): GameState = when (id.spot.kind) {
        Cell.CONSOLE -> current.copy(phase = Phase.WON)
        Cell.TERMINAL -> current.copy(
            room = current.room.copy(lifts = current.room.map.shafts.map { Lift(it) }),
            searchSeconds = current.searchSeconds - id,
        ).withNotice(Notice.LIFTS_RESET)
        else -> openFurniture(current.copy(emptySpots = current.emptySpots + id), id)
    }

    private fun openFurniture(current: GameState, id: SpotId): GameState {
        if (id !in fragments) return current.withNotice(Notice.NOTHING_FOUND)
        val found = current.fragmentsFound + 1
        return current.copy(
            fragmentsFound = found,
            room = current.room.copy(openSides = openSides(current.roomIndex, found)),
        ).withNotice(Notice.FRAGMENT_FOUND)
    }

    companion object {
        const val STEPS_PER_SECOND = 60
        const val STEP_SECONDS = 1f / STEPS_PER_SECOND
        private const val DOOR_DEPTH = 0.5f
    }
}
