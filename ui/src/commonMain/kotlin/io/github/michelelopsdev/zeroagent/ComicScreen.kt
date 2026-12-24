package io.github.michelelopsdev.zeroagent

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.data.PageEffect
import io.github.michelelopsdev.zeroagent.data.StoryPage
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.story_skip
import kotlin.math.sin
import org.jetbrains.compose.resources.stringResource

/** Quanti fumetti si vedono insieme: gli altri coprirebbero il disegno. */
private const val VISIBLE_LINES = 2
/** Larghezza e altezza dei disegni: i fumetti restano sopra al disegno, vicino a chi parla. */
private const val IMAGE_RATIO = 16f / 9f
/** Più o meno dov'è chi parla, dal suo lato del disegno. */
private const val SPEAKER_PLACE = 0.27f
private const val EFFECT_MILLIS = 700
private const val ZOOM_MILLIS = 6_000

/** Una vignetta a tutto schermo. I fumetti compaiono uno a ogni tocco, in basso: Zero parla da sinistra, X da destra. */
@Composable
fun ComicScreen(page: StoryPage, linesShown: Int, device: InputDevice, onNext: () -> Unit, onSkip: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().background(BunkerColors.Background).clickable(onClick = onNext)) {
        ComicImage(page)
        val linesWidth = with(LocalDensity.current) { minOf(maxWidth, maxHeight * IMAGE_RATIO).toPx() }
        Column(
            Modifier.align(Alignment.BottomCenter).widthIn(max = maxHeight * IMAGE_RATIO).fillMaxWidth().padding(14.dp),
            Arrangement.spacedBy(6.dp),
        ) {
            for (line in page.lines.take(linesShown).takeLast(VISIBLE_LINES)) {
                val isZero = line.agent == AgentKind.ZERO
                Bubble(
                    line, isTipAtTop = true,
                    Modifier.align(if (isZero) Alignment.Start else Alignment.End).widthIn(max = this@BoxWithConstraints.maxWidth * 0.55f), size = 17.sp,
                ) { width -> if (isZero) linesWidth * SPEAKER_PLACE else width - linesWidth * SPEAKER_PLACE }
            }
        }
        Box(Modifier.windowInsetsPadding(WindowInsets.displayCutout).padding(12.dp)) {
            Option(stringResource(Res.string.story_skip) + device.keyLabel("Esc", "B"), onSkip, modifier = Modifier.background(BunkerColors.Background))
        }
        GameText(
            continueText(device),
            Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.displayCutout).padding(12.dp)
                .background(BunkerColors.Background).padding(horizontal = 8.dp, vertical = 4.dp),
            color = BunkerColors.Light, size = 12.sp,
        )
    }
}

@Composable
private fun ComicImage(page: StoryPage) {
    val image = rememberStoryImage(page.image) ?: return
    // Va da 0 a 1 quando la vignetta compare.
    val progress = remember(page) { Animatable(0f) }
    val isSlow = page.effect == null || page.effect == PageEffect.ZOOM
    LaunchedEffect(page) { progress.animateTo(1f, tween(if (isSlow) ZOOM_MILLIS else EFFECT_MILLIS, easing = LinearEasing)) }
    Box(Modifier.fillMaxSize().clipToBounds()) {
        Image(
            image, contentDescription = null,
            Modifier.fillMaxSize().graphicsLayer {
                val zoom = 1f + when (page.effect) {
                    null -> 0.02f
                    PageEffect.ZOOM -> 0.07f
                    PageEffect.SHAKE, PageEffect.FLASH -> 0f
                } * progress.value
                scaleX = zoom
                scaleY = zoom
                if (page.effect == PageEffect.SHAKE) translationX = sin(progress.value * 50f) * (1f - progress.value) * 14.dp.toPx()
            },
        )
        if (page.effect == PageEffect.FLASH) Box(Modifier.fillMaxSize().drawBehind { drawRect(BunkerColors.Alarm, alpha = (1f - progress.value) * 0.7f) })
    }
}
