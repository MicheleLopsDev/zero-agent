package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.audio_music
import io.github.michelelopsdev.zeroagent.resources.audio_sounds
import io.github.michelelopsdev.zeroagent.resources.ic_music
import io.github.michelelopsdev.zeroagent.resources.ic_sound
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Musica ed effetti, da accendere e spegnere. Sul PC sotto c'è il tasto che fa lo stesso. */
@Composable
fun AudioSwitches(audio: GameAudio, hasKeyboard: Boolean, modifier: Modifier = Modifier) {
    Row(modifier) {
        AudioSwitch(Res.drawable.ic_music, Res.string.audio_music, audio.hasMusic, "M".takeIf { hasKeyboard }, audio::switchMusic)
        AudioSwitch(Res.drawable.ic_sound, Res.string.audio_sounds, audio.hasSounds, "N".takeIf { hasKeyboard }, audio::switchSounds)
    }
}

@Composable
private fun AudioSwitch(icon: DrawableResource, name: StringResource, isOn: Boolean, key: String?, onClick: () -> Unit) {
    // Il tasto sta nell'angolo dell'icona: sotto coprirebbe i riquadri della schermata iniziale.
    Box(Modifier.clickable(onClick = onClick).alpha(if (isOn) 1f else 0.5f), Alignment.BottomEnd) {
        Image(painterResource(icon), stringResource(name), Modifier.size(48.dp).padding(12.dp).crossedOut(!isOn))
        if (key != null) GameText(key, color = BunkerColors.Label, size = 12.sp, modifier = Modifier.padding(end = 4.dp, bottom = 6.dp))
    }
}

private fun Modifier.crossedOut(isCrossed: Boolean) = drawWithContent {
    drawContent()
    if (isCrossed) drawLine(BunkerColors.Alarm, Offset.Zero, Offset(size.width, size.height), strokeWidth = 3.dp.toPx())
}
