package com.nook.app.ui.write

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nook.app.domain.model.DiaryEntry
import com.nook.app.domain.model.DiaryEntryType
import com.nook.app.domain.repository.DiaryRepository
import com.nook.app.ui.components.PendingDelete
import com.nook.app.ui.theme.Gold
import com.nook.app.ui.theme.GoldBg
import com.nook.app.ui.theme.Mauve
import com.nook.app.ui.theme.MauveBg
import com.nook.app.ui.theme.Pink
import com.nook.app.ui.theme.PinkBg
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WriteEntryUi(
    val id: Long,
    val type: DiaryEntryType,
    val typeLabel: String,
    val preview: String,
    val dateTimeLabel: String,
    val chipBackground: Color,
    val chipForeground: Color
)

data class WriteTypeTabUi(
    val type: DiaryEntryType,
    val label: String,
    val backgroundColor: Color,
    val foregroundColor: Color
)

data class WriteUiState(
    val timeLabel: String = "",
    val dateLabel: String = "",
    val subtitle: String = "",
    val nudge: String = "",
    val tabs: List<WriteTypeTabUi> = emptyList(),
    val selectedFilter: DiaryEntryType? = null,
    val entries: List<WriteEntryUi> = emptyList(),
    val pendingDelete: PendingDelete? = null
)

@HiltViewModel
class WriteViewModel @Inject constructor(
    private val diaryRepository: DiaryRepository
) : ViewModel() {

    private val selectedFilter = MutableStateFlow<DiaryEntryType?>(null)
    private val clockTick = MutableStateFlow(0L)
    private val pendingDelete = MutableStateFlow<PendingDelete?>(null)

    val uiState: StateFlow<WriteUiState> = combine(
        diaryRepository.observeEntries(),
        selectedFilter,
        clockTick,
        pendingDelete
    ) { entries, filter, _, deletePrompt ->
        buildUiState(entries, filter, deletePrompt)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildUiState(emptyList(), null, null)
    )

    init {
        viewModelScope.launch {
            while (true) {
                clockTick.update { it + 1 }
                delay(60_000)
            }
        }
    }

    fun onTabSelected(type: DiaryEntryType) {
        selectedFilter.update { current ->
            if (current == type) null else type
        }
    }

    fun requestDelete(id: Long, label: String) {
        pendingDelete.value = PendingDelete(id = id, label = label)
    }

    fun confirmDelete() {
        val target = pendingDelete.value ?: return
        viewModelScope.launch {
            diaryRepository.delete(target.id)
            pendingDelete.value = null
        }
    }

    fun dismissDelete() {
        pendingDelete.value = null
    }

    private fun buildUiState(
        entries: List<DiaryEntry>,
        filter: DiaryEntryType?,
        deletePrompt: PendingDelete?
    ): WriteUiState {
        val now = LocalTime.now()
        val today = LocalDate.now()

        val filtered = entries
            .filter { filter == null || it.type == filter }
            .sortedByDescending { it.lastEditedAt }
            .take(12)
            .map { it.toUi() }

        return WriteUiState(
            timeLabel = now.format(DateTimeFormatter.ofPattern("h:mm", Locale.getDefault())),
            dateLabel = today.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
                .lowercase(Locale.getDefault()),
            subtitle = subtitleFor(now.hour),
            nudge = WriteNudges.forToday(),
            tabs = writeTabs,
            selectedFilter = filter,
            entries = filtered,
            pendingDelete = deletePrompt
        )
    }

    private fun DiaryEntry.toUi(): WriteEntryUi {
        val style = type.style()
        val zoned = Instant.ofEpochMilli(lastEditedAt).atZone(ZoneId.systemDefault())
        val datePart = zoned.format(
            DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())
        ).lowercase(Locale.getDefault())
        val timePart = zoned.format(
            DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
        ).lowercase(Locale.getDefault())

        return WriteEntryUi(
            id = id,
            type = type,
            typeLabel = type.label(),
            preview = content.trim().lineSequence().joinToString(" ").take(140),
            dateTimeLabel = "$datePart · $timePart",
            chipBackground = style.chipBackground,
            chipForeground = style.chipForeground
        )
    }

    companion object {
        private val writeTabs = listOf(
            DiaryEntryType.DIARY,
            DiaryEntryType.MANIFEST,
            DiaryEntryType.GRATITUDE
        ).map { type ->
            val style = type.style()
            WriteTypeTabUi(
                type = type,
                label = type.label(),
                backgroundColor = style.tabBackground,
                foregroundColor = style.tabForeground
            )
        }

        private fun subtitleFor(hour: Int): String = when (hour) {
            in 5..11 -> "start your morning pages"
            in 12..16 -> "let the afternoon spill onto the page"
            else -> "what's on your heart tonight?"
        }
    }
}

private data class EntryTypeStyle(
    val tabBackground: Color,
    val tabForeground: Color,
    val chipBackground: Color,
    val chipForeground: Color
)

private fun DiaryEntryType.label(): String = when (this) {
    DiaryEntryType.DIARY -> "diary"
    DiaryEntryType.MANIFEST -> "manifest"
    DiaryEntryType.GRATITUDE -> "gratitude"
}

private fun DiaryEntryType.style(): EntryTypeStyle = when (this) {
    DiaryEntryType.DIARY -> EntryTypeStyle(
        tabBackground = PinkBg,
        tabForeground = Pink,
        chipBackground = PinkBg,
        chipForeground = Pink
    )
    DiaryEntryType.MANIFEST -> EntryTypeStyle(
        tabBackground = MauveBg,
        tabForeground = Mauve,
        chipBackground = MauveBg,
        chipForeground = Mauve
    )
    DiaryEntryType.GRATITUDE -> EntryTypeStyle(
        tabBackground = GoldBg,
        tabForeground = Gold,
        chipBackground = GoldBg,
        chipForeground = Gold
    )
}
