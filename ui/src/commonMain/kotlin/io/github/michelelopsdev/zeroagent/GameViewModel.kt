package io.github.michelelopsdev.zeroagent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.Side
import io.github.michelelopsdev.zeroagent.data.RoomLibrary
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Tiene la partita quando Android ricrea la schermata, per esempio al cambio di lingua. */
class GameViewModel(data: DataStore<Preferences>) : ViewModel() {
    private val rooms = RoomLibrary.load().map(::RoomMap)
    private val controlStore = ControlStore(data)
    private val gameStore = GameStore(data, rooms)
    private val roomIds = rooms.map { it.plan.id }
    private val terminalCounts = rooms.map { room -> room.spots.count { it.kind == Cell.TERMINAL } }

    /** Con chi si gioca la prossima partita. Poterlo scegliere da subito è provvisorio. */
    var agentKind by mutableStateOf(AgentKind.ZERO)
    var loop by mutableStateOf(newLoop())
        private set
    var isPaused by mutableStateOf(true)
    var isIntroVisible by mutableStateOf(true)
        private set
    var areControlsUnlocked by mutableStateOf(false)
        private set
    var isCipherOpen by mutableStateOf(false)
        private set
    var controlSettings by mutableStateOf(ControlSettings())

    /** Vuoti solo nei primi istanti, mentre si legge l'introduzione. */
    var sprites: Sprites? by mutableStateOf(null)
        private set

    init {
        viewModelScope.launch { sprites = withContext(Dispatchers.Default) { Sprites.load() } }
        viewModelScope.launch { controlSettings = controlStore.load() }
        viewModelScope.launch { gameStore.load()?.let(::resume) }
    }

    /** Una partita salvata riprende dalla pausa. */
    private fun resume(saved: GameState) {
        if (!isIntroVisible) return
        loop = GameLoop(Game(rooms, saved))
        agentKind = saved.agentKind
        isIntroVisible = false
    }

    /** Salva la partita, se è iniziata. */
    fun saveGame() {
        viewModelScope.launch { saveGameNow() }
    }

    suspend fun saveGameNow() {
        if (!isIntroVisible) gameStore.save(loop.current)
    }

    /** La stanza evidenziata in ascensore, quando si gioca con la tastiera. */
    var selectedRoom by mutableIntStateOf(0)
        private set
    val keys = KeyControls()

    /** Il tocco o l'Invio su un messaggio a tutto schermo. */
    fun confirm() {
        if (isIntroVisible || loop.current.phase.isOver) startNewGame() else isPaused = false
    }

    private fun startNewGame() {
        loop = newLoop()
        selectedRoom = 0
        isCipherOpen = false
        isIntroVisible = false
        isPaused = false
    }

    /** Dalla pausa: si torna alla schermata iniziale, dove si può cambiare agente. */
    fun askNewGame() {
        saveGame()
        isIntroVisible = true
    }

    /** Vero nella schermata iniziale, se c'è ancora una partita da riprendere. */
    val canKeepGame: Boolean
        get() = isIntroVisible && loop.current.visitedRooms.isNotEmpty() && !loop.current.phase.isOver

    fun keepGame() {
        agentKind = loop.current.agentKind
        isIntroVisible = false
    }

    /** Il cifrario si apre in ascensore, a cabina ferma. */
    fun openCipher() {
        isCipherOpen = loop.current.phase == Phase.IN_ELEVATOR && loop.current.elevator.destination == null
    }

    fun closeCipher() {
        isCipherOpen = false
    }

    /** Il tasto Indietro o Esc durante la partita. */
    fun goBack() {
        if (isCipherOpen) closeCipher() else pause()
    }

    fun pause() {
        isPaused = true
        lockControls()
    }

    fun rooms(): List<MapRoom> = loop.current.toMap(roomIds, terminalCounts)

    /** Un tasto premuto o lasciato sul PC. */
    fun onKey(key: Key, isDown: Boolean) {
        val isNewPress = keys.onKey(key, isDown)
        if (!isNewPress) return
        val canChooseAgent = isIntroVisible || loop.current.phase.isOver
        when {
            canChooseAgent && key in KeyControls.LEFT + KeyControls.RIGHT -> agentKind = agentKind.rival
            isPaused || loop.current.phase.isOver -> if (key in CONFIRM_KEYS || (key == Key.Escape && !isIntroVisible)) confirm()
            key == Key.Escape -> goBack()
            isCipherOpen -> onCipherKey(key)
            key == Key.C -> openCipher()
            loop.current.phase == Phase.IN_ELEVATOR -> onElevatorKey(key)
        }
    }

    private fun onCipherKey(key: Key) {
        when (key) {
            in KeyControls.LEFT -> loop.turnRing(-1)
            in KeyControls.RIGHT -> loop.turnRing(1)
            Key.H -> loop.alignRing()
            Key.C -> closeCipher()
        }
    }

    private fun onElevatorKey(key: Key) {
        val map = rooms()
        val from = map[selectedRoom]
        selectedRoom = when (key) {
            in KeyControls.UP -> map.nextFloor(from, direction = -1)
            in KeyControls.DOWN -> map.nextFloor(from, direction = 1)
            in KeyControls.LEFT -> map.across(from, Side.LEFT)
            in KeyControls.RIGHT -> map.across(from, Side.RIGHT)
            else -> from
        }.index
        if (key in CONFIRM_KEYS) loop.chooseRoom(selectedRoom)
    }

    /** Mentre si spostano i comandi il gioco è fermo; richiuso il lucchetto resta in pausa, per riprendere con calma. */
    fun unlockControls() {
        isPaused = true
        areControlsUnlocked = true
    }

    fun lockControls() {
        areControlsUnlocked = false
    }

    fun changeStick() {
        controlSettings = controlSettings.copy(hasStick = !controlSettings.hasStick)
        saveControls()
    }

    fun resetControls() {
        controlSettings = controlSettings.copy(positions = emptyMap())
        saveControls()
    }

    fun saveControls() {
        viewModelScope.launch { controlStore.save(controlSettings) }
    }

    private fun newLoop() = GameLoop(Game(rooms, seed = Random.nextLong(), agentKind))

    private companion object {
        val CONFIRM_KEYS = setOf(Key.Enter, Key.NumPadEnter)
    }
}
