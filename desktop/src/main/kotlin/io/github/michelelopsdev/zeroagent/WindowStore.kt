package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowState
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first

private val widthKey = floatPreferencesKey("window_width")
private val heightKey = floatPreferencesKey("window_height")
private val placementKey = stringPreferencesKey("window_placement")

/** Ricorda la misura della finestra e se era ingrandita o a schermo intero. Non la posizione: lo schermo potrebbe essere cambiato. */
class WindowStore(private val data: DataStore<Preferences>) {
    suspend fun load(): WindowState {
        val saved = data.data.first()
        return WindowState(
            placement = WindowPlacement.entries.find { it.name == saved[placementKey] } ?: WindowPlacement.Floating,
            size = DpSize((saved[widthKey] ?: 1280f).dp, (saved[heightKey] ?: 760f).dp),
        )
    }

    suspend fun save(window: WindowState) {
        data.edit { saved ->
            saved[placementKey] = window.placement.name
            // Da ingrandita la misura è quella dello schermo: serve quella di prima.
            if (window.placement == WindowPlacement.Floating) {
                saved[widthKey] = window.size.width.value
                saved[heightKey] = window.size.height.value
            }
        }
    }
}
