package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.core.Agent
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.Notice
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.data.PageMusic
import io.github.michelelopsdev.zeroagent.core.Robot
import io.github.michelelopsdev.zeroagent.core.RobotKind
import io.github.michelelopsdev.zeroagent.core.RobotMode
import io.github.michelelopsdev.zeroagent.core.Room
import io.github.michelelopsdev.zeroagent.core.SpotId
import io.github.michelelopsdev.zeroagent.core.TrapKind
import kotlin.math.abs
import kotlin.math.floor

/** Un passo ogni mezzo giro della corsa disegnata. */
private const val STEPS_PER_CELL = RUN_POSES_PER_CELL / 4
private const val SEARCH_TICKS_PER_SECOND = 4

/** Chi scende di pochissimo, per esempio da un montacarichi, non fa rumore. */
private const val QUIET_FALL_SPEED = 4f

/** I raggi ai piani lontani non si sentono: sarebbero un disturbo continuo. */
private const val BEAM_HEARING = 2.5f
private val TIME_WARNINGS = listOf(5 * 60, 60)
private const val LAST_SECONDS = 10

private val ZERO_MUSIC = listOf(Music.ZERO_1, Music.ZERO_2, Music.ZERO_3, Music.ZERO_4)
private val X_MUSIC = listOf(Music.X_1, Music.X_2, Music.X_3, Music.X_4)

private fun levelMusic(agentKind: AgentKind, level: Int): Music = (if (agentKind == AgentKind.ZERO) ZERO_MUSIC else X_MUSIC)[level - 1]

private fun hurryMusic(agentKind: AgentKind): Music = if (agentKind == AgentKind.ZERO) Music.ZERO_HURRY else Music.X_HURRY

/** La musica giusta per il momento, o null se ci vuole silenzio. */
fun musicFor(agentKind: AgentKind, level: Int, phase: Phase, secondsLeft: Int, isIntroVisible: Boolean, isPaused: Boolean, story: PageMusic? = null): Music? = when {
    story == PageMusic.SILENCE -> null
    story == PageMusic.CALM -> Music.TITLE
    story == PageMusic.TENSE -> hurryMusic(agentKind)
    story == PageMusic.CREDITS -> Music.CREDITS
    isIntroVisible -> Music.TITLE
    isPaused || phase.isOver -> null
    phase == Phase.IN_ELEVATOR -> Music.ELEVATOR
    secondsLeft < NERVOUS_SECONDS -> hurryMusic(agentKind)
    else -> levelMusic(agentKind, level)
}

/** Da quante caselle si sente ronzare una trappola visibile. */
private const val TRAP_HEARING = 4f

/** Gli effetti di ciò che è cambiato tra due momenti vicini della stessa partita. */
fun playChanges(before: GameState, now: GameState, play: (Sound) -> Unit) {
    if (now.phase != before.phase) phaseSound(before, now)?.let(play)
    if (now.notice != null && now.noticeSeconds > before.noticeSeconds) noticeSound(now.notice!!)?.let(play)
    if (before.elevator.destination == null && now.elevator.destination != null) play(Sound.ELEVATOR)
    playClock(before.secondsLeft, now.secondsLeft, play)
    playCipher(before, now, play)
    if (before.phase == Phase.PLAYING && now.phase == Phase.PLAYING) {
        playAgent(before.room.agent, now.room.agent, play)
        playRoom(before.room, now.room, play)
        if (now.isNearTrap && !before.isNearTrap) play(Sound.CRACKLE)
        if (now.searching != null && now.searchTicks != before.searchTicks) play(Sound.SEARCH)
    }
}

private fun phaseSound(before: GameState, now: GameState): Sound? = when (now.phase) {
    Phase.WON -> Sound.WON
    Phase.TIME_OVER -> Sound.LOST
    Phase.CAUGHT -> if (now.room.hasAgentFallen) Sound.FALL else Sound.CAUGHT
    Phase.IN_ELEVATOR -> Sound.DOOR
    Phase.PLAYING -> if (before.phase == Phase.IN_ELEVATOR) Sound.DOOR else null
}

private fun noticeSound(notice: Notice): Sound? = when (notice) {
    Notice.EXTRA_TIME, Notice.MAP_FOUND, Notice.BATTERY_FOUND, Notice.SHIELD_FOUND, Notice.GRAPPLE_FOUND, Notice.JAMMER_FOUND, Notice.HANDS_FULL,
    Notice.SCANNER_FOUND, Notice.LURE_FOUND, Notice.PASS_KEY_FOUND, Notice.DECODER_FOUND, Notice.LIFT_REMOTE_FOUND -> Sound.FOUND
    Notice.NOTHING_FOUND -> Sound.NOTHING
    Notice.ALARM -> Sound.ALARM
    Notice.SHIELD_USED, Notice.GRAPPLE_USED, Notice.JAMMER_USED, Notice.SCANNER_USED, Notice.LURE_USED -> Sound.BONUS
    Notice.BATTERY_EMPTY, Notice.KEEP_STILL, Notice.JAMMER_USELESS, Notice.LURE_USELESS, Notice.PASS_KEY_USELESS, Notice.DOOR_LOCKED -> Sound.DENIED
    Notice.SHOCKED -> Sound.SHOCK
    Notice.TERMINAL_UNLOCKED -> Sound.UNLOCKED
    Notice.ROOM_DONE -> Sound.ROOM_DONE
    Notice.TERMINAL_LOCKED -> Sound.LOCKED
    Notice.RIVAL_NEAR, Notice.RIVAL_COMING, Notice.RUN_STARTED -> Sound.RIVAL
    // Li dicono già la cattura e l'anello che va a posto.
    Notice.CAUGHT, Notice.HINT_USED -> null
}

