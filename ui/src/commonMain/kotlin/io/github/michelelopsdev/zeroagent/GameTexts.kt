package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.core.Bonus
import io.github.michelelopsdev.zeroagent.core.Cell
import io.github.michelelopsdev.zeroagent.core.Content
import io.github.michelelopsdev.zeroagent.core.Notice
import io.github.michelelopsdev.zeroagent.core.Upgrade
import io.github.michelelopsdev.zeroagent.resources.Res
import io.github.michelelopsdev.zeroagent.resources.action_transmit
import io.github.michelelopsdev.zeroagent.resources.action_unlock
import io.github.michelelopsdev.zeroagent.resources.button_search
import io.github.michelelopsdev.zeroagent.resources.ic_alarm
import io.github.michelelopsdev.zeroagent.resources.ic_battery
import io.github.michelelopsdev.zeroagent.resources.ic_decoder
import io.github.michelelopsdev.zeroagent.resources.ic_grapple
import io.github.michelelopsdev.zeroagent.resources.ic_jammer
import io.github.michelelopsdev.zeroagent.resources.ic_lift_remote
import io.github.michelelopsdev.zeroagent.resources.ic_lure
import io.github.michelelopsdev.zeroagent.resources.ic_map
import io.github.michelelopsdev.zeroagent.resources.ic_pass_key
import io.github.michelelopsdev.zeroagent.resources.ic_scanner
import io.github.michelelopsdev.zeroagent.resources.ic_shield
import io.github.michelelopsdev.zeroagent.resources.ic_time
import io.github.michelelopsdev.zeroagent.resources.notice_alarm
import io.github.michelelopsdev.zeroagent.resources.notice_battery_empty
import io.github.michelelopsdev.zeroagent.resources.notice_battery_found
import io.github.michelelopsdev.zeroagent.resources.notice_caught
import io.github.michelelopsdev.zeroagent.resources.notice_decoder_found
import io.github.michelelopsdev.zeroagent.resources.notice_door_locked
import io.github.michelelopsdev.zeroagent.resources.notice_extra_time
import io.github.michelelopsdev.zeroagent.resources.notice_grapple_found
import io.github.michelelopsdev.zeroagent.resources.notice_grapple_used
import io.github.michelelopsdev.zeroagent.resources.notice_hands_full
import io.github.michelelopsdev.zeroagent.resources.notice_hint_used
import io.github.michelelopsdev.zeroagent.resources.notice_jammer_found
import io.github.michelelopsdev.zeroagent.resources.notice_jammer_used
import io.github.michelelopsdev.zeroagent.resources.notice_jammer_useless
import io.github.michelelopsdev.zeroagent.resources.notice_keep_still
import io.github.michelelopsdev.zeroagent.resources.notice_lift_remote_found
import io.github.michelelopsdev.zeroagent.resources.notice_lure_found
import io.github.michelelopsdev.zeroagent.resources.notice_lure_used
import io.github.michelelopsdev.zeroagent.resources.notice_lure_useless
import io.github.michelelopsdev.zeroagent.resources.notice_map_found
import io.github.michelelopsdev.zeroagent.resources.notice_nothing_found
import io.github.michelelopsdev.zeroagent.resources.notice_pass_key_found
import io.github.michelelopsdev.zeroagent.resources.notice_pass_key_useless
import io.github.michelelopsdev.zeroagent.resources.notice_rival_coming
import io.github.michelelopsdev.zeroagent.resources.notice_rival_near
import io.github.michelelopsdev.zeroagent.resources.notice_room_done
import io.github.michelelopsdev.zeroagent.resources.notice_run_started
import io.github.michelelopsdev.zeroagent.resources.notice_scanner_found
import io.github.michelelopsdev.zeroagent.resources.notice_scanner_used
import io.github.michelelopsdev.zeroagent.resources.notice_shield_found
import io.github.michelelopsdev.zeroagent.resources.notice_shield_used
import io.github.michelelopsdev.zeroagent.resources.notice_shocked
import io.github.michelelopsdev.zeroagent.resources.notice_terminal_locked
import io.github.michelelopsdev.zeroagent.resources.notice_terminal_unlocked
import io.github.michelelopsdev.zeroagent.resources.rival_x
import io.github.michelelopsdev.zeroagent.resources.rival_zero
import io.github.michelelopsdev.zeroagent.resources.room_archivio_segreto
import io.github.michelelopsdev.zeroagent.resources.room_archivio_verticale
import io.github.michelelopsdev.zeroagent.resources.room_caldaie
import io.github.michelelopsdev.zeroagent.resources.room_caveau
import io.github.michelelopsdev.zeroagent.resources.room_centrale_elettrica
import io.github.michelelopsdev.zeroagent.resources.room_centralino
import io.github.michelelopsdev.zeroagent.resources.room_cisterna
import io.github.michelelopsdev.zeroagent.resources.room_deposito_microfilm
import io.github.michelelopsdev.zeroagent.resources.room_galleria_del_vento
import io.github.michelelopsdev.zeroagent.resources.room_hangar
import io.github.michelelopsdev.zeroagent.resources.room_magazzino
import io.github.michelelopsdev.zeroagent.resources.room_mensa
import io.github.michelelopsdev.zeroagent.resources.room_officina
import io.github.michelelopsdev.zeroagent.resources.room_poligono
import io.github.michelelopsdev.zeroagent.resources.room_posto_di_comando
import io.github.michelelopsdev.zeroagent.resources.room_pozzo_di_ventilazione
import io.github.michelelopsdev.zeroagent.resources.room_protocollo
import io.github.michelelopsdev.zeroagent.resources.room_sala_calcolatori
import io.github.michelelopsdev.zeroagent.resources.room_sala_cartografica
import io.github.michelelopsdev.zeroagent.resources.room_sala_di_controllo
import io.github.michelelopsdev.zeroagent.resources.room_sala_macchine
import io.github.michelelopsdev.zeroagent.resources.room_corridoio_blindato
import io.github.michelelopsdev.zeroagent.resources.room_pozzo_dei_cavi
import io.github.michelelopsdev.zeroagent.resources.room_sala_operativa
import io.github.michelelopsdev.zeroagent.resources.room_sala_radar
import io.github.michelelopsdev.zeroagent.resources.room_sala_trasmissioni
import io.github.michelelopsdev.zeroagent.resources.room_telescriventi
import io.github.michelelopsdev.zeroagent.resources.room_torre_radio
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource

