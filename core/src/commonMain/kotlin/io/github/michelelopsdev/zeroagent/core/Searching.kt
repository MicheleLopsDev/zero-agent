package io.github.michelelopsdev.zeroagent.core

/** Un mobile aperto fino in fondo. Ciò che non serve adesso resta lì, in vista. */
internal fun openFurniture(current: GameState, id: SpotId): GameState {
    val content = current.contents[id]
    val bonus = content?.bonus
    if (bonus != null) return current.takeBonus(id, bonus)
    return current.copy(emptySpots = current.emptySpots + id, contents = current.contents - id).receive(content)
}

/** Con un bonus già in mano la prima ricerca lo mostra soltanto; cercando di nuovo si scambiano. */
private fun GameState.takeBonus(id: SpotId, found: Bonus): GameState {
    if (bonus != null && id !in openedSpots) return leftIn(id, Content.of(found)).withNotice(Notice.HANDS_FULL)
    val taken = copy(bonus = found, isBonusReady = true).withNotice(found.notice)
    return if (bonus != null) {
        taken.leftIn(id, Content.of(bonus))
    } else {
        taken.copy(emptySpots = emptySpots + id, contents = contents - id)
    }
}

private fun GameState.leftIn(id: SpotId, content: Content) =
    copy(contents = contents + (id to content), openedSpots = openedSpots + id, searchSeconds = searchSeconds - id)

private fun GameState.receive(content: Content?): GameState = when (content) {
    Content.EXTRA_TIME -> withTimeChange(Notice.EXTRA_TIME, Tuning.EXTRA_TIME_SECONDS)
    Content.ALARM -> withTimeChange(Notice.ALARM, -Tuning.ALARM_SECONDS)
    Content.BATTERY -> copy(
        energy = (energy + Tuning.BATTERY_ENERGY).coerceAtMost(Tuning.MAX_ENERGY),
        batteriesFound = batteriesFound + 1,
    ).withNotice(Notice.BATTERY_FOUND)
    // Ne basta una: l'altra non serve più, quindi il suo mobile resta vuoto.
    Content.MAP -> copy(hasMap = true, contents = contents.filterValues { it != Content.MAP }).withNotice(Notice.MAP_FOUND)
    Content.DECODER -> copy(upgrades = upgrades + Upgrade.DECODER).withNotice(Notice.DECODER_FOUND, Tuning.UPGRADE_NOTICE_SECONDS)
    Content.LIFT_REMOTE -> copy(upgrades = upgrades + Upgrade.LIFT_REMOTE).withNotice(Notice.LIFT_REMOTE_FOUND, Tuning.UPGRADE_NOTICE_SECONDS)
    else -> withNotice(Notice.NOTHING_FOUND)
}

private val Bonus.notice: Notice
    get() = when (this) {
        Bonus.SHIELD -> Notice.SHIELD_FOUND
        Bonus.GRAPPLE -> Notice.GRAPPLE_FOUND
        Bonus.JAMMER -> Notice.JAMMER_FOUND
        Bonus.SCANNER -> Notice.SCANNER_FOUND
        Bonus.LURE -> Notice.LURE_FOUND
        Bonus.PASS_KEY -> Notice.PASS_KEY_FOUND
    }
