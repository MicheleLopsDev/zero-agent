package io.github.michelelopsdev.zeroagent

import androidx.compose.ui.graphics.ImageBitmap
import io.github.michelelopsdev.zeroagent.resources.Res
import org.jetbrains.compose.resources.decodeToImageBitmap

/** I disegni del gioco. Ogni immagine misura 200x200 unità, con i piedi alla riga 192 e al centro. */
class Sprites(
    val idle: ImageBitmap,
    val run: List<ImageBitmap>,
    val jump: ImageBitmap,
    val roll: ImageBitmap,
    val search: List<ImageBitmap>,
    val hang: ImageBitmap,
    val climb: ImageBitmap,
    val shoot: ImageBitmap,
    val rivalRun: List<ImageBitmap>,
    val rivalLock: List<ImageBitmap>,
    val robot: ImageBitmap,
    val terminal: ImageBitmap,
    val furniture: List<ImageBitmap>,
) {
    companion object {
        const val SIZE = 200f
        const val FEET = 192f

        suspend fun load() = Sprites(
            idle = image("agent_idle"),
            run = (1..8).map { image("agent_run_$it") },
            jump = image("agent_jump"),
            roll = image("agent_roll"),
            search = (1..2).map { image("agent_search_$it") },
            hang = image("agent_hang"),
            climb = image("agent_climb"),
            shoot = image("agent_shoot"),
            rivalRun = (1..8).map { image("rival_run_$it") },
            rivalLock = (1..2).map { image("rival_lock_$it") },
            robot = image("robot"),
            terminal = image("terminal"),
            furniture = listOf("cabinet", "books", "safe", "tapes").map { image("furniture_$it") },
        )

        // I byte del file, e non `imageResource`: quella ridimensiona i disegni in base allo schermo.
        private suspend fun image(name: String): ImageBitmap =
            Res.readBytes("drawable/$name.webp").decodeToImageBitmap().withSmoothEdges()
    }
}
