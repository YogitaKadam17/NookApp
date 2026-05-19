package com.nook.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nook.app.domain.model.Task
import com.nook.app.domain.repository.TaskRepository
import com.nook.app.ui.todo.TaskFormatting
import com.nook.app.ui.navigation.Screen
import com.nook.app.ui.theme.Amber
import com.nook.app.ui.theme.AmberBg
import com.nook.app.ui.theme.Mauve
import com.nook.app.ui.theme.MauveBg
import com.nook.app.ui.theme.Pink
import com.nook.app.ui.theme.PinkBg
import com.nook.app.ui.theme.Terra
import com.nook.app.ui.theme.TerraBg
import androidx.compose.ui.graphics.Color
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeTaskUi(
    val id: Long,
    val title: String,
    val tag: String,
    val isCompleted: Boolean
)

data class HomeSpaceUi(
    val title: String,
    val subtitle: String,
    val emoji: String,
    val backgroundColor: Color,
    val accentColor: Color,
    val destination: Screen
)

data class HomeUiState(
    val timeLabel: String = "",
    val dateLabel: String = "",
    val periodLabel: String = "",
    val greeting: String = "",
    val thought: String = "",
    val spaces: List<HomeSpaceUi> = emptyList(),
    val tasks: List<HomeTaskUi> = emptyList()
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val clockTick = MutableStateFlow(0L)

    val uiState: StateFlow<HomeUiState> = combine(
        taskRepository.observeTasks(),
        clockTick
    ) { tasks, _ ->
        buildUiState(tasks)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildUiState(emptyList())
    )

    init {
        viewModelScope.launch {
            while (true) {
                clockTick.update { it + 1 }
                kotlinx.coroutines.delay(60_000)
            }
        }
    }

    fun toggleTask(taskId: Long) {
        viewModelScope.launch {
            val task = taskRepository.getTaskById(taskId) ?: return@launch
            taskRepository.upsert(task.copy(isCompleted = !task.isCompleted))
        }
    }

    private fun buildUiState(tasks: List<Task>): HomeUiState {
        val now = LocalTime.now()
        val today = LocalDate.now()
        val todayKey = TaskFormatting.dateKey(today)

        val todayTasks = tasks
            .filter { it.scheduledDate == todayKey }
            .sortedWith(
                compareBy<Task> { it.isCompleted }
                    .thenBy { it.scheduledTime ?: "99:99" }
                    .thenBy { it.title.lowercase() }
            )
            .take(5)
            .map { task ->
                HomeTaskUi(
                    id = task.id,
                    title = task.title,
                    tag = task.homeTag(),
                    isCompleted = task.isCompleted
                )
            }

        return HomeUiState(
            timeLabel = now.format(DateTimeFormatter.ofPattern("h:mm", Locale.getDefault())),
            dateLabel = today.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
                .lowercase(Locale.getDefault()),
            periodLabel = "${today.dayOfWeek.name.lowercase(Locale.getDefault())} ${dayPeriod(now)}",
            greeting = "${greetingFor(now)} ✦",
            thought = DailyThoughts.forToday(),
            spaces = defaultSpaces,
            tasks = todayTasks
        )
    }

    private fun Task.homeTag(): String = when {
        title.contains("read", ignoreCase = true) -> "read"
        title.contains("write", ignoreCase = true) -> "write"
        title.contains("note", ignoreCase = true) -> "notes"
        title.contains("walk", ignoreCase = true) ||
            title.contains("health", ignoreCase = true) -> "health"
        else -> "do"
    }

    companion object {
        private val defaultSpaces = listOf(
            HomeSpaceUi(
                title = "Write",
                subtitle = "diary · manifest",
                emoji = "✍️",
                backgroundColor = PinkBg,
                accentColor = Pink,
                destination = Screen.Write
            ),
            HomeSpaceUi(
                title = "Read",
                subtitle = "books & library",
                emoji = "📖",
                backgroundColor = AmberBg,
                accentColor = Amber,
                destination = Screen.Read
            ),
            HomeSpaceUi(
                title = "Do",
                subtitle = "today's plan",
                emoji = "✅",
                backgroundColor = TerraBg,
                accentColor = Terra,
                destination = Screen.Do
            ),
            HomeSpaceUi(
                title = "Notes",
                subtitle = "thoughts & ideas",
                emoji = "🗒️",
                backgroundColor = MauveBg,
                accentColor = Mauve,
                destination = Screen.Notes
            )
        )

        private fun dayPeriod(time: LocalTime): String = when (time.hour) {
            in 5..11 -> "morning"
            in 12..16 -> "afternoon"
            else -> "evening"
        }

        private fun greetingFor(time: LocalTime): String = when (time.hour) {
            in 5..11 -> "good morning"
            in 12..16 -> "good afternoon"
            else -> "good evening"
        }
    }
}
