package com.joseflores.simpletexteditor.ui

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

/**
 * La vibración de la app: un toque corto distinto en cada caso, para saber
 * dónde está uno sin depender del oído.
 *
 * Si el teléfono no tiene vibrador, no pasa nada: cada llamada se ignora.
 */
interface Haptics {
    /** Al pulsar Dividir: un toque corto. */
    fun divide()

    /** Al abrir una línea para editarla: un toque corto, un poco más largo. */
    fun openLine()

    /** Cuando sale el menú de la pulsación prolongada: dos toques seguidos. */
    fun menu()

    /** Cuando algo falla: tres toques largos, imposibles de confundir. */
    fun failure()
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

    private fun play(pattern: LongArray) {
        val device = vibrator ?: return
        runCatching {
            if (!device.hasVibrator()) return
            device.vibrate(VibrationEffect.createWaveform(pattern, -1))
        }
    }

    override fun divide() = play(longArrayOf(0, 12))

    override fun openLine() = play(longArrayOf(0, 30))

    override fun menu() = play(longArrayOf(0, 15, 70, 15))

    override fun failure() = play(longArrayOf(0, 90, 70, 90, 70, 90))
}

/** La vibración del teléfono, recordada entre recomposiciones. */
@androidx.compose.runtime.Composable
fun rememberAndroidHaptics(): Haptics {
    val context = androidx.compose.ui.platform.LocalContext.current
    return androidx.compose.runtime.remember(context) { AndroidHaptics(context) }
}
