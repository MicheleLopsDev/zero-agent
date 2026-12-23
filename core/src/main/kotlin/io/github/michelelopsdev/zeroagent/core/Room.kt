package io.github.michelelopsdev.zeroagent.core

import kotlin.math.floor

/** Ciò che si muove nella stanza in un certo istante. */
data class Room(
    val map: RoomMap,
    val openSides: Set<Side>,
    val agent: Agent,
    val lifts: List<Lift> = map.shafts.map { Lift(it) },
    val robots: List<Robot> = map.patrols.map { Robot(it) },
    /** Per quanto restano fermi i robot. Da fermi non catturano. */
    val robotStopSeconds: Float = 0f,
    /** Per quanto i robot non inseguono: si è appena entrati. */
    val calmSeconds: Float = 0f,
    val rival: Rival? = null,
    val shot: Shot? = null,
) {
    val currentLift: Lift?
        get() = lifts.find { it.carries(agent) }

    fun isBlocked(box: Box): Boolean = topOfObstacle(box) != null

    /** Il bordo superiore dell'ostacolo più alto che tocca [box], oppure null se lo spazio è libero. */
    fun topOfObstacle(box: Box): Float? {
        var top: Float? = null
        for (row in cell(box.top)..cell(box.bottom - EDGE)) {
            if ((cell(box.left)..cell(box.right - EDGE)).any { isSolid(it, row) }) {
                top = row.toFloat()
                break
            }
        }
        val liftTop = lifts.filter { it.box.overlaps(box) }.minOfOrNull { it.y }
        return listOfNotNull(top, liftTop).minOrNull()
    }

    private fun isSolid(column: Int, row: Int): Boolean = map.isSolid(column, row) || isClosedDoor(column, row)

    private fun isClosedDoor(column: Int, row: Int): Boolean {
        if (row !in 0 until RoomPlan.ROWS || map.plan.cellAt(column, row) != Cell.DOOR) return false
        return (if (column == 0) Side.LEFT else Side.RIGHT) !in openSides
    }

    private fun cell(value: Float): Int = floor(value).toInt()

    private companion object {
        // Due superfici che si toccano appena non sono una sovrapposizione.
        const val EDGE = 0.001f
    }
}
