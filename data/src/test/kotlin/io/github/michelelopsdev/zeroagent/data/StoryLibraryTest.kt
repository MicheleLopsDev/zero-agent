package io.github.michelelopsdev.zeroagent.data

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

/** Senza la cartella della storia le liste sono vuote e i controlli passano: il gioco deve funzionare anche così. */
class StoryLibraryTest {
    private val english = StoryLibrary.load("en")

    @Test
    fun `every language tells the same pages`() {
        for (language in listOf("de", "es", "fr", "it")) {
            assertEquals(english.shape(), StoryLibrary.load(language).shape(), language)
        }
    }

    @Test
    fun `a missing language falls back to English`() {
        assertEquals(english, StoryLibrary.load("ja"))
    }

    @Test
    fun `every page has its image`() {
        for (page in english.flatten().flatMap { listOfNotNull(it, it.facts) }) {
            assertNotNull(StoryLibrary.image(page.image), page.image)
        }
    }

    private fun List<List<StoryPage>>.shape() = map { chapter -> chapter.map { it.shape() } }

    private fun StoryPage.shape(): List<Any?> = listOf(kind, image, agent, text.split("[[").size, credit != null, facts?.shape())
}
