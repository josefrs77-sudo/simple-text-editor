package com.joseflores.simpletexteditor

import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.joseflores.simpletexteditor.ui.AppRoot
import com.joseflores.simpletexteditor.ui.DIALOG_TAG
import com.joseflores.simpletexteditor.ui.EditorViewModel
import com.joseflores.simpletexteditor.ui.theme.SimpleTextEditorTheme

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

    /** A button inside a dialog, ignoring the screen behind it. */
    private fun enLaVentana(texto: String) =
        rule.onNode(hasText(texto) and hasAnyAncestor(hasTestTag(DIALOG_TAG)))

    private fun pegar() {
        rule.onNodeWithText("Pegar").performClick()
    }

    private fun dividirCon(modo: String) {
        rule.onNodeWithText("Dividir por: Automático").performClick()
        rule.onNodeWithText(modo).performClick()
    }

    @Test
    fun pegarCuentaYDivideAlElegirModo() {
        val texto = "Primera línea\nSegunda línea"
        start(FakeClipboard(texto))
        rule.onNodeWithText("Palabras: 0, caracteres: 0, líneas: 0").assertExists()
        rule.onNodeWithText("Dividir").assertDoesNotExist()

        pegar()
        rule.onNodeWithText("Palabras: 4, caracteres: ${texto.length}, líneas: 2").assertExists()
        rule.onNodeWithText("Dividir").assertDoesNotExist()

        dividirCon("Automático")
        rule.onNodeWithText("2 líneas").assertExists()
        rule.onNodeWithContentDescription("Línea 1: Primera línea").assertExists()
        rule.onNodeWithContentDescription("Línea 2: Segunda línea").assertExists()
    }

    @Test
    fun elegirOracionesDivideDeInmediato() {
        start(FakeClipboard("Uno. Dos."))
        pegar()
        rule.onNodeWithText("Dividir por: Automático").performClick()
        rule.onNodeWithText("Oraciones").performClick()
        rule.onNodeWithText("2 líneas").assertExists()
        rule.onNodeWithContentDescription("Línea 1: Uno.").assertExists()
        rule.onNodeWithContentDescription("Línea 2: Dos.").assertExists()
    }

    @Test
    fun editarUnaLineaNoAbreElTecladoSolo() {
        start(FakeClipboard("Primera línea\nSegunda línea"))
        pegar()
        dividirCon("Automático")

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
        pegar()
        dividirCon("Automático")

        rule.onNodeWithContentDescription("Línea 1: Primera línea").performClick()
        rule.onNode(hasSetTextAction()).performTextReplacement("No debe quedar")
        rule.onNodeWithText("Cancelar").performClick()
        rule.onNodeWithContentDescription("Línea 1: Primera línea").assertExists()
    }

    @Test
    fun unaLineaEditadaConSaltoSeDivideSola() {
        start(FakeClipboard("Primera\nSegunda"))
        pegar()
        dividirCon("Automático")
        rule.onNodeWithText("2 líneas").assertExists()

        rule.onNodeWithContentDescription("Línea 1: Primera").performClick()
        rule.onNode(hasSetTextAction()).performTextReplacement("Primera\nParte nueva")
        rule.onNodeWithText("Aceptar").performClick()

        rule.onNodeWithText("3 líneas").assertExists()
        rule.onNodeWithContentDescription("Línea 1: Primera").assertExists()
        rule.onNodeWithContentDescription("Línea 2: Parte nueva").assertExists()
        rule.onNodeWithContentDescription("Línea 3: Segunda").assertExists()
    }

    @Test
    fun unaLineaEditadaConOracionSeDivideSola() {
        start(FakeClipboard("Uno. Dos."))
        pegar()
        dividirCon("Oraciones")
        rule.onNodeWithText("2 líneas").assertExists()

        rule.onNodeWithContentDescription("Línea 1: Uno.").performClick()
        rule.onNode(hasSetTextAction()).performTextReplacement("Uno. Uno y medio.")
        rule.onNodeWithText("Aceptar").performClick()

        rule.onNodeWithText("3 líneas").assertExists()
        rule.onNodeWithContentDescription("Línea 1: Uno.").assertExists()
        rule.onNodeWithContentDescription("Línea 2: Uno y medio.").assertExists()
        rule.onNodeWithContentDescription("Línea 3: Dos.").assertExists()
    }

    @Test
    fun deshacerCubreElPegado() {
        start(FakeClipboard("Hola"))
        pegar()
        pegar()
        rule.onNodeWithText("Palabras: 1, caracteres: 8, líneas: 1").assertExists()
        rule.onNodeWithText("Deshacer").performClick()
        rule.onNodeWithText("Palabras: 1, caracteres: 4, líneas: 1").assertExists()
    }

    @Test
    fun deshacerCubreEditarMoverBorrarYAgregar() {
        start(FakeClipboard("Uno\nDos"))
        pegar()
        dividirCon("Automático")

        rule.onNodeWithContentDescription("Línea 1: Uno").performClick()
        rule.onNode(hasSetTextAction()).performTextReplacement("Uno cambiado")
        rule.onNodeWithText("Aceptar").performClick()
        rule.onNodeWithContentDescription("Línea 1: Uno cambiado").assertExists()
        rule.onNodeWithText("Deshacer").performClick()
        rule.onNodeWithContentDescription("Línea 1: Uno").assertExists()

        rule.onNodeWithContentDescription("Línea 1: Uno").performTouchInput { longClick() }
        rule.onNodeWithText("Mover abajo").performClick()
        rule.onNodeWithContentDescription("Línea 1: Dos").assertExists()
        rule.onNodeWithText("Deshacer").performClick()
        rule.onNodeWithContentDescription("Línea 1: Uno").assertExists()

        rule.onNodeWithContentDescription("Línea 1: Uno").performTouchInput { longClick() }
        rule.onNodeWithText("Borrar").performClick()
        enLaVentana("Eliminar").performClick()
        rule.onNodeWithText("1 línea").assertExists()
        rule.onNodeWithText("Deshacer").performClick()
        rule.onNodeWithText("2 líneas").assertExists()

        rule.onNodeWithText("Agregar línea").performClick()
        rule.onNodeWithText("Cancelar").performClick()
        rule.onNodeWithText("3 líneas").assertExists()
        rule.onNodeWithText("Deshacer").performClick()
        rule.onNodeWithText("2 líneas").assertExists()
    }

    @Test
    fun elMenuDeLaLineaYaNoTraeEditar() {
        start(FakeClipboard("Uno\nDos"))
        pegar()
        dividirCon("Automático")
        rule.onNodeWithContentDescription("Línea 1: Uno").performTouchInput { longClick() }
        rule.onNodeWithText("Editar").assertDoesNotExist()
        rule.onNodeWithText("Seleccionar").assertExists()
        enLaVentana("Cancelar").performClick()
    }

    @Test
    fun aceptarVuelveAlTexto() {
        start(FakeClipboard("Uno\nDos"))
        pegar()
        dividirCon("Automático")
        rule.onNodeWithText("Aceptar").performClick()
        rule.onNodeWithText("Palabras: 2, caracteres: 7, líneas: 2").assertExists()
    }

    @Test
    fun cancelarSinCambiosNoPregunta() {
        start(FakeClipboard("Uno\nDos"))
        pegar()
        dividirCon("Automático")
        rule.onNodeWithText("Cancelar").performClick()
        rule.onNodeWithText("Descartar cambios").assertDoesNotExist()
        rule.onNodeWithText("Palabras: 2, caracteres: 7, líneas: 2").assertExists()
    }

    @Test
    fun cancelarConCambiosPreguntaYDescarta() {
        start(FakeClipboard("Uno\nDos"))
        pegar()
        dividirCon("Automático")

        rule.onNodeWithContentDescription("Línea 1: Uno").performTouchInput { longClick() }
        rule.onNodeWithText("Mover abajo").performClick()
        rule.onNodeWithContentDescription("Línea 1: Dos").assertExists()

        rule.onNodeWithText("Cancelar").performClick()
        rule.onNodeWithText("Descartar cambios").assertExists()
        enLaVentana("Descartar").performClick()
        rule.onNodeWithText("Palabras: 2, caracteres: 7, líneas: 2").assertExists()

        dividirCon("Automático")
        rule.onNodeWithContentDescription("Línea 1: Uno").assertExists()
    }

    @Test
    fun seleccionarVariasLineasYCopiarlas() {
        val clipboard = FakeClipboard("Uno\nDos\nTres")
        start(clipboard)
        pegar()
        dividirCon("Automático")

        rule.onNodeWithContentDescription("Línea 1: Uno").performTouchInput { longClick() }
        rule.onNodeWithText("Seleccionar").performClick()
        rule.onNodeWithText("Marcadas: 1 de 3").assertExists()

        rule.onNodeWithContentDescription("Línea 3: Tres").performClick()
        rule.onNodeWithText("Marcadas: 2 de 3").assertExists()

        rule.onNodeWithText("Copiar").performClick()
        rule.onNodeWithText("Líneas copiadas").assertExists()
        rule.onNodeWithText("Se copiaron 2 líneas al portapapeles.").assertExists()
        assertEquals("Uno\nTres", clipboard.value)

        enLaVentana("Aceptar").performClick()
        rule.onNodeWithText("3 líneas").assertExists()
    }

    @Test
    fun portapapelesVacioAvisaEnUnaVentana() {
        start(FakeClipboard(""))
        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Portapapeles vacío").assertExists()
        enLaVentana("Aceptar").performClick()
        rule.onNodeWithText("Portapapeles vacío").assertDoesNotExist()
    }

    @Test
    fun copiarTodoGuardaEnElPortapapelesYAvisa() {
        val texto = "Hola mundo"
        val clipboard = FakeClipboard(texto)
        start(clipboard)
        pegar()
        clipboard.value = ""
        rule.onNodeWithText("Copiar todo").performClick()
        rule.onNodeWithText("Texto copiado").assertExists()
        rule.onNodeWithText("Se copiaron ${texto.length} caracteres al portapapeles.").assertExists()
        enLaVentana("Aceptar").performClick()
        assertEquals(texto, clipboard.value)
    }

    @Test
    fun agregarUnaLineaAbreElEditor() {
        start(FakeClipboard("Primera línea\nSegunda línea"))
        pegar()
        dividirCon("Automático")
        rule.onNodeWithText("Agregar línea").performClick()
        rule.onNodeWithText("Editar línea 3").assertExists()
        rule.onNode(hasSetTextAction()).assertExists()
    }
}
