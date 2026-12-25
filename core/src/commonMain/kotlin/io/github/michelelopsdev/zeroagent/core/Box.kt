package io.github.michelelopsdev.zeroagent.core

/** Un rettangolo in caselle. Come nelle piante, le righe crescono verso il basso. */
data class Box(val left: Float, val top: Float, val right: Float, val bottom: Float) {
    fun overlaps(other: Box): Boolean =
        left < other.right && right > other.left && top < other.bottom && bottom > other.top
}
