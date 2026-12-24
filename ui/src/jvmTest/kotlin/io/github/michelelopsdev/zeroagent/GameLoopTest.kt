package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.GameInput
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.data.RoomLibrary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class GameLoopTest {
    private val rooms = RoomLibrary.load(AgentKind.ZERO).first().map(::RoomMap)

    @Test
    fun `in un secondo si fanno 60 passi a qualsiasi frequenza dello schermo`() {
        for (hertz in listOf(60, 90, 120)) assertTrue(stepsIn(frames = hertz, frameNanos = 1_000_000_000L / hertz) in 59..60)
    }

    @Test
    fun `dopo un blocco lungo il gioco non recupera tutto il tempo`() {
        assertEquals(5, stepsIn(frames = 1, frameNanos = 10_000_000_000L))
    }

    @Test
    fun `il tempo da fermo riparte da zero appena ci si muove`() {
        val start = Game(rooms, seed = 1).state.copy(phase = Phase.PLAYING, visitedRooms = setOf(0))
        val loop = GameLoop(Game(rooms, start))
        for (frame in 0..300) loop.advanceTo(frame * 1_000_000_000L / 60) { GameInput() }
        assertTrue(loop.stillSeconds > 4f)
        assertTrue(isWaiting(loop.stillSeconds, isNervous = false))
        for (frame in 301..303) loop.advanceTo(frame * 1_000_000_000L / 60) { GameInput(horizontal = 1) }
        assertEquals(0f, loop.stillSeconds)
    }

    private fun stepsIn(frames: Int, frameNanos: Long): Int {
        var steps = 0
        val loop = GameLoop(Game(rooms, seed = 1))
        for (frame in 0..frames) loop.advanceTo(frame * frameNanos) { steps++; GameInput() }
        return steps
    }
}
