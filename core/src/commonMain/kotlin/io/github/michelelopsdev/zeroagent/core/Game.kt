package io.github.michelelopsdev.zeroagent.core

import kotlin.random.Random

/**
 * Una partita. Avanza a passi fissi: stesse stanze, stesso seed e stessi comandi danno sempre la stessa partita.
 * Si passa da una stanza all'altra con l'ascensore. L'ultima si apre con il cifrario risolto; nel percorso finale la seguono altre stanze.
 */
class Game(private val rooms: List<RoomMap>, state: GameState) {
    var state: GameState = state
        private set

    /** [rooms] sono le stanze di [level], contato da 1; [extraSeconds] è il tempo in più di chi ha chiesto aiuto. */
    constructor(rooms: List<RoomMap>, seed: Long, agentKind: AgentKind = AgentKind.ZERO, level: Int = 1, extraSeconds: Int = 0) :
        this(rooms, newGame(rooms, Random(seed), agentKind, level, extraSeconds))

    fun step(input: GameInput) {
        state = when (state.phase) {
            Phase.IN_ELEVATOR -> rideElevator(state.tick(isClockRunning = !Tuning.ELEVATOR_STOPS_CLOCK))
            Phase.PLAYING -> play(state.tick(isClockRunning = true), if (state.room.stunSeconds > 0f) GameInput() else input)
            Phase.CAUGHT -> waitAfterCapture(state)
            Phase.WON, Phase.TIME_OVER -> state
        }
    }

    /** La stanza toccata sulla mappa: la cabina ci va e, arrivata, la porta si apre. */
    fun chooseRoom(roomIndex: Int) {
        if (state.phase != Phase.IN_ELEVATOR) return
        val isLocked = roomIndex == rooms.finalRoom && !state.cipher.isSolved
        state = if (isLocked) {
            state.withNotice(Notice.DOOR_LOCKED)
        } else {
            state.copy(elevator = state.elevator.copy(destination = roomIndex))
        }
    }

    /** Dopo il tempo scaduto nel percorso finale: si riparte dal suo inizio, con le trappole in un altro ordine. */
    fun retryRun() {
        val run = state.finalRun
        if (state.isRunLost && run != null) state = state.startRun(rooms, run.seed + 1)
    }

    /** Uno scatto dell'anello su cui si lavora, in senso orario (1) o antiorario (-1). */
    fun turnRing(direction: Int) {
        if (state.canTurnRing) state = state.copy(cipher = state.cipher.turn(direction))
    }

    /** Il suggerimento: l'anello va a posto da solo, ma costa tempo. */
    fun alignRing() {
        if (state.canAlignRing) state = state.copy(cipher = state.cipher.align()).withTimeChange(Notice.HINT_USED, -Tuning.HINT_SECONDS)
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
        if (current.secondsLeft <= 0) return current.withStepsLeft(0).copy(phase = Phase.TIME_OVER)
        val room = current.room.step(input, hasEnergy = current.energy > 0)
        val before = current.room.agent
        val hasUsedAirMove = room.agent.hasUsedAirMove && !before.hasUsedAirMove
        val hasUsedInvisibility = room.agent.invisibleSeconds > before.invisibleSeconds
        val spent = when {
            hasUsedAirMove -> current.spentOnAirMove()
            hasUsedInvisibility -> current.copy(energy = current.energy - 1)
            else -> current
        }
        val moved = spent.copy(room = room, searching = null, isSearchFinished = current.isSearchFinished && input.search)
            .lockedByRival(current.room.rival).usePower(input).recharged().expectRival().stepRun()
        return when {
            moved.room.isAgentCaught -> moved.savedByBonus() ?: capture(moved)
            moved.room.isAgentShocked -> moved.shocked()
            moved.room.agent.isOutside && moved.finalRun != null -> moved.enterNextRunRoom(rooms)
            moved.room.agent.isOutside -> moved.copy(phase = Phase.IN_ELEVATOR, notice = null, scannedRoom = null)
            input.search && input.horizontal == 0 && !moved.isSearchFinished -> search(moved)
            else -> moved
        }
    }

    private fun GameState.tick(isClockRunning: Boolean): GameState {
        val seconds = (noticeSeconds - STEP_SECONDS).coerceAtLeast(0f)
        val ticked = copy(noticeSeconds = seconds, notice = notice.takeIf { seconds > 0f })
        return if (isClockRunning) ticked.withStepsLeft((finalRun?.stepsLeft ?: stepsLeft) - 1) else ticked
    }

    /** Entrando, montacarichi e robot tornano al punto di partenza; le ricerche già fatte restano. */
    private fun enter(roomIndex: Int, current: GameState): GameState = if (rooms[roomIndex].isRun) current.startRun(rooms, current.runSeed) else current.copy(
        phase = Phase.PLAYING,
        roomIndex = roomIndex,
        room = rooms[roomIndex].enteredFrom(current.places[roomIndex].entrance, current.agentKind, Tuning.LEVELS[current.level - 1].robotPace),
        elevator = current.elevator.copy(destination = null),
        visitedRooms = current.visitedRooms + roomIndex,
        notice = null,
    )

    private val Agent.isOutside: Boolean
        get() = x < DOOR_DEPTH || x > RoomPlan.COLUMNS - DOOR_DEPTH

    private fun capture(current: GameState): GameState =
        current.withTimeChange(Notice.CAUGHT, if (current.finalRun == null) -Tuning.CAPTURE_PENALTY_SECONDS else -Tuning.RUN_PENALTY_SECONDS)
            .copy(phase = Phase.CAUGHT, captures = current.captures + 1, pauseSeconds = Tuning.CAPTURE_PAUSE_SECONDS)

    private fun waitAfterCapture(current: GameState): GameState {
        val seconds = current.pauseSeconds - STEP_SECONDS
        if (seconds > 0f) return current.copy(pauseSeconds = seconds)
        return when {
            current.secondsLeft == 0 -> current.copy(phase = Phase.TIME_OVER)
            current.finalRun != null -> current.returnToCheckpoint()
            else -> enter(current.roomIndex, current)
        }
    }

    private fun search(current: GameState): GameState {
        val spot = current.reachableSpot ?: return callLift(current)
        val id = SpotId(current.roomIndex, spot)
        val seconds = (current.searchSeconds[id] ?: 0f) + STEP_SECONDS
        val searched = current.copy(searching = spot, searchSeconds = current.searchSeconds + (id to seconds))
        return if (seconds < current.secondsNeeded(id)) searched else finishSearch(searched.copy(isSearchFinished = true), id)
    }

    /** Una pressione, una chiamata: per un'altra bisogna lasciare SEARCH. */
    private fun callLift(current: GameState): GameState {
        val lift = current.callableLift ?: return current
        return current.copy(room = current.room.callLift(lift), isSearchFinished = true)
    }

    private fun finishSearch(current: GameState, id: SpotId): GameState = when (id.spot.kind) {
        Cell.CONSOLE -> current.copy(phase = Phase.WON)
        Cell.TERMINAL -> unlockTerminal(current, id)
        else -> openFurniture(current, id).withNote(rooms)
    }

    companion object {
        const val STEPS_PER_SECOND = 60
        const val STEP_SECONDS = 1f / STEPS_PER_SECOND
        private const val DOOR_DEPTH = 0.5f
    }
}
