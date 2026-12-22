package com.joseflores.simpletexteditor.model

import java.io.ByteArrayOutputStream
import java.nio.charset.Charset

/**
 * Arma un PDF con el texto, sin librerías: escribe el archivo a mano.
 *
 * Hoja A4, letra Courier de 10 puntos (ancho fijo, así el corte de renglón es
 * exacto), 80 caracteres por renglón y 60 renglones por página. El texto queda
 * como texto de verdad, se puede buscar y el lector de pantalla lo lee. Los
 * acentos van en la codificación Windows-1252, que cubre el español completo.
 */
object PdfWriter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 56
    private const val FONT_SIZE = 10
    private const val LEADING = 12
    private const val CHAR_WIDTH = 6

    /** 80 caracteres por renglón. */
    const val CHARS_PER_LINE = (PAGE_WIDTH - 2 * MARGIN) / CHAR_WIDTH

    /** 60 renglones por página. */
    const val LINES_PER_PAGE = (PAGE_HEIGHT - 2 * MARGIN) / LEADING

    private val WIN_ANSI: Charset = Charset.forName("windows-1252")

    /** Los bytes del PDF para este texto. */
    fun build(text: String): ByteArray =
        buildLines(TextStatsCalculator.normalizeNewlines(text).split('\n'))

    /** Los bytes del PDF para estas líneas. */
    fun buildLines(lines: List<String>): ByteArray {
        val pages = layout(lines)
        val out = ByteArrayOutputStream()
        val offsets = mutableListOf<Int>()

        fun write(text: String) {
            out.write(text.toByteArray(WIN_ANSI))
        }

        fun objectAt(number: Int, body: String) {
            while (offsets.size < number - 1) offsets.add(0)
            offsets.add(out.size())
            write("$number 0 obj\n$body\nendobj\n")
        }

        write("%PDF-1.4\n")

        val pageCount = pages.size
        // 1 catálogo, 2 páginas, 3 letra, y por cada página su objeto y su contenido.
        val firstPage = 4
        val kids = (0 until pageCount).joinToString(" ") { "${firstPage + it * 2} 0 R" }

        objectAt(1, "<< /Type /Catalog /Pages 2 0 R >>")
        objectAt(2, "<< /Type /Pages /Kids [$kids] /Count $pageCount >>")
        objectAt(
            3,
            "<< /Type /Font /Subtype /Type1 /BaseFont /Courier /Encoding /WinAnsiEncoding >>",
        )

        pages.forEachIndexed { index, pageLines ->
            val pageObject = firstPage + index * 2
            val contentObject = pageObject + 1
            val stream = content(pageLines)
            objectAt(
                pageObject,
                "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 $PAGE_WIDTH $PAGE_HEIGHT] " +
                    "/Resources << /Font << /F1 3 0 R >> >> /Contents $contentObject 0 R >>",
            )
            objectAt(
                contentObject,
                "<< /Length ${stream.toByteArray(WIN_ANSI).size} >>\nstream\n$stream\nendstream",
            )
        }

        val xrefOffset = out.size()
        val total = offsets.size + 1
        val xref = StringBuilder()
        xref.append("xref\n0 $total\n")
        xref.append("0000000000 65535 f \n")
        for (offset in offsets) {
            xref.append(String.format("%010d 00000 n \n", offset))
        }
        xref.append("trailer\n<< /Size $total /Root 1 0 R >>\nstartxref\n$xrefOffset\n%%EOF\n")
        write(xref.toString())
        return out.toByteArray()
    }

    /** Reparte el texto en páginas, ya cortado al ancho de la hoja. */
    fun layout(lines: List<String>): List<List<String>> {
        val wrapped = mutableListOf<String>()
        for (line in lines) wrapped.addAll(wrapLine(line))
        if (wrapped.isEmpty()) wrapped.add("")
        return wrapped.chunked(LINES_PER_PAGE)
    }

    /** Corta un renglón largo en pedazos que quepan, sin partir palabras si se puede. */
    fun wrapLine(line: String): List<String> {
        val clean = clean(line)
        if (clean.length <= CHARS_PER_LINE) return listOf(clean)
        val parts = mutableListOf<String>()
        var rest = clean
        while (rest.length > CHARS_PER_LINE) {
            var cut = rest.lastIndexOf(' ', CHARS_PER_LINE)
            if (cut <= 0) cut = CHARS_PER_LINE
            parts.add(rest.substring(0, cut).trimEnd())
            rest = rest.substring(cut).trimStart()
        }
        parts.add(rest)
        return parts
    }

    private fun clean(text: String): String = buildString(text.length) {
        for (character in text) {
            when {
                character == '\t' -> append("    ")
                character.code < 32 || character.code == 127 -> append(' ')
                else -> append(character)
            }
        }
    }

    private fun content(pageLines: List<String>): String {
        val text = StringBuilder("BT\n/F1 $FONT_SIZE Tf\n")
        text.append("$MARGIN ${PAGE_HEIGHT - MARGIN} Td\n")
        for (line in pageLines) {
            text.append('(').append(escape(line)).append(") Tj\n")
            text.append("0 -$LEADING Td\n")
        }
        text.append("ET")
        return text.toString()
    }

    private fun escape(line: String): String = buildString(line.length) {
        for (character in line) {
            when (character) {
                '\\' -> append("\\\\")
                '(' -> append("\\(")
                ')' -> append("\\)")
                else -> append(character)
            }
        }
    }
}
