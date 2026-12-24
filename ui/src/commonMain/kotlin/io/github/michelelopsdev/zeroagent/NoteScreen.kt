package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.NoteTip
import io.github.michelelopsdev.zeroagent.data.NoteText
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.hand_x
import io.github.michelelopsdev.zeroagent.resources.hand_zero
import io.github.michelelopsdev.zeroagent.resources.note_lamp
import io.github.michelelopsdev.zeroagent.resources.note_traps
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.stringResource

/** Il biglietto, con la grafia di chi lo ha scritto. Senza la storia, [personal] manca e resta solo il consiglio. */
@Composable
fun NoteScreen(tip: NoteTip, room: String, personal: NoteText?, writer: AgentKind, device: InputDevice, onClose: () -> Unit) {
    val hand = FontFamily(Font(if (writer == AgentKind.ZERO) Res.font.hand_zero else Res.font.hand_x))
    val ink = TextStyle(BunkerColors.Steel, fontSize = 26.sp, lineHeight = 32.sp, fontFamily = hand)
    Box(Modifier.fillMaxSize().background(BunkerColors.Background.copy(alpha = 0.8f)).clickable(onClick = onClose), Alignment.Center) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(20.dp), Alignment.CenterHorizontally) {
            Column(
                Modifier.weight(1f, fill = false).widthIn(max = 480.dp).rotate(-1.5f).background(BunkerColors.Speech)
                    .verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 20.dp),
                Arrangement.spacedBy(12.dp),
            ) {
                personal?.let { BasicText(it.text, style = ink) }
                BasicText(stringResource(if (tip == NoteTip.LAMP) Res.string.note_lamp else Res.string.note_traps, room), style = ink)
                if (!personal?.signature.isNullOrEmpty()) BasicText(personal.signature, Modifier.align(Alignment.End), style = ink)
            }
            GameText(continueText(device), color = BunkerColors.Light)
        }
    }
}
