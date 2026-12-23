package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.ui.HapticMoments
import com.joseflores.simpletexteditor.ui.HapticUsage
import org.junit.Assert.assertEquals
import org.junit.Test

/** Los cuatro momentos piden constantes del sistema, y no todas la misma. */
class HapticMomentsTest {

    @Test
    fun laAppPideUnaAlarmaDeCientoCincuentaMilisegundos() {
        assertEquals(HapticUsage.ALARM, HapticMoments.OPEN_USAGE)
        assertEquals(150L, HapticMoments.OPEN_MILLIS)
        assertEquals(250L, HapticMoments.OPEN_DELAY_MILLIS)
    }
}
