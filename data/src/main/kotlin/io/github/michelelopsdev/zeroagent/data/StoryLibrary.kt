package io.github.michelelopsdev.zeroagent.data

import kotlinx.serialization.json.Json

/**
 * La storia sta in una cartella a parte, fuori dal repository per non anticipare niente (docs/27-storia-nel-gioco.md).
 * Se la cartella manca il gioco si compila e funziona lo stesso, senza storia.
 */
object StoryLibrary {
    /** Le lingue che mancano usano l'inglese. */
    fun load(language: String): Story {
        val file = read("$language.json") ?: read("en.json") ?: return Story()
        return Json.decodeFromString(file.decodeToString())
    }

    fun image(name: String): ByteArray? = read("$name.webp")

    private fun read(name: String): ByteArray? = javaClass.getResourceAsStream("/story/$name")?.use { it.readBytes() }
}
