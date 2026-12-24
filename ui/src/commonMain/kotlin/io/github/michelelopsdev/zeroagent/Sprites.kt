package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.graphics.ImageBitmap
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.resources.Res
import org.jetbrains.compose.resources.decodeToImageBitmap

/** Le pose che hanno tutti e due gli agenti. [wait] sono quelle di chi si annoia, [pad] quelle in ascensore. */
class AgentSprites(
    val idle: ImageBitmap,
    val run: List<ImageBitmap>,
    val jump: ImageBitmap,
    val hang: ImageBitmap,
    val climb: ImageBitmap,
    val search: List<ImageBitmap>,
    val wait: List<ImageBitmap>,
    val pad: List<ImageBitmap>,
)

/** I disegni del gioco. Ogni immagine misura 200x200 unità, con i piedi alla riga 192 e al centro. */
class Sprites(
    private val zero: AgentSprites,
    private val x: AgentSprites,
    val roll: ImageBitmap,
    val shoot: ImageBitmap,
    val dash: ImageBitmap,
    val robot: ImageBitmap,
    val sentinel: ImageBitmap,
    val terminal: ImageBitmap,
    val furniture: List<ImageBitmap>,
) {
    fun of(kind: AgentKind) = if (kind == AgentKind.ZERO) zero else x

    companion object {
        const val SIZE = 200f
        const val FEET = 192f

        suspend fun load() = Sprites(
            zero = agent("zero"),
            x = agent("x"),
            roll = image("zero_roll"),
            shoot = image("zero_shoot"),
            dash = image("x_dash"),
            robot = image("robot"),
            sentinel = image("sentinel"),
            terminal = image("terminal"),
            furniture = listOf("cabinet", "books", "safe", "tapes").map { image("furniture_$it") },
        )

        private suspend fun agent(name: String) = AgentSprites(
            idle = image("${name}_idle"),
            run = (1..8).map { image("${name}_run_$it") },
            jump = image("${name}_jump"),
            hang = image("${name}_hang"),
            climb = image("${name}_climb"),
            search = (1..2).map { image("${name}_search_$it") },
            wait = (1..2).map { image("${name}_wait_$it") },
            pad = (1..2).map { image("${name}_pad_$it") },
        )

        // I byte del file, e non `imageResource`: quella ridimensiona i disegni in base allo schermo.
        private suspend fun image(name: String): ImageBitmap =
            Res.readBytes("drawable/$name.webp").decodeToImageBitmap().withSmoothEdges()
    }
}
