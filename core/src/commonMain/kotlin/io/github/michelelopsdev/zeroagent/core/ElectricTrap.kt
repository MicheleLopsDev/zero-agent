package io.github.michelelopsdev.zeroagent.core

import kotlinx.serialization.Serializable

// La corrente non arriva fino ai bordi della piastra.
private const val TRAP_EDGE = 0.2f

/**
 * Una trappola elettrica nel pavimento, lunga [length] caselle. È sempre accesa e niente la spegne: si salta.
 * Se è nascosta la tradisce solo una scintilla, finché non dà la prima scossa o non la mostra lo scanner.
 */
@Serializable
data class ElectricTrap(val column: Int, val row: Int, val length: Int, val isHidden: Boolean) {
    val floor: Float
        get() = row + 1f

    /** Dove passa la corrente: un po' più stretta della piastra, a favore di chi salta. */
    val box: Box
        get() = Box(column + TRAP_EDGE, floor - Tuning.TRAP_HEIGHT, column + length - TRAP_EDGE, floor)
}

/** Le trappole colpiscono anche chi è invisibile, la scarica di un robot no. */
val Room.isAgentShocked: Boolean
    get() = safeSeconds == 0f && (isOnTrap || (!agent.isInvisible && robotStopSeconds == 0f && isHitBySparks))

private val Room.isOnTrap: Boolean
    get() = map.electricTraps.any { it.box.overlaps(agent.box) }

private val Room.isHitBySparks: Boolean
    get() = robots.any { it.patrol.kind == RobotKind.SPARKER && it.beam?.overlaps(agent.box) == true }

/** La scossa costa tempo e blocca per un attimo, ma si resta dove si è: anche nel percorso finale, dove costa quanto gli altri errori. Lo scudo la assorbe. */
internal fun GameState.shocked(): GameState {
    val isFound = room.map.electricTraps.any { it.isHidden && it.box.overlaps(room.agent.box) }
    val found = copy(foundTraps = if (isFound) foundTraps + roomIndex else foundTraps, room = room.copy(safeSeconds = Tuning.SHOCK_SAFE_SECONDS))
    if (bonus == Bonus.SHIELD) return found.copy(bonus = null).withNotice(Notice.SHIELD_USED)
    val stunned = found.room.copy(stunSeconds = Tuning.SHOCK_STUN_SECONDS, agent = room.agent.copy(velocityX = 0f, dashSeconds = 0f))
    return found.copy(room = stunned).withTimeChange(Notice.SHOCKED, if (finalRun == null) -Tuning.SHOCK_PENALTY_SECONDS else -Tuning.RUN_PENALTY_SECONDS)
}
