package io.github.michelelopsdev.zeroagent.core

/**
 * Tutti i valori da ritoccare dopo le prove sul telefono (docs/18-bilanciamento.md).
 * Lunghezze in caselle, tempi in secondi, velocità in caselle al secondo.
 */
object Tuning {
    // Partita
    const val GAME_SECONDS = 20 * 60
    const val CAPTURE_PENALTY_SECONDS = 60
    const val CAPTURE_PAUSE_SECONDS = 1f
    const val NOTICE_SECONDS = 2f
    const val FRAGMENTS = 12
    val FRAGMENTS_PER_ROOM = 1..3
    const val POINTS_PER_FRAGMENT = 100

    // Tempo trovato e perso nei mobili. Contando tutto, una partita non supera mai MAX_GAME_SECONDS.
    const val MAX_GAME_SECONDS = 25 * 60
    const val EXTRA_TIMES = 6
    const val EXTRA_TIME_SECONDS = 60
    const val ALARMS = 4
    const val ALARM_SECONDS = 30

    // Ascensore, in piani al secondo. Il cronometro fermo vale per la modalità base.
    const val ELEVATOR_SPEED = 2.5f
    const val ELEVATOR_STOPS_CLOCK = true

    // Agente
    const val RUN_SPEED = 6f
    const val AIR_ACCELERATION = 25f
    const val JUMP_HEIGHT = 2.2f
    const val JUMP_SECONDS = 0.7f
    const val MAX_FALL_SPEED = 18f

    // La doppia capriola alza il salto; i bordi si afferrano con le mani, HANG_HEIGHT sopra i piedi
    const val SECOND_JUMP_HEIGHT = 1f
    const val HANG_HEIGHT = 1.3f
    const val CLIMB_SECONDS = 0.8f

    // Batteria, in tacche, e pistola EMP
    const val MAX_ENERGY = 6
    const val START_ENERGY = 4
    const val BATTERIES = 6
    const val BATTERY_ENERGY = 2
    const val EMP_REACH = 8f
    const val EMP_SECONDS = 5f
    const val SHOT_SECONDS = 0.15f

    // Tolleranze: con il touch il salto preciso è troppo difficile
    const val LEDGE_GRAB = 0.5f
    const val LATE_JUMP_SECONDS = 0.1f
    const val EARLY_JUMP_SECONDS = 0.12f

    // Ricerca
    const val SEARCH_SECONDS = 3f
    const val TERMINAL_SECONDS = 2f
    const val SEARCH_REACH = 0.9f

    // Terminale sbloccato: ferma i robot per un po'. Richiuso dall'Agente X, si riapre più lentamente
    const val ROBOT_STOP_SECONDS = 20f
    const val LOCKED_TERMINAL_SECONDS = 4f

    // Agente X. Può comparire dalla terza stanza visitata, quando si sblocca un terminale
    const val RIVAL_FIRST_ROOM = 3
    const val RIVAL_CHANCE = 0.5f
    const val RIVAL_ARRIVAL_SECONDS = 2f
    const val RIVAL_LOCK_SECONDS = 2f
    const val RIVAL_PATIENCE_SECONDS = 5f

    // Stanza
    const val LIFT_SPEED = 4f
    const val ROBOT_SPEED = 2.5f
    const val ROBOT_SIGHT = 5f

    // Inseguimento: più veloce della ronda, più lento dell'agente
    const val ROBOT_CHASE_SPEED = 4.5f
    const val ROBOT_WARNING_SECONDS = 0.5f
    const val ROBOT_MEMORY_SECONDS = 1.5f
    const val ROBOT_CALM_SECONDS = 2f
}
