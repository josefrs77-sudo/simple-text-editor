package com.joseflores.simpletexteditor

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.joseflores.simpletexteditor.model.SharedTextReader
import com.joseflores.simpletexteditor.ui.AppRoot
import com.joseflores.simpletexteditor.ui.theme.SimpleTextEditorTheme

class MainActivity : ComponentActivity() {

    /** El texto que llega compartido desde otra app, mientras se entrega a la pantalla. */
    private var incoming by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        incoming = SharedTextReader.read(this, intent)
        setContent {
            SimpleTextEditorTheme {
                AppRoot(
                    incomingText = incoming,
                    onIncomingHandled = { incoming = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        incoming = SharedTextReader.read(this, intent)
    }
}
