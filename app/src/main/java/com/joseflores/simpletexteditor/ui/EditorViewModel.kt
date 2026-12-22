package com.joseflores.simpletexteditor.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.joseflores.simpletexteditor.model.LineOps
import com.joseflores.simpletexteditor.model.SplitMode
import com.joseflores.simpletexteditor.model.TextSplitter

/**
 * Holds the whole text, the divided lines, the chosen split mode, the undo
 * history and the selection of lines.
 */
class EditorViewModel : ViewModel() {

    var text by mutableStateOf("")
        private set

    var lines by mutableStateOf<List<String>>(emptyList())
        private set

    var mode by mutableStateOf(SplitMode.AUTOMATIC)
        private set

    var usedMode by mutableStateOf(SplitMode.LINES)
        private set

    var canUndo by mutableStateOf(false)
        private set

    /** Null when no line is being selected. */
    var selection by mutableStateOf<Set<Int>?>(null)
        private set

    /** The lines as they were when the list was opened, to cancel changes. */
    private var enteredLines: List<String> = emptyList()

    private data class Snapshot(
        val text: String,
        val lines: List<String>,
        val usedMode: SplitMode,
    )

    private val history = ArrayDeque<Snapshot>()

    fun writeText(value: String) {
        text = value
    }

    /** Paste: goes to the end and can be undone. */
    fun appendText(value: String) {
        if (value.isEmpty()) return
        record()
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
        enteredLines = parts
        selection = null
        return true
    }

    /** Rebuilds the whole text from the lines, with the separator of the mode used. */
    fun joinLines() {
        text = lines.joinToString(TextSplitter.separatorFor(usedMode))
    }

    /** True when the lines differ from the ones the list was opened with. */
    val hasPendingChanges: Boolean
        get() = lines != enteredLines

    /** Throws away the changes made in the list and rebuilds the text. */
    fun discardChanges() {
        lines = enteredLines
        selection = null
        joinLines()
    }

    fun undo(): Boolean {
        val snapshot = history.removeLastOrNull() ?: return false
        text = snapshot.text
        lines = snapshot.lines
        usedMode = snapshot.usedMode
        canUndo = history.isNotEmpty()
        selection = null
        return true
    }

    fun moveLine(from: Int, to: Int) = applyLines(LineOps.move(lines, from, to))

    fun moveUp(index: Int) = applyLines(LineOps.moveUp(lines, index))

    fun moveDown(index: Int) = applyLines(LineOps.moveDown(lines, index))

    fun moveToStart(index: Int) = applyLines(LineOps.moveToStart(lines, index))

    fun moveToEnd(index: Int) = applyLines(LineOps.moveToEnd(lines, index))

    fun delete(index: Int) = applyLines(LineOps.delete(lines, index))

    /**
     * Saves the edited line. If the new text brings line breaks, sentence ends
     * or paragraph breaks for the mode in use, the line is divided right there.
     */
    fun updateLine(index: Int, newText: String) {
        if (index !in lines.indices) return
        val previous = lines[index]
        if (newText == previous) return
        record()
        if (newText.isEmpty() && previous.isNotEmpty()) {
            lines = LineOps.delete(lines, index)
            return
        }
        val parts = TextSplitter.splitLine(newText, usedMode)
        lines = LineOps.replaceWith(lines, index, parts)
    }

    fun addLine(): Int {
        record()
        lines = LineOps.add(lines)
        return lines.lastIndex
    }

    fun startSelection(index: Int) {
        if (index in lines.indices) selection = setOf(index)
    }

    fun toggleSelection(index: Int) {
        val current = selection ?: return
        if (index !in lines.indices) return
        selection = if (index in current) current - index else current + index
    }

    fun clearSelection() {
        selection = null
    }

    fun selectedText(): String {
        val marked = selection ?: return ""
        return marked.sorted().mapNotNull { lines.getOrNull(it) }.joinToString("\n")
    }

    fun selectedCount(): Int = selection?.size ?: 0

    private fun applyLines(newLines: List<String>) {
        if (newLines == lines) return
        record()
        lines = newLines
        selection = null
    }

    private fun record() {
        history.addLast(Snapshot(text, lines, usedMode))
        while (history.size > MAX_HISTORY) history.removeFirst()
        canUndo = true
    }

    private companion object {
        const val MAX_HISTORY = 50
    }
}
