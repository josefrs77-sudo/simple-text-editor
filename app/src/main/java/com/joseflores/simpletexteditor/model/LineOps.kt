package com.joseflores.simpletexteditor.model

/** Pure operations on the list of lines. */
object LineOps {

    /**
     * Moves one line to another position. Every other move is expressed with
     * this function, so a future drag to reorder has a single path to call.
     */
    fun move(lines: List<String>, from: Int, to: Int): List<String> {
        if (from !in lines.indices || to !in lines.indices || from == to) return lines
        val mutable = lines.toMutableList()
        val line = mutable.removeAt(from)
        mutable.add(to, line)
        return mutable
    }

    fun moveUp(lines: List<String>, index: Int): List<String> = move(lines, index, index - 1)

    fun moveDown(lines: List<String>, index: Int): List<String> = move(lines, index, index + 1)

    fun moveToStart(lines: List<String>, index: Int): List<String> = move(lines, index, 0)

    fun moveToEnd(lines: List<String>, index: Int): List<String> = move(lines, index, lines.lastIndex)

    fun delete(lines: List<String>, index: Int): List<String> {
        if (index !in lines.indices) return lines
        return lines.toMutableList().apply { removeAt(index) }
    }

    fun add(lines: List<String>, text: String = ""): List<String> = lines + text

    /**
     * Replaces one line with the parts it now contains. If the line was not
     * empty and the user left it empty, the line is removed.
     */
    fun replaceWith(lines: List<String>, index: Int, parts: List<String>): List<String> {
        if (index !in lines.indices) return lines
        return buildList(lines.size + parts.size) {
            addAll(lines.subList(0, index))
            addAll(parts)
            addAll(lines.subList(index + 1, lines.size))
        }
    }

    /** Replaces one line with a single new text. */
    fun update(lines: List<String>, index: Int, newText: String): List<String> {
        if (index !in lines.indices) return lines
        if (newText.isEmpty() && lines[index].isNotEmpty()) return delete(lines, index)
        return replaceWith(lines, index, listOf(newText))
    }
}
