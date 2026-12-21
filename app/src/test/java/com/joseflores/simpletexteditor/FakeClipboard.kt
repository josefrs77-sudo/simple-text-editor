package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.ui.TextClipboard

/** Clipboard that keeps the text in memory, for tests. */
class FakeClipboard(var value: String = "") : TextClipboard {
    override fun read(): String = value

    override fun write(text: String) {
        value = text
    }
}
