package io.github.michelelopsdev.zeroagent

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import io.github.michelelopsdev.zeroagent.data.PageMusic
import io.github.michelelopsdev.zeroagent.data.StoryPage

private val coveredText = Regex("""\[\[(.*?)]]""")

/** Un pezzo di testo; se è [isCovered] è nato cancellato. */
data class StoryText(val text: String, val isCovered: Boolean)

/** Divide il testo di una pagina nei pezzi normali e in quelli cancellati, che sono tra [[ e ]]. */
fun String.toStoryTexts(): List<StoryText> {
    var start = 0
    val texts = coveredText.findAll(this).toList().flatMap { match ->
        val before = StoryText(substring(start, match.range.first), isCovered = false)
        start = match.range.last + 1
        listOf(before, StoryText(match.groupValues[1], isCovered = true))
    }
    return (texts + StoryText(substring(start), isCovered = false)).filter { it.text.isNotEmpty() }
}

/** A che punto si è nella lettura di [pages]. Un tocco mostra il fumetto dopo o scopre le righe cancellate, poi va avanti. */
class StoryReader(private val pages: List<StoryPage>) {
    private var index by mutableIntStateOf(0)
    private var areFactsOpen by mutableStateOf(false)

    var isUncovered by mutableStateOf(false)
        private set

    /** Quanti fumetti della vignetta si vedono: il primo c'è da subito. */
    var linesShown by mutableIntStateOf(1)
        private set

    val isFinished: Boolean
        get() = index >= pages.size

    /** La pagina da mostrare, o null a lettura finita. */
    val page: StoryPage?
        get() = pages.getOrNull(index)?.let { if (areFactsOpen) it.facts else it }

    val music: PageMusic?
        get() = page?.music

    val canOpenFacts: Boolean
        get() = !areFactsOpen && page?.facts != null

    fun openFacts() {
        if (canOpenFacts) areFactsOpen = true
    }

    fun next() {
        val isCovered = !isUncovered && page?.text.orEmpty().contains(coveredText)
        when {
            areFactsOpen -> areFactsOpen = false
            isCovered -> isUncovered = true
            linesShown < page?.lines.orEmpty().size -> linesShown++
            else -> {
                index++
                isUncovered = false
                linesShown = 1
            }
        }
    }
}
