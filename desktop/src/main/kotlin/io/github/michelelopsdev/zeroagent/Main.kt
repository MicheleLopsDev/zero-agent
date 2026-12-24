package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.decodeToImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.window.ApplicationScope
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import java.awt.Dimension
import java.io.File
import kotlinx.coroutines.runBlocking

/** Lo decide Gradle, con l'opzione -Pprova. */
private val isTrial = System.getProperty("zeroagent.prova").toBoolean()

fun main() {
    val data = PreferenceDataStoreFactory.create { settingsFile() }
    val windowStore = WindowStore(data)
    // Prima di aprire la finestra: nel suo thread la lettura resterebbe bloccata per sempre.
    val state = runBlocking { windowStore.load() }
    application { GameWindow(data, windowStore, state) }
}

@Composable
private fun ApplicationScope.GameWindow(data: DataStore<Preferences>, windowStore: WindowStore, state: WindowState) {
    val model = remember { GameViewModel(data, InputDevice.KEYBOARD, isTrial, ::DesktopAudioPlayer) }
    Window(
        onCloseRequest = {
            runBlocking {
                model.saveGameNow()
                windowStore.save(state)
            }
            exitApplication()
        },
        state = state,
        title = if (isTrial) "Zero Agent (prova)" else "Zero Agent",
        icon = remember { icon() },
        onPreviewKeyEvent = { event ->
            val isDown = event.type == KeyEventType.KeyDown
            if (event.key != Key.F11) model.onKey(event.key, isDown) else if (!isDown) state.toggleFullScreen()
            true
        },
    ) {
        LaunchedEffect(Unit) { window.minimumSize = Dimension(800, 480) }
        // Su Windows l'icona sparisce dalla barra del titolo tornando dallo schermo intero.
        LaunchedEffect(state.placement) { window.iconImages = window.iconImages }
        ReadGamepad(model)
        ScaledToWindow { GameScreen(model) }
    }
}

/** Testi e icone crescono con la finestra, come se fosse sempre lo schermo di un telefono. */
@Composable
private fun ScaledToWindow(content: @Composable () -> Unit) = BoxWithConstraints(Modifier.fillMaxSize()) {
    val scale = minOf(constraints.maxWidth / 800f, constraints.maxHeight / 450f).coerceAtLeast(0.1f)
    CompositionLocalProvider(LocalDensity provides Density(scale), content = content)
}

private fun icon() = BitmapPainter(checkNotNull(object {}.javaClass.getResource("/icon.png")).readBytes().decodeToImageBitmap())

// La versione di prova ha le sue partite: non deve sbloccare niente in quella definitiva.
private fun settingsFile() = File(System.getProperty("user.home"), "${if (isTrial) ".zero-agent-prova" else ".zero-agent"}/controls.preferences_pb")

private fun WindowState.toggleFullScreen() {
    placement = if (placement == WindowPlacement.Fullscreen) WindowPlacement.Floating else WindowPlacement.Fullscreen
}
