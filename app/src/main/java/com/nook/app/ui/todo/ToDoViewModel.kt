package com.nook.app.ui.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nook.app.domain.model.Task
import com.nook.app.domain.model.TaskSection
import com.nook.app.domain.repository.TaskRepository
import com.nook.app.ui.components.PendingDelete
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DoDayUi(
    val date: LocalDate,
    val dayNumber: String,
    val dayLabel: String,
    val isToday: Boolean,
    val isSelected: Boolean
)

data class DoTaskUi(
    val id: Long,
    val title: String,
    val timeLabel: String?,
    val isCompleted: Boolean,
    val section: TaskSection,
    val sortTime: String
)

data class DoTaskSectionUi(
    val label: String,
    val tasks: List<DoTaskUi>
)

data class DoUiState(
    val headerDateLabel: String = "",
    val selectedDate: LocalDate = LocalDate.now(),
    val dayStrip: List<DoDayUi> = emptyList(),
    val sections: List<DoTaskSectionUi> = emptyList(),
    val flatTasks: List<DoTaskUi> = emptyList(),
    val showAddDialog: Boolean = false,
    val pendingDelete: PendingDelete? = null
)

@HiltViewModel
class DoViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val selectedDate = MutableStateFlow(LocalDate.now())
    private val showAddDialog = MutableStateFlow(false)
    private val pendingDelete = MutableStateFlow<PendingDelete?>(null)

    val uiState: StateFlow<DoUiState> = combine(
        taskRepository.observeTasks(),
        selectedDate,
        showAddDialog,
        pendingDelete
    ) { tasks, date, dialogVisible, deletePrompt ->
        buildUiState(tasks, date, dialogVisible, deletePrompt)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildUiState(emptyList(), LocalDate.now(), false, null)
    )

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
    }

    fun openAddDialog() {
        showAddDialog.value = true
    }

    fun dismissAddDialog() {
        showAddDialog.value = false
    }

    fun toggleTask(taskId: Long) {
        viewModelScope.launch {
            val task = taskRepository.getTaskById(taskId) ?: return@launch
            taskRepository.upsert(task.copy(isCompleted = !task.isCompleted))
        }
    }

    fun requestDelete(id: Long, label: String) {
        pendingDelete.value = PendingDelete(id = id, label = label)
    }

    fun confirmDelete() {
        val target = pendingDelete.value ?: return
        viewModelScope.launch {
            taskRepository.delete(target.id)
            pendingDelete.value = null
        }
    }

    fun dismissDelete() {
        pendingDelete.value = null
    }

    fun addTask(
        title: String,
        timeInput: String,
        section: TaskSection
    ) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) return

        viewModelScope.launch {
            val storedTime = TaskFormatting.parseTimeInput(timeInput)
            val resolvedSection = if (section == TaskSection.NONE && storedTime != null) {
                TaskFormatting.sectionFromTime(LocalTime.parse(storedTime))
            } else {
                section
            }

            taskRepository.upsert(
                Task(
                    title = trimmedTitle,
                    scheduledDate = TaskFormatting.dateKey(selectedDate.value),
                    scheduledTime = storedTime,
                    section = resolvedSection,
                    isCompleted = false
                )
            )
            showAddDialog.value = false
        }
    }

    private fun buildUiState(
        tasks: List<Task>,
        date: LocalDate,
        dialogVisible: Boolean,
        deletePrompt: PendingDelete?
    ): DoUiState {
        val today = LocalDate.now()
        val dateKey = TaskFormatting.dateKey(date)
        val dayTasks = tasks
            .filter { it.scheduledDate == dateKey }
            .map { it.toUi() }
            .sortedWith(taskComparator)

        val (sections, flatTasks) = groupTasks(dayTasks)

        return DoUiState(
            headerDateLabel = TaskFormatting.formatHeaderDate(today),
            selectedDate = date,
            dayStrip = buildDayStrip(today, date),
            sections = sections,
            flatTasks = flatTasks,
            showAddDialog = dialogVisible,
            pendingDelete = deletePrompt
        )
    }

    private fun buildDayStrip(today: LocalDate, selected: LocalDate): List<DoDayUi> {
        val start = today.minusDays(15)
        return (0 until 31).map { offset ->
            val day = start.plusDays(offset.toLong())
            DoDayUi(
                date = day,
                dayNumber = TaskFormatting.formatDayNumber(day),
                dayLabel = TaskFormatting.formatDayLabel(day, isToday = day == today),
                isToday = day == today,
                isSelected = day == selected
            )
        }
    }

    private fun Task.toUi(): DoTaskUi = DoTaskUi(
        id = id,
        title = title,
        timeLabel = TaskFormatting.formatTimeForDisplay(scheduledTime),
        isCompleted = isCompleted,
        section = section,
        sortTime = scheduledTime ?: "99:99"
    )

    companion object {
        private val taskComparator = compareBy<DoTaskUi> { it.isCompleted }
            .thenBy { it.sortTime }
            .thenBy { it.title.lowercase() }
    }
}

private fun groupTasks(tasks: List<DoTaskUi>): Pair<List<DoTaskSectionUi>, List<DoTaskUi>> {
    val sectionOrder = listOf(
        TaskSection.MORNING to "morning",
        TaskSection.AFTERNOON to "afternoon",
        TaskSection.EVENING to "evening"
    )

    val sections = sectionOrder.mapNotNull { (section, label) ->
        val sectionTasks = tasks
            .filter { it.section == section }
            .sortedWith(compareBy<DoTaskUi> { it.isCompleted }.thenBy { it.sortTime })
        if (sectionTasks.isEmpty()) null else DoTaskSectionUi(label, sectionTasks)
    }

    val flat = tasks
        .filter { it.section == TaskSection.NONE }
        .sortedWith(compareBy<DoTaskUi> { it.isCompleted }.thenBy { it.sortTime })

    return if (sections.isEmpty()) {
        emptyList<DoTaskSectionUi>() to tasks.sortedWith(
            compareBy<DoTaskUi> { it.isCompleted }.thenBy { it.sortTime }
        )
    } else if (flat.isEmpty()) {
        sections to emptyList()
    } else {
        sections to flat
    }
}
