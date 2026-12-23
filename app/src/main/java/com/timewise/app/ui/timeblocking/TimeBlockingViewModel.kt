// com/timewise/app/ui/timeblocking/TimeBlockingViewModel.kt

package com.timewise.app.ui.timeblocking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timewise.app.R
import com.timewise.app.domain.model.Priority
import com.timewise.app.domain.repository.ReminderScheduler
import com.timewise.app.domain.usecase.CreateTaskUseCase
import com.timewise.app.domain.usecase.DeleteTaskUseCase
import com.timewise.app.domain.usecase.timeblocking.DeleteTimeBlockUseCase
import com.timewise.app.domain.usecase.timeblocking.GetTimeBlocksForDateUseCase
import com.timewise.app.domain.usecase.timeblocking.SyncTaskTimeBlockUseCase
import com.timewise.app.domain.usecase.timeblocking.UpdateTimeBlockUseCase
import com.timewise.app.domain.usecase.timeblocking.ValidateTimeBlockOverlapUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject

/**
 * onCreateBlock ya no llama a CreateTimeBlockUseCase directamente. Ahora crea una
 * Task real (vía CreateTaskUseCase) y deja que SyncTaskTimeBlockUseCase genere el
 * TimeBlock vinculado — así lo creado desde el Calendario aparece también en la
 * Agenda/Inicio, igual que cualquier otra tarea con fecha. CreateTimeBlockUseCase
 * deja de usarse desde esta pantalla (queda como código potencialmente muerto,
 * revísalo más adelante si no lo usa nada más).
 *
 * onDeleteBlock ahora recibe el TimeBlockUiModel completo (no solo el id): si el
 * bloque tiene taskId, borra también la Task asociada (mismo patrón que
 * TaskFormViewModel.onDeleteClicked). Si es un bloque suelto sin tarea, borra solo
 * el TimeBlock como antes.
 */
@HiltViewModel
class TimeBlockingViewModel @Inject constructor(
    private val getTimeBlocksForDateUseCase: GetTimeBlocksForDateUseCase,
    private val createTaskUseCase: CreateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val updateTimeBlockUseCase: UpdateTimeBlockUseCase,
    private val deleteTimeBlockUseCase: DeleteTimeBlockUseCase,
    private val validateTimeBlockOverlapUseCase: ValidateTimeBlockOverlapUseCase,
    private val syncTaskTimeBlockUseCase: SyncTaskTimeBlockUseCase,
    private val reminderScheduler: ReminderScheduler
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now())
    private val _errorMessageRes = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<TimeBlockingUiState> = combine(
        _selectedDate,
        _selectedDate.flatMapLatest { date -> getTimeBlocksForDateUseCase(date) },
        _errorMessageRes
    ) { date, blocks, errorRes ->
        TimeBlockingUiState(
            selectedDate = date,
            timeBlocks = blocks.toUiModelsWithColumns().sortedBy { it.offsetMinutes },
            isLoading = false,
            draggingBlockId = null,
            errorMessageRes = errorRes
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5_000),
        initialValue = TimeBlockingUiState(isLoading = true)
    )

    fun onDateSelected(date: LocalDate) {
        _selectedDate.value = date
    }

    fun onErrorMessageShown() {
        _errorMessageRes.value = null
    }

    fun onCreateBlock(title: String, start: LocalTime, end: LocalTime, colorHex: String) {
        viewModelScope.launch {
            val date = _selectedDate.value

            val hasRoom = validateTimeBlockOverlapUseCase(date, start, end)
            if (!hasRoom) {
                _errorMessageRes.value = R.string.time_blocking_overlap_error
                return@launch
            }

            val dueDateMillis = date.atTime(start)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()

            val categoryId = categoryOptionForHex(colorHex).id.toLong()

            val taskId = createTaskUseCase(
                title,
                "",
                dueDateMillis,
                null,
                Priority.MEDIUM,
                categoryId
            )

            syncTaskTimeBlockUseCase.syncForTask(
                taskId = taskId,
                title = title,
                dueDateMillis = dueDateMillis,
                colorHex = colorHex,
                explicitEndTime = end
            )
        }
    }

    fun onUpdateBlock(id: Long, title: String, start: LocalTime, end: LocalTime, colorHex: String) {
        viewModelScope.launch {
            updateTimeBlockUseCase(id, title, start, end, colorHex)
                .onFailure { _errorMessageRes.value = R.string.time_blocking_overlap_error }
        }
    }

    fun onDeleteBlock(block: TimeBlockUiModel) {
        viewModelScope.launch {
            val taskId = block.taskId
            if (taskId != null) {
                reminderScheduler.cancel(taskId)
                syncTaskTimeBlockUseCase.removeForTask(taskId)
                deleteTaskUseCase(taskId)
            } else {
                deleteTimeBlockUseCase(block.id)
            }
        }
    }
}