private fun playClock(before: Int, now: Int, play: (Sound) -> Unit) {
    if (now >= before) return
    if (TIME_WARNINGS.any { it in now until before }) play(Sound.TIME_WARNING)
    if (now in 1..LAST_SECONDS) play(Sound.HEARTBEAT)
}

private fun playCipher(before: GameState, now: GameState, play: (Sound) -> Unit) {
    when {
        now.cipher == before.cipher -> return
        now.cipher.isSolved -> play(Sound.CIPHER_SOLVED)
        now.cipher.solvedRings > before.cipher.solvedRings -> play(Sound.RING_SOLVED)
        else -> play(Sound.RING_TURN)
    }
}

private fun playAgent(before: Agent, now: Agent, play: (Sound) -> Unit) {
    when {
        now.hasUsedAirMove && !before.hasUsedAirMove -> play(if (now.isDashing) Sound.DASH else Sound.SOMERSAULT)
        // Solo un salto spinge verso l'alto.
        now.velocityY < 0f && now.velocityY < before.velocityY -> play(Sound.JUMP)
        now.isHanging && !before.isHanging -> play(Sound.GRAB)
        now.onGround && !before.onGround -> if (before.velocityY > QUIET_FALL_SPEED) play(Sound.LAND)
        now.onGround && now.footfalls != before.footfalls -> play(Sound.STEP)
    }
    if (now.isInvisible && !before.isInvisible) play(Sound.VANISH)
}

private fun playRoom(before: Room, now: Room, play: (Sound) -> Unit) {
    if (now.shot != null && before.shot == null) play(Sound.EMP)
    if (now.map === before.map && now.lifts.indices.any { now.lifts[it].isMoving && !before.lifts[it].isMoving }) play(Sound.LIFT)
    playTraps(before, now, play)
    // Nel percorso finale, passando da una stanza all'altra, i robot cambiano.
    if (now.map !== before.map) return
    for (index in now.robots.indices) {
        if (now.robots[index].mode != before.robots[index].mode) robotSound(now.robots[index], now.agent)?.let(play)
    }
}

/** Una leva all'avviso, poi il rumore della trappola che scatta. */
private fun playTraps(before: Room, now: Room, play: (Sound) -> Unit) {
    for (trap in now.traps) {
        val old = before.traps.find { it.index == trap.index }
        val kind = now.map.traps[trap.index].kind
        when {
            old == null -> play(if (kind == TrapKind.BEAM) Sound.BEAM_CHARGE else Sound.LEVER)
            old.isWarning && !trap.isWarning -> play(
                when (kind) {
                    TrapKind.ROBOT -> Sound.ROBOT_ALERT
                    TrapKind.TRAPDOOR -> Sound.TRAPDOOR
                    TrapKind.BEAM -> Sound.BEAM
                },
            )
        }
    }
}

private fun robotSound(robot: Robot, agent: Agent): Sound? {
    val isFarBeam = robot.patrol.kind == RobotKind.BEAMER && abs(robot.floor.y - agent.y) > BEAM_HEARING
    return when (robot.mode) {
        RobotMode.WARNING -> when (robot.patrol.kind) {
            RobotKind.BEAMER -> Sound.BEAM_CHARGE
            RobotKind.SPARKER -> Sound.CRACKLE
            else -> Sound.ROBOT_ALERT
        }
        RobotMode.FIRING -> if (robot.patrol.kind == RobotKind.SPARKER) Sound.SPARK else Sound.BEAM
        RobotMode.PATROL, RobotMode.CHASE, RobotMode.SEARCH -> null
    }.takeUnless { isFarBeam }
}

private val GameState.isNearTrap: Boolean
    get() = room.map.electricTraps.any { isVisible(it) && it.floor == room.agent.y && abs(it.column + it.length / 2f - room.agent.x) < TRAP_HEARING }

private val Agent.footfalls: Int
    get() = floor(x * STEPS_PER_CELL).toInt()

private val GameState.searchTicks: Int
    get() = searching?.let { ((searchSeconds[SpotId(roomIndex, it)] ?: 0f) * SEARCH_TICKS_PER_SECOND).toInt() } ?: 0
