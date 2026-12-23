package io.github.michelelopsdev.zeroagent

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.controlData by preferencesDataStore("buttons")
private val hasStickKey = booleanPreferencesKey("has_stick")

/** Conserva sul telefono i comandi scelti dal giocatore e le loro posizioni. */
class ControlStore(private val context: Context) {
    suspend fun load(): ControlSettings {
        val saved = context.controlData.data.first()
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
        context.controlData.edit { saved ->
            saved.clear()
            saved[hasStickKey] = settings.hasStick
            for ((button, position) in settings.positions) {
                saved[xKey(button)] = position.x
                saved[yKey(button)] = position.y
            }
        }
    }

    private fun xKey(button: GameButton) = floatPreferencesKey("${button.name}_x")
    private fun yKey(button: GameButton) = floatPreferencesKey("${button.name}_y")
}
