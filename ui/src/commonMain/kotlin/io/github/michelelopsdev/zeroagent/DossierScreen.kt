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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.data.StoryPage
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.agent_x
import io.github.michelelopsdev.zeroagent.resources.agent_zero
import io.github.michelelopsdev.zeroagent.resources.cipher_back
import io.github.michelelopsdev.zeroagent.resources.dossier_locked
import io.github.michelelopsdev.zeroagent.resources.level
import io.github.michelelopsdev.zeroagent.resources.story_dossier
import org.jetbrains.compose.resources.stringResource

/** Il dossier dell'agente scelto, diviso per livelli: ogni parte si apre finendo il suo. */
@Composable
fun DossierScreen(model: GameViewModel) {
    val agent = stringResource(if (model.agentKind == AgentKind.ZERO) Res.string.agent_zero else Res.string.agent_x)
    Column(
        Modifier.fillMaxSize().background(BunkerColors.Background).windowInsetsPadding(WindowInsets.displayCutout).padding(16.dp),
        Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally,
    ) {
        GameText(stringResource(Res.string.story_dossier) + " · " + agent, color = agentColor(model.agentKind), size = 24.sp)
        Row(Modifier.weight(1f).widthIn(max = 1000.dp), Arrangement.spacedBy(12.dp)) {
            for (level in 1..model.levelCount) DossierPart(model, level, Modifier.weight(1f).fillMaxHeight())
        }
        Option(stringResource(Res.string.cipher_back) + model.device.keyLabel("Esc", "B"), model::closePage)
    }
}

@Composable
private fun DossierPart(model: GameViewModel, level: Int, modifier: Modifier) {
    val isOpen = level <= model.levelsDoneWith(model.agentKind)
    val isSelected = level == model.selectedDossier && model.device != InputDevice.TOUCH
    val color = if (isOpen) agentColor(model.agentKind) else BunkerColors.Locked
    Column(
        modifier.background(BunkerColors.Wall).border(if (isSelected) 5.dp else 2.dp, color).clickable { model.readDossier(level) }.padding(12.dp),
        Arrangement.spacedBy(10.dp, Alignment.CenterVertically), Alignment.CenterHorizontally,
    ) {
        GameText(stringResource(Res.string.level, level), color = color, size = 18.sp)
        val page = model.firstPageOf(level)
        if (isOpen && page != null) OpenPart(page) else GameText(stringResource(Res.string.dossier_locked, level), color = BunkerColors.Locked, maxLines = 4)
    }
}

@Composable
private fun OpenPart(page: StoryPage) {
    val image = rememberStoryImage(page.image)
    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f)) {
        image?.let { Image(it, contentDescription = null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
    }
    GameText(page.title, size = 13.sp, maxLines = 5)
}
