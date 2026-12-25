package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs

/** Quanto possono essere affondati i piedi in un montacarichi che sale, perché li sollevi. */
private const val PUSH_DEPTH = 0.5f

/** Dal centro del pozzo: ci arriva chi è sulle prime due caselle accanto. */
private const val CALL_REACH = Lift.WIDTH / 2 + 2f

/** Tolto il bordo, chi viaggia non tocca le piattaforme accanto per un errore di arrotondamento. */
private const val SIDE_GAP = 0.01f

/** Da fermi, su o giù fanno partire il montacarichi su cui si è. */
internal fun Room.startLift(input: GameInput): Room {
    val lift = currentLift ?: return this
    if (lift.isMoving || input.vertical == 0 || input.horizontal != 0) return this
    val stop = lift.nextStop(input.vertical) ?: return this
    return withLift(lift.copy(target = stop))
}

/** Il montacarichi fermo più vicino che può arrivare al piano dell'agente e non c'è già. Senza telecomando si chiama solo dal bordo del suo pozzo. */
fun Room.callableLift(isRemote: Boolean): Lift? =
    lifts.filter { agent.onGround && !it.isMoving && it.y != agent.y && agent.y.toInt() in it.shaft.stops && (isRemote || distanceTo(it) <= CALL_REACH) }
        .minByOrNull(::distanceTo)

private fun Room.distanceTo(lift: Lift): Float = abs(lift.shaft.column + Lift.WIDTH / 2 - agent.x)

/** Fa venire [lift] al piano dell'agente. */
fun Room.callLift(lift: Lift): Room = withLift(lift.copy(target = agent.y.toInt()))

/** Un montacarichi partito arriva alla fermata anche se intanto l'agente salta o scende. */
internal fun Room.moveLifts(): Room = lifts.filter { it.isMoving }.fold(this) { room, lift -> room.moveLift(lift) }

private fun Room.moveLift(lift: Lift): Room {
    val moved = lift.advance(Tuning.LIFT_SPEED * Game.STEP_SECONDS)
    val next = withLift(moved).copy(robots = robots.carriedBy(lift, moved))
    val isTouching = moved.box.overlaps(agent.box)
    val isOnTop = lift.carries(agent) || (isTouching && !agent.isHanging && agent.y - moved.y < PUSH_DEPTH)
    return when {
        isOnTop -> next.carryAgent(moved) ?: this
        // Aspetta, invece di schiacciarlo.
        isTouching -> this
        else -> next
    }
}

/** L'agente segue il montacarichi. Se urterebbe una piattaforma si scosta verso il centro; null se non c'è posto. */
private fun Room.carryAgent(lift: Lift): Room? {
    val carried = agent.copy(y = lift.y, velocityY = 0f).landed()
    val centered = carried.copy(
        x = agent.x.coerceIn(lift.shaft.column + Agent.HALF_WIDTH + SIDE_GAP, lift.shaft.column + Lift.WIDTH - Agent.HALF_WIDTH - SIDE_GAP),
    )
    return listOf(carried, centered).find { !isBlocked(it.box) }?.let { copy(agent = it) }
}

private fun Room.withLift(lift: Lift): Room = copy(lifts = lifts.map { if (it.shaft == lift.shaft) lift else it })
