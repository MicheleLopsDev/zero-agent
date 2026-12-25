package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class UpgradeTest {
    private val search = GameInput(search = true)
    private val wait = GameInput()

    /** Due montacarichi: quello di sinistra parte in alto, quello di destra è già in basso. Il mobile è in fondo a destra. */
    private val map = room(12 to "=====EEE============eee===", 16 to "....................T...M.", 17 to "=====eee============EEE===").map
    private val terminal = SpotId(0, map.spots.first { it.kind == Cell.TERMINAL })

    private fun gameAt(x: Float, vararg upgrades: Upgrade): Game {
        val start = Game(listOf(map, room(16 to "..X").map), seed = 1).state
        return Game(
            listOf(map, room(16 to "..X").map),
            start.copy(phase = Phase.PLAYING, room = Room(map, openSides = emptySet(), agent = Agent(x, y = 17f)), visitedRooms = setOf(0), upgrades = upgrades.toSet()),
        )
    }

    @Test
    fun `con il decodificatore ogni terminale richiede metà del tempo`() {
        val start = gameAt(3f).state
        val upgraded = start.copy(upgrades = setOf(Upgrade.DECODER))
        assertEquals(start.secondsNeeded(terminal) / 2, upgraded.secondsNeeded(terminal))
        val locked = setOf(terminal)
        assertEquals(start.copy(lockedTerminals = locked).secondsNeeded(terminal) / 2, upgraded.copy(lockedTerminals = locked).secondsNeeded(terminal))
    }

    @Test
    fun `un potenziamento si prende anche con un bonus in mano e non lo sostituisce`() {
        val start = gameAt(3f).state.copy(bonus = Bonus.SHIELD, contents = mapOf(terminal to Content.LIFT_REMOTE))
        val found = openFurniture(start, terminal)
        assertEquals(setOf(Upgrade.LIFT_REMOTE), found.upgrades)
        assertEquals(Bonus.SHIELD, found.bonus)
        assertEquals(Notice.LIFT_REMOTE_FOUND, found.notice)
    }

    @Test
    fun `con il telecomando SEARCH chiama il montacarichi al proprio piano`() {
        val game = gameAt(x = 12f, Upgrade.LIFT_REMOTE)
        game.step(search)
        assertTrue(game.state.room.lifts.first().isMoving)
        repeat(120) { game.step(search) }
        assertEquals(listOf(17f, 17f), game.state.room.lifts.map { it.y })
        assertNull(game.state.callableLift)
    }

    @Test
    fun `dal bordo del pozzo il montacarichi si chiama anche senza telecomando`() {
        val game = gameAt(x = 9.5f)
        repeat(120) { game.step(search) }
        assertEquals(17f, game.state.room.lifts.first().y)
    }

    @Test
    fun `senza telecomando, o davanti a un mobile, il montacarichi non si muove`() {
        for (game in listOf(gameAt(x = 13f), gameAt(x = 25.5f, Upgrade.LIFT_REMOTE))) {
            repeat(30) { game.step(search) }
            game.step(wait)
            assertEquals(12f, game.state.room.lifts.first().y)
        }
    }
}
