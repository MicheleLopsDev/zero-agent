package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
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
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    // I disegni sono l'ultima cosa che serve.
    LaunchedEffect(model.sprites) {
        if (model.sprites == null) return@LaunchedEffect
        document.getElementById("message")?.remove()
        focusCanvas()
    }
    ReadGamepad(model)
    Box(Modifier.fillMaxSize().readKeys(model).noticeTouch(model).focusRequester(focus).focusable()) {
        ScaledToWindow { GameScreen(model) }
    }
}

private fun startDevice() = if (window.matchMedia("(pointer: coarse)").matches) InputDevice.TOUCH else InputDevice.KEYBOARD

private fun Modifier.readKeys(model: GameViewModel) = onPreviewKeyEvent { event ->
    model.onKey(event.key, event.type == KeyEventType.KeyDown)
    true
}

/** Molti portatili hanno sia la tastiera sia lo schermo a tocco. */
private fun Modifier.noticeTouch(model: GameViewModel) = pointerInput(model) {
    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            if (event.changes.any { it.type == PointerType.Touch }) model.useTouch()
        }
    }
}

/** Senza, la tastiera non funziona fino al primo clic: Compose non prende da solo il fuoco della pagina. */
private fun focusCanvas() {
    js("window.focus(); document.querySelector('compose-component > div')?.shadowRoot?.querySelector('canvas')?.focus()")
}
