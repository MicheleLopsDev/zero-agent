package io.github.michelelopsdev.zeroagent.core

/**
 * Il robot elettrificato: non insegue, ma se qualcuno gli si avvicina davanti si ferma, si illumina e scarica.
 * Dopo resta scarico per un po', ed è il momento di scavalcarlo. In ronda, [Robot.seconds] dice quanto manca alla ricarica.
 */
internal fun Robot.patrolWithSparks(agent: Agent, isCalm: Boolean, pace: Float): Robot {
    val next = seconds + Game.STEP_SECONDS
    return when (mode) {
        RobotMode.WARNING -> if (next < Tuning.SPARK_CHARGE_SECONDS) copy(seconds = next) else copy(mode = RobotMode.FIRING, seconds = 0f)
        RobotMode.FIRING -> if (next < Tuning.SPARK_SECONDS) copy(seconds = next) else copy(mode = RobotMode.PATROL, seconds = Tuning.SPARK_REST_SECONDS)
        else -> when {
            seconds > 0f -> advance(pace).copy(seconds = (seconds - Game.STEP_SECONDS).coerceAtLeast(0f))
            !isCalm && sees(agent, Tuning.SPARK_SIGHT) -> copy(mode = RobotMode.WARNING)
            else -> advance(pace)
        }
    }
}
