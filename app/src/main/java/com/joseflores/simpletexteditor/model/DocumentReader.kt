package com.joseflores.simpletexteditor.model

/** Lo que salió de leer un archivo. */
sealed interface DocumentRead {
    /** Texto listo para entrar a la app. */
    data class Text(val value: String) : DocumentRead

    /** Es un .doc viejo de Word, que no se puede leer aquí. */
    data object DocOld : DocumentRead

    /** No se pudo leer. */
    data object Unreadable : DocumentRead
}

/**
 * Decide qué es un archivo por lo que trae adentro y saca su texto: .docx
 * (ZIP con XML), .doc viejo (binario) o texto plano con la codificación que
 * sea.
 */
object DocumentReader {

    private val ZIP = byteArrayOf(0x50, 0x4B)
    private val OLE = byteArrayOf(
        0xD0.toByte(), 0xCF.toByte(), 0x11, 0xE0.toByte(),
        0xA1.toByte(), 0xB1.toByte(), 0x1A, 0xE1.toByte(),
    )

    fun read(bytes: ByteArray): DocumentRead {
        if (bytes.isEmpty()) return DocumentRead.Text("")
        if (startsWith(bytes, OLE)) return DocumentRead.DocOld
        if (startsWith(bytes, ZIP)) {
            val text = DocxReader.read(bytes) ?: return DocumentRead.Unreadable
            return DocumentRead.Text(text)
        }
        return DocumentRead.Text(TextDecoder.decode(bytes))
    }

    private fun startsWith(bytes: ByteArray, start: ByteArray): Boolean {
        if (bytes.size < start.size) return false
        for (index in start.indices) {
            if (bytes[index] != start[index]) return false
        }
        return true
    }
}
