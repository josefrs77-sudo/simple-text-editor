package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.model.DocxWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream

class DocxWriterTest {

    private fun entries(bytes: ByteArray): Map<String, String> {
        val result = mutableMapOf<String, String>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zip ->
            var entry = zip.nextEntry
            while (entry != null) {
                result[entry.name] = zip.readBytes().toString(Charsets.UTF_8)
                zip.closeEntry()
                entry = zip.nextEntry
            }
        }
        return result
    }

    @Test
    fun armaLasTresPartesDelDocumento() {
        val partes = entries(DocxWriter.build(listOf("Hola")))
        assertTrue(partes.containsKey("[Content_Types].xml"))
        assertTrue(partes.containsKey("_rels/.rels"))
        assertTrue(partes.containsKey("word/document.xml"))
    }

    @Test
    fun cadaLineaEsUnParrafo() {
        val documento = entries(DocxWriter.build(listOf("uno", "dos"))).getValue("word/document.xml")
        assertEquals(2, Regex("<w:p>").findAll(documento).count())
        assertTrue(documento.contains("uno"))
        assertTrue(documento.contains("dos"))
    }

    @Test
    fun unaLineaVaciaEsUnParrafoVacio() {
        val documento = entries(DocxWriter.build(listOf("uno", "", "tres")))
            .getValue("word/document.xml")
        assertTrue(documento.contains("<w:p/>"))
        assertEquals(2, Regex("<w:p>").findAll(documento).count())
    }

    @Test
    fun escapaLosCaracteresEspeciales() {
        val documento = entries(DocxWriter.build(listOf("a & b < c > d \"e\"")))
            .getValue("word/document.xml")
        assertTrue(documento.contains("a &amp; b &lt; c &gt; d &quot;e&quot;"))
    }

    @Test
    fun conservaLosAcentosYLosEspacios() {
        val documento = entries(DocxWriter.build(listOf("  mañana será otro día  ")))
            .getValue("word/document.xml")
        assertTrue(documento.contains("xml:space=\"preserve\""))
        assertTrue(documento.contains("mañana será otro día"))
    }
}
