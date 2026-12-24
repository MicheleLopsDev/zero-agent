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

/** Il posto di un robot sulla pianta, con il tratto di piattaforma senza montacarichi. [y] è l'altezza dei cingoli, [start] il posto da cui parte. */
@Serializable
data class Patrol(val y: Float, val from: Float, val to: Float, val start: Float, val kind: RobotKind = RobotKind.PATROL)

/** Il pavimento che un robot può percorrere adesso, alto [y]: cambia quando un montacarichi arriva o se ne va. */
@Serializable
data class Floor(val y: Float, val from: Float, val to: Float) {
    operator fun contains(x: Float): Boolean = x in from - 0.5f..to + 0.5f
}

enum class RobotMode { PATROL, WARNING, CHASE, SEARCH, FIRING }

/** Un robot in ronda. Se vede l'agente avvisa, lo insegue e, se lo perde, lo cerca lì intorno. */
@Serializable
data class Robot(
    val patrol: Patrol,
    val x: Float = patrol.start,
    val floor: Floor = Floor(patrol.y, patrol.from, patrol.to),
    val facing: Int = 1,
    val mode: RobotMode = RobotMode.PATROL,
    /** Da quanto avvisa oppure cerca l'agente. Per una sentinella di guardia, da quanto non si gira; per un robot con il raggio, da quanto cammina o spara; per uno elettrificato in ronda, quanto manca alla ricarica. */
    val seconds: Float = 0f,
    val lastSeenX: Float = x,
    /** Per quanto resta spento, colpito dalla pistola EMP o respinto dallo scudo. */
    val offSeconds: Float = 0f,
) {
    val box: Box
        get() = Box(x - HALF_WIDTH, floor.y - HEIGHT, x + HALF_WIDTH, floor.y)

    val isOff: Boolean
        get() = offSeconds > 0f

    /** Il raggio, mentre è acceso: davanti al robot, fino alla fine della piattaforma. Null se è spento. */
    val beam: Box?
        get() {
            if (mode != RobotMode.FIRING || isOff) return null
            val end = beamEnd
            return Box(minOf(x, end), floor.y - BEAM_HEIGHT - BEAM_HALF, maxOf(x, end), floor.y - BEAM_HEIGHT + BEAM_HALF)
        }

    /** Fin dove arriva il raggio, o la scarica di un robot elettrificato. */
    val beamEnd: Float
        get() = (x + facing * if (patrol.kind == RobotKind.SPARKER) Tuning.SPARK_REACH else Tuning.BEAM_REACH).coerceIn(floor.from - 0.5f, floor.to + 0.5f)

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
        mode == RobotMode.CHASE -> chase(agent, pace)
        else -> search(agent, pace)
    }

    /** Attirato da un'esca lascia perdere tutto il resto, la raggiunge e ci resta accanto. */
    internal fun goTo(lureX: Float, pace: Float): Robot {
        if (isOff) return copy(offSeconds = (offSeconds - Game.STEP_SECONDS).coerceAtLeast(0f))
        val distance = Tuning.ROBOT_CHASE_SPEED * pace * Game.STEP_SECONDS
        val step = (lureX.coerceIn(floor.from, floor.to) - x).coerceIn(-distance, distance)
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

    /** Avanti e indietro tra [from] e [to]. Se il pavimento si è accorciato rientra camminando. */
    internal fun advance(pace: Float, from: Float = floor.from, to: Float = floor.to): Robot {
        val direction = if (x >= to) -1 else if (x <= from) 1 else facing
        val next = x + Tuning.ROBOT_SPEED * pace * Game.STEP_SECONDS * direction
        return copy(x = next.coerceIn(minOf(from, x), maxOf(to, x)), facing = direction)
    }

    /** Dopo un inseguimento la sentinella torna al suo posto; lì si gira a intervalli. Portata su un altro piano, va avanti e indietro. */
    private fun keepWatch(pace: Float): Robot {
        if (floor.y != patrol.y) return advance(pace)
        val post = patrol.start.coerceIn(floor.from, floor.to)
        val distance = Tuning.ROBOT_SPEED * pace * Game.STEP_SECONDS
        val watched = seconds + Game.STEP_SECONDS
        return when {
            x != post -> copy(x = x + (post - x).coerceIn(-distance, distance), facing = if (post > x) 1 else -1)
            watched < Tuning.SENTINEL_TURN_SECONDS -> copy(seconds = watched)
            else -> copy(facing = -facing, seconds = 0f)
        }
    }

    /** Corre verso l'ultimo punto in cui ha visto l'agente; se lì non lo vede, comincia a cercarlo. */
    private fun chase(agent: Agent, pace: Float): Robot {
        val target = (if (sees(agent)) agent.x else lastSeenX).coerceIn(floor.from, floor.to)
        if (x == target && !sees(agent)) return copy(mode = RobotMode.SEARCH, seconds = 0f)
        val distance = Tuning.ROBOT_CHASE_SPEED * pace * Game.STEP_SECONDS
        return copy(x = x + (target - x).coerceIn(-distance, distance), lastSeenX = target)
    }

    /** Va avanti e indietro intorno all'ultimo punto in cui ha visto l'agente, poi torna in ronda. */
    private fun search(agent: Agent, pace: Float): Robot {
        val searched = seconds + Game.STEP_SECONDS
        val from = (lastSeenX - Tuning.ROBOT_SEARCH_REACH).coerceIn(floor.from, floor.to)
        val to = (lastSeenX + Tuning.ROBOT_SEARCH_REACH).coerceIn(floor.from, floor.to)
        return when {
            sees(agent) -> copy(mode = RobotMode.WARNING, seconds = 0f, lastSeenX = agent.x)
            searched >= Tuning.ROBOT_SEARCH_SECONDS -> calmed()
            else -> advance(pace, from, to).copy(seconds = searched)
        }
    }

    /** Vede solo davanti a sé e lungo il suo pavimento, che finisce dove c'è un muro. */
    fun sees(agent: Agent, reach: Float = Tuning.ROBOT_SIGHT): Boolean {
        val ahead = (agent.x - x) * facing
        return !agent.isHanging && !agent.isInvisible && agent.x in floor && ahead in 0f..reach && abs(agent.y - floor.y) < 1f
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
