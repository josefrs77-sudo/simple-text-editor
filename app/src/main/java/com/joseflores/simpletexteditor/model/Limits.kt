package com.joseflores.simpletexteditor.model

/**
 * Los topes de la app, en un solo lugar para poder cambiarlos fácil.
 */
object Limits {

    /** Lo más que entra al cuadro de edición. Arriba de esto, el texto se divide y va a la lista. */
    const val FIELD = 50_000

    /** El tope duro de la app: más que esto no se carga nada. */
    const val TOTAL = 2_000_000

    /** Cuántos caracteres del principio se quedan en el cuadro como muestra. */
    const val SAMPLE = 500

    /** Arriba de esto, copiar o compartir de una vez puede fallar en Android. */
    const val SHARE = 100_000
}
