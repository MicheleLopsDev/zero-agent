package io.github.michelelopsdev.zeroagent.core

import kotlin.math.abs
import kotlinx.serialization.Serializable

private const val STOP_DISTANCE = 1.2f

enum class RivalAction { ARRIVING, RUNNING, LOCKING, LEAVING }

/**
 * Il rivale: l'agente con cui non si gioca. Esce da una porta di servizio sullo stesso piano del [terminal] sbloccato, lo richiude e se ne va.
 * Se l'agente resta davanti al terminale non può farlo: aspetta un po' e rinuncia.
 */
@Serializable
data class Rival(
    val terminal: Spot,
    val doorX: Float,
    val action: RivalAction = RivalAction.ARRIVING,
    val x: Float = doorX,
    /** Da quanto si apre la porta o si richiude il terminale. */
    val seconds: Float = 0f,
    val waitedSeconds: Float = 0f,
    val hasLocked: Boolean = false,
) {
    /** Si ferma un passo prima del terminale, così si vede anche se l'agente è lì davanti. */
    private val stopX: Float
        get() = if (doorX > terminal.x) terminal.x + STOP_DISTANCE else terminal.x - STOP_DISTANCE

    val facing: Int
        get() = if ((terminal.x > doorX) == (action != RivalAction.LEAVING)) 1 else -1

    /** Null quando è uscita. */
    internal fun step(isTerminalGuarded: Boolean): Rival? = when (action) {
        RivalAction.ARRIVING -> wait(Tuning.RIVAL_ARRIVAL_SECONDS) { copy(action = RivalAction.RUNNING, seconds = 0f) }
        RivalAction.RUNNING -> run(stopX) { copy(action = RivalAction.LOCKING) }
        RivalAction.LOCKING -> if (isTerminalGuarded) waitForAgent() else lock()
        RivalAction.LEAVING -> run(doorX) { null }
    }

    /** Rinuncia. Se la porta di servizio non si è ancora aperta, non compare nemmeno. */
    internal fun leave(): Rival? = if (action == RivalAction.ARRIVING) null else copy(action = RivalAction.LEAVING)

    private fun lock() = wait(Tuning.RIVAL_LOCK_SECONDS) { copy(action = RivalAction.LEAVING, hasLocked = true) }

    private fun waitForAgent(): Rival {
        val waited = waitedSeconds + Game.STEP_SECONDS
        return copy(waitedSeconds = waited, action = if (waited < Tuning.RIVAL_PATIENCE_SECONDS) action else RivalAction.LEAVING)
    }

    private fun wait(duration: Float, next: () -> Rival): Rival {
        val passed = seconds + Game.STEP_SECONDS
        return if (passed < duration) copy(seconds = passed) else next()
    }

    private fun run(targetX: Float, next: Rival.() -> Rival?): Rival? {
        val distance = Tuning.RUN_SPEED * Game.STEP_SECONDS
        return if (abs(targetX - x) <= distance) copy(x = targetX).next() else copy(x = x + facing * distance)
    }
}
