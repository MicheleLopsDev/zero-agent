package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.resources.Res

/** Gli effetti sonori. Li crea strumenti/audio/genera.py. */
enum class Sound {
    // Movimento
    STEP, JUMP, SOMERSAULT, DASH, LAND, GRAB, LIFT, DOOR, ELEVATOR,

    // Ricerca e terminali
    SEARCH, FOUND, NOTHING, ALARM, UNLOCKED, ROOM_DONE, LOCKED,

    // Pericoli
    ROBOT_ALERT, BEAM_CHARGE, BEAM, CRACKLE, SPARK, SHOCK, RIVAL, CAUGHT, FALL, LEVER, TRAPDOOR,

    // Poteri
    EMP, VANISH, BONUS, DENIED,

    // Tempo, cifrario e fine del livello
    TIME_WARNING, HEARTBEAT, RING_TURN, RING_SOLVED, CIPHER_SOLVED, WON, LOST;

    val uri: String
        get() = audioUri(name)
}

/** Le musiche: ognuna si ripete finché serve. */
enum class Music {
    TITLE, ELEVATOR, ROOMS, HURRY, CREDITS;

    val uri: String
        get() = audioUri("music_$name")
}

private fun audioUri(name: String) = Res.getUri("files/audio/${name.lowercase()}.wav")
