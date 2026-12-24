package io.github.michelelopsdev.zeroagent

import java.net.URI
import java.nio.ByteBuffer
import java.nio.ByteOrder
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.LineUnavailableException
import javax.sound.sampled.SourceDataLine
import kotlin.concurrent.thread

/** Una sola uscita audio, riempita di continuo da un thread suo. Se il PC non ne ha una, il gioco resta muto. */
class DesktopAudioPlayer : AudioPlayer {
    private val mixer = AudioMixer(
        Sound.entries.associateWith { readSamples(it.uri) },
        Music.entries.associateWith { readSamples(it.uri) },
    )

    @Volatile
    private var isReleased = false

    init {
        val line = openLine()
        if (line != null) thread(isDaemon = true, name = "audio", priority = Thread.MAX_PRIORITY) { line.use(::playUntilReleased) }
    }

    override fun play(sound: Sound) = mixer.play(sound)

    override fun playMusic(music: Music?) = mixer.playMusic(music)

    override fun release() {
        isReleased = true
    }

    private fun playUntilReleased(line: SourceDataLine) {
        val samples = ShortArray(BLOCK_SAMPLES)
        val bytes = ByteBuffer.allocate(BLOCK_SAMPLES * Short.SIZE_BYTES).order(ByteOrder.LITTLE_ENDIAN)
        line.start()
        while (!isReleased) {
            mixer.fill(samples)
            bytes.asShortBuffer().put(samples)
            // Aspetta da sola che ci sia posto: è lei a dare il ritmo.
            line.write(bytes.array(), 0, bytes.capacity())
        }
    }

    private fun openLine(): SourceDataLine? = try {
        AudioSystem.getSourceDataLine(FORMAT).apply { open(FORMAT, BUFFER_BYTES) }
    } catch (_: LineUnavailableException) {
        null
    } catch (_: IllegalArgumentException) {
        // Java risponde così quando non c'è nessuna scheda audio.
        null
    }

    private companion object {
        const val RATE = 22050f
        const val BLOCK_SAMPLES = 220 // 10 millesimi di secondo

        // 80 millesimi: di più i suoni arrivano in ritardo, di meno possono interrompersi.
        const val BUFFER_BYTES = BLOCK_SAMPLES * Short.SIZE_BYTES * 8
        val FORMAT = AudioFormat(RATE, 16, 1, true, false)
    }
}

/** Legge un file intero: gli effetti sono WAV, le musiche Ogg. */
internal fun readSamples(uri: String): ShortArray {
    val url = URI(uri).toURL()
    if (uri.endsWith(".ogg")) return decodeOgg(url.readBytes())
    val bytes = AudioSystem.getAudioInputStream(url).use { it.readAllBytes() }
    return ShortArray(bytes.size / Short.SIZE_BYTES).also { ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(it) }
}
