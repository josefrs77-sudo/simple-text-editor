package com.joseflores.simpletexteditor.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.joseflores.simpletexteditor.R
import com.joseflores.simpletexteditor.model.TextStats

/**
 * The whole text, with the counters and the actions that work on all of it.
 *
 * The text field keeps almost the whole screen. Below it go only the two
 * actions used all the time; the rest live behind "Más opciones".
 *
 * When the text is too big for the field, the field only shows the beginning
 * and cannot be edited: the real text is in the list of lines.
 */
@Composable
fun EditorScreen(
    text: String,
    onTextChange: (String) -> Unit,
    stats: TextStats,
    canUndo: Boolean,
    overflow: EditorViewModel.Overflow?,
    onDivide: () -> Unit,
    onShowLines: () -> Unit,
    onUndo: () -> Unit,
    onMoreOptions: () -> Unit,
) {
    val hasText = text.isNotBlank()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        OutlinedTextField(
            value = text,
            onValueChange = onTextChange,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            readOnly = overflow != null,
            label = {
                Text(
                    stringResource(
                        if (overflow == null) R.string.texto_label else R.string.muestra_label,
                    ),
                )
            },
            placeholder = { Text(stringResource(R.string.texto_placeholder)) },
            textStyle = MaterialTheme.typography.bodyLarge,
        )
        if (overflow != null) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(
                    R.string.aviso_largo,
                    overflow.characters,
                    overflow.lines,
                    overflow.pages,
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = stringResource(
                R.string.contadores,
                stats.words,
                stats.characters,
                stats.lines,
            ),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(Modifier.height(12.dp))
        if (overflow != null) {
            Button(
                onClick = onShowLines,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
            ) {
                Text(stringResource(R.string.ver_lineas))
            }
            Spacer(Modifier.height(8.dp))
        } else if (hasText) {
            Button(
                onClick = onDivide,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
            ) {
                Text(stringResource(R.string.dividir))
            }
            Spacer(Modifier.height(8.dp))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (canUndo) {
                Button(
                    onClick = onUndo,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 56.dp),
                ) {
                    Text(stringResource(R.string.deshacer))
                }
            }
            Button(
                onClick = onMoreOptions,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 56.dp),
            ) {
                Text(stringResource(R.string.mas_opciones))
            }
        }
    }
}
