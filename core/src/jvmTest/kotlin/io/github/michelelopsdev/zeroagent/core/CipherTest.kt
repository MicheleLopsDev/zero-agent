package io.github.michelelopsdev.zeroagent.core

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CipherTest {
    private val rooms = List(6) { room(16 to "..T..T").map } + room(16 to "..X").map

    @Test
    fun `all'inizio nessun anello è a posto, e ogni anello ha una sola posizione giusta`() {
        for (seed in 1..500) for (rules in Tuning.LEVELS) {
            val cipher = createCipher(Random(seed), rules.ringPositions, rules.linesPerRing)
            assertEquals(12, cipher.turns.size)
            assertTrue(cipher.turns.none { it % cipher.positions == 0 })
            for (border in cipher.borders) {
                assertEquals(rules.linesPerRing, border.toSet().size)
                val sameDrawing = (0 until cipher.positions).count { turn -> border.map { (it + turn) % cipher.positions }.toSet() == border.toSet() }
                assertEquals(1, sameDrawing)
            }
        }
        assertEquals(createCipher(Random(3)), createCipher(Random(3)))
    }

    @Test
    fun `girando sempre dalla stessa parte ogni anello va a posto e il cifrario si risolve`() {
        for (direction in listOf(-1, 1)) {
            val steps = generateSequence(createCipher(Random(1), positions = 12, lines = 5)) { if (it.isSolved) null else it.turn(direction) }.toList()
            assertEquals((0..12).toList(), steps.map { it.solvedRings }.distinct())
            assertEquals((0..3).toList(), steps.map { it.disk }.distinct())
        }
    }

    @Test
    fun `il suggerimento prende la via più breve`() {
        val cipher = createCipher(Random(1))
        for ((start, end) in listOf(1 to 0, 3 to 0, 5 to 8, 7 to 8, -3 to 0, -5 to -8, 11 to 8)) {
            val aligned = cipher.copy(turns = listOf(start) + cipher.turns.drop(1)).align()
            assertEquals(end, aligned.turns.first())
            assertEquals(1, aligned.solvedRings)
        }
    }

    @Test
    fun `si gira un anello per ogni frammento trovato, solo in ascensore`() {
        val start = Game(rooms, seed = 1).state
        val none = Game(rooms, start)
        none.turnRing(1)
        assertEquals(start, none.state)

        val withTwo = Game(rooms, start.withFirstRoomDone())
        repeat(50) { withTwo.turnRing(1) }
        assertEquals(2, withTwo.state.cipher.solvedRings)
        assertFalse(withTwo.state.canTurnRing)

        assertFalse(start.withFirstRoomDone().copy(phase = Phase.PLAYING).canTurnRing)
    }

    @Test
    fun `il suggerimento costa un minuto, e con meno di un minuto non si può usare`() {
        val start = Game(rooms, seed = 1).state.withFirstRoomDone()
        val game = Game(rooms, start)
        game.alignRing()
        assertEquals(1, game.state.cipher.solvedRings)
        assertEquals(start.secondsLeft - 60, game.state.secondsLeft)
        assertEquals(Notice.HINT_USED, game.state.notice)

        val late = Game(rooms, start.copy(stepsLeft = 60 * Game.STEPS_PER_SECOND))
        late.alignRing()
        assertEquals(0, late.state.cipher.solvedRings)
    }

    private fun GameState.withFirstRoomDone() = copy(
        finishedRooms = setOf(0),
        unlockedTerminals = rooms[0].spots.filter { it.kind == Cell.TERMINAL }.map { SpotId(0, it) }.toSet(),
    )
}
