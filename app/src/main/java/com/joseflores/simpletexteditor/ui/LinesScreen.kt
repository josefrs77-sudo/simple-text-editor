package com.joseflores.simpletexteditor.ui

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.unit.dp
import com.joseflores.simpletexteditor.R

/** The divided text: one swipe per line. */
@Composable
fun LinesScreen(
    lines: List<String>,
    onLineClick: (Int) -> Unit,
    onLineLongClick: (Int) -> Unit,
    onAddLine: () -> Unit,
    onBackToText: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Text(
            text = if (lines.size == 1) {
                stringResource(R.string.una_linea)
            } else {
                stringResource(R.string.lineas_cantidad, lines.size)
            },
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = stringResource(R.string.lista_pista),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onAddLine,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.agregar_linea))
        }
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(lines) { index, line ->
                LineRow(
                    index = index,
                    text = line,
                    onOpen = { onLineClick(index) },
                    onOptions = { onLineLongClick(index) },
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Button(
            onClick = onBackToText,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
        ) {
            Text(stringResource(R.string.volver_al_texto))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LineRow(
    index: Int,
    text: String,
    onOpen: () -> Unit,
    onOptions: () -> Unit,
) {
    val emptyLabel = stringResource(R.string.linea_vacia_anuncio)
    val spokenText = if (text.isBlank()) emptyLabel else text
    val label = stringResource(R.string.linea_n, index + 1) + ": " + spokenText
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .combinedClickable(onClick = onOpen, onLongClick = onOptions)
            .clearAndSetSemantics {
                contentDescription = label
                role = Role.Button
                onClick {
                    onOpen()
                    true
                }
            },
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
    ) {
        Text(
            text = if (text.isBlank()) stringResource(R.string.linea_vacia) else text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(12.dp),
        )
    }
}
