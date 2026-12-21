package com.joseflores.simpletexteditor.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString

/** The clipboard, behind a small interface so tests can replace it. */
interface TextClipboard {
    fun read(): String
    fun write(text: String)
}

@Composable
fun rememberSystemClipboard(): TextClipboard {
    val manager = LocalClipboardManager.current
    return remember(manager) {
        object : TextClipboard {
            override fun read(): String = manager.getText()?.text.orEmpty()

            override fun write(text: String) {
                manager.setText(AnnotatedString(text))
            }
        }
    }
}
