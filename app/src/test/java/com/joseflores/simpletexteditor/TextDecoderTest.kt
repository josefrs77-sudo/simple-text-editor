package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.model.TextDecoder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class TextDecoderTest {

    private val texto = "Además, el ábaco: aritmética gráfica. ¿Qué época?"

    @Test
    fun leeUtf8() {
        assertEquals(texto, TextDecoder.decode(texto.toByteArray(Charsets.UTF_8)))
    }

    @Test
    fun leeUtf8ConMarcaAlPrincipio() {
        val bytes = byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()) +
            texto.toByteArray(Charsets.UTF_8)
        assertEquals(texto, TextDecoder.decode(bytes))
    }

    @Test
    fun leeUtf16ConMarcaAlPrincipio() {
        val little = byteArrayOf(0xFF.toByte(), 0xFE.toByte()) +
            texto.toByteArray(Charsets.UTF_16LE)
        assertEquals(texto, TextDecoder.decode(little))
        val big = byteArrayOf(0xFE.toByte(), 0xFF.toByte()) +
            texto.toByteArray(Charsets.UTF_16BE)
        assertEquals(texto, TextDecoder.decode(big))
    }

    @Test
    fun leeWindows1252SinPerderAcentos() {
        val bytes = texto.toByteArray(charset("windows-1252"))
        val leido = TextDecoder.decode(bytes)
        assertEquals(texto, leido)
        assertFalse("no debe quedar ningún carácter de reemplazo", leido.contains('\uFFFD'))
    }

    @Test
    fun unArchivoLatinoNoProduceRombos() {
        // Así se veía el error: cada vocal acentuada se volvía un rombo.
        val bytes = "Adem\u00e1s \u00e1baco".toByteArray(charset("windows-1252"))
        val conUtf8 = bytes.toString(Charsets.UTF_8)
        assertEquals(2, conUtf8.count { it == '\uFFFD' })
        assertEquals("Además ábaco", TextDecoder.decode(bytes))
    }

    @Test
    fun unArchivoVacioSeLeeVacio() {
        assertEquals("", TextDecoder.decode(ByteArray(0)))
    }
}
