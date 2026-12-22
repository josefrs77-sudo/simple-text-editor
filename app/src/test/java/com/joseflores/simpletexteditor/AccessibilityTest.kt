package com.joseflores.simpletexteditor

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.Density
import org.junit.Assert.assertTrue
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
class AccessibilityTest {

    @get:Rule
    val rule = createComposeRule()

    private fun enLaVentana(texto: String) =
        rule.onNode(hasText(texto) and hasAnyAncestor(hasTestTag(DIALOG_TAG)))

    private fun start(clipboard: FakeClipboard = FakeClipboard("Uno. Dos.")) {
        rule.setContent {
            SimpleTextEditorTheme {
                AppRoot(clipboard = clipboard, viewModel = EditorViewModel())
            }
        }
    }

    /** Every control must read once, have a label and measure at least 48 dp. */
    private fun revisarControles(pantalla: String) {
        val density = androidx.test.core.app.ApplicationProvider
            .getApplicationContext<android.content.Context>()
            .resources.displayMetrics.density
        val minimo = (48 * density).toInt()
        val nodos = rule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick))
            .fetchSemanticsNodes()
        assertTrue("No hay controles en la pantalla $pantalla", nodos.isNotEmpty())
        for (nodo in nodos) {
            val config = nodo.config
            if (config.contains(SemanticsActions.SetText)) continue
            val etiqueta = config.getOrNull(SemanticsProperties.ContentDescription)
                ?.joinToString(" ")
                ?: config.getOrNull(SemanticsProperties.Text)?.joinToString(" ")
            assertTrue(
                "Control sin etiqueta en la pantalla $pantalla: ${nodo.id}",
                !etiqueta.isNullOrBlank(),
            )
            assertTrue(
                "Control muy pequeño en la pantalla $pantalla: $etiqueta mide ${nodo.size.height} px",
                nodo.size.height >= minimo,
            )
        }
    }

    @Test
    fun todasLasPantallasTienenControlesEtiquetados() {
        start()
        revisarControles("texto completo vacío")
        rule.onNodeWithText("Pegar").performClick()
        revisarControles("texto completo con texto")
        rule.onNodeWithText("Dividir por: Automático").performClick()
        rule.onNodeWithText("Automático").performClick()
        revisarControles("lista de líneas")

        rule.onNodeWithContentDescription("Línea 1: Uno.").performTouchInput { longClick() }
        rule.onNodeWithText("Seleccionar").performClick()
        revisarControles("lista en modo selección")
        rule.onNodeWithText("Terminar selección").performClick()

        rule.onNodeWithContentDescription("Línea 1: Uno.").performTouchInput { longClick() }
        rule.onNodeWithText("Mover abajo").performClick()
        rule.onNodeWithText("Cancelar").performClick()
        revisarControles("ventana de descartar cambios")
        enLaVentana("Seguir editando").performClick()
    }

    @Test
    fun lasVentanasTienenControlesEtiquetados() {
        start()
        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Dividir por: Automático").performClick()
        revisarControles("ventana de modo de división")
        enLaVentana("Cancelar").performClick()

        rule.onNodeWithText("Dividir por: Automático").performClick()
        rule.onNodeWithText("Automático").performClick()
        rule.onNodeWithContentDescription("Línea 1: Uno.").performTouchInput { longClick() }
        revisarControles("ventana de opciones de la línea")
        enLaVentana("Cancelar").performClick()
    }

    @Test
    fun aguantaElTamanoDeLetraGrande() {
        val density = androidx.test.core.app.ApplicationProvider
            .getApplicationContext<android.content.Context>()
            .resources.displayMetrics.density
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(density, 2f)) {
                SimpleTextEditorTheme {
                    AppRoot(clipboard = FakeClipboard("Uno. Dos."), viewModel = EditorViewModel())
                }
            }
        }
        rule.onNodeWithText("Pegar").assertIsDisplayed()
        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Dividir por: Automático").assertIsDisplayed()
        rule.onNodeWithText("Copiar todo").assertIsDisplayed()
        rule.onNodeWithText("Dividir por: Automático").performClick()
        rule.onNodeWithText("Automático").performClick()
        rule.onNodeWithText("Aceptar").assertIsDisplayed()
        rule.onNodeWithText("Cancelar").assertIsDisplayed()
    }
}
