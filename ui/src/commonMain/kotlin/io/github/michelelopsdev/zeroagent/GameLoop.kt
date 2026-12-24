package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.GameInput
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.Phase

private const val STEP_NANOS = 1_000_000_000L / Game.STEPS_PER_SECOND

// Dopo una pausa lunga il tempo in eccesso si scarta, così il gioco non fa salti.
private const val MAX_STEPS_PER_FRAME = 5

/** Fa avanzare la partita a passi fissi, qualunque sia la velocità dello schermo. [onChange] riceve ogni cambiamento, uno alla volta. */
class GameLoop(private val game: Game, private val onChange: (before: GameState, now: GameState) -> Unit = { _, _ -> }) {
    private var lastFrameNanos: Long? = null
    private var pendingNanos = 0L

    /** Lo stato di un passo fa: con [blend] serve a disegnare le posizioni intermedie. */
    var previous: GameState = game.state
        private set
    val current: GameState get() = game.state

    /** Da quanto l'agente è fermo nella stanza, senza fare niente. */
    val stillSeconds: Float get() = stillSteps.toFloat() / Game.STEPS_PER_SECOND
    private var stillSteps = 0
    val blend: Float get() = pendingNanos.toFloat() / STEP_NANOS

    fun advanceTo(frameNanos: Long, readInput: () -> GameInput) {
        pendingNanos += frameNanos - (lastFrameNanos ?: frameNanos)
        pendingNanos = pendingNanos.coerceAtMost(STEP_NANOS * MAX_STEPS_PER_FRAME)
        lastFrameNanos = frameNanos
        while (pendingNanos >= STEP_NANOS) {
            pendingNanos -= STEP_NANOS
            previous = game.state
            change { game.step(readInput()) }
            stillSteps = if (isStill()) stillSteps + 1 else 0
        }
    }

    private fun isStill(): Boolean {
        val before = previous.room.agent
        val now = current.room.agent
        val isIdle = current.phase == Phase.PLAYING && current.searching == null && now.onGround && !now.isInvisible
        return isIdle && now.x == before.x && now.y == before.y && now.facing == before.facing
    }

    fun chooseRoom(roomIndex: Int) = change { game.chooseRoom(roomIndex) }
    fun turnRing(direction: Int) = change { game.turnRing(direction) }
    fun retryRun() = change { game.retryRun() }
    fun alignRing() = change { game.alignRing() }

    private inline fun change(action: () -> Unit) {
        val before = game.state
        action()
        onChange(before, game.state)
    }

    /** Da chiamare quando il gioco riparte dopo una pausa. */
    fun forgetTime() {
        lastFrameNanos = null
    }
}
