package io.github.michelelopsdev.zeroagent

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.data.CreditSection
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.app_name
import io.github.michelelopsdev.zeroagent.resources.credits_game
import io.github.michelelopsdev.zeroagent.resources.credits_game_text
import io.github.michelelopsdev.zeroagent.resources.credits_libraries
import io.github.michelelopsdev.zeroagent.resources.credits_libraries_text
import io.github.michelelopsdev.zeroagent.resources.credits_sounds
import io.github.michelelopsdev.zeroagent.resources.credits_sounds_text
import io.github.michelelopsdev.zeroagent.resources.credits_truth
import io.github.michelelopsdev.zeroagent.resources.credits_truth_text
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private const val DP_PER_SECOND = 28
private const val WAIT_MILLIS = 2_500L

/** I crediti scorrono da soli; trascinandoli si fermano. Un tocco li chiude. [story] manca se manca la storia. */
@Composable
fun CreditsScreen(story: List<CreditSection>, device: InputDevice, onClose: () -> Unit) {
    val sections = listOf(
        CreditSection(stringResource(Res.string.credits_game), stringResource(Res.string.credits_game_text)),
        CreditSection(stringResource(Res.string.credits_truth), stringResource(Res.string.credits_truth_text)),
    ) + story + listOf(
        CreditSection(stringResource(Res.string.credits_sounds), stringResource(Res.string.credits_sounds_text)),
        CreditSection(stringResource(Res.string.credits_libraries), stringResource(Res.string.credits_libraries_text)),
    )
    val scroll = rememberScrollState()
    val pixelsPerSecond = with(LocalDensity.current) { DP_PER_SECOND.dp.toPx() }
    LaunchedEffect(scroll.maxValue) {
        // Prima di misurare il testo la lunghezza non si conosce.
        if (scroll.maxValue == Int.MAX_VALUE) return@LaunchedEffect
        delay(WAIT_MILLIS)
        val millis = (scroll.maxValue - scroll.value) / pixelsPerSecond * 1000
        scroll.animateScrollTo(scroll.maxValue, tween(millis.toInt(), easing = LinearEasing))
    }
    Column(
        Modifier.fillMaxSize().background(BunkerColors.Background).clickable(onClick = onClose)
            .windowInsetsPadding(WindowInsets.displayCutout).padding(horizontal = 16.dp, vertical = 12.dp),
        Arrangement.spacedBy(10.dp), Alignment.CenterHorizontally,
    ) {
        Column(Modifier.weight(1f).widthIn(max = 720.dp).verticalScroll(scroll), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
            GameText(stringResource(Res.string.app_name), color = BunkerColors.Alarm, size = 28.sp)
            for (section in sections) {
                GameText(section.title, Modifier.padding(top = 20.dp), color = BunkerColors.Amber, size = 16.sp, maxLines = 2)
                GameText(section.text, size = 13.sp, maxLines = Int.MAX_VALUE)
            }
        }
        GameText(continueText(device), color = BunkerColors.Light)
    }
}
