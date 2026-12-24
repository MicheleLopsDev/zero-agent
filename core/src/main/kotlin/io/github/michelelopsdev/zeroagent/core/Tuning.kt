package io.github.michelelopsdev.zeroagent.core

/**
 * Tutti i valori da ritoccare dopo le prove sul telefono (docs/18-bilanciamento.md).
 * Lunghezze in caselle, tempi in secondi, velocità in caselle al secondo.
 */
object Tuning {
    // Partita
    const val GAME_SECONDS = 6 * 60
    const val CAPTURE_PENALTY_SECONDS = 60
    const val CAPTURE_PAUSE_SECONDS = 1f
    const val NOTICE_SECONDS = 2f
    const val FRAGMENTS = 12
    const val POINTS_PER_FRAGMENT = 100

    // Dopo qualche sconfitta di fila si può riprovare con più tempo
    const val LOSSES_BEFORE_HELP = 3
    const val HELP_SECONDS = 5 * 60

    // Cosa c'è nei mobili. Il tempo è garantito in ogni stanza: senza trovarne un po' è difficile finire
    const val EXTRA_TIMES_PER_ROOM = 2
    const val EXTRA_TIME_SECONDS = 45
    const val BATTERIES_PER_ROOM = 2
    const val ALARM_SECONDS = 30

    // Cosa cambia da un livello all'altro
    val LEVELS = listOf(
        LevelRules(Supplies(batteries = 6, maps = 2, shields = 2, jammers = 2, alarms = 3)),
        LevelRules(Supplies(batteries = 4, maps = 1, shields = 1, jammers = 1, scanners = 2, alarms = 3), gameSeconds = 6 * 60 + 30),
        LevelRules(
            Supplies(batteries = 4, maps = 1, shields = 1, jammers = 1, scanners = 1, lures = 2, alarms = 2),
            gameSeconds = 6 * 60 + 30, startEnergy = 3, robotPace = 1.07f, ringPositions = 12, linesPerRing = 5,
        ),
        LevelRules(
            Supplies(batteries = 5, maps = 1, shields = 2, jammers = 1, scanners = 1, lures = 1, passKeys = 2, alarms = 2),
            gameSeconds = 6 * 60 + 30, startEnergy = 3, robotPace = 1.11f, ringPositions = 12, linesPerRing = 5,
        ),
    )

    // Ascensore, in piani al secondo. Il cronometro fermo vale per la modalità base.
    const val ELEVATOR_SPEED = 2.5f
    const val ELEVATOR_STOPS_CLOCK = true

    // Cifrario: 4 dischi con 3 anelli, un anello per frammento. Nei livelli avanzati posizioni e linee aumentano
    const val RING_POSITIONS = 8
    const val LINES_PER_RING = 3
    const val HINT_SECONDS = 60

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

    // Lo scatto in aria dell'Agente X, in cima al salto, e l'invisibilità
    const val DASH_DISTANCE = 3f
    const val DASH_SECONDS = 0.35f
    const val DASH_HOLD_SECONDS = 0.2f // un tocco breve non fa mai partire lo scatto
    const val INVISIBLE_SECONDS = 5f // per ogni tacca

    // Batteria, in tacche, e pistola EMP. La doppia capriola di Zero e lo scatto di X costano uguale
    const val AIR_MOVE_ENERGY = 0.5f
    const val MAX_ENERGY = 6
    const val START_ENERGY = 4
    const val BATTERY_ENERGY = 2

    // La batteria si ricarica da sola; ogni batteria trovata aggiunge metà della velocità iniziale
    const val RECHARGE_SECONDS = 20f
    const val BATTERY_RECHARGE_BOOST = 0.5f
    const val EMP_REACH = 8f
    const val EMP_SECONDS_PER_ENERGY = 2.5f // il colpo svuota la batteria
    const val SHOT_SECONDS = 0.15f

    // Tolleranze: con il touch il salto preciso è troppo difficile
    const val LEDGE_GRAB = 0.5f
    const val LATE_JUMP_SECONDS = 0.1f
    const val EARLY_JUMP_SECONDS = 0.12f

    // Ricerca
    const val SEARCH_SECONDS = 3f
    const val TERMINAL_SECONDS = 2f
    const val SEARCH_REACH = 0.9f

    // Terminale sbloccato: ferma i robot per un po'. Richiuso dal rivale, si riapre più lentamente
    const val ROBOT_STOP_SECONDS = 20f
    const val LOCKED_TERMINAL_SECONDS = 4f

    // Potenziamenti, uno per tipo in ogni livello. Con il decodificatore i terminali richiedono metà del tempo
    const val DECODER_TIME_FACTOR = 0.5f
    const val UPGRADE_NOTICE_SECONDS = 4f

    // Rivale. Arriva dopo un po' che si è in una stanza, se c'è un terminale sbloccato; mai nella prima
    const val RIVAL_FIRST_SECONDS = 90f
    const val RIVAL_NEXT_SECONDS = 30f
    const val RIVAL_WARNING_SECONDS = 10f

