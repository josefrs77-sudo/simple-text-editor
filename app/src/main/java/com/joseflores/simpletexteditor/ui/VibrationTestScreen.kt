package com.joseflores.simpletexteditor.ui

import android.os.Build
import android.view.HapticFeedbackConstants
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
import androidx.compose.ui.platform.LocalView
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
 * que José diga cuál se siente. Todas van por el camino del sistema
 * (performHapticFeedback), y la última es la del camino viejo, para comparar.
 *
 * Las constantes que no existen en la versión de Android del teléfono no
 * aparecen, así que la lista cambia de largo según el teléfono.
 */
@Composable
fun VibrationTestScreen(
    onPlay: (VibrationTest) -> Unit,
    onBack: () -> Unit,
) {
    val opciones = buildList {
        add(
            Opcion(
                stringResource(R.string.vibracion_long_press),
                VibrationTest.Constant(HapticFeedbackConstants.LONG_PRESS),
            ),
        )
        add(
            Opcion(
                stringResource(R.string.vibracion_virtual_key),
                VibrationTest.Constant(HapticFeedbackConstants.VIRTUAL_KEY),
            ),
        )
        add(
            Opcion(
                stringResource(R.string.vibracion_context_click),
                VibrationTest.Constant(HapticFeedbackConstants.CONTEXT_CLICK),
            ),
        )
        add(
            Opcion(
                stringResource(R.string.vibracion_clock_tick),
                VibrationTest.Constant(HapticFeedbackConstants.CLOCK_TICK),
            ),
        )
        add(
            Opcion(
                stringResource(R.string.vibracion_keyboard_tap),
                VibrationTest.Constant(HapticFeedbackConstants.KEYBOARD_TAP),
            ),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            add(
                Opcion(
                    stringResource(R.string.vibracion_confirm),
                    VibrationTest.Constant(HapticFeedbackConstants.CONFIRM),
                ),
            )
            add(
                Opcion(
                    stringResource(R.string.vibracion_gesture_end),
                    VibrationTest.Constant(HapticFeedbackConstants.GESTURE_END),
                ),
            )
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            add(
                Opcion(
                    stringResource(R.string.vibracion_toggle_on),
                    VibrationTest.Constant(HapticFeedbackConstants.TOGGLE_ON),
                ),
            )
        }
        add(
            Opcion(
                stringResource(R.string.vibracion_directo),
                VibrationTest.Vibrate(HapticUsage.NONE),
            ),
        )
        add(
            Opcion(
                stringResource(R.string.vibracion_alarma),
                VibrationTest.Vibrate(HapticUsage.ALARM),
            ),
        )
        add(
            Opcion(
                stringResource(R.string.vibracion_notificacion),
                VibrationTest.Vibrate(HapticUsage.NOTIFICATION),
            ),
        )
        add(
            Opcion(
                stringResource(R.string.vibracion_alarma_retraso),
                VibrationTest.Vibrate(
                    HapticUsage.ALARM,
                    HapticMoments.OPEN_DELAY_MILLIS,
                ),
            ),
        )
    }

    val view = LocalView.current
    val exploracion = if (touchExplorationEnabled(view)) {
        stringResource(R.string.exploracion_activada)
    } else {
        stringResource(R.string.exploracion_desactivada)
    }
    val diagnostico = stringResource(
        R.string.exploracion_tactil,
        exploracion,
        Build.VERSION.RELEASE,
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
        Text(
            text = diagnostico,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
        opciones.forEachIndexed { index, opcion ->
            val numero = index + 1
            val anuncio = stringResource(R.string.vibracion_opcion, numero, opcion.descripcion)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clickable { onPlay(opcion.prueba) }
                    .clearAndSetSemantics {
                        contentDescription = anuncio
                        role = Role.Button
                        onClick {
                            onPlay(opcion.prueba)
                            true
                        }
                    },
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "$numero. ${opcion.descripcion}",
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

private data class Opcion(val descripcion: String, val prueba: VibrationTest)
