package com.timewise.app.ui.taskform

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.timewise.app.domain.model.Priority
import com.timewise.app.domain.model.ReminderOption
import com.timewise.app.domain.repository.ReminderScheduler
import com.timewise.app.domain.usecase.CreateTaskUseCase
import com.timewise.app.domain.usecase.DeleteTaskUseCase
import com.timewise.app.domain.usecase.GetDatesForWeekdaysUseCase
import com.timewise.app.domain.usecase.GetTaskByIdUseCase
import com.timewise.app.domain.usecase.UpdateTaskUseCase
import com.timewise.app.domain.usecase.timeblocking.SyncTaskTimeBlockUseCase
import com.timewise.app.ui.timeblocking.toHexString
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import javax.inject.Inject

private val DEFAULT_TASK_TIME: LocalTime = LocalTime.of(9, 0)

@HiltViewModel
class TaskFormViewModel @Inject constructor(
    private val getTaskByIdUseCase: GetTaskByIdUseCase,
    private val createTaskUseCase: CreateTaskUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val getDatesForWeekdaysUseCase: GetDatesForWeekdaysUseCase,
    private val reminderScheduler: ReminderScheduler,
    private val syncTaskTimeBlockUseCase: SyncTaskTimeBlockUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow(TaskFormUiState())
    val uiState: StateFlow<TaskFormUiState> = _uiState.asStateFlow()

    init {
        val id: Long? = savedStateHandle["taskId"]
        if (id != null) loadTask(id)
    }

    private fun loadTask(id: Long) {
        viewModelScope.launch {
            val task = getTaskByIdUseCase(id).first()
            task?.let {
                val zonedDueDateTime = it.dueDate?.let { millis ->
                    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault())
                }
                val reminderOption = if (it.reminderAt == null || it.dueDate == null) {
                    ReminderOption.NONE
                } else {
                    val diffMinutes = (it.dueDate - it.reminderAt) / 60_000L
                    ReminderOption.entries.find { option -> option.offsetMinutes == diffMinutes }
                        ?: ReminderOption.AT_TIME
                }
                _uiState.value = _uiState.value.copy(
                    id = it.id,
                    title = it.title,
                    description = it.description,
                    dueDate = zonedDueDateTime?.toLocalDate(),
                    dueTime = zonedDueDateTime?.toLocalTime(),
                    reminderOption = reminderOption,
                    priority = it.priority,
                    categoryOption = availableCategories.find { category -> category.id.toLong() == it.categoryId }
                        ?: availableCategories.first()
                )
            }
        }
    }

    fun onTitleChanged(newTitle: String) {
        _uiState.value = _uiState.value.copy(title = newTitle, titleError = false)
    }

    fun onDescriptionChanged(newDescription: String) {
        _uiState.value = _uiState.value.copy(description = newDescription)
    }

    fun onReminderOptionChanged(option: ReminderOption) {
        _uiState.value = _uiState.value.copy(reminderOption = option)
    }

    fun onWeekdayToggled(day: DayOfWeek) {
        _uiState.update { state ->
            val newDays = if (day in state.selectedWeekdays) {
                state.selectedWeekdays - day
            } else {
                state.selectedWeekdays + day
            }
            state.copy(selectedWeekdays = newDays)
        }
    }

    fun onExactAlarmPermissionDialogDismissed() {
        _uiState.update { it.copy(showExactAlarmPermissionDialog = false, isSaved = true) }
    }

    fun onSavedClicked() {
        val currentState = _uiState.value
        if (currentState.title.isBlank()) {
            _uiState.value = currentState.copy(titleError = true)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }

            // Creando con días marcados -> una fecha por día. Si no -> solo la fecha elegida.
            val datesToSave: List<LocalDate?> =
                if (currentState.id == null && currentState.selectedWeekdays.isNotEmpty()) {
                    getDatesForWeekdaysUseCase(
                        startDate = currentState.dueDate ?: LocalDate.now(),
                        weekdays = currentState.selectedWeekdays
                    )
                } else {
                    listOf(currentState.dueDate)
                }

            var needsPermissionDialog = false
            datesToSave.forEach { date ->
                if (saveTaskForDate(currentState, date)) needsPermissionDialog = true
            }

            _uiState.update {
                it.copy(
                    isSaving = false,
                    isSaved = !needsPermissionDialog,
                    showExactAlarmPermissionDialog = needsPermissionDialog
                )
            }
        }
    }

    /** @return true si el recordatorio no se pudo programar por falta de permiso. */
    private suspend fun saveTaskForDate(state: TaskFormUiState, date: LocalDate?): Boolean {
        val dueDateMillis = date
            ?.atTime(state.dueTime ?: DEFAULT_TASK_TIME)
            ?.atZone(ZoneId.systemDefault())
            ?.toInstant()
            ?.toEpochMilli()

        val reminderMillis = if (state.reminderOption != ReminderOption.NONE && dueDateMillis != null) {
            dueDateMillis - (state.reminderOption.offsetMinutes ?: 0) * 60_000L
        } else {
            null
        }

        val taskId = if (state.id == null) {
            createTaskUseCase(
                state.title,
                state.description,
                dueDateMillis,
                reminderMillis,
                state.priority,
                state.categoryOption.id.toLong()
            )
        } else {
            updateTaskUseCase(
                state.id,
                state.title,
                state.description,
                dueDateMillis,
                reminderMillis,
                state.priority,
                state.categoryOption.id.toLong()
            )
            state.id
        }

        var reminderBlocked = false
        if (reminderMillis != null) {
            if (reminderScheduler.canScheduleExactAlarms()) {
                reminderScheduler.schedule(taskId, state.title, reminderMillis)
            } else {
                reminderBlocked = true
            }
        } else {
            reminderScheduler.cancel(taskId)
        }

        // Se guarda el hex POR DEFECTO (el "DNI"), no el personalizado
        syncTaskTimeBlockUseCase.syncForTask(
            taskId = taskId,
            title = state.title,
            dueDateMillis = dueDateMillis,
            colorHex = state.categoryOption.toHexString()
        )
        return reminderBlocked
    }

    fun onDeleteClicked() {
        val id = _uiState.value.id ?: return
        viewModelScope.launch {
            reminderScheduler.cancel(id)
            syncTaskTimeBlockUseCase.removeForTask(id)
            deleteTaskUseCase(id)
            _uiState.update { it.copy(isDeleted = true) }
        }
    }

    fun onDueDateChanged(newDate: LocalDate?) {
        _uiState.value = _uiState.value.copy(dueDate = newDate)
    }
    fun onDueTimeChanged(newTime: LocalTime?) {
        _uiState.value = _uiState.value.copy(dueTime = newTime)
    }
    fun onPriorityChanged(newPriority: Priority) {
        _uiState.value = _uiState.value.copy(priority = newPriority)
    }
    fun onCategoryChanged(newCategory: CategoryOption) {
        _uiState.value = _uiState.value.copy(categoryOption = newCategory)
    }
}