fun roomName(id: String): StringResource = when (id) {
    "protocollo" -> Res.string.room_protocollo
    "archivio-verticale" -> Res.string.room_archivio_verticale
    "telescriventi" -> Res.string.room_telescriventi
    "centrale-elettrica" -> Res.string.room_centrale_elettrica
    "sala-cartografica" -> Res.string.room_sala_cartografica
    "deposito-microfilm" -> Res.string.room_deposito_microfilm
    "sala-trasmissioni" -> Res.string.room_sala_trasmissioni
    "sala-calcolatori" -> Res.string.room_sala_calcolatori
    "galleria-del-vento" -> Res.string.room_galleria_del_vento
    "torre-radio" -> Res.string.room_torre_radio
    "officina" -> Res.string.room_officina
    "magazzino" -> Res.string.room_magazzino
    "sala-di-controllo" -> Res.string.room_sala_di_controllo
    "sala-macchine" -> Res.string.room_sala_macchine
    "cisterna" -> Res.string.room_cisterna
    "centralino" -> Res.string.room_centralino
    "hangar" -> Res.string.room_hangar
    "caveau" -> Res.string.room_caveau
    "posto-di-comando" -> Res.string.room_posto_di_comando
    "sala-radar" -> Res.string.room_sala_radar
    "caldaie" -> Res.string.room_caldaie
    "mensa" -> Res.string.room_mensa
    "poligono" -> Res.string.room_poligono
    "pozzo-di-ventilazione" -> Res.string.room_pozzo_di_ventilazione
    "archivio-segreto" -> Res.string.room_archivio_segreto
    "corridoio-blindato-zero", "corridoio-blindato-x" -> Res.string.room_corridoio_blindato
    "pozzo-dei-cavi-zero", "pozzo-dei-cavi-x" -> Res.string.room_pozzo_dei_cavi
    "sala-operativa-zero", "sala-operativa-x" -> Res.string.room_sala_operativa
    else -> error("Manca il nome della stanza $id")
}

