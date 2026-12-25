package io.github.michelelopsdev.zeroagent

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalWindowInfo

// Solo ciò che serve del gamepad del browser: https://www.w3.org/TR/gamepad/#remapping
private external interface WebGamepad : JsAny {
    val axes: JsArray<JsNumber>
    val buttons: JsArray<WebGamepadButton>
}

private external interface WebGamepadButton : JsAny {
    val pressed: Boolean
}

/** Il numero di ogni tasto nella disposizione standard. */
private val buttonNumbers = mapOf(
    PadButton.A to 0,
    PadButton.B to 1,
    PadButton.X to 2,
    PadButton.Y to 3,
    PadButton.VIEW to 8,
    PadButton.START to 9,
    PadButton.UP to 12,
    PadButton.DOWN to 13,
    PadButton.LEFT to 14,
    PadButton.RIGHT to 15,
)

/** Legge il primo gamepad collegato, solo quando la pagina è quella in uso. */
@Composable
fun ReadGamepad(model: GameViewModel) {
    val gamepad = remember { Gamepad(model) }
    val isFocused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(isFocused) {
        gamepad.update(emptySet())
        while (isFocused) withFrameNanos { gamepad.update(findGamepad()?.pressed().orEmpty()) }
    }
}

private fun findGamepad(): WebGamepad? = js("navigator.getGamepads().find(pad => pad && pad.mapping === 'standard') ?? null")

private fun WebGamepad.pressed(): Set<PadButton> =
    stickDirections(axis(0), axis(1)) + buttonNumbers.filterValues { buttons[it]?.pressed == true }.keys

private fun WebGamepad.axis(number: Int): Float = axes[number]?.toDouble()?.toFloat() ?: 0f
