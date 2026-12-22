package com.joseflores.simpletexteditor.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.joseflores.simpletexteditor.model.Limits
import com.joseflores.simpletexteditor.model.LineOps
import com.joseflores.simpletexteditor.model.SplitMode
import com.joseflores.simpletexteditor.model.TextSplitter
import com.joseflores.simpletexteditor.model.TextStats
import com.joseflores.simpletexteditor.model.TextStatsCalculator

/**
 * Holds the whole text, the divided lines, the page of lines being shown, the
 * undo history and the selection of lines.
 *
 * It also remembers which lines were created with "Agregar línea" and never
 * accepted, so Cancel leaves no empty line behind.
 */
class EditorViewModel : ViewModel() {

    var text by mutableStateOf("")
        private set

    /**
     * El texto completo. Casi siempre es igual al del cuadro; cuando el texto
     * es enorme, el cuadro se queda solo con una muestra y el texto completo
     * vive aquí, que es lo que se guarda, se copia y se comparte.
     */
    var fullText by mutableStateOf("")
        private set

    /** Cuántos caracteres, líneas y páginas quedaron cuando el texto no entró al cuadro. */
    var overflow by mutableStateOf<Overflow?>(null)
        private set

    /** Lo que se le avisa al usuario cuando un texto no cabe en el cuadro. */
    data class Overflow(val characters: Int, val lines: Int, val pages: Int)

    /** Qué pasó con un texto que llegó de golpe. */
    sealed interface IntakeResult {
        /** Pasa del tope duro: no se carga nada. */
        data object TooLong : IntakeResult

        /** Cabe en el cuadro: se queda ahí, como siempre. */
        data object InField : IntakeResult

        /** Es grande: se dividió y quedó en la lista. */
        data class Overflowed(val info: Overflow) : IntakeResult
    }

    var lines by mutableStateOf<List<String>>(emptyList())
        private set

    /** True for the lines the user added and has not accepted yet. */
    var isNew by mutableStateOf<List<Boolean>>(emptyList())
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
    private var enteredIsNew: List<Boolean> = emptyList()

    private data class Snapshot(
        val text: String,
        val fullText: String,
        val overflow: Overflow?,
        val lines: List<String>,
        val isNew: List<Boolean>,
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
        if (value == text && value == fullText) return
        record()
        text = value
        fullText = value
        overflow = null
        lines = emptyList()
        isNew = emptyList()
        selection = null
        page = 0
    }

    fun writeText(value: String) {
        text = value
        fullText = value
    }

    /**
     * Recibe un texto que llega de golpe: pegado, abierto de un archivo o
     * compartido desde otra app.
     *
     * Si cabe en el cuadro, se queda como siempre. Si pasa del tope del cuadro,
     * se divide solo y se va a la lista de líneas, y el cuadro se queda con una
     * muestra del principio. Si pasa del tope duro, no se carga nada.
     */
    fun intake(value: String): IntakeResult {
        if (value.length > Limits.TOTAL) return IntakeResult.TooLong
        if (value.length <= Limits.FIELD) {
            replaceText(value)
            return IntakeResult.InField
        }
        record()
        fullText = value
        usedMode = TextSplitter.automaticMode(value)
        val parts = TextSplitter.split(value, usedMode)
        lines = parts
        isNew = List(parts.size) { false }
        enteredLines = parts
        enteredIsNew = isNew
        text = sampleOf(value)
        selection = null
        page = 0
        val info = Overflow(value.length, parts.size, pageCount)
        overflow = info
        return IntakeResult.Overflowed(info)
    }

    /** Borra todo, para poder empezar de nuevo cuando el texto es enorme. */
    fun clearAll() {
        record()
        text = ""
        fullText = ""
        overflow = null
        lines = emptyList()
        isNew = emptyList()
        enteredLines = emptyList()
        enteredIsNew = emptyList()
        selection = null
        page = 0
    }

    private fun sampleOf(value: String): String =
        if (value.length <= Limits.SAMPLE) value else value.substring(0, Limits.SAMPLE)

    private var statsFor: String? = null
    private var statsValue = TextStats(0, 0, 0)

    /** Los contadores del texto completo, calculados solo cuando el texto cambia. */
    val stats: TextStats
        get() {
            val current = fullText
            if (statsFor !== current) {
                statsValue = TextStatsCalculator.stats(current)
                statsFor = current
            }
            return statsValue
        }

