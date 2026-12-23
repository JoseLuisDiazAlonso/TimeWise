// com/timewise/app/ui/timeblocking/TimeGridConstants.kt

package com.timewise.app.ui.timeblocking

/**
 * Este objeto contiene las constantes de la rejilla horaria, compartida por el grid, el
 * cálculo de posiciones y el gesto de arrastre. Centralizándose aqui evita "números mágicos"
 * repartido por los composables.
 *
 * Funciones:
 *  - const val START_HOUR: Int = 0. Que es la primera de la rejilla visible
 *  - const val END_HOUR: Int = 24. Última hora visible.
 *  - const HOUR_HEIGHT_DP: Int = 64. Altura en dp que ocupa una hora completa en pantalla.
 *  - const val SNAP_MINUTES: Int = 15. Granularidad de "iman" al soltar un bloque.
 *
 * HOUR_LABEL_TEXT_WIDTH_DP / HOUR_LABEL_END_PADDING_DP: mismos valores que usaba
 * DailyTimeGrid.TimeLabel de forma hardcodeada. Se centralizan aquí para que
 * TimeBlockItem pueda alinear el inicio de los bloques exactamente donde termina
 * la columna de horas, sin duplicar los números en dos archivos.
 **/
object TimeGridConstants {
    const val START_HOUR: Int = 0
    const val END_HOUR: Int = 24
    const val HOUR_HEIGHT_DP: Int = 64
    const val SNAP_MINUTES: Int = 15

    const val HOUR_LABEL_TEXT_WIDTH_DP: Int = 40
    const val HOUR_LABEL_END_PADDING_DP: Int = 4
    const val HOUR_LABEL_WIDTH_DP: Int = HOUR_LABEL_TEXT_WIDTH_DP + HOUR_LABEL_END_PADDING_DP

    // Nº máximo de bloques que pueden solaparse en la misma franja horaria.
    const val MAX_OVERLAPPING_BLOCKS: Int = 2
}