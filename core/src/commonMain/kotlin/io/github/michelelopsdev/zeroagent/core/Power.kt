package io.github.michelelopsdev.zeroagent.core

/**
 * Il tasto POWER. Di solito usa il potere personale appena lo si preme. Con un bonus da attivare in mano agisce quando
 * lo si lascia, perché tenendolo premuto si passa dal bonus al potere personale e viceversa.
 */
internal fun GameState.usePower(input: GameInput): GameState {
    val isPressed = input.power && powerSeconds == 0f
    val isReleased = !input.power && powerSeconds > 0f
    val isTap = powerSeconds < Tuning.SWITCH_POWER_SECONDS
    val next = copy(powerSeconds = if (input.power) powerSeconds + Game.STEP_SECONDS else 0f)
    val canSwitch = bonus != null && !bonus.isAutomatic
    return when {
        room.agent.isHanging -> next
        !canSwitch -> if (isPressed) next.usePersonalPower(input) else next
        isReleased && isTap -> if (isBonusReady) next.useBonus() else next.usePersonalPower(input)
        isTap && next.powerSeconds >= Tuning.SWITCH_POWER_SECONDS -> next.copy(isBonusReady = !isBonusReady)
        else -> next
    }
}

/** La batteria si ricarica da sola, solo mentre il tempo scorre e non da invisibile. Più batterie si trovano, più è veloce. */
internal fun GameState.recharged(): GameState {
    if (room.agent.isInvisible) return this
    if (energy == Tuning.MAX_ENERGY) return copy(recharge = 0f)
    val speed = 1 + batteriesFound * Tuning.BATTERY_RECHARGE_BOOST
    val next = recharge + speed * Game.STEP_SECONDS / Tuning.RECHARGE_SECONDS
    return if (next < 1f) copy(recharge = next) else copy(energy = energy + 1, recharge = 0f)
}

/** Doppia capriola e scatto usano una parte di tacca: si prende prima dalla ricarica in corso. */
internal fun GameState.spentOnAirMove(): GameState = when {
    recharge >= Tuning.AIR_MOVE_ENERGY -> copy(recharge = recharge - Tuning.AIR_MOVE_ENERGY)
    else -> copy(energy = energy - 1, recharge = recharge + 1 - Tuning.AIR_MOVE_ENERGY)
}

/** La pistola EMP di Zero, che svuota la batteria: più era carica, più il robot resta spento. O l'invisibilità di X, che funziona solo da ferma e si spegne premendo di nuovo. */
private fun GameState.usePersonalPower(input: GameInput): GameState {
    val agent = room.agent
    return when {
        agent.isInvisible -> copy(room = room.copy(agent = agent.copy(invisibleSeconds = 0f)))
        energy == 0 -> withNotice(Notice.BATTERY_EMPTY)
        agent.kind == AgentKind.ZERO -> copy(energy = 0, room = room.shoot(offSeconds = energy * Tuning.EMP_SECONDS_PER_ENERGY))
        !agent.onGround || !input.isIdle || room.currentLift?.isMoving == true -> withNotice(Notice.KEEP_STILL)
        else -> copy(energy = energy - 1, room = room.copy(agent = agent.copy(invisibleSeconds = Tuning.INVISIBLE_SECONDS)))
    }
}

/** I bonus che si usano con POWER; gli altri scattano da soli. */
private fun GameState.useBonus(): GameState = when (bonus) {
    Bonus.SCANNER -> copy(scannedRoom = roomIndex, foundTraps = foundTraps + roomIndex, bonus = null).withNotice(Notice.SCANNER_USED)
    Bonus.LURE -> throwLure()
    Bonus.PASS_KEY -> usePassKey()
    else -> jamRadio()
}

/** Dove davanti c'è solo il vuoto l'esca non si spreca. */
private fun GameState.throwLure(): GameState {
    val lure = room.lureThrown() ?: return withNotice(Notice.LURE_USELESS)
    return copy(room = room.copy(lure = lure), bonus = null).withNotice(Notice.LURE_USED)
}

/** Il rivale se ne va, o arriva più tardi. Dove non può arrivare il bonus non si spreca. */
private fun GameState.jamRadio(): GameState {
    if (!canRivalCome) return withNotice(Notice.JAMMER_USELESS)
    val seconds = secondsToRival.coerceAtLeast(0f) + Tuning.JAMMER_SECONDS
    return copy(
        room = room.copy(rival = room.rival?.leave()),
        rivalSeconds = rivalSeconds + (roomIndex to seconds),
        bonus = null,
    ).withNotice(Notice.JAMMER_USED)
}

/** Scudo e rampino scattano da soli, al posto della cattura. Null se non c'è niente che salvi. */
internal fun GameState.savedByBonus(): GameState? = when {
    room.hasAgentFallen && bonus == Bonus.GRAPPLE -> copy(room = room.pullAgentUp(), bonus = null).withNotice(Notice.GRAPPLE_USED)
    !room.hasAgentFallen && bonus == Bonus.SHIELD -> copy(room = room.pushRobotsBack(), bonus = null).withNotice(Notice.SHIELD_USED)
    else -> null
}
