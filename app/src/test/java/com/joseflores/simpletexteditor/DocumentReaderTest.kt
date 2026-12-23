package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.model.DocumentRead
import com.joseflores.simpletexteditor.model.DocumentReader
import com.joseflores.simpletexteditor.model.DocxWriter
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.ByteArrayOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

/** La app decide qué es el archivo por lo que trae adentro. */
class DocumentReaderTest {

    @Test
    fun elTextoPlanoConAcentosSeLee() {
        val bytes = "Años después, él dijo".toByteArray(Charsets.ISO_8859_1)
        assertEquals(DocumentRead.Text("Años después, él dijo"), DocumentReader.read(bytes))
    }

    @Test
    fun unDocxSeLee() {
        val bytes = DocxWriter.build(listOf("Uno", "Dos"))
        assertEquals(DocumentRead.Text("Uno\nDos"), DocumentReader.read(bytes))
    }

    @Test
    fun unDocViejoSeReconoceYNoSeIntentaLeer() {
        val cabecera = byteArrayOf(
            0xD0.toByte(), 0xCF.toByte(), 0x11, 0xE0.toByte(),
            0xA1.toByte(), 0xB1.toByte(), 0x1A, 0xE1.toByte(),
            0x00, 0x00, 0x00, 0x00,
        )
        assertEquals(DocumentRead.DocOld, DocumentReader.read(cabecera))
    }

    @Test
    fun unZipQueNoEsDocxNoSePuedeLeer() {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            zip.putNextEntry(ZipEntry("cualquier.xml"))
            zip.write("<x/>".toByteArray())
            zip.closeEntry()
        }
        assertEquals(DocumentRead.Unreadable, DocumentReader.read(out.toByteArray()))
    }

    @Test
    fun unArchivoVacioEsTextoVacio() {
        assertEquals(DocumentRead.Text(""), DocumentReader.read(ByteArray(0)))
    }
}
