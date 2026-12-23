package io.github.michelelopsdev.zeroagent.core

/** I comandi in un passo di gioco. Le direzioni valgono -1, 0 o 1: sinistra e su sono negative. */
data class GameInput(
    val horizontal: Int = 0,
    val vertical: Int = 0,
    val jump: Boolean = false,
    val search: Boolean = false,
    val power: Boolean = false,
)
