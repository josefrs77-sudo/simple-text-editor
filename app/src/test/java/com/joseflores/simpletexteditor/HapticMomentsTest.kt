package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.ui.HapticMoments
import org.junit.Assert.assertEquals
import org.junit.Test

/** Los cuatro momentos piden constantes del sistema, y no todas la misma. */
class HapticMomentsTest {

    @Test
    fun laAppPideCienMilisegundosConFuerzaMaxima() {
        assertEquals(100L, HapticMoments.OPEN_MILLIS)
        assertEquals(255, HapticMoments.OPEN_AMPLITUDE)
    }
}
