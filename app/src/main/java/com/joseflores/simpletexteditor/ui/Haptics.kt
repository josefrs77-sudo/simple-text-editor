package com.joseflores.simpletexteditor.ui

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.View
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/**
 * La vibración de la app: un solo golpe corto al abrirse una ventana o un menú.
 *
 * Va por Vibrator.vibrate con VibrationEffect y pide la vibración con la
 * categoría de ALARMA. Esto no es un capricho: en el código de Android
 * (VibratorManagerService) el sistema descarta una vibración nueva si hay otra
 * en curso de mayor importancia, y la tabla es timbre 5, alarma 4, notificación
 * 3, accesibilidad 2, hardware 1, tacto 0. El lector de pantalla vibra con
 * accesibilidad (2), así que una alarma (4) no la puede comer. Es lo único que
 * atravesó a Jieshuo en el teléfono de José; con tacto y con el camino del
 * sistema no se sentía nada.
 */
interface Haptics {
    /**
     * Al abrirse una ventana o un menú. Es el único momento en que la app
     * vibra: el aviso llega cuando ya se está en la ventana nueva.
     */
    fun open()
}

/**
 * Lo que usa la app. Aquí se cambia la duración, la fuerza y la categoría.
 *
 * La categoría se pide en dos funciones de AndroidHaptics (una para Android 13
 * o más y otra para Android 12 o menos, que es como lo pide cada versión); si
 * se cambia, se cambian las dos.
 */
object HapticMoments {
    /** Cuánto dura el golpe, en milisegundos. */
    const val OPEN_MILLIS = 100L

    /** Fuerza del golpe, de 0 a 255. */
    const val OPEN_AMPLITUDE = 255
}

/** Para cuando no hay vibración disponible. */
object SilentHaptics : Haptics {
    override fun open() = Unit
}

/** La vibración del teléfono. */
class AndroidHaptics(private val view: View) : Haptics {

    private val vibrator: Vibrator? = runCatching {
        val context: Context = view.context
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE)
            (manager as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    override fun open() {
        val device = vibrator ?: return
        runCatching {
            if (!device.hasVibrator()) return
            val effect = VibrationEffect.createOneShot(
                HapticMoments.OPEN_MILLIS,
                HapticMoments.OPEN_AMPLITUDE,
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                device.vibrate(effect, alarmAttributes())
            } else {
                @Suppress("DEPRECATION")
                device.vibrate(effect, alarmAudioAttributes())
            }
        }
    }

    /** La categoría de alarma, en Android 13 o más. */
    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun alarmAttributes(): VibrationAttributes =
        VibrationAttributes.createForUsage(VibrationAttributes.USAGE_ALARM)

    /** La categoría de alarma, en Android 12 o menos. */
    private fun alarmAudioAttributes(): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .build()
}

/** La vibración del teléfono, atada a la vista de la pantalla. */
@Composable
fun rememberAndroidHaptics(): Haptics {
    val view = LocalView.current
    return remember(view) { AndroidHaptics(view) }
}
