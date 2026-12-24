package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs
import kotlinx.serialization.Serializable

enum class Phase {
    IN_ELEVATOR, PLAYING, CAUGHT, WON, TIME_OVER;

    val isOver get() = this == WON || this == TIME_OVER
}

enum class Notice {
    EXTRA_TIME, ALARM, NOTHING_FOUND, MAP_FOUND, BATTERY_FOUND, BATTERY_EMPTY, KEEP_STILL,
    SHIELD_FOUND, GRAPPLE_FOUND, JAMMER_FOUND, HANDS_FULL, SHIELD_USED, GRAPPLE_USED, JAMMER_USED, JAMMER_USELESS,
    SCANNER_FOUND, SCANNER_USED, LURE_FOUND, LURE_USED, LURE_USELESS, PASS_KEY_FOUND, PASS_KEY_USELESS,
    DECODER_FOUND, LIFT_REMOTE_FOUND,
    TERMINAL_UNLOCKED, ROOM_DONE, TERMINAL_LOCKED, RIVAL_NEAR, RIVAL_COMING, RUN_STARTED, DOOR_LOCKED, HINT_USED, CAUGHT, SHOCKED,
}

@Serializable
data class GameState(
    /** La posizione di ogni stanza nel bunker, nell'ordine delle stanze. */
    val places: List<RoomPlace>,
    val elevator: Elevator,
    /** La stanza in cui si è; in ascensore, l'ultima visitata. */
    val roomIndex: Int,
    val room: Room,
    val cipher: Cipher,
    /** Il livello, contato da 1. */
    val level: Int = 1,
    val phase: Phase = Phase.IN_ELEVATOR,
    val stepsLeft: Int = Tuning.GAME_SECONDS * Game.STEPS_PER_SECOND,
    val captures: Int = 0,
    /** Le tacche della batteria: doppia capriola, scatto e invisibilità ne usano una, un colpo della pistola EMP tutte. */
    val energy: Int = Tuning.START_ENERGY,
    /** A che punto è la ricarica della prossima tacca, da 0 a 1. */
    val recharge: Float = 0f,
    val batteriesFound: Int = 0,
    /** Da quanto si tiene premuto POWER; 0 se è lasciato. */
    val powerSeconds: Float = 0f,
    /** Il bonus in mano. */
    val bonus: Bonus? = null,
    /** Falso se, con un bonus da attivare in mano, si è scelto il potere personale. */
    val isBonusReady: Boolean = true,
    val upgrades: Set<Upgrade> = emptySet(),
    /** In ordine di visita. */
    val visitedRooms: Set<Int> = emptySet(),
    /** Le stanze in cui si sono sbloccati tutti i terminali insieme: i loro frammenti non si perdono più. */
    val finishedRooms: Set<Int> = emptySet(),
    /** Secondi già passati a cercare in ogni punto: se ci si interrompe, il progresso resta. */
    val searchSeconds: Map<SpotId, Float> = emptyMap(),
    /** Cosa resta nei mobili. */
    val contents: Map<SpotId, Content> = emptyMap(),
    val lamps: Set<SpotId> = emptySet(),
    val emptySpots: Set<SpotId> = emptySet(),
    /** I mobili aperti in cui è rimasto qualcosa: si vede che cosa. */
    val openedSpots: Set<SpotId> = emptySet(),
    val hasMap: Boolean = false,
    /** La stanza in cui si è usato lo scanner, finché non si esce. */
    val scannedRoom: Int? = null,
    /** Le stanze in cui si sa dove sono le trappole nascoste. */
    val foundTraps: Set<Int> = emptySet(),
    /** Il biglietto del livello, da quando si trova. */
    val note: Note? = null,
    /** I terminali sbloccati, dal primo all'ultimo. */
    val unlockedTerminals: Set<SpotId> = emptySet(),
    /** I terminali richiusi dal rivale: sbloccarli di nuovo richiede più tempo. */
    val lockedTerminals: Set<SpotId> = emptySet(),
    /** Quanto manca, stanza per stanza, all'arrivo del rivale. Scorre solo mentre si è lì. */
    val rivalSeconds: Map<Int, Float> = emptyMap(),
    /** Quante volte il rivale è comparso in questo livello. */
    val rivalVisits: Int = 0,
    val searching: Spot? = null,
    /** Finita una ricerca bisogna lasciare SEARCH prima di cominciarne un'altra. */
    val isSearchFinished: Boolean = false,
    val notice: Notice? = null,
    val noticeSeconds: Float = 0f,
    /** I secondi guadagnati o persi con l'ultimo avviso. */
    val timeChange: Int = 0,
    val pauseSeconds: Float = 0f,
    /** I secondi dati all'inizio come aiuto. */
    val extraSeconds: Int = 0,
    /** Decide l'ordine delle trappole del percorso finale. */
    val runSeed: Int = 0,
    /** Il percorso finale, da quando ci si entra. */
    val finalRun: FinalRun? = null,
) {
    /** Nel percorso finale conta il suo cronometro. */
    val secondsLeft: Int
        get() = secondsIn(finalRun?.stepsLeft ?: stepsLeft)

    private fun secondsIn(steps: Int) = (steps + Game.STEPS_PER_SECOND - 1) / Game.STEPS_PER_SECOND

    /** Vero se il tempo è finito nel percorso finale: si può ritentare quello, senza rifare il livello. */
    val isRunLost: Boolean
        get() = phase == Phase.TIME_OVER && finalRun != null

    val agentKind: AgentKind
        get() = room.agent.kind

    /** Un frammento per ogni terminale delle stanze finite. */
    val fragmentsFound: Int
        get() = unlockedTerminals.count { it.roomIndex in finishedRooms }

    /** Il cifrario si usa in ascensore, un anello per ogni frammento trovato. */
    val canTurnRing: Boolean
        get() = phase == Phase.IN_ELEVATOR && cipher.solvedRings < fragmentsFound

    val canAlignRing: Boolean
        get() = canTurnRing && secondsLeft > Tuning.HINT_SECONDS

    /** Il bonus che POWER userebbe adesso, al posto del potere personale. */
    val readyBonus: Bonus?
        get() = bonus?.takeIf { isBonusReady && !it.isAutomatic }

    /** I secondi avuti come aiuto non danno punti. Quelli avanzati nel percorso finale sì. */
    val score: Int
        get() = fragmentsFound * Tuning.POINTS_PER_FRAGMENT + if (phase == Phase.WON) (secondsIn(stepsLeft) - extraSeconds).coerceAtLeast(0) + secondsIn(finalRun?.stepsLeft ?: 0) else 0

    /** Quanto manca, da 0 a 1, alla fine della ricerca in corso. */
    val searchProgress: Float
        get() = searching?.let { SpotId(roomIndex, it) }?.let { (searchSeconds[it] ?: 0f) / secondsNeeded(it) } ?: 0f

    /** Il mobile, terminale o console che l'agente può usare da dove si trova. */
    val reachableSpot: Spot?
        get() = room.map.spots.find { it.isReachableBy(room.agent) && SpotId(roomIndex, it) !in emptySpots }

    /** Con la mappa si sa quali mobili contengono ancora qualcosa di utile. */
    fun isMarkedOnMap(id: SpotId): Boolean = hasMap && id in contents && contents[id] != Content.ALARM

    /** Cosa si vede in un mobile: tutto con lo scanner, altrimenti solo ciò che ci è rimasto dopo averlo aperto. */
    fun visibleContent(id: SpotId): Content? = contents[id].takeIf { id in openedSpots || scannedRoom == id.roomIndex }

    fun isVisible(trap: ElectricTrap): Boolean = !trap.isHidden || roomIndex in foundTraps

    internal fun secondsNeeded(id: SpotId): Float = when {
        id in openedSpots -> Tuning.SWAP_SECONDS
        id.spot.kind == Cell.FURNITURE -> Tuning.SEARCH_SECONDS
        finalRun != null -> Tuning.RUN_CONSOLE_SECONDS
        else -> {
            val seconds = if (id in lockedTerminals) Tuning.LOCKED_TERMINAL_SECONDS else Tuning.TERMINAL_SECONDS
            if (Upgrade.DECODER in upgrades) seconds * Tuning.DECODER_TIME_FACTOR else seconds
        }
    }

    /** Il montacarichi che SEARCH chiamerebbe adesso: dal bordo del suo pozzo o, con il telecomando, da ogni punto del piano. Mai dove c'è qualcosa da cercare. */
    val callableLift: Lift?
        get() = if (phase == Phase.PLAYING && reachableSpot == null) room.callableLift(isRemote = Upgrade.LIFT_REMOTE in upgrades) else null

    internal fun withNotice(notice: Notice, seconds: Float = Tuning.NOTICE_SECONDS) =
        copy(notice = notice, noticeSeconds = seconds, timeChange = 0)

    /** Cambia il cronometro in uso: quello del percorso finale o quello del livello. */
    internal fun withStepsLeft(steps: Int): GameState =
        if (finalRun != null) copy(finalRun = finalRun.copy(stepsLeft = steps)) else copy(stepsLeft = steps)

    internal fun withTimeChange(notice: Notice, seconds: Int): GameState {
        val before = finalRun?.stepsLeft ?: stepsLeft
        val steps = (before + seconds * Game.STEPS_PER_SECOND).coerceAtLeast(0)
        return withNotice(notice).withStepsLeft(steps).copy(timeChange = (steps - before) / Game.STEPS_PER_SECOND)
    }
}

fun Spot.isReachableBy(agent: Agent): Boolean =
    agent.onGround && agent.y == floor && abs(agent.x - x) <= Tuning.SEARCH_REACH
