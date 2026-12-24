package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.Rival
import io.github.michelelopsdev.zeroagent.core.RivalAction
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.data.Line
import io.github.michelelopsdev.zeroagent.data.RoomLibrary
import io.github.michelelopsdev.zeroagent.data.Story
import io.github.michelelopsdev.zeroagent.data.Talk
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class TalkPlayerTest {
    private val lines = listOf(Line(AgentKind.ZERO, "Uno"), Line(AgentKind.X, "Due"))
    private val player = TalkPlayer(Story(meetings = listOf(Talk(AgentKind.ZERO, level = 1, number = 1, lines))))
    private val meeting = newMeeting()

    private fun newMeeting(): GameState {
        val rooms = RoomLibrary.load(AgentKind.ZERO).first().map(::RoomMap)
        val state = Game(rooms, seed = 1).state
        val rival = Rival(state.room.map.spots.first(), doorX = 1f, action = RivalAction.RUNNING)
        return state.copy(phase = Phase.PLAYING, rivalVisits = 1, room = state.room.copy(rival = rival))
    }

    @Test
    fun `the lines come one after the other, only once`() {
        player.advance(meeting, seconds = 0f)
        assertEquals(lines[0], player.line)
        player.advance(meeting, seconds = 5f)
        assertEquals(lines[1], player.line)
        player.advance(meeting, seconds = 5f)
        assertNull(player.line)
        player.advance(meeting, seconds = 5f)
        assertNull(player.line)
    }

    @Test
    fun `nobody talks before the rival comes in or after a meeting without lines`() {
        val arriving = meeting.room.rival?.copy(action = RivalAction.ARRIVING)
        player.advance(meeting.copy(room = meeting.room.copy(rival = arriving)), seconds = 0f)
        assertNull(player.line)
        player.advance(meeting.copy(rivalVisits = 2), seconds = 0f)
        assertNull(player.line)
    }

    @Test
    fun `leaving the room ends the talk`() {
        player.advance(meeting, seconds = 0f)
        player.advance(meeting.copy(phase = Phase.IN_ELEVATOR), seconds = 0.1f)
        assertNull(player.line)
        player.advance(meeting, seconds = 0.1f)
        assertNull(player.line)
    }
}
