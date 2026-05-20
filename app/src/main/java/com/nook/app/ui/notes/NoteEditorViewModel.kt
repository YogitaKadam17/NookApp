package com.nook.app.ui.notes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nook.app.domain.model.Note
import com.nook.app.domain.repository.NoteRepository
import com.nook.app.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NoteEditorUiState(
    val noteId: Long = 0L,
    val title: String = "",
    val content: String = "",
    val colorStyle: NoteColorStyle = NoteColors.rotation.first(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false
)

@HiltViewModel
class NoteEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val noteRepository: NoteRepository
) : ViewModel() {

    private val routeNoteId: Long = savedStateHandle[Screen.NoteEditor.ARG_NOTE_ID] ?: 0L

    private var createdAt: Long? = null
    private var colorIndex: Int = 0

    private val _uiState = MutableStateFlow(NoteEditorUiState(noteId = routeNoteId))
    val uiState: StateFlow<NoteEditorUiState> = _uiState.asStateFlow()

    init {
        loadNote()
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value) }
    }

    fun onContentChange(value: String) {
        _uiState.update { it.copy(content = value) }
    }

    fun deleteAndFinish(onFinished: () -> Unit) {
        val noteId = _uiState.value.noteId
        if (noteId == 0L) {
            onFinished()
            return
        }
        viewModelScope.launch {
            noteRepository.delete(noteId)
            onFinished()
        }
    }

    fun saveAndFinish(onFinished: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.isSaving) return@launch
            if (state.content.isBlank() && state.noteId == 0L) {
                onFinished()
                return@launch
            }

            _uiState.update { it.copy(isSaving = true) }
            saveNote()
            _uiState.update { it.copy(isSaving = false) }
            onFinished()
        }
    }

    private fun loadNote() {
        viewModelScope.launch {
            if (routeNoteId > 0L) {
                val note = noteRepository.getNoteById(routeNoteId)
                if (note != null) {
                    createdAt = note.createdAt
                    colorIndex = note.colorIndex
                    _uiState.update {
                        it.copy(
                            noteId = note.id,
                            title = note.title.orEmpty(),
                            content = note.content,
                            colorStyle = NoteColors.styleFor(note.colorIndex),
                            isLoading = false
                        )
                    }
                    return@launch
                }
            }

            val existing = noteRepository.observeNotes().first()
            colorIndex = NoteColors.nextColorIndex(
                existingColorIndices = existing
                    .sortedByDescending { it.createdAt }
                    .map { it.colorIndex }
            )
            val now = System.currentTimeMillis()
            createdAt = now
            _uiState.update {
                it.copy(
                    colorStyle = NoteColors.styleFor(colorIndex),
                    isLoading = false
                )
            }
        }
    }

    private suspend fun saveNote() {
        val state = _uiState.value
        val now = System.currentTimeMillis()
        val note = Note(
            id = state.noteId,
            title = state.title.trim().ifBlank { null },
            content = state.content.trim(),
            colorIndex = colorIndex,
            createdAt = createdAt ?: now,
            lastEditedAt = now
        )
        noteRepository.upsert(note)
    }
}
