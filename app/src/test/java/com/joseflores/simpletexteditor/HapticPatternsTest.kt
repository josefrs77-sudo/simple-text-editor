package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.ui.HapticPatterns
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Los patrones tienen que sentirse: amplitud alta y pulsos largos. */
class HapticPatternsTest {

    private val todos = listOf(
        HapticPatterns.divide,
        HapticPatterns.openLine,
        HapticPatterns.menu,
        HapticPatterns.failure,
    )

    @Test
    fun todosLosPatronesVanConAmplitudAlta() {
        for (patron in todos) {
            assertEquals(patron.durations.size, patron.amplitudes.size)
            assertEquals(255, patron.amplitudes.max())
        }
    }

    @Test
    fun ningunPulsoBajaDeCientoCincuentaMilisegundos() {
        for (patron in todos) {
            for (indice in patron.durations.indices) {
                if (patron.amplitudes[indice] > 0) {
                    assertTrue(
                        "pulso de ${patron.durations[indice]} ms",
                        patron.durations[indice] >= 150,
                    )
                }
            }
        }
    }

    @Test
    fun losSilenciosEntrePulsosSonDeCienMilisegundos() {
        for (patron in listOf(HapticPatterns.openLine, HapticPatterns.menu)) {
            for (indice in patron.durations.indices) {
                if (patron.amplitudes[indice] == 0 && indice > 0) {
                    assertEquals(100, patron.durations[indice])
                }
            }
        }
    }

    @Test
    fun cadaMomentoSuenaDistinto() {
        val duraciones = todos.map { it.totalMillis }
        assertEquals(duraciones.size, duraciones.toSet().size)
    }

    @Test
    fun cadaMomentoSeSienteDistinto() {
        assertEquals(1, pulsos(HapticPatterns.divide))
        assertEquals(2, pulsos(HapticPatterns.openLine))
        assertEquals(3, pulsos(HapticPatterns.menu))
        assertEquals(1, pulsos(HapticPatterns.failure))
        assertTrue(HapticPatterns.failure.totalMillis >= 500)
    }

    private fun pulsos(patron: HapticPatterns.Pattern): Int =
        patron.amplitudes.count { it > 0 }
}
