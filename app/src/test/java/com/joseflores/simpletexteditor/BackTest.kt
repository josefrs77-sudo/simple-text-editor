package com.joseflores.simpletexteditor

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.joseflores.simpletexteditor.ui.AppRoot
import com.joseflores.simpletexteditor.ui.EditorViewModel
import com.joseflores.simpletexteditor.ui.theme.SimpleTextEditorTheme

/**
 * The back button and the reader's back gesture must never throw the user out
 * to the app behind: in selection it ends the selection, editing a line it
 * returns to the list, and in the list it behaves like Cancel.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class BackTest {

    @get:Rule
    val rule = createAndroidComposeRule<ComponentActivity>()

    private fun start() {
        rule.setContent {
            SimpleTextEditorTheme {
                AppRoot(clipboard = FakeClipboard(""), viewModel = EditorViewModel())
            }
        }
    }

    private fun atras() {
        rule.runOnUiThread {
            rule.activity.onBackPressedDispatcher.onBackPressed()
        }
        rule.waitForIdle()
    }

    private fun escribirYdividir(texto: String) {
        rule.onNode(hasSetTextAction()).performTextReplacement(texto)
        rule.onNodeWithText("Dividir").performClick()
    }

    @Test
    fun atrasEnSeleccionTerminaLaSeleccion() {
        start()
        escribirYdividir("Uno\nDos\nTres")
        rule.onNodeWithContentDescription("Línea 1: Uno").performTouchInput { longClick() }
        rule.onNodeWithText("Seleccionar").performClick()
        rule.onNodeWithText("Marcadas: 1 de 3").assertExists()

        atras()

        rule.onNodeWithText("3 líneas").assertExists()
        rule.onNodeWithText("Aceptar").assertExists()
    }

    @Test
    fun atrasEditandoUnaLineaVuelveALaLista() {
        start()
        escribirYdividir("Uno\nDos")
        rule.onNodeWithContentDescription("Línea 1: Uno").performClick()
        rule.onNodeWithText("Editar línea 1").assertExists()

        atras()

        rule.onNodeWithText("2 líneas").assertExists()
        rule.onNodeWithContentDescription("Línea 1: Uno").assertExists()
    }

    @Test
    fun atrasEnLaListaSinCambiosVuelveAlTexto() {
        start()
        escribirYdividir("Uno\nDos")
        rule.onNodeWithText("2 líneas").assertExists()

        atras()

        rule.onNodeWithText("Palabras: 2, caracteres: 7, líneas: 2").assertExists()
        rule.onNodeWithText("Dividir").assertExists()
    }

    @Test
    fun atrasEnLaListaConCambiosPregunta() {
        start()
        escribirYdividir("Uno\nDos")
        rule.onNodeWithContentDescription("Línea 1: Uno").performTouchInput { longClick() }
        rule.onNodeWithText("Mover abajo").performClick()

        atras()

        rule.onNodeWithText("Descartar cambios").assertExists()
    }
}
