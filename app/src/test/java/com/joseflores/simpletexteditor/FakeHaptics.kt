package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.ui.Haptics

/** Anota cada vibración que la app pide, para poder revisarla. */
class FakeHaptics : Haptics {
    val llamadas = mutableListOf<String>()

    override fun open() {
        llamadas.add("open")
    }
}
