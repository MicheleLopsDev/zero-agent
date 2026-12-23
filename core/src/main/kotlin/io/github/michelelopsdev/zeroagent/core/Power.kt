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
        isReleased && isTap -> if (isBonusReady) next.jamRadio() else next.usePersonalPower(input)
        isTap && next.powerSeconds >= Tuning.SWITCH_POWER_SECONDS -> next.copy(isBonusReady = !isBonusReady)
        else -> next
    }
}

/** La pistola EMP di Zero o l'invisibilità di X, che funziona solo da ferma. */
private fun GameState.usePersonalPower(input: GameInput): GameState {
    val agent = room.agent
    return when {
        agent.isInvisible -> this
        energy == 0 -> withNotice(Notice.BATTERY_EMPTY)
        agent.kind == AgentKind.ZERO -> copy(energy = energy - 1, room = room.shoot())
        !agent.onGround || !input.isIdle || room.currentLift?.isMoving == true -> withNotice(Notice.KEEP_STILL)
        else -> copy(energy = energy - 1, room = room.copy(agent = agent.copy(invisibleSeconds = Tuning.INVISIBLE_SECONDS)))
    }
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
