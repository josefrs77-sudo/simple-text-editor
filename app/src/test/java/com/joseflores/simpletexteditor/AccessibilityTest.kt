package com.joseflores.simpletexteditor

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalDensity
import org.robolectric.RobolectricTestRunner
import androidx.test.platform.app.InstrumentationRegistry
import com.joseflores.simpletexteditor.ui.AppRoot
import com.joseflores.simpletexteditor.ui.EditorViewModel
import com.joseflores.simpletexteditor.ui.theme.SimpleTextEditorTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class AccessibilityTest {

    @get:Rule
    val rule = createComposeRule()

    private fun start(clipboard: FakeClipboard = FakeClipboard("Uno. Dos.")) {
        rule.setContent {
            SimpleTextEditorTheme {
                AppRoot(clipboard = clipboard, viewModel = EditorViewModel())
            }
        }
    }

    /** Every control must read once, have a label and measure at least 48 dp. */
    private fun revisarControles(pantalla: String) {
        val densidad = InstrumentationRegistry.getInstrumentation()
            .targetContext.resources.displayMetrics.density
        val minimo = (48 * densidad).toInt()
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
        rule.onNodeWithText("Dividir").performClick()
        revisarControles("lista de líneas")
    }

    @Test
    fun lasVentanasTienenControlesEtiquetados() {
        start()
        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Dividir por: Automático").performClick()
        revisarControles("ventana de modo de división")
    }

    @Test
    fun aguantaElTamanoDeLetraGrande() {
        val densidad = InstrumentationRegistry.getInstrumentation()
            .targetContext.resources.displayMetrics.density
        rule.setContent {
            CompositionLocalProvider(LocalDensity provides Density(densidad, 2f)) {
                SimpleTextEditorTheme {
                    AppRoot(clipboard = FakeClipboard("Uno. Dos."), viewModel = EditorViewModel())
                }
            }
        }
        rule.onNodeWithText("Pegar").assertIsDisplayed()
        rule.onNodeWithText("Pegar").performClick()
        rule.onNodeWithText("Dividir").assertIsDisplayed()
        rule.onNodeWithText("Copiar todo").assertIsDisplayed()
        rule.onNodeWithText("Dividir").performClick()
        rule.onNodeWithText("Volver al texto").assertIsDisplayed()
    }
}
