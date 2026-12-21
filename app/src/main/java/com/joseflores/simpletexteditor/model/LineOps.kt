package com.joseflores.simpletexteditor.model

/** Pure operations on the list of lines. */
object LineOps {

    fun moveUp(lines: List<String>, index: Int): List<String> {
        if (index <= 0 || index >= lines.size) return lines
        return lines.toMutableList().apply { add(index - 1, removeAt(index)) }
    }

    fun moveDown(lines: List<String>, index: Int): List<String> {
        if (index < 0 || index >= lines.size - 1) return lines
        return lines.toMutableList().apply { add(index + 1, removeAt(index)) }
    }

    fun moveToStart(lines: List<String>, index: Int): List<String> {
        if (index <= 0 || index >= lines.size) return lines
        return lines.toMutableList().apply { add(0, removeAt(index)) }
    }

    fun moveToEnd(lines: List<String>, index: Int): List<String> {
        if (index < 0 || index >= lines.size - 1) return lines
        return lines.toMutableList().apply { add(lastIndex, removeAt(index)) }
    }

    fun delete(lines: List<String>, index: Int): List<String> {
        if (index < 0 || index >= lines.size) return lines
        return lines.toMutableList().apply { removeAt(index) }
    }

    fun add(lines: List<String>, text: String = ""): List<String> = lines + text

    /**
     * Replaces one line. If the line was not empty and the user left it empty,
     * the line is removed.
     */
    fun update(lines: List<String>, index: Int, newText: String): List<String> {
        if (index < 0 || index >= lines.size) return lines
        if (newText.isEmpty() && lines[index].isNotEmpty()) return delete(lines, index)
        return lines.toMutableList().apply { this[index] = newText }
    }
}
