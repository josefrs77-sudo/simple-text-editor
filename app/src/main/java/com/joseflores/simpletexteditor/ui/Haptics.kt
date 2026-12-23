package com.joseflores.simpletexteditor.ui

import android.content.Context
import android.media.AudioAttributes
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import android.view.accessibility.AccessibilityManager
import androidx.annotation.RequiresApi
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalView

/**
 * La vibración de la app: un solo golpe corto al abrirse una ventana o un menú.
 *
 * Va por Vibrator.vibrate con VibrationEffect, que es el camino que sí funciona
 * en el teléfono de José sin lector, y pide la vibración con la categoría de
 * ALARMA. La razón está en el código de Android (VibratorManagerService): el
 * sistema descarta una vibración nueva si hay otra en curso de mayor
 * importancia, y la tabla es timbre 5, alarma 4, notificación 3, accesibilidad
 * 2, hardware 1, tacto 0. El lector de pantalla vibra con accesibilidad (2), así
 * que una alarma (4) no la pueden comer.
 */
interface Haptics {
    /**
     * Al abrirse una ventana o un menú. Es el único momento en que la app
     * vibra: el aviso llega cuando ya se está en la ventana nueva.
     */
    fun open()

    /** Reproduce una vibración de la pantalla de prueba. */
    fun play(test: VibrationTest)
}

/** Con qué categoría se pide una vibración. */
enum class HapticUsage {
    /** Categoría de alarma: la más importante que puede pedir una app normal. */
    ALARM,

    /** Categoría de notificación. */
    NOTIFICATION,

    /** Sin categoría, como lo hacía la app antes. */
    NONE,
}

/** Una vibración de prueba, de la pantalla de calibración. */
sealed interface VibrationTest {
    /** Una constante del sistema, como LONG_PRESS o CONFIRM. */
    data class Constant(val id: Int) : VibrationTest

    /** Un golpe de 150 ms con la categoría indicada, con retraso opcional. */
    data class Vibrate(val usage: HapticUsage, val delayMillis: Long = 0L) : VibrationTest
}

/** Lo que usa la app al abrir una ventana. En un solo lugar, para poder cambiarlo. */
object HapticMoments {
    const val OPEN_MILLIS = 150L

    /**
     * La vibración llega un cuarto de segundo después de abrirse la ventana, a
     * propósito: así la del lector de pantalla ya terminó y no compiten. Si se
     * sube mucho más, se siente desconectada del toque.
     */
    const val OPEN_DELAY_MILLIS = 250L

    val OPEN_USAGE = HapticUsage.ALARM
}

/** Para cuando no hay vibración disponible. */
object SilentHaptics : Haptics {
    override fun open() = Unit
    override fun play(test: VibrationTest) = Unit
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

    override fun open() = vibrate(HapticMoments.OPEN_MILLIS, HapticMoments.OPEN_USAGE)

    override fun play(test: VibrationTest) {
        when (test) {
            is VibrationTest.Constant -> perform(test.id)
            is VibrationTest.Vibrate -> {
                if (test.delayMillis > 0L) {
                    runCatching {
                        view.postDelayed({ vibrate(150L, test.usage) }, test.delayMillis)
                    }
                } else {
                    vibrate(150L, test.usage)
                }
            }
        }
    }

    /** Un golpe con la categoría pedida. */
    private fun vibrate(millis: Long, usage: HapticUsage) {
        val device = vibrator ?: return
        runCatching {
            if (!device.hasVibrator()) return
            val effect = VibrationEffect.createOneShot(millis, 255)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                device.vibrate(effect, vibrationAttributes(usage))
            } else {
                @Suppress("DEPRECATION")
                device.vibrate(effect, audioAttributes(usage))
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    private fun vibrationAttributes(usage: HapticUsage): VibrationAttributes =
        VibrationAttributes.createForUsage(
            when (usage) {
                HapticUsage.ALARM -> VibrationAttributes.USAGE_ALARM
                HapticUsage.NOTIFICATION -> VibrationAttributes.USAGE_NOTIFICATION
                HapticUsage.NONE -> VibrationAttributes.USAGE_UNKNOWN
            },
        )

    /** En Android 12 y abajo la categoría se pide con AudioAttributes. */
    private fun audioAttributes(usage: HapticUsage): AudioAttributes =
        AudioAttributes.Builder()
            .setUsage(
                when (usage) {
                    HapticUsage.ALARM -> AudioAttributes.USAGE_ALARM
                    HapticUsage.NOTIFICATION -> AudioAttributes.USAGE_NOTIFICATION
                    HapticUsage.NONE -> AudioAttributes.USAGE_UNKNOWN
                },
            )
            .build()

    /** El camino del sistema, solo para la pantalla de prueba. */
    private fun perform(constant: Int) {
        runCatching {
            val flags = if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING or
                    HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING
            } else {
                HapticFeedbackConstants.FLAG_IGNORE_VIEW_SETTING
            }
            view.performHapticFeedback(constant, flags)
        }
    }
}

/** La vibración del teléfono, atada a la vista de la pantalla. */
@Composable
fun rememberAndroidHaptics(): Haptics {
    val view = LocalView.current
    return remember(view) { AndroidHaptics(view) }
}

/** Si un lector de pantalla tiene la exploración táctil encendida. Solo para mostrar. */
fun touchExplorationEnabled(view: View): Boolean = runCatching {
    val manager = view.context.getSystemService(Context.ACCESSIBILITY_SERVICE) as? AccessibilityManager
    manager?.isTouchExplorationEnabled == true
}.getOrDefault(false)
