package com.joseflores.simpletexteditor.ui

import android.os.Build
import android.os.VibrationEffect
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.accessibility.AccessibilityManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/**
 * La vibración de la app: un toque distinto en cada caso, para saber dónde está
 * uno sin depender del oído.
 *
 * Va por View.performHapticFeedback, el camino del sistema, y no por
 * Vibrator.vibrate. La razón está en el código de Android: por este camino el
 * sistema reproduce el efecto ya afinado del teléfono para esa constante
 * (HapticFeedbackVibrationProvider), y además es el único camino que atraviesa
 * cuando un lector de pantalla está vibrando, porque su vibración es de
 * importancia mayor y el sistema descarta la de la app (VibratorManagerService).
 * El camino de Vibrator.vibrate es el que nunca se sintió en su teléfono.
 */
interface Haptics {
    /**
     * Al abrirse una ventana o un menú. Es el único momento en que la app
     * vibra: así el aviso llega cuando ya se está en la ventana nueva y no
     * compite con el toque del lector en el mismo instante.
     */
    fun open()

    /** Reproduce una vibración de la pantalla de prueba. */
    fun play(test: VibrationTest)
}

/** Una vibración de prueba, de la pantalla de calibración. */
sealed interface VibrationTest {
    /** Una constante del sistema, como LONG_PRESS o CONFIRM. */
    data class Constant(val id: Int) : VibrationTest

    /** El camino viejo: Vibrator.vibrate a secas, para comparar. */
    data object Direct : VibrationTest
}

/**
 * Qué constante del sistema usa cada momento, en un solo lugar.
 *
 * Es también el lugar donde se cambia si algún día la vibración deja de darse
 * al pulsar el botón y se da al abrirse la ventana o el menú: el efecto que se
 * siente es este, y solo cambia dónde se llama.
 */
object HapticMoments {
    /**
     * LONG_PRESS es el efecto que ya está confirmado en el teléfono de José:
     * es el que se siente al mantener presionada una línea. Si la pantalla de
     * prueba deja elegir otro, se cambia solo esta línea.
     */
    const val OPEN = HapticFeedbackConstants.LONG_PRESS
}

/** Para cuando no hay vibración disponible. */
object SilentHaptics : Haptics {
    override fun open() = Unit
    override fun play(test: VibrationTest) = Unit
}

/** La vibración del sistema, pedida desde la vista de la pantalla. */
class ViewHaptics(private val view: View) : Haptics {

    /**
     * Las banderas: siempre se ignora el ajuste de la vista. La de ignorar el
     * ajuste global del teléfono solo se manda en Android 12 y abajo, porque
     * desde Android 13 el sistema la ignora para las apps normales.
     */
    private fun flags(): Int =
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING or
                HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
        } else {
            HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
        }

    private fun perform(constant: Int) {
        runCatching { view.performHapticFeedback(constant, flags()) }
    }

    override fun open() = perform(HapticMoments.OPEN)

    override fun play(test: VibrationTest) {
        when (test) {
            is VibrationTest.Constant -> perform(test.id)
            VibrationTest.Direct -> directVibrate()
        }
    }

    /** El camino viejo, solo para la pantalla de prueba. */
    private fun directVibrate() {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val manager = view.context.getSystemService(
                    android.content.Context.VIBRATOR_MANAGER_SERVICE,
                ) as? android.os.VibratorManager
                manager?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                view.context.getSystemService(android.content.Context.VIBRATOR_SERVICE)
                    as? android.os.Vibrator
            }
            if (vibrator == null || !vibrator.hasVibrator()) return
            vibrator.vibrate(VibrationEffect.createOneShot(150, 255))
        }
    }

}

/** La vibración del teléfono, atada a la vista de la pantalla. */
@Composable
fun rememberAndroidHaptics(): Haptics {
    val view = LocalView.current
    return remember(view) { ViewHaptics(view) }
}

/** Si un lector de pantalla tiene la exploración táctil encendida. Solo para mostrar. */
fun touchExplorationEnabled(view: View): Boolean = runCatching {
    val manager = view.context.getSystemService(
        android.content.Context.ACCESSIBILITY_SERVICE,
    ) as? AccessibilityManager
    manager?.isTouchExplorationEnabled == true
}.getOrDefault(false)
