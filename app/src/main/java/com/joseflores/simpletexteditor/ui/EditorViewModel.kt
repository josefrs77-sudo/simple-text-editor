package com.joseflores.simpletexteditor.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.joseflores.simpletexteditor.model.LineOps
import com.joseflores.simpletexteditor.model.SplitMode
import com.joseflores.simpletexteditor.model.TextSplitter

/**
 * Holds the whole text, the divided lines, the page of lines being shown, the
 * undo history and the selection of lines.
 */
class EditorViewModel : ViewModel() {

    var text by mutableStateOf("")
        private set

    var lines by mutableStateOf<List<String>>(emptyList())
        private set

    /** The mode the last division used, to join the lines and to split edits. */
    var usedMode by mutableStateOf(SplitMode.LINES)
        private set

    var canUndo by mutableStateOf(false)
        private set

    /** Null when no line is being selected. */
    var selection by mutableStateOf<Set<Int>?>(null)
        private set

    var page by mutableStateOf(0)
        private set

    /** The lines as they were when the list was opened, to cancel changes. */
    private var enteredLines: List<String> = emptyList()

    private data class Snapshot(
        val text: String,
        val lines: List<String>,
        val usedMode: SplitMode,
    )

    private val history = ArrayDeque<Snapshot>()

    val pageCount: Int
        get() = if (lines.isEmpty()) 1 else (lines.size + PAGE_SIZE - 1) / PAGE_SIZE

    val pageStart: Int
        get() = page * PAGE_SIZE

    val pageLines: List<String>
        get() = lines.drop(pageStart).take(PAGE_SIZE)

    /** Replaces the whole text, for example when a file is opened. */
    fun replaceText(value: String) {
        if (value == text) return
        record()
        text = value
        lines = emptyList()
        selection = null
        page = 0
    }

    fun writeText(value: String) {
        text = value
    }

    /** Returns false when the new text would go over the limit. */
    fun canGrowWith(extra: Int): Boolean = text.length + extra <= MAX_CHARACTERS

    /** Divides the text the way the app decides on its own. */
    fun split(): Boolean {
        usedMode = TextSplitter.automaticMode(text)
        val parts = TextSplitter.split(text, usedMode)
        if (parts.size < 2) return false
        lines = parts
        enteredLines = parts
        selection = null
        page = 0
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
        page = 0
        joinLines()
    }

    fun undo(): Boolean {
        val snapshot = history.removeLastOrNull() ?: return false
        text = snapshot.text
        lines = snapshot.lines
        usedMode = snapshot.usedMode
        canUndo = history.isNotEmpty()
        selection = null
        fixPage()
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
            fixPage()
            return
        }
        val parts = TextSplitter.splitLine(newText, usedMode)
        lines = LineOps.replaceWith(lines, index, parts)
        fixPage()
    }

    fun addLine(): Int {
        record()
        lines = LineOps.add(lines)
        page = pageCount - 1
        return lines.lastIndex
    }

    fun nextPage() {
        if (page < pageCount - 1) page += 1
    }

    fun previousPage() {
        if (page > 0) page -= 1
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
        fixPage()
    }

    private fun fixPage() {
        if (page > pageCount - 1) page = pageCount - 1
        if (page < 0) page = 0
    }

    private fun record() {
        history.addLast(Snapshot(text, lines, usedMode))
        while (history.size > MAX_HISTORY) history.removeFirst()
        canUndo = true
    }

    companion object {
        const val PAGE_SIZE = 100
        const val MAX_CHARACTERS = 2_000_000
        private const val MAX_HISTORY = 50
    }
}
