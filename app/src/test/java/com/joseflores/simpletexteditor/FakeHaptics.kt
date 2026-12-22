package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.ui.Haptics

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
}
