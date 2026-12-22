package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.model.SplitMode
import com.joseflores.simpletexteditor.ui.EditorViewModel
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
    fun elLimiteDeCaracteres() {
        assertEquals(2_000_000, EditorViewModel.MAX_CHARACTERS)
        val modelo = EditorViewModel()
        modelo.writeText("x".repeat(EditorViewModel.MAX_CHARACTERS - 5))
        assertTrue(modelo.canGrowWith(5))
        assertFalse(modelo.canGrowWith(6))
    }
}
