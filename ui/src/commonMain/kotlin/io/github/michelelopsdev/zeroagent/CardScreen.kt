package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.data.AgentCard
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.agent_card
import org.jetbrains.compose.resources.stringResource

/** Larghezza e altezza dei ritratti. */
private const val PORTRAIT_RATIO = 3f / 4f
private val LABEL_WIDTH = 100.dp

/** Il ritratto dell'agente scelto, nella schermata iniziale: un tocco apre la scheda. */
@Composable
fun CardPortrait(card: AgentCard, device: InputDevice, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.clickable(onClick = onOpen), Arrangement.spacedBy(8.dp)) {
        Portrait(card, Modifier.weight(1f, fill = false))
        GameText(card.name, color = BunkerColors.Light, size = 16.sp)
        GameText(stringResource(Res.string.agent_card) + device.keyLabel("I", "X"), size = 12.sp)
    }
}

/** La scheda completa; un tocco la chiude. */
@Composable
fun CardScreen(card: AgentCard, device: InputDevice, onClose: () -> Unit) {
    Row(
        Modifier.fillMaxSize().background(BunkerColors.Background).clickable(onClick = onClose)
            .windowInsetsPadding(WindowInsets.displayCutout).padding(16.dp),
        Arrangement.spacedBy(20.dp),
    ) {
        Portrait(card, Modifier.fillMaxHeight())
        Column(Modifier.weight(1f)) {
            GameText(card.name, Modifier.padding(bottom = 10.dp), color = BunkerColors.Light, size = 24.sp, align = TextAlign.Start)
            val scroll = rememberScrollState()
            Column(Modifier.weight(1f).verticalScroll(scroll), Arrangement.spacedBy(7.dp)) {
                for (row in card.rows) {
                    Row(verticalAlignment = Alignment.Top) {
                        GameText(row.label, Modifier.width(LABEL_WIDTH).padding(top = 2.dp, end = 8.dp), color = BunkerColors.Amber, size = 11.sp, align = TextAlign.Start, maxLines = 2)
                        BasicText(storyText(row.text, isUncovered = false, BunkerColors.Paper), style = gameTextStyle(BunkerColors.Paper, 14.sp, TextAlign.Start))
                    }
                }
            }
            // Le frecce compaiono solo se sotto c'è altro testo.
            GameText(continueText(device) + if (scroll.canScrollForward) "   ▼▼▼" else "", Modifier.padding(top = 8.dp), color = BunkerColors.Light, size = 12.sp)
        }
    }
}

@Composable
private fun Portrait(card: AgentCard, modifier: Modifier) {
    val image = rememberStoryImage(card.image)
    Box(modifier.aspectRatio(PORTRAIT_RATIO, matchHeightConstraintsFirst = true).border(2.dp, BunkerColors.Steel)) {
        image?.let { Image(it, contentDescription = card.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
    }
}
