package io.github.michelelopsdev.zeroagent.core

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class GameTest {
    /** Sei stanze con cinque mobili, più quella finale con la console. */
    private val rooms = List(6) { room(16 to "..MMMMM").map } + room(16 to "..X").map
    private val wait = GameInput()
    private val search = GameInput(search = true)

    @Test
    fun `i frammenti sono 12, da 1 a 3 per stanza, uguali con lo stesso seed`() {
        for (seed in 1..200) {
            val contents = placeContents(rooms, Random(seed))
            val fragments = contents.filterValues { it == Content.FRAGMENT }.keys
            assertEquals(12, fragments.size)
            assertTrue(fragments.groupBy { it.roomIndex }.values.all { it.size in 1..3 })
            assertEquals(Tuning.EXTRA_TIMES, contents.values.count { it == Content.EXTRA_TIME })
            assertEquals(Tuning.BATTERIES, contents.values.count { it == Content.BATTERY })
            assertEquals(Tuning.ALARMS, contents.values.count { it == Content.ALARM })
        }
        assertEquals(placeContents(rooms, Random(7)), placeContents(rooms, Random(7)))
        assertNotEquals(placeContents(rooms, Random(7)), placeContents(rooms, Random(8)))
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
        val game = Game(rooms, seed = 1)
        val changes = mutableMapOf<Notice, Int>()
        game.searchEverything { before ->
            val notice = game.state.notice!!
            changes[notice] = game.state.stepsLeft - before.stepsLeft
            assertEquals(changes[notice]!! / 60, game.state.timeChange)
        }
        assertEquals(60 * 60, changes[Notice.EXTRA_TIME])
        assertEquals(-30 * 60, changes[Notice.ALARM])
        assertEquals(0, changes[Notice.FRAGMENT_FOUND])
    }

    @Test
    fun `il tempo trovato non allunga la partita oltre il massimo`() {
        val state = Game(rooms, seed = 1).state.copy(stepsPlayed = 60 * 60)
        val full = (1..20).fold(state) { now, _ -> now.withTimeChange(Notice.EXTRA_TIME, 60) }
        assertEquals(Tuning.MAX_GAME_SECONDS - 60, full.secondsLeft)
        assertEquals(0, full.timeChange)
    }

    @Test
    fun `una cattura toglie un minuto e riporta all'ingresso, senza perdere i frammenti`() {
        val withHole = room(16 to "..MMM.........MMM", 17 to "========.......===").map
        val game = Game(List(6) { withHole } + rooms.last(), seed = 1)
        game.enter(0)
        val start = game.state.room.agent
        val before = game.state
        game.stepUntil(GameInput(horizontal = start.facing)) { it.phase == Phase.CAUGHT }
        assertEquals(-60, game.state.timeChange)
        game.stepUntil(wait) { it.phase == Phase.PLAYING }
        assertEquals(1, game.state.captures)
        assertEquals(before.fragmentsFound, game.state.fragmentsFound)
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
    fun `senza tutti i frammenti la sala finale resta chiusa`() {
        val game = Game(rooms, seed = 1)
        game.chooseRoom(rooms.lastIndex)
        game.repeat(600, wait)
        assertEquals(Phase.IN_ELEVATOR, game.state.phase)
        game.chooseRoom(rooms.lastIndex)
        assertEquals(Notice.DOOR_LOCKED, game.state.notice)
    }

    @Test
    fun `con 12 frammenti si entra nella sala finale e si trasmette`() {
        val game = Game(rooms, seed = 1)
        game.searchEverything {}
        assertEquals(12, game.state.fragmentsFound)
        game.enter(rooms.lastIndex)
        game.walkTo(game.state.room.map.spots.single())
        game.stepUntil(search) { it.phase == Phase.WON }
        assertEquals(1200 + game.state.secondsLeft, game.state.score)
    }

    @Test
    fun `un terminale ferma i robot e può far arrivare l'Agente X, che non torna subito nella stessa stanza`() {
        val withTerminal = List(6) { room(16 to "..MMMMM...T..").map } + rooms.last()
        val arrivals = (1L..60L).count { seed ->
            val game = Game(withTerminal, seed)
            for (roomIndex in 0..1) { game.enter(roomIndex); game.leave() }
            game.enter(2)
            game.unlockTerminal()
            assertTrue(game.state.room.robotStopSeconds > 0f)
            val hasCome = game.state.room.rival != null
            if (hasCome) {
                game.stepUntil(wait) { it.room.rival == null }
                game.repeat(300, search)
                assertEquals(null, game.state.room.rival)
            }
            hasCome
        }
        assertTrue(arrivals in 15..45)
    }

    @Test
    fun `nelle prime due stanze l'Agente X non compare`() {
        val withTerminal = List(6) { room(16 to "..MMMMM...T..").map } + rooms.last()
        for (seed in 1L..30L) {
            val game = Game(withTerminal, seed)
            game.enter(0)
            game.unlockTerminal()
            assertEquals(null, game.state.room.rival)
        }
    }

    @Test
    fun `se l'Agente X richiude il terminale i robot ripartono e riaprirlo richiede più tempo`() {
        val withTerminal = List(6) { room(16 to "..MMMMM...T..").map } + rooms.last()
        val game = (1L..60L).firstNotNullOf { seed ->
            Game(withTerminal, seed).takeIf { game ->
                for (roomIndex in 0..1) { game.enter(roomIndex); game.leave() }
                game.enter(2)
                game.unlockTerminal()
                game.state.room.rival != null
            }
        }
        game.walkTo(game.state.room.map.spots.first())
        game.stepUntil(wait) { it.notice == Notice.TERMINAL_LOCKED }
        assertEquals(0f, game.state.room.robotStopSeconds)
        game.stepUntil(wait) { it.notice == null }
        game.walkTo(game.state.room.map.spots.single { it.kind == Cell.TERMINAL })
        game.repeat(200, search)
        assertEquals(1, game.state.lockedTerminals.size)
        game.repeat(45, search)
        assertEquals(0, game.state.lockedTerminals.size)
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
        step(GameInput(power = true))
    }

    /** Apre i mobili uno dopo l'altro, dalla stanza in cui si è, finché succede qualcosa. */
    private fun Game.searchFurnitureUntil(isDone: (GameState) -> Boolean) {
        for (roomIndex in 0 until rooms.lastIndex) {
            if (state.phase == Phase.PLAYING) leave()
            enter(roomIndex)
            for (spot in state.room.map.spots.filter { SpotId(roomIndex, it) !in state.emptySpots }) {
                walkTo(spot)
                stepUntil(wait) { it.notice == null }
                stepUntil(search) { it.notice != null }
                if (isDone(state)) return
            }
        }
        error("Non succede mai")
    }

    private fun Game.unlockTerminal() {
        walkTo(state.room.map.spots.single { it.kind == Cell.TERMINAL })
        stepUntil(search) { it.notice != null }
    }

    private fun Game.searchEverything(onFound: (GameState) -> Unit) {
        for (roomIndex in 0 until rooms.lastIndex) {
            enter(roomIndex)
            for (spot in state.room.map.spots) {
                walkTo(spot)
                if (state.energy == Tuning.MAX_ENERGY) pressPower()
                repeat(170, search)
                while (SpotId(roomIndex, spot) !in state.emptySpots) {
                    val before = state
                    step(search)
                    // Un passo di gioco toglie comunque un istante.
                    if (SpotId(roomIndex, spot) in state.emptySpots) onFound(before.copy(stepsLeft = before.stepsLeft - 1))
                }
            }
            leave()
        }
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
