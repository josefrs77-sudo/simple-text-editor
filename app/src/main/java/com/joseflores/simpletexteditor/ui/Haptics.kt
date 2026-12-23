package com.joseflores.simpletexteditor.ui

import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.Settings

/**
 * La vibración de la app: un patrón distinto en cada caso, para saber dónde
 * está uno sin depender del oído.
 *
 * Los patrones van con amplitud alta (255) y duran lo suficiente para
 * sentirse: un pulso corto no se percibe en la mayoría de los teléfonos.
 * Si el teléfono no controla la amplitud, se usa solo la duración. Si no hay
 * vibrador, o la vibración está apagada en los ajustes del teléfono, no pasa
 * nada: cada llamada se ignora.
 */
interface Haptics {
    /** Al pulsar Dividir: un pulso corto. */
    fun divide()

    /** Al abrir una línea para editarla: dos pulsos seguidos. */
    fun openLine()

    /** Cuando sale el menú de la pulsación prolongada: tres pulsos. */
    fun menu()

    /** Cuando algo falla: un pulso largo, imposible de confundir. */
    fun failure()
}

/** Los patrones, en un solo lugar y sin Android de por medio, para poder revisarlos. */
object HapticPatterns {

    /** Duración en milisegundos y amplitud (0 a 255) de cada tramo. */
    data class Pattern(val durations: LongArray, val amplitudes: IntArray) {
        val totalMillis: Long get() = durations.sum()
    }

    /** Dividir: un pulso de 60 ms. */
    val divide = Pattern(
        durations = longArrayOf(0, 60),
        amplitudes = intArrayOf(0, 255),
    )

    /** Abrir una línea: dos pulsos de 60 ms, con 80 ms de silencio en medio. */
    val openLine = Pattern(
        durations = longArrayOf(0, 60, 80, 60),
        amplitudes = intArrayOf(0, 255, 0, 255),
    )

    /** El menú de la pulsación prolongada: tres pulsos de 70 ms. */
    val menu = Pattern(
        durations = longArrayOf(0, 70, 70, 70, 70, 70),
        amplitudes = intArrayOf(0, 255, 0, 255, 0, 255),
    )

    /** Una falla: un pulso largo de 400 ms. */
    val failure = Pattern(
        durations = longArrayOf(0, 400),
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
class AndroidHaptics(private val context: Context) : Haptics {

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE)
            (manager as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    /**
     * La vibración al tocar se puede apagar en los ajustes del teléfono. Si
     * está apagada, la app no insiste.
     */
    private fun touchFeedbackEnabled(): Boolean = runCatching {
        Settings.System.getInt(
            context.contentResolver,
            Settings.System.HAPTIC_FEEDBACK_ENABLED,
            1,
        ) != 0
    }.getOrDefault(true)

    private fun play(pattern: HapticPatterns.Pattern) {
        val device = vibrator ?: return
        runCatching {
            if (!device.hasVibrator()) return
            if (!touchFeedbackEnabled()) return
            val effect = if (device.hasAmplitudeControl()) {
                VibrationEffect.createWaveform(pattern.durations, pattern.amplitudes, -1)
            } else {
                VibrationEffect.createWaveform(pattern.durations, -1)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val attributes = VibrationAttributes.Builder()
                    .setUsage(VibrationAttributes.USAGE_TOUCH)
                    .build()
                device.vibrate(effect, attributes)
            } else {
                device.vibrate(effect)
            }
        }
    }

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
