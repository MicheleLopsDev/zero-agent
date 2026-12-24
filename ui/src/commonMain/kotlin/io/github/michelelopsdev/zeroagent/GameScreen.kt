package io.github.michelelopsdev.zeroagent

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.Content
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.Side
import io.github.michelelopsdev.zeroagent.core.Tuning
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.agent_x_trial
import io.github.michelelopsdev.zeroagent.resources.agent_zero
import io.github.michelelopsdev.zeroagent.resources.app_name
import io.github.michelelopsdev.zeroagent.resources.buttons_lock
import io.github.michelelopsdev.zeroagent.resources.buttons_unlock
import io.github.michelelopsdev.zeroagent.resources.cipher
import io.github.michelelopsdev.zeroagent.resources.elevator
import io.github.michelelopsdev.zeroagent.resources.elevator_help
import io.github.michelelopsdev.zeroagent.resources.elevator_help_keys
import io.github.michelelopsdev.zeroagent.resources.help_keys
import io.github.michelelopsdev.zeroagent.resources.help_keys_x
import io.github.michelelopsdev.zeroagent.resources.help_more
import io.github.michelelopsdev.zeroagent.resources.help_more_x
import io.github.michelelopsdev.zeroagent.resources.help_touch
import io.github.michelelopsdev.zeroagent.resources.help_touch_x
import io.github.michelelopsdev.zeroagent.resources.ic_lock
import io.github.michelelopsdev.zeroagent.resources.ic_lock_open
import io.github.michelelopsdev.zeroagent.resources.ic_pause
import io.github.michelelopsdev.zeroagent.resources.intro
import io.github.michelelopsdev.zeroagent.resources.keep_game
import io.github.michelelopsdev.zeroagent.resources.language
import io.github.michelelopsdev.zeroagent.resources.level
import io.github.michelelopsdev.zeroagent.resources.lost_text
import io.github.michelelopsdev.zeroagent.resources.lost_title
import io.github.michelelopsdev.zeroagent.resources.more_time
import io.github.michelelopsdev.zeroagent.resources.new_game
import io.github.michelelopsdev.zeroagent.resources.new_record
import io.github.michelelopsdev.zeroagent.resources.pause
import io.github.michelelopsdev.zeroagent.resources.pause_text
import io.github.michelelopsdev.zeroagent.resources.press_to_next
import io.github.michelelopsdev.zeroagent.resources.press_to_restart
import io.github.michelelopsdev.zeroagent.resources.press_to_resume
import io.github.michelelopsdev.zeroagent.resources.press_to_start
import io.github.michelelopsdev.zeroagent.resources.record
import io.github.michelelopsdev.zeroagent.resources.story_dossier
import io.github.michelelopsdev.zeroagent.resources.tap_to_next
import io.github.michelelopsdev.zeroagent.resources.tap_to_restart
import io.github.michelelopsdev.zeroagent.resources.tap_to_resume
import io.github.michelelopsdev.zeroagent.resources.tap_to_start
import io.github.michelelopsdev.zeroagent.resources.won_text
import io.github.michelelopsdev.zeroagent.resources.won_text_x
import io.github.michelelopsdev.zeroagent.resources.won_title
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

