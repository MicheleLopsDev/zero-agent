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
        for (uri in uris) {
            val format = AudioSystem.getAudioFileFormat(URI(uri).toURL()).format
            assertEquals(listOf(22050, 16, 1), listOf(format.sampleRate.toInt(), format.sampleSizeInBits, format.channels), uri)
            assertTrue(readSamples(uri).maxOf { abs(it.toInt()) } in 1000..25000, uri)
        }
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
