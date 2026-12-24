package io.github.michelelopsdev.zeroagent.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AgentXTest {
    private val empty = room().withX(5f)
    private val jumpRight = GameInput(horizontal = 1, jump = true)
    private val power = GameInput(power = true)

    @Test
    fun `tenendo premuto JUMP scatta di 3 caselle in cima al salto, senza salire di più`() {
        val normal = jump(empty, hold = 1)
        val dash = jump(empty, hold = 60)
        assertEquals(normal.minOf { it.agent.y }, dash.minOf { it.agent.y }, 0.01f)
        val dashing = dash.filter { it.agent.isDashing }
        assertEquals(1, dashing.map { it.agent.y }.distinct().size)
        assertEquals(3f, dashing.last().agent.x - dashing.first().agent.x, 0.2f)
        assertTrue(dash.last().agent.x - normal.last().agent.x in 2f..4f)
    }

    @Test
    fun `senza batteria, senza direzione o al posto di Zero non c'è nessuno scatto`() {
        assertTrue(jump(empty, hold = 60, hasEnergy = false).none { it.agent.isDashing })
        assertTrue(jump(empty, hold = 60, input = GameInput(jump = true)).none { it.agent.isDashing })
        assertTrue(jump(room().copy(agent = Agent(5f, 17f)), hold = 60).none { it.agent.isDashing })
    }

    @Test
    fun `sotto un soffitto basso un tocco breve non fa scattare, tenere premuto sì`() {
        val low = room(13 to "=".repeat(30)).withX(5f)
        assertTrue(jump(low, hold = 10).none { it.agent.isDashing })
        assertTrue(jump(low, hold = 60).any { it.agent.isDashing })
    }

    @Test
    fun `un muro ferma lo scatto`() {
        val walled = room(*Array(16) { it + 1 to ".........#" }).withX(7f)
        val steps = jump(walled, hold = 60)
        assertTrue(steps.any { it.agent.isDashing })
        assertTrue(steps.all { it.agent.x < 10f })
        assertEquals(17f, steps.last().agent.y)
    }

    @Test
    fun `X non fa la doppia capriola e non arriva a un bordo alto un piano`() {
        val platform = room(13 to "..........=====").withX(9.5f)
        val steps = generateSequence(platform.step(jumpRight).after(12)) { it.step(jumpRight) }.take(60).toList()
        assertTrue(steps.none { it.agent.isHanging })
        assertTrue(steps.minOf { it.agent.y } > 14.6f)
    }

    @Test
    fun `X si aggrappa a un bordo più basso, senza scattare, e ci sale`() {
        val low = room(14 to "..........=====").withX(9.5f)
        val hanging = generateSequence(low) { it.step(jumpRight) }.take(120).first { it.agent.isHanging }
        val waiting = hanging.after(60, jumpRight)
        assertTrue(waiting.agent.isHanging && !waiting.agent.isDashing)
        assertEquals(14f, waiting.after(1, GameInput(vertical = -1)).after(60).agent.y)
    }

    @Test
    fun `lo scatto costa mezza tacca`() {
        val game = Game(List(2) { room(16 to "..M..T").map }, seed = 1, AgentKind.X)
        game.chooseRoom(0)
        while (game.state.phase != Phase.PLAYING) game.step(GameInput())
        val away = GameInput(horizontal = game.state.room.agent.facing, jump = true)
        repeat(60) { game.step(away) }
        assertEquals(Tuning.START_ENERGY - 1, game.state.energy)
        assertTrue(game.state.recharge in 0.5f..0.6f)
        assertEquals(AgentKind.X, game.state.agentKind)
    }

    @Test
    fun `da invisibile i robot la attraversano senza prenderla e dopo averla cercata tornano in ronda`() {
        val withRobot = room(16 to "..............R").withX(19f)
        val hidden = state(withRobot.after(45)).usePower(power).room
        assertEquals(RobotMode.CHASE, hidden.robots.single().mode)
        val steps = generateSequence(hidden) { it.step(GameInput()) }.take(420).toList()
        assertTrue(steps.none { it.isAgentCaught })
        assertTrue(steps.any { it.robots.single().box.overlaps(it.agent.box) })
        assertEquals(RobotMode.PATROL, steps.last().robots.single().mode)
    }

    @Test
    fun `con una tacca sola si aspetta che il robot passi oltre e si scappa dall'altra parte`() {
        val hidden = state(room(16 to "..............R").withX(19f).after(45)).copy(energy = 1).usePower(power).room
        val passed = generateSequence(hidden) { it.step(GameInput(), hasEnergy = false) }.first { it.robots.single().x > it.agent.x + 1.5f }
        assertTrue(passed.agent.isInvisible)
        val away = generateSequence(passed) { it.step(GameInput(horizontal = -1)) }.take(90).toList()
        assertTrue(away.none { it.isAgentCaught || it.robots.single().mode == RobotMode.WARNING })
    }

    @Test
    fun `l'invisibilità finisce appena si muove, salta o cerca, o premendo di nuovo POWER`() {
        val hidden = state(empty).usePower(power)
        assertTrue(hidden.room.after(60).agent.isInvisible)
        for (input in listOf(GameInput(horizontal = 1), GameInput(vertical = 1), GameInput(jump = true), GameInput(search = true))) {
            assertFalse(hidden.room.step(input).agent.isInvisible)
        }
        val visible = hidden.copy(powerSeconds = 0f).usePower(power)
        assertFalse(visible.room.agent.isInvisible)
        assertEquals(hidden.energy, visible.energy)
    }

    @Test
    fun `da invisibile usa una tacca ogni 5 secondi, senza ricaricarsi, finché la batteria finisce`() {
        val game = Game(List(2) { room(16 to "..M..T").map }, seed = 1, AgentKind.X)
        game.chooseRoom(0)
        while (game.state.phase != Phase.PLAYING) game.step(GameInput())
        game.step(power)
        for (energy in 3 downTo 0) {
            assertEquals(energy, game.state.energy)
            repeat(290) { game.step(GameInput()) }
            assertEquals(energy, game.state.energy)
            assertTrue(game.state.room.agent.isInvisible)
            repeat(11) { game.step(GameInput()) }
        }
        assertFalse(game.state.room.agent.isInvisible)
        assertEquals(0, game.state.energy)
    }

    @Test
    fun `in movimento non si diventa invisibili e la batteria non si consuma`() {
        val used = state(empty).usePower(GameInput(horizontal = 1, power = true))
        assertFalse(used.room.agent.isInvisible)
        assertEquals(Tuning.START_ENERGY, used.energy)
        assertEquals(Notice.KEEP_STILL, used.notice)
    }

    @Test
    fun `il rampino non cambia agente`() {
        assertEquals(AgentKind.X, empty.after(1).pullAgentUp().agent.kind)
    }

    private fun Room.withX(x: Float) = Agent(x, 17f, AgentKind.X).let { copy(agent = it, lastFooting = it) }

    private fun state(room: Room) =
        Game(listOf(room.map), seed = 1, AgentKind.X).state.copy(room = room, phase = Phase.PLAYING, visitedRooms = setOf(0))

    /** Un salto verso destra, con JUMP premuto per [hold] passi, fino all'atterraggio. */
    private fun jump(from: Room, hold: Int, hasEnergy: Boolean = true, input: GameInput = jumpRight): List<Room> {
        val steps = mutableListOf(from.step(input, hasEnergy))
        while (!steps.last().agent.onGround) steps += steps.last().step(input.copy(jump = steps.size < hold), hasEnergy)
        return steps
    }
}
