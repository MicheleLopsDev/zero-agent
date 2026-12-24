package io.github.michelelopsdev.zeroagent

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.center
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.toSize
import androidx.compose.ui.util.lerp
import io.github.michelelopsdev.zeroagent.core.Cipher
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/** Quanto gira un anello a ogni scatto. */
private val Cipher.notchDegrees get() = 360f / positions

/** I raggi, dalla cornice al centro: il primo è il bordo del disco, poi quelli dei tre anelli e la spia. */
private val RADII = listOf(1f, 0.86f, 0.64f, 0.42f, 0.2f)

/** Un disco del cifrario. Si trascina in tondo, oppure si tocca per uno scatto: gira solo l'anello acceso. */
@Composable
fun CipherDisk(cipher: Cipher, disk: Int, fragmentsFound: Int, canTurn: Boolean, onTurn: (Int) -> Unit, modifier: Modifier) {
    val firstRing = disk * Cipher.RINGS_PER_DISK
    val angles = List(Cipher.RINGS_PER_DISK) { index -> animateFloatAsState(cipher.turns[firstRing + index] * cipher.notchDegrees) }
    // Quando un anello va a posto il gesto finisce: per girare il prossimo si ricomincia.
    val gestures = if (canTurn) {
        Modifier.pointerInput(cipher.solvedRings) { detectTapGestures { onTurn(1) } }
            .pointerInput(cipher.solvedRings) { detectTurns(cipher.notchDegrees, onTurn) }
    } else {
        Modifier
    }
    Canvas(modifier.then(gestures)) {
        val radius = size.minDimension / 2
        drawCircle(BunkerColors.Steel, radius)
        drawLines(cipher.positions, cipher.borders[firstRing], cipher.borders[firstRing], radius, RADII[0], RADII[1], BunkerColors.Light)
        for (index in 0 until Cipher.RINGS_PER_DISK) {
            val ring = firstRing + index
            val isActive = canTurn && ring == cipher.solvedRings
            val isFound = ring < fragmentsFound
            val outer = RADII[index + 1]
            val inner = RADII[index + 2]
            drawCircle(
                when {
                    ring < cipher.solvedRings -> BunkerColors.Steel
                    isActive -> BunkerColors.PlatformTop
                    isFound -> BunkerColors.Rock
                    else -> BunkerColors.Outline
                },
                radius * outer,
            )
            val color = if (ring < cipher.solvedRings) BunkerColors.Light else BunkerColors.Paper
            if (isFound) rotate(angles[index].value) {
                val border = cipher.borders[ring]
                // Le linee dell'anello più interno arrivano dritte alla spia.
                val next = if (index < Cipher.RINGS_PER_DISK - 1) cipher.borders[ring + 1] else border
                drawLines(cipher.positions, border, next, radius, outer, inner, color)
            }
            drawCircle(if (isActive) BunkerColors.Light else BunkerColors.Outline, radius * outer, style = Stroke(radius * 0.012f))
        }
        val isLit = cipher.solvedRings >= firstRing + Cipher.RINGS_PER_DISK
        drawCircle(if (isLit) BunkerColors.Light else BunkerColors.Outline, radius * RADII.last())
        drawCircle(BunkerColors.Steel, radius * RADII.last(), style = Stroke(radius * 0.03f))
    }
}

/** Le linee dal bordo [from], di raggio [outer], al bordo [to], di raggio [inner]. */
private fun DrawScope.drawLines(positions: Int, from: List<Int>, to: List<Int>, radius: Float, outer: Float, inner: Float, color: Color) {
    for ((start, end) in connect(from, to, positions)) {
        val line = Path()
        for (step in 0..LINE_STEPS) {
            val progress = step / LINE_STEPS.toFloat()
            // Parte e arriva dritta, e gira a metà strada.
            val bend = progress * progress * (3 - 2 * progress)
            val angle = lerp(start.toFloat(), end.toFloat(), bend) / positions * 2 * PI.toFloat()
            val point = center + Offset(sin(angle), -cos(angle)) * (radius * lerp(outer, inner, progress))
            if (step == 0) line.moveTo(point.x, point.y) else line.lineTo(point.x, point.y)
        }
        drawPath(line, color, style = Stroke(radius * 0.035f, cap = StrokeCap.Butt))
    }
}

private const val LINE_STEPS = 16

/** Unisce i punti di due bordi con il percorso più corto, senza incroci. Le posizioni possono superare il giro intero. */
internal fun connect(from: List<Int>, to: List<Int>, positions: Int): List<Pair<Int, Int>> {
    val count = from.size
    val choices = (-count..count).map { shift ->
        from.mapIndexed { index, start ->
            val target = index + shift
            start to to[target.mod(count)] + target.floorDiv(count) * positions
        }
    }
    return choices.minBy { pairs -> pairs.sumOf { (start, end) -> abs(end - start) } }
}

/** Uno scatto ogni volta che il dito, girando attorno al centro, percorre l'angolo tra due posizioni. */
private suspend fun PointerInputScope.detectTurns(notchDegrees: Float, onTurn: (Int) -> Unit) {
    var degrees = 0f
    detectDragGestures(onDragStart = { degrees = 0f }) { change, _ ->
        val center = size.toSize().center
        val moved = angleOf(change.position - center) - angleOf(change.previousPosition - center)
        // Passando dietro il disco l'angolo salta da 180 a -180.
        degrees += (moved + 540).mod(360f) - 180
        change.consume()
        while (abs(degrees) >= notchDegrees) {
            val direction = if (degrees > 0) 1 else -1
            degrees -= direction * notchDegrees
            onTurn(direction)
        }
    }
}

private fun angleOf(offset: Offset) = atan2(offset.y, offset.x) * 180 / PI.toFloat()
