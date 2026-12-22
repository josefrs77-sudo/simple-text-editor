package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.model.SplitMode
import com.joseflores.simpletexteditor.model.TextSplitter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextSplitterTest {

    @Test
    fun automaticoUsaLineasCuandoHaySaltos() {
        assertEquals(SplitMode.LINES, TextSplitter.effectiveMode("uno\ndos", SplitMode.AUTOMATIC))
    }

    @Test
    fun automaticoUsaOracionesCuandoNoHaySaltos() {
        assertEquals(
            SplitMode.SENTENCES,
            TextSplitter.effectiveMode("uno. dos.", SplitMode.AUTOMATIC),
        )
    }

    @Test
    fun elModoAutomaticoEligeParrafosPrimero() {
        assertEquals(SplitMode.PARAGRAPHS, TextSplitter.automaticMode("Uno\ndos\n\nTres"))
    }

    @Test
    fun elModoAutomaticoEligeLineasSinLineasEnBlanco() {
        assertEquals(SplitMode.LINES, TextSplitter.automaticMode("Uno\ndos"))
    }

    @Test
    fun elModoAutomaticoEligeOracionesEnUnBloque() {
        assertEquals(SplitMode.SENTENCES, TextSplitter.automaticMode("Uno. Dos."))
    }

    @Test
    fun dividePorLineas() {
        val partes = TextSplitter.split("uno\ndos\ntres", SplitMode.LINES)
        assertEquals(listOf("uno", "dos", "tres"), partes)
    }

    @Test
    fun conservaLineasVaciasAlDividirPorLineas() {
        val partes = TextSplitter.split("uno\n\ntres\n", SplitMode.LINES)
        assertEquals(listOf("uno", "", "tres", ""), partes)
    }

    @Test
    fun dividePorOraciones() {
        val partes = TextSplitter.split("Hola mundo. ¿Cómo estás? Bien.", SplitMode.SENTENCES)
        assertEquals(listOf("Hola mundo.", "¿Cómo estás?", "Bien."), partes)
    }

    @Test
    fun noDivideEnAbreviaturas() {
        val texto = "El Dr. García llegó temprano. Luego se fue."
        val partes = TextSplitter.split(texto, SplitMode.SENTENCES)
        assertEquals(listOf("El Dr. García llegó temprano.", "Luego se fue."), partes)
    }

    @Test
    fun noDivideEnEtc() {
        val texto = "Trajo pan, leche, etc. y se fue."
        val partes = TextSplitter.split(texto, SplitMode.SENTENCES)
        assertEquals(1, partes.size)
    }

    @Test
    fun noDivideEnIniciales() {
        val texto = "J. Flores escribió esto. Fin."
        val partes = TextSplitter.split(texto, SplitMode.SENTENCES)
        assertEquals(listOf("J. Flores escribió esto.", "Fin."), partes)
    }

    @Test
    fun noDivideEnDecimales() {
        val texto = "El precio es 3.5 dólares. Fin."
        val partes = TextSplitter.split(texto, SplitMode.SENTENCES)
        assertEquals(listOf("El precio es 3.5 dólares.", "Fin."), partes)
    }

    @Test
    fun respetaLosSignosDeCierre() {
        val texto = "«Hola.» Adiós."
        val partes = TextSplitter.split(texto, SplitMode.SENTENCES)
        assertEquals(listOf("«Hola.»", "Adiós."), partes)
    }

    @Test
    fun dividePorParrafosConLineasEnBlanco() {
        val texto = "Uno\ndos\n\nTres\n\n\nCuatro"
        val partes = TextSplitter.split(texto, SplitMode.PARAGRAPHS)
        assertEquals(listOf("Uno\ndos", "Tres", "Cuatro"), partes)
    }

    @Test
    fun unTextoDeUnaSolaPiezaNoSeDivide() {
        assertTrue(TextSplitter.split("Hola", SplitMode.SENTENCES).size < 2)
        assertTrue(TextSplitter.split("Hola", SplitMode.PARAGRAPHS).size < 2)
        assertTrue(TextSplitter.split("Hola", SplitMode.AUTOMATIC).size < 2)
    }

    @Test
    fun unaLineaConSaltoSeParteEnLineas() {
        assertEquals(listOf("uno", "dos"), TextSplitter.splitLine("uno\ndos"))
    }

    @Test
    fun unaLineaConDosOracionesSeParte() {
        assertEquals(listOf("Uno.", "Dos."), TextSplitter.splitLine("Uno. Dos."))
    }

    @Test
    fun unaLineaConSaltosYOracionesSePartePorLasDos() {
        assertEquals(
            listOf("uno", "dos.", "tres", "cuatro."),
            TextSplitter.splitLine("uno\ndos. tres\ncuatro."),
        )
    }

    @Test
    fun losSaltosSeRespetanAunqueHayaLineasVacias() {
        assertEquals(listOf("uno", "", "dos"), TextSplitter.splitLine("uno\n\ndos"))
    }

    @Test
    fun unPuntoEntreNumerosNoParte() {
        assertEquals(listOf("555.1234"), TextSplitter.splitLine("555.1234"))
        assertEquals(listOf("3.5 litros"), TextSplitter.splitLine("3.5 litros"))
    }

    @Test
    fun unaLineaSinNadaQuePartirSeQuedaEntera() {
        assertEquals(listOf("uno"), TextSplitter.splitLine("uno"))
        assertEquals(listOf("uno sigue"), TextSplitter.splitLine("uno sigue"))
        assertEquals(listOf(""), TextSplitter.splitLine(""))
    }

    @Test
    fun separadoresPorModo() {
        assertEquals("\n", TextSplitter.separatorFor(SplitMode.LINES))
        assertEquals(" ", TextSplitter.separatorFor(SplitMode.SENTENCES))
        assertEquals("\n\n", TextSplitter.separatorFor(SplitMode.PARAGRAPHS))
    }

    @Test
    fun idaYVueltaPorLineas() {
        val texto = "uno\ndos\ntres"
        val partes = TextSplitter.split(texto, SplitMode.LINES)
        assertEquals(texto, partes.joinToString(TextSplitter.separatorFor(SplitMode.LINES)))
    }
}