/** Senza tocco ([hasTouch] falso) si gioca con la tastiera, letta da [GameViewModel.onKey]. */
@Composable
fun GameScreen(model: GameViewModel, hasTouch: Boolean) {
    val loop = model.loop
    val language = stringResource(Res.string.language)
    SideEffect { model.language = language }
    val controls = remember { TouchControls() }
    var hud by remember(loop) { mutableStateOf(loop.current.toHud()) }
    // Si legge solo mentre si disegna: a ogni fotogramma si ridisegna, senza ricomporre la schermata.
    var frame by remember { mutableLongStateOf(0L) }
    var elevatorFloor by remember(loop) { mutableFloatStateOf(loop.current.elevator.floor) }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) {
        model.isPaused = true
        model.keys.release()
        model.saveGame()
        model.audio.sleep()
    }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { model.audio.wake() }
    val music = musicFor(hud.phase, hud.secondsLeft, model.isIntroVisible, model.isPaused)
    LaunchedEffect(music) { model.audio.playMusic(music) }
    // Si salva entrando e uscendo da una stanza, dopo una cattura e a fine partita.
    LaunchedEffect(loop, hud.phase) {
        if (hud.phase != Phase.IN_ELEVATOR) model.closeCipher()
        if (hud.phase == Phase.WON) model.readChapter(hud.level)
        model.saveGame()
    }
    LaunchedEffect(loop, model.isPaused) {
        controls.release()
        loop.forgetTime()
        while (!model.isPaused) withFrameNanos { nanos ->
            loop.advanceTo(nanos, if (hasTouch) controls::read else model.keys::read)
            hud = loop.current.toHud()
            elevatorFloor = loop.current.elevator.floor
            frame = nanos
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val viewport = RoomViewport.fit(constraints.maxWidth, constraints.maxHeight)
        val isInElevator = hud.phase == Phase.IN_ELEVATOR
        if (isInElevator && model.isCipherOpen) {
            CipherScreen(
                hud, hasTouch, onTurn = loop::turnRing, onHint = loop::alignRing, onClose = model::closeCipher,
                Modifier.fillMaxSize().background(BunkerColors.Background).windowInsetsPadding(WindowInsets.displayCutout)
                    .padding(top = viewport.topDp),
            )
        } else if (isInElevator) {
            ElevatorLayer(model, hud, viewport, hasTouch, readFrame = { frame }) { elevatorFloor }
        } else {
            RoomCanvas(loop, model.sprites, loop.current.room.map, hud.openSides, viewport) { frame }
        }
        val place = when {
            isInElevator && model.isCipherOpen -> Res.string.cipher
            isInElevator -> Res.string.elevator
            else -> roomName(loop.current.room.map.plan.id)
        }
        val placeText = if (isInElevator) stringResource(Res.string.level, hud.level) + " · " + stringResource(place) else stringResource(place)
        // Nel cifrario un avviso coprirebbe le righe scoperte: il costo del suggerimento è già sul pulsante.
        Hud(placeText, if (model.isCipherOpen) hud.copy(notice = null) else hud, viewport)
        when {
            model.areControlsUnlocked -> MoveControlsLayer(model)
            isInElevator -> Unit
            hasTouch -> TouchLayer(model, controls, hud)
            // Gli avvisi compaiono nello stesso punto.
            hud.notice == null -> SearchHint(hud.reachable, Modifier.align(hud.messagePlace).padding(vertical = viewport.topDp + 40.dp))
        }
        CornerIcons(model, viewport, hasTouch)
        val reader = model.reader
        if (reader != null) {
            StoryScreen(reader, hasTouch, onNext = model::readNext, onSkip = model::closeStory)
            return@BoxWithConstraints
        }
        Messages(model, hud, hasTouch)
        val hasMessage = model.isIntroVisible || hud.phase.isOver || (model.isPaused && !model.areControlsUnlocked)
        if (hasMessage) AudioSwitches(model.audio, hasTouch, Modifier.align(Alignment.TopEnd).windowInsetsPadding(WindowInsets.displayCutout).padding(8.dp))
    }
}

/** Lo sfondo si ridisegna solo quando cambiano la stanza o le porte: è la parte più lenta. */
@Composable
private fun RoomCanvas(
    loop: GameLoop,
    sprites: Sprites?,
    map: RoomMap,
    openSides: Set<Side>,
    viewport: RoomViewport,
    readFrame: () -> Long,
) {
    val icons = Content.entries.associateWith { painterResource(contentIcon(it)) }
    Box(
        Modifier.fillMaxSize().drawWithCache {
            val background = drawToImage(map, openSides, viewport)
            onDrawBehind {
                drawImage(background)
                if (sprites != null) drawActors(loop, sprites, icons, viewport, frameNanos = readFrame())
            }
        },
    )
}

private fun CacheDrawScope.drawToImage(map: RoomMap, openSides: Set<Side>, viewport: RoomViewport): ImageBitmap {
    // Una finestra ridotta a icona può misurare zero.
    val image = ImageBitmap(size.width.toInt().coerceAtLeast(1), size.height.toInt().coerceAtLeast(1))
    CanvasDrawScope().draw(this, layoutDirection, Canvas(image), size) { drawBunker(map, openSides, viewport) }
    return image
}

