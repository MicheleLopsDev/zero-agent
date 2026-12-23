package io.github.michelelopsdev.zeroagent.core

import kotlin.random.Random

/**
 * Una partita. Avanza a passi fissi: stesse stanze, stesso seed e stessi comandi danno sempre la stessa partita.
 * Si passa da una stanza all'altra con l'ascensore. L'ultima stanza della lista si apre con tutti i frammenti.
 */
class Game(private val rooms: List<RoomMap>, seed: Long) {
    private val random = Random(seed)
    private val contents = placeContents(rooms, random)

    var state: GameState = start(placeRooms(rooms.size, random))
        private set

    fun step(input: GameInput) {
        state = when (state.phase) {
            Phase.IN_ELEVATOR -> rideElevator(state.tick(isClockRunning = !Tuning.ELEVATOR_STOPS_CLOCK))
            Phase.PLAYING -> play(state.tick(isClockRunning = true), input)
            Phase.CAUGHT -> waitAfterCapture(state)
            Phase.WON, Phase.TIME_OVER -> state
        }
    }

    /** La stanza toccata sulla mappa: la cabina ci va e, arrivata, la porta si apre. */
    fun chooseRoom(roomIndex: Int) {
        if (state.phase != Phase.IN_ELEVATOR) return
        val isLocked = roomIndex == rooms.lastIndex && state.fragmentsFound < Tuning.FRAGMENTS
        state = if (isLocked) {
            state.withNotice(Notice.DOOR_LOCKED)
        } else {
            state.copy(elevator = state.elevator.copy(destination = roomIndex))
        }
    }

    private fun start(places: List<RoomPlace>): GameState {
        val floor = places.maxOf { it.floor }
        return GameState(places, Elevator(floor.toFloat()), roomIndex = 0, room = roomAt(0, places[0].entrance))
    }

    private fun rideElevator(current: GameState): GameState {
        if (current.stepsLeft <= 0) return current.copy(phase = Phase.TIME_OVER, stepsLeft = 0)
        val destination = current.elevator.destination ?: return current
        val floor = current.places[destination].floor
        val elevator = current.elevator.moveTowards(floor, Tuning.ELEVATOR_SPEED * STEP_SECONDS)
        val moved = current.copy(elevator = elevator)
        return if (elevator.floor == floor.toFloat()) enter(destination, moved) else moved
    }

    private fun play(current: GameState, input: GameInput): GameState {
        if (current.stepsLeft <= 0) return current.copy(phase = Phase.TIME_OVER, stepsLeft = 0)
        val moved = current.copy(room = current.room.step(input), searching = null).lockedByRival(current.room.rival).usePower(input)
        return when {
            moved.room.isAgentCaught -> capture(moved)
            moved.room.agent.isOutside -> moved.copy(phase = Phase.IN_ELEVATOR, notice = null)
            input.search && input.horizontal == 0 -> search(moved)
            else -> moved
        }
    }

    private fun GameState.usePower(input: GameInput): GameState {
        val isNewPress = input.power && !isPowerHeld
        val ready = copy(isPowerHeld = input.power)
        return when {
            !isNewPress || room.agent.isHanging -> ready
            energy == 0 -> ready.withNotice(Notice.BATTERY_EMPTY)
            else -> ready.copy(energy = energy - 1, room = room.shoot())
        }
    }

    /** L'Agente X ha appena richiuso il terminale: i robot ripartono. */
    private fun GameState.lockedByRival(before: Rival?): GameState {
        val rival = room.rival ?: return this
        if (!rival.hasLocked || before?.hasLocked == true) return this
        val locked = lockedTerminals + SpotId(roomIndex, rival.terminal)
        return copy(room = room.copy(robotStopSeconds = 0f), lockedTerminals = locked).withNotice(Notice.TERMINAL_LOCKED)
    }

    private fun GameState.tick(isClockRunning: Boolean): GameState {
        val seconds = (noticeSeconds - STEP_SECONDS).coerceAtLeast(0f)
        val ticked = copy(noticeSeconds = seconds, notice = notice.takeIf { seconds > 0f })
        return if (isClockRunning) ticked.copy(stepsLeft = stepsLeft - 1, stepsPlayed = stepsPlayed + 1) else ticked
    }

    /** Entrando, montacarichi e robot tornano al punto di partenza; le ricerche già fatte restano. */
    private fun enter(roomIndex: Int, current: GameState): GameState = current.copy(
        phase = Phase.PLAYING,
        roomIndex = roomIndex,
        room = roomAt(roomIndex, current.places[roomIndex].entrance),
        elevator = current.elevator.copy(destination = null),
        visitedRooms = current.visitedRooms + roomIndex,
        notice = null,
    )

