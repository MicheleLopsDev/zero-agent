package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RoomSimulationTest {

    @Test
    fun `la corsa copre 6 caselle al secondo e si ferma subito`() {
        val room = room().after(60, GameInput(horizontal = 1))
        assertEquals(7.5f, room.agent.x, 0.01f)
        assertEquals(room.agent.x, room.after(10).agent.x)
    }

    @Test
    fun `il salto sale poco più di 2 caselle e dura circa 0,7 secondi`() {
        val heights = generateSequence(room().step(GameInput(jump = true))) { it.step(GameInput(jump = true)) }
            .takeWhile { !it.agent.onGround }.map { 17f - it.agent.y }.toList()
        assertTrue(heights.max() in 2.05f..2.3f, "altezza ${heights.max()}")
        assertTrue(heights.size in 40..43, "durata ${heights.size} passi")
    }

    @Test
    fun `tenendo premuto JUMP si salta una volta sola`() {
        val landed = room().after(50, GameInput(jump = true))
        assertTrue(landed.agent.onGround)
        assertTrue(landed.after(10, GameInput(jump = true)).agent.onGround)
    }

    @Test
    fun `un salto premuto appena prima di atterrare vale lo stesso`() {
        val falling = room().after(1, GameInput(jump = true)).after(37)
        assertFalse(falling.agent.onGround)
        assertTrue(falling.after(1, GameInput(jump = true)).after(10).agent.y < 17f)
    }

    @Test
    fun `chi cammina su un vuoto stretto cade, chi lo salta passa`() {
        val edge = room(13 to "=====.=====").copy(agent = Agent(x = 4f, y = 13f))
        val walking = generateSequence(edge) { it.step(GameInput(horizontal = 1)) }.take(120)
        assertTrue(walking.any { it.agent.y > 16f } && walking.none { it.agent.isHanging })
        val jumping = generateSequence(edge) { it.step(GameInput(horizontal = 1, jump = true)) }.take(50)
        assertTrue(jumping.none { it.agent.y > 13f } && jumping.last().agent.x > 8f)
    }

    @Test
    fun `si salta anche un attimo dopo aver lasciato il bordo`() {
        val room = room(6 to "====.").copy(agent = Agent(x = 4.5f, y = 6f))
        val offLedge = generateSequence(room) { it.step(GameInput(horizontal = 1)) }.first { !it.agent.onGround }
        val jumped = offLedge.after(2, GameInput(horizontal = 1)).step(GameInput(horizontal = 1, jump = true))
        assertTrue(jumped.agent.velocityY < 0f)
    }

    @Test
    fun `il bordo salva un salto quasi giusto`() {
        val room = room(14 to "....====").copy(agent = Agent(x = 4.6f, y = 14.3f, velocityX = 6f, velocityY = 3f, onGround = false, secondsSinceGround = Agent.NEVER))
        val saved = room.after(12, GameInput(horizontal = 1))
        assertEquals(14f, saved.agent.y)
        assertTrue(saved.agent.onGround)
    }

    @Test
    fun `da qualsiasi altezza si atterra esattamente sulla piattaforma`() {
        for (step in 0..200) {
            val falling = room().copy(agent = Agent(x = 5f, y = 10f + step * 0.0137f, onGround = false))
            assertEquals(17f, falling.after(90).agent.y)
        }
    }

    @Test
    fun `una parete ferma la corsa`() {
        val room = room().copy(openSides = emptySet())
        assertEquals(1.3f, room.after(60, GameInput(horizontal = -1)).agent.x, 0.11f)
    }

    @Test
    fun `il montacarichi porta l'agente alla fermata successiva`() {
        val room = room(9 to "...eee", 16 to "...EEE").copy(agent = Agent(x = 5f, y = 16f))
        val riding = room.step(GameInput(vertical = -1))
        assertTrue(riding.currentLift!!.isMoving)
        val arrived = riding.after(120)
        assertEquals(9f, arrived.agent.y)
        assertFalse(arrived.currentLift!!.isMoving)
    }

    @Test
    fun `il robot resta sulla sua piattaforma e torna indietro ai bordi`() {
        val positions = generateSequence(room(5 to "..R....", 6 to ".=======")) { it.step(GameInput()) }
            .take(600).map { it.robots.single().x }.toList()
        assertEquals(2.5f, positions.min(), 0.01f)
        assertEquals(8.5f, positions.max(), 0.01f)
    }

    @Test
    fun `un robot non vede oltre un muro`() {
        val room = room(15 to "............#", 16 to "..........R.#", 17 to "=".repeat(30))
        val robot = room.robots.single()
        assertTrue(robot.sees(room.agent.copy(x = robot.x + 1f)))
        assertFalse(robot.sees(room.agent.copy(x = robot.x + 3f)))
    }

    @Test
    fun `il contatto con un robot è una cattura, saltarlo no`() {
        val room = room(16 to "..........R", 17 to "=".repeat(30))
        val robot = room.robots.single()
        assertTrue(room.copy(agent = Agent(x = robot.x + 0.5f, y = 17f)).isAgentCaught)
        assertFalse(room.copy(agent = Agent(x = robot.x, y = 15.5f, onGround = false)).isAgentCaught)
    }

    @Test
    fun `chi cade nel vuoto è catturato`() {
        val room = room(17 to "...").copy(agent = Agent(x = 6f, y = 10f, onGround = false))
        assertTrue(room.after(120).isAgentCaught)
    }
}

internal fun Room.after(steps: Int, input: GameInput = GameInput()): Room =
    (1..steps).fold(this) { room, _ -> room.step(input) }

/** Una stanza vuota con il pavimento alla riga 17; [rows] sostituisce l'inizio di alcune righe, dopo la parete. */
internal fun room(vararg rows: Pair<Int, String>): Room {
    val plan = List(RoomPlan.ROWS) { row ->
        val edge = if (row == 15 || row == 16) 'D' else '#'
        val fill = if (row == 0) '#' else if (row == 17) '=' else '.'
        val content = rows.toMap()[row]?.padEnd(RoomPlan.COLUMNS - 2, '.') ?: fill.toString().repeat(RoomPlan.COLUMNS - 2)
        "$edge$content$edge"
    }
    val map = RoomMap(RoomPlan.parse("prova", plan))
    return Room(map, Side.entries.toSet(), map.agentAt(Side.LEFT))
}
