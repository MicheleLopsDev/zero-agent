package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.AgentKind
import kotlinx.serialization.Serializable

/** Tutto quello che il gioco racconta. Senza la cartella della storia è vuoto. */
@Serializable
data class Story(
    /** Le scene che si vedono da sole all'avvio, prima del titolo. */
    val opening: List<OpeningScene> = emptyList(),
    /** Il primo è l'introduzione, poi uno per ogni livello finito, infine quello del percorso finale perso. */
    val chapters: List<List<StoryPage>> = emptyList(),
    val cards: List<AgentCard> = emptyList(),
    val goals: List<Goal> = emptyList(),
    /** Le battute degli incontri con il rivale: [Talk.number] è l'incontro nel livello, da 1. */
    val meetings: List<Talk> = emptyList(),
    /** Le battute del percorso finale: [Talk.number] è la stanza, da 1. */
    val runTalks: List<Talk> = emptyList(),
    val notes: List<NoteText> = emptyList(),
    /** Le parti dei crediti che anticiperebbero la storia: fatti veri, fonti, foto. */
    val credits: List<CreditSection> = emptyList(),
) {
    fun cardOf(agent: AgentKind): AgentCard? = cards.find { it.agent == agent }

    fun noteOf(agent: AgentKind, level: Int): NoteText? = notes.find { it.agent == agent && it.level == level }

    fun goalOf(agent: AgentKind, level: Int): Goal? = goals.find { it.agent == agent && it.level == level }
}

/** Un disegno a tutto schermo con una frase. */
@Serializable
data class OpeningScene(val image: String, val text: String, val seconds: Float)

/** I tipi di pagina. [HISTORY] ha un'etichetta, così ciò che è vero non si confonde con ciò che è inventato. */
enum class PageKind { SCENE, DOCUMENT, HISTORY, COMIC }

/** Il movimento di una vignetta. */
enum class PageEffect { SHAKE, FLASH, ZOOM }

enum class PageMusic { SILENCE, CALM, TENSE, CREDITS }

/**
 * Una pagina della storia. Nel testo, ciò che sta tra [[ e ]] è cancellato in nero finché non si scopre.
 * Senza [agent] la vedono entrambi gli agenti.
 */
@Serializable
data class StoryPage(
    val kind: PageKind,
    val title: String,
    val text: String,
    val image: String,
    val agent: AgentKind? = null,
    /** Una riga scritta a mano dall'agente X in fondo al foglio. */
    val note: String? = null,
    /** Che cosa accadde davvero: si apre solo a richiesta. */
    val facts: StoryPage? = null,
    /** I fumetti di una vignetta, nell'ordine in cui compaiono. */
    val lines: List<Line> = emptyList(),
    val effect: PageEffect? = null,
    val music: PageMusic = PageMusic.SILENCE,
)

/** Una battuta: [agent] è chi parla. */
@Serializable
data class Line(val agent: AgentKind, val text: String)

/** Le battute tra i due nelle stanze, quando si gioca con [agent]. */
@Serializable
data class Talk(val agent: AgentKind, val level: Int, val number: Int, val lines: List<Line>)

/** Che cosa deve fare [agent] in un livello, e che cosa ha ottenuto alla fine. */
@Serializable
data class Goal(val agent: AgentKind, val level: Int, val goal: String, val result: String)

/** La scheda personale di un agente. */
@Serializable
data class AgentCard(val agent: AgentKind, val name: String, val image: String, val rows: List<CardRow>)

@Serializable
data class CardRow(val label: String, val text: String)

/** La riga personale del biglietto che [agent] trova in un livello, e la firma. */
@Serializable
data class NoteText(val agent: AgentKind, val level: Int, val text: String, val signature: String = "")

@Serializable
data class CreditSection(val title: String, val text: String)
