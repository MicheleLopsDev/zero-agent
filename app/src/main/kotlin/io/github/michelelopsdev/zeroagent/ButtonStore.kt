package io.github.michelelopsdev.zeroagent

import android.content.Context
import androidx.compose.ui.geometry.Offset
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.buttonData by preferencesDataStore("buttons")

/** Conserva sul telefono le posizioni dei pulsanti scelte dal giocatore. */
class ButtonStore(private val context: Context) {
    suspend fun load(): Map<GameButton, Offset> {
        val saved = context.buttonData.data.first()
        return buildMap {
            for (button in GameButton.entries) {
                val x = saved[xKey(button)] ?: continue
                val y = saved[yKey(button)] ?: continue
                put(button, Offset(x, y))
            }
        }
    }

    suspend fun save(positions: Map<GameButton, Offset>) {
        context.buttonData.edit { saved ->
            saved.clear()
            for ((button, position) in positions) {
                saved[xKey(button)] = position.x
                saved[yKey(button)] = position.y
            }
        }
    }

    private fun xKey(button: GameButton) = floatPreferencesKey("${button.name}_x")
    private fun yKey(button: GameButton) = floatPreferencesKey("${button.name}_y")
}
