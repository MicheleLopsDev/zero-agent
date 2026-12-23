package io.github.michelelopsdev.zeroagent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import io.github.michelelopsdev.zeroagent.core.GameInput

enum class GameButton { STICK, JUMP, SEARCH, POWER }

/** I tasti che valgono anche se toccati per meno di un passo di gioco. */
private val QUICK_BUTTONS = setOf(GameButton.JUMP, GameButton.POWER)

/** Trasforma le dita sullo schermo nei comandi del gioco. */
class TouchControls {
    var held: Set<GameButton> by mutableStateOf(emptySet())
        private set
    var move: MoveTouch? by mutableStateOf(null)
        private set
    private var knownFingers: Set<Long> = emptySet()
    private var pending: Set<GameButton> = emptySet()

    /** [fingers] sono le dita appoggiate in questo momento, ognuna con il suo numero. */
    fun onTouch(fingers: Map<Long, Offset>, layout: ControlLayout) {
        val newFingers = fingers - knownFingers
        knownFingers = fingers.keys
        val following = move?.let { current -> fingers[current.finger]?.let(current::follow) }
        move = following ?: newFingers.firstNotNullOfOrNull { (finger, position) -> layout.startMove(finger, position) }

        val now = (fingers - setOfNotNull(move?.finger)).values.mapNotNull(layout::buttonAt).toSet()
        pending += (now - held).intersect(QUICK_BUTTONS)
        if (now != held) held = now
    }

    fun release() {
        held = emptySet()
        move = null
        pending = emptySet()
    }

    fun read(): GameInput {
        val pressed = held + pending
        pending = emptySet()
        return GameInput(
            move?.horizontal ?: 0,
            move?.vertical ?: 0,
            jump = GameButton.JUMP in pressed,
            search = GameButton.SEARCH in pressed,
            power = GameButton.POWER in pressed,
        )
    }
}
