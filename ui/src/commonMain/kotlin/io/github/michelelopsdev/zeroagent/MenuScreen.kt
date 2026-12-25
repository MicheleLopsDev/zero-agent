package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.agent_card
import io.github.michelelopsdev.zeroagent.resources.agent_x
import io.github.michelelopsdev.zeroagent.resources.agent_x_goal
import io.github.michelelopsdev.zeroagent.resources.agent_zero
import io.github.michelelopsdev.zeroagent.resources.agent_zero_goal
import io.github.michelelopsdev.zeroagent.resources.app_name
import io.github.michelelopsdev.zeroagent.resources.credits
import io.github.michelelopsdev.zeroagent.resources.help
import io.github.michelelopsdev.zeroagent.resources.keep_game
import io.github.michelelopsdev.zeroagent.resources.key_enter
import io.github.michelelopsdev.zeroagent.resources.level
import io.github.michelelopsdev.zeroagent.resources.levels_done
import io.github.michelelopsdev.zeroagent.resources.locked_hint
import io.github.michelelopsdev.zeroagent.resources.play
import io.github.michelelopsdev.zeroagent.resources.record
import io.github.michelelopsdev.zeroagent.resources.story_dossier
import org.jetbrains.compose.resources.stringResource

/** Con meno spazio di così nel riquadro di un agente il ritratto non ci sta. */
private val PORTRAIT_SPACE = 330.dp

/** La schermata iniziale: prima si sceglie l'agente, poi uno dei suoi livelli. */
@Composable
fun MenuScreen(model: GameViewModel) {
    val color = agentColor(model.agentKind)
    val device = model.device
    Column(
        Modifier.fillMaxSize().background(BunkerColors.Background).windowInsetsPadding(WindowInsets.displayCutout).padding(horizontal = 16.dp, vertical = 10.dp),
        Arrangement.spacedBy(10.dp, Alignment.CenterVertically), Alignment.CenterHorizontally,
    ) {
        GameText(stringResource(Res.string.app_name), color = BunkerColors.Alarm, size = 28.sp)
        Row(Modifier.weight(1f, fill = false).widthIn(max = 1000.dp).heightIn(max = 320.dp), Arrangement.spacedBy(16.dp)) {
            for (kind in AgentKind.entries) AgentPanel(model, kind, Modifier.weight(1f).fillMaxHeight())
        }
        // L'altezza minima evita che i pulsanti si spostino quando cambia la scritta.
        Box(Modifier.heightIn(min = 36.dp), Alignment.Center) { GameText(menuHint(model), size = 13.sp, maxLines = 3) }
        ButtonRow {
            for (level in 1..model.levelCount) {
                Option(
                    stringResource(Res.string.level, level), onClick = { model.chooseLevel(level) }, isSelected = level == model.level,
                    color = if (level > model.levelsOpen) BunkerColors.Locked else color,
                )
            }
        }
        ButtonRow {
            val hasDossier = model.levelsDoneWith(model.agentKind) > 0
            Option(stringResource(Res.string.play) + device.keyLabel(stringResource(Res.string.key_enter), "A"), model::confirm, isSelected = true)
            if (model.canKeepGame) Option(stringResource(Res.string.keep_game) + device.keyLabel("Esc", "B"), model::keepGame)
            if (model.story.cardOf(model.agentKind) != null) {
                Option(stringResource(Res.string.agent_card) + device.keyLabel("I", "X"), onClick = { model.open(MenuPage.CARD) })
            }
            if (model.hasStory) {
                Option(
                    stringResource(Res.string.story_dossier) + device.keyLabel("F", "Y"), onClick = { model.open(MenuPage.DOSSIER) },
                    color = if (hasDossier) BunkerColors.Light else BunkerColors.Locked,
                )
            }
            Option(stringResource(Res.string.help) + device.keyLabel("H", "Start"), onClick = { model.open(MenuPage.HELP) })
            Option(stringResource(Res.string.credits) + device.keyLabel("C", "View"), onClick = { model.open(MenuPage.CREDITS) })
        }
    }
}

@Composable
private fun ButtonRow(content: @Composable () -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) { content() }
}

/** Il riquadro di un agente: se è quello scelto ha la cornice spessa del suo colore. */
@Composable
private fun AgentPanel(model: GameViewModel, kind: AgentKind, modifier: Modifier) {
    val isChosen = kind == model.agentKind
    val color = agentColor(kind)
    val card = model.story.cardOf(kind)
    BoxWithConstraints(
        modifier.alpha(if (isChosen) 1f else 0.55f).background(if (isChosen) color.copy(alpha = 0.18f) else BunkerColors.Wall)
            .border(if (isChosen) 5.dp else 1.dp, if (isChosen) color else BunkerColors.Steel)
            .clickable { model.chooseAgent(kind) }.padding(12.dp),
    ) {
        val hasPortrait = card != null && maxWidth >= PORTRAIT_SPACE
        val portraitWidth = maxWidth * 0.4f
        Row(Modifier.fillMaxSize(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            model.sprites?.let { WaitingAgent(listOf(it.of(kind).idle), isNervous = false, readFrame = { 0L }, Modifier.weight(0.6f).fillMaxHeight()) }
            Column(Modifier.weight(1f), Arrangement.spacedBy(6.dp)) {
                GameText(stringResource(if (kind == AgentKind.ZERO) Res.string.agent_zero else Res.string.agent_x), color = color, size = 20.sp, align = TextAlign.Start, maxLines = 2)
                if (card != null) GameText(card.name, size = 13.sp, align = TextAlign.Start)
                GameText(stringResource(Res.string.levels_done, model.levelsDoneWith(kind), model.levelCount), size = 13.sp, align = TextAlign.Start, maxLines = 2)
                if (isChosen) model.record?.let { GameText(stringResource(Res.string.record, it), color = BunkerColors.Light, size = 13.sp, align = TextAlign.Start) }
            }
            if (hasPortrait) Portrait(card, Modifier.widthIn(max = portraitWidth))
        }
    }
}

/** Che cosa si scopre con quell'agente, finché non si finisce, e l'obiettivo del livello; oppure come aprire ciò che è bloccato. */
@Composable
private fun menuHint(model: GameViewModel): String {
    if (model.isLockHintVisible) return stringResource(Res.string.locked_hint, model.levelsOpen)
    val invite = if (model.agentKind == AgentKind.ZERO) Res.string.agent_zero_goal else Res.string.agent_x_goal
    return listOfNotNull(
        if (model.hasFinishedWith(model.agentKind)) null else stringResource(invite),
        model.story.goalOf(model.agentKind, model.level)?.let { stringResource(Res.string.level, model.level) + ": " + it.goal },
    ).joinToString("\n")
}
