package io.github.michelelopsdev.zeroagent

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalWindowInfo
import com.studiohartman.jamepad.ControllerManager
import com.studiohartman.jamepad.ControllerState

/** Legge il primo gamepad collegato, solo quando la finestra è quella in uso. */
@Composable
fun ReadGamepad(model: GameViewModel) {
    val controllers = remember { startControllers() } ?: return
    val gamepad = remember { Gamepad(model) }
    val isFocused = LocalWindowInfo.current.isWindowFocused
    LaunchedEffect(isFocused) {
        gamepad.update(emptySet())
        while (isFocused) withFrameNanos { gamepad.update(controllers.getState(0).pressed()) }
    }
}

/**
 * Senza il gamepad si gioca lo stesso: se la libreria non parte su questo PC, si resta con la tastiera.
 * Avvisa che manca `gamecontrollerdb.txt`: è un elenco facoltativo di modelli rari, SDL ha già i più comuni.
 */
private fun startControllers(): ControllerManager? =
    runCatching { ControllerManager().apply { initSDLGamepad() } }.onFailure { it.printStackTrace() }.getOrNull()

private fun ControllerState.pressed(): Set<PadButton> = stickDirections(leftStickX, leftStickY) + setOfNotNull(
    PadButton.A.takeIf { a },
    PadButton.B.takeIf { b },
    PadButton.X.takeIf { x },
    PadButton.Y.takeIf { y },
    PadButton.START.takeIf { start },
    PadButton.VIEW.takeIf { back },
    PadButton.UP.takeIf { dpadUp },
    PadButton.DOWN.takeIf { dpadDown },
    PadButton.LEFT.takeIf { dpadLeft },
    PadButton.RIGHT.takeIf { dpadRight },
)
