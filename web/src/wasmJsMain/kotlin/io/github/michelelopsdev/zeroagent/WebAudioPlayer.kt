package io.github.michelelopsdev.zeroagent

import kotlinx.browser.window
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.await
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import org.khronos.webgl.ArrayBuffer
import org.w3c.dom.events.Event
import org.w3c.fetch.Response

/** Gli effetti si scaricano subito, ogni musica solo quando serve. */
class WebAudioPlayer : AudioPlayer {
    private class Playing(val source: AudioBufferSourceNode, val startedAt: Double)

    private val context = AudioContext()
    private val scope = MainScope()
    private val effects = mutableMapOf<Sound, AudioBuffer>()
    private val songs = mutableMapOf<Music, AudioBuffer>()

    /** Da dove riprende ogni brano, in secondi. */
    private val positions = mutableMapOf<Music, Double>()
    private var wanted: Music? = null
    private var playing: Playing? = null

    /** Il browser tace finché chi gioca non tocca la pagina o preme un tasto. */
    private val wake: (Event) -> Unit = { context.resume() }

    init {
        for (type in WAKE_EVENTS) window.addEventListener(type, wake, true)
        for (sound in Sound.entries) scope.launch { load(sound.uri)?.let { effects[sound] = it } }
    }

    override fun play(sound: Sound) {
        // Da fermo il browser li terrebbe in coda, per poi suonarli tutti insieme.
        if (context.state != "running") return
        effects[sound]?.let { start(it, isLooping = false, offset = 0.0) }
    }

    override fun playMusic(music: Music?) {
        if (music == wanted) return
        stopMusic()
        wanted = music
        if (music != null) scope.launch { startMusic(music) }
    }

    override fun release() {
        for (type in WAKE_EVENTS) window.removeEventListener(type, wake, true)
        scope.cancel()
        context.close()
    }

    private suspend fun startMusic(music: Music) {
        val song = songs[music] ?: load(music.uri) ?: return
        songs[music] = song
        // Mentre si scaricava può essere cambiato il brano, o essere già partito questo.
        if (wanted != music || playing != null) return
        val position = positions[music] ?: 0.0
        playing = Playing(start(song, isLooping = true, position), context.currentTime - position)
    }

    private fun stopMusic() {
        val music = wanted ?: return
        val current = playing ?: return
        positions[music] = (context.currentTime - current.startedAt) % songs.getValue(music).duration
        current.source.stop()
        playing = null
    }

    private fun start(sound: AudioBuffer, isLooping: Boolean, offset: Double) = context.createBufferSource().apply {
        buffer = sound
        loop = isLooping
        connect(context.destination)
        start(0.0, offset)
    }

    /** Null se il file non arriva o il browser non ne conosce il formato: il gioco continua senza quel suono. */
    private suspend fun load(uri: String): AudioBuffer? = try {
        // `uri` parte dall'indirizzo della pagina e sbaglia se finisce con index.html, come su itch.io.
        val path = "composeResources" + uri.substringAfterLast("composeResources")
        val response = window.fetch(path).await<Response>()
        context.decodeAudioData(response.arrayBuffer().await<ArrayBuffer>()).await<AudioBuffer>()
    } catch (error: CancellationException) {
        throw error
    } catch (error: Throwable) {
        println("Audio non disponibile: $uri, ${error.message}")
        null
    }

    private companion object {
        val WAKE_EVENTS = listOf("pointerdown", "pointerup", "keydown")
    }
}
