package io.github.michelelopsdev.zeroagent

import androidx.annotation.StringRes
import io.github.michelelopsdev.zeroagent.core.Notice

@StringRes
fun roomName(id: String): Int = when (id) {
    "protocollo" -> R.string.room_protocollo
    "archivio-verticale" -> R.string.room_archivio_verticale
    "telescriventi" -> R.string.room_telescriventi
    "centrale-elettrica" -> R.string.room_centrale_elettrica
    "sala-cartografica" -> R.string.room_sala_cartografica
    "deposito-microfilm" -> R.string.room_deposito_microfilm
    "sala-trasmissioni" -> R.string.room_sala_trasmissioni
    else -> error("Manca il nome della stanza $id")
}

@StringRes
fun noticeText(notice: Notice): Int = when (notice) {
    Notice.FRAGMENT_FOUND -> R.string.notice_fragment_found
    Notice.EXTRA_TIME -> R.string.notice_extra_time
    Notice.ALARM -> R.string.notice_alarm
    Notice.NOTHING_FOUND -> R.string.notice_nothing_found
    Notice.TERMINAL_UNLOCKED -> R.string.notice_terminal_unlocked
    Notice.TERMINAL_LOCKED -> R.string.notice_terminal_locked
    Notice.RIVAL_COMING -> R.string.notice_rival_coming
    Notice.DOOR_LOCKED -> R.string.notice_door_locked
    Notice.CAUGHT -> R.string.notice_caught
}
