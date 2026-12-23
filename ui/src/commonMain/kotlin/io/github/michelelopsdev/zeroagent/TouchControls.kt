package io.github.michelelopsdev.zeroagent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import io.github.michelelopsdev.zeroagent.core.GameInput

enum class GameButton { STICK, JUMP, SEARCH }

/** Trasforma le dita sullo schermo nei comandi del gioco. */
class TouchControls {
    var held: Set<GameButton> by mutableStateOf(emptySet())
        private set
    var move: MoveTouch? by mutableStateOf(null)
        private set
    private var knownFingers: Set<Long> = emptySet()
    private var isJumpPending = false

    /** [fingers] sono le dita appoggiate in questo momento, ognuna con il suo numero. */
    fun onTouch(fingers: Map<Long, Offset>, layout: ControlLayout) {
        val newFingers = fingers - knownFingers
        knownFingers = fingers.keys
        val following = move?.let { current -> fingers[current.finger]?.let(current::follow) }
        move = following ?: newFingers.firstNotNullOfOrNull { (finger, position) -> layout.startMove(finger, position) }

        val now = (fingers - setOfNotNull(move?.finger)).values.mapNotNull(layout::buttonAt).toSet()
        if (GameButton.JUMP in now && GameButton.JUMP !in held) isJumpPending = true
        if (now != held) held = now
    }

    fun release() {
        held = emptySet()
        move = null
        isJumpPending = false
    }

    /** Un tocco più breve di un passo di gioco vale comunque come salto. */
    fun read(): GameInput {
        val jump = isJumpPending || GameButton.JUMP in held
        isJumpPending = false
        return GameInput(move?.horizontal ?: 0, move?.vertical ?: 0, jump, search = GameButton.SEARCH in held)
    }
}
