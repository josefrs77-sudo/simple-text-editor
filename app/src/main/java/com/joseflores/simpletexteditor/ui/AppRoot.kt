package com.joseflores.simpletexteditor.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.joseflores.simpletexteditor.R
import com.joseflores.simpletexteditor.model.TextStatsCalculator

private const val SCREEN_TEXT = 0
private const val SCREEN_LINES = 1
private const val SCREEN_LINE = 2

private sealed interface AppDialog {
    data class Message(val title: String, val message: String) : AppDialog
    data object SplitModeChooser : AppDialog
    data class LineOptions(val index: Int) : AppDialog
    data class DeleteLine(val index: Int) : AppDialog
}

/** The three screens of the app and the dialogs that go with them. */
@Composable
fun AppRoot(
    clipboard: TextClipboard = rememberSystemClipboard(),
    viewModel: EditorViewModel = viewModel(),
) {
    var screen by rememberSaveable { mutableIntStateOf(SCREEN_TEXT) }
    var editingIndex by rememberSaveable { mutableIntStateOf(0) }
    var editSession by rememberSaveable { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf<AppDialog?>(null) }

    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current

    val emptyClipboardTitle = stringResource(R.string.portapapeles_vacio_titulo)
    val emptyClipboardMessage = stringResource(R.string.portapapeles_vacio_mensaje)
    val splitFailedTitle = stringResource(R.string.no_se_pudo_dividir_titulo)
    val splitFailedMessage = stringResource(R.string.no_se_pudo_dividir_mensaje)
    val copiedTitle = stringResource(R.string.texto_copiado_titulo)
    val acceptLabel = stringResource(R.string.aceptar)
    val cancelLabel = stringResource(R.string.cancelar)

    fun openLine(index: Int) {
        editingIndex = index
        editSession += 1
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        screen = SCREEN_LINE
    }

    fun backToText() {
        viewModel.joinLines()
        screen = SCREEN_TEXT
    }

    BackHandler(enabled = screen != SCREEN_TEXT) {
        if (screen == SCREEN_LINES) backToText() else screen = SCREEN_LINES
    }

    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) {
            when (screen) {
                SCREEN_TEXT -> EditorScreen(
                    text = viewModel.text,
                    onTextChange = viewModel::writeText,
                    modeLabel = splitModeLabel(viewModel.mode),
                    onModeClick = { dialog = AppDialog.SplitModeChooser },
                    stats = TextStatsCalculator.stats(viewModel.text),
                    onPaste = {
                        val pasted = clipboard.read()
                        if (pasted.isEmpty()) {
                            dialog = AppDialog.Message(emptyClipboardTitle, emptyClipboardMessage)
                        } else {
                            viewModel.appendText(pasted)
                        }
                    },
                    onSplit = {
                        if (viewModel.split()) {
                            screen = SCREEN_LINES
                        } else {
                            dialog = AppDialog.Message(splitFailedTitle, splitFailedMessage)
                        }
                    },
                    onCopyAll = {
                        clipboard.write(viewModel.text)
                        dialog = AppDialog.Message(
                            copiedTitle,
                            context.getString(
                                R.string.texto_copiado_mensaje,
                                viewModel.text.length,
                            ),
                        )
                    },
                )

                SCREEN_LINES -> LinesScreen(
                    lines = viewModel.lines,
                    onLineClick = { index -> openLine(index) },
                    onLineLongClick = { index -> dialog = AppDialog.LineOptions(index) },
                    onAddLine = { openLine(viewModel.addLine()) },
                    onBackToText = { backToText() },
                )

                else -> {
                    if (viewModel.lines.isEmpty()) {
                        LaunchedEffect(Unit) { screen = SCREEN_LINES }
                    } else {
                        val index = editingIndex.coerceIn(0, viewModel.lines.lastIndex)
                        key(editSession) {
                            LineEditScreen(
                                lineNumber = index + 1,
                                initialText = viewModel.lines[index],
                                onAccept = { newText ->
                                    viewModel.update(index, newText)
                                    screen = SCREEN_LINES
                                },
                                onCancel = { screen = SCREEN_LINES },
                            )
                        }
                    }
                }
            }
        }
    }

    when (val current = dialog) {
        null -> Unit

        is AppDialog.Message -> OptionsDialog(
            title = current.title,
            message = current.message,
            options = listOf(
                DialogOption(acceptLabel) { dialog = null },
            ),
            onDismiss = { dialog = null },
        )

        AppDialog.SplitModeChooser -> SplitModeDialog(
            current = viewModel.mode,
            onSelect = { mode ->
                viewModel.chooseMode(mode)
                dialog = null
            },
            onDismiss = { dialog = null },
        )

        is AppDialog.LineOptions -> OptionsDialog(
            title = stringResource(R.string.opciones_titulo, current.index + 1),
            options = listOf(
                DialogOption(stringResource(R.string.editar)) {
                    dialog = null
                    openLine(current.index)
                },
                DialogOption(stringResource(R.string.mover_arriba)) {
                    dialog = null
                    viewModel.moveUp(current.index)
                },
                DialogOption(stringResource(R.string.mover_abajo)) {
                    dialog = null
                    viewModel.moveDown(current.index)
                },
                DialogOption(stringResource(R.string.mover_principio)) {
                    dialog = null
                    viewModel.moveToStart(current.index)
                },
                DialogOption(stringResource(R.string.mover_final)) {
                    dialog = null
                    viewModel.moveToEnd(current.index)
                },
                DialogOption(stringResource(R.string.borrar), destructive = true) {
                    dialog = AppDialog.DeleteLine(current.index)
                },
                DialogOption(cancelLabel) { dialog = null },
            ),
            onDismiss = { dialog = null },
        )

        is AppDialog.DeleteLine -> OptionsDialog(
            title = stringResource(R.string.borrar_titulo),
            message = stringResource(R.string.borrar_mensaje, current.index + 1),
            options = listOf(
                DialogOption(cancelLabel) { dialog = null },
                DialogOption(stringResource(R.string.eliminar), destructive = true) {
                    viewModel.delete(current.index)
                    dialog = null
                },
            ),
            onDismiss = { dialog = null },
        )
    }
}
