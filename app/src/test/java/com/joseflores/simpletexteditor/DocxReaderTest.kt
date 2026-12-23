package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.model.DocxReader
import com.joseflores.simpletexteditor.model.DocxWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** Leer un .docx es abrir el zip y sacar el texto de document.xml. */
class DocxReaderTest {

    private fun zip(contenido: String, nombre: String = "word/document.xml"): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry(nombre))
            zip.write(contenido.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }
        return out.toByteArray()
    }

    private fun documento(cuerpo: String): String =
        """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main"><w:body>$cuerpo</w:body></w:document>"""

    private fun parrafo(texto: String): String = "<w:p><w:r><w:t>$texto</w:t></w:r></w:p>"

    @Test
    fun cadaParrafoEsUnaLinea() {
        val xml = documento(parrafo("Uno") + parrafo("Dos") + parrafo("Tres"))
        assertEquals("Uno\nDos\nTres", DocxReader.read(zip(xml)))
    }

    @Test
    fun losAcentosLleganBien() {
        val frase = "Años después, él dijo: ¿qué pasó? ¡Ñandú!"
        assertEquals(frase, DocxReader.read(zip(documento(parrafo(frase)))))
    }

    @Test
    fun lasCorridasDelMismoParrafoSeJuntan() {
        val xml = documento(
            "<w:p><w:r><w:t>Hola </w:t></w:r><w:r><w:t>mundo</w:t></w:r></w:p>",
        )
        assertEquals("Hola mundo", DocxReader.read(zip(xml)))
    }

    @Test
    fun respetaTabulacionesYSaltosDentroDelParrafo() {
        val xml = documento(
            "<w:p><w:r><w:t>A</w:t><w:tab/><w:t>B</w:t><w:br/><w:t>C</w:t></w:r></w:p>",
        )
        assertEquals("A\tB\nC", DocxReader.read(zip(xml)))
    }

    @Test
    fun unParrafoVacioQuedaComoLineaVacia() {
        val xml = documento(parrafo("Uno") + "<w:p/>" + parrafo("Dos"))
        assertEquals("Uno\n\nDos", DocxReader.read(zip(xml)))
    }

    @Test
    fun loQueEscribimosSeVuelveALeer() {
        val lineas = listOf("Uno", "", "Años después, él dijo", "Dos")
        assertEquals(lineas.joinToString("\n"), DocxReader.read(DocxWriter.build(lineas)))
    }

    @Test
    fun unArchivoQueNoEsZipNoSeLee() {
        assertNull(DocxReader.read("esto no es un docx".toByteArray()))
    }

    @Test
    fun unZipSinDocumentoNoSeLee() {
        assertNull(DocxReader.read(zip("<otra cosa/>", nombre = "otro.xml")))
    }

    @Test
    fun unDocxRotoNoSeLee() {
        assertNull(DocxReader.read(zip("<w:document><w:body><w:p>sin cerrar")))
    }
}
