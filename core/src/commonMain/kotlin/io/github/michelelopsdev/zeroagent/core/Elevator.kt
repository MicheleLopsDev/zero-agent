package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs
import kotlin.random.Random
import kotlinx.serialization.Serializable

/** Dove si trova una stanza: a che piano, e da che lato del pozzo dell'ascensore. Il piano 0 è il più alto. */
@Serializable
data class RoomPlace(val floor: Int, val side: Side) {
    /** Si entra dalla porta rivolta verso il pozzo. */
    val entrance: Side
        get() = if (side == Side.LEFT) Side.RIGHT else Side.LEFT
}

/** Un pozzo solo, con una stanza per lato a ogni piano: così ogni stanza si raggiunge sempre. */
internal fun placeRooms(count: Int, random: Random): List<RoomPlace> {
    val floors = (count + 1) / 2
    return (0 until floors).flatMap { floor -> Side.entries.map { RoomPlace(floor, it) } }.shuffled(random).take(count)
}

/** Nel percorso finale si entra sempre da sinistra: la sua stanza sta a destra del pozzo, scambiata se serve con quella di fronte. */
internal fun List<RoomPlace>.withLastOnTheRight(): List<RoomPlace> {
    val last = last()
    if (last.side == Side.RIGHT) return this
    return map { if (it.floor == last.floor) it.copy(side = it.entrance) else it }
}

/** La cabina: [floor] ha i decimali mentre viaggia, [destination] è la stanza scelta sulla mappa. */
@Serializable
data class Elevator(val floor: Float, val destination: Int? = null) {
    fun moveTowards(targetFloor: Int, distance: Float): Elevator {
        val target = targetFloor.toFloat()
        if (abs(target - floor) <= distance) return copy(floor = target)
        return copy(floor = if (target > floor) floor + distance else floor - distance)
    }
}
