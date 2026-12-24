package io.github.michelelopsdev.zeroagent

/** Ciò che cambia tra Android e PC. Crearlo carica tutti i suoni: va fatto fuori dal thread dello schermo. */
interface AudioPlayer {
    fun play(sound: Sound)

    /** Il brano riprende da dove era rimasto; null lo ferma. */
    fun playMusic(music: Music?)

    /** Dopo non si può più usare. */
    fun release()
}
