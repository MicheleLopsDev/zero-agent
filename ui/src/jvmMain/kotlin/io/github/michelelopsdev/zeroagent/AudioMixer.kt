package io.github.michelelopsdev.zeroagent

/** Somma la musica e gli effetti in corso. Su Android lo fa il sistema. */
class AudioMixer(private val sounds: Map<Sound, ShortArray>, private val songs: Map<Music, ShortArray>) {
    private class Voice(val samples: ShortArray, var position: Int = 0)

    private val voices = mutableListOf<Voice>()
    private val songPositions = IntArray(Music.entries.size)
    private var wanted: Music? = null
    private var current: Music? = null
    private var volume = 0f

    @Synchronized
    fun play(sound: Sound) {
        voices += Voice(sounds.getValue(sound))
    }

    @Synchronized
    fun playMusic(music: Music?) {
        wanted = music
    }

    /** Prepara il prossimo pezzetto di audio. */
    @Synchronized
    fun fill(block: ShortArray) {
        for (index in block.indices) block[index] = nextMusicSample().toInt().toShort()
        for (voice in voices) {
            val count = minOf(block.size, voice.samples.size - voice.position)
            for (index in 0 until count) block[index] = (block[index] + voice.samples[voice.position + index]).coerceIn(-32768, 32767).toShort()
            voice.position += count
        }
        voices.removeAll { it.position == it.samples.size }
    }

    /** Un brano sfuma in un attimo prima di lasciare il posto a un altro: tagliato di netto farebbe uno scatto. */
    private fun nextMusicSample(): Float {
        volume = (volume + if (current == wanted) FADE_STEP else -FADE_STEP).coerceIn(0f, 1f)
        if (volume == 0f) current = wanted
        val music = current ?: return 0f
        val samples = songs.getValue(music)
        val position = songPositions[music.ordinal]
        songPositions[music.ordinal] = (position + 1) % samples.size
        return samples[position] * volume
    }

    private companion object {
        const val FADE_STEP = 1f / 1000 // circa 45 millesimi di secondo
    }
}
