package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/** Con meno tempo di così l'agente si innervosisce: comincia prima ad agitarsi e si muove più in fretta. */
const val NERVOUS_SECONDS = 2 * 60
private const val SECONDS_BEFORE_WAITING = 4f
private const val NERVOUS_SECONDS_BEFORE_WAITING = 1.5f
private const val CALM_POSE_NANOS = 500_000_000L
private const val NERVOUS_POSE_NANOS = 170_000_000L

fun isWaiting(stillSeconds: Float, isNervous: Boolean): Boolean =
    stillSeconds >= if (isNervous) NERVOUS_SECONDS_BEFORE_WAITING else SECONDS_BEFORE_WAITING

/** Le due pose si alternano: è il piede che batte, o la mano sul vestito. */
fun List<ImageBitmap>.waitingAt(frameNanos: Long, isNervous: Boolean): ImageBitmap =
    this[(frameNanos / (if (isNervous) NERVOUS_POSE_NANOS else CALM_POSE_NANOS) % size).toInt()]

/** L'agente in ascensore, con il pad in mano. Sta con i piedi in basso, grande quanto lo spazio permette. */
@Composable
fun WaitingAgent(poses: List<ImageBitmap>, isNervous: Boolean, readFrame: () -> Long, modifier: Modifier = Modifier) {
    Box(
        modifier.drawBehind {
            // Ai lati del disegno c'è molto vuoto, che può uscire dallo spazio.
            val side = minOf(size.height, size.width * 1.5f).toInt()
            val topLeft = IntOffset(((size.width - side) / 2).toInt(), size.height.toInt() - side)
            drawImage(poses.waitingAt(readFrame(), isNervous), dstOffset = topLeft, dstSize = IntSize(side, side), filterQuality = FilterQuality.Medium)
        },
    )
}
