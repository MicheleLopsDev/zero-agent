package io.github.michelelopsdev.zeroagent

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.CacheDrawScope
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.Side

@Composable
fun GameScreen(model: GameViewModel) {
    val loop = model.loop
    val controls = remember { TouchControls() }
    var hud by remember(loop) { mutableStateOf(loop.current.toHud()) }
    // Si legge solo mentre si disegna: a ogni fotogramma si ridisegna, senza ricomporre la schermata.
    var frame by remember { mutableLongStateOf(0L) }
    var elevatorFloor by remember(loop) { mutableFloatStateOf(loop.current.elevator.floor) }

    BackHandler(enabled = !model.isPaused || model.areControlsUnlocked) {
        model.isPaused = true
        model.lockControls()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { model.isPaused = true }
    LaunchedEffect(loop, model.isPaused) {
        controls.release()
        loop.forgetTime()
        while (!model.isPaused) withFrameNanos { nanos ->
            loop.advanceTo(nanos, controls::read)
            hud = loop.current.toHud()
            elevatorFloor = loop.current.elevator.floor
            frame = nanos
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val viewport = RoomViewport.fit(constraints.maxWidth, constraints.maxHeight)
        val isInElevator = hud.phase == Phase.IN_ELEVATOR
        if (isInElevator) {
            ElevatorLayer(model, hud, viewport) { elevatorFloor }
        } else {
            RoomCanvas(loop, loop.current.room.map, hud.openSides, viewport) { frame }
        }
        val place = if (isInElevator) R.string.elevator else roomName(loop.current.room.map.plan.id)
        Hud(stringResource(place), hud, viewport)
        when {
            model.areControlsUnlocked -> MoveControlsLayer(model)
            !isInElevator -> TouchLayer(model, controls, hud)
        }
        CornerIcons(model, viewport)
        Messages(model, hud)
    }
}

/** Lo sfondo si ridisegna solo quando cambiano la stanza o le porte: è la parte più lenta. */
@Composable
private fun RoomCanvas(loop: GameLoop, map: RoomMap, openSides: Set<Side>, viewport: RoomViewport, readFrame: () -> Long) {
    val resources = LocalResources.current
    val sprites = remember(resources) { Sprites(resources) }
    Box(
        Modifier.fillMaxSize().drawWithCache {
            val background = drawToImage(map, openSides, viewport)
            onDrawBehind {
                drawImage(background)
                drawActors(loop, sprites, viewport, frameNanos = readFrame())
            }
        },
    )
}

private fun CacheDrawScope.drawToImage(map: RoomMap, openSides: Set<Side>, viewport: RoomViewport): ImageBitmap {
    val image = ImageBitmap(size.width.toInt(), size.height.toInt())
    CanvasDrawScope().draw(this, layoutDirection, Canvas(image), size) { drawBunker(map, openSides, viewport) }
    return image
}

@Composable
private fun ElevatorLayer(model: GameViewModel, hud: HudState, viewport: RoomViewport, readFloor: () -> Float) {
    val rooms = remember(model.loop, hud) { model.mapOf(model.loop.current) }
    ElevatorScreen(
        rooms,
        // L'avviso compare nello stesso punto.
        help = if (hud.notice == null) stringResource(R.string.elevator_help) else "",
        readFloor,
        onChoose = model.loop::chooseRoom,
        Modifier.fillMaxSize().background(BunkerColors.Background).windowInsetsPadding(WindowInsets.displayCutout)
            .padding(top = viewport.topDp),
    )
}

@Composable
private fun TouchLayer(model: GameViewModel, controls: TouchControls, hud: HudState) {
    DisposableEffect(Unit) { onDispose(controls::release) }
    ControlLayer(model.controlSettings) { layout ->
        Box(
            // Un dito che scivola vicino al bordo non deve valere come gesto "Indietro".
            Modifier.fillMaxSize().systemGestureExclusion().pointerInput(layout) {
                awaitPointerEventScope {
                    while (true) {
                        val fingers = awaitPointerEvent().changes.filter { it.pressed }
                        controls.onTouch(fingers.associate { it.id.value to it.position }, layout)
                    }
                }
            },
        )
        GameControls(layout, controls, hud.canSearch)
    }
}

@Composable
private fun MoveControlsLayer(model: GameViewModel) {
    Box(Modifier.fillMaxSize().background(BunkerColors.Background.copy(alpha = 0.7f)))
    ControlLayer(model.controlSettings) { layout ->
        val onMove = remember(layout.width, layout.height) {
            // Le scelte si rileggono ogni volta: tra due fotogrammi possono arrivare più spostamenti.
            { button: GameButton, drag: Offset -> model.controlSettings = layout.copy(settings = model.controlSettings).move(button, drag) }
        }
        ControlOptions(layout.settings.hasStick, model::changeStick, model::resetControls, Modifier.align(Alignment.Center))
        MovableControls(layout.areas, onMove, onMoved = model::saveControls)
    }
}

/** La parte di schermo per i comandi: tutta, tranne il foro della fotocamera. */
@Composable
private fun ControlLayer(settings: ControlSettings, content: @Composable BoxScope.(ControlLayout) -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout)) {
        val density = LocalDensity.current.density
        val layout = remember(constraints, density, settings) {
            ControlLayout(constraints.maxWidth.toFloat(), constraints.maxHeight.toFloat(), density, settings)
        }
        content(layout)
    }
}

@Composable
private fun Hud(place: String, hud: HudState, viewport: RoomViewport) {
    Box(Modifier.offset { IntOffset(viewport.left, viewport.top) }) {
        val width = with(LocalDensity.current) { viewport.width.toDp() }
        StatusBar(hud, place, Modifier.width(width).padding(top = 4.dp))
        hud.notice?.let { NoticeText(it, hud.timeChange, Modifier.align(Alignment.TopCenter).padding(top = 40.dp)) }
    }
}

private val RoomViewport.topDp: Dp
    @Composable get() = with(LocalDensity.current) { top.toDp() }

/** Pausa e lucchetto, in alto a destra. */
@Composable
private fun CornerIcons(model: GameViewModel, viewport: RoomViewport) {
    Box(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.displayCutout), contentAlignment = Alignment.TopEnd) {
        Column(Modifier.padding(top = viewport.topDp + 24.dp, end = 12.dp)) {
            CornerIcon(R.drawable.ic_pause, R.string.pause, onClick = { model.isPaused = true; model.lockControls() })
            if (model.areControlsUnlocked) {
                CornerIcon(R.drawable.ic_lock_open, R.string.buttons_lock, onClick = model::lockControls)
            } else {
                CornerIcon(R.drawable.ic_lock, R.string.buttons_unlock, onClick = model::unlockControls)
            }
        }
    }
}

@Composable
private fun CornerIcon(@DrawableRes icon: Int, @StringRes description: Int, onClick: () -> Unit) {
    Image(painterResource(icon), stringResource(description), Modifier.size(48.dp).clickable(onClick = onClick).padding(13.dp))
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
        model.isPaused && !model.areControlsUnlocked -> MessageScreen(
            stringResource(R.string.pause), stringResource(R.string.pause_text), stringResource(R.string.tap_to_resume), onTap = { model.isPaused = false },
        )
    }
}