    /** Si apre solo la porta verso l'ascensore. */
    private fun roomAt(roomIndex: Int, entrance: Side): Room {
        val map = rooms[roomIndex]
        return Room(map, openSides = setOf(entrance), agent = map.agentAt(entrance), calmSeconds = Tuning.ROBOT_CALM_SECONDS)
    }

    private val Agent.isOutside: Boolean
        get() = x < DOOR_DEPTH || x > RoomPlan.COLUMNS - DOOR_DEPTH

    private fun capture(current: GameState): GameState =
        current.withTimeChange(Notice.CAUGHT, -Tuning.CAPTURE_PENALTY_SECONDS)
            .copy(phase = Phase.CAUGHT, captures = current.captures + 1, pauseSeconds = Tuning.CAPTURE_PAUSE_SECONDS)

    private fun waitAfterCapture(current: GameState): GameState {
        val seconds = current.pauseSeconds - STEP_SECONDS
        if (seconds > 0f) return current.copy(pauseSeconds = seconds)
        if (current.stepsLeft == 0) return current.copy(phase = Phase.TIME_OVER)
        return enter(current.roomIndex, current)
    }

    private fun search(current: GameState): GameState {
        val spot = current.reachableSpot ?: return current
        val id = SpotId(current.roomIndex, spot)
        val seconds = (current.searchSeconds[id] ?: 0f) + STEP_SECONDS
        val searched = current.copy(searching = spot, searchSeconds = current.searchSeconds + (id to seconds))
        return if (seconds < current.secondsNeeded(id)) searched else finishSearch(searched, id)
    }

    private fun finishSearch(current: GameState, id: SpotId): GameState = when (id.spot.kind) {
        Cell.CONSOLE -> current.copy(phase = Phase.WON)
        Cell.TERMINAL -> unlockTerminal(current, id)
        else ->
            if (contents[id] == Content.BATTERY && current.energy == Tuning.MAX_ENERGY) {
                // La batteria resta nel mobile, per quando servirà.
                current.copy(searchSeconds = current.searchSeconds - id).withNotice(Notice.BATTERY_FULL)
            } else {
                openFurniture(current.copy(emptySpots = current.emptySpots + id), contents[id])
            }
    }

    /** Montacarichi a posto e robot fermi. A volte l'Agente X viene a richiuderlo. */
    private fun unlockTerminal(current: GameState, id: SpotId): GameState {
        val room = current.room.copy(
            lifts = current.room.map.shafts.map { Lift(it) },
            robots = current.room.robots.map { it.calmed() },
            robotStopSeconds = Tuning.ROBOT_STOP_SECONDS,
        )
        val unlocked = current.copy(
            room = room,
            searchSeconds = current.searchSeconds - id,
            lockedTerminals = current.lockedTerminals - id,
        )
        if (!isRivalComing(current)) return unlocked.withNotice(Notice.TERMINAL_UNLOCKED)
        val rival = Rival(id.spot, doorX = room.map.serviceDoorFor(id.spot))
        return unlocked.copy(room = room.copy(rival = rival), lastRivalRoom = current.roomIndex).withNotice(Notice.RIVAL_COMING)
    }

    private fun isRivalComing(current: GameState): Boolean =
        current.visitedRooms.size >= Tuning.RIVAL_FIRST_ROOM &&
            current.roomIndex != current.lastRivalRoom &&
            random.nextFloat() < Tuning.RIVAL_CHANCE

    private fun openFurniture(current: GameState, content: Content?): GameState = when (content) {
        Content.FRAGMENT -> current.copy(fragmentsFound = current.fragmentsFound + 1).withNotice(Notice.FRAGMENT_FOUND)
        Content.EXTRA_TIME -> current.withTimeChange(Notice.EXTRA_TIME, Tuning.EXTRA_TIME_SECONDS)
        Content.BATTERY -> current.copy(energy = (current.energy + Tuning.BATTERY_ENERGY).coerceAtMost(Tuning.MAX_ENERGY))
            .withNotice(Notice.BATTERY_FOUND)
        Content.ALARM -> current.withTimeChange(Notice.ALARM, -Tuning.ALARM_SECONDS)
        null -> current.withNotice(Notice.NOTHING_FOUND)
    }

    companion object {
        const val STEPS_PER_SECOND = 60
        const val STEP_SECONDS = 1f / STEPS_PER_SECOND
        private const val DOOR_DEPTH = 0.5f
    }
}
