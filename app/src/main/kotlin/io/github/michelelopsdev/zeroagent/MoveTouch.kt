package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.geometry.Offset
import kotlin.math.abs
import kotlin.math.sign

/**
 * Il dito che muove l'agente, rispetto al punto [origin]. A [reach] pixel di distanza la spinta è massima.
 * Con il joystick l'origine è fissa; con il tocco libero segue il dito, così basta poco per cambiare verso.
 *
 * L'inclinazione divisa per il raggio viene dallo stick virtuale di Pagan Rebirth, dello stesso autore
 * (`TouchStick` in `TouchInput.kt`, GPL-3.0-or-later).
 */
data class MoveTouch(
    val finger: Long,
    val origin: Offset,
    val reach: Float,
    val isOriginFixed: Boolean,
    /** Da -1 a 1 su ogni asse. */
    val tilt: Offset = Offset.Zero,
) {
    val horizontal: Int
        get() = if (!isSteep && abs(tilt.x) > HORIZONTAL_DEAD_ZONE) sign(tilt.x).toInt() else 0

    /** Serve solo sul montacarichi: vuole un gesto deciso, per non partire per sbaglio. */
    val vertical: Int
        get() = if (isSteep && abs(tilt.y) > VERTICAL_DEAD_ZONE) sign(tilt.y).toInt() else 0

    private val isSteep: Boolean
        get() = abs(tilt.y) > abs(tilt.x) * 1.5f

    fun follow(position: Offset): MoveTouch {
        val offset = position - origin
        val distance = offset.getDistance()
        if (distance <= reach) return copy(tilt = offset / reach)
        val direction = offset / distance
        return copy(origin = if (isOriginFixed) origin else position - direction * reach, tilt = direction)
    }

    private companion object {
        const val HORIZONTAL_DEAD_ZONE = 0.25f
        const val VERTICAL_DEAD_ZONE = 0.6f
    }
}
