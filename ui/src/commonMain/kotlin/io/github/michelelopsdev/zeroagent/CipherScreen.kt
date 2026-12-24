package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.core.Cipher
import io.github.michelelopsdev.zeroagent.core.Tuning
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.cipher_back
import io.github.michelelopsdev.zeroagent.resources.cipher_help
import io.github.michelelopsdev.zeroagent.resources.cipher_help_keys
import io.github.michelelopsdev.zeroagent.resources.cipher_help_pad
import io.github.michelelopsdev.zeroagent.resources.cipher_hint
import io.github.michelelopsdev.zeroagent.resources.cipher_missing
import io.github.michelelopsdev.zeroagent.resources.cipher_solved
import io.github.michelelopsdev.zeroagent.resources.disk_date
import io.github.michelelopsdev.zeroagent.resources.disk_date_text
import io.github.michelelopsdev.zeroagent.resources.disk_date_text_2
import io.github.michelelopsdev.zeroagent.resources.disk_date_text_3
import io.github.michelelopsdev.zeroagent.resources.disk_date_text_4
import io.github.michelelopsdev.zeroagent.resources.disk_forces
import io.github.michelelopsdev.zeroagent.resources.disk_forces_text
import io.github.michelelopsdev.zeroagent.resources.disk_forces_text_2
import io.github.michelelopsdev.zeroagent.resources.disk_forces_text_3
import io.github.michelelopsdev.zeroagent.resources.disk_forces_text_4
import io.github.michelelopsdev.zeroagent.resources.disk_place
import io.github.michelelopsdev.zeroagent.resources.disk_place_text
import io.github.michelelopsdev.zeroagent.resources.disk_place_text_2
import io.github.michelelopsdev.zeroagent.resources.disk_place_text_3
import io.github.michelelopsdev.zeroagent.resources.disk_place_text_4
import io.github.michelelopsdev.zeroagent.resources.disk_unit
import io.github.michelelopsdev.zeroagent.resources.disk_unit_text
import io.github.michelelopsdev.zeroagent.resources.disk_unit_text_2
import io.github.michelelopsdev.zeroagent.resources.disk_unit_text_3
import io.github.michelelopsdev.zeroagent.resources.disk_unit_text_4
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

private val DISK_TITLES = listOf(Res.string.disk_place, Res.string.disk_date, Res.string.disk_forces, Res.string.disk_unit)

/** Le righe dei piani, livello per livello: vere nel primo, immaginarie nel secondo. */
private val DISK_TEXTS = listOf(
    listOf(Res.string.disk_place_text, Res.string.disk_date_text, Res.string.disk_forces_text, Res.string.disk_unit_text),
    listOf(Res.string.disk_place_text_2, Res.string.disk_date_text_2, Res.string.disk_forces_text_2, Res.string.disk_unit_text_2),
    listOf(Res.string.disk_place_text_3, Res.string.disk_date_text_3, Res.string.disk_forces_text_3, Res.string.disk_unit_text_3),
    listOf(Res.string.disk_place_text_4, Res.string.disk_date_text_4, Res.string.disk_forces_text_4, Res.string.disk_unit_text_4),
)

private const val SOLVED_DISK_MILLIS = 1200L

/** Il disco da ruotare e, accanto, le righe dei piani già scoperte. */
@Composable
fun CipherScreen(hud: HudState, device: InputDevice, onTurn: (Int) -> Unit, onHint: () -> Unit, onClose: () -> Unit, modifier: Modifier) {
    val cipher = hud.cipher
    // Un disco finito resta in vista un momento, acceso, prima di passare al prossimo.
    var shownDisk by remember { mutableIntStateOf(cipher.disk) }
    LaunchedEffect(cipher.disk) {
        if (shownDisk != cipher.disk) delay(SOLVED_DISK_MILLIS)
        shownDisk = cipher.disk
    }
    Row(modifier.padding(start = 24.dp, top = 36.dp, end = 48.dp, bottom = 12.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
        key(shownDisk) {
            val canTurn = hud.canTurnRing && shownDisk == cipher.disk
            CipherDisk(cipher, shownDisk, hud.fragmentsFound, canTurn, onTurn, Modifier.fillMaxHeight().aspectRatio(1f, matchHeightConstraintsFirst = true))
        }
        Column(Modifier.weight(1f), Arrangement.spacedBy(10.dp)) {
            // Sugli schermi bassi scorrono le righe dei piani, così i tasti restano sempre interi.
            Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), Arrangement.spacedBy(6.dp)) {
                for (disk in 0 until Cipher.DISKS) DiskText(hud.level, disk, isSolved = cipher.solvedRings >= (disk + 1) * Cipher.RINGS_PER_DISK)
            }
            val help = when {
                cipher.isSolved -> Res.string.cipher_solved
                !hud.canTurnRing -> Res.string.cipher_missing
                device == InputDevice.TOUCH -> Res.string.cipher_help
                device == InputDevice.KEYBOARD -> Res.string.cipher_help_keys
                else -> Res.string.cipher_help_pad
            }
            GameText(stringResource(help), color = BunkerColors.Light, align = TextAlign.Start, maxLines = 5)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Option(stringResource(Res.string.cipher_back), onClose)
                if (hud.canTurnRing) {
                    val label = stringResource(Res.string.cipher_hint, Tuning.HINT_SECONDS) + device.keyLabel("H", "X")
                    // Con troppo poco tempo il suggerimento non si può usare.
                    Option(label, onHint, modifier = Modifier.alpha(if (hud.canAlignRing) 1f else 0.4f))
                }
            }
        }
    }
}

@Composable
private fun DiskText(level: Int, disk: Int, isSolved: Boolean) {
    val title = DISK_TITLES[disk]
    val text = DISK_TEXTS[level - 1][disk]
    Column {
        GameText(stringResource(title), color = BunkerColors.Label, size = 12.sp, align = TextAlign.Start)
        GameText(
            if (isSolved) stringResource(text) else "• • • • • •",
            color = if (isSolved) BunkerColors.Paper else BunkerColors.PlatformTop, size = 16.sp, align = TextAlign.Start, maxLines = 2,
        )
    }
}
