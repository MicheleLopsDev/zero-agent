package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.geometry.Offset

/** Un pulsante tondo, in pixel. */
data class ButtonArea(val center: Offset, val radius: Float)

/**
 * Dove stanno i pulsanti su uno schermo di [width] per [height] pixel. [unit] sono i pixel di un dp.
 * Le posizioni scelte dal giocatore vanno da 0 a 1, così valgono anche su uno schermo di altra misura.
 */
data class ButtonLayout(val width: Float, val height: Float, val unit: Float) {
    // Lontani dal bordo in basso: lì il pollice sta scomodo e partono i gesti di Android.
    private val initial = mapOf(
        GameButton.LEFT to area(x = 48f, fromBottom = 110f, radius = 30f),
        GameButton.RIGHT to area(x = 118f, fromBottom = 110f, radius = 30f),
        GameButton.DOWN to area(x = 48f, fromBottom = 180f, radius = 30f),
        GameButton.UP to area(x = 48f, fromBottom = 250f, radius = 30f),
        GameButton.JUMP to area(x = width / unit - 56f, fromBottom = 104f, radius = 38f),
        GameButton.SEARCH to area(x = width / unit - 56f, fromBottom = 188f, radius = 34f),
    )

    fun areas(chosen: Map<GameButton, Offset>): Map<GameButton, ButtonArea> = initial.mapValues { (button, area) ->
        val position = chosen[button] ?: return@mapValues area
        area.copy(center = insideScreen(Offset(position.x * width, position.y * height), area.radius))
    }

    /** Le posizioni scelte dopo aver trascinato [button] di [drag] pixel. */
    fun move(chosen: Map<GameButton, Offset>, button: GameButton, drag: Offset): Map<GameButton, Offset> {
        val area = areas(chosen).getValue(button)
        val center = insideScreen(area.center + drag, area.radius)
        return chosen + (button to Offset(center.x / width, center.y / height))
    }

    private fun area(x: Float, fromBottom: Float, radius: Float) =
        ButtonArea(Offset(x * unit, height - fromBottom * unit), radius * unit)

    private fun insideScreen(center: Offset, radius: Float) = Offset(
        center.x.coerceAtMost(width - radius).coerceAtLeast(radius),
        center.y.coerceAtMost(height - radius).coerceAtLeast(radius),
    )
}
