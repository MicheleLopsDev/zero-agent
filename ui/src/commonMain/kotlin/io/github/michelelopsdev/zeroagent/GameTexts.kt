package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.core.Notice
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.notice_alarm
import io.github.michelelopsdev.zeroagent.resources.notice_battery_empty
import io.github.michelelopsdev.zeroagent.resources.notice_battery_found
import io.github.michelelopsdev.zeroagent.resources.notice_battery_full
import io.github.michelelopsdev.zeroagent.resources.notice_caught
import io.github.michelelopsdev.zeroagent.resources.notice_door_locked
import io.github.michelelopsdev.zeroagent.resources.notice_extra_time
import io.github.michelelopsdev.zeroagent.resources.notice_fragment_found
import io.github.michelelopsdev.zeroagent.resources.notice_nothing_found
import io.github.michelelopsdev.zeroagent.resources.notice_rival_coming
import io.github.michelelopsdev.zeroagent.resources.notice_terminal_locked
import io.github.michelelopsdev.zeroagent.resources.notice_terminal_unlocked
import io.github.michelelopsdev.zeroagent.resources.room_archivio_verticale
import io.github.michelelopsdev.zeroagent.resources.room_centrale_elettrica
import io.github.michelelopsdev.zeroagent.resources.room_deposito_microfilm
import io.github.michelelopsdev.zeroagent.resources.room_protocollo
import io.github.michelelopsdev.zeroagent.resources.room_sala_cartografica
import io.github.michelelopsdev.zeroagent.resources.room_sala_trasmissioni
import io.github.michelelopsdev.zeroagent.resources.room_telescriventi
import org.jetbrains.compose.resources.StringResource

fun roomName(id: String): StringResource = when (id) {
    "protocollo" -> Res.string.room_protocollo
    "archivio-verticale" -> Res.string.room_archivio_verticale
    "telescriventi" -> Res.string.room_telescriventi
    "centrale-elettrica" -> Res.string.room_centrale_elettrica
    "sala-cartografica" -> Res.string.room_sala_cartografica
    "deposito-microfilm" -> Res.string.room_deposito_microfilm
    "sala-trasmissioni" -> Res.string.room_sala_trasmissioni
    else -> error("Manca il nome della stanza $id")
}

fun noticeText(notice: Notice): StringResource = when (notice) {
    Notice.FRAGMENT_FOUND -> Res.string.notice_fragment_found
    Notice.EXTRA_TIME -> Res.string.notice_extra_time
    Notice.BATTERY_FOUND -> Res.string.notice_battery_found
    Notice.BATTERY_FULL -> Res.string.notice_battery_full
    Notice.BATTERY_EMPTY -> Res.string.notice_battery_empty
    Notice.ALARM -> Res.string.notice_alarm
    Notice.NOTHING_FOUND -> Res.string.notice_nothing_found
    Notice.TERMINAL_UNLOCKED -> Res.string.notice_terminal_unlocked
    Notice.TERMINAL_LOCKED -> Res.string.notice_terminal_locked
    Notice.RIVAL_COMING -> Res.string.notice_rival_coming
    Notice.DOOR_LOCKED -> Res.string.notice_door_locked
    Notice.CAUGHT -> Res.string.notice_caught
}
