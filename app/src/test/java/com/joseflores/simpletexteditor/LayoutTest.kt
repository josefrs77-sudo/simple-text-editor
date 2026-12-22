package com.joseflores.simpletexteditor

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.joseflores.simpletexteditor.ui.AppRoot
import com.joseflores.simpletexteditor.ui.EditorViewModel
import com.joseflores.simpletexteditor.ui.theme.SimpleTextEditorTheme

/**
 * The text field keeps almost the whole screen, Dividir goes alone and full
 * width, and the rest of the actions live behind "Más opciones".
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class LayoutTest {

    @get:Rule
    val rule = createComposeRule()

    private fun start() {
        rule.setContent {
            SimpleTextEditorTheme {
                AppRoot(clipboard = FakeClipboard(""), viewModel = EditorViewModel())
            }
        }
    }

    private fun nodo(texto: String) = rule.onNodeWithText(texto).fetchSemanticsNode()

    /** Divide y edita una línea para que exista algo que deshacer. */
    private fun prepararTextoConDeshacer() {
        rule.onNode(hasSetTextAction()).performTextReplacement("Uno. Dos.")
        rule.onNodeWithText("Dividir").performClick()
        rule.onNodeWithContentDescription("Línea 1: Uno.").performClick()
        rule.onNode(hasSetTextAction()).performTextReplacement("Uno editado.")
        rule.onNodeWithText("Aceptar").performClick()
        rule.onNodeWithText("Aceptar").performClick()
    }

    @Test
    fun elCampoDeTextoTomaCasiTodaLaPantalla() {
        start()
        rule.onNode(hasSetTextAction()).performTextReplacement("Uno. Dos.")
        val pantalla = rule.onRoot().fetchSemanticsNode().size.height
        val campo = rule.onNode(hasSetTextAction()).fetchSemanticsNode()
        assertTrue(
            "el campo mide ${campo.size.height} de $pantalla",
            campo.size.height > pantalla / 2,
        )
    }

    @Test
    fun dividirVaSoloYDebajoLaFilaDeDos() {
        start()
        prepararTextoConDeshacer()

        val pantalla = rule.onRoot().fetchSemanticsNode().size.width
        val dividir = nodo("Dividir")
        val deshacer = nodo("Deshacer")
        val mas = nodo("Más opciones")

        assertTrue(dividir.boundsInRoot.width > pantalla * 0.8f)
        assertTrue(dividir.boundsInRoot.bottom <= deshacer.boundsInRoot.top + 1f)
        assertEquals(deshacer.boundsInRoot.top, mas.boundsInRoot.top, 1f)
        assertTrue(deshacer.boundsInRoot.left < mas.boundsInRoot.left)
        assertTrue(mas.boundsInRoot.width < pantalla * 0.6f)
    }

    @Test
    fun sinTextoNoHayDividirNiDeshacer() {
        start()
        rule.onNodeWithText("Dividir").assertDoesNotExist()
        rule.onNodeWithText("Deshacer").assertDoesNotExist()
        rule.onNodeWithText("Más opciones").assertExists()
    }

    @Test
    fun elMenuTraeLasCuatroOpcionesEnOrden() {
        start()
        rule.onNode(hasSetTextAction()).performTextReplacement("Uno. Dos.")
        rule.onNodeWithText("Más opciones").performClick()

        val copiar = nodo("Copiar todo")
        val compartir = nodo("Compartir")
        val guardar = nodo("Guardar como")
        val abrir = nodo("Abrir archivo")

        assertTrue(copiar.boundsInRoot.top < compartir.boundsInRoot.top)
        assertTrue(compartir.boundsInRoot.top < guardar.boundsInRoot.top)
        assertTrue(guardar.boundsInRoot.top < abrir.boundsInRoot.top)
        assertEquals(copiar.boundsInRoot.left, compartir.boundsInRoot.left, 1f)
    }
}
