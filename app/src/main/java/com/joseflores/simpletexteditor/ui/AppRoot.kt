package com.joseflores.simpletexteditor.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay
import com.joseflores.simpletexteditor.R
import com.joseflores.simpletexteditor.model.DocxWriter
import com.joseflores.simpletexteditor.model.DocumentRead
import com.joseflores.simpletexteditor.model.DocumentReader
import com.joseflores.simpletexteditor.model.Limits
import com.joseflores.simpletexteditor.model.PdfWriter

private const val SCREEN_TEXT = 0
private const val SCREEN_LINES = 1
private const val SCREEN_LINE = 2
private const val SCREEN_VIBRATION = 3

private const val DOCX_MIME =
    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"

private const val PDF_MIME = "application/pdf"

private const val DOC_MIME = "application/msword"

/** Lo más que se lee de un archivo, para no quedarse sin memoria. */
private const val MAX_FILE_BYTES = 9 * 1024 * 1024

private sealed interface AppDialog {
    data class Message(val title: String, val message: String) : AppDialog
    data object MoreOptions : AppDialog
    data object SaveFormat : AppDialog
    data class LineOptions(val index: Int) : AppDialog
    data class DeleteLine(val index: Int) : AppDialog
    data object DiscardLines : AppDialog
    data object DeleteAll : AppDialog
}

