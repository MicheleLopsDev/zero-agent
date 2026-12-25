package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs
import kotlin.random.Random
import kotlinx.serialization.Serializable

/**
 * Il percorso finale: una fila di stanze da attraversare in poco tempo, mentre il rivale accende le trappole dalla sua cabina.
 * Ha un cronometro suo, uguale per tutti: quello del livello resta fermo.
 */
@Serializable
data class FinalRun(
    /** Decide l'ordine delle trappole. */
    val seed: Int,
    /** Da dove si riparte dopo un errore. */
    val checkpoint: Agent,
    val rivalX: Float,
    /** La stanza del percorso in cui si è, da 0. */
    val roomNumber: Int = 0,
    val stepsLeft: Int = Tuning.RUN_SECONDS * Game.STEPS_PER_SECOND,
    /** Quanto manca alla prossima trappola. */
    val trapSeconds: Float = Tuning.TRAP_FIRST_SECONDS,
    val trapsUsed: Int = 0,
    /** L'ultima trappola accesa: il rivale va alla sua leva. */
    val lastTrap: Int? = null,
)

/** La stanza che si apre con il cifrario: l'ultima, oppure la prima del percorso finale. */
val List<RoomMap>.finalRoom: Int
    get() = indexOfFirst { it.isRun }.takeIf { it >= 0 } ?: lastIndex

/** Tutti partono con la batteria piena e senza bonus. */
internal fun GameState.startRun(rooms: List<RoomMap>, seed: Int): GameState {
    val entered = enterRunRoom(rooms, rooms.finalRoom)
    return entered.copy(
        phase = Phase.PLAYING,
        finalRun = FinalRun(seed, checkpoint = entered.room.agent, rivalX = entered.room.cabinX),
        elevator = elevator.copy(destination = null),
        energy = Tuning.MAX_ENERGY,
        recharge = 0f,
        batteriesFound = 0,
        bonus = null,
        searchSeconds = emptyMap(),
    ).withNotice(Notice.RUN_STARTED, Tuning.RUN_NOTICE_SECONDS)
}

internal fun GameState.enterNextRunRoom(rooms: List<RoomMap>): GameState {
    val entered = enterRunRoom(rooms, roomIndex + 1)
    return entered.copy(
        finalRun = finalRun?.copy(
            checkpoint = entered.room.agent,
            rivalX = entered.room.cabinX,
            roomNumber = finalRun.roomNumber + 1,
            trapSeconds = Tuning.TRAP_FIRST_SECONDS,
            lastTrap = null,
        ),
    )
}

/** Si entra da sinistra e non si torna indietro: resta aperta solo l'uscita, se c'è un'altra stanza. */
private fun GameState.enterRunRoom(rooms: List<RoomMap>, index: Int): GameState {
    val room = rooms[index].enteredFrom(Side.LEFT, agentKind, Tuning.LEVELS[level - 1].robotPace)
    val exits = if (index == rooms.lastIndex) emptySet() else setOf(Side.RIGHT)
    return copy(roomIndex = index, room = room.copy(openSides = exits), visitedRooms = visitedRooms + index)
}

/** Dopo un errore: stessa stanza, dall'ultimo punto di ripresa, con la batteria carica, le trappole a riposo e un attimo di protezione. */
internal fun GameState.returnToCheckpoint(): GameState {
    val run = finalRun ?: return this
    return copy(
        phase = Phase.PLAYING,
        room = room.copy(
            agent = run.checkpoint,
            robots = room.map.robotsAtStart(),
            traps = emptyList(),
            shot = null,
            safeSeconds = Tuning.RUN_SAFE_SECONDS,
        ),
        finalRun = run.copy(trapSeconds = Tuning.TRAP_FIRST_SECONDS),
        energy = maxOf(energy, Tuning.MAX_ENERGY),
        notice = null,
    )
}

/** Un passo del percorso: punti di ripresa, rivale e trappole. */
internal fun GameState.stepRun(): GameState = if (finalRun == null) this else useCheckpoint().moveRivalToLever().startTrap()

/** Sul punto di ripresa ci si ricarica: chi ha finito la batteria non resta mai bloccato. */
private fun GameState.useCheckpoint(): GameState {
    val spot = room.map.checkpoints.find { it.isReachableBy(room.agent) } ?: return this
    val checkpoint = Agent(spot.x, spot.floor, agentKind, facing = room.agent.facing, jumpHeld = true)
    // Si riparte rivolti dove si andava la prima volta che ci si è passati.
    val isNew = finalRun?.checkpoint?.x != spot.x || finalRun.checkpoint.y != spot.floor
    return copy(
        finalRun = if (isNew) finalRun?.copy(checkpoint = checkpoint) else finalRun,
        energy = maxOf(energy, Tuning.MAX_ENERGY),
    )
}

private fun GameState.moveRivalToLever(): GameState {
    val run = finalRun ?: return this
    val lever = run.lastTrap?.let { room.cabinX + LEVER_DISTANCE * (room.map.traps[it].kind.ordinal - 1) } ?: return this
    val distance = Tuning.RUN_SPEED * Game.STEP_SECONDS
    return if (abs(lever - run.rivalX) <= distance) this else copy(finalRun = run.copy(rivalX = run.rivalX + if (lever > run.rivalX) distance else -distance))
}

private fun GameState.startTrap(): GameState {
    val run = finalRun ?: return this
    val rules = Tuning.RUN_ROOMS[run.roomNumber]
    val waiting = copy(finalRun = run.copy(trapSeconds = run.trapSeconds - Game.STEP_SECONDS))
    if (run.trapSeconds > 0f || room.traps.size >= rules.trapsAtOnce) return waiting
    val choices = room.trapsAhead(isSearching = searching != null)
    // Mai la stessa due volte di fila, se ce n'è un'altra.
    val trap = (choices - setOfNotNull(run.lastTrap)).ifEmpty { choices }.randomOrNull(Random(run.seed * SEED_STEP + run.trapsUsed)) ?: return waiting
    return copy(
        room = room.copy(traps = room.traps + Trap(trap)),
        finalRun = run.copy(trapSeconds = rules.trapSeconds, trapsUsed = run.trapsUsed + 1, lastTrap = trap),
    )
}

private val Room.cabinX: Float
    get() = checkNotNull(map.cabin) { "Manca la cabina in ${map.plan.id}" }.x

/** Una leva per ogni tipo di trappola, al centro la prima posizione del rivale. */
const val LEVER_DISTANCE = 1.2f
private const val SEED_STEP = 1_000
