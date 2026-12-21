package com.joseflores.simpletexteditor.model

/** How a text is divided into the line list. */
enum class SplitMode {
    /** Lines if the text has line breaks, sentences otherwise. */
    AUTOMATIC,
    LINES,
    SENTENCES,
    PARAGRAPHS,
}