    /** Il rivale non arriva mai prima di così dopo uno sblocco, o il terminale sembrerebbe sprecato. */
    const val RIVAL_AFTER_UNLOCK_SECONDS = 5f
    const val RIVAL_ARRIVAL_SECONDS = 2f
    const val RIVAL_LOCK_SECONDS = 2f
    const val RIVAL_PATIENCE_SECONDS = 5f

    // Bonus. Tenendo premuto POWER si passa dal bonus al potere personale e viceversa
    const val SWITCH_POWER_SECONDS = 0.5f
    const val SWAP_SECONDS = 1f
    const val SHIELD_ROBOT_OFF_SECONDS = 4f
    const val GRAPPLE_SAFE_SECONDS = 1f
    const val JAMMER_SECONDS = 60f
    const val LURE_REACH = 5
    const val LURE_FLIGHT_SECONDS = 0.3f
    const val LURE_SECONDS = 6f

    // Il robot elettrificato: si illumina, scarica vicino e resta scarico
    const val SPARK_SIGHT = 3f
    const val SPARK_REACH = 2.5f
    const val SPARK_CHARGE_SECONDS = 0.6f
    const val SPARK_SECONDS = 0.2f
    const val SPARK_REST_SECONDS = 2f

    // Trappole elettriche: la scossa costa tempo e blocca, poi c'è il tempo di scendere dalla piastra
    const val TRAP_HEIGHT = 0.3f
    const val SHOCK_PENALTY_SECONDS = 15
    const val SHOCK_STUN_SECONDS = 0.5f
    const val SHOCK_SAFE_SECONDS = 2f

    // Stanza
    const val LIFT_SPEED = 4f
    const val ROBOT_SPEED = 2.5f
    const val ROBOT_SIGHT = 5f
    const val SENTINEL_TURN_SECONDS = 3f

    // Inseguimento: più veloce della ronda, più lento dell'agente
    const val ROBOT_CHASE_SPEED = 4.5f
    const val ROBOT_WARNING_SECONDS = 0.5f

    // Perso di vista l'agente, un robot lo cerca avanti e indietro, fino a questa distanza
    const val ROBOT_SEARCH_REACH = 3f
    const val ROBOT_SEARCH_SECONDS = 5f
    const val ROBOT_CALM_SECONDS = 2f

    // Il robot con il raggio: cammina, carica e spara
    const val BEAM_REACH = 6f
    const val BEAM_PAUSE_SECONDS = 3f
    const val BEAM_CHARGE_SECONDS = 1f
    const val BEAM_SECONDS = 0.15f // si deve poter saltare anche nei corridoi bassi

    // Percorso finale (docs/29-percorso-finale.md). Il cronometro è solo suo; ogni errore toglie tempo e riporta all'ultimo punto di ripresa
    const val RUN_SECONDS = 2 * 60
    const val RUN_PENALTY_SECONDS = 10
    const val RUN_SAFE_SECONDS = 2f // appena ripartiti niente può colpire
    const val RUN_CONSOLE_SECONDS = 4.5f
    const val RUN_NOTICE_SECONDS = 3f

    // Le trappole: si accendono davanti all'agente, a questa distanza, e avvisano sempre
    const val TRAP_NEAREST = 1.5f
    const val TRAP_FARTHEST = 9f
    const val TRAP_WARNING_SECONDS = 0.8f
    const val TRAP_FIRST_SECONDS = 1f
    const val TRAP_ROBOT_SECONDS = 5f
    const val TRAPDOOR_SECONDS = 2f

    // Una riga per stanza: le trappole aumentano
    val RUN_ROOMS = listOf(
        RunRules(trapSeconds = 2.5f, trapsAtOnce = 1),
        RunRules(trapSeconds = 2f, trapsAtOnce = 2),
        RunRules(trapSeconds = 1.6f, trapsAtOnce = 2),
    )
}

/** Quanto spesso il rivale accende una trappola in una stanza del percorso finale, e quante ce ne possono essere insieme. */
class RunRules(val trapSeconds: Float, val trapsAtOnce: Int)

/** Quante cose di ogni tipo ci sono nei mobili di un livello, oltre al tempo, a un rampino e ai due potenziamenti. */
class Supplies(
    val batteries: Int,
    val maps: Int,
    val shields: Int,
    val jammers: Int,
    val alarms: Int,
    val scanners: Int = 0,
    val lures: Int = 0,
    val passKeys: Int = 0,
)

/** Le regole di un livello. [robotPace] moltiplica le velocità dei robot. */
class LevelRules(
    val supplies: Supplies,
    val gameSeconds: Int = Tuning.GAME_SECONDS,
    val startEnergy: Int = Tuning.START_ENERGY,
    val robotPace: Float = 1f,
    val ringPositions: Int = Tuning.RING_POSITIONS,
    val linesPerRing: Int = Tuning.LINES_PER_RING,
)
