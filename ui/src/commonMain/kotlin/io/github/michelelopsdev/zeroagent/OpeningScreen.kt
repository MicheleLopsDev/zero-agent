package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.data.OpeningScene
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.app_name
import io.github.michelelopsdev.zeroagent.resources.story_skip
import kotlinx.coroutines.async
import org.jetbrains.compose.resources.stringResource

private const val TITLE_SECONDS = 3.5f
private const val FADE_SECONDS = 0.6f

/** Quanto si avvicina il disegno mentre lo si guarda. */
private const val ZOOM_PER_SECOND = 0.02f

/** Quello che si vede in un momento dell'intro: una scena con il suo disegno o, senza [scene], il titolo. */
private class OpeningPart(val scene: OpeningScene?, val image: ImageBitmap?) {
    val seconds = scene?.seconds ?: TITLE_SECONDS
}

/** L'intro va avanti da sola, dalla prima scena al titolo. Un tocco o un tasto qualsiasi la chiude. */
@Composable
fun OpeningScreen(scenes: List<OpeningScene>, sprites: Sprites?, device: InputDevice, onClose: () -> Unit) {
    var part: OpeningPart? by remember { mutableStateOf(null) }
    var seconds by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(scenes, sprites) {
        // Finché mancano i disegni degli agenti, nel browser c'è ancora la scritta di caricamento.
        if (sprites == null) return@LaunchedEffect
        val images = scenes.map { async { loadStoryImage(it.image) } }
        for (index in 0..scenes.size) {
            val next = OpeningPart(scenes.getOrNull(index), images.getOrNull(index)?.await())
            seconds = 0f
            part = next
            val start = withFrameNanos { it }
            while (seconds < next.seconds) withFrameNanos { seconds = (it - start) / 1e9f }
        }
        onClose()
    }
    Box(Modifier.fillMaxSize().background(BunkerColors.Background).clickable(onClick = onClose)) {
        part?.let { shown ->
            Box(Modifier.fillMaxSize().graphicsLayer { alpha = (minOf(seconds, shown.seconds - seconds) / FADE_SECONDS).coerceIn(0f, 1f) }) {
                if (shown.scene != null) SceneView(shown.scene, shown.image) { seconds } else TitleView(sprites)
            }
        }
        GameText(
            stringResource(Res.string.story_skip) + device.keyLabel("Esc", "B"),
            Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.displayCutout).padding(16.dp), color = BunkerColors.Light, size = 12.sp,
        )
    }
}

@Composable
private fun SceneView(scene: OpeningScene, image: ImageBitmap?, readSeconds: () -> Float) {
    Box(Modifier.fillMaxSize().clipToBounds()) {
        if (image != null) {
            Image(
                image, contentDescription = null,
                Modifier.fillMaxSize().graphicsLayer {
                    // In basso c'è la frase: sugli schermi larghi si taglia quella parte, non quella in alto.
                    transformOrigin = TransformOrigin(0.5f, 0f)
                    scaleX = 1f + readSeconds() * ZOOM_PER_SECOND
                    scaleY = scaleX
                },
                alignment = Alignment.TopCenter,
                contentScale = ContentScale.Crop,
            )
        }
        GameText(
            scene.text,
            Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(BunkerColors.Background.copy(alpha = 0.8f))
                .windowInsetsPadding(WindowInsets.displayCutout).padding(horizontal = 24.dp, vertical = 18.dp),
            size = 22.sp, maxLines = 3,
        )
    }
}

@Composable
private fun TitleView(sprites: Sprites?) {
    Row(Modifier.fillMaxSize(), Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) {
        TitleAgent(sprites, AgentKind.ZERO)
        GameText(stringResource(Res.string.app_name), color = BunkerColors.Alarm, size = 52.sp)
        // Si guardano: i disegni sono tutti rivolti a destra.
        TitleAgent(sprites, AgentKind.X, Modifier.scale(scaleX = -1f, scaleY = 1f))
    }
}

@Composable
private fun TitleAgent(sprites: Sprites?, kind: AgentKind, modifier: Modifier = Modifier) {
    if (sprites == null) return
    WaitingAgent(listOf(sprites.of(kind).idle), isNervous = false, readFrame = { 0L }, modifier.size(width = 120.dp, height = 200.dp))
}
