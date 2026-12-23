package io.github.michelelopsdev.zeroagent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import io.github.michelelopsdev.zeroagent.core.GameInput

enum class GameButton { LEFT, RIGHT, UP, DOWN, JUMP, SEARCH }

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
