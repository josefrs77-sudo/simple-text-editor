package com.joseflores.simpletexteditor

import android.view.HapticFeedbackConstants
import com.joseflores.simpletexteditor.ui.HapticMoments
import org.junit.Assert.assertEquals
import org.junit.Test

/** Los cuatro momentos piden constantes del sistema, y no todas la misma. */
class HapticMomentsTest {

    @Test
    fun laAppUsaElEfectoQueYaSeSiente() {
        assertEquals(HapticFeedbackConstants.LONG_PRESS, HapticMoments.OPEN)
    }
}
