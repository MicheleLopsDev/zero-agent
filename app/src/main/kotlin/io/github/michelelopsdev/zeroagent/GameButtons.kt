package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** I pulsanti durante il gioco: quelli del montacarichi compaiono solo quando servono. */
@Composable
fun GameButtons(areas: Map<GameButton, ButtonArea>, held: Set<GameButton>, usable: Set<GameButton>) {
    for ((button, area) in areas) {
        val isLiftButton = button == GameButton.UP || button == GameButton.DOWN
        if (isLiftButton && button !in usable) continue
        // Trasparenti: possono coprire un pezzo di stanza, dove passa l'agente.
        RoundButton(
            button, area,
            Modifier.alpha(if (button in usable) 0.7f else 0.3f),
            fill = if (button in held) BunkerColors.PlatformTop.copy(alpha = 0.5f) else Color.Transparent,
        )
    }
}

/** I pulsanti a lucchetto aperto: si vedono tutti e si trascinano. */
@Composable
fun MovableButtons(areas: Map<GameButton, ButtonArea>, onMove: (GameButton, Offset) -> Unit, onMoved: () -> Unit) {
    for ((button, area) in areas) {
        val drag = Modifier.pointerInput(onMove) {
            detectDragGestures(onDragEnd = onMoved, onDragCancel = onMoved) { change, amount ->
                change.consume()
                onMove(button, amount)
            }
        }
        RoundButton(button, area, drag, fill = BunkerColors.Steel)
    }
}

@Composable
fun MoveButtonsHelp(onReset: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.widthIn(max = 320.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        GameText(stringResource(R.string.buttons_help), size = 16.sp, maxLines = 6)
        GameText(
            stringResource(R.string.buttons_reset),
            Modifier.clickable(onClick = onReset).padding(16.dp),
            color = BunkerColors.Light, size = 16.sp, maxLines = 2,
        )
    }
}

@Composable
private fun RoundButton(button: GameButton, area: ButtonArea, modifier: Modifier, fill: Color) {
    val diameter = with(LocalDensity.current) { (area.radius * 2).toDp() }
    Box(
        Modifier
            .offset { IntOffset((area.center.x - area.radius).toInt(), (area.center.y - area.radius).toInt()) }
            // Vicino al bordo, un dito che scivola non deve valere come gesto "Indietro".
            .systemGestureExclusion()
            .size(diameter)
            .then(modifier)
            .background(fill, CircleShape)
            .border(2.dp, BunkerColors.Label, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        // Il testo si rimpicciolisce da solo: in alcune lingue è più lungo.
        BasicText(
            text = buttonLabel(button),
            modifier = Modifier.padding(6.dp),
            style = gameTextStyle(BunkerColors.Paper, 20.sp),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 20.sp),
        )
    }
}

@Composable
private fun buttonLabel(button: GameButton): String = when (button) {
    GameButton.LEFT -> "◀"
    GameButton.RIGHT -> "▶"
    GameButton.UP -> "▲"
    GameButton.DOWN -> "▼"
    GameButton.JUMP -> stringResource(R.string.button_jump)
    GameButton.SEARCH -> stringResource(R.string.button_search)
}
