package com.joseflores.simpletexteditor

import android.view.HapticFeedbackConstants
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
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTouchInput
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import com.joseflores.simpletexteditor.ui.AppRoot
import com.joseflores.simpletexteditor.ui.DIALOG_TAG
import com.joseflores.simpletexteditor.ui.EditorViewModel
import com.joseflores.simpletexteditor.model.Limits
import com.joseflores.simpletexteditor.ui.theme.SimpleTextEditorTheme

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class FlowTest {

    @get:Rule
    val rule = createComposeRule()

    private lateinit var viewModel: EditorViewModel

    private fun start(
        clipboard: FakeClipboard = FakeClipboard(""),
        haptics: FakeHaptics = FakeHaptics(),
    ) {
        viewModel = EditorViewModel()
        rule.setContent {
            SimpleTextEditorTheme {
                AppRoot(
                    clipboard = clipboard,
                    viewModel = viewModel,
                    haptics = haptics,
                    openDelayMillis = 0,
                )
            }
        }
    }

    /** A button inside a dialog, ignoring the screen behind it. */
    private fun enLaVentana(texto: String) =
        rule.onNode(hasText(texto) and hasAnyAncestor(hasTestTag(DIALOG_TAG)))

    private fun escribir(texto: String) {
        rule.onNode(hasSetTextAction()).performTextReplacement(texto)
    }

    private fun dividir() {
        rule.onNodeWithText("Dividir").performClick()
    }

    @Test
    fun yaNoHayBotonPegarYLasAccionesVivenEnMasOpciones() {
        start()
        rule.onNodeWithText("Pegar").assertDoesNotExist()
        rule.onNodeWithText("Más opciones").assertExists()
        rule.onNodeWithText("Copiar todo").assertDoesNotExist()
    }

    @Test
    fun escribirCuentaYDivide() {
        val texto = "Primera línea\nSegunda línea"
        start()
        rule.onNodeWithText("Palabras: 0, caracteres: 0, líneas: 0").assertExists()
        rule.onNodeWithText("Dividir").assertDoesNotExist()

        escribir(texto)
        rule.onNodeWithText("Palabras: 4, caracteres: ${texto.length}, líneas: 2").assertExists()

        dividir()
        rule.onNodeWithText("2 líneas").assertExists()
        rule.onNodeWithContentDescription("Línea 1: Primera línea").assertExists()
        rule.onNodeWithContentDescription("Línea 2: Segunda línea").assertExists()
    }

    @Test
    fun divideSoloPorParrafosCuandoHayLineasEnBlanco() {
        start()
        escribir("Uno\ndos\n\nTres")
        dividir()
        rule.onNodeWithText("2 líneas").assertExists()
        rule.onNodeWithContentDescription("Línea 1: Uno\ndos").assertExists()
        rule.onNodeWithContentDescription("Línea 2: Tres").assertExists()
    }

    @Test
    fun divideSoloPorOracionesCuandoVieneEnUnBloque() {
        start()
        escribir("Uno. Dos.")
        dividir()
        rule.onNodeWithText("2 líneas").assertExists()
        rule.onNodeWithContentDescription("Línea 1: Uno.").assertExists()
        rule.onNodeWithContentDescription("Línea 2: Dos.").assertExists()
    }

    @Test
    fun editarUnaLineaNoAbreElTecladoSolo() {
        start()
        escribir("Primera línea\nSegunda línea")
        dividir()

        rule.onNodeWithContentDescription("Línea 1: Primera línea").performClick()
        rule.onNode(hasSetTextAction()).assertExists()
        rule.onNode(hasSetTextAction()).assertIsNotFocused()

        rule.onNode(hasSetTextAction()).performTextReplacement("Línea editada")
        rule.onNodeWithText("Aceptar").performClick()
        rule.onNodeWithContentDescription("Línea 1: Línea editada").assertExists()
    }

    @Test
    fun cancelarDejaLaLineaComoEstaba() {
        start()
        escribir("Primera línea\nSegunda línea")
        dividir()

        rule.onNodeWithContentDescription("Línea 1: Primera línea").performClick()
        rule.onNode(hasSetTextAction()).performTextReplacement("")
        rule.onNodeWithText("Cancelar").performClick()
        rule.onNodeWithContentDescription("Línea 1: Primera línea").assertExists()
        rule.onNodeWithText("2 líneas").assertExists()
    }

    @Test
    fun unaLineaEditadaConSaltoSeDivideSola() {
        start()
        escribir("Primera\nSegunda")
        dividir()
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
    fun deshacerCubreEditarMoverBorrarYAgregar() {
        start()
        escribir("Uno\nDos")
        dividir()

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
        rule.onNodeWithText("Aceptar").performClick()
        rule.onNodeWithText("3 líneas").assertExists()
        rule.onNodeWithText("Deshacer").performClick()
        rule.onNodeWithText("2 líneas").assertExists()
    }

    @Test
    fun deshacerCubreAbrirUnArchivo() {
        start()
        viewModel.replaceText("lo que trajo el archivo")
        rule.onNodeWithText("Deshacer").performClick()
        rule.onNodeWithText("Palabras: 0, caracteres: 0, líneas: 0").assertExists()
    }

    @Test
    fun aceptarVuelveAlTexto() {
        start()
        escribir("Uno\nDos")
        dividir()
        rule.onNodeWithText("Aceptar").performClick()
        rule.onNodeWithText("Palabras: 2, caracteres: 7, líneas: 2").assertExists()
    }

    @Test
    fun cancelarSinCambiosNoPregunta() {
        start()
        escribir("Uno\nDos")
        dividir()
        rule.onNodeWithText("Cancelar").performClick()
        rule.onNodeWithText("Descartar cambios").assertDoesNotExist()
        rule.onNodeWithText("Palabras: 2, caracteres: 7, líneas: 2").assertExists()
    }

    @Test
    fun cancelarConCambiosPreguntaYDescarta() {
        start()
        escribir("Uno\nDos")
        dividir()

        rule.onNodeWithContentDescription("Línea 1: Uno").performTouchInput { longClick() }
        rule.onNodeWithText("Mover abajo").performClick()
        rule.onNodeWithContentDescription("Línea 1: Dos").assertExists()

        rule.onNodeWithText("Cancelar").performClick()
        rule.onNodeWithText("Descartar cambios").assertExists()
        enLaVentana("Descartar").performClick()
        rule.onNodeWithText("Palabras: 2, caracteres: 7, líneas: 2").assertExists()

        dividir()
        rule.onNodeWithContentDescription("Línea 1: Uno").assertExists()
    }

    @Test
    fun seleccionarVariasLineasYCopiarlas() {
        val clipboard = FakeClipboard("")
        start(clipboard)
        escribir("Uno\nDos\nTres")
        dividir()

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
    fun copiarTodoGuardaEnElPortapapelesYAvisa() {
        val texto = "Hola mundo"
        val clipboard = FakeClipboard("")
        start(clipboard)
        escribir(texto)
        rule.onNodeWithText("Más opciones").performClick()
        rule.onNodeWithText("Copiar todo").performClick()
        rule.onNodeWithText("Texto copiado").assertExists()
        rule.onNodeWithText("Se copiaron ${texto.length} caracteres al portapapeles.").assertExists()
        enLaVentana("Aceptar").performClick()
        assertEquals(texto, clipboard.value)
    }

    @Test
    fun guardarComoOfreceTextoYWord() {
        start()
        escribir("Hola")
        rule.onNodeWithText("Más opciones").performClick()
        rule.onNodeWithText("Guardar como").performClick()
        rule.onNodeWithText("Texto (.txt)").assertExists()
        rule.onNodeWithText("Word (.docx)").assertExists()
        enLaVentana("Cancelar").performClick()
        rule.onNodeWithText("Word (.docx)").assertDoesNotExist()
    }

    @Test
    fun cancelarUnaLineaNuevaLaQuita() {
        start()
        escribir("Uno\nDos")
        dividir()
        rule.onNodeWithText("Agregar línea").performClick()
        rule.onNode(hasSetTextAction()).performTextReplacement("555 1234")
        rule.onNodeWithText("Cancelar").performClick()
        rule.onNodeWithText("2 líneas").assertExists()
        rule.onNodeWithText("3 líneas").assertDoesNotExist()
    }

    @Test
    fun aceptarUnaLineaNuevaConSaltosLosConvierteEnLineas() {
        start()
        escribir("Uno\nDos")
        dividir()
        rule.onNodeWithText("Agregar línea").performClick()
        rule.onNode(hasSetTextAction()).performTextReplacement("300\n310")
        rule.onNodeWithText("Aceptar").performClick()
        rule.onNodeWithText("4 líneas").assertExists()
        rule.onNodeWithContentDescription("Línea 3: 300").assertExists()
        assertEquals(listOf("Uno", "Dos", "300", "310"), viewModel.lines)
    }

    @Test
    fun editarUnaLineaConSaltosLosConvierteEnLineas() {
        start()
        escribir("Uno. Dos.")
        dividir()
        rule.onNodeWithText("2 líneas").assertExists()
        rule.onNodeWithContentDescription("Línea 1: Uno.").performClick()
        rule.onNode(hasSetTextAction()).performTextReplacement("300\n310")
        rule.onNodeWithText("Aceptar").performClick()
        rule.onNodeWithText("3 líneas").assertExists()
        rule.onNodeWithContentDescription("Línea 1: 300").assertExists()
        rule.onNodeWithContentDescription("Línea 2: 310").assertExists()
    }

    @Test
    fun agregarUnaLineaAbreElEditor() {
        start()
        escribir("Primera línea\nSegunda línea")
        dividir()
        rule.onNodeWithText("Agregar línea").performClick()
        rule.onNodeWithText("Editar línea 3").assertExists()
        rule.onNode(hasSetTextAction()).assertExists()
    }

    @Test
    fun laListaLargaSePagina() {
        start()
        escribir((1..250).joinToString("\n") { "linea $it" })
        dividir()
        rule.onNodeWithText("250 líneas").assertExists()
        rule.onNodeWithText("Página 1 de 3").assertExists()
        rule.onNodeWithContentDescription("Línea 1: linea 1").assertExists()

        rule.onNodeWithText("Siguiente").performClick()
        rule.onNodeWithText("Página 2 de 3").assertExists()
        rule.onNodeWithContentDescription("Línea 101: linea 101").assertExists()

        rule.onNodeWithText("Anterior").performClick()
        rule.onNodeWithText("Página 1 de 3").assertExists()
        rule.onNodeWithContentDescription("Línea 1: linea 1").assertExists()
    }

    @Test
    fun unaListaCortaNoMuestraPaginas() {
        start()
        escribir("Uno\nDos")
        dividir()
        rule.onNodeWithText("Página 1 de 1").assertDoesNotExist()
        rule.onNodeWithText("Siguiente").assertDoesNotExist()
    }

    @Test
    fun guardarComoOfrecePdf() {
        start()
        escribir("Uno. Dos.")
        rule.onNodeWithText("Más opciones").performClick()
        enLaVentana("Guardar como").performClick()
        enLaVentana("Texto (.txt)").assertExists()
        enLaVentana("Word (.docx)").assertExists()
        enLaVentana("PDF (.pdf)").assertExists()
    }

    @Test
    fun unTextoGrandeSeDivideSoloYSeAvisa() {
        start()
        val texto = (1..6000).joinToString("\n") { "renglón $it de la prueba" }
        escribir(texto)
        enLaVentana("Texto dividido").assertExists()
        enLaVentana("Aceptar").performClick()
        rule.onNodeWithText("6000 líneas").assertExists()
        assertEquals(6000, viewModel.lines.size)
        assertEquals(texto.length, viewModel.fullText.length)
    }

    @Test
    fun elTextoGrandeDejaElCuadroConUnaMuestraYVerLasLineas() {
        start()
        val texto = (1..6000).joinToString("\n") { "renglón $it de la prueba" }
        escribir(texto)
        enLaVentana("Aceptar").performClick()
        rule.onNodeWithText("Cancelar").performClick()
        rule.onNodeWithText("Ver las líneas").assertExists()
        rule.onNodeWithText("Dividir").assertDoesNotExist()
        assertEquals(Limits.SAMPLE, viewModel.text.length)
        rule.onNodeWithText("Ver las líneas").performClick()
        rule.onNodeWithText("Página 1 de 60").assertExists()
    }

    @Test
    fun elTextoCompartidoEntraSolo() {
        viewModel = EditorViewModel()
        rule.setContent {
            SimpleTextEditorTheme {
                AppRoot(
                    clipboard = FakeClipboard(""),
                    viewModel = viewModel,
                    incomingText = "Uno\nDos",
                )
            }
        }
        rule.onNodeWithText("Palabras: 2, caracteres: 7, líneas: 2").assertExists()
        assertEquals("Uno\nDos", viewModel.fullText)
    }

    @Test
    fun empezarDeNuevoBorraElTextoGrande() {
        start()
        escribir((1..6000).joinToString("\n") { "renglón $it de la prueba" })
        enLaVentana("Aceptar").performClick()
        rule.onNodeWithText("Cancelar").performClick()
        rule.onNodeWithText("Más opciones").performClick()
        enLaVentana("Empezar de nuevo").performClick()
        enLaVentana("Eliminar").performClick()
        rule.onNodeWithText("Palabras: 0, caracteres: 0, líneas: 0").assertExists()
        assertTrue(viewModel.lines.isEmpty())
    }

    @Test
    fun laPantallaDeProbarVibracionOfreceLasOpcionesDelSistema() {
        start()
        rule.onNodeWithText("Más opciones").performClick()
        rule.mainClock.advanceTimeBy(400)
        enLaVentana("Probar vibración").performClick()
        rule.mainClock.advanceTimeBy(400)
        for (numero in 1..11) {
            rule.onNodeWithContentDescription("Opción $numero:", substring = true).assertExists()
        }
        rule.onNodeWithContentDescription(
            "Opción 1: la pulsación prolongada del sistema, botón",
        ).assertExists()
        rule.onNodeWithContentDescription(
            "Opción 6: una confirmación del sistema, botón",
        ).assertExists()
        rule.onNodeWithContentDescription(
            "Opción 8: 150 milisegundos por el camino viejo, botón",
        ).assertExists()
        rule.onNodeWithContentDescription(
            "Opción 9: 150 milisegundos con categoría de alarma, el que usa la app ahora, botón",
        ).assertExists()
        rule.onNodeWithContentDescription(
            "Opción 10: 150 milisegundos con categoría de notificación, botón",
        ).assertExists()
        rule.onNodeWithContentDescription(
            "Opción 11: 150 milisegundos con alarma y un cuarto de segundo de retraso, botón",
        ).assertExists()
        rule.onNodeWithContentDescription("Opción 12:", substring = true).assertDoesNotExist()
    }

    @Test
    fun cadaOpcionPideSuConstanteDelSistema() {
        val haptics = FakeHaptics()
        start(haptics = haptics)
        rule.onNodeWithText("Más opciones").performClick()
        rule.mainClock.advanceTimeBy(400)
        enLaVentana("Probar vibración").performClick()
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithContentDescription(
            "Opción 1: la pulsación prolongada del sistema, botón",
        ).performScrollTo().performClick()
        rule.onNodeWithContentDescription(
            "Opción 6: una confirmación del sistema, botón",
        ).performScrollTo().performClick()
        rule.onNodeWithContentDescription(
            "Opción 9: 150 milisegundos con categoría de alarma, el que usa la app ahora, botón",
        ).performScrollTo().performClick()
        assertEquals(
            listOf(
                "open",
                "open",
                "constante:${HapticFeedbackConstants.LONG_PRESS}",
                "constante:${HapticFeedbackConstants.CONFIRM}",
                "vibrar:ALARM",
            ),
            haptics.llamadas,
        )
    }

    @Test
    fun laPantallaDiceSiHayLectorConExploracionTactil() {
        start()
        rule.onNodeWithText("Más opciones").performClick()
        rule.mainClock.advanceTimeBy(400)
        enLaVentana("Probar vibración").performClick()
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithText(
            "Lector con exploración táctil: desactivada. Android",
            substring = true,
        ).assertExists()
    }

    @Test
    fun volverRegresaAlTexto() {
        start()
        rule.onNodeWithText("Más opciones").performClick()
        rule.mainClock.advanceTimeBy(400)
        enLaVentana("Probar vibración").performClick()
        rule.mainClock.advanceTimeBy(400)
        rule.onNodeWithText("Volver").performScrollTo().performClick()
        rule.onNodeWithText("Más opciones").assertExists()
        rule.onNodeWithContentDescription("Opción 1:", substring = true).assertDoesNotExist()
    }

    @Test
    fun vibraAlAbrirLaListaYNoAlEscribir() {
        val haptics = FakeHaptics()
        start(haptics = haptics)
        escribir("Uno\nDos")
        assertEquals(emptyList<String>(), haptics.llamadas)
        dividir()
        rule.onNodeWithText("2 líneas").assertExists()
        assertEquals(listOf("open"), haptics.llamadas)
    }

    @Test
    fun vibraAlAbrirLaPantallaDeEditarUnaLinea() {
        val haptics = FakeHaptics()
        start(haptics = haptics)
        escribir("Uno\nDos")
        dividir()
        rule.onNodeWithContentDescription("Línea 1: Uno").performClick()
        rule.onNodeWithText("Editar línea 1").assertExists()
        assertEquals(listOf("open", "open"), haptics.llamadas)
    }

    @Test
    fun vibraAlAbrirElMenuDeMasOpcionesYAlCerrarloNo() {
        val haptics = FakeHaptics()
        start(haptics = haptics)
        rule.onNodeWithText("Más opciones").performClick()
        rule.waitForIdle()
        assertEquals(listOf("open"), haptics.llamadas)
        enLaVentana("Cancelar").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Más opciones").assertExists()
        assertEquals(listOf("open"), haptics.llamadas)
    }

    @Test
    fun vibraAlAbrirElMenuDeLaLineaYAlCambiarDeMenu() {
        val haptics = FakeHaptics()
        start(haptics = haptics)
        escribir("Uno\nDos")
        dividir()
        rule.onNodeWithContentDescription("Línea 1: Uno").performTouchInput { longClick() }
        rule.onNodeWithText("Mover abajo").assertExists()
        assertEquals(listOf("open", "open"), haptics.llamadas)
        enLaVentana("Borrar").performClick()
        rule.onNodeWithText("¿Seguro que quieres borrar la línea 1?", substring = true)
            .assertExists()
        assertEquals(listOf("open", "open", "open"), haptics.llamadas)
    }
}
