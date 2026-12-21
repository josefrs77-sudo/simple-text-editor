package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.model.TextStatsCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class TextStatsTest {

    @Test
    fun textoVacio() {
        val stats = TextStatsCalculator.stats("")
        assertEquals(0, stats.words)
        assertEquals(0, stats.characters)
        assertEquals(0, stats.lines)
    }

    @Test
    fun unaSolaLinea() {
        val stats = TextStatsCalculator.stats("Hola mundo")
        assertEquals(2, stats.words)
        assertEquals(10, stats.characters)
        assertEquals(1, stats.lines)
    }

    @Test
    fun variasLineasConUnaVacia() {
        val stats = TextStatsCalculator.stats("Hola\n\nmundo")
        assertEquals(2, stats.words)
        assertEquals(3, stats.lines)
    }

    @Test
    fun espaciosDeMasNoCuentanComoPalabras() {
        assertEquals(2, TextStatsCalculator.countWords("  hola   mundo  "))
    }
}
