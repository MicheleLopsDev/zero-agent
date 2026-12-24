package io.github.michelelopsdev.zeroagent

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.SoundPool

/** Effetti con SoundPool, pronti in memoria; musica con MediaPlayer, letta un po' alla volta. */
class AndroidAudioPlayer(context: Context) : AudioPlayer {
    private val assets = context.assets
    private val audioManager = context.getSystemService(AudioManager::class.java)

    private val effects = SoundPool.Builder().setMaxStreams(8).setAudioAttributes(gameAudio(AudioAttributes.CONTENT_TYPE_SONIFICATION)).build()
    private val effectIds = Sound.entries.associateWith { sound -> open(sound.uri).use { effects.load(it, 1) } }

    private val songs = Music.entries.associateWith { music ->
        MediaPlayer().apply {
            setAudioAttributes(gameAudio(AudioAttributes.CONTENT_TYPE_MUSIC))
            open(music.uri).use(::setDataSource)
            isLooping = true
            prepare()
        }
    }
    private var current: MediaPlayer? = null

    /** Con una telefonata o un'altra app che suona la nostra musica si ferma; per gli avvisi brevi la abbassa Android. */
    private val focus = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
        .setAudioAttributes(gameAudio(AudioAttributes.CONTENT_TYPE_MUSIC))
        .setOnAudioFocusChangeListener { change ->
            when (change) {
                AudioManager.AUDIOFOCUS_GAIN -> current?.start()
                AudioManager.AUDIOFOCUS_LOSS, AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> current?.pause()
            }
        }
        .build()

    override fun play(sound: Sound) {
        effects.play(effectIds.getValue(sound), 1f, 1f, 1, 0, 1f)
    }

    override fun playMusic(music: Music?) {
        val next = songs[music]
        if (next === current) return
        current?.pause()
        current = next
        when {
            next == null -> audioManager.abandonAudioFocusRequest(focus)
            audioManager.requestAudioFocus(focus) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED -> next.start()
        }
    }

    override fun release() {
        playMusic(null)
        songs.values.forEach(MediaPlayer::release)
        effects.release()
    }

    private fun open(uri: String) = assets.openFd(uri.removePrefix("file:///android_asset/"))

    private fun gameAudio(contentType: Int) =
        AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(contentType).build()
}
