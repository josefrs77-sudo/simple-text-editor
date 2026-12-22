package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.model.LineOps
import org.junit.Assert.assertEquals
import org.junit.Test

class LineOpsTest {

    private val lineas = listOf("uno", "dos", "tres")

    @Test
    fun moverArriba() {
        assertEquals(listOf("dos", "uno", "tres"), LineOps.moveUp(lineas, 1))
        assertEquals(lineas, LineOps.moveUp(lineas, 0))
    }

    @Test
    fun moverAbajo() {
        assertEquals(listOf("uno", "tres", "dos"), LineOps.moveDown(lineas, 1))
        assertEquals(lineas, LineOps.moveDown(lineas, 2))
    }

    @Test
    fun moverAlPrincipioYAlFinal() {
        assertEquals(listOf("tres", "uno", "dos"), LineOps.moveToStart(lineas, 2))
        assertEquals(listOf("uno", "tres", "dos"), LineOps.moveToEnd(lineas, 1))
    }

    @Test
    fun borrar() {
        assertEquals(listOf("uno", "tres"), LineOps.delete(lineas, 1))
        assertEquals(lineas, LineOps.delete(lineas, 9))
    }

    @Test
    fun agregar() {
        assertEquals(listOf("uno", "dos", "tres", ""), LineOps.add(lineas))
    }

    @Test
    fun moverUnaLineaAOtroLugar() {
        assertEquals(listOf("dos", "tres", "uno"), LineOps.move(lineas, 0, 2))
        assertEquals(listOf("tres", "uno", "dos"), LineOps.move(lineas, 2, 0))
        assertEquals(lineas, LineOps.move(lineas, 1, 1))
        assertEquals(lineas, LineOps.move(lineas, 0, 9))
    }

    @Test
    fun reemplazarUnaLineaPorVarias() {
        assertEquals(
            listOf("uno", "dos a", "dos b", "tres"),
            LineOps.replaceWith(lineas, 1, listOf("dos a", "dos b")),
        )
    }

    @Test
    fun editarUnaLinea() {
        assertEquals(listOf("uno", "DOS", "tres"), LineOps.update(lineas, 1, "DOS"))
    }

    @Test
    fun dejarVaciaUnaLineaLaBorra() {
        assertEquals(listOf("uno", "tres"), LineOps.update(lineas, 1, ""))
    }

    @Test
    fun unaLineaQueYaEstabaVaciaSeConserva() {
        val conVacia = listOf("uno", "", "tres")
        assertEquals(listOf("uno", "", "tres"), LineOps.update(conVacia, 1, ""))
    }
}
