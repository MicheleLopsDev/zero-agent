package io.github.michelelopsdev.zeroagent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.data.RoomLibrary
import kotlin.random.Random

/** Tiene la partita quando Android ricrea la schermata, per esempio al cambio di lingua. */
class GameViewModel : ViewModel() {
    private val rooms = RoomLibrary.load().map(::RoomMap)

    var loop by mutableStateOf(newLoop())
        private set
    var isPaused by mutableStateOf(true)
    var isIntroVisible by mutableStateOf(true)
        private set

    fun startNewGame() {
        loop = newLoop()
        isIntroVisible = false
        isPaused = false
    }

    private fun newLoop() = GameLoop(Game(rooms, seed = Random.nextLong()))
}
