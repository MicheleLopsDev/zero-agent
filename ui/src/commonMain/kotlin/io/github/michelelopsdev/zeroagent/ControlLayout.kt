package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.geometry.Offset
import io.github.michelelopsdev.zeroagent.core.RoomPlan

/** Un comando tondo, in pixel. */
data class ButtonArea(val center: Offset, val radius: Float) {
    fun contains(position: Offset, margin: Float): Boolean = (position - center).getDistance() <= radius * margin
}

/** Le scelte del giocatore. Le posizioni vanno da 0 a 1, così valgono anche su uno schermo di altra misura. */
data class ControlSettings(
    val hasStick: Boolean = false,
    val positions: Map<GameButton, Offset> = emptyMap(),
)

/** Dove stanno i comandi su uno schermo di [width] per [height] pixel. [unit] sono i pixel di un dp. */
data class ControlLayout(val width: Float, val height: Float, val unit: Float, val settings: ControlSettings) {
    // Sugli schermi lunghi i tasti stanno in colonna di fianco alla stanza, senza coprirla.
    private val isLong = width - height * RoomPlan.COLUMNS / RoomPlan.ROWS >= COLUMN_SPACE * unit
    private val power =
        if (isLong) Offset(width - 56 * unit, height - 268 * unit) else Offset(width - 144 * unit, height - 104 * unit)

    // Lontani dal bordo in basso: lì il pollice sta scomodo e partono i gesti di Android.
    private val initial = mapOf(
        GameButton.STICK to ButtonArea(Offset(88 * unit, height - 120 * unit), 62 * unit),
        GameButton.JUMP to ButtonArea(Offset(width - 56 * unit, height - 104 * unit), 38 * unit),
        GameButton.SEARCH to ButtonArea(Offset(width - 56 * unit, height - 188 * unit), 34 * unit),
        GameButton.POWER to ButtonArea(power, 34 * unit),
    )

    val areas: Map<GameButton, ButtonArea> = initial
        .filterKeys { it != GameButton.STICK || settings.hasStick }
        .mapValues { (button, area) ->
            val position = settings.positions[button] ?: return@mapValues area
            area.copy(center = insideScreen(Offset(position.x * width, position.y * height), area.radius))
        }

    /** Il pulsante più vicino, anche se il dito è un po' fuori dal cerchio. */
    fun buttonAt(finger: Offset): GameButton? = (areas - GameButton.STICK)
        .filterValues { it.contains(finger, TOUCH_MARGIN) }
        .minByOrNull { (_, area) -> (finger - area.center).getDistance() }?.key

    /** Un dito appena appoggiato muove l'agente se tocca lo stick oppure, senza stick, la metà sinistra dello schermo. */
    fun startMove(finger: Long, position: Offset): MoveTouch? {
        if (buttonAt(position) != null) return null
        val stick = areas[GameButton.STICK]
        return when {
            stick == null && position.x < width / 2 -> MoveTouch(finger, position, FREE_REACH * unit, isOriginFixed = false)
            stick != null && stick.contains(position, TOUCH_MARGIN) ->
                MoveTouch(finger, stick.center, stick.radius, isOriginFixed = true).follow(position)
            else -> null
        }
    }

    /** Le scelte dopo aver trascinato [button] di [drag] pixel. */
    fun move(button: GameButton, drag: Offset): ControlSettings {
        val area = areas.getValue(button)
        val center = insideScreen(area.center + drag, area.radius)
        return settings.copy(positions = settings.positions + (button to Offset(center.x / width, center.y / height)))
    }

    private fun insideScreen(center: Offset, radius: Float) = Offset(
        center.x.coerceAtMost(width - radius).coerceAtLeast(radius),
        center.y.coerceAtMost(height - radius).coerceAtLeast(radius),
    )

    private companion object {
        const val TOUCH_MARGIN = 1.3f
        const val FREE_REACH = 20f
        const val COLUMN_SPACE = 100f
    }
}
