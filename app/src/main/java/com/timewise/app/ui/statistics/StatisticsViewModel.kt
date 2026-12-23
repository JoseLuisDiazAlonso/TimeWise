package com.timewise.app.ui.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timewise.app.domain.model.TimeStatsPeriod
import com.timewise.app.domain.usecase.GetTimeStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val getTimeStatsUseCase: GetTimeStatsUseCase
) : ViewModel() {

    private val _period = MutableStateFlow(TimeStatsPeriod.SEMANAL)

    val uiState: StateFlow<StatisticsUiState> = _period.flatMapLatest { period ->
        getTimeStatsUseCase(period, LocalDate.now())
    }.map { summary ->
        StatisticsUiState(
            period = summary.period,
            periodStart = summary.periodStart,
            periodEnd = summary.periodEnd,
            categoryStats = summary.categoryStats,
            dailyHours = summary.dailyHours,
            totalTrackedMinutes = summary.totalTrackedMinutes,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = StatisticsUiState(isLoading = true)
    )

    fun onPeriodSelected(period: TimeStatsPeriod) {
        _period.value = period
    }
}