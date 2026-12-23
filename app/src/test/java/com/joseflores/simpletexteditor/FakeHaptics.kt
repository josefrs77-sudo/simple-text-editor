package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.ui.Haptics
import com.joseflores.simpletexteditor.ui.VibrationTest

/** Anota cada vibración que la app pide, para poder revisarla. */
class FakeHaptics : Haptics {
    val llamadas = mutableListOf<String>()

    override fun divide() {
        llamadas.add("divide")
    }

    override fun openLine() {
        llamadas.add("openLine")
    }

    override fun menu() {
        llamadas.add("menu")
    }

    override fun failure() {
        llamadas.add("failure")
    }

    override fun play(test: VibrationTest) {
        llamadas.add(
            when (test) {
                is VibrationTest.Simple -> "simple:${test.millis}"
                is VibrationTest.Amplitude -> "amplitud:${test.millis}"
                VibrationTest.ThreePulses -> "tres"
            },
        )
    }
}
