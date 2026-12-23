package io.github.michelelopsdev.zeroagent.core

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameTest {
    /** Sei stanze con cinque mobili e due terminali, più quella finale con la console. */
    private val rooms = List(6) { room(16 to "..MMMMM......T......T").map } + room(16 to "..X").map
    private val wait = GameInput()
    private val search = GameInput(search = true)
    private val power = GameInput(power = true)

    @Test
    fun `in ogni stanza ci sono 2 mobili con il tempo, uno con la spia, per qualunque seed`() {
        val withVoid = room(16 to "..MMMMM......T......T", 17 to "=========...=====").map
        val mixed = List(3) { rooms[0] } + List(3) { withVoid } + rooms.last()
        for (seed in 1..200) {
            val furniture = fillFurniture(mixed, Random(seed))
            val times = furniture.contents.filterValues { it == Content.EXTRA_TIME }.keys
            assertEquals(List(6) { 2 }, times.groupBy { it.roomIndex }.values.map { it.size })
            assertEquals((0..5).toSet(), furniture.lamps.map { it.roomIndex }.toSet())
            assertTrue(times.containsAll(furniture.lamps))
            val counts = furniture.contents.values.groupingBy { it }.eachCount()
            assertEquals(listOf(6, 2, 2, 2, 3), listOf(Content.BATTERY, Content.MAP, Content.SHIELD, Content.JAMMER, Content.ALARM).map { counts[it] })
            val grapples = furniture.contents.filterValues { it == Content.GRAPPLE }.keys
            // In rari casi le stanze con un vuoto sono già piene di tempo e batterie.
            assertTrue(grapples.size <= 1 && grapples.all { mixed[it.roomIndex].hasVoid })
        }
        assertEquals(fillFurniture(rooms, Random(7)).contents, fillFurniture(rooms, Random(7)).contents)
        assertNotEquals(fillFurniture(rooms, Random(7)).contents, fillFurniture(rooms, Random(8)).contents)
    }

    @Test
    fun `in ogni partita l'ascensore porta a tutte le stanze e da tutte si torna in ascensore`() {
        val arrangements = mutableSetOf<List<RoomPlace>>()
        for (seed in 1L..100L) {
            val game = Game(rooms, seed)
            arrangements += game.state.places
            assertEquals(rooms.size, game.state.places.toSet().size)
            for (roomIndex in 0 until rooms.lastIndex) {
                game.enter(roomIndex)
                assertEquals(roomIndex, game.state.roomIndex)
                game.leave()
            }
            assertEquals((0 until rooms.lastIndex).toSet(), game.state.visitedRooms)
        }
        assertTrue(arrangements.size > 90)
    }

    @Test
    fun `in ascensore il tempo è fermo`() {
        val game = Game(rooms, seed = 1)
        game.repeat(600, wait)
        assertEquals(Tuning.GAME_SECONDS, game.state.secondsLeft)
        game.enter(0)
        game.repeat(600, wait)
        assertEquals(Tuning.GAME_SECONDS - 10, game.state.secondsLeft)
    }

    @Test
    fun `una ricerca interrotta riprende da dove era`() {
        val game = Game(rooms, seed = 1)
        game.enter(0)
        game.walkTo(game.state.room.map.spots.first())
        game.repeat(100, search)
        game.repeat(30, wait)
        assertEquals(0, game.state.emptySpots.size)
        game.repeat(85, search)
        assertEquals(1, game.state.emptySpots.size)
    }

    @Test
    fun `gli oggetti trovati cambiano il tempo`() {
        assertEquals(75, Game(rooms, 1).openFirstSpotWith(Content.EXTRA_TIME).timeChange)
        assertEquals(-30, Game(rooms, 1).openFirstSpotWith(Content.ALARM).timeChange)
        assertEquals(0, Game(rooms, 1).openFirstSpotWith(null).timeChange)
    }

    @Test
    fun `la mappa segna i mobili con qualcosa di utile`() {
        val state = Game(rooms, 1).openFirstSpotWith(Content.MAP)
        assertTrue(state.hasMap)
        assertTrue(Content.MAP !in state.contents.values)
        for ((id, content) in state.contents) assertEquals(content != Content.ALARM, state.isMarkedOnMap(id))
        assertFalse(state.isMarkedOnMap(SpotId(0, state.room.map.spots.first())))
    }

    @Test
    fun `una cattura toglie un minuto e riporta all'ingresso`() {
        val withHole = room(16 to "..MMM.........MMM", 17 to "========.......===").map
        val game = Game(List(6) { withHole } + rooms.last(), seed = 1)
        game.enter(0)
        val start = game.state.room.agent
        val before = game.state
        game.stepUntil(GameInput(horizontal = start.facing)) { it.phase == Phase.CAUGHT }
        assertEquals(-60, game.state.timeChange)
        game.stepUntil(wait) { it.phase == Phase.PLAYING }
        assertEquals(1, game.state.captures)
        assertEquals(start.x, game.state.room.agent.x)
        assertTrue(before.secondsLeft - game.state.secondsLeft in 60..66)
    }

    @Test
    fun `a tempo scaduto la partita è persa`() {
        val game = Game(rooms, seed = 1)
        game.enter(0)
        game.stepUntil(wait) { it.phase != Phase.PLAYING }
        assertEquals(Phase.TIME_OVER, game.state.phase)
        assertEquals(0, game.state.score)
    }

    @Test
    fun `senza cifrario risolto la sala finale resta chiusa`() {
        val game = Game(rooms, seed = 1)
        game.chooseRoom(rooms.lastIndex)
        game.repeat(600, wait)
        assertEquals(Phase.IN_ELEVATOR, game.state.phase)
        game.chooseRoom(rooms.lastIndex)
        assertEquals(Notice.DOOR_LOCKED, game.state.notice)
    }

    @Test
    fun `una stanza è finita quando tutti i terminali sono sbloccati, e i suoi 2 frammenti non si perdono`() {
        val game = Game(rooms, seed = 1)
        game.enter(0)
        game.unlock(0)
        assertEquals(0, game.state.fragmentsFound)
        assertEquals(Notice.TERMINAL_UNLOCKED, game.state.notice)
        game.leave()
        game.enter(0)
        game.unlock(1)
        assertEquals(2, game.state.fragmentsFound)
        assertEquals(Notice.ROOM_DONE, game.state.notice)
        game.unlock(1)
        assertEquals(2, game.state.fragmentsFound)
    }

    @Test
    fun `finite sei stanze e risolto il cifrario si entra nella sala finale e si trasmette`() {
        val game = Game(rooms, seed = 1)
        for (roomIndex in 0 until rooms.lastIndex) {
            game.enter(roomIndex)
            game.unlock(0)
            game.unlock(1)
            game.leave()
        }
        assertEquals(12, game.state.fragmentsFound)
        game.chooseRoom(rooms.lastIndex)
        assertEquals(Notice.DOOR_LOCKED, game.state.notice)
        while (game.state.canTurnRing) game.turnRing(1)
        game.enter(rooms.lastIndex)
        game.walkTo(game.state.room.map.spots.single())
        game.stepUntil(search) { it.phase == Phase.WON }
        assertEquals(1200 + game.state.secondsLeft, game.state.score)
    }

    @Test
    fun `tenendo premuto SEARCH si fa una ricerca sola`() {
        val game = Game(rooms, seed = 1)
        game.enter(0)
        game.unlock(0)
        val stopped = game.state.room.robotStopSeconds
        game.repeat(300, search)
        assertEquals(stopped - 5, game.state.room.robotStopSeconds, 0.05f)
    }

    @Test
    fun `l'Agente X arriva dopo 90 secondi, solo se c'è un terminale sbloccato, e poi concede 30 secondi`() {
        val game = Game(rooms, seed = 1)
        game.enter(0)
        game.leave()
        game.enter(1)
        game.stepUntil(wait) { it.notice == Notice.RIVAL_NEAR }
        assertEquals(10f, game.state.secondsToRival, 0.1f)
        game.repeat(20 * 60, wait)
        assertNull(game.state.room.rival)
        game.unlock(0)
        game.step(wait)
        assertEquals(Notice.RIVAL_COMING, game.state.notice)
        game.walkTo(game.state.room.map.spots.first())
        game.stepUntil(wait) { it.notice == Notice.TERMINAL_LOCKED }
        assertEquals(0f, game.state.room.robotStopSeconds)
        assertEquals(1, game.state.lockedTerminals.size)
        assertTrue(game.state.unlockedTerminals.isEmpty())
        game.stepUntil(wait) { it.room.rival == null }
        assertEquals(Tuning.RIVAL_NEXT_SECONDS, game.state.secondsToRival, 0.1f)
    }

    @Test
    fun `un terminale richiuso si riapre in 4 secondi`() {
        val game = Game(rooms, seed = 1)
        game.enter(0)
        game.walkTo(game.terminal(0))
        val id = SpotId(0, game.terminal(0))
        assertEquals(2f, game.state.secondsNeeded(id))
        assertEquals(4f, game.state.copy(lockedTerminals = setOf(id)).secondsNeeded(id))
    }

    @Test
    fun `nella prima stanza e in quelle finite l'Agente X non compare`() {
        val game = Game(rooms, seed = 1)
        game.enter(0)
        game.unlock(0)
        game.repeat(100 * 60, wait)
        assertNull(game.state.room.rival)
        game.leave()
        game.enter(1)
        game.unlock(0)
        game.unlock(1)
        game.repeat(100 * 60, wait)
        assertNull(game.state.room.rival)
    }

    @Test
    fun `ogni colpo usa una tacca, anche tenendo premuto POWER, e senza batteria non si spara`() {
        val game = Game(rooms, seed = 1)
        game.enter(0)
        game.repeat(120, GameInput(power = true))
        assertEquals(Tuning.START_ENERGY - 1, game.state.energy)
        repeat(Tuning.START_ENERGY - 1) { game.pressPower() }
        assertEquals(0, game.state.energy)
        assertEquals(null, game.state.notice)
        game.pressPower()
        assertEquals(0, game.state.energy)
        assertEquals(Notice.BATTERY_EMPTY, game.state.notice)
    }

    @Test
    fun `una batteria ricarica due tacche, e a batteria piena resta nel mobile`() {
        val game = Game(rooms, seed = 1)
        var found = 0
        game.searchFurnitureUntil { it.notice == Notice.BATTERY_FOUND && ++found == 1 }
        assertEquals(Tuning.MAX_ENERGY, game.state.energy)
        game.searchFurnitureUntil { it.notice == Notice.BATTERY_FULL }
        val spot = game.state.reachableSpot
        assertNotEquals(null, spot)
        game.pressPower()
        game.repeat(170, search)
        game.stepUntil(search) { it.notice == Notice.BATTERY_FOUND }
        assertEquals(Tuning.MAX_ENERGY, game.state.energy)
        assertEquals(null, game.state.reachableSpot)
    }

    private fun Game.pressPower() {
        repeat(10, wait)
        step(power)
    }

    /** Apre i mobili uno dopo l'altro, dalla stanza in cui si è, finché succede qualcosa. */
    private fun Game.searchFurnitureUntil(isDone: (GameState) -> Boolean) {
        for (roomIndex in 0 until rooms.lastIndex) {
            if (state.phase == Phase.PLAYING) leave()
            enter(roomIndex)
            for (spot in state.room.map.spots.filter { it.kind == Cell.FURNITURE && SpotId(roomIndex, it) !in state.emptySpots }) {
                walkTo(spot)
                stepUntil(wait) { it.notice == null }
                stepUntil(search) { it.notice != null }
                if (isDone(state)) return
            }
        }
        error("Non succede mai")
    }

    /** Lo stato appena aperto il primo mobile, in cui si è messo [content]. */
    private fun Game.openFirstSpotWith(content: Content?): GameState {
        enter(0)
        val id = SpotId(0, state.room.map.spots.first())
        val changed = if (content == null) state.contents - id else state.contents + (id to content)
        return openFurniture(state.copy(contents = changed), id)
    }

    private fun Game.terminal(index: Int) = state.room.map.spots.filter { it.kind == Cell.TERMINAL }[index]

    private fun Game.unlock(index: Int) {
        walkTo(terminal(index))
        stepUntil(wait) { it.notice == null }
        stepUntil(search) { it.notice == Notice.TERMINAL_UNLOCKED || it.notice == Notice.ROOM_DONE }
    }

    private fun Game.enter(roomIndex: Int) {
        chooseRoom(roomIndex)
        stepUntil(wait) { it.phase == Phase.PLAYING }
    }

    private fun Game.leave() {
        val door = if (state.places[state.roomIndex].entrance == Side.LEFT) -1 else 1
        stepUntil(GameInput(horizontal = door)) { it.phase == Phase.IN_ELEVATOR }
    }

    private fun Game.walkTo(spot: Spot) {
        val direction = if (spot.x > state.room.agent.x) 1 else -1
        stepUntil(GameInput(horizontal = direction)) { (spot.x - it.room.agent.x) * direction <= 0.1f }
    }

    private fun Game.repeat(steps: Int, input: GameInput) = repeat(steps) { step(input) }

    private fun Game.stepUntil(input: GameInput, isDone: (GameState) -> Boolean) {
        repeat(100_000) {
            if (isDone(state)) return
            step(input)
        }
        error("Non succede mai: ${state.phase}, stanza ${state.roomIndex}, x ${state.room.agent.x}")
    }
}
