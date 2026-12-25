package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.input.key.Key
import io.github.michelelopsdev.zeroagent.core.Phase

/** Con che cosa si sta giocando: cambiano i comandi sullo schermo e i nomi dei tasti nelle scritte. */
enum class InputDevice {
    TOUCH, KEYBOARD, GAMEPAD;

    /** Il tasto da scrivere accanto a una scelta. Con il tocco non serve. */
    fun keyLabel(keyboard: String, gamepad: String): String = when (this) {
        TOUCH -> ""
        KEYBOARD -> " · $keyboard"
        GAMEPAD -> " · $gamepad"
    }
}

/** I tasti di un gamepad, con i nomi di quelli Xbox. */
enum class PadButton { A, B, X, Y, START, VIEW, UP, DOWN, LEFT, RIGHT }

private const val STICK_THRESHOLD = 0.5f

/** Le direzioni di una levetta. I valori vanno da -1 a 1, negativi a sinistra e in alto. */
fun stickDirections(x: Float, y: Float): Set<PadButton> = setOfNotNull(
    PadButton.LEFT.takeIf { x < -STICK_THRESHOLD },
    PadButton.RIGHT.takeIf { x > STICK_THRESHOLD },
    PadButton.UP.takeIf { y < -STICK_THRESHOLD },
    PadButton.DOWN.takeIf { y > STICK_THRESHOLD },
)

/** Trasforma i tasti di un gamepad in quelli della tastiera che fanno la stessa cosa in quel momento. */
class Gamepad(private val model: GameViewModel) {
    /** I tasti premuti, ognuno con quello della tastiera scelto quando è stato premuto. */
    private var held: Map<PadButton, Key> = emptyMap()

    /** Da chiamare ogni volta che cambiano i tasti premuti; ripetere gli stessi non fa niente. */
    fun update(pressed: Set<PadButton>) {
        val released = held.filterKeys { it !in pressed }
        held -= released.keys
        released.values.forEach { model.onKey(it, isDown = false, InputDevice.GAMEPAD) }
        for (button in pressed - held.keys) {
            val key = keyFor(button) ?: continue
            held += button to key
            model.onKey(key, isDown = true, InputDevice.GAMEPAD)
        }
    }

    private val isInMenu: Boolean
        get() = model.isIntroVisible && model.page == null

    private fun keyFor(button: PadButton): Key? = when (button) {
        PadButton.UP -> Key.DirectionUp
        PadButton.DOWN -> Key.DirectionDown
        PadButton.LEFT -> Key.DirectionLeft
        PadButton.RIGHT -> Key.DirectionRight
        PadButton.START -> if (isInMenu) Key.H else Key.Escape
        PadButton.VIEW -> Key.C.takeIf { isInMenu }
        PadButton.A -> if (model.isInRoom) Key.Spacebar else Key.Enter
        // Nella stanza non fa niente: una pausa per sbaglio darebbe fastidio.
        PadButton.B -> Key.Escape.takeIf { !model.isInRoom }
        PadButton.X -> when {
            model.isIntroVisible || model.isPaused -> Key.I
            model.isCipherOpen -> Key.H
            else -> Key.E
        }
        PadButton.Y -> when {
            model.reader != null -> Key.F
            model.isIntroVisible -> Key.F
            model.isInRoom -> Key.Q
            model.isPaused -> Key.R
            model.loop.current.phase == Phase.TIME_OVER -> Key.T
            else -> Key.C
        }
    }
}
