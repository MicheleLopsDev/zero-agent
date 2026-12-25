package io.github.michelelopsdev.zeroagent.core

import kotlin.random.Random
import kotlinx.serialization.Serializable

/** Un punto da cercare in una certa stanza. */
@Serializable
data class SpotId(val roomIndex: Int, val spot: Spot)

/** Un potere da usare una volta sola. Se ne tiene uno alla volta; quelli con [isAutomatic] scattano da soli. */
enum class Bonus(val isAutomatic: Boolean) {
    SHIELD(isAutomatic = true),
    GRAPPLE(isAutomatic = true),
    JAMMER(isAutomatic = false),
    SCANNER(isAutomatic = false),
    LURE(isAutomatic = false),
    PASS_KEY(isAutomatic = false),
}

/** Un potenziamento: funziona da solo dal momento in cui si trova alla fine del livello, senza occupare il posto del bonus. */
enum class Upgrade {
    /** I terminali si sbloccano più in fretta. */
    DECODER,

    /** SEARCH, dove non c'è niente da cercare, chiama il montacarichi al proprio piano. */
    LIFT_REMOTE,
}

/** Cosa si può trovare in un mobile. */
enum class Content(val bonus: Bonus? = null, val upgrade: Upgrade? = null) {
    EXTRA_TIME, BATTERY, MAP, ALARM,
    SHIELD(Bonus.SHIELD), GRAPPLE(Bonus.GRAPPLE), JAMMER(Bonus.JAMMER), SCANNER(Bonus.SCANNER), LURE(Bonus.LURE), PASS_KEY(Bonus.PASS_KEY),
    DECODER(upgrade = Upgrade.DECODER), LIFT_REMOTE(upgrade = Upgrade.LIFT_REMOTE);

    companion object {
        fun of(bonus: Bonus): Content = entries.first { it.bonus == bonus }
    }
}

/** I mobili della partita. Quelli che mancano in [contents] sono vuoti; [lamps] sono quelli con la spia accesa. */
internal class Furniture(val contents: Map<SpotId, Content>, val lamps: Set<SpotId>)

/** Prima il tempo, garantito in ogni stanza; poi le batterie, il rampino dove si può cadere e tutto il resto a caso. */
internal fun fillFurniture(rooms: List<RoomMap>, random: Random, supplies: Supplies): Furniture {
    val shuffled = rooms.mapIndexed { index, room ->
        room.spots.filter { it.kind == Cell.FURNITURE }.map { SpotId(index, it) }.shuffled(random)
    }.filter { it.isNotEmpty() }
    val times = shuffled.flatMap { it.take(Tuning.EXTRA_TIMES_PER_ROOM) }
    val free = shuffled.map { it.drop(Tuning.EXTRA_TIMES_PER_ROOM) }
    val batteries = free.flatMap { it.take(Tuning.BATTERIES_PER_ROOM) }.shuffled(random).take(supplies.batteries)
    val rest = (free.flatten() - batteries.toSet()).shuffled(random)
    val grapple = rest.find { rooms[it.roomIndex].hasVoid }
    val others = listOf(Content.DECODER, Content.LIFT_REMOTE) + List(supplies.scanners) { Content.SCANNER } +
        List(supplies.lures) { Content.LURE } + List(supplies.passKeys) { Content.PASS_KEY } +
        List(supplies.maps) { Content.MAP } + List(supplies.shields) { Content.SHIELD } +
        List(supplies.jammers) { Content.JAMMER } + List(supplies.alarms) { Content.ALARM }
    val contents = times.associateWith { Content.EXTRA_TIME } +
        batteries.associateWith { Content.BATTERY } +
        listOfNotNull(grapple).associateWith { Content.GRAPPLE } +
        (rest - setOfNotNull(grapple)).zip(others)
    return Furniture(contents, lamps = shuffled.map { it.first() }.toSet())
}
