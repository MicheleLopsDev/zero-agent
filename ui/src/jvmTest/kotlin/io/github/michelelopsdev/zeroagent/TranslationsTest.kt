package io.github.michelelopsdev.zeroagent

import java.io.File
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import org.w3c.dom.Element

class TranslationsTest {
    private val folder = File("src/commonMain/composeResources")
    private val english = texts("values")

    @Test
    fun `every language has the same texts and the same numbers inside them`() {
        val expected = english.filterKeys { it != "app_name" }.mapValues { (_, text) -> text.placeholders() }
        for (language in listOf("de", "es", "fr", "it")) {
            assertEquals(expected, texts("values-$language").mapValues { (_, text) -> text.placeholders() }, language)
        }
    }

    // Compose Multiplatform scrive così com'è ogni altro formato, come %2$02d o l'apostrofo con la barra.
    @Test
    fun `texts use only what Compose resources understand`() {
        for (language in listOf("values", "values-de", "values-es", "values-fr", "values-it")) {
            val wrong = texts(language).filterValues { text -> "\\'" in text || '%' in text.replace(PLACEHOLDER, "") }
            assertEquals(emptyMap(), wrong, language)
        }
    }

    private fun texts(directory: String): Map<String, String> {
        val nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(folder.resolve("$directory/strings.xml")).getElementsByTagName("string")
        return (0 until nodes.length).map { nodes.item(it) as Element }.associate { it.getAttribute("name") to it.textContent }
    }

    private fun String.placeholders() = PLACEHOLDER.findAll(this).map { it.value }.toSet()

    private companion object {
        val PLACEHOLDER = Regex("""%\d\${'$'}[ds]""")
    }
}
