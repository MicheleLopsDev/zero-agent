package io.github.michelelopsdev.zeroagent

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AudioMixerTest {
    /** Ogni effetto dura 3 campioni, ogni brano 5000. */
    private val mixer = AudioMixer(
        Sound.entries.associateWith { shortArrayOf(20000, 20000, 20000) },
        Music.entries.associateWith { music -> ShortArray(5000) { (1000 * (music.ordinal + 1)).toShort() } },
    )

    @Test
    fun `due effetti insieme si sommano senza superare il massimo, poi finiscono`() {
        mixer.play(Sound.JUMP)
        assertContentEquals(shortArrayOf(20000, 20000), mixer.next(2))
        mixer.play(Sound.STEP)
        assertContentEquals(shortArrayOf(32767, 20000, 20000, 0), mixer.next(4))
    }

    @Test
    fun `la musica si ripete, cambia sfumando e si ferma`() {
        mixer.playMusic(Music.TITLE)
        assertEquals(1000, mixer.next(12000).last())
        mixer.playMusic(Music.X_1)
        val change = mixer.next(3000)
        assertEquals(1000 * (Music.X_1.ordinal + 1), change.last().toInt())
        assertTrue(change.toList().zipWithNext().all { (a, b) -> abs(a - b) < 20 }, "C'è uno scatto")
        mixer.playMusic(null)
        assertEquals(0, mixer.next(3000).last())
    }

    private fun AudioMixer.next(count: Int) = ShortArray(count).also(::fill)
}
