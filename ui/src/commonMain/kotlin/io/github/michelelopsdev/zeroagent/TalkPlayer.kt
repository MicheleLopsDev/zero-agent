package io.github.michelelopsdev.zeroagent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.RivalAction
import io.github.michelelopsdev.zeroagent.data.Line
import io.github.michelelopsdev.zeroagent.data.Story
import io.github.michelelopsdev.zeroagent.data.Talk

/** Le battute tra i due agenti nelle stanze: compaiono da sole, una alla volta, senza fermare il gioco. */
class TalkPlayer(private val story: Story) {
    /** La battuta da mostrare adesso. */
    var line: Line? by mutableStateOf(null)
        private set

    private var talk: Talk? = null
    private var waiting: List<Line> = emptyList()
    private var secondsLeft = 0f
    private var roomIndex = 0

    /** Da chiamare a ogni fotogramma, con il tempo di gioco passato dall'ultimo. */
    fun advance(state: GameState, seconds: Float) {
        val next = state.findTalk()
        // Ogni scambio si vede una volta sola.
        if (next != null && next != talk) {
            talk = next
            roomIndex = state.roomIndex
            waiting = next.lines
            showNext()
        }
        if (line == null) return
        secondsLeft -= seconds
        if (state.phase == Phase.IN_ELEVATOR || state.phase.isOver || state.roomIndex != roomIndex) stop() else if (secondsLeft <= 0f) showNext()
    }

    private fun showNext() {
        line = waiting.firstOrNull()
        waiting = waiting.drop(1)
        secondsLeft = READING_SECONDS + (line?.text?.length ?: 0) * SECONDS_PER_LETTER
    }

    private fun stop() {
        line = null
        waiting = emptyList()
    }

    private fun GameState.findTalk(): Talk? {
        val run = finalRun
        val rival = room.rival
        return when {
            run != null -> story.runTalks.find(this, run.roomNumber + 1)
            rival != null && rival.action != RivalAction.ARRIVING -> story.meetings.find(this, rivalVisits)
            else -> null
        }
    }

    private fun List<Talk>.find(state: GameState, number: Int): Talk? =
        find { it.agent == state.agentKind && it.level == state.level && it.number == number }

    private companion object {
        const val READING_SECONDS = 1.3f
        const val SECONDS_PER_LETTER = 0.035f
    }
}
