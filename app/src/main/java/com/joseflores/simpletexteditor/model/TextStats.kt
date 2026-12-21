package com.joseflores.simpletexteditor.model

/** Word, character and line counts of a text. */
data class TextStats(val words: Int, val characters: Int, val lines: Int)

object TextStatsCalculator {

    private val WHITESPACE = Regex("\\s+")

    fun stats(text: String): TextStats = TextStats(
        words = countWords(text),
        characters = text.length,
        lines = countLines(text),
    )

    fun countWords(text: String): Int {
        if (text.isBlank()) return 0
        return text.trim().split(WHITESPACE).count { it.isNotEmpty() }
    }

    fun countLines(text: String): Int {
        if (text.isEmpty()) return 0
        return normalizeNewlines(text).split('\n').size
    }

    fun normalizeNewlines(text: String): String =
        text.replace("\r\n", "\n").replace('\r', '\n')
}
