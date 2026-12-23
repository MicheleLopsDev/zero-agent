package io.github.michelelopsdev.zeroagent.core

import kotlin.math.floor
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

// Due superfici che si toccano appena non sono una sovrapposizione.
private const val EDGE = 0.001f

/** Ciò che si muove nella stanza in un certo istante. */
@Serializable
data class Room(
    @Contextual val map: RoomMap,
    val openSides: Set<Side>,
    val agent: Agent,
    val lifts: List<Lift> = map.liftsAtStart(),
    val robots: List<Robot> = map.robotsAtStart(),
    /** Per quanto restano fermi i robot. Da fermi non catturano. */
    val robotStopSeconds: Float = 0f,
    /** Per quanto i robot non inseguono: si è appena entrati. */
    val calmSeconds: Float = 0f,
    val rival: Rival? = null,
    /** L'ultimo punto in cui l'agente era in piedi su una piattaforma: qui lo riporta il rampino. */
    val lastFooting: Agent = agent,
    /** Per quanto i robot non possono prenderlo. */
    val safeSeconds: Float = 0f,
    val shot: Shot? = null,
) {
    val currentLift: Lift?
        get() = lifts.find { it.carries(agent) }

    val hasAgentFallen: Boolean
        get() = agent.y > RoomPlan.ROWS + Agent.HEIGHT

    /** I robot che lo stanno toccando. Fermi o spenti non catturano. */
    val catchingRobots: List<Robot>
        get() = if (robotStopSeconds > 0f || safeSeconds > 0f || agent.isInvisible) emptyList() else robots.filter { !it.isOff && it.box.overlaps(agent.box) }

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
}