/** The three screens of the app and the dialogs that go with them. */
@Composable
fun AppRoot(
    clipboard: TextClipboard = rememberSystemClipboard(),
    viewModel: EditorViewModel = viewModel(),
    haptics: Haptics = rememberAndroidHaptics(),
    incomingText: String? = null,
    onIncomingHandled: () -> Unit = {},
    openDelayMillis: Long = HapticMoments.OPEN_DELAY_MILLIS,
) {
    var screen by rememberSaveable { mutableIntStateOf(SCREEN_TEXT) }
    var editingIndex by rememberSaveable { mutableIntStateOf(0) }
    var editSession by rememberSaveable { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf<AppDialog?>(null) }

    val context = LocalContext.current

    val splitFailedTitle = stringResource(R.string.no_se_pudo_dividir_titulo)
    val splitFailedMessage = stringResource(R.string.no_se_pudo_dividir_mensaje)
    val copiedTitle = stringResource(R.string.texto_copiado_titulo)
    val copiedLinesTitle = stringResource(R.string.lineas_copiadas_titulo)
    val limitTitle = stringResource(R.string.limite_titulo)
    val largeTitle = stringResource(R.string.largo_titulo)
    val tooLargeTitle = stringResource(R.string.demasiado_titulo)
    val deleteAllTitle = stringResource(R.string.borrar_todo_titulo)
    val deleteAllMessage = stringResource(R.string.borrar_todo_mensaje)
    val startOverLabel = stringResource(R.string.empezar_de_nuevo)
    val openFailedTitle = stringResource(R.string.error_abrir_titulo)
    val docOldTitle = stringResource(R.string.doc_viejo_titulo)
    val docOldMessage = stringResource(R.string.doc_viejo_mensaje)
    val bigFileTitle = stringResource(R.string.archivo_grande_titulo)
    val bigFileMessage = stringResource(R.string.archivo_grande_mensaje)
    val openFailedMessage = stringResource(R.string.error_abrir_mensaje)
    val saveFailedTitle = stringResource(R.string.error_guardar_titulo)
    val saveFailedMessage = stringResource(R.string.error_guardar_mensaje)
    val acceptLabel = stringResource(R.string.aceptar)
    val cancelLabel = stringResource(R.string.cancelar)

    fun openLine(index: Int) {
        editingIndex = index
        editSession += 1
        screen = SCREEN_LINE
    }

    /**
     * La vibración va al abrirse una ventana o un menú, no al pulsar el botón,
     * y una sola vez por apertura: si se dispara al recomponer, sería un
     * zumbido sin sentido.
     */
    var lastScreen by remember { mutableStateOf(screen) }
    var lastDialog by remember { mutableStateOf<AppDialog?>(null) }
    LaunchedEffect(screen, dialog) {
        val currentDialog = dialog
        val screenChanged = screen != lastScreen
        val dialogOpened = currentDialog != null && currentDialog != lastDialog
        if (screenChanged || dialogOpened) {
            // El retraso deja pasar la vibración del lector; si la ventana se
            // cierra antes, este efecto se cancela y no vibra.
            delay(openDelayMillis)
            haptics.open()
        }
        lastScreen = screen
        lastDialog = currentDialog
    }

    fun acceptLines() {
        viewModel.joinLines()
        screen = SCREEN_TEXT
    }

    fun cancelLines() {
        if (viewModel.hasPendingChanges) {
            dialog = AppDialog.DiscardLines
        } else {
            acceptLines()
        }
    }

    fun cancelLineEdit(index: Int) {
        if (viewModel.isNewLine(index)) viewModel.cancelNewLine(index)
        screen = SCREEN_LINES
    }

    fun showTooLong(count: Int) {
        dialog = AppDialog.Message(
            limitTitle,
            context.getString(R.string.limite_mensaje, count, Limits.TOTAL),
        )
    }

    /** Recibe un texto que llega de golpe y decide qué hacer con él. */
    fun receive(value: String) {
        when (val result = viewModel.intake(value)) {
            EditorViewModel.IntakeResult.TooLong -> showTooLong(value.length)

            EditorViewModel.IntakeResult.InField -> screen = SCREEN_TEXT

            is EditorViewModel.IntakeResult.Overflowed -> {
                screen = SCREEN_LINES
                dialog = AppDialog.Message(
                    largeTitle,
                    context.getString(
                        R.string.largo_mensaje,
                        result.info.characters,
                        result.info.lines,
                        result.info.pages,
                    ),
                )
            }
        }
    }

    LaunchedEffect(incomingText) {
        if (incomingText != null) {
            receive(incomingText)
            onIncomingHandled()
        }
    }

    val openLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            val bytes = readBytes(context, uri)
            when {
                bytes == null ->
                    dialog = AppDialog.Message(openFailedTitle, openFailedMessage)

                bytes.size > MAX_FILE_BYTES ->
                    dialog = AppDialog.Message(bigFileTitle, bigFileMessage)

                else -> when (val read = DocumentReader.read(bytes)) {
                    is DocumentRead.Text -> receive(read.value)
                    DocumentRead.DocOld -> dialog = AppDialog.Message(docOldTitle, docOldMessage)
                    DocumentRead.Unreadable ->
                        dialog = AppDialog.Message(openFailedTitle, openFailedMessage)
                }
            }
        }
    }

    val saveTxtLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/plain"),
    ) { uri: Uri? ->
        if (uri != null) {
            val ok = writeBytes(context, uri, viewModel.fullText.toByteArray(Charsets.UTF_8))
            if (!ok) dialog = AppDialog.Message(saveFailedTitle, saveFailedMessage)
        }
    }

    val saveDocxLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(DOCX_MIME),
    ) { uri: Uri? ->
        if (uri != null) {
            val docx = DocxWriter.build(viewModel.fullText.split('\n'))
            val ok = writeBytes(context, uri, docx)
            if (!ok) dialog = AppDialog.Message(saveFailedTitle, saveFailedMessage)
        }
    }

    val savePdfLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(PDF_MIME),
    ) { uri: Uri? ->
        if (uri != null) {
            val pdf = PdfWriter.build(viewModel.fullText)
            val ok = writeBytes(context, uri, pdf)
            if (!ok) dialog = AppDialog.Message(saveFailedTitle, saveFailedMessage)
        }
    }

    BackHandler(enabled = screen != SCREEN_TEXT || viewModel.selection != null) {
        when {
            viewModel.selection != null -> viewModel.clearSelection()
            screen == SCREEN_VIBRATION -> screen = SCREEN_TEXT
            screen == SCREEN_LINES -> cancelLines()
            else -> {
                val index = editingIndex.coerceIn(0, (viewModel.lines.lastIndex).coerceAtLeast(0))
                cancelLineEdit(index)
            }
        }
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
                    onTextChange = { newText ->
                        if (newText.length > Limits.FIELD) {
                            receive(newText)
                        } else {
                            viewModel.writeText(newText)
                        }
                    },
                    stats = viewModel.stats,
                    canUndo = viewModel.canUndo,
                    overflow = viewModel.overflow,
                    onDivide = {
                        if (viewModel.split()) {
                            screen = SCREEN_LINES
                        } else {
                            dialog = AppDialog.Message(splitFailedTitle, splitFailedMessage)
                        }
                    },
                    onShowLines = { screen = SCREEN_LINES },
                    onUndo = { viewModel.undo() },
                    onMoreOptions = { dialog = AppDialog.MoreOptions },
                )

                SCREEN_LINES -> LinesScreen(
                    lines = viewModel.lines,
                    pageStart = viewModel.pageStart,
                    pageLines = viewModel.pageLines,
                    page = viewModel.page,
                    pageCount = viewModel.pageCount,
                    selection = viewModel.selection,
                    canUndo = viewModel.canUndo,
                    onLineClick = { index -> openLine(index) },
                    onLineLongClick = { index ->
                        dialog = AppDialog.LineOptions(index)
                    },
                    onToggleLine = { index -> viewModel.toggleSelection(index) },
                    onAddLine = { openLine(viewModel.addLine()) },
                    onUndo = {
                        viewModel.undo()
                        if (viewModel.lines.isEmpty()) screen = SCREEN_TEXT
                    },
                    onPreviousPage = { viewModel.previousPage() },
                    onNextPage = { viewModel.nextPage() },
                    onCopySelected = {
                        val marked = viewModel.selectedCount()
                        clipboard.write(viewModel.selectedText())
                        viewModel.clearSelection()
                        dialog = AppDialog.Message(
                            copiedLinesTitle,
                            context.getString(R.string.lineas_copiadas_mensaje, marked),
                        )
                    },
                    onEndSelection = { viewModel.clearSelection() },
                    onAccept = { acceptLines() },
                    onCancel = { cancelLines() },
                )

                SCREEN_VIBRATION -> VibrationTestScreen(
                    onPlay = { test -> haptics.play(test) },
                    onBack = { screen = SCREEN_TEXT },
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
                                    viewModel.updateLine(index, newText)
                                    screen = SCREEN_LINES
                                },
                                onCancel = { cancelLineEdit(index) },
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

        AppDialog.MoreOptions -> OptionsDialog(
            title = stringResource(R.string.mas_opciones),
            options = buildList {
                val body = viewModel.fullText
                val tooBig = body.length > Limits.SHARE
                if (body.isNotBlank()) {
                    add(
                        DialogOption(stringResource(R.string.copiar_todo)) {
                            if (tooBig) {
                                dialog = AppDialog.Message(
                                    tooLargeTitle,
                                    context.getString(R.string.demasiado_mensaje, body.length),
                                )
                            } else {
                                clipboard.write(body)
                                dialog = AppDialog.Message(
                                    copiedTitle,
                                    context.getString(R.string.texto_copiado_mensaje, body.length),
                                )
                            }
                        },
                    )
                    add(
                        DialogOption(stringResource(R.string.compartir)) {
                            if (tooBig) {
                                dialog = AppDialog.Message(
                                    tooLargeTitle,
                                    context.getString(R.string.demasiado_mensaje, body.length),
                                )
                            } else {
                                dialog = null
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, body)
                                }
                                context.startActivity(
                                    Intent.createChooser(
                                        intent,
                                        context.getString(R.string.compartir),
                                    ),
                                )
                            }
                        },
                    )
                    add(
                        DialogOption(stringResource(R.string.guardar_como)) {
                            dialog = AppDialog.SaveFormat
                        },
                    )
                }
                add(
                    DialogOption(stringResource(R.string.abrir_archivo)) {
                        dialog = null
                        openLauncher.launch(arrayOf("text/plain", DOCX_MIME, DOC_MIME))
                    },
                )
                if (viewModel.overflow != null) {
                    add(
                        DialogOption(startOverLabel, destructive = true) {
                            dialog = AppDialog.DeleteAll
                        },
                    )
                }
                add(
                    DialogOption(stringResource(R.string.probar_vibracion)) {
                        dialog = null
                        screen = SCREEN_VIBRATION
                    },
                )
                add(DialogOption(cancelLabel) { dialog = null })
            },
            onDismiss = { dialog = null },
        )

        AppDialog.SaveFormat -> OptionsDialog(
            title = stringResource(R.string.guardar_como),
            options = listOf(
                DialogOption(stringResource(R.string.formato_txt)) {
                    dialog = null
                    saveTxtLauncher.launch("texto.txt")
                },
                DialogOption(stringResource(R.string.formato_docx)) {
                    dialog = null
                    saveDocxLauncher.launch("texto.docx")
                },
                DialogOption(stringResource(R.string.formato_pdf)) {
                    dialog = null
                    savePdfLauncher.launch("texto.pdf")
                },
                DialogOption(cancelLabel) { dialog = null },
            ),
            onDismiss = { dialog = null },
        )

        AppDialog.DiscardLines -> OptionsDialog(
            title = stringResource(R.string.descartar_titulo),
            message = stringResource(R.string.descartar_mensaje),
            options = listOf(
                DialogOption(stringResource(R.string.seguir_editando)) { dialog = null },
                DialogOption(stringResource(R.string.descartar), destructive = true) {
                    dialog = null
                    viewModel.discardChanges()
                    screen = SCREEN_TEXT
                },
            ),
            onDismiss = { dialog = null },
        )

        AppDialog.DeleteAll -> OptionsDialog(
            title = deleteAllTitle,
            message = deleteAllMessage,
            options = listOf(
                DialogOption(cancelLabel) { dialog = null },
                DialogOption(stringResource(R.string.eliminar), destructive = true) {
                    viewModel.clearAll()
                    dialog = null
                    screen = SCREEN_TEXT
                },
            ),
            onDismiss = { dialog = null },
        )

        is AppDialog.LineOptions -> OptionsDialog(
            title = stringResource(R.string.opciones_titulo, current.index + 1),
            options = listOf(
                DialogOption(stringResource(R.string.seleccionar)) {
                    dialog = null
                    viewModel.startSelection(current.index)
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

private fun readBytes(context: Context, uri: Uri): ByteArray? = runCatching {
    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
}.getOrNull()

private fun writeBytes(context: Context, uri: Uri, bytes: ByteArray): Boolean = runCatching {
    context.contentResolver.openOutputStream(uri)?.use { stream ->
        stream.write(bytes)
        stream.flush()
    } != null
}.getOrDefault(false)
