package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.model.PdfWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.charset.Charset

/** El PDF se arma a mano: aquí se revisa la estructura y los acentos. */
class PdfWriterTest {

    private val winAnsi: Charset = Charset.forName("windows-1252")

    private fun texto(bytes: ByteArray): String = String(bytes, winAnsi)

    @Test
    fun elArchivoTieneCabezaYCola() {
        val pdf = texto(PdfWriter.build("Hola"))
        assertTrue(pdf.startsWith("%PDF-1.4"))
        assertTrue(pdf.contains("startxref"))
        assertTrue(pdf.trimEnd().endsWith("%%EOF"))
    }

    @Test
    fun losAcentosVanBien() {
        val frase = "Años después, él dijo: ¿qué pasó? ¡Ñandú!"
        assertTrue(texto(PdfWriter.build(frase)).contains("($frase) Tj"))
    }

    @Test
    fun elPuntoEntreNumerosNoRompeNada() {
        assertTrue(texto(PdfWriter.build("Son 555.1234 y 3.5")).contains("(Son 555.1234 y 3.5) Tj"))
    }

    @Test
    fun sesentaRenglonesPorPagina() {
        val unaPagina = PdfWriter.layout((1..60).map { "renglón $it" })
        assertEquals(1, unaPagina.size)
        assertEquals(60, unaPagina[0].size)

        val dosPaginas = PdfWriter.layout((1..61).map { "renglón $it" })
        assertEquals(2, dosPaginas.size)
        assertEquals(1, dosPaginas[1].size)
    }

    @Test
    fun unRenglonLargoSeCortaSinPerderPalabras() {
        val largo = (1..200).joinToString(" ") { "palabra$it" }
        val partes = PdfWriter.wrapLine(largo)
        assertTrue(partes.size > 1)
        assertTrue(partes.all { it.length <= PdfWriter.CHARS_PER_LINE })
        assertEquals(largo.replace(" ", ""), partes.joinToString("").replace(" ", ""))
    }

    @Test
    fun unaPalabraMasLargaQueLaHojaSeCorta() {
        val partes = PdfWriter.wrapLine("x".repeat(200))
        assertEquals(listOf("x".repeat(80), "x".repeat(80), "x".repeat(40)), partes)
    }

    @Test
    fun unRenglonVacioSeRespeta() {
        val paginas = PdfWriter.layout(listOf("uno", "", "dos"))
        assertEquals(listOf("uno", "", "dos"), paginas[0])
    }

    @Test
    fun loQueNoExisteEnWindows1252SeVuelveSigno() {
        assertTrue(texto(PdfWriter.build("漢字")).contains("(??) Tj"))
    }

    @Test
    fun elPdfDeEjemploSeGuardaParaRevisarlo() {
        val largo = (1..60).joinToString(" ") { "palabra$it" }
        val texto = "¿Qué pasó? ¡Ñandú! Años después, él dijo: «el cañón del río» tenía 3.5 metros." +
            "\n" + largo +
            "\n" + (1..300).joinToString("\n") {
                "Renglón $it: años después, él dijo que el cañón del río Ñandú tenía 3.5 metros."
            }
        val bytes = PdfWriter.build(texto)
        File("/tmp/muestra.pdf").writeBytes(bytes)
        assertTrue(bytes.size > 1000)
    }
}
