package io.github.michelelopsdev.zeroagent.core

/** L'angolo di una piattaforma a cui ci si aggrappa: la casella e, in [side], da che parte sta rispetto all'agente. */
data class Ledge(val column: Int, val row: Int, val side: Int)

/** L'agente. [x] è il centro, [y] l'altezza dei piedi: sopra una piattaforma alla riga 9, y vale 9. */
data class Agent(
    val x: Float,
    val y: Float,
    val velocityX: Float = 0f,
    val velocityY: Float = 0f,
    val onGround: Boolean = true,
    val facing: Int = 1,
    val secondsSinceGround: Float = 0f,
    val secondsSinceJumpPress: Float = NEVER,
    val jumpHeld: Boolean = false,
    /** La doppia capriola si può fare una volta sola per salto. */
    val hasJumpedTwice: Boolean = false,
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

    companion object {
        const val HALF_WIDTH = 0.3f
        const val HEIGHT = 1.8f
        const val NEVER = 1000f

        fun boxAt(x: Float, y: Float) = Box(x - HALF_WIDTH, y - HEIGHT, x + HALF_WIDTH, y)
    }
}
