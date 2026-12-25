package io.github.michelelopsdev.zeroagent

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.input.key.Key
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Game
import io.github.michelelopsdev.zeroagent.core.GameState
import io.github.michelelopsdev.zeroagent.core.Note
import io.github.michelelopsdev.zeroagent.core.Phase
import io.github.michelelopsdev.zeroagent.core.RoomMap
import io.github.michelelopsdev.zeroagent.core.Side
import io.github.michelelopsdev.zeroagent.core.Tuning
import io.github.michelelopsdev.zeroagent.data.RoomLibrary
import io.github.michelelopsdev.zeroagent.data.Story
import io.github.michelelopsdev.zeroagent.data.StoryLibrary
import io.github.michelelopsdev.zeroagent.data.StoryPage
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Le pagine che si aprono dalla schermata iniziale. */
enum class MenuPage { CARD, DOSSIER, HELP, CREDITS }

/** Tiene la partita quando Android ricrea la schermata, per esempio al cambio di lingua. */
class GameViewModel(
    data: DataStore<Preferences>,
    startDevice: InputDevice,
    loadAudio: () -> AudioPlayer,
) : ViewModel() {
    /** I livelli di ogni agente: cambia solo il percorso finale. */
    private val levelsOf = AgentKind.entries.associateWith { kind -> RoomLibrary.load(kind).map { rooms -> rooms.map(::RoomMap) } }
    private val levels get() = levelsOf.getValue(agentKind)
    private val controlStore = ControlStore(data)
    private val gameStore = GameStore(data, levelsOf.values.flatten().flatten())
    val audio = GameAudio(data, viewModelScope, loadAudio)

    /** Con chi si gioca la prossima partita. */
    var agentKind by mutableStateOf(AgentKind.ZERO)
        private set
    private val chosenLevels = mutableStateMapOf<AgentKind, Int>()
    private val levelsDone = mutableStateMapOf<AgentKind, Int>()

    val levelCount: Int
        get() = levels.size

    /** Il livello della prossima partita, contato da 1. Ogni agente ha il suo. */
    var level: Int
        get() = chosenLevels[agentKind] ?: 1
        private set(value) {
            chosenLevels[agentKind] = value
        }
    private var losses by mutableIntStateOf(0)

    /** Il record della scelta fatta nella schermata iniziale o, durante la partita, quello da battere. */
    var record: Int? by mutableStateOf(null)
        private set

    /** Vero dopo aver toccato un livello o un dossier ancora bloccato. */
    var isLockHintVisible by mutableStateOf(false)
        private set

    /** I livelli che si possono scegliere: quelli finiti e il successivo. */
    val levelsOpen: Int
        get() = nextLevel(agentKind)

    /** Vero a livello vinto, se ce n'è un altro. */
    val hasNextLevel: Boolean
        get() = loop.current.phase == Phase.WON && loop.current.level < levels.size

    /** Vero dopo una sconfitta, se se ne sono già accumulate un po' di fila. */
    val canAskForTime: Boolean
        get() = loop.current.phase == Phase.TIME_OVER && !loop.current.isRunLost && losses >= Tuning.LOSSES_BEFORE_HELP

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

    /** La lingua dei testi sullo schermo, da usare anche per la storia. */
    var language by mutableStateOf("en")

    /** Cambia solo con la lingua. */
    val story: Story by derivedStateOf { StoryLibrary.load(language) }
    private var isOpeningOver by mutableStateOf(false)

    /** L'intro si vede a ogni avvio, se c'è la storia. */
    val isOpeningVisible: Boolean
        get() = !isOpeningOver && story.opening.isNotEmpty()
    private var introsRead: Set<AgentKind> = emptySet()

    /** La pagina aperta sopra la schermata iniziale o, la prima volta con un agente, sopra l'ascensore. */
    var page: MenuPage? by mutableStateOf(null)
        private set

    /** Il dossier evidenziato, contato da 1 come i livelli. */
    var selectedDossier by mutableIntStateOf(1)
        private set

    /** Vero mentre si legge il biglietto del livello: il gioco è in pausa. */
    var isNoteOpen by mutableStateOf(false)
        private set
    private var wasPausedBeforeNote = false

    /** La storia che si sta leggendo, sopra a tutto il resto. */
    var reader: StoryReader? by mutableStateOf(null)
        private set

    /** Falso se il gioco è stato compilato senza la storia. */
    val hasStory: Boolean
        get() = story.chapters.isNotEmpty()

    /** Vuoti solo nei primi istanti, mentre si legge l'introduzione. */
    var sprites: Sprites? by mutableStateOf(null)
        private set

    init {
        viewModelScope.launch { sprites = withContext(Dispatchers.Default) { Sprites.load() } }
        viewModelScope.launch { controlSettings = controlStore.load() }
        viewModelScope.launch {
            introsRead = gameStore.loadIntrosRead()
            for (kind in AgentKind.entries) {
                levelsDone[kind] = gameStore.loadLevelsDone(kind)
                chosenLevels[kind] = nextLevel(kind)
            }
            gameStore.load()?.let(::resume)
        }
        // Si rilegge ogni volta che cambia la scelta.
        viewModelScope.launch { snapshotFlow { Triple(isIntroVisible, agentKind, level) }.collect { loadRecord() } }
    }

    fun closeOpening() {
        isOpeningOver = true
    }

    /** Quanti livelli sono stati finiti con quell'agente. */
    fun levelsDoneWith(kind: AgentKind) = levelsDone[kind] ?: 0

    fun hasFinishedWith(kind: AgentKind) = levelsDoneWith(kind) == levels.size

    /** Il primo livello ancora da finire. */
    private fun nextLevel(kind: AgentKind) = (levelsDoneWith(kind) + 1).coerceAtMost(levels.size)

    /** Livelli e dossier si aprono giocando, separatamente per ogni agente. */
    fun chooseAgent(kind: AgentKind) {
        agentKind = kind
        isLockHintVisible = false
    }

    fun chooseLevel(chosen: Int) {
        isLockHintVisible = chosen > levelsOpen
        if (!isLockHintVisible) level = chosen
    }

    private suspend fun loadRecord() {
        val game = loop.current
        record = if (isIntroVisible) gameStore.loadRecord(agentKind, level) else gameStore.loadRecord(game.agentKind, game.level)
    }

    /** Una partita salvata riprende dalla pausa. */
    private fun resume(saved: GameState) {
        if (!isIntroVisible) return
        agentKind = saved.agentKind
        // Chi aveva perso il percorso finale lo ritrova dall'inizio.
        loop = loopOf(Game(levels[saved.level - 1], saved).apply { retryRun() })
        level = saved.level
        isIntroVisible = false
    }

    /** Salva la partita, se è iniziata. */
    fun saveGame() {
        viewModelScope.launch { saveGameNow() }
    }

    suspend fun saveGameNow() {
        if (isIntroVisible) return
        val game = loop.current
        if (game.phase == Phase.WON) levelsDone[game.agentKind] = maxOf(levelsDoneWith(game.agentKind), game.level)
        gameStore.save(game)
        losses = gameStore.loadLosses()
        loadRecord()
    }

    /** La stanza evidenziata in ascensore, quando si gioca con la tastiera. */
    var selectedRoom by mutableIntStateOf(0)
        private set
    val keys = KeyControls()

    /** L'ultimo usato: si passa da uno all'altro senza scegliere niente. */
    var device by mutableStateOf(startDevice)
        private set

    /** Vero mentre si guida l'agente, e non un menu o la mappa. */
    val isInRoom: Boolean
        get() = !isIntroVisible && !isPaused && !loop.current.phase.isOver && loop.current.phase != Phase.IN_ELEVATOR

    /** Un dito sullo schermo: tornano i comandi del tocco. */
    fun useTouch() {
        if (device == InputDevice.TOUCH) return
        device = InputDevice.TOUCH
        keys.release()
    }

    /** Il tocco o l'Invio su un messaggio a tutto schermo. */
    fun confirm() {
        when {
            loop.current.isRunLost && !isIntroVisible -> loop.retryRun()
            // Finito l'ultimo livello si torna alla schermata iniziale.
            !isIntroVisible && loop.current.phase == Phase.WON && !hasNextLevel -> openMenu()
            isIntroVisible || loop.current.phase.isOver -> startNewGame()
            else -> isPaused = false
        }
    }

    /** Si riprova lo stesso livello con qualche minuto in più. */
    fun retryWithMoreTime() = startNewGame(Tuning.HELP_SECONDS)

    private fun startNewGame(extraSeconds: Int = 0) {
        if (!isIntroVisible && hasNextLevel) level = loop.current.level + 1
        loop = newLoop(extraSeconds)
        selectedRoom = 0
        isLockHintVisible = false
        isCipherOpen = false
        isIntroVisible = false
        isPaused = false
        // Si legge in ascensore, dove il tempo è fermo.
        readIntro()
    }

    /** Introduzione e comandi di un agente si leggono la prima volta che si gioca con lui. */
    private fun readIntro() {
        val agent = agentKind
        if (agent in introsRead) return
        introsRead += agent
        viewModelScope.launch { gameStore.saveIntroRead(agent) }
        page = MenuPage.HELP
        read(story.chapters.take(1))
    }

    private fun List<StoryPage>.ofAgent() = filter { it.agent == null || it.agent == agentKind }

    private fun read(chapters: List<List<StoryPage>>) {
        val pages = chapters.flatten().ofAgent()
        if (pages.isNotEmpty()) reader = StoryReader(pages)
    }

    /** Il capitolo che si scopre finendo un livello. */
    fun readChapter(level: Int) = read(story.chapters.drop(level).take(1))

    /** Come va a finire se il tempo scade nel percorso finale: è l'ultimo capitolo. */
    fun readLostEnding() = read(story.chapters.drop(levels.size + 1))

    /** Il dossier di un livello finito. Nel primo c'è anche l'introduzione, nell'ultimo anche l'altro finale. */
    fun readDossier(level: Int) {
        selectedDossier = level
        if (level > levelsDoneWith(agentKind)) return
        val first = if (level == 1) 0 else level
        val last = if (level == levels.size) level + 1 else level
        read(story.chapters.subList(first, last + 1))
    }

    /** La pagina che dà nome e immagine al dossier di un livello. */
    fun firstPageOf(level: Int): StoryPage? = story.chapters.getOrNull(level)?.ofAgent()?.firstOrNull()

    fun readNext() {
        reader?.next()
        if (reader?.isFinished == true) closeStory()
    }

    fun closeStory() {
        reader = null
    }

    /** Dalla schermata iniziale. Il dossier si apre dopo il primo livello. */
    fun open(chosen: MenuPage) {
        if (!isIntroVisible) return
        when (chosen) {
            MenuPage.CARD -> if (story.cardOf(agentKind) != null) page = chosen
            MenuPage.DOSSIER -> if (hasStory) openDossier()
            else -> page = chosen
        }
    }

    private fun openDossier() {
        isLockHintVisible = levelsDoneWith(agentKind) == 0
        if (isLockHintVisible) return
        selectedDossier = levelsDoneWith(agentKind)
        page = MenuPage.DOSSIER
    }

    fun closePage() {
        page = null
    }

    fun openNote() {
        if (loop.current.note == null) return
        wasPausedBeforeNote = isPaused
        isPaused = true
        isNoteOpen = true
    }

    /** Appena trovato si torna a giocare; riletto dalla pausa, si resta in pausa. */
    fun closeNote() {
        isNoteOpen = false
        isPaused = wasPausedBeforeNote
    }

    /** Si torna alla schermata iniziale, dove si cambiano agente e livello. */
    fun openMenu() {
        if (hasNextLevel) level = loop.current.level + 1
        isLockHintVisible = false
        loop.retryRun()
        isPaused = true
        saveGame()
        isIntroVisible = true
    }

    /** Vero nella schermata iniziale, se c'è ancora una partita da riprendere. */
    val canKeepGame: Boolean
        get() = isIntroVisible && loop.current.visitedRooms.isNotEmpty() && !loop.current.phase.isOver

    fun keepGame() {
        agentKind = loop.current.agentKind
        level = loop.current.level
        isIntroVisible = false
        isPaused = false
    }

    /** Il cifrario si apre in ascensore, a cabina ferma. */
    fun openCipher() {
        isCipherOpen = loop.current.phase == Phase.IN_ELEVATOR && loop.current.elevator.destination == null
    }

    fun closeCipher() {
        isCipherOpen = false
    }

    /** Vero se il tasto Indietro di Android deve chiudere qualcosa, e non uscire dal gioco. */
    val canGoBack: Boolean
        get() = isOpeningVisible || !isPaused || areControlsUnlocked || reader != null || page != null || isNoteOpen

    /** Il tasto Indietro o Esc durante la partita. */
    fun goBack() {
        when {
            isOpeningVisible -> closeOpening()
            reader != null -> closeStory()
            page != null -> closePage()
            isNoteOpen -> closeNote()
            isCipherOpen -> closeCipher()
            else -> pause()
        }
    }

    fun pause() {
        isPaused = true
        lockControls()
    }

    private val currentRooms: List<RoomMap>
        get() = levelsOf.getValue(loop.current.agentKind)[loop.current.level - 1]

    fun rooms(): List<MapRoom> = loop.current.toMap(currentRooms)

    /** Il nome della pianta di cui parla il biglietto. */
    fun roomIdOf(note: Note): String = currentRooms[note.roomIndex].plan.id

    /** Un tasto premuto o lasciato, sulla tastiera o sul [Gamepad]. */
    fun onKey(typed: Key, isDown: Boolean, from: InputDevice = InputDevice.KEYBOARD) {
        // Nel browser a schermo intero Esc arriva al browser, non al gioco.
        val key = if (typed == Key.P) Key.Escape else typed
        if (isDown) device = from
        val isNewPress = keys.onKey(key, isDown)
        if (!isNewPress) return
        if (isOpeningVisible) return closeOpening()
        if (reader != null) return onStoryKey(key)
        if (page == MenuPage.DOSSIER) return onDossierKey(key)
        if (page != null) return if (key in CONFIRM_KEYS + Key.Escape) closePage() else Unit
        if (isNoteOpen) return if (key in CONFIRM_KEYS + Key.I + Key.Escape) closeNote() else Unit
        when {
            key == Key.M -> audio.switchMusic()
            key == Key.N -> audio.switchSounds()
            isIntroVisible -> onMenuKey(key)
            key == Key.I && isPaused -> openNote()
            key == Key.T && canAskForTime -> retryWithMoreTime()
            key == Key.R && (isPaused || loop.current.phase.isOver) -> openMenu()
            key == Key.Escape && loop.current.phase.isOver -> openMenu()
            isPaused || loop.current.phase.isOver -> if (key in CONFIRM_KEYS + Key.Escape) confirm()
            key == Key.Escape -> goBack()
            isCipherOpen -> onCipherKey(key)
            key == Key.C -> openCipher()
            loop.current.phase == Phase.IN_ELEVATOR -> onElevatorKey(key)
        }
    }

    private fun onMenuKey(key: Key) {
        when (key) {
            in KeyControls.LEFT -> chooseAgent(AgentKind.ZERO)
            in KeyControls.RIGHT -> chooseAgent(AgentKind.X)
            in KeyControls.UP -> chooseLevel((level - 1).coerceAtLeast(1))
            in KeyControls.DOWN -> chooseLevel((level + 1).coerceAtMost(levels.size))
            in CONFIRM_KEYS -> confirm()
            Key.I -> open(MenuPage.CARD)
            Key.F -> open(MenuPage.DOSSIER)
            Key.H -> open(MenuPage.HELP)
            Key.C -> open(MenuPage.CREDITS)
            Key.Escape -> if (canKeepGame) keepGame()
        }
    }

    private fun onDossierKey(key: Key) {
        when (key) {
            in KeyControls.LEFT -> selectedDossier = (selectedDossier - 1).coerceAtLeast(1)
            in KeyControls.RIGHT -> selectedDossier = (selectedDossier + 1).coerceAtMost(levels.size)
            in CONFIRM_KEYS -> readDossier(selectedDossier)
            Key.Escape -> closePage()
        }
    }

    private fun onStoryKey(key: Key) {
        when (key) {
            in CONFIRM_KEYS -> readNext()
            Key.F -> reader?.openFacts()
            Key.Escape -> closeStory()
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

    private fun newLoop(extraSeconds: Int = 0) = loopOf(Game(levels[level - 1], seed = Random.nextLong(), agentKind, level, extraSeconds))

    private fun loopOf(game: Game) = GameLoop(game) { before, now ->
        playChanges(before, now, audio::play)
        if (before.note == null && now.note != null) openNote()
    }

    override fun onCleared() = audio.release()

    private companion object {
        val CONFIRM_KEYS = setOf(Key.Enter, Key.NumPadEnter)
    }
}
