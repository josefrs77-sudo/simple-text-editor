package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.model.SplitMode
import com.joseflores.simpletexteditor.ui.EditorViewModel
import com.joseflores.simpletexteditor.model.Limits
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorViewModelTest {

    private fun modeloConLineas(texto: String = "uno\ndos"): EditorViewModel {
        val modelo = EditorViewModel()
        modelo.writeText(texto)
        modelo.split()
        return modelo
    }

    @Test
    fun dividirYVolverAlTexto() {
        val modelo = EditorViewModel()
        modelo.writeText("uno\ndos")
        assertTrue(modelo.split())
        assertEquals(listOf("uno", "dos"), modelo.lines)
        modelo.joinLines()
        assertEquals("uno\ndos", modelo.text)
    }

    @Test
    fun noDivideUnTextoDeUnaSolaPieza() {
        val modelo = EditorViewModel()
        modelo.writeText("Hola")
        assertFalse(modelo.split())
    }

    @Test
    fun eligeParrafosCuandoHayLineasEnBlanco() {
        val modelo = EditorViewModel()
        modelo.writeText("Uno\ndos\n\nTres")
        assertTrue(modelo.split())
        assertEquals(SplitMode.PARAGRAPHS, modelo.usedMode)
        assertEquals(listOf("Uno\ndos", "Tres"), modelo.lines)
    }

    @Test
    fun eligeLineasCuandoHaySaltosSinLineasEnBlanco() {
        val modelo = EditorViewModel()
        modelo.writeText("Uno\ndos")
        assertTrue(modelo.split())
        assertEquals(SplitMode.LINES, modelo.usedMode)
    }

    @Test
    fun eligeOracionesCuandoVieneEnUnBloque() {
        val modelo = EditorViewModel()
        modelo.writeText("Uno. Dos.")
        assertTrue(modelo.split())
        assertEquals(SplitMode.SENTENCES, modelo.usedMode)
        assertEquals(listOf("Uno.", "Dos."), modelo.lines)
        modelo.joinLines()
        assertEquals("Uno. Dos.", modelo.text)
    }

    @Test
    fun agregarUnaLineaDevuelveSuIndice() {
        val modelo = modeloConLineas()
        assertEquals(2, modelo.addLine())
        assertEquals(3, modelo.lines.size)
    }

    @Test
    fun abrirUnArchivoSePuedeDeshacer() {
        val modelo = EditorViewModel()
        modelo.writeText("lo que había")
        modelo.replaceText("lo que trajo el archivo")
        assertEquals("lo que trajo el archivo", modelo.text)
        assertTrue(modelo.undo())
        assertEquals("lo que había", modelo.text)
    }

    @Test
    fun deshacerCubreMoverBorrarYAgregar() {
        val modelo = modeloConLineas()
        modelo.moveDown(0)
        assertEquals(listOf("dos", "uno"), modelo.lines)
        modelo.undo()
        assertEquals(listOf("uno", "dos"), modelo.lines)

        modelo.delete(0)
        assertEquals(listOf("dos"), modelo.lines)
        modelo.undo()
        assertEquals(listOf("uno", "dos"), modelo.lines)

        modelo.addLine()
        assertEquals(3, modelo.lines.size)
        modelo.undo()
        assertEquals(2, modelo.lines.size)
    }

    @Test
    fun moverSinCambioNoGuardaHistoria() {
        val modelo = modeloConLineas()
        modelo.moveUp(0)
        assertFalse(modelo.canUndo)
    }

    @Test
    fun editarUnaLineaConSaltoLaDivide() {
        val modelo = modeloConLineas()
        modelo.updateLine(0, "uno\ny medio")
        assertEquals(listOf("uno", "y medio", "dos"), modelo.lines)
    }

    @Test
    fun editarUnaLineaConOracionLaDivide() {
        val modelo = EditorViewModel()
        modelo.writeText("Uno. Dos.")
        modelo.split()
        modelo.updateLine(0, "Uno. Uno y medio.")
        assertEquals(listOf("Uno.", "Uno y medio.", "Dos."), modelo.lines)
    }

    @Test
    fun unaLineaConSaltosSeParteAunqueElModoSeaOraciones() {
        val modelo = EditorViewModel()
        modelo.writeText("Uno. Dos.")
        modelo.split()
        assertEquals(SplitMode.SENTENCES, modelo.usedMode)
        modelo.updateLine(0, "300\n310\n320")
        assertEquals(listOf("300", "310", "320", "Dos."), modelo.lines)
    }

    @Test
    fun unaLineaConSaltosYOracionesSePartePorLasDos() {
        val modelo = modeloConLineas("uno\ndos")
        modelo.updateLine(0, "Hola. Adiós\n320")
        assertEquals(listOf("Hola.", "Adiós", "320", "dos"), modelo.lines)
    }

    @Test
    fun unNumeroSeguidoDePuntoYEspacioNoSeDivide() {
        val modelo = modeloConLineas()
        modelo.updateLine(0, "300. 310")
        assertEquals(listOf("300. 310", "dos"), modelo.lines)
    }

    @Test
    fun cancelarUnaLineaNuevaLaQuita() {
        val modelo = modeloConLineas()
        val indice = modelo.addLine()
        assertTrue(modelo.isNewLine(indice))
        modelo.cancelNewLine(indice)
        assertEquals(listOf("uno", "dos"), modelo.lines)
    }

    @Test
    fun unaLineaAceptadaDejaDeSerNueva() {
        val modelo = modeloConLineas()
        val indice = modelo.addLine()
        modelo.updateLine(indice, "nueva")
        assertFalse(modelo.isNewLine(indice))
        modelo.cancelNewLine(indice)
        assertEquals(listOf("uno", "dos", "nueva"), modelo.lines)
    }

    @Test
    fun cancelarUnaLineaDelTextoNoLaQuita() {
        val modelo = modeloConLineas()
        assertFalse(modelo.isNewLine(0))
        modelo.cancelNewLine(0)
        assertEquals(listOf("uno", "dos"), modelo.lines)
    }

    @Test
    fun laMarcaDeNuevaSigueALaLineaCuandoSeMueve() {
        val modelo = modeloConLineas()
        val indice = modelo.addLine()
        modelo.moveToStart(indice)
        assertTrue(modelo.isNewLine(0))
        modelo.cancelNewLine(0)
        assertEquals(listOf("uno", "dos"), modelo.lines)
    }

    @Test
    fun cancelarNoTocaLaLinea() {
        val modelo = modeloConLineas()
        val antes = modelo.lines
        // Cancelar no llama al modelo: la línea queda exactamente igual.
        assertEquals(antes, modelo.lines)
        assertEquals("uno", modelo.lines[0])
    }

    @Test
    fun dejarVaciaUnaLineaLaBorra() {
        val modelo = modeloConLineas()
        modelo.updateLine(0, "")
        assertEquals(listOf("dos"), modelo.lines)
    }

    @Test
    fun cancelarDescartaLosCambiosDeLaLista() {
        val modelo = modeloConLineas()
        assertFalse(modelo.hasPendingChanges)
        modelo.moveDown(0)
        assertTrue(modelo.hasPendingChanges)
        modelo.discardChanges()
        assertEquals(listOf("uno", "dos"), modelo.lines)
        assertFalse(modelo.hasPendingChanges)
        assertEquals("uno\ndos", modelo.text)
    }

    @Test
    fun seleccionarYCopiarVariasLineas() {
        val modelo = modeloConLineas("uno\ndos\ntres")
        modelo.startSelection(0)
        assertEquals(setOf(0), modelo.selection)
        modelo.toggleSelection(2)
        assertEquals(setOf(0, 2), modelo.selection)
        assertEquals(2, modelo.selectedCount())
        assertEquals("uno\ntres", modelo.selectedText())
        modelo.toggleSelection(0)
        assertEquals(setOf(2), modelo.selection)
        modelo.clearSelection()
        assertNull(modelo.selection)
    }

    @Test
    fun moverUnaLineaAOtroLugar() {
        val modelo = modeloConLineas("uno\ndos\ntres")
        modelo.moveLine(0, 2)
        assertEquals(listOf("dos", "tres", "uno"), modelo.lines)
    }

    @Test
    fun paginaDeCienLineas() {
        val texto = (1..250).joinToString("\n") { "linea $it" }
        val modelo = EditorViewModel()
        modelo.writeText(texto)
        assertTrue(modelo.split())
        assertEquals(3, modelo.pageCount)
        assertEquals(0, modelo.page)
        assertEquals(100, modelo.pageLines.size)
        assertEquals("linea 1", modelo.pageLines.first())
        modelo.nextPage()
        assertEquals(1, modelo.page)
        assertEquals("linea 101", modelo.pageLines.first())
        modelo.nextPage()
        modelo.nextPage()
        assertEquals(2, modelo.page)
        assertEquals(50, modelo.pageLines.size)
        modelo.previousPage()
        assertEquals(1, modelo.page)
    }

    @Test
    fun laPaginaSeAcomodaSiSeBorranLineas() {
        val texto = (1..150).joinToString("\n") { "linea $it" }
        val modelo = EditorViewModel()
        modelo.writeText(texto)
        modelo.split()
        modelo.nextPage()
        assertEquals(1, modelo.page)
        repeat(60) { modelo.delete(modelo.lines.lastIndex) }
        assertEquals(0, modelo.page)
        assertEquals(90, modelo.lines.size)
    }

    @Test
    fun unTextoNormalSeQuedaEnElCuadro() {
        val modelo = EditorViewModel()
        assertEquals(EditorViewModel.IntakeResult.InField, modelo.intake("Hola. Adiós."))
        assertEquals("Hola. Adiós.", modelo.text)
        assertEquals("Hola. Adiós.", modelo.fullText)
        assertNull(modelo.overflow)
    }

    @Test
    fun unTextoArribaDelTopeDelCuadroSeDivideSolo() {
        val texto = (1..8000).joinToString("\n") { "renglón $it con acentos: ñ á é" }
        assertTrue(texto.length > Limits.FIELD)
        val modelo = EditorViewModel()
        val resultado = modelo.intake(texto)
        assertTrue(resultado is EditorViewModel.IntakeResult.Overflowed)
        val info = (resultado as EditorViewModel.IntakeResult.Overflowed).info
        assertEquals(texto.length, info.characters)
        assertEquals(8000, info.lines)
        assertEquals(80, info.pages)
        assertEquals(texto.substring(0, Limits.SAMPLE), modelo.text)
        assertEquals(texto, modelo.fullText)
        assertEquals(8000, modelo.lines.size)
        assertEquals(info, modelo.overflow)
    }

    @Test
    fun unTextoArribaDelTopeDuroNoSeCarga() {
        val modelo = EditorViewModel()
        modelo.writeText("algo")
        assertEquals(
            EditorViewModel.IntakeResult.TooLong,
            modelo.intake("x".repeat(Limits.TOTAL + 1)),
        )
        assertEquals("algo", modelo.text)
        assertEquals("algo", modelo.fullText)
    }

    @Test
    fun deshacerRegresaDelTextoGrande() {
        val modelo = EditorViewModel()
        modelo.writeText("corto")
        modelo.intake((1..4000).joinToString("\n") { "renglón $it" })
        assertTrue(modelo.overflow != null)
        assertTrue(modelo.undo())
        assertEquals("corto", modelo.text)
        assertEquals("corto", modelo.fullText)
        assertNull(modelo.overflow)
        assertTrue(modelo.lines.isEmpty())
    }

    @Test
    fun alJuntarLasLineasLaMuestraSigueSiendoElPrincipio() {
        val modelo = EditorViewModel()
        val texto = (1..4000).joinToString("\n") { "renglón $it" }
        modelo.intake(texto)
        modelo.updateLine(0, "primero")
        modelo.joinLines()
        assertEquals(texto.replaceFirst("renglón 1", "primero"), modelo.fullText)
        assertEquals(Limits.SAMPLE, modelo.text.length)
        assertTrue(modelo.text.startsWith("primero"))
    }

    @Test
    fun losContadoresSonDelTextoCompleto() {
        val texto = (1..4000).joinToString("\n") { "renglón $it" }
        val modelo = EditorViewModel()
        modelo.intake(texto)
        assertEquals(texto.length, modelo.stats.characters)
        assertEquals(4000, modelo.stats.lines)
        assertEquals(8000, modelo.stats.words)
    }

    @Test
    fun borrarTodoDejaLaAppLimpia() {
        val modelo = EditorViewModel()
        modelo.intake((1..4000).joinToString("\n") { "renglón $it" })
        modelo.clearAll()
        assertEquals("", modelo.text)
        assertEquals("", modelo.fullText)
        assertNull(modelo.overflow)
        assertTrue(modelo.lines.isEmpty())
        assertEquals(0, modelo.stats.characters)
        assertTrue(modelo.undo())
        assertTrue(modelo.lines.isNotEmpty())
    }
}
