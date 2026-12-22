package com.joseflores.simpletexteditor.model

/** Word, character and line counts of a text. */
data class TextStats(val words: Int, val characters: Int, val lines: Int)

object TextStatsCalculator {

    fun stats(text: String): TextStats = TextStats(
        words = countWords(text),
        characters = text.length,
        lines = countLines(text),
    )

    /**
     * Cuenta palabras recorriendo el texto una vez, sin crear listas: con dos
     * millones de caracteres eso hace la diferencia.
     */
    fun countWords(text: String): Int {
        var words = 0
        var insideWord = false
        for (character in text) {
            if (character.isWhitespace()) {
                insideWord = false
            } else if (!insideWord) {
                insideWord = true
                words++
            }
        }
        return words
    }

    /** Cuenta los renglones igual que antes, pero sin partir el texto en pedazos. */
    fun countLines(text: String): Int {
        if (text.isEmpty()) return 0
        var lines = 1
        var index = 0
        while (index < text.length) {
            when (text[index]) {
                '\r' -> {
                    lines++
                    if (index + 1 < text.length && text[index + 1] == '\n') index++
                }

                '\n' -> lines++
            }
            index++
        }
        return lines
    }

    fun normalizeNewlines(text: String): String =
        text.replace("\r\n", "\n").replace('\r', '\n')
}
