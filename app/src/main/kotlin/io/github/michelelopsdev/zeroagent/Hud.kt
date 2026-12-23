package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.Notice
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.Side
import io.github.michelelopsdev.zeroagent.core.Tuning

/** La parte della partita scritta sullo schermo. Cambia di rado, così Compose lavora poco durante il gioco. */
data class HudState(
    val roomIndex: Int,
    val openSides: Set<Side>,
    val secondsLeft: Int,
    val fragmentsFound: Int,
    val notice: Notice?,
    val phase: Phase,
    val score: Int,
    val usableButtons: Set<GameButton>,
)

fun GameState.toHud() = HudState(
    roomIndex = roomIndex,
    openSides = room.openSides,
    secondsLeft = secondsLeft,
    fragmentsFound = fragmentsFound,
    notice = notice,
    phase = phase,
    score = score,
    usableButtons = buildSet {
        addAll(listOf(GameButton.LEFT, GameButton.RIGHT, GameButton.JUMP))
        if (reachableSpot != null) add(GameButton.SEARCH)
        if (room.currentLift?.nextStop(-1) != null) add(GameButton.UP)
        if (room.currentLift?.nextStop(1) != null) add(GameButton.DOWN)
    },
)

@Composable
fun StatusBar(hud: HudState, roomId: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        GameText(stringResource(roomName(roomId)), Modifier.weight(1f), align = TextAlign.Start)
        GameText(
            stringResource(R.string.time_left, hud.secondsLeft / 60, hud.secondsLeft % 60),
            color = if (hud.secondsLeft < 5 * 60) BunkerColors.Alarm else BunkerColors.Light,
            size = 20.sp,
        )
        GameText(stringResource(R.string.fragments, hud.fragmentsFound, Tuning.FRAGMENTS), Modifier.weight(1f), align = TextAlign.End)
    }
}

@Composable
fun NoticeText(notice: Notice, modifier: Modifier = Modifier) {
    GameText(
        stringResource(noticeText(notice)),
        modifier.background(BunkerColors.Outline.copy(alpha = 0.85f)).padding(horizontal = 14.dp, vertical = 6.dp),
        color = if (notice == Notice.CAUGHT) BunkerColors.Alarm else BunkerColors.Light,
        maxLines = 2,
    )
}

@Composable
fun GameButtons(areas: Map<GameButton, ButtonArea>, held: Set<GameButton>, usable: Set<GameButton>) {
    for ((button, area) in areas) {
        val isLiftButton = button == GameButton.UP || button == GameButton.DOWN
        if (isLiftButton && button !in usable) continue
        val diameter = with(LocalDensity.current) { (area.radius * 2).toDp() }
        // Trasparenti: agli angoli bassi coprono un pezzo di stanza, dove può passare l'agente.
        Box(
            Modifier
                .offset { IntOffset((area.center.x - area.radius).toInt(), (area.center.y - area.radius).toInt()) }
                .size(diameter)
                .alpha(if (button in usable) 0.7f else 0.3f)
                .background(if (button in held) BunkerColors.PlatformTop.copy(alpha = 0.5f) else Color.Transparent, CircleShape)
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

/** Un messaggio a tutto schermo; un tocco qualsiasi va avanti. */
@Composable
fun MessageScreen(title: String, text: String, action: String, onTap: () -> Unit) {
    Column(
        Modifier.fillMaxSize().background(BunkerColors.Background.copy(alpha = 0.9f)).clickable(onClick = onTap)
            .verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        GameText(title, color = BunkerColors.Alarm, size = 28.sp, maxLines = 2)
        GameText(text, Modifier.widthIn(max = 560.dp), size = 16.sp, maxLines = Int.MAX_VALUE)
        GameText(action, color = BunkerColors.Light, size = 16.sp, maxLines = 2)
    }
}

@Composable
fun GameText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = BunkerColors.Paper,
    size: TextUnit = 14.sp,
    align: TextAlign = TextAlign.Center,
    maxLines: Int = 1,
) {
    BasicText(text, modifier, gameTextStyle(color, size, align), maxLines = maxLines, overflow = TextOverflow.Ellipsis)
}

private fun gameTextStyle(color: Color, size: TextUnit, align: TextAlign = TextAlign.Center) =
    TextStyle(color = color, fontSize = size, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, textAlign = align)
