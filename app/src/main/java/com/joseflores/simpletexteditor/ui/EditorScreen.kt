package com.joseflores.simpletexteditor.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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

/** The whole text, with the counters and the actions that work on all of it. */
@Composable
fun EditorScreen(
    text: String,
    onTextChange: (String) -> Unit,
    stats: TextStats,
    canUndo: Boolean,
    onDivide: () -> Unit,
    onCopyAll: () -> Unit,
    onShare: () -> Unit,
    onSaveAs: () -> Unit,
    onOpenFile: () -> Unit,
    onUndo: () -> Unit,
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
            label = { Text(stringResource(R.string.texto_label)) },
            placeholder = { Text(stringResource(R.string.texto_placeholder)) },
            textStyle = MaterialTheme.typography.bodyLarge,
        )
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
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (hasText) {
                Button(
                    onClick = onDivide,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                ) {
                    Text(stringResource(R.string.dividir))
                }
                Button(
                    onClick = onCopyAll,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                ) {
                    Text(stringResource(R.string.copiar_todo))
                }
                Button(
                    onClick = onShare,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                ) {
                    Text(stringResource(R.string.compartir))
                }
                Button(
                    onClick = onSaveAs,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                ) {
                    Text(stringResource(R.string.guardar_como))
                }
            }
            Button(
                onClick = onOpenFile,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp),
            ) {
                Text(stringResource(R.string.abrir_archivo))
            }
            if (canUndo) {
                Button(
                    onClick = onUndo,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp),
                ) {
                    Text(stringResource(R.string.deshacer))
                }
            }
        }
    }
}
