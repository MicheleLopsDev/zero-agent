package io.github.michelelopsdev.zeroagent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import io.github.michelelopsdev.zeroagent.core.GameInput

enum class GameButton { LEFT, RIGHT, UP, DOWN, JUMP, SEARCH }

/** Un pulsante tondo, in pixel. */
data class ButtonArea(val center: Offset, val radius: Float)

/** Dove stanno i pulsanti: direzioni a sinistra, azioni a destra. [unit] sono i pixel di un dp. */
fun buttonAreas(width: Float, height: Float, unit: Float): Map<GameButton, ButtonArea> {
    val direction = 30 * unit
    val small = 30 * unit
    val bottom = height - 44 * unit
    return mapOf(
        GameButton.LEFT to ButtonArea(Offset(38 * unit, bottom), direction),
        GameButton.RIGHT to ButtonArea(Offset(108 * unit, bottom), direction),
        GameButton.UP to ButtonArea(Offset(38 * unit, bottom - 150 * unit), small),
        GameButton.DOWN to ButtonArea(Offset(38 * unit, bottom - 80 * unit), small),
        GameButton.JUMP to ButtonArea(Offset(width - 46 * unit, height - 48 * unit), 38 * unit),
        GameButton.SEARCH to ButtonArea(Offset(width - 46 * unit, height - 136 * unit), 34 * unit),
    )
}

/** Trasforma le dita sullo schermo nei comandi del gioco. */
class TouchControls {
    var held: Set<GameButton> by mutableStateOf(emptySet())
        private set
    private var isJumpPending = false

    fun onTouch(fingers: List<Offset>, areas: Map<GameButton, ButtonArea>) {
        val now = fingers.mapNotNull { finger -> buttonAt(finger, areas) }.toSet()
        if (GameButton.JUMP in now && GameButton.JUMP !in held) isJumpPending = true
        if (now != held) held = now
    }

    fun release() {
        held = emptySet()
        isJumpPending = false
    }

    /** Un tocco più breve di un passo di gioco vale comunque come salto. */
    fun read(): GameInput {
        val jump = isJumpPending || GameButton.JUMP in held
        isJumpPending = false
        return GameInput(
            horizontal = axis(GameButton.LEFT, GameButton.RIGHT),
            vertical = axis(GameButton.UP, GameButton.DOWN),
            jump = jump,
            search = GameButton.SEARCH in held,
        )
    }

    private fun axis(negative: GameButton, positive: GameButton): Int =
        (if (positive in held) 1 else 0) - (if (negative in held) 1 else 0)

    /** Il pulsante più vicino, anche se il dito è un po' fuori dal cerchio. */
    private fun buttonAt(finger: Offset, areas: Map<GameButton, ButtonArea>): GameButton? = areas.entries
        .filter { (_, area) -> (finger - area.center).getDistance() <= area.radius * TOUCH_MARGIN }
        .minByOrNull { (_, area) -> (finger - area.center).getDistance() }?.key

    private companion object {
        const val TOUCH_MARGIN = 1.4f
    }
}
