package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.ui.Haptics
import com.joseflores.simpletexteditor.ui.VibrationTest

/** Anota cada vibración que la app pide, para poder revisarla. */
class FakeHaptics : Haptics {
    val llamadas = mutableListOf<String>()

    override fun open() {
        llamadas.add("open")
    }

    override fun play(test: VibrationTest) {
        llamadas.add(
            when (test) {
                is VibrationTest.Constant -> "constante:${test.id}"
                is VibrationTest.Vibrate -> "vibrar:${test.usage.name}"
            },
        )
    }
}
