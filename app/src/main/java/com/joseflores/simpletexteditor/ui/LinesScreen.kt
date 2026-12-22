package com.joseflores.simpletexteditor.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.joseflores.simpletexteditor.R

/** The divided text: one swipe per line, in pages, with a mode to mark lines. */
@Composable
fun LinesScreen(
    lines: List<String>,
    pageStart: Int,
    pageLines: List<String>,
    page: Int,
    pageCount: Int,
    selection: Set<Int>?,
    canUndo: Boolean,
    onLineClick: (Int) -> Unit,
    onLineLongClick: (Int) -> Unit,
    onToggleLine: (Int) -> Unit,
    onAddLine: () -> Unit,
    onUndo: () -> Unit,
    onPreviousPage: () -> Unit,
    onNextPage: () -> Unit,
    onCopySelected: () -> Unit,
    onEndSelection: () -> Unit,
    onAccept: () -> Unit,
    onCancel: () -> Unit,
) {
    val selecting = selection != null
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = if (selecting) {
                stringResource(R.string.marcadas_de, selection?.size ?: 0, lines.size)
            } else if (lines.size == 1) {
                stringResource(R.string.una_linea)
            } else {
                stringResource(R.string.lineas_cantidad, lines.size)
            },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(
                if (selecting) R.string.seleccion_pista else R.string.lista_pista,
            ),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        if (pageCount > 1) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = onPreviousPage,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.anterior))
                }
                Text(
                    text = stringResource(R.string.pagina_de, page + 1, pageCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onNextPage,
                    modifier = Modifier.heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.siguiente))
                }
            }
            Spacer(Modifier.height(8.dp))
        }
        if (!selecting) {
            Button(
                onClick = onAddLine,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
            ) {
                Text(stringResource(R.string.agregar_linea))
            }
            if (canUndo) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onUndo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Text(stringResource(R.string.deshacer))
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(pageLines) { offset, line ->
                val index = pageStart + offset
                LineRow(
                    index = index,
                    text = line,
                    selected = selection?.contains(index),
                    onOpen = { onLineClick(index) },
                    onOptions = { onLineLongClick(index) },
                    onToggle = { onToggleLine(index) },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        if (selecting) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if ((selection?.size ?: 0) > 0) {
                    Button(
                        onClick = onCopySelected,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 56.dp),
                    ) {
                        Text(stringResource(R.string.copiar))
                    }
                }
                Button(
                    onClick = onEndSelection,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp),
                ) {
                    Text(stringResource(R.string.terminar_seleccion))
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = onAccept,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp),
                ) {
                    Text(stringResource(R.string.aceptar))
                }
                Button(
                    onClick = onCancel,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp),
                ) {
                    Text(stringResource(R.string.cancelar))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LineRow(
    index: Int,
    text: String,
    selected: Boolean?,
    onOpen: () -> Unit,
    onOptions: () -> Unit,
    onToggle: () -> Unit,
) {
    val emptyLabel = stringResource(R.string.linea_vacia_anuncio)
    val spokenText = if (text.isBlank()) emptyLabel else text
    val label = stringResource(R.string.linea_n, index + 1) + ": " + spokenText
    val selectedLabel = stringResource(R.string.seleccionada)
    val notSelectedLabel = stringResource(R.string.no_seleccionada)
    val marking = selected != null
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .then(
                if (marking) {
                    Modifier.clickable(onClick = onToggle)
                } else {
                    Modifier.combinedClickable(onClick = onOpen, onLongClick = onOptions)
                },
            )
            .clearAndSetSemantics {
                contentDescription = label
                if (marking) {
                    role = Role.Checkbox
                    toggleableState = if (selected == true) {
                        ToggleableState.On
                    } else {
                        ToggleableState.Off
                    }
                    stateDescription = if (selected == true) selectedLabel else notSelectedLabel
                    onClick {
                        onToggle()
                        true
                    }
                } else {
                    role = Role.Button
                    onClick {
                        onOpen()
                        true
                    }
                }
            },
        shape = MaterialTheme.shapes.medium,
        color = if (selected == true) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (marking) {
                Checkbox(checked = selected == true, onCheckedChange = null)
                Spacer(Modifier.width(8.dp))
            }
            Text(
                text = if (text.isBlank()) stringResource(R.string.linea_vacia) else text,
                style = MaterialTheme.typography.bodyLarge,
                color = if (selected == true) {
                    MaterialTheme.colorScheme.onSecondaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}
