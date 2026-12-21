package com.joseflores.simpletexteditor

import com.joseflores.simpletexteditor.ui.theme.Palette
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.pow

/**
 * Checks the contrast of every pair of colors used on screen, as the Android
 * accessibility guidelines require (4.5 to 1 for text, 3 to 1 for lines).
 */
class ContrastTest {

    private fun channel(value: Long): Double {
        val c = value / 255.0
        return if (c <= 0.03928) c / 12.92 else ((c + 0.055) / 1.055).pow(2.4)
    }

    private fun luminance(argb: Long): Double {
        val r = channel((argb shr 16) and 0xFF)
        val g = channel((argb shr 8) and 0xFF)
        val b = channel(argb and 0xFF)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    private fun contrast(front: Long, back: Long): Double {
        val a = luminance(front)
        val b = luminance(back)
        return (maxOf(a, b) + 0.05) / (minOf(a, b) + 0.05)
    }

    private fun check(name: String, front: Long, back: Long, minimum: Double) {
        val value = contrast(front, back)
        assertTrue("$name tiene contraste $value y se pide $minimum", value >= minimum)
    }

    @Test
    fun temaClaro() {
        check("texto sobre fondo", Palette.LIGHT_ON_SURFACE, Palette.LIGHT_BACKGROUND, 4.5)
        check("texto sobre superficie", Palette.LIGHT_ON_SURFACE, Palette.LIGHT_SURFACE, 4.5)
        check(
            "texto sobre linea",
            Palette.LIGHT_ON_SURFACE_VARIANT,
            Palette.LIGHT_SURFACE_VARIANT,
            4.5,
        )
        check("texto del boton", Palette.LIGHT_ON_PRIMARY, Palette.LIGHT_PRIMARY, 4.5)
        check(
            "texto del contenedor",
            Palette.LIGHT_ON_PRIMARY_CONTAINER,
            Palette.LIGHT_PRIMARY_CONTAINER,
            4.5,
        )
        check("texto del error", Palette.LIGHT_ON_ERROR, Palette.LIGHT_ERROR, 4.5)
        check("borde sobre fondo", Palette.LIGHT_OUTLINE, Palette.LIGHT_BACKGROUND, 3.0)
    }

    @Test
    fun temaOscuro() {
        check("texto sobre fondo", Palette.DARK_ON_SURFACE, Palette.DARK_BACKGROUND, 4.5)
        check("texto sobre superficie", Palette.DARK_ON_SURFACE, Palette.DARK_SURFACE, 4.5)
        check(
            "texto sobre linea",
            Palette.DARK_ON_SURFACE_VARIANT,
            Palette.DARK_SURFACE_VARIANT,
            4.5,
        )
        check("texto del boton", Palette.DARK_ON_PRIMARY, Palette.DARK_PRIMARY, 4.5)
        check(
            "texto del contenedor",
            Palette.DARK_ON_PRIMARY_CONTAINER,
            Palette.DARK_PRIMARY_CONTAINER,
            4.5,
        )
        check("texto del error", Palette.DARK_ON_ERROR, Palette.DARK_ERROR, 4.5)
        check("borde sobre fondo", Palette.DARK_OUTLINE, Palette.DARK_BACKGROUND, 3.0)
    }
}
