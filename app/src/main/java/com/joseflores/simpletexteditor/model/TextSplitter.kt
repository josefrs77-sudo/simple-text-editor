package com.joseflores.simpletexteditor.model

/**
 * Divides a text into parts. Plain Kotlin, so it can be checked with unit tests
 * without a device.
 */
object TextSplitter {

    /**
     * Abbreviations that end with a period but do not end a sentence.
     * Compared in lowercase and without periods.
     */
    private val ABBREVIATIONS: Set<String> = setOf(
        "dr", "dra", "sr", "sra", "srta", "sres", "lic", "mtro", "mtra", "profr", "prof",
        "ing", "arq", "gral", "col", "cap", "art", "num", "núm", "pag", "pág", "pags", "págs",
        "vol", "ej", "op", "cit", "aprox", "max", "máx", "min", "mín", "tel", "etc", "ud",
        "uds", "vd", "vds", "av", "avda", "cia", "cía", "ltd", "inc", "co", "sa", "sl",
        "ee", "uu", "vs", "st", "mt", "mr", "mrs", "ms", "jr", "eg", "ie", "fig",
        "no", "pza", "blvd", "depto", "dpto", "univ", "fac", "adm", "gob", "srio",
    )

    private val CLOSERS = charArrayOf('"', '\'', '»', '”', '’', ')', ']', '}')

    private val TERMINATORS = charArrayOf('.', '!', '?', '…')

    private val INNER_SPACES = Regex("[ \\t\\u00A0]+")

    /**
     * The mode the app picks on its own when the user presses Divide:
     * paragraphs when the text has blocks separated by blank lines, lines when
     * it has line breaks, sentences when it comes as a single block.
     */
    fun automaticMode(text: String): SplitMode {
        val normalized = TextStatsCalculator.normalizeNewlines(text)
        if (byParagraphs(normalized).size > 1) return SplitMode.PARAGRAPHS
        if (normalized.contains('\n')) return SplitMode.LINES
        return SplitMode.SENTENCES
    }

    /** Which mode actually applies to this text. */
    fun effectiveMode(text: String, mode: SplitMode): SplitMode = when (mode) {
        SplitMode.AUTOMATIC ->
            if (TextStatsCalculator.normalizeNewlines(text).contains('\n')) SplitMode.LINES
            else SplitMode.SENTENCES
        else -> mode
    }

    /** The text that joins the parts back together for a given mode. */
    fun separatorFor(mode: SplitMode): String = when (mode) {
        SplitMode.LINES, SplitMode.AUTOMATIC -> "\n"
        SplitMode.SENTENCES -> " "
        SplitMode.PARAGRAPHS -> "\n\n"
    }

    fun split(text: String, mode: SplitMode): List<String> = when (effectiveMode(text, mode)) {
        SplitMode.LINES -> byLines(text)
        SplitMode.SENTENCES -> bySentences(text)
        SplitMode.PARAGRAPHS -> byParagraphs(text)
        SplitMode.AUTOMATIC -> byLines(text)
    }

    /**
     * Divides one line of the list when the user accepts an edit. What the user
     * wrote wins: the line is cut at every line break, and each piece is also
     * cut by sentence. It does not depend on the mode the text was divided
     * with, so adding line breaks or periods inside a line always shows up.
     */
    fun splitLine(text: String): List<String> {
        val pieces = byLines(text)
        return pieces.flatMap { piece ->
            if (piece.isBlank()) {
                listOf(piece)
            } else {
                bySentences(piece).ifEmpty { listOf(piece) }
            }
        }
    }

    fun byLines(text: String): List<String> =
        TextStatsCalculator.normalizeNewlines(text).split('\n')

    /** Paragraphs are separated by one or more blank lines. */
    fun byParagraphs(text: String): List<String> {
        val normalized = TextStatsCalculator.normalizeNewlines(text)
        val parts = mutableListOf<String>()
        val current = StringBuilder()
        for (line in normalized.split('\n')) {
            if (line.isBlank()) {
                if (current.isNotEmpty()) {
                    parts.add(current.toString())
                    current.clear()
                }
            } else {
                if (current.isNotEmpty()) current.append('\n')
                current.append(line)
            }
        }
        if (current.isNotEmpty()) parts.add(current.toString())
        return parts
    }

    /**
     * Sentences end at a period, an exclamation mark, a question mark or an
     * ellipsis followed by a space or the end of the text. Abbreviations,
     * initials, list numbers and decimals do not end a sentence.
     */
    fun bySentences(text: String): List<String> {
        val flat = TextStatsCalculator.normalizeNewlines(text)
            .replace('\n', ' ')
            .replace(INNER_SPACES, " ")
            .trim()
        if (flat.isEmpty()) return emptyList()

        val result = mutableListOf<String>()
        val current = StringBuilder()
        var i = 0
        while (i < flat.length) {
            val c = flat[i]
            if (c in TERMINATORS) {
                current.append(c)
                var j = i + 1
                while (j < flat.length && flat[j] in CLOSERS) {
                    current.append(flat[j])
                    j++
                }
                val atEnd = j >= flat.length
                val followedBySpace = atEnd || flat[j].isWhitespace()
                val isBoundary = followedBySpace && !(c == '.' && isNonTerminalDot(flat, i))
                if (isBoundary) addTrimmed(result, current)
                i = j
            } else {
                current.append(c)
                i++
            }
        }
        addTrimmed(result, current)
        return result
    }

    private fun isNonTerminalDot(text: String, dotIndex: Int): Boolean {
        val previous = dotIndex - 1
        val next = dotIndex + 1
        if (previous >= 0 && next < text.length &&
            text[previous].isDigit() && text[next].isDigit()
        ) {
            return true
        }
        var start = previous
        while (start >= 0 && (text[start].isLetterOrDigit() || text[start] == '.')) start--
        val word = text.substring(start + 1, dotIndex).trim()
        if (word.isEmpty()) return false
        // A single letter is an initial: "J. Flores".
        if (word.length == 1 && word[0].isLetter()) return true
        // A number is a list marker: "1. Primero".
        if (word.all { it.isDigit() }) return true
        val cleaned = word.lowercase().replace(".", "").trim()
        if (cleaned.isEmpty()) return false
        return ABBREVIATIONS.contains(cleaned)
    }

    private fun addTrimmed(result: MutableList<String>, builder: StringBuilder) {
        val part = builder.toString().trim()
        if (part.isNotEmpty()) result.add(part)
        builder.setLength(0)
    }
}
