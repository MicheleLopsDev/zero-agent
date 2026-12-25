package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.GameInput
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.finalRoom
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameJsonTest {
    private val levels = RoomLibrary.load(AgentKind.ZERO).map { it.map(::RoomMap) }
    private val rooms = levels.first()
    private val json = GameJson(levels.flatten())

    @Test
    fun `una partita riletta è identica e continua allo stesso modo`() {
        for ((index, rooms) in levels.withIndex()) for (kind in AgentKind.entries) for (seed in 1L..3L) {
            val random = Random(seed)
            val game = Game(rooms, seed, kind, level = index + 1)
            repeat(30) {
                if (game.state.phase == Phase.IN_ELEVATOR) game.chooseRoom(random.nextInt(rooms.finalRoom))
                game.play(random)
                val text = json.write(game.state)
                val copy = Game(rooms, checkNotNull(json.read(text)))
                assertEquals(game.state, copy.state)
                val next = random.nextInt()
                game.play(Random(next))
                copy.play(Random(next))
                assertEquals(game.state, copy.state)
                assertTrue(text.length < 20_000)
            }
        }
    }

    @Test
    fun `un salvataggio rovinato o di un'altra stanza si scarta`() {
        val text = json.write(Game(rooms, seed = 1).state)
        val name = rooms.first().plan.id
        assertTrue(name in text)
        for (broken in listOf("", "{}", text.dropLast(5), text.replace(name, "stanza-tolta"))) assertNull(json.read(broken))
    }

    private fun Game.play(random: Random) = repeat(20) {
        val input = GameInput(random.nextInt(-1, 2), random.nextInt(-1, 2), random.nextBoolean(), random.nextBoolean(), random.nextBoolean())
        repeat(15) { step(input) }
    }
}
