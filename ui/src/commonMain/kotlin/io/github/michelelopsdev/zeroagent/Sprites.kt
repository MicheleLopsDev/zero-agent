package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.graphics.ImageBitmap
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.resources.Res
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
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

        private val poses = listOf("idle", "jump", "hang", "climb") + numbered("run", 8) + numbered("search", 2) + numbered("wait", 2) + numbered("pad", 2)
        private val furniture = listOf("cabinet", "books", "safe", "tapes").map { "furniture_$it" }

        /** Tutti i disegni insieme: nel browser, uno alla volta, ognuno aspetterebbe la risposta del sito. */
        suspend fun load(): Sprites = coroutineScope {
            val names = listOf("zero", "x").flatMap { agent -> poses.map { "${agent}_$it" } } +
                listOf("zero_roll", "zero_shoot", "x_dash", "robot", "sentinel", "terminal") + furniture
            val images = names.map { async { it to image(it) } }.awaitAll().toMap()
            Sprites(
                zero = agent("zero", images),
                x = agent("x", images),
                roll = images.getValue("zero_roll"),
                shoot = images.getValue("zero_shoot"),
                dash = images.getValue("x_dash"),
                robot = images.getValue("robot"),
                sentinel = images.getValue("sentinel"),
                terminal = images.getValue("terminal"),
                furniture = furniture.map(images::getValue),
            )
        }

        private fun agent(name: String, images: Map<String, ImageBitmap>): AgentSprites {
            fun pose(pose: String) = images.getValue("${name}_$pose")
            return AgentSprites(
                idle = pose("idle"),
                run = numbered("run", 8).map(::pose),
                jump = pose("jump"),
                hang = pose("hang"),
                climb = pose("climb"),
                search = numbered("search", 2).map(::pose),
                wait = numbered("wait", 2).map(::pose),
                pad = numbered("pad", 2).map(::pose),
            )
        }

        private fun numbered(pose: String, count: Int) = (1..count).map { "${pose}_$it" }

        // I byte del file, e non `imageResource`: quella ridimensiona i disegni in base allo schermo.
        private suspend fun image(name: String): ImageBitmap =
            Res.readBytes("drawable/$name.webp").decodeToImageBitmap().withSmoothEdges()
    }
}