@Composable
private fun ElevatorLayer(model: GameViewModel, hud: HudState, viewport: RoomViewport, hasTouch: Boolean, readFrame: () -> Long, readFloor: () -> Float) {
    val rooms = remember(model.loop, hud) { model.rooms() }
    ElevatorScreen(
        rooms,
        selected = if (hasTouch) null else model.selectedRoom,
        // L'avviso compare nello stesso punto.
        help = when {
            hud.notice != null -> ""
            hasTouch -> stringResource(Res.string.elevator_help)
            else -> stringResource(Res.string.elevator_help_keys)
        },
        readFloor,
        agent = model.sprites?.let { sprites ->
            { modifier -> WaitingAgent(sprites.of(hud.agentKind).pad, isNervous = hud.secondsLeft < NERVOUS_SECONDS, readFrame, modifier) }
        },
        onChoose = model.loop::chooseRoom,
        Modifier.fillMaxSize().background(BunkerColors.Background).windowInsetsPadding(WindowInsets.displayCutout)
            .padding(top = viewport.topDp),
        cipherButton = {
            val key = if (hasTouch) "" else " · C"
            Option(stringResource(Res.string.cipher) + key, model::openCipher, isSelected = hud.canTurnRing)
        },
    )
}

@Composable
private fun TouchLayer(model: GameViewModel, controls: TouchControls, hud: HudState) {
    DisposableEffect(Unit) { onDispose(controls::release) }
    ControlLayer(model.controlSettings) { layout ->
        Box(
            Modifier.fillMaxSize().excludeBackGesture().pointerInput(layout) {
                awaitPointerEventScope {
                    while (true) {
                        val fingers = awaitPointerEvent().changes.filter { it.pressed }
                        controls.onTouch(fingers.associate { it.id.value to it.position }, layout)
                    }
                }
            },
        )
        GameControls(layout, controls, hud)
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
        MovableControls(layout.areas, model.agentKind, onMove, onMoved = model::saveControls)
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
    val size = with(LocalDensity.current) { DpSize(viewport.width.toDp(), viewport.height.toDp()) }
    Box(Modifier.offset { IntOffset(viewport.left, viewport.top) }.size(size)) {
        StatusBar(hud, place, Modifier.padding(top = 4.dp))
        hud.notice?.let { NoticeText(it, hud.timeChange, hud.agentKind.rival, Modifier.align(hud.messagePlace).padding(vertical = 40.dp)) }
    }
}

private val RoomViewport.topDp: Dp
    @Composable get() = with(LocalDensity.current) { top.toDp() }

@Composable
private fun SearchHint(reachable: Cell?, modifier: Modifier) {
    if (reachable == null) return
    GameText(
        "E · " + stringResource(searchLabel(reachable)),
        modifier.background(BunkerColors.Outline.copy(alpha = 0.85f)).padding(horizontal = 14.dp, vertical = 6.dp),
        color = BunkerColors.Light,
    )
}

/** In alto: pausa a destra e, con il tocco, lucchetto a sinistra. Sotto la pausa c'è posto per i tasti. */
@Composable
private fun CornerIcons(model: GameViewModel, viewport: RoomViewport, hasTouch: Boolean) {
    Row(
        Modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.displayCutout).padding(top = viewport.topDp + 24.dp, start = 12.dp, end = 12.dp),
    ) {
        when {
            !hasTouch -> Unit
            model.areControlsUnlocked -> CornerIcon(Res.drawable.ic_lock_open, Res.string.buttons_lock, onClick = model::lockControls)
            else -> CornerIcon(Res.drawable.ic_lock, Res.string.buttons_unlock, onClick = model::unlockControls)
        }
        Spacer(Modifier.weight(1f))
        CornerIcon(Res.drawable.ic_pause, Res.string.pause, onClick = model::pause)
    }
}

@Composable
private fun CornerIcon(icon: DrawableResource, description: StringResource, onClick: () -> Unit) {
    Image(painterResource(icon), stringResource(description), Modifier.size(48.dp).clickable(onClick = onClick).padding(13.dp))
}

