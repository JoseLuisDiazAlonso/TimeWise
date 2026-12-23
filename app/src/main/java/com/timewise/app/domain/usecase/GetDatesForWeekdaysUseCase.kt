package com.timewise.app.domain.usecase

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import javax.inject.Inject

/**
 * Ej: startDate = miércoles 23/12, días = {LUN, MIÉ, VIE}
 *   -> [mié 23/12, vie 25/12, lun 28/12]
 */
class GetDatesForWeekdaysUseCase @Inject constructor() {
    operator fun invoke(startDate: LocalDate, weekdays: Set<DayOfWeek>): List<LocalDate> =
        weekdays
            .map { day -> startDate.with(TemporalAdjusters.nextOrSame(day)) }
            .sorted()
}