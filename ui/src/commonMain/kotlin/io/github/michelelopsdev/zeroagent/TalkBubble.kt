package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.data.Line

private val TAIL = 9.dp

/** Dove punta la coda di un fumetto. */
enum class TailSide { TOP_START, TOP_END, BOTTOM }

/** Un fumetto, con il bordo del colore di chi parla. */
@Composable
fun Bubble(line: Line, tail: TailSide, modifier: Modifier = Modifier, size: TextUnit = 14.sp) {
    val shape = remember(tail) { BubbleShape(tail) }
    val isAtTop = tail != TailSide.BOTTOM
    GameText(
        line.text,
        modifier.background(BunkerColors.Speech, shape).border(2.dp, line.agent.color, shape)
            .padding(top = if (isAtTop) TAIL else 0.dp, bottom = if (isAtTop) 0.dp else TAIL).padding(horizontal = 12.dp, vertical = 7.dp),
        color = BunkerColors.Outline, size = size, maxLines = Int.MAX_VALUE,
    )
}

private val AgentKind.color: Color
    get() = if (this == AgentKind.ZERO) BunkerColors.Alarm else BunkerColors.Platform

/** Un rettangolo arrotondato con una punta. */
private class BubbleShape(private val tail: TailSide) : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val height = with(density) { TAIL.toPx() }
        val isAtTop = tail != TailSide.BOTTOM
        val top = if (isAtTop) height else 0f
        val box = RoundRect(0f, top, size.width, top + size.height - height, CornerRadius(height * 1.2f))
        val tip = when (tail) {
            TailSide.TOP_START -> size.width * 0.7f
            TailSide.TOP_END -> size.width * 0.3f
            TailSide.BOTTOM -> size.width / 2
        }
        // La punta entra un poco nel fumetto, così le due forme si fondono.
        val base = if (isAtTop) height + 1f else size.height - height - 1f
        val triangle = Path().apply {
            moveTo(tip - height, base)
            lineTo(tip, if (isAtTop) 0f else size.height)
            lineTo(tip + height, base)
            close()
        }
        return Outline.Generic(Path.combine(PathOperation.Union, Path().apply { addRoundRect(box) }, triangle))
    }
}

/** La battuta sopra la testa di chi parla, che la segue senza uscire dalla stanza. [readFrame] la sposta a ogni fotogramma. */
@Composable
fun TalkBubble(line: Line, loop: GameLoop, viewport: RoomViewport, readFrame: () -> Long) {
    // Il rivale può uscire prima di aver finito: il fumetto resta dov'era.
    val lastPlace = remember(line) { arrayOf(Offset.Zero) }
    Bubble(
        line, TailSide.BOTTOM,
        Modifier.layout { measurable, constraints ->
            val bubble = measurable.measure(constraints.copy(minWidth = 0, minHeight = 0))
            layout(constraints.maxWidth, constraints.maxHeight) {
                readFrame()
                val head = loop.headOf(line.agent) ?: lastPlace[0]
                lastPlace[0] = head
                val x = viewport.x(head.x) - bubble.width / 2f
                val y = viewport.y(head.y) - bubble.height
                val right = (viewport.left + viewport.width - bubble.width).coerceAtLeast(viewport.left)
                bubble.place(x.toInt().coerceIn(viewport.left, right), y.toInt().coerceAtLeast(viewport.top))
            }
        }.widthIn(max = 260.dp),
    )
}

private const val HEAD_HEIGHT = 2.3f

/** Il punto sopra la testa, in caselle; null se quell'agente non c'è. */
private fun GameLoop.headOf(agent: AgentKind): Offset? {
    val before = previous
    val now = current
    val isSameRoom = before.room.map === now.room.map
    val place = if (agent == now.agentKind) now.agentPlace else now.rivalPlace
    val old = (if (agent == now.agentKind) before.agentPlace else before.rivalPlace).takeIf { isSameRoom } ?: place
    if (place == null || old == null) return null
    return Offset(lerp(old.x, place.x, blend), lerp(old.y, place.y, blend) - HEAD_HEIGHT)
}

private val GameState.agentPlace: Offset
    get() = Offset(room.agent.x, room.agent.y)

private val GameState.rivalPlace: Offset?
    get() {
        val run = finalRun
        val cabin = room.map.cabin
        val rival = room.rival
        return when {
            run != null && cabin != null -> Offset(run.rivalX, cabin.floor)
            rival != null -> Offset(rival.x, rival.terminal.floor)
            else -> null
        }
    }
