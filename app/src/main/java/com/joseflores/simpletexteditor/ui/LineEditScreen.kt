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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.joseflores.simpletexteditor.R

/**
 * One line on its own. The keyboard does not open by itself: it opens when the
 * text field is touched.
 */
@Composable
fun LineEditScreen(
    lineNumber: Int,
    initialText: String,
    onAccept: (String) -> Unit,
    onCancel: () -> Unit,
) {
    var value by remember { mutableStateOf(initialText) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Text(
            text = stringResource(R.string.editar_linea_titulo, lineNumber),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = value,
            onValueChange = { value = it },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            label = { Text(stringResource(R.string.linea_label)) },
            textStyle = MaterialTheme.typography.bodyLarge,
            // Varios renglones: Enter agrega un salto de linea y no cierra nada.
            singleLine = false,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                onClick = { onAccept(value) },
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
