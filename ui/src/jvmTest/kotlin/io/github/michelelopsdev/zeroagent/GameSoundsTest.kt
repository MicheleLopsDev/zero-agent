package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.GameInput
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.Notice
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.RobotMode
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.Trap
import io.github.michelelopsdev.zeroagent.core.TrapKind
import io.github.michelelopsdev.zeroagent.data.PageMusic
import io.github.michelelopsdev.zeroagent.data.RoomLibrary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameSoundsTest {
    private val rooms = RoomLibrary.load(AgentKind.ZERO).first().map(::RoomMap)

    /** Appena entrati nella prima stanza. */
    private val playing = Game(rooms, seed = 1).run {
        chooseRoom(0)
        while (state.phase == Phase.IN_ELEVATOR) step(GameInput())
        state
    }

    @Test
    fun `un salto si sente una volta quando si parte e una quando si atterra`() {
        assertEquals(listOf(Sound.JUMP, Sound.LAND), soundsOf(steps = 60, GameInput(jump = true)))
    }

    @Test
    fun `da fermi non si sente niente`() {
        assertEquals(emptyList(), soundsOf(steps = 120, GameInput()))
    }

    @Test
    fun `scegliendo una stanza partono l'ascensore e poi la porta`() {
        val heard = mutableListOf<Sound>()
        val loop = GameLoop(Game(rooms, seed = 1)) { before, now -> playChanges(before, now, heard::add) }
        loop.chooseRoom(0)
        for (frame in 0..200) loop.advanceTo(frame * 1_000_000_000L / 60) { GameInput() }
        assertEquals(listOf(Sound.ELEVATOR, Sound.DOOR), heard.take(2))
    }

    @Test
    fun `ogni avviso ha il suo suono, tranne due che ne hanno già un altro`() {
        val silent = Notice.entries.filter { changes(playing, playing.copy(notice = it, noticeSeconds = 2f)).isEmpty() }
        assertEquals(listOf(Notice.HINT_USED, Notice.CAUGHT), silent)
    }

    @Test
    fun `ogni trappola si sente quando avvisa e quando scatta`() {
        val map = RoomLibrary.load(AgentKind.ZERO).last().map(::RoomMap).first { it.isRun }
        val quiet = playing.copy(room = playing.room.copy(map = map, robots = emptyList(), lifts = emptyList()))
        fun with(kind: TrapKind, seconds: Float) =
            quiet.copy(room = quiet.room.copy(traps = listOf(Trap(map.traps.indexOfFirst { it.kind == kind }, seconds))))
        val expected = mapOf(
            TrapKind.ROBOT to listOf(Sound.LEVER, Sound.ROBOT_ALERT),
            TrapKind.TRAPDOOR to listOf(Sound.LEVER, Sound.TRAPDOOR),
            TrapKind.BEAM to listOf(Sound.BEAM_CHARGE, Sound.BEAM),
        )
        for ((kind, sounds) in expected) assertEquals(sounds, changes(quiet, with(kind, 0f)) + changes(with(kind, 0f), with(kind, 1f)))
    }

    @Test
    fun `un avviso che resta sullo schermo non suona di nuovo`() {
        val shown = playing.copy(notice = Notice.EXTRA_TIME, noticeSeconds = 2f)
        assertEquals(emptyList(), changes(shown, shown.copy(noticeSeconds = 1.9f)))
    }

    @Test
    fun `il tempo avvisa a 5 minuti e a 1 minuto, e batte negli ultimi 10 secondi`() {
        assertEquals(listOf(Sound.TIME_WARNING), changes(playing.at(301), playing.at(300)))
        assertEquals(listOf(Sound.TIME_WARNING), changes(playing.at(90), playing.at(30)))
        assertEquals(emptyList(), changes(playing.at(200), playing.at(199)))
        assertEquals(listOf(Sound.HEARTBEAT), changes(playing.at(11), playing.at(10)))
        assertEquals(emptyList(), changes(playing.at(30), playing.at(105)))
    }

    @Test
    fun `un robot che vede l'agente si sente`() {
        val robots = playing.room.robots
        val alarmed = playing.copy(room = playing.room.copy(robots = robots.mapIndexed { index, robot -> if (index == 0) robot.copy(mode = RobotMode.WARNING) else robot }))
        assertEquals(listOf(Sound.ROBOT_ALERT), changes(playing, alarmed))
    }

    @Test
    fun `l'anello scatta, va a posto e alla fine il cifrario è risolto`() {
        val cipher = playing.cipher
        val turned = playing.copy(cipher = cipher.copy(turns = cipher.turns.map { it + 1 }))
        val oneSolved = playing.copy(cipher = cipher.copy(solvedRings = 1))
        val allSolved = playing.copy(cipher = cipher.copy(solvedRings = cipher.turns.size))
        assertEquals(listOf(Sound.RING_TURN), changes(playing, turned))
        assertEquals(listOf(Sound.RING_SOLVED), changes(playing, oneSolved))
        assertEquals(listOf(Sound.CIPHER_SOLVED), changes(playing, allSolved))
    }

    @Test
    fun `ogni fine ha il suo suono`() {
        val fallen = playing.copy(room = playing.room.copy(agent = playing.room.agent.copy(y = 100f)))
        assertEquals(listOf(Sound.FALL), changes(playing, fallen.copy(phase = Phase.CAUGHT)))
        assertEquals(listOf(Sound.CAUGHT), changes(playing, playing.copy(phase = Phase.CAUGHT)))
        assertEquals(listOf(Sound.WON), changes(playing, playing.copy(phase = Phase.WON)))
        assertEquals(listOf(Sound.LOST), changes(playing, playing.copy(phase = Phase.TIME_OVER)))
    }

    @Test
    fun `la musica segue la schermata e il tempo`() {
        fun music(phase: Phase, seconds: Int = 500, isIntro: Boolean = false, isPaused: Boolean = false, story: PageMusic? = null) =
            musicFor(AgentKind.ZERO, level = 1, phase, seconds, isIntro, isPaused, story)
        assertEquals(Music.TITLE, music(Phase.PLAYING, isIntro = true, isPaused = true))
        assertNull(music(Phase.PLAYING, isPaused = true))
        assertNull(music(Phase.WON))
        assertEquals(Music.CREDITS, music(Phase.PLAYING, isIntro = true, isPaused = true, story = PageMusic.CREDITS))
        assertEquals(Music.ELEVATOR, music(Phase.IN_ELEVATOR, seconds = 119))
    }

    @Test
    fun `ogni agente ha il suo tema, diverso in ogni livello e quando il tempo stringe`() {
        for (agentKind in AgentKind.entries) {
            fun music(level: Int, seconds: Int) = musicFor(agentKind, level, Phase.PLAYING, seconds, isIntroVisible = false, isPaused = false)
            for (level in 1..4) {
                assertEquals("${agentKind}_$level", music(level, seconds = 120)?.name)
                assertEquals("${agentKind}_HURRY", music(level, seconds = 119)?.name)
            }
        }
    }

    @Test
    fun `correndo si sentono tra tre e quattro passi al secondo`() {
        // Al centro: all'ingresso c'è un gradino.
        val steps = soundsOf(steps = 60, GameInput(horizontal = 1), x = 16f).count { it == Sound.STEP }
        assertTrue(steps in 3..4, "$steps passi")
    }

    private fun GameState.at(seconds: Int) = copy(stepsLeft = seconds * Game.STEPS_PER_SECOND)

    private fun changes(before: GameState, now: GameState) = buildList { playChanges(before, now, ::add) }

    /** I suoni che si sentono tenendo premuti gli stessi comandi, in una stanza senza robot. */
    private fun soundsOf(steps: Int, input: GameInput, x: Float = playing.room.agent.x): List<Sound> {
        val game = Game(rooms, playing.copy(room = playing.room.copy(agent = playing.room.agent.copy(x = x), robots = emptyList())))
        return buildList {
            repeat(steps) {
                val before = game.state
                game.step(input)
                playChanges(before, game.state, ::add)
            }
        }
    }
}
