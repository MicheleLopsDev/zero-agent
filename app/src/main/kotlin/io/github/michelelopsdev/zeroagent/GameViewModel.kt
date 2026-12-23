package io.github.michelelopsdev.zeroagent

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.data.RoomLibrary
import kotlin.random.Random
import kotlinx.coroutines.launch

/** Tiene la partita quando Android ricrea la schermata, per esempio al cambio di lingua. */
class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val rooms = RoomLibrary.load().map(::RoomMap)
    private val buttonStore = ButtonStore(application)

    var loop by mutableStateOf(newLoop())
        private set
    var isPaused by mutableStateOf(true)
    var isIntroVisible by mutableStateOf(true)
        private set
    var areButtonsUnlocked by mutableStateOf(false)
        private set
    var buttonPositions by mutableStateOf(emptyMap<GameButton, Offset>())

    init {
        viewModelScope.launch { buttonPositions = buttonStore.load() }
    }

    fun startNewGame() {
        loop = newLoop()
        isIntroVisible = false
        isPaused = false
    }

    /** Mentre si spostano i pulsanti il gioco è fermo; richiuso il lucchetto resta in pausa, per riprendere con calma. */
    fun unlockButtons() {
        isPaused = true
        areButtonsUnlocked = true
    }

    fun lockButtons() {
        areButtonsUnlocked = false
    }

    fun saveButtons() {
        viewModelScope.launch { buttonStore.save(buttonPositions) }
    }

    fun resetButtons() {
        buttonPositions = emptyMap()
        saveButtons()
    }

    private fun newLoop() = GameLoop(Game(rooms, seed = Random.nextLong()))
}
