package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.AgentKind
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** I tipi di pagina: decidono l'etichetta, così ciò che è inventato non si confonde con la storia vera. */
enum class PageKind { SCENE, DOCUMENT, HISTORY }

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
    /** Cosa mostra davvero una foto, con autore e provenienza. */
    val credit: String? = null,
    /** Che cosa accadde davvero: si apre solo a richiesta. */
    val facts: StoryPage? = null,
)

/**
 * La storia sta in una cartella a parte, fuori dal repository per non anticipare niente (docs/27-storia-nel-gioco.md).
 * Se la cartella manca il gioco si compila e funziona lo stesso, senza storia.
 */
object StoryLibrary {
    /** I capitoli: il primo è l'introduzione, poi uno per ogni livello finito. Le lingue che mancano usano l'inglese. */
    fun load(language: String): List<List<StoryPage>> {
        val file = read("$language.json") ?: read("en.json") ?: return emptyList()
        return Json.decodeFromString(file.decodeToString())
    }

    fun image(name: String): ByteArray? = read("$name.webp")

    private fun read(name: String): ByteArray? = javaClass.getResourceAsStream("/story/$name")?.use { it.readBytes() }
}
