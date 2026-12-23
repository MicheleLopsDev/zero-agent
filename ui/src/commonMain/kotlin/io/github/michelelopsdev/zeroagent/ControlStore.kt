package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.geometry.Offset
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import kotlinx.coroutines.flow.first

private val hasStickKey = booleanPreferencesKey("has_stick")

/** Conserva i comandi scelti dal giocatore e le loro posizioni. */
class ControlStore(private val data: DataStore<Preferences>) {
    suspend fun load(): ControlSettings {
        val saved = data.data.first()
        val positions = buildMap {
            for (button in GameButton.entries) {
                val x = saved[xKey(button)] ?: continue
                val y = saved[yKey(button)] ?: continue
                put(button, Offset(x, y))
            }
        }
        return ControlSettings(saved[hasStickKey] ?: false, positions)
    }

    suspend fun save(settings: ControlSettings) {
        data.edit { saved ->
            saved[hasStickKey] = settings.hasStick
            for (button in GameButton.entries) {
                val position = settings.positions[button]
                if (position == null) {
                    saved -= xKey(button)
                    saved -= yKey(button)
                } else {
                    saved[xKey(button)] = position.x
                    saved[yKey(button)] = position.y
                }
            }
        }
    }

    private fun xKey(button: GameButton) = floatPreferencesKey("${button.name}_x")
    private fun yKey(button: GameButton) = floatPreferencesKey("${button.name}_y")
}
