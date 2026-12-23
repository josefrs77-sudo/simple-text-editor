package com.joseflores.simpletexteditor.ui

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * La vibración de la app: un patrón distinto en cada caso, para saber dónde
 * está uno sin depender del oído.
 *
 * Los patrones van con amplitud alta (255) y pulsos largos, porque un pulso de
 * 60 ms no se alcanza a sentir en la mayoría de los teléfonos. Si el teléfono
 * no controla la amplitud, se usa solo la duración. Si no hay vibrador, no
 * pasa nada: cada llamada se ignora.
 */
interface Haptics {
    /** Al pulsar Dividir: un pulso. */
    fun divide()

    /** Al abrir una línea para editarla: dos pulsos seguidos. */
    fun openLine()

    /** Cuando sale el menú de la pulsación prolongada: tres pulsos. */
    fun menu()

    /** Cuando algo falla: un pulso largo, imposible de confundir. */
    fun failure()
}

/** Los patrones, sin Android de por medio, para poder revisarlos con pruebas. */
object HapticPatterns {

    /** Duración en milisegundos y amplitud (0 a 255) de cada tramo. */
    data class Pattern(val durations: LongArray, val amplitudes: IntArray) {
        val totalMillis: Long get() = durations.sum()
    }

    /** Dividir: un pulso de 150 ms. */
    val divide = Pattern(
        durations = longArrayOf(0, 150),
        amplitudes = intArrayOf(0, 255),
    )

    /** Abrir una línea: dos pulsos de 150 ms, con 100 ms de silencio en medio. */
    val openLine = Pattern(
        durations = longArrayOf(0, 150, 100, 150),
        amplitudes = intArrayOf(0, 255, 0, 255),
    )

    /** El menú de la pulsación prolongada: tres pulsos de 150 ms. */
    val menu = Pattern(
        durations = longArrayOf(0, 150, 100, 150, 100, 150),
        amplitudes = intArrayOf(0, 255, 0, 255, 0, 255),
    )

    /** Una falla: un pulso largo de 500 ms. */
    val failure = Pattern(
        durations = longArrayOf(0, 500),
        amplitudes = intArrayOf(0, 255),
    )
}

/** Para cuando no hay vibración disponible. */
object SilentHaptics : Haptics {
    override fun divide() = Unit
    override fun openLine() = Unit
    override fun menu() = Unit
    override fun failure() = Unit
}

/** La vibración real del teléfono. */
class AndroidHaptics(context: Context) : Haptics {

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE)
            (manager as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    private fun play(pattern: HapticPatterns.Pattern) {
        val device = vibrator ?: return
        runCatching {
            if (!device.hasVibrator()) return
            val effect = if (device.hasAmplitudeControl()) {
                VibrationEffect.createWaveform(pattern.durations, pattern.amplitudes, -1)
            } else {
                VibrationEffect.createWaveform(pattern.durations, -1)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                device.vibrate(effect, attributes())
            } else {
                // En Android 12 y anteriores no hay forma de pedir la categoría:
                // la vibración suena con la intensidad de multimedia.
                device.vibrate(effect)
            }
        }
    }

    /**
     * La categoría con la que se pide la vibración. Es el único lugar donde se
     * decide si la app respeta los ajustes del teléfono.
     *
     * USAGE_ACCESSIBILITY es la única categoría que Android no silencia: suena
     * aunque el teléfono esté en modo silencio o con la vibración general
     * apagada. Es a propósito, porque es la señal que le dice a José dónde
     * está. Si algún día debe callarse en modo silencio, aquí se cambia por
     * USAGE_NOTIFICATION_EVENT y nada más.
     */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun attributes(): VibrationAttributes =
        VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ACCESSIBILITY)

    override fun divide() = play(HapticPatterns.divide)

    override fun openLine() = play(HapticPatterns.openLine)

    override fun menu() = play(HapticPatterns.menu)

    override fun failure() = play(HapticPatterns.failure)
}

/** La vibración del teléfono, recordada entre recomposiciones. */
@androidx.compose.runtime.Composable
fun rememberAndroidHaptics(): Haptics {
    val context = androidx.compose.ui.platform.LocalContext.current
    return androidx.compose.runtime.remember(context) { AndroidHaptics(context) }
}
