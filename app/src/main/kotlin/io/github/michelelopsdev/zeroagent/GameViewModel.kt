package io.github.michelelopsdev.zeroagent

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.data.RoomLibrary
import kotlin.random.Random
import kotlinx.coroutines.launch

/** Tiene la partita quando Android ricrea la schermata, per esempio al cambio di lingua. */
class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val rooms = RoomLibrary.load().map(::RoomMap)
    private val roomIds = rooms.map { it.plan.id }
    private val furnitureCounts = rooms.map { room -> room.spots.count { it.kind == Cell.FURNITURE } }
    private val controlStore = ControlStore(application)

    var loop by mutableStateOf(newLoop())
        private set
    var isPaused by mutableStateOf(true)
    var isIntroVisible by mutableStateOf(true)
        private set
    var areControlsUnlocked by mutableStateOf(false)
        private set
    var controlSettings by mutableStateOf(ControlSettings())

    init {
        viewModelScope.launch { controlSettings = controlStore.load() }
    }

    fun startNewGame() {
        loop = newLoop()
        isIntroVisible = false
        isPaused = false
    }

    fun mapOf(state: GameState): List<MapRoom> = state.toMap(roomIds, furnitureCounts)

    /** Mentre si spostano i comandi il gioco è fermo; richiuso il lucchetto resta in pausa, per riprendere con calma. */
    fun unlockControls() {
        isPaused = true
        areControlsUnlocked = true
    }

    fun lockControls() {
        areControlsUnlocked = false
    }

    fun changeStick() {
        controlSettings = controlSettings.copy(hasStick = !controlSettings.hasStick)
        saveControls()
    }

    fun resetControls() {
        controlSettings = controlSettings.copy(positions = emptyMap())
        saveControls()
    }

    fun saveControls() {
        viewModelScope.launch { controlStore.save(controlSettings) }
    }

    private fun newLoop() = GameLoop(Game(rooms, seed = Random.nextLong()))
}