@Composable
private fun Messages(model: GameViewModel, hud: HudState, hasTouch: Boolean) {
    val restart = stringResource(if (hasTouch) Res.string.tap_to_restart else Res.string.press_to_restart)
    val agentChoice = @Composable { AgentChoice(model.agentKind, onChoose = { model.agentKind = it }) }
    when {
        model.isIntroVisible -> MessageScreen(
            stringResource(Res.string.app_name),
            stringResource(Res.string.intro) + "\n\n" + stringResource(helpText(model.agentKind, hasTouch)),
            stringResource(if (hasTouch) Res.string.tap_to_start else Res.string.press_to_start),
            options = {
                agentChoice()
                if (model.levelsOpen > 1) LevelChoice(model)
                model.record?.let { GameText(stringResource(Res.string.record, it), color = BunkerColors.Light) }
                if (model.hasStory) Option(stringResource(Res.string.story_dossier), model::readDossier)
                if (model.canKeepGame) Option(stringResource(Res.string.keep_game), model::keepGame)
            },
            onTap = model::confirm,
        )
        hud.phase == Phase.WON -> {
            // Lo sbarco vero riguarda solo il primo livello, giocato da Zero.
            val text = if (hud.agentKind == AgentKind.ZERO && hud.level == 1) Res.string.won_text else Res.string.won_text_x
            val next = stringResource(if (hasTouch) Res.string.tap_to_next else Res.string.press_to_next, hud.level + 1)
            MessageScreen(
                stringResource(Res.string.won_title, hud.level), stringResource(text, hud.score) + "\n\n" + recordText(model.record, hud.score), if (model.hasNextLevel) next else restart,
                titleColor = BunkerColors.Light, options = agentChoice, onTap = model::confirm,
            )
        }
        hud.phase == Phase.TIME_OVER -> MessageScreen(
            stringResource(Res.string.lost_title), stringResource(Res.string.lost_text, hud.fragmentsFound), restart,
            options = {
                agentChoice()
                if (model.canAskForTime) {
                    val key = if (hasTouch) "" else " · T"
                    Option(stringResource(Res.string.more_time, Tuning.HELP_SECONDS / 60) + key, model::retryWithMoreTime)
                }
            },
            onTap = model::confirm,
        )
        model.isPaused && !model.areControlsUnlocked -> MessageScreen(
            stringResource(Res.string.pause),
            listOfNotNull(
                stringResource(Res.string.pause_text),
                if (hasTouch) null else stringResource(helpText(hud.agentKind, hasTouch = false)),
                stringResource(
                    if (hud.agentKind == AgentKind.ZERO) Res.string.help_more else Res.string.help_more_x,
                    if (hasTouch) "RADIO" else "Q",
                ),
            ).joinToString("\n\n"),
            stringResource(if (hasTouch) Res.string.tap_to_resume else Res.string.press_to_resume),
            options = { Option(stringResource(Res.string.new_game), model::askNewGame) },
            onTap = model::confirm,
        )
    }
}

@Composable
private fun recordText(record: Int?, score: Int): String =
    if (record == null || score >= record) stringResource(Res.string.new_record) else stringResource(Res.string.record, record)

@Composable
private fun AgentChoice(chosen: AgentKind, onChoose: (AgentKind) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        for (kind in AgentKind.entries) {
            val name = if (kind == AgentKind.ZERO) Res.string.agent_zero else Res.string.agent_x_trial
            Option(stringResource(name), onClick = { onChoose(kind) }, isSelected = kind == chosen)
        }
    }
}

@Composable
private fun LevelChoice(model: GameViewModel) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        for (level in 1..model.levelsOpen) {
            Option(stringResource(Res.string.level, level), onClick = { model.level = level }, isSelected = level == model.level)
        }
    }
}

private fun helpText(agentKind: AgentKind, hasTouch: Boolean): StringResource = when (agentKind) {
    AgentKind.ZERO -> if (hasTouch) Res.string.help_touch else Res.string.help_keys
    AgentKind.X -> if (hasTouch) Res.string.help_touch_x else Res.string.help_keys_x
}
