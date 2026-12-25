package io.github.michelelopsdev.zeroagent.core

import kotlin.math.roundToInt
import kotlin.random.Random
import kotlinx.serialization.Serializable

/**
 * Il cifrario: 4 dischi con 3 anelli, da ruotare finché le linee continuano dalla cornice al centro.
 * Gli anelli si allineano uno alla volta, disco dopo disco e dall'esterno verso l'interno.
 */
@Serializable
data class Cipher(
    /** Per ogni anello, le posizioni in cui le linee attraversano il suo bordo esterno. */
    val borders: List<List<Int>>,
    /** Di quanti scatti è girato ogni anello: è a posto quando ha fatto solo giri interi. */
    val turns: List<Int>,
    val solvedRings: Int = 0,
    /** Gli scatti di un giro intero. */
    val positions: Int = Tuning.RING_POSITIONS,
) {
    val isSolved: Boolean
        get() = solvedRings == turns.size

    /** Il disco su cui si lavora; alla fine resta l'ultimo. */
    val disk: Int
        get() = (solvedRings / RINGS_PER_DISK).coerceAtMost(DISKS - 1)

    internal fun turn(direction: Int): Cipher {
        val turned = copy(turns = turns.mapIndexed { ring, turn -> if (ring == solvedRings) turn + direction else turn })
        val isAligned = turned.turns[solvedRings] % positions == 0
        return if (isAligned) turned.copy(solvedRings = solvedRings + 1) else turned
    }

    /** Il suggerimento: porta l'anello al suo posto per la via più breve. */
    internal fun align(): Cipher {
        val fullTurns = (turns[solvedRings].toFloat() / positions).roundToInt()
        val aligned = turns.mapIndexed { ring, turn -> if (ring == solvedRings) fullTurns * positions else turn }
        return copy(turns = aligned, solvedRings = solvedRings + 1)
    }

    companion object {
        const val RINGS_PER_DISK = 3
        const val DISKS = Tuning.FRAGMENTS / RINGS_PER_DISK
    }
}

/** All'inizio nessun anello è al suo posto. Le linee non dividono mai il giro in parti uguali: la soluzione è una sola. */
internal fun createCipher(random: Random, positions: Int = Tuning.RING_POSITIONS, lines: Int = Tuning.LINES_PER_RING) = Cipher(
    borders = List(Tuning.FRAGMENTS) { (0 until positions).shuffled(random).take(lines).sorted() },
    turns = List(Tuning.FRAGMENTS) { random.nextInt(1, positions) },
    positions = positions,
)
