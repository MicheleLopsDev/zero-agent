package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.ComposeViewport
import androidx.datastore.core.DataStore
import androidx.datastore.core.okio.WebLocalStorage
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferencesSerializer
import io.github.michelelopsdev.zeroagent.data.downloadFiles
import kotlinx.browser.document
import kotlinx.browser.window
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import org.w3c.dom.events.Event
import org.w3c.dom.events.KeyboardEvent

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    MainScope().launch {
        downloadFiles()
        // Resta anche chiudendo la pagina, finché non si cancellano i dati del sito.
        val data = PreferenceDataStoreFactory.create(WebLocalStorage(PreferencesSerializer, "zero-agent"))
        ComposeViewport("game") { GamePage(data) }
    }
}

@Composable
private fun GamePage(data: DataStore<Preferences>) {
    val model = remember { GameViewModel(data, startDevice(), ::WebAudioPlayer) }
    // I disegni sono l'ultima cosa che serve.
    LaunchedEffect(model.sprites) {
        if (model.sprites == null) return@LaunchedEffect
        document.getElementById("message")?.remove()
        // Dentro la pagina di itch.io i tasti arrivano solo al riquadro attivo.
        window.focus()
    }
    ReadKeys(model)
    ReadGamepad(model)
    Box(Modifier.fillMaxSize().noticeTouch(model)) {
        ScaledToWindow { GameScreen(model) }
    }
}

private fun startDevice() = if (window.matchMedia("(pointer: coarse)").matches) InputDevice.TOUCH else InputDevice.KEYBOARD

/**
 * Ascolta la pagina intera, come il PC ascolta la finestra. Con i tasti di Compose un clic su un pulsante che poi sparisce,
 * per esempio "Gioca", lasciava il gioco senza tastiera.
 */
@Composable
private fun ReadKeys(model: GameViewModel) = DisposableEffect(model) {
    val listener: (Event) -> Unit = { event ->
        event as KeyboardEvent
        val isDown = event.type == "keydown"
        // Un tasto rilasciato si segue sempre, o resterebbe premuto.
        if (!isDown || !event.isForBrowser()) {
            // Compose usa gli stessi numeri del browser.
            model.onKey(Key(event.keyCode.toLong()), isDown)
            event.preventDefault()
            event.stopPropagation()
        }
    }
    val types = listOf("keydown", "keyup")
    for (type in types) window.addEventListener(type, listener, true)
    onDispose { for (type in types) window.removeEventListener(type, listener, true) }
}

/** Ricaricare, schermo intero e le altre scorciatoie restano del browser. */
private fun KeyboardEvent.isForBrowser() = ctrlKey || altKey || metaKey || key.matches(Regex("F\\d+"))

/** Molti portatili hanno sia la tastiera sia lo schermo a tocco. */
private fun Modifier.noticeTouch(model: GameViewModel) = pointerInput(model) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (event.changes.any { it.type == PointerType.Touch }) model.useTouch()
        }
    }
}