    /** Divides the text the way the app decides on its own. */
    fun split(): Boolean {
        usedMode = TextSplitter.automaticMode(text)
        val parts = TextSplitter.split(text, usedMode)
        if (parts.size < 2) return false
        lines = parts
        isNew = List(parts.size) { false }
        enteredLines = parts
        enteredIsNew = isNew
        selection = null
        page = 0
        return true
    }

    /** Rebuilds the whole text from the lines, with the separator of the mode used. */
    fun joinLines() {
        val joined = lines.joinToString(TextSplitter.separatorFor(usedMode))
        fullText = joined
        text = if (overflow != null) sampleOf(joined) else joined
    }

    /** True when the lines differ from the ones the list was opened with. */
    val hasPendingChanges: Boolean
        get() = lines != enteredLines

    /** Throws away the changes made in the list and rebuilds the text. */
    fun discardChanges() {
        lines = enteredLines
        isNew = enteredIsNew
        selection = null
        page = 0
        joinLines()
    }

    fun undo(): Boolean {
        val snapshot = history.removeLastOrNull() ?: return false
        text = snapshot.text
        fullText = snapshot.fullText
        overflow = snapshot.overflow
        lines = snapshot.lines
        isNew = snapshot.isNew
        usedMode = snapshot.usedMode
        canUndo = history.isNotEmpty()
        selection = null
        fixPage()
        return true
    }

    fun moveLine(from: Int, to: Int) {
        val moved = LineOps.move(lines, from, to)
        if (moved == lines) return
        val flags = isNew.toMutableList()
        val flag = flags.removeAt(from)
        flags.add(to, flag)
        commit(moved, flags)
    }

    fun moveUp(index: Int) = moveLine(index, index - 1)

    fun moveDown(index: Int) = moveLine(index, index + 1)

    fun moveToStart(index: Int) = moveLine(index, 0)

    fun moveToEnd(index: Int) = moveLine(index, lines.lastIndex)

    fun delete(index: Int) {
        if (index !in lines.indices) return
        val flags = isNew.toMutableList().apply { removeAt(index) }
        commit(LineOps.delete(lines, index), flags)
    }

    /**
     * Saves the edited line. What the user wrote wins: the line is divided at
     * every line break, and each piece is also divided by sentence.
     */
    fun updateLine(index: Int, newText: String) {
        if (index !in lines.indices) return
        val previous = lines[index]
        if (newText == previous) {
            markAccepted(index)
            return
        }
        val parts = if (newText.isEmpty() && previous.isNotEmpty()) {
            emptyList()
        } else {
            TextSplitter.splitLine(newText)
        }
        val flags = isNew.toMutableList().apply { removeAt(index) }
        repeat(parts.size) { flags.add(index, false) }
        commit(LineOps.replaceWith(lines, index, parts), flags)
    }

    /** Removes a line the user added and then cancelled, without leaving a trace. */
    fun cancelNewLine(index: Int) {
        if (index !in lines.indices || isNew.getOrElse(index) { false }.not()) return
        lines = LineOps.delete(lines, index)
        isNew = isNew.toMutableList().apply { removeAt(index) }
        fixPage()
    }

    fun isNewLine(index: Int): Boolean = isNew.getOrElse(index) { false }

    fun addLine(): Int {
        commit(lines + "", isNew + true)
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

    private fun markAccepted(index: Int) {
        if (index !in isNew.indices || !isNew[index]) return
        isNew = isNew.toMutableList().apply { this[index] = false }
    }

    private fun commit(newLines: List<String>, newFlags: List<Boolean>) {
        if (newLines == lines && newFlags == isNew) return
        record()
        lines = newLines
        isNew = newFlags
        selection = null
        fixPage()
    }

    private fun fixPage() {
        if (page > pageCount - 1) page = pageCount - 1
        if (page < 0) page = 0
    }

    private fun record() {
        history.addLast(Snapshot(text, fullText, overflow, lines, isNew, usedMode))
        while (history.size > MAX_HISTORY) history.removeFirst()
        canUndo = true
    }

    companion object {
        const val PAGE_SIZE = 100
        private const val MAX_HISTORY = 50
    }
}
