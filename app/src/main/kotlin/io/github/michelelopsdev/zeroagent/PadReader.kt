package io.github.michelelopsdev.zeroagent

import android.view.InputDevice.SOURCE_DPAD
import android.view.InputDevice.SOURCE_GAMEPAD
import android.view.InputDevice.SOURCE_JOYSTICK
import android.view.KeyEvent
import android.view.MotionEvent

private val BUTTONS = mapOf(
    KeyEvent.KEYCODE_BUTTON_A to PadButton.A,
    KeyEvent.KEYCODE_BUTTON_B to PadButton.B,
    KeyEvent.KEYCODE_BUTTON_X to PadButton.X,
    KeyEvent.KEYCODE_BUTTON_Y to PadButton.Y,
    KeyEvent.KEYCODE_BUTTON_START to PadButton.START,
    KeyEvent.KEYCODE_BUTTON_SELECT to PadButton.VIEW,
    KeyEvent.KEYCODE_DPAD_UP to PadButton.UP,
    KeyEvent.KEYCODE_DPAD_DOWN to PadButton.DOWN,
    KeyEvent.KEYCODE_DPAD_LEFT to PadButton.LEFT,
    KeyEvent.KEYCODE_DPAD_RIGHT to PadButton.RIGHT,
)

/** Legge un gamepad collegato ad Android. Le funzioni restituiscono vero se l'evento era per il gioco. */
class PadReader(private val gamepad: Gamepad) {
    private var buttons: Set<PadButton> = emptySet()
    private var directions: Set<PadButton> = emptySet()

    fun onKey(event: KeyEvent): Boolean {
        val button = BUTTONS[event.keyCode] ?: return false
        if (!event.isFromSource(SOURCE_GAMEPAD) && !event.isFromSource(SOURCE_DPAD)) return false
        buttons = if (event.action == KeyEvent.ACTION_DOWN) buttons + button else buttons - button
        gamepad.update(buttons + directions)
        return true
    }

    /** La levetta sinistra e la croce, che su molti gamepad arriva come una seconda levetta. */
    fun onMotion(event: MotionEvent): Boolean {
        if (!event.isFromSource(SOURCE_JOYSTICK) || event.action != MotionEvent.ACTION_MOVE) return false
        directions = stickDirections(event.getAxisValue(MotionEvent.AXIS_X), event.getAxisValue(MotionEvent.AXIS_Y)) +
            stickDirections(event.getAxisValue(MotionEvent.AXIS_HAT_X), event.getAxisValue(MotionEvent.AXIS_HAT_Y))
        gamepad.update(buttons + directions)
        return true
    }
}
