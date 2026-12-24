package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class BonusTest {
    private val rooms = List(6) { room(16 to "..MMMMM......T......T").map } + room(16 to "..X").map
    private val spots = rooms[1].spots.map { SpotId(1, it) }

    /** Una partita nella seconda stanza, dove l'Agente X può arrivare. */
    private val start = Game(rooms, seed = 1).state.copy(phase = Phase.PLAYING, roomIndex = 1, visitedRooms = setOf(0, 1), contents = emptyMap())
    private val held = GameInput(power = true)
    private val released = GameInput()

    @Test
    fun `con le mani vuote il bonus si prende subito`() {
        val taken = openFurniture(start.copy(contents = mapOf(spots[0] to Content.SHIELD)), spots[0])
        assertEquals(Bonus.SHIELD, taken.bonus)
        assertTrue(spots[0] in taken.emptySpots)
        assertTrue(taken.contents.isEmpty())
    }

    @Test
    fun `con un bonus in mano la prima ricerca lo mostra, la seconda li scambia`() {
        val before = start.copy(bonus = Bonus.JAMMER, contents = mapOf(spots[0] to Content.SHIELD))
        val seen = openFurniture(before, spots[0])
        assertEquals(Bonus.JAMMER, seen.bonus)
        assertTrue(spots[0] in seen.openedSpots)
        assertEquals(Tuning.SWAP_SECONDS, seen.secondsNeeded(spots[0]))
        val swapped = openFurniture(seen, spots[0])
        assertEquals(Bonus.SHIELD, swapped.bonus)
        assertEquals(Content.JAMMER, swapped.contents[spots[0]])
        // Usato lo scudo, il disturbo radio si può ancora prendere.
        assertEquals(Bonus.JAMMER, openFurniture(swapped.copy(bonus = null), spots[0]).bonus)
    }

    @Test
    fun `lo scudo annulla una cattura e lascia il tempo di allontanarsi`() {
        val withRobot = room(16 to "..........R")
        val touching = start.copy(room = withRobot.copy(agent = Agent(withRobot.robots.single().x, 17f)), bonus = Bonus.SHIELD)
        assertTrue(touching.room.isAgentCaught)
        val saved = assertNotNull(touching.savedByBonus())
        assertNull(saved.bonus)
        assertFalse(saved.room.isAgentCaught)
        assertEquals(Tuning.SHIELD_ROBOT_OFF_SECONDS, saved.room.robots.single().offSeconds)
        assertNull(saved.savedByBonus())
    }

    @Test
    fun `il rampino riporta sull'ultima piattaforma, lo scudo non salva dalle cadute`() {
        val hole = room(17 to "========.....").copy(agent = Agent(7f, 17f))
        val fallen = generateSequence(hole) { it.step(GameInput(horizontal = 1)) }.first { it.hasAgentFallen }
        assertNull(start.copy(room = fallen, bonus = Bonus.SHIELD).savedByBonus())
        val saved = assertNotNull(start.copy(room = fallen, bonus = Bonus.GRAPPLE).savedByBonus())
        assertNull(saved.bonus)
        assertTrue(saved.room.agent.x in 7f..9f)
        assertEquals(17f, saved.room.agent.y)
        assertTrue(saved.room.after(30).agent.onGround)
    }

    @Test
    fun `il disturbo radio si usa lasciando il tasto, allontana l'Agente X e ritarda la prossima visita`() {
        val rival = Rival(rooms[1].spots.last(), doorX = 3f, action = RivalAction.RUNNING)
        val before = start.copy(bonus = Bonus.JAMMER, room = start.room.copy(rival = rival), rivalSeconds = mapOf(1 to 30f))
        val pressed = before.usePower(held)
        assertEquals(Bonus.JAMMER, pressed.bonus)
        val used = pressed.usePower(released)
        assertNull(used.bonus)
        assertEquals(RivalAction.LEAVING, used.room.rival?.action)
        assertEquals(90f, used.secondsToRival)
        assertEquals(before.energy, used.energy)
    }

    @Test
    fun `dove l'Agente X non arriva il disturbo radio non si spreca`() {
        val used = start.copy(bonus = Bonus.JAMMER, roomIndex = 0).usePower(held).usePower(released)
        assertEquals(Bonus.JAMMER, used.bonus)
        assertEquals(Notice.JAMMER_USELESS, used.notice)
    }

    @Test
    fun `tenendo premuto POWER si passa alla pistola senza usare niente, e poi si spara`() {
        val switched = (1..60).fold(start.copy(bonus = Bonus.JAMMER)) { now, _ -> now.usePower(held) }.usePower(released)
        assertEquals(Bonus.JAMMER, switched.bonus)
        assertNull(switched.readyBonus)
        assertEquals(start.energy, switched.energy)
        val shot = switched.usePower(held).usePower(released)
        assertEquals(0, shot.energy)
        assertEquals(Bonus.JAMMER, shot.bonus)
    }

    @Test
    fun `con un bonus automatico in mano POWER spara subito`() {
        assertEquals(0, start.copy(bonus = Bonus.SHIELD).usePower(held).energy)
    }

    @Test
    fun `lo scanner mostra tutti i mobili della stanza finché non si esce`() {
        val hidden = SpotId(1, start.room.map.spots.last { it.kind == Cell.FURNITURE })
        val before = start.copy(bonus = Bonus.SCANNER, contents = mapOf(hidden to Content.ALARM))
        assertNull(before.visibleContent(hidden))
        val used = before.usePower(held).usePower(released)
        assertNull(used.bonus)
        assertEquals(Notice.SCANNER_USED, used.notice)
        assertEquals(Content.ALARM, used.visibleContent(hidden))
        assertNull(used.visibleContent(hidden.copy(roomIndex = 0)))
    }

    @Test
    fun `il passe-partout sblocca subito il terminale davanti, altrove resta in mano`() {
        val terminals = spots.filter { it.spot.kind == Cell.TERMINAL }
        val atTerminal = start.room.agent.copy(x = terminals[0].spot.x, y = terminals[0].spot.floor, onGround = true)
        val before = start.copy(bonus = Bonus.PASS_KEY, room = start.room.copy(agent = atTerminal), lockedTerminals = setOf(terminals[0]))
        val used = before.usePower(held).usePower(released)
        assertNull(used.bonus)
        assertTrue(terminals[0] in used.unlockedTerminals && used.lockedTerminals.isEmpty())
        assertEquals(Tuning.ROBOT_STOP_SECONDS, used.room.robotStopSeconds)

        val last = before.copy(unlockedTerminals = terminals.drop(1).toSet()).usePower(held).usePower(released)
        assertEquals(Notice.ROOM_DONE, last.notice)
        for (useless in listOf(before.copy(unlockedTerminals = setOf(terminals[0])), start.copy(bonus = Bonus.PASS_KEY))) {
            val kept = useless.usePower(held).usePower(released)
            assertEquals(Bonus.PASS_KEY, kept.bonus)
            assertEquals(Notice.PASS_KEY_USELESS, kept.notice)
        }
    }
}
