package io.github.michelelopsdev.zeroagent.core

import kotlin.random.Random

/** Un punto da cercare in una certa stanza. */
data class SpotId(val roomIndex: Int, val spot: Spot)

/** Cosa si può trovare in un mobile. */
enum class Content { FRAGMENT, EXTRA_TIME, BATTERY, ALARM }

/** Riempie i mobili della partita. Quelli che non compaiono nel risultato sono vuoti. */
internal fun placeContents(rooms: List<RoomMap>, random: Random): Map<SpotId, Content> {
    val furniture = rooms.mapIndexed { index, room ->
        room.spots.filter { it.kind == Cell.FURNITURE }.map { SpotId(index, it) }
    }.filter { it.isNotEmpty() }
    val fragments = placeFragments(furniture, random)
    val others = List(Tuning.EXTRA_TIMES) { Content.EXTRA_TIME } +
        List(Tuning.BATTERIES) { Content.BATTERY } +
        List(Tuning.ALARMS) { Content.ALARM }
    val free = furniture.flatten() - fragments
    return fragments.associateWith { Content.FRAGMENT } + free.shuffled(random).zip(others)
}

/** I frammenti sono sparsi: da 1 a 3 per stanza, 12 in tutto. */
private fun placeFragments(furniture: List<List<SpotId>>, random: Random): Set<SpotId> {
    val counts = generateSequence { furniture.map { Tuning.FRAGMENTS_PER_ROOM.random(random) } }
        .first { it.sum() == Tuning.FRAGMENTS }
    return furniture.zip(counts).flatMap { (spots, count) -> spots.shuffled(random).take(count) }.toSet()
}
