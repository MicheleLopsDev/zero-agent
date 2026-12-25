package io.github.michelelopsdev.zeroagent.data

import io.github.michelelopsdev.zeroagent.core.AgentKind
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest

/** Senza la cartella della storia tutto è vuoto e i controlli passano: il gioco deve funzionare anche così. */
class StoryLibraryTest {
    private val english = StoryLibrary.load("en")

    @Test
    fun `every language tells the same story`() {
        for (language in listOf("de", "es", "fr", "it")) {
            assertEquals(english.shape(), StoryLibrary.load(language).shape(), language)
        }
    }

    @Test
    fun `a missing language falls back to English`() {
        assertEquals(english, StoryLibrary.load("ja"))
    }

    @Test
    fun `every page and card has its image`() = runTest {
        val pages = english.chapters.flatten().flatMap { listOfNotNull(it, it.facts) }
        for (image in pages.map { it.image } + english.cards.map { it.image } + english.opening.map { it.image }) {
            assertNotNull(StoryLibrary.image(image), image)
        }
    }

    @Test
    fun `both agents have a card, goals and talks`() {
        if (english.chapters.isEmpty()) return
        for (agent in AgentKind.entries) {
            assertNotNull(english.cardOf(agent))
            for (level in 1..LEVELS) {
                assertNotNull(english.goalOf(agent, level), "$agent $level")
                assertTrue(english.meetings.any { it.agent == agent && it.level == level }, "$agent $level")
            }
            assertTrue(english.runTalks.any { it.agent == agent })
        }
    }

    /** La struttura senza i testi: deve essere uguale in ogni lingua. */
    private fun Story.shape(): List<Any?> = listOf(
        opening.map { it.image to it.seconds },
        chapters.map { chapter -> chapter.map { it.shape() } },
        cards.map { card -> listOf(card.agent, card.image, card.rows.size) },
        goals.map { it.agent to it.level },
        (meetings + runTalks).map { talk -> listOf(talk.agent, talk.level, talk.number, talk.lines.map { it.agent }) },
        credits.size,
    )

    private fun StoryPage.shape(): List<Any?> =
        listOf(kind, image, agent, text.split("[[").size, note != null, facts?.shape(), lines.map { it.agent }, effect, music)

    private companion object {
        const val LEVELS = 4
    }
}
