package io.github.michelelopsdev.zeroagent.core

import kotlin.math.sqrt

private const val GRAVITY = 8 * Tuning.JUMP_HEIGHT / (Tuning.JUMP_SECONDS * Tuning.JUMP_SECONDS)
private const val JUMP_SPEED = GRAVITY * Tuning.JUMP_SECONDS / 2

/** Oltre questa velocità la caduta sta finendo: chi preme JUMP vuole saltare di nuovo appena atterrato. */
private const val LAST_SECOND_JUMP_SPEED = JUMP_SPEED - GRAVITY * Tuning.EARLY_JUMP_SECONDS

/** Corsa, salti, caduta e bordi, per un passo di gioco. */
internal fun Room.moveAgent(input: GameInput, hasEnergy: Boolean): Room = copy(agent = movedAgent(input, hasEnergy))

private fun Room.movedAgent(input: GameInput, hasEnergy: Boolean): Agent {
    val ready = agent.withTimers(input)
    if (ready.isDashing) return ready.dash(this)
    val ledge = ready.ledge ?: return ready.run(input).jump(hasEnergy).moveSideways(this).moveVertically(this)
        .hangIfPossible(input, this).dashIfPossible(input, hasEnergy, before = agent)
    return ready.hang(input, ledge)
}

private fun Agent.withTimers(input: GameInput): Agent = copy(
    secondsSinceGround = if (onGround) 0f else secondsSinceGround + Game.STEP_SECONDS,
    secondsSinceJumpPress = if (input.jump && !jumpHeld) 0f else secondsSinceJumpPress + Game.STEP_SECONDS,
    jumpHeld = input.jump,
    jumpHeldSeconds = if (input.jump) jumpHeldSeconds + Game.STEP_SECONDS else 0f,
)

private fun Agent.run(input: GameInput): Agent {
    val wanted = input.horizontal * Tuning.RUN_SPEED
    val change = Tuning.AIR_ACCELERATION * Game.STEP_SECONDS
    val velocity = if (onGround) wanted else velocityX + (wanted - velocityX).coerceIn(-change, change)
    return copy(velocityX = velocity, facing = if (input.horizontal != 0) input.horizontal else facing)
}

private fun Agent.jump(hasEnergy: Boolean): Agent {
    val wantsToJump = secondsSinceJumpPress <= Tuning.EARLY_JUMP_SECONDS
    val canJump = onGround || secondsSinceGround <= Tuning.LATE_JUMP_SECONDS
    return when {
        wantsToJump && canJump -> takeOff()
        canJumpAgain && hasEnergy && secondsSinceJumpPress == 0f -> jumpAgain()
        else -> this
    }
}

private val Agent.canJumpAgain: Boolean
    get() = kind == AgentKind.ZERO && !hasUsedAirMove && velocityY < LAST_SECOND_JUMP_SPEED

internal fun Agent.takeOff() = copy(
    velocityY = -JUMP_SPEED,
    onGround = false,
    secondsSinceGround = Agent.NEVER,
    secondsSinceJumpPress = Agent.NEVER,
)

/** La doppia capriola: SECOND_JUMP_HEIGHT caselle più in alto di dove si sarebbe arrivati, in qualsiasi momento si prema. */
private fun Agent.jumpAgain(): Agent {
    val upwards = velocityY.coerceAtMost(0f)
    return takeOff().copy(
        velocityY = -sqrt(upwards * upwards + 2 * GRAVITY * Tuning.SECOND_JUMP_HEIGHT),
        hasUsedAirMove = true,
    )
}

private fun Agent.moveSideways(room: Room): Agent {
    if (velocityX == 0f) return this
    val nextX = x + velocityX * Game.STEP_SECONDS
    if (!room.isBlocked(Agent.boxAt(nextX, y))) return copy(x = nextX)
    if (onGround) return copy(velocityX = 0f)
    return grabLedge(room, nextX) ?: this
}

/** Salva un salto quasi giusto: se il bordo è appena sopra i piedi, l'agente ci sale. Chi cammina nel vuoto invece cade. */
private fun Agent.grabLedge(room: Room, nextX: Float): Agent? {
    if (!hasJumped) return null
    val feet = Box(nextX - Agent.HALF_WIDTH, y - Tuning.LEDGE_GRAB, nextX + Agent.HALF_WIDTH, y)
    val ledge = room.topOfObstacle(feet) ?: return null
    val isReachable = ledge >= y - Tuning.LEDGE_GRAB && !room.isBlocked(Agent.boxAt(nextX, ledge))
    return if (isReachable) copy(x = nextX, y = ledge, velocityY = 0f).landed() else null
}

private fun Agent.moveVertically(room: Room): Agent {
    val velocity = (velocityY + GRAVITY * Game.STEP_SECONDS).coerceAtMost(Tuning.MAX_FALL_SPEED)
    val nextY = y + velocity * Game.STEP_SECONDS
    val obstacle = room.topOfObstacle(Agent.boxAt(x, nextY))
    return when {
        obstacle == null -> copy(y = nextY, velocityY = velocity, onGround = false)
        velocity > 0f -> copy(y = obstacle, velocityY = 0f).landed()
        else -> copy(velocityY = 0f)
    }
}

internal fun Agent.landed() = copy(onGround = true, hasUsedAirMove = false, dashSeconds = 0f, releasedLedge = null)
