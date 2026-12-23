// com/timewise/app/ui/timeblocking/TimeBlockUiMapper.kt
// (mismo archivo donde ya vivían toUiModel() y minutesToLocalTime — se añade
// toUiModelsWithColumns() como nueva función de extensión sobre la lista)

package com.timewise.app.ui.timeblocking

import com.timewise.app.domain.model.TimeBlock
import java.time.LocalTime

fun TimeBlock.toUiModel(): TimeBlockUiModel {
    val offsetMinutes = startTime.hour * 60 + startTime.minute
    val endMinutes = endTime.hour * 60 + endTime.minute
    return TimeBlockUiModel(
        id = id,
        taskId = taskId,
        title = title,
        categoryColor = colorHex,
        offsetMinutes = offsetMinutes,
        durationMinutes = (endMinutes - offsetMinutes).coerceAtLeast(0),
        isCompleted = isCompleted
    )
}

fun minutesToLocalTime(minutes: Int): LocalTime {
    val clamped = minutes.coerceIn(0, 23 * 60 + 59)
    return LocalTime.of(clamped / 60, clamped % 60)
}

/**
 * Convierte la lista completa de bloques de un día en modelos de UI, calculando
 * columnIndex/columnCount para los que se solapan.
 *
 * Asume que nunca hay más de MAX_OVERLAPPING_BLOCKS (2) bloques solapados entre sí,
 * porque ValidateTimeBlockOverlapUseCase ya lo impide en el momento de crear/mover
 * un bloque. Si en el futuro se permite un N mayor, este algoritmo de "buscar el
 * hueco" habría que sustituirlo por uno de asignación de columnas por clusters.
 *
 * Para cada bloque:
 *  1. Busca los demás bloques del día que se solapan con él en el tiempo.
 *  2. columnCount = 1 + nº de solapados (1 si está solo, 2 si hay uno más).
 *  3. columnIndex se decide ordenando el propio bloque junto a sus solapados por
 *     (startTime, id) — así el orden de columnas es determinista y no "salta"
 *     cada vez que se recompone la pantalla.
 */
fun List<TimeBlock>.toUiModelsWithColumns(): List<TimeBlockUiModel> {
    return this.map { block ->
        val overlapping = this.filter { other ->
            other.id != block.id &&
                    other.startTime < block.endTime &&
                    block.startTime < other.endTime
        }

        val columnCount = 1 + overlapping.size
        val columnIndex = if (overlapping.isEmpty()) {
            0
        } else {
            (overlapping + block)
                .sortedWith(compareBy({ it.startTime }, { it.id }))
                .indexOf(block)
        }

        block.toUiModel().copy(columnIndex = columnIndex, columnCount = columnCount)
    }
}