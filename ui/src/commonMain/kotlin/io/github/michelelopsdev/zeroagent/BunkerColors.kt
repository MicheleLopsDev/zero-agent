package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.graphics.Color
import io.github.michelelopsdev.zeroagent.core.AgentKind

/** I colori della bozza grafica (docs/09-grafica-interfaccia-e-audio.md). */
/** Rosso per Zero, blu per X: come i loro vestiti. */
fun agentColor(kind: AgentKind): Color = if (kind == AgentKind.ZERO) BunkerColors.Alarm else BunkerColors.AgentX

object BunkerColors {
    val Background = Color(0xFF070F1E)
    val Outline = Color(0xFF050B16)
    val Wall = Color(0xFF0D1C33)
    val Rock = Color(0xFF16335A)
    val Steel = Color(0xFF20497C)
    val PlatformTop = Color(0xFF2F68A3)
    val Platform = Color(0xFF5A96CC)
    val Paper = Color(0xFFD5E3EF)
    val Label = Color(0xFF9DB6CC)
    val AgentX = Color(0xFF4AA3F2)
    val Locked = Color(0xFF7D8288)
    val Amber = Color(0xFFEEB04A)
    val Light = Color(0xFFFFC65C)
    val Alarm = Color(0xFFE2382E)
    val Speech = Color(0xFFFDF8EC)
    val Electric = Color(0xFFC9A6FF)
}
