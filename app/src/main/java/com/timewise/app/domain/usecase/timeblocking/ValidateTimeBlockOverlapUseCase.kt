// com/timewise/app/domain/usecase/timeblocking/ValidateTimeBlockOverlapUseCase.kt

package com.timewise.app.domain.usecase.timeblocking

import com.timewise.app.domain.repository.TimeBlockRepository
import com.timewise.app.ui.timeblocking.TimeGridConstants
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

/**
 * Centraliza la regla de negocio: dos bloques del mismo día pueden solaparse,
 * pero nunca más de TimeGridConstants.MAX_OVERLAPPING_BLOCKS (2) a la vez.
 *
 * Antes esta clase exigía cero solapamiento; ahora cuenta cuántos bloques ya
 * ocupan esa franja (excluyendo el propio bloque si se está actualizando) y
 * solo bloquea si añadir uno más superaría el máximo permitido.
 */
class ValidateTimeBlockOverlapUseCase @Inject constructor(
    private val repository: TimeBlockRepository
) {
    suspend operator fun invoke(
        date: LocalDate,
        start: LocalTime,
        end: LocalTime,
        excludeId: Any? = null
    ): Boolean {
        val overlapping = repository.getOverlappingBlocks(date, start, end, excludeId)
        return overlapping.size < TimeGridConstants.MAX_OVERLAPPING_BLOCKS
    }
}
