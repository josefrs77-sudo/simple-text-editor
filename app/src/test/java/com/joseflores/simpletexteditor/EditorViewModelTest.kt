package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.model.SplitMode
import com.joseflores.simpletexteditor.ui.EditorViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EditorViewModelTest {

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
    fun dividePorOracionesSiSeElige() {
        val modelo = EditorViewModel()
        modelo.chooseMode(SplitMode.SENTENCES)
        modelo.writeText("Uno. Dos.")
        assertTrue(modelo.split())
        assertEquals(listOf("Uno.", "Dos."), modelo.lines)
        modelo.joinLines()
        assertEquals("Uno. Dos.", modelo.text)
    }

    @Test
    fun agregarUnaLineaDevuelveSuIndice() {
        val modelo = EditorViewModel()
        modelo.writeText("uno\ndos")
        modelo.split()
        assertEquals(2, modelo.addLine())
        assertEquals(3, modelo.lines.size)
    }

    @Test
    fun pegarAgregaAlFinal() {
        val modelo = EditorViewModel()
        modelo.writeText("uno")
        modelo.appendText(" dos")
        assertEquals("uno dos", modelo.text)
    }
}
