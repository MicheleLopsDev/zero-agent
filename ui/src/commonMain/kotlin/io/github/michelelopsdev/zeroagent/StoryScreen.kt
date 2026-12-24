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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.data.PageKind
import io.github.michelelopsdev.zeroagent.data.StoryLibrary
import io.github.michelelopsdev.zeroagent.data.StoryPage
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.key_enter
import io.github.michelelopsdev.zeroagent.resources.press_to_continue
import io.github.michelelopsdev.zeroagent.resources.story_disclaimer
import io.github.michelelopsdev.zeroagent.resources.story_document
import io.github.michelelopsdev.zeroagent.resources.story_facts
import io.github.michelelopsdev.zeroagent.resources.story_history
import io.github.michelelopsdev.zeroagent.resources.story_skip
import io.github.michelelopsdev.zeroagent.resources.tap_to_continue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.decodeToImageBitmap
import org.jetbrains.compose.resources.stringResource

private val Sheet = Color(0xFFEFE3C8)
private val Ink = Color(0xFF1B2433)

/** Una pagina della storia: l'immagine a sinistra, il testo a destra. Un tocco va avanti. */
@Composable
fun StoryScreen(reader: StoryReader, device: InputDevice, onNext: () -> Unit, onSkip: () -> Unit) {
    val page = reader.page ?: return
    Column(
        Modifier.fillMaxSize().background(BunkerColors.Background).clickable(onClick = onNext)
            .windowInsetsPadding(WindowInsets.displayCutout).padding(horizontal = 16.dp, vertical = 12.dp),
        Arrangement.spacedBy(10.dp),
    ) {
        Row(Modifier.weight(1f), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
            PageImage(page, Modifier.weight(1.25f))
            // Con un'altra pagina il testo riparte dall'alto.
            key(page) { PageText(page, reader.isUncovered, Modifier.weight(1f).fillMaxHeight()) }
        }
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
            Option(stringResource(Res.string.story_skip) + device.keyLabel("Esc", "B"), onSkip)
            GameText(
                when (device) {
                    InputDevice.TOUCH -> stringResource(Res.string.tap_to_continue)
                    InputDevice.KEYBOARD -> stringResource(Res.string.press_to_continue, stringResource(Res.string.key_enter))
                    InputDevice.GAMEPAD -> stringResource(Res.string.press_to_continue, "A")
                },
                Modifier.weight(1f), color = BunkerColors.Light,
            )
            if (reader.canOpenFacts) Option(stringResource(Res.string.story_facts) + device.keyLabel("F", "Y"), reader::openFacts)
        }
    }
}

@Composable
private fun PageImage(page: StoryPage, modifier: Modifier) {
    val image by produceState<ImageBitmap?>(null, page.image) {
        value = withContext(Dispatchers.Default) { StoryLibrary.image(page.image)?.decodeToImageBitmap() }
    }
    Column(modifier, Arrangement.spacedBy(6.dp)) {
        Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).border(2.dp, BunkerColors.Steel)) {
            image?.let { Image(it, contentDescription = page.title, Modifier.fillMaxSize(), contentScale = ContentScale.Crop) }
        }
        page.credit?.let { GameText(it, color = BunkerColors.Label, size = 10.sp, align = TextAlign.Start, maxLines = 4) }
    }
}

@Composable
private fun PageText(page: StoryPage, isUncovered: Boolean, modifier: Modifier) {
    val isDocument = page.kind == PageKind.DOCUMENT
    val color = if (isDocument) Ink else BunkerColors.Paper
    Column(
        modifier.fillMaxWidth().background(if (isDocument) Sheet else Color.Transparent).verticalScroll(rememberScrollState()).padding(12.dp),
        Arrangement.spacedBy(10.dp),
    ) {
        val label = when (page.kind) {
            PageKind.SCENE -> null
            PageKind.DOCUMENT -> Res.string.story_document
            PageKind.HISTORY -> Res.string.story_history
        }
        label?.let { GameText(stringResource(it), color = if (isDocument) BunkerColors.Alarm else BunkerColors.Light, size = 11.sp, align = TextAlign.Start) }
        GameText(page.title, color = if (isDocument) Ink else BunkerColors.Light, size = 18.sp, align = TextAlign.Start, maxLines = 3)
        BasicText(storyText(page.text, isUncovered, color), style = gameTextStyle(color, 14.sp, TextAlign.Start))
        if (isDocument) GameText(stringResource(Res.string.story_disclaimer), color = Ink.copy(alpha = 0.7f), size = 10.sp, align = TextAlign.Start, maxLines = 4)
    }
}

/** Una riga cancellata è una striscia dello stesso colore del testo; scoperta, diventa rossa. */
private fun storyText(text: String, isUncovered: Boolean, color: Color): AnnotatedString = buildAnnotatedString {
    for (piece in text.toStoryTexts()) {
        when {
            !piece.isCovered -> append(piece.text)
            isUncovered -> withStyle(SpanStyle(color = BunkerColors.Alarm)) { append(piece.text) }
            else -> withStyle(SpanStyle(background = color)) { append(piece.text) }
        }
    }
}
