package io.github.michelelopsdev.zeroagent.core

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
) {
    val box: Box
        get() = boxAt(x, y)

    companion object {
        const val HALF_WIDTH = 0.3f
        const val HEIGHT = 1.8f
        const val NEVER = 1000f

        fun boxAt(x: Float, y: Float) = Box(x - HALF_WIDTH, y - HEIGHT, x + HALF_WIDTH, y)
    }
}
