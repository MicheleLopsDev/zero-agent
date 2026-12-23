package io.github.michelelopsdev.zeroagent

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.Room

@Composable
fun GameScreen(model: GameViewModel) {
    val loop = model.loop
    val controls = remember { TouchControls() }
    var hud by remember(loop) { mutableStateOf(loop.current.toHud()) }
    // Si legge solo mentre si disegna: a ogni fotogramma si ridisegna, senza ricomporre la schermata.
    var frame by remember { mutableLongStateOf(0L) }

    BackHandler(enabled = !model.isPaused) { model.isPaused = true }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { model.isPaused = true }
    LaunchedEffect(loop, model.isPaused) {
        controls.release()
        loop.forgetTime()
        while (!model.isPaused) withFrameNanos { nanos ->
            loop.advanceTo(nanos, controls::read)
            hud = loop.current.toHud()
            frame = nanos
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val viewport = RoomViewport.fit(constraints.maxWidth, constraints.maxHeight)
        RoomCanvas(loop, hud, viewport) { frame }
        TouchLayer(controls, hud)
        Hud(loop.current.room, hud, viewport, onPause = { model.isPaused = true })
        Messages(model, hud)
    }
}

@Composable
private fun RoomCanvas(loop: GameLoop, hud: HudState, viewport: RoomViewport, readFrame: () -> Long) {
    val resources = LocalResources.current
    val sprites = remember(resources) { Sprites(resources) }
    Box(
        Modifier.fillMaxSize().drawWithCache {
            val background = drawToImage(loop.current.room, hud, viewport)
            onDrawBehind {
                drawImage(background)
                drawActors(loop, sprites, viewport, frameNanos = readFrame())
            }
        },
    )
}

private fun CacheDrawScope.drawToImage(room: Room, hud: HudState, viewport: RoomViewport): ImageBitmap {
    val image = ImageBitmap(size.width.toInt(), size.height.toInt())
    CanvasDrawScope().draw(this, layoutDirection, Canvas(image), size) { drawBunker(room.map, hud.openSides, viewport) }
    return image
}

@Composable
private fun TouchLayer(controls: TouchControls, hud: HudState) {
    BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout)) {
        val density = LocalDensity.current.density
        val areas = remember(constraints, density) {
            buttonAreas(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat(), density)
        }
        Box(
            Modifier.fillMaxSize().pointerInput(areas) {
                awaitPointerEventScope {
                    while (true) {
                        val fingers = awaitPointerEvent().changes.filter { it.pressed }.map { it.position }
                        controls.onTouch(fingers, areas)
                    }
                }
            },
        )
        GameButtons(areas, controls.held, hud.usableButtons)
    }
}

@Composable
private fun Hud(room: Room, hud: HudState, viewport: RoomViewport, onPause: () -> Unit) {
    Box(Modifier.offset { IntOffset(viewport.left, viewport.top) }) {
        val width = with(LocalDensity.current) { viewport.width.toDp() }
        StatusBar(hud, room.map.plan.id, Modifier.width(width).padding(top = 4.dp))
        hud.notice?.let { NoticeText(it, Modifier.align(Alignment.TopCenter).padding(top = 40.dp)) }
    }
    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout), contentAlignment = Alignment.TopEnd) {
        GameText("II", Modifier.clickable(onClickLabel = stringResource(R.string.pause), onClick = onPause).padding(24.dp, 28.dp))
    }
}

@Composable
private fun Messages(model: GameViewModel, hud: HudState) {
    when {
        model.isIntroVisible -> MessageScreen(
            stringResource(R.string.app_name), stringResource(R.string.intro), stringResource(R.string.tap_to_start), model::startNewGame,
        )
        hud.phase == Phase.WON -> MessageScreen(
            stringResource(R.string.won_title), stringResource(R.string.won_text, hud.score), stringResource(R.string.tap_to_restart), model::startNewGame,
        )
        hud.phase == Phase.TIME_OVER -> MessageScreen(
            stringResource(R.string.lost_title), stringResource(R.string.lost_text, hud.fragmentsFound), stringResource(R.string.tap_to_restart), model::startNewGame,
        )
        model.isPaused -> MessageScreen(
            stringResource(R.string.pause), stringResource(R.string.pause_text), stringResource(R.string.tap_to_resume), onTap = { model.isPaused = false },
        )
    }
}
