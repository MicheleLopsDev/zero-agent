package io.github.michelelopsdev.zeroagent

import java.net.URI
import javax.sound.sampled.AudioSystem
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AudioFilesTest {
    private val uris = Sound.entries.map { it.uri } + Music.entries.map { it.uri }

    @Test
    fun `ogni effetto e ogni brano ha il suo file, nel formato giusto e senza distorsione`() {
        for (sound in Sound.entries) {
            val format = AudioSystem.getAudioFileFormat(URI(sound.uri).toURL()).format
            assertEquals(listOf(22050, 16, 1), listOf(format.sampleRate.toInt(), format.sampleSizeInBits, format.channels), sound.name)
        }
        for (uri in uris) {
            assertTrue(readSamples(uri).maxOf { abs(it.toInt()) } in 1000..25000, uri)
        }
    }

    /** Le misure sono quelle scritte in genera.py: se manca anche solo un pezzetto alla fine, la ripetizione inciampa. */
    @Test
    fun `una musica dura esattamente le sue battute`() {
        val tempos = mapOf(Music.ZERO_1 to 100, Music.ZERO_4 to 134, Music.ZERO_HURRY to 172, Music.X_1 to 92, Music.X_4 to 126, Music.X_HURRY to 164)
        for ((music, tempo) in tempos) assertEquals(32 * 3 * 60.0 / tempo, readSamples(music.uri).size / 22050.0, 0.001, music.name)
    }

    @Test
    fun `quando un brano ricomincia non c'è uno scatto`() {
        for (music in Music.entries) {
            val samples = readSamples(music.uri)
            val largestStep = samples.toList().zipWithNext().maxOf { (a, b) -> abs(a - b) }
            assertTrue(abs(samples.first() - samples.last()) <= largestStep, music.name)
        }
    }

    @Test
    fun `senza scheda audio il gioco parte lo stesso`() {
        val player = DesktopAudioPlayer()
        player.playMusic(Music.TITLE)
        player.play(Sound.JUMP)
        player.release()
    }
}
