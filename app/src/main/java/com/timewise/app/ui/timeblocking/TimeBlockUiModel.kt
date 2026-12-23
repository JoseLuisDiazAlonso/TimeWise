// com/timewise/app/ui/timeblocking/TimeBlockUiModel.kt

package com.timewise.app.ui.timeblocking

/**
 * columnIndex / columnCount: nuevos campos para soportar bloques solapados en la
 * misma franja horaria. Con MAX_OVERLAPPING_BLOCKS = 2, columnCount solo puede
 * valer 1 (bloque solo en su franja) o 2 (dos bloques lado a lado).
 * columnIndex indica en cuál de esas columnas va este bloque (0 = izquierda).
 */
data class TimeBlockUiModel(
    val id: Long,
    val taskId: Long?,
    val title: String,
    val categoryColor: String,
    val offsetMinutes: Int,
    val durationMinutes: Int,
    val isCompleted: Boolean,
    val columnIndex: Int = 0,
    val columnCount: Int = 1
)