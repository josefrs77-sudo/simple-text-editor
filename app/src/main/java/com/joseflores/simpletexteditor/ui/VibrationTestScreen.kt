package com.joseflores.simpletexteditor.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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

/**
 * Pantalla para calibrar la vibración: cada opción se toca y se reproduce, para
 * que José diga cuál se siente. Cubre las dos rutas de Android (la simple y la
 * de amplitud) y la de tres pulsos que ya se siente, como referencia.
 */
@Composable
fun VibrationTestScreen(
    onPlay: (VibrationTest) -> Unit,
    onBack: () -> Unit,
) {
    val opciones = listOf(
        stringResource(R.string.vibracion_1),
        stringResource(R.string.vibracion_2),
        stringResource(R.string.vibracion_3),
        stringResource(R.string.vibracion_4),
        stringResource(R.string.vibracion_5),
        stringResource(R.string.vibracion_6),
        stringResource(R.string.vibracion_7),
    )
    val pruebas = listOf(
        VibrationTest.Simple(100),
        VibrationTest.Simple(200),
        VibrationTest.Simple(300),
        VibrationTest.Simple(500),
        VibrationTest.Amplitude(150),
        VibrationTest.Amplitude(300),
        VibrationTest.ThreePulses,
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.probar_vibracion),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = stringResource(R.string.probar_vibracion_pista),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        opciones.forEachIndexed { index, descripcion ->
            val numero = index + 1
            val anuncio = stringResource(R.string.vibracion_opcion, numero, descripcion)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable { onPlay(pruebas[index]) }
                    .clearAndSetSemantics {
                        contentDescription = anuncio
                        role = Role.Button
                        onClick {
                            onPlay(pruebas[index])
                            true
                        }
                    },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "$numero. $descripcion",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        Button(
            onClick = onBack,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp),
        ) {
            Text(stringResource(R.string.volver))
        }
    }
}
