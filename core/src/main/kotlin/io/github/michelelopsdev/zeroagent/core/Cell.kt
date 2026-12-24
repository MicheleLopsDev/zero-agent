package io.github.michelelopsdev.zeroagent.core

/** Una casella della pianta, con il simbolo usato in docs/13-stanze-dell-mvp.md e docs/22, docs/23 e docs/28. */
enum class Cell(val symbol: Char) {
    EMPTY('.'),
    WALL('#'),
    PLATFORM('='),
    LIFT_START('E'),
    LIFT_STOP('e'),
    FURNITURE('M'),
    TERMINAL('T'),
    ROBOT('R'),
    SENTINEL('S'),
    BEAMER('L'),
    SPARKER('F'),
    TRAP('Z'),
    HIDDEN_TRAP('z'),
    DOOR('D'),
    CONSOLE('X');

    val isLift: Boolean
        get() = this == LIFT_START || this == LIFT_STOP

    companion object {
        fun fromSymbol(symbol: Char): Cell? = entries.find { it.symbol == symbol }
    }
}
