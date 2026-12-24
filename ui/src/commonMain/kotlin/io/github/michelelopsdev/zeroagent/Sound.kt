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
        get() = audioUri(name, "wav")
}

/** Le musiche: ognuna si ripete finché serve. */
enum class Music {
    TITLE, ELEVATOR, CREDITS,

    // Il tema russo di Zero e quello americano di X: una variazione per livello, e una per quando il tempo stringe
    ZERO_1, ZERO_2, ZERO_3, ZERO_4, ZERO_HURRY,
    X_1, X_2, X_3, X_4, X_HURRY;

    val uri: String
        get() = audioUri("music_$name", "ogg")
}

private fun audioUri(name: String, extension: String) = Res.getUri("files/audio/${name.lowercase()}.$extension")
