package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.Image
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Bonus
import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.Cipher
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.Notice
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.Side
import io.github.michelelopsdev.zeroagent.core.Tuning
import io.github.michelelopsdev.zeroagent.core.Upgrade
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.fragments
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Le righe della stanza coperte dagli avvisi quando sono in alto. */
private const val HIGH_ROWS = 6f

/** Da quanto lo schermo è abbastanza largo per un ritratto accanto al testo. */
private const val WIDE_RATIO = 1.3f

/** La parte della partita scritta sullo schermo. Cambia di rado, così Compose lavora poco durante il gioco. */
data class HudState(
    val agentKind: AgentKind,
    val level: Int,
    val roomIndex: Int,
    val openSides: Set<Side>,
    val secondsLeft: Int,
    val fragmentsFound: Int,
    val notice: Notice?,
    val timeChange: Int,
    val isAgentHigh: Boolean,
    val phase: Phase,
    val score: Int,
    /** Cosa si può usare da qui: un mobile, un terminale o la console. */
    val reachable: Cell?,
    val canCallLift: Boolean,
    val energy: Int,
    val upgrades: Set<Upgrade>,
    val bonus: Bonus?,
    val readyBonus: Bonus?,
    /** Il tempo è finito nel percorso finale. */
    val isRunLost: Boolean,
    val cipher: Cipher,
    val canTurnRing: Boolean,
    val canAlignRing: Boolean,
) {
    /** Gli avvisi stanno in alto, ma scendono quando coprirebbero l'agente. */
    val messagePlace get() = if (isAgentHigh) Alignment.BottomCenter else Alignment.TopCenter
}

fun GameState.toHud() = HudState(
    agentKind = agentKind,
    level = level,
    roomIndex = roomIndex,
    openSides = room.openSides,
    secondsLeft = secondsLeft,
    fragmentsFound = fragmentsFound,
    notice = notice,
    timeChange = timeChange,
    isAgentHigh = room.agent.y < HIGH_ROWS,
    phase = phase,
    score = score,
    // Nel percorso finale la console si sblocca, come un terminale.
    reachable = if (finalRun != null && reachableSpot != null) Cell.TERMINAL else reachableSpot?.kind,
    canCallLift = callableLift != null,
    energy = energy,
    upgrades = upgrades,
    bonus = bonus,
    readyBonus = readyBonus,
    isRunLost = isRunLost,
    cipher = cipher,
    canTurnRing = canTurnRing,
    canAlignRing = canAlignRing,
)

@Composable
fun StatusBar(hud: HudState, place: String, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        GameText(place, Modifier.weight(1f), align = TextAlign.Start)
        GameText(
            "${hud.secondsLeft / 60}:${(hud.secondsLeft % 60).toString().padStart(2, '0')}",
            color = if (hud.secondsLeft < 5 * 60) BunkerColors.Alarm else BunkerColors.Light,
            size = 20.sp,
        )
        Row(Modifier.weight(1f), Arrangement.spacedBy(14.dp, Alignment.End), Alignment.CenterVertically) {
            for (upgrade in hud.upgrades) Image(painterResource(upgradeIcon(upgrade)), contentDescription = null, Modifier.size(18.dp))
            hud.bonus?.let { bonus ->
                // Pieno se POWER usa il bonus, o se scatta da solo; spento se si è scelto il potere personale.
                val isReady = bonus.isAutomatic || hud.readyBonus != null
                Image(painterResource(bonusIcon(bonus)), contentDescription = null, Modifier.size(18.dp).alpha(if (isReady) 1f else 0.4f))
            }
            Battery(hud.energy)
            GameText(stringResource(Res.string.fragments, hud.fragmentsFound, Tuning.FRAGMENTS))
        }
    }
}

/** Una tacca per ogni potere usato. Quella in ricarica è appena accesa. */
@Composable
private fun Battery(energy: Int) {
    val color = if (energy == 0) BunkerColors.Alarm else BunkerColors.Light
    Row(Modifier.border(1.dp, color).padding(2.dp), Arrangement.spacedBy(2.dp)) {
        repeat(Tuning.MAX_ENERGY) { index ->
            Box(Modifier.size(width = 5.dp, height = 10.dp).background(color.copy(alpha = if (index < energy) 1f else if (index == energy) 0.3f else 0f)))
        }
    }
}

@Composable
fun NoticeText(notice: Notice, timeChange: Int, rival: AgentKind, modifier: Modifier = Modifier) {
    GameText(
        stringResource(noticeText(notice), timeChange, stringResource(rivalName(rival))),
        modifier.background(BunkerColors.Outline.copy(alpha = 0.85f)).padding(horizontal = 14.dp, vertical = 6.dp),
        color = if (timeChange < 0) BunkerColors.Alarm else BunkerColors.Light,
        maxLines = 2,
    )
}

/**
 * Un messaggio a tutto schermo; un tocco fuori dalle [options] va avanti. Se non ci sta, scorre solo il testo: le scelte si vedono sempre.
 * [side] sta a sinistra, solo se lo schermo è largo.
 */
@Composable
fun MessageScreen(
    title: String,
    text: String,
    action: String,
    titleColor: Color = BunkerColors.Alarm,
    options: @Composable () -> Unit = {},
    side: (@Composable (Modifier) -> Unit)? = null,
    onTap: () -> Unit,
) {
    val scroll = rememberScrollState()
    BoxWithConstraints(Modifier.fillMaxSize().background(BunkerColors.Background.copy(alpha = 0.9f)).clickable(onClick = onTap)) {
        val isWide = maxWidth > maxHeight * WIDE_RATIO
        Row(
            Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
            Arrangement.spacedBy(20.dp), Alignment.CenterVertically,
        ) {
            if (isWide) side?.invoke(Modifier.widthIn(max = this@BoxWithConstraints.maxWidth * 0.3f))
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                GameText(title, color = titleColor, size = 28.sp, maxLines = 2)
                GameText(
                    text, Modifier.widthIn(max = 760.dp).weight(1f, fill = false).verticalScroll(scroll),
                    size = 14.sp, maxLines = Int.MAX_VALUE,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) { options() }
                GameText(action + scroll.moreMark, color = BunkerColors.Light, size = 16.sp, maxLines = 2)
            }
        }
    }
}

/** Le frecce da aggiungere a una scritta: compaiono solo se sotto c'è altro testo. */
val ScrollState.moreMark: String
    get() = if (canScrollForward) "   ▼▼▼" else ""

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

fun gameTextStyle(color: Color, size: TextUnit, align: TextAlign = TextAlign.Center) =
    TextStyle(color = color, fontSize = size, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, textAlign = align)
