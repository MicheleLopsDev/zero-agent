package io.github.michelelopsdev.zeroagent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val hasMusicKey = booleanPreferencesKey("has_music")
private val hasSoundsKey = booleanPreferencesKey("has_sounds")

/** Decide cosa si sente: rispetta le scelte del giocatore e tace quando il gioco non è in primo piano. */
class GameAudio(private val data: DataStore<Preferences>, private val scope: CoroutineScope, loadPlayer: () -> AudioPlayer) {
    var hasMusic by mutableStateOf(true)
        private set
    var hasSounds by mutableStateOf(true)
        private set

    /** Vuoto finché i suoni non sono pronti. */
    private var player: AudioPlayer? = null
    private var music: Music? = null
    private var isAwake = false

    init {
        scope.launch {
            val saved = data.data.first()
            hasMusic = saved[hasMusicKey] ?: true
            hasSounds = saved[hasSoundsKey] ?: true
            player = withContext(Dispatchers.Default) { loadPlayer() }
            updateMusic()
        }
    }

    fun play(sound: Sound) {
        if (hasSounds && isAwake) player?.play(sound)
    }

    fun playMusic(music: Music?) {
        this.music = music
        updateMusic()
    }

    /** Il gioco è tornato in primo piano. */
    fun wake() {
        isAwake = true
        updateMusic()
    }

    fun sleep() {
        isAwake = false
        updateMusic()
    }

    fun switchMusic() {
        hasMusic = !hasMusic
        updateMusic()
        save()
    }

    fun switchSounds() {
        hasSounds = !hasSounds
        play(Sound.FOUND)
        save()
    }

    fun release() {
        player?.release()
        player = null
    }

    private fun updateMusic() {
        player?.playMusic(music.takeIf { hasMusic && isAwake })
    }

    private fun save() {
        scope.launch {
            data.edit { saved ->
                saved[hasMusicKey] = hasMusic
                saved[hasSoundsKey] = hasSounds
            }
        }
    }
}
