package io.github.michelelopsdev.zeroagent.core

import kotlin.random.Random

/** Un punto da cercare in una certa stanza. */
data class SpotId(val roomIndex: Int, val spot: Spot)

/** Sceglie i mobili che contengono i frammenti: da 1 a 3 per stanza, 12 in tutto. */
internal fun placeFragments(rooms: List<RoomMap>, random: Random): Set<SpotId> {
    val furniture = rooms.mapIndexed { index, room ->
        room.spots.filter { it.kind == Cell.FURNITURE }.map { SpotId(index, it) }
    }.filter { it.isNotEmpty() }
    val counts = generateSequence { furniture.map { Tuning.FRAGMENTS_PER_ROOM.random(random) } }
        .first { it.sum() == Tuning.FRAGMENTS }
    return furniture.zip(counts).flatMap { (spots, count) -> spots.shuffled(random).take(count) }.toSet()
}
