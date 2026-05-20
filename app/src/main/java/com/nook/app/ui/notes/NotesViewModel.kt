package com.nook.app.ui.notes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nook.app.domain.model.Note
import com.nook.app.domain.repository.NoteRepository
import com.nook.app.ui.components.PendingDelete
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

data class NotesUiState(
    val timeLabel: String = "",
    val dateLabel: String = "",
    val searchQuery: String = "",
    val layoutItems: List<NoteLayoutItem> = emptyList(),
    val isEmpty: Boolean = true,
    val pendingDelete: PendingDelete? = null
)

@HiltViewModel
class NotesViewModel @Inject constructor(
    private val noteRepository: NoteRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val clockTick = MutableStateFlow(0L)
    private val pendingDelete = MutableStateFlow<PendingDelete?>(null)

    val uiState: StateFlow<NotesUiState> = combine(
        noteRepository.observeNotes(),
        searchQuery,
        clockTick,
        pendingDelete
    ) { notes, query, _, deletePrompt ->
        buildUiState(notes, query, deletePrompt)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildUiState(emptyList(), "", null)
    )

    init {
        viewModelScope.launch {
            while (true) {
                clockTick.update { it + 1 }
                delay(60_000)
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun requestDelete(id: Long, label: String) {
        pendingDelete.value = PendingDelete(id = id, label = label)
    }

    fun confirmDelete() {
        val target = pendingDelete.value ?: return
        viewModelScope.launch {
            noteRepository.delete(target.id)
            pendingDelete.value = null
        }
    }

    fun dismissDelete() {
        pendingDelete.value = null
    }

    private fun buildUiState(
        notes: List<Note>,
        query: String,
        deletePrompt: PendingDelete?
    ): NotesUiState {
        val now = LocalTime.now()
        val today = LocalDate.now()

        val filtered = notes
            .filter { note -> matchesSearch(note, query) }
            .sortedByDescending { it.lastEditedAt }
            .map { it.toCardUi() }

        return NotesUiState(
            timeLabel = now.format(DateTimeFormatter.ofPattern("h:mm", Locale.getDefault())),
            dateLabel = today.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
                .lowercase(Locale.getDefault()),
            searchQuery = query,
            layoutItems = NoteFormatting.buildLayoutItems(filtered),
            isEmpty = filtered.isEmpty(),
            pendingDelete = deletePrompt
        )
    }

    private fun matchesSearch(note: Note, query: String): Boolean {
        if (query.isBlank()) return true
        val haystack = "${note.title.orEmpty()} ${note.content}".lowercase()
        return haystack.contains(query.trim().lowercase())
    }

    private fun Note.toCardUi(): NoteCardUi = NoteCardUi(
        id = id,
        title = NoteFormatting.displayTitle(this),
        body = NoteFormatting.displayBody(this),
        dateLabel = NoteFormatting.formatDateLabel(lastEditedAt),
        isCompact = NoteFormatting.isCompact(this),
        useItalicBody = NoteFormatting.useItalicBody(this),
        colors = NoteColors.styleFor(colorIndex)
    )
}
