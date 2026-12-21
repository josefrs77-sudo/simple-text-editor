package com.joseflores.simpletexteditor



import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import org.robolectric.RobolectricTestRunner
import com.joseflores.simpletexteditor.ui.AppRoot
import com.joseflores.simpletexteditor.ui.EditorViewModel
import com.joseflores.simpletexteditor.ui.theme.SimpleTextEditorTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class FlowTest {

    @get:Rule
    val rule = createComposeRule()

    private fun start(clipboard: FakeClipboard) {
        rule.setContent {
            SimpleTextEditorTheme {
                AppRoot(clipboard = clipboard, viewModel = EditorViewModel())
            }
        }
    }

    @Test
    fun pegarCuentaYDivide() {
        val texto = "Primera línea\nSegunda línea"
        start(FakeClipboard(texto))
        rule.onNodeWithText("Palabras: 0, caracteres: 0, líneas: 0").assertExists()
        rule.onNodeWithText("Dividir").assertDoesNotExist()

        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Palabras: 4, caracteres: ${texto.length}, líneas: 2").assertExists()

        rule.onNodeWithText("Dividir").performClick()
        rule.onNodeWithText("2 líneas").assertExists()
        rule.onNodeWithContentDescription("Línea 1: Primera línea").assertExists()
        rule.onNodeWithContentDescription("Línea 2: Segunda línea").assertExists()
    }

    @Test
    fun editarUnaLineaNoAbreElTecladoSolo() {
        start(FakeClipboard("Primera línea\nSegunda línea"))
        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Dividir").performClick()

        rule.onNodeWithContentDescription("Línea 1: Primera línea").performClick()
        rule.onNode(hasSetTextAction()).assertExists()
        rule.onNode(hasSetTextAction()).assertIsNotFocused()

        rule.onNode(hasSetTextAction()).performTextReplacement("Línea editada")
        rule.onNodeWithText("Aceptar").performClick()
        rule.onNodeWithContentDescription("Línea 1: Línea editada").assertExists()
    }

    @Test
    fun cancelarNoCambiaLaLinea() {
        start(FakeClipboard("Primera línea\nSegunda línea"))
        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Dividir").performClick()

        rule.onNodeWithContentDescription("Línea 1: Primera línea").performClick()
        rule.onNode(hasSetTextAction()).performTextReplacement("No debe quedar")
        rule.onNodeWithText("Cancelar").performClick()
        rule.onNodeWithContentDescription("Línea 1: Primera línea").assertExists()
    }

    @Test
    fun moverUnaLineaHaciaAbajo() {
        start(FakeClipboard("Primera línea\nSegunda línea"))
        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Dividir").performClick()

        rule.onNodeWithContentDescription("Línea 1: Primera línea")
            .performTouchInput { longClick() }
        rule.onNodeWithText("Mover abajo").performClick()
        rule.onNodeWithContentDescription("Línea 1: Segunda línea").assertExists()
        rule.onNodeWithContentDescription("Línea 2: Primera línea").assertExists()
    }

    @Test
    fun borrarUnaLineaPideConfirmacion() {
        start(FakeClipboard("Primera línea\nSegunda línea"))
        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Dividir").performClick()

        rule.onNodeWithContentDescription("Línea 1: Primera línea")
            .performTouchInput { longClick() }
        rule.onNodeWithText("Borrar").performClick()
        rule.onNodeWithText("¿Seguro que quieres borrar la línea 1? Esta acción no se puede deshacer.")
            .assertExists()
        rule.onNodeWithText("Eliminar").performClick()
        rule.onNodeWithText("1 línea").assertExists()
        rule.onNodeWithContentDescription("Línea 1: Segunda línea").assertExists()
    }

    @Test
    fun volverAlTextoJuntaLasLineas() {
        val texto = "Primera línea\nSegunda línea"
        start(FakeClipboard(texto))
        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Dividir").performClick()
        rule.onNodeWithText("Volver al texto").performClick()
        rule.onNodeWithText("Palabras: 4, caracteres: ${texto.length}, líneas: 2").assertExists()
    }

    @Test
    fun portapapelesVacioAvisaEnUnaVentana() {
        start(FakeClipboard(""))
        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Portapapeles vacío").assertExists()
        rule.onNodeWithText("Aceptar").performClick()
        rule.onNodeWithText("Portapapeles vacío").assertDoesNotExist()
    }

    @Test
    fun copiarTodoGuardaEnElPortapapelesYAvisa() {
        val texto = "Hola mundo"
        val clipboard = FakeClipboard(texto)
        start(clipboard)
        rule.onNodeWithText("Pegar").performClick()
        clipboard.value = ""
        rule.onNodeWithText("Copiar todo").performClick()
        rule.onNodeWithText("Texto copiado").assertExists()
        rule.onNodeWithText("Se copiaron ${texto.length} caracteres al portapapeles.").assertExists()
        rule.onNodeWithText("Aceptar").performClick()
        assertEquals(texto, clipboard.value)
    }

    @Test
    fun cambiarElModoDeDivision() {
        start(FakeClipboard("Uno. Dos."))
        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Dividir por: Automático").performClick()
        rule.onNodeWithText("Oraciones").performClick()
        rule.onNodeWithText("Dividir por: Oraciones").assertExists()
        rule.onNodeWithText("Dividir").performClick()
        rule.onNodeWithText("2 líneas").assertExists()
    }

    @Test
    fun agregarUnaLineaAbreElEditor() {
        start(FakeClipboard("Primera línea\nSegunda línea"))
        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Dividir").performClick()
        rule.onNodeWithText("Agregar línea").performClick()
        rule.onNodeWithText("Editar línea 3").assertExists()
        rule.onNode(hasSetTextAction()).assertExists()
    }
}
