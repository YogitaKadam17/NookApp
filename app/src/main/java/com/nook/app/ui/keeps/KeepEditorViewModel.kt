package com.nook.app.ui.keeps

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nook.app.domain.model.Keep
import com.nook.app.domain.repository.KeepRepository
import com.nook.app.ui.navigation.Screen
import com.nook.app.ui.notes.NoteColors
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KeepEditorUiState(
    val keepId: Long = 0L,
    val title: String = "",
    val body: String = "",
    val url: String = "",
    val colorStyle: com.nook.app.ui.notes.NoteColorStyle = NoteColors.rotation.first(),
    val hasOpenableLink: Boolean = false,
    val isLoading: Boolean = true,
    val isSaving: Boolean = false
)

@HiltViewModel
class KeepEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val keepRepository: KeepRepository
) : ViewModel() {

    private val routeKeepId: Long = savedStateHandle[Screen.KeepEditor.ARG_KEEP_ID] ?: 0L

    private var createdAt: Long? = null
    private var colorIndex: Int = 0
    private var wasRead: Boolean = false

    private val _uiState = MutableStateFlow(KeepEditorUiState(keepId = routeKeepId))
    val uiState: StateFlow<KeepEditorUiState> = _uiState.asStateFlow()

    init {
        loadKeep()
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value) }
    }

    fun onBodyChange(value: String) {
        _uiState.update { it.copy(body = value) }
    }

    fun onUrlChange(value: String) {
        _uiState.update {
            it.copy(
                url = value,
                hasOpenableLink = KeepFormatting.isValidUrl(value)
            )
        }
    }

    fun deleteAndFinish(onFinished: () -> Unit) {
        val keepId = _uiState.value.keepId
        if (keepId == 0L) {
            onFinished()
            return
        }
        viewModelScope.launch {
            keepRepository.delete(keepId)
            onFinished()
        }
    }

    fun saveAndFinish(onFinished: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.isSaving) return@launch
            if (!KeepFormatting.canSave(state.title, state.body, state.url)) {
                if (state.keepId == 0L) {
                    onFinished()
                }
                return@launch
            }

            _uiState.update { it.copy(isSaving = true) }
            saveKeep()
            _uiState.update { it.copy(isSaving = false) }
            onFinished()
        }
    }

    private fun loadKeep() {
        viewModelScope.launch {
            if (routeKeepId > 0L) {
                val keep = keepRepository.getKeepById(routeKeepId)
                if (keep != null) {
                    createdAt = keep.createdAt
                    colorIndex = keep.colorIndex
                    wasRead = keep.isRead
                    _uiState.update {
                        it.copy(
                            keepId = keep.id,
                            title = keep.title.orEmpty(),
                            body = keep.note.orEmpty(),
                            url = keep.url.orEmpty(),
                            colorStyle = NoteColors.styleFor(keep.colorIndex),
                            hasOpenableLink = keep.url?.let(KeepFormatting::isValidUrl) == true,
                            isLoading = false
                        )
                    }
                    markOpened(keep)
                    return@launch
                }
            }

            val existing = keepRepository.observeKeeps().first()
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

    private suspend fun markOpened(keep: Keep) {
        if (keep.isRead) return
        keepRepository.upsert(
            keep.copy(
                isRead = true,
                lastOpenedAt = System.currentTimeMillis()
            )
        )
    }

    private suspend fun saveKeep() {
        val state = _uiState.value
        val resolvedKind = KeepFormatting.resolveKind(state.title, state.body, state.url) ?: return
        val normalizedUrl = state.url.trim()
            .takeIf { it.isNotEmpty() }
            ?.let { KeepFormatting.normalizeUrl(it) }

        val now = System.currentTimeMillis()
        val keep = Keep(
            id = state.keepId,
            kind = resolvedKind,
            url = normalizedUrl,
            title = state.title.trim().ifBlank { null },
            note = state.body.trim().ifBlank { null },
            colorIndex = colorIndex,
            isRead = wasRead || state.keepId > 0L,
            createdAt = createdAt ?: now,
            lastOpenedAt = if (state.keepId > 0L) now else null
        )
        keepRepository.upsert(keep)
    }
}
