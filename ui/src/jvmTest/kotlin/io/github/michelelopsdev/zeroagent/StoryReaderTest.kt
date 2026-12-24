package io.github.michelelopsdev.zeroagent

import io.github.michelelopsdev.zeroagent.core.AgentKind
import io.github.michelelopsdev.zeroagent.data.Line
import io.github.michelelopsdev.zeroagent.data.PageKind
import io.github.michelelopsdev.zeroagent.data.StoryPage
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StoryReaderTest {
    private val facts = StoryPage(PageKind.HISTORY, "Fatti", "Vero", "foto")
    private val plain = StoryPage(PageKind.SCENE, "Prima", "Testo", "disegno")
    private val covered = StoryPage(PageKind.DOCUMENT, "Seconda", "Il giorno è [[lunedì]].", "foglio", facts = facts)

    @Test
    fun `the text is split where it is covered`() {
        val expected = listOf(StoryText("Il giorno è ", false), StoryText("lunedì", true), StoryText(".", false))
        assertEquals(expected, covered.text.toStoryTexts())
        assertEquals(listOf(StoryText("Testo", false)), plain.text.toStoryTexts())
    }

    @Test
    fun `a page with covered text is uncovered before moving on`() {
        val reader = StoryReader(listOf(covered, plain))
        reader.next()
        assertTrue(reader.isUncovered)
        assertEquals(covered, reader.page)
        reader.next()
        assertFalse(reader.isUncovered)
        assertEquals(plain, reader.page)
        reader.next()
        assertTrue(reader.isFinished)
    }

    @Test
    fun `after the facts the same page is back`() {
        val reader = StoryReader(listOf(covered))
        reader.openFacts()
        assertEquals(facts, reader.page)
        assertFalse(reader.canOpenFacts)
        reader.next()
        assertEquals(covered, reader.page)
    }

    @Test
    fun `a comic shows its bubbles one at a time`() {
        val comic = StoryPage(PageKind.COMIC, "", "", "vignetta", lines = listOf(Line(AgentKind.ZERO, "Uno"), Line(AgentKind.X, "Due")))
        val reader = StoryReader(listOf(comic, comic.copy(image = "altra")))
        assertEquals(1, reader.linesShown)
        reader.next()
        assertEquals(2, reader.linesShown)
        assertEquals(comic, reader.page)
        reader.next()
        assertEquals("altra", reader.page?.image)
        assertEquals(1, reader.linesShown)
    }
}
