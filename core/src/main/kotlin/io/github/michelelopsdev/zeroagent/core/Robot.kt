package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs
import kotlinx.serialization.Serializable

enum class RobotKind {
    /** Va avanti e indietro. */
    PATROL,

    /** Resta ferma al suo posto e si gira. */
    SENTINEL,

    /** Va avanti e indietro e ogni tanto si ferma a emettere un raggio. Non insegue nessuno. */
    BEAMER,

    /** Elettrificato: va avanti e indietro e scarica a corta distanza su chi si avvicina. */
    SPARKER,
}

/** Il tratto di piattaforma che un robot percorre. [y] è l'altezza dei cingoli, [start] il posto da cui parte. */
@Serializable
data class Patrol(val y: Float, val from: Float, val to: Float, val start: Float, val kind: RobotKind = RobotKind.PATROL)

enum class RobotMode { PATROL, WARNING, CHASE, FIRING }

/** Un robot in ronda. Se vede l'agente avvisa, poi lo insegue senza mai lasciare la sua piattaforma. */
@Serializable
data class Robot(
    val patrol: Patrol,
    val x: Float = patrol.start,
    val facing: Int = 1,
    val mode: RobotMode = RobotMode.PATROL,
    /** Da quanto avvisa oppure, durante l'inseguimento, da quanto non vede più l'agente. Per una sentinella di guardia, da quanto non si gira; per un robot con il raggio, da quanto cammina o spara; per uno elettrificato in ronda, quanto manca alla ricarica. */
    val seconds: Float = 0f,
    val lastSeenX: Float = x,
    /** Per quanto resta spento, colpito dalla pistola EMP o respinto dallo scudo. */
    val offSeconds: Float = 0f,
) {
    val box: Box
        get() = Box(x - HALF_WIDTH, patrol.y - HEIGHT, x + HALF_WIDTH, patrol.y)

    val isOff: Boolean
        get() = offSeconds > 0f

    /** Il raggio, mentre è acceso: davanti al robot, fino alla fine della piattaforma. Null se è spento. */
    val beam: Box?
        get() {
            if (mode != RobotMode.FIRING || isOff) return null
            val end = beamEnd
            return Box(minOf(x, end), patrol.y - BEAM_HEIGHT - BEAM_HALF, maxOf(x, end), patrol.y - BEAM_HEIGHT + BEAM_HALF)
        }

    /** Fin dove arriva il raggio, o la scarica di un robot elettrificato. */
    val beamEnd: Float
        get() = (x + facing * if (patrol.kind == RobotKind.SPARKER) Tuning.SPARK_REACH else Tuning.BEAM_REACH).coerceIn(patrol.from - 0.5f, patrol.to + 0.5f)

    /** [pace] moltiplica le velocità: cresce con il livello. */
    internal fun step(agent: Agent, isCalm: Boolean, pace: Float): Robot = when {
        isOff -> copy(offSeconds = (offSeconds - Game.STEP_SECONDS).coerceAtLeast(0f))
        patrol.kind == RobotKind.BEAMER -> patrolWithBeam(pace)
        patrol.kind == RobotKind.SPARKER -> patrolWithSparks(agent, isCalm, pace)
        mode == RobotMode.PATROL ->
            if (!isCalm && sees(agent)) copy(mode = RobotMode.WARNING, seconds = 0f, lastSeenX = agent.x) else if (patrol.kind == RobotKind.SENTINEL) keepWatch(pace) else advance(pace)
        mode == RobotMode.WARNING -> {
            val warned = seconds + Game.STEP_SECONDS
            if (warned < Tuning.ROBOT_WARNING_SECONDS) copy(seconds = warned) else copy(mode = RobotMode.CHASE, seconds = 0f)
        }
        else -> chase(agent, pace)
    }

    /** Attirato da un'esca lascia perdere tutto il resto, la raggiunge e ci resta accanto. */
    internal fun goTo(lureX: Float, pace: Float): Robot {
        if (isOff) return copy(offSeconds = (offSeconds - Game.STEP_SECONDS).coerceAtLeast(0f))
        val distance = Tuning.ROBOT_CHASE_SPEED * pace * Game.STEP_SECONDS
        val step = (lureX.coerceIn(patrol.from, patrol.to) - x).coerceIn(-distance, distance)
        return calmed().copy(x = x + step, facing = if (step == 0f) facing else if (step > 0f) 1 else -1)
    }

    /** Cammina, si ferma a caricare, spara e riparte: sempre con gli stessi tempi, per poterli imparare. */
    private fun patrolWithBeam(pace: Float): Robot {
        val next = seconds + Game.STEP_SECONDS
        return when (mode) {
            RobotMode.WARNING -> if (next < Tuning.BEAM_CHARGE_SECONDS) copy(seconds = next) else copy(mode = RobotMode.FIRING, seconds = 0f)
            RobotMode.FIRING -> if (next < Tuning.BEAM_SECONDS) copy(seconds = next) else calmed()
            else -> if (next < Tuning.BEAM_PAUSE_SECONDS) advance(pace).copy(seconds = next) else copy(mode = RobotMode.WARNING, seconds = 0f)
        }
    }

    fun turnedOff(seconds: Float) = calmed().copy(offSeconds = seconds)

    /** Spento finché una trappola non lo sveglia. */
    internal fun asleep() = turnedOff(ASLEEP_SECONDS)

    fun calmed() = copy(mode = RobotMode.PATROL, seconds = 0f)

    internal fun advance(pace: Float): Robot {
        val next = x + Tuning.ROBOT_SPEED * pace * Game.STEP_SECONDS * facing
        return when {
            next > patrol.to -> copy(x = patrol.to, facing = -1)
            next < patrol.from -> copy(x = patrol.from, facing = 1)
            else -> copy(x = next)
        }
    }

    /** Dopo un inseguimento la sentinella torna al suo posto; lì si gira a intervalli. */
    private fun keepWatch(pace: Float): Robot {
        val distance = Tuning.ROBOT_SPEED * pace * Game.STEP_SECONDS
        val watched = seconds + Game.STEP_SECONDS
        return when {
            x != patrol.start -> copy(x = x + (patrol.start - x).coerceIn(-distance, distance), facing = if (patrol.start > x) 1 else -1)
            watched < Tuning.SENTINEL_TURN_SECONDS -> copy(seconds = watched)
            else -> copy(facing = -facing, seconds = 0f)
        }
    }

    /** Corre verso l'ultimo punto in cui ha visto l'agente. */
    private fun chase(agent: Agent, pace: Float): Robot {
        val isSeen = sees(agent)
        val unseen = if (isSeen) 0f else seconds + Game.STEP_SECONDS
        if (unseen >= Tuning.ROBOT_MEMORY_SECONDS) return calmed()
        val target = (if (isSeen) agent.x else lastSeenX).coerceIn(patrol.from, patrol.to)
        val distance = Tuning.ROBOT_CHASE_SPEED * pace * Game.STEP_SECONDS
        return copy(x = x + (target - x).coerceIn(-distance, distance), seconds = unseen, lastSeenX = target)
    }

    /** Vede solo davanti a sé e lungo il suo tratto, che finisce dove c'è un muro. */
    fun sees(agent: Agent, reach: Float = Tuning.ROBOT_SIGHT): Boolean {
        val ahead = (agent.x - x) * facing
        val isOnPatrol = agent.x in patrol.from - 0.5f..patrol.to + 0.5f
        return !agent.isHanging && !agent.isInvisible && isOnPatrol && ahead in 0f..reach && abs(agent.y - patrol.y) < 1f
    }

    companion object {
        /** Più di quanto possa durare una partita. */
        private const val ASLEEP_SECONDS = 1_000_000f

        const val HALF_WIDTH = 0.4f
        const val HEIGHT = 0.9f

        /** L'altezza del raggio dal pavimento: così bassa da poterlo saltare anche sotto un soffitto alto 3 caselle. */
        const val BEAM_HEIGHT = 0.3f
        internal const val BEAM_HALF = 0.08f
    }
}