fun noticeText(notice: Notice): StringResource = when (notice) {
    Notice.EXTRA_TIME -> Res.string.notice_extra_time
    Notice.BATTERY_FOUND -> Res.string.notice_battery_found
    Notice.BATTERY_EMPTY -> Res.string.notice_battery_empty
    Notice.KEEP_STILL -> Res.string.notice_keep_still
    Notice.MAP_FOUND -> Res.string.notice_map_found
    Notice.SHIELD_FOUND -> Res.string.notice_shield_found
    Notice.GRAPPLE_FOUND -> Res.string.notice_grapple_found
    Notice.JAMMER_FOUND -> Res.string.notice_jammer_found
    Notice.SCANNER_FOUND -> Res.string.notice_scanner_found
    Notice.SCANNER_USED -> Res.string.notice_scanner_used
    Notice.LURE_FOUND -> Res.string.notice_lure_found
    Notice.LURE_USED -> Res.string.notice_lure_used
    Notice.LURE_USELESS -> Res.string.notice_lure_useless
    Notice.PASS_KEY_FOUND -> Res.string.notice_pass_key_found
    Notice.PASS_KEY_USELESS -> Res.string.notice_pass_key_useless
    Notice.HANDS_FULL -> Res.string.notice_hands_full
    Notice.SHIELD_USED -> Res.string.notice_shield_used
    Notice.GRAPPLE_USED -> Res.string.notice_grapple_used
    Notice.JAMMER_USED -> Res.string.notice_jammer_used
    Notice.JAMMER_USELESS -> Res.string.notice_jammer_useless
    Notice.DECODER_FOUND -> Res.string.notice_decoder_found
    Notice.LIFT_REMOTE_FOUND -> Res.string.notice_lift_remote_found
    Notice.ROOM_DONE -> Res.string.notice_room_done
    Notice.RIVAL_NEAR -> Res.string.notice_rival_near
    Notice.ALARM -> Res.string.notice_alarm
    Notice.NOTHING_FOUND -> Res.string.notice_nothing_found
    Notice.TERMINAL_UNLOCKED -> Res.string.notice_terminal_unlocked
    Notice.TERMINAL_LOCKED -> Res.string.notice_terminal_locked
    Notice.RIVAL_COMING -> Res.string.notice_rival_coming
    Notice.RUN_STARTED -> Res.string.notice_run_started
    Notice.DOOR_LOCKED -> Res.string.notice_door_locked
    Notice.HINT_USED -> Res.string.notice_hint_used
    Notice.CAUGHT -> Res.string.notice_caught
    Notice.SHOCKED -> Res.string.notice_shocked
}

/** Il nome con cui gli avvisi annunciano il rivale. */
fun rivalName(rival: AgentKind): StringResource = if (rival == AgentKind.ZERO) Res.string.rival_zero else Res.string.rival_x

/** Cosa si fa tenendo premuto il tasto di ricerca. */
fun searchLabel(reachable: Cell): StringResource = when (reachable) {
    Cell.TERMINAL -> Res.string.action_unlock
    Cell.CONSOLE -> Res.string.action_transmit
    else -> Res.string.button_search
}

fun bonusIcon(bonus: Bonus): DrawableResource = when (bonus) {
    Bonus.SHIELD -> Res.drawable.ic_shield
    Bonus.GRAPPLE -> Res.drawable.ic_grapple
    Bonus.JAMMER -> Res.drawable.ic_jammer
    Bonus.SCANNER -> Res.drawable.ic_scanner
    Bonus.LURE -> Res.drawable.ic_lure
    Bonus.PASS_KEY -> Res.drawable.ic_pass_key
}

fun upgradeIcon(upgrade: Upgrade): DrawableResource = when (upgrade) {
    Upgrade.DECODER -> Res.drawable.ic_decoder
    Upgrade.LIFT_REMOTE -> Res.drawable.ic_lift_remote
}

/** Ciò che lo scanner mostra sopra un mobile. */
fun contentIcon(content: Content): DrawableResource = when (content) {
    Content.EXTRA_TIME -> Res.drawable.ic_time
    Content.BATTERY -> Res.drawable.ic_battery
    Content.MAP -> Res.drawable.ic_map
    Content.ALARM -> Res.drawable.ic_alarm
    Content.SHIELD -> Res.drawable.ic_shield
    Content.GRAPPLE -> Res.drawable.ic_grapple
    Content.JAMMER -> Res.drawable.ic_jammer
    Content.SCANNER -> Res.drawable.ic_scanner
    Content.LURE -> Res.drawable.ic_lure
    Content.PASS_KEY -> Res.drawable.ic_pass_key
    Content.DECODER -> Res.drawable.ic_decoder
    Content.LIFT_REMOTE -> Res.drawable.ic_lift_remote
}
