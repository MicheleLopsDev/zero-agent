package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.input.key.Key
import io.github.michelelopsdev.zeroagent.core.GameInput

/** Trasforma i tasti premuti nei comandi del gioco. */
class KeyControls {
    private var held: Set<Key> = emptySet()
    private var isJumpPending = false

    /** Vero se il tasto è stato premuto adesso: tenendolo giù il sistema lo ripete. */
    fun onKey(key: Key, isDown: Boolean): Boolean {
        val isNewPress = isDown && key !in held
        held = if (isDown) held + key else held - key
        if (isNewPress && key == JUMP) isJumpPending = true
        return isNewPress
    }

    /** Da chiamare quando la finestra non riceve più i tasti: non si saprebbe quali vengono lasciati. */
    fun release() {
        held = emptySet()
        isJumpPending = false
    }

    /** Un tasto premuto per meno di un passo di gioco vale comunque come salto. */
    fun read(): GameInput {
        val jump = isJumpPending || JUMP in held
        isJumpPending = false
        return GameInput(axis(LEFT, RIGHT), axis(UP, DOWN), jump, search = isHeld(SEARCH))
    }

    private fun axis(negative: Set<Key>, positive: Set<Key>): Int = (if (isHeld(positive)) 1 else 0) - (if (isHeld(negative)) 1 else 0)
    private fun isHeld(keys: Set<Key>) = held.any { it in keys }

    companion object {
        val LEFT = setOf(Key.DirectionLeft, Key.A)
        val RIGHT = setOf(Key.DirectionRight, Key.D)
        val UP = setOf(Key.DirectionUp, Key.W)
        val DOWN = setOf(Key.DirectionDown, Key.S)
        private val JUMP = Key.Spacebar
        private val SEARCH = setOf(Key.E, Key.Enter, Key.NumPadEnter)
    }
}
