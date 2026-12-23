package com.joseflores.simpletexteditor.ui

import android.content.Context
import android.os.Build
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
/** Una vibración de prueba, de la pantalla de calibración. */
sealed interface VibrationTest {
    /** La ruta del plugin: Vibrator.vibrate(milisegundos), a secas. */
    data class Simple(val millis: Long) : VibrationTest

    /** La ruta con createWaveform y amplitud 255. */
    data class Amplitude(val millis: Long) : VibrationTest

    /** Tres pulsos de 150 ms con 100 de silencio: el que José ya siente. */
    data object ThreePulses : VibrationTest
}

interface Haptics {
    /** Al pulsar Dividir: un pulso. */
    fun divide()

    /** Al abrir una línea para editarla: dos pulsos seguidos. */
    fun openLine()

    /** Cuando sale el menú de la pulsación prolongada: tres pulsos. */
    fun menu()

    /** Cuando algo falla: un pulso largo, imposible de confundir. */
    fun failure()

    /** Reproduce una vibración de la pantalla de prueba. */
    fun play(test: VibrationTest)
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
    override fun play(test: VibrationTest) = Unit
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
            // Sin categoría, igual que el plugin de Jieshuo que ya funciona en
            // el teléfono de José. Si algún día la app tiene que respetar el
            // modo silencio o la vibración apagada, este es el único lugar
            // donde hay que cambiar: la llamada con VibrationAttributes y la
            // categoría USAGE_ACCESSIBILITY (o USAGE_NOTIFICATION_EVENT, que sí
            // se calla en modo silencio).
            device.vibrate(effect)
        }
    }

    /**
     * La ruta del plugin de Jieshuo: vibrate(milisegundos), sin efecto y sin
     * amplitudes. Es la que ya se probó en el teléfono de José.
     */
    private fun simple(millis: Long) {
        val device = vibrator ?: return
        runCatching {
            if (!device.hasVibrator()) return
            @Suppress("DEPRECATION")
            device.vibrate(millis)
        }
    }

    override fun play(test: VibrationTest) {
        when (test) {
            is VibrationTest.Simple -> simple(test.millis)
            is VibrationTest.Amplitude -> play(
                HapticPatterns.Pattern(
                    durations = longArrayOf(0, test.millis),
                    amplitudes = intArrayOf(0, 255),
                ),
            )

            VibrationTest.ThreePulses -> menu()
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
