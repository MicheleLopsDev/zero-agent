package io.github.michelelopsdev.zeroagent.core

import kotlinx.serialization.Serializable

/** L'angolo di una piattaforma a cui ci si aggrappa: la casella e, in [side], da che parte sta rispetto all'agente. */
@Serializable
data class Ledge(val column: Int, val row: Int, val side: Int)

/** Zero affronta i robot e si arrampica, X li evita e scatta in aria. Chi non si sceglie diventa il rivale. */
enum class AgentKind {
    ZERO, X;

    val rival: AgentKind
        get() = if (this == ZERO) X else ZERO
}

/** L'agente. [x] è il centro, [y] l'altezza dei piedi: sopra una piattaforma alla riga 9, y vale 9. */
@Serializable
data class Agent(
    val x: Float,
    val y: Float,
    val kind: AgentKind = AgentKind.ZERO,
    val velocityX: Float = 0f,
    val velocityY: Float = 0f,
    val onGround: Boolean = true,
    val facing: Int = 1,
    val secondsSinceGround: Float = 0f,
    val secondsSinceJumpPress: Float = NEVER,
    val jumpHeld: Boolean = false,
    /** Da quanto si tiene premuto JUMP. */
    val jumpHeldSeconds: Float = 0f,
    /** La doppia capriola di Zero o lo scatto di X: una volta sola per salto. */
    val hasUsedAirMove: Boolean = false,
    /** Quanto manca alla fine dello scatto. */
    val dashSeconds: Float = 0f,
    /** Per quanto resta invisibile con la tacca in uso, se non si muove. */
    val invisibleSeconds: Float = 0f,
    /** Il bordo a cui è aggrappato. */
    val ledge: Ledge? = null,
    /** Da quanto si sta arrampicando; 0 se è sospeso e fermo. */
    val climbSeconds: Float = 0f,
    /** Il bordo appena lasciato: non lo riprende finché non tocca terra. */
    val releasedLedge: Ledge? = null,
) {
    val box: Box
        get() = boxAt(x, y)

    val isHanging: Boolean
        get() = ledge != null

    /** In aria per un salto, e non per essere caduto da un bordo. */
    val hasJumped: Boolean
        get() = secondsSinceGround >= NEVER

    val isDashing: Boolean
        get() = dashSeconds > 0f

    /** Vale solo per i robot: cadute e altri pericoli la colpiscono lo stesso. */
    val isInvisible: Boolean
        get() = invisibleSeconds > 0f

    companion object {
        const val HALF_WIDTH = 0.3f
        const val HEIGHT = 1.8f
        const val NEVER = 1000f

        fun boxAt(x: Float, y: Float) = Box(x - HALF_WIDTH, y - HEIGHT, x + HALF_WIDTH, y)
    }
}
