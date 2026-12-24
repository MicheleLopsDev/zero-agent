package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Bonus
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.button_hide
import io.github.michelelopsdev.zeroagent.resources.button_jump
import io.github.michelelopsdev.zeroagent.resources.button_search
import io.github.michelelopsdev.zeroagent.resources.buttons_help
import io.github.michelelopsdev.zeroagent.resources.buttons_reset
import io.github.michelelopsdev.zeroagent.resources.move_with_stick
import io.github.michelelopsdev.zeroagent.resources.move_with_touch
import org.jetbrains.compose.resources.stringResource

/** I comandi durante il gioco. Sono trasparenti: possono coprire un pezzo di stanza, dove passa l'agente. */
@Composable
fun GameControls(layout: ControlLayout, controls: TouchControls, hud: HudState) {
    for ((button, area) in layout.areas - GameButton.STICK) {
        val isUsable = when (button) {
            GameButton.SEARCH -> hud.reachable != null || hud.canCallLift
            GameButton.POWER -> hud.readyBonus != null || hud.energy > 0
            else -> true
        }
        RoundButton(
            buttonLabel(button, hud.agentKind, hud.readyBonus), area,
            Modifier.alpha(if (isUsable) 0.7f else 0.3f),
            fill = if (button in controls.held) BunkerColors.PlatformTop.copy(alpha = 0.5f) else Color.Transparent,
        )
    }
    // Il dito si legge solo mentre si disegna: spostarlo non ricompone la schermata.
    Canvas(Modifier.fillMaxSize()) {
        val move = controls.move
        val stick = layout.areas[GameButton.STICK]
        when {
            stick != null -> drawStick(stick.center, stick.radius, move?.tilt ?: Offset.Zero)
            move != null -> drawStick(move.origin, FREE_STICK_RADIUS.dp.toPx(), move.tilt)
        }
    }
}

private fun DrawScope.drawStick(center: Offset, radius: Float, tilt: Offset) {
    drawCircle(BunkerColors.Outline, radius, center, alpha = 0.35f)
    drawCircle(BunkerColors.Label, radius, center, alpha = 0.6f, style = Stroke(2.dp.toPx()))
    drawCircle(BunkerColors.Paper, radius * 0.35f, center + tilt * (radius * 0.65f), alpha = 0.6f)
}

private const val FREE_STICK_RADIUS = 48

/** I comandi a lucchetto aperto: si trascinano. */
@Composable
fun MovableControls(areas: Map<GameButton, ButtonArea>, agentKind: AgentKind, onMove: (GameButton, Offset) -> Unit, onMoved: () -> Unit) {
    for ((button, area) in areas) {
        val drag = Modifier.pointerInput(onMove) {
            detectDragGestures(onDragEnd = onMoved, onDragCancel = onMoved) { change, amount ->
                change.consume()
                onMove(button, amount)
            }
        }
        RoundButton(buttonLabel(button, agentKind), area, drag, fill = BunkerColors.Steel)
    }
}

/** Le scelte sui comandi, al centro dello schermo mentre il lucchetto è aperto. */
@Composable
fun ControlOptions(hasStick: Boolean, onChangeStick: () -> Unit, onReset: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.widthIn(max = 320.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
        GameText(stringResource(Res.string.buttons_help), size = 16.sp, maxLines = 6)
        Option(stringResource(if (hasStick) Res.string.move_with_stick else Res.string.move_with_touch), onChangeStick)
        Option(stringResource(Res.string.buttons_reset), onReset)
    }
}

/** Una scelta da toccare; se [isSelected] è piena. */
@Composable
fun Option(text: String, onClick: () -> Unit, isSelected: Boolean = false, modifier: Modifier = Modifier) {
    GameText(
        text,
        modifier.background(if (isSelected) BunkerColors.Light else Color.Transparent).border(1.dp, BunkerColors.Light).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        color = if (isSelected) BunkerColors.Outline else BunkerColors.Light, size = 16.sp, maxLines = 2,
    )
}

@Composable
private fun RoundButton(label: String, area: ButtonArea, modifier: Modifier, fill: Color) {
    val diameter = with(LocalDensity.current) { (area.radius * 2).toDp() }
    Box(
        Modifier
            .offset { IntOffset((area.center.x - area.radius).toInt(), (area.center.y - area.radius).toInt()) }
            .size(diameter)
            .then(modifier)
            .background(fill, CircleShape)
            .border(2.dp, BunkerColors.Label, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        // Il testo si rimpicciolisce da solo: in alcune lingue è più lungo.
        BasicText(
            text = label,
            modifier = Modifier.padding(6.dp),
            style = gameTextStyle(BunkerColors.Paper, 20.sp),
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 8.sp, maxFontSize = 20.sp),
        )
    }
}

@Composable
private fun buttonLabel(button: GameButton, agentKind: AgentKind, readyBonus: Bonus? = null): String = when (button) {
    GameButton.STICK -> "◀ ▶"
    GameButton.JUMP -> stringResource(Res.string.button_jump)
    GameButton.SEARCH -> stringResource(Res.string.button_search)
    GameButton.POWER -> when {
        // RADIO, SCAN, LURE, KEY ed EMP sono uguali in tutte le lingue.
        readyBonus == Bonus.JAMMER -> "RADIO"
        readyBonus == Bonus.SCANNER -> "SCAN"
        readyBonus == Bonus.LURE -> "LURE"
        readyBonus == Bonus.PASS_KEY -> "KEY"
        agentKind == AgentKind.ZERO -> "EMP"
        else -> stringResource(Res.string.button_hide)
    }
}
