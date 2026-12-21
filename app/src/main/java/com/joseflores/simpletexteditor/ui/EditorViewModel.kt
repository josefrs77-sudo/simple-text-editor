package com.joseflores.simpletexteditor.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.joseflores.simpletexteditor.model.LineOps
import com.joseflores.simpletexteditor.model.SplitMode
import com.joseflores.simpletexteditor.model.TextSplitter

/** Holds the whole text, the divided lines and the chosen split mode. */
class EditorViewModel : ViewModel() {

    var text by mutableStateOf("")
        private set

    var lines by mutableStateOf<List<String>>(emptyList())
        private set

    var mode by mutableStateOf(SplitMode.AUTOMATIC)
        private set

    var usedMode by mutableStateOf(SplitMode.LINES)
        private set

    fun writeText(value: String) {
        text = value
    }

    fun appendText(value: String) {
        if (value.isEmpty()) return
        text = text + value
    }

    fun chooseMode(value: SplitMode) {
        mode = value
    }

    /** Divides the text. Returns false when there is nothing to divide. */
    fun split(): Boolean {
        val parts = TextSplitter.split(text, mode)
        if (parts.size < 2) return false
        usedMode = TextSplitter.effectiveMode(text, mode)
        lines = parts
        return true
    }

    /** Rebuilds the whole text from the lines, with the separator of the mode used. */
    fun joinLines() {
        text = lines.joinToString(TextSplitter.separatorFor(usedMode))
    }

    fun moveUp(index: Int) {
        lines = LineOps.moveUp(lines, index)
    }

    fun moveDown(index: Int) {
        lines = LineOps.moveDown(lines, index)
    }

    fun moveToStart(index: Int) {
        lines = LineOps.moveToStart(lines, index)
    }

    fun moveToEnd(index: Int) {
        lines = LineOps.moveToEnd(lines, index)
    }

    fun delete(index: Int) {
        lines = LineOps.delete(lines, index)
    }

    fun update(index: Int, newText: String) {
        lines = LineOps.update(lines, index, newText)
    }

    fun addLine(): Int {
        lines = LineOps.add(lines)
        return lines.lastIndex
    }
}
