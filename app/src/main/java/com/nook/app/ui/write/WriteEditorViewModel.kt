package com.nook.app.ui.write

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nook.app.domain.model.DiaryEntry
import com.nook.app.domain.model.DiaryEntryType
import com.nook.app.domain.repository.DiaryRepository
import com.nook.app.ui.navigation.Screen
import com.nook.app.ui.theme.Gold
import com.nook.app.ui.theme.GoldBg
import com.nook.app.ui.theme.Mauve
import com.nook.app.ui.theme.MauveBg
import com.nook.app.ui.theme.Pink
import com.nook.app.ui.theme.PinkBg
import dagger.hilt.android.lifecycle.HiltViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditorTypeChipUi(
    val type: DiaryEntryType,
    val label: String,
    val backgroundColor: Color,
    val foregroundColor: Color
)

data class WriteEditorUiState(
    val entryId: Long = 0L,
    val content: String = "",
    val type: DiaryEntryType = DiaryEntryType.DIARY,
    val dateLabel: String = "",
    val typeChips: List<EditorTypeChipUi> = emptyList(),
    val isLoading: Boolean = true,
    val isSaving: Boolean = false
)

@HiltViewModel
class WriteEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val diaryRepository: DiaryRepository
) : ViewModel() {

    private val routeEntryId: Long = savedStateHandle[Screen.WriteEditor.ARG_ENTRY_ID] ?: 0L
    private val routeType: DiaryEntryType? = savedStateHandle.get<String>(Screen.WriteEditor.ARG_TYPE)
        ?.let { runCatching { DiaryEntryType.valueOf(it) }.getOrNull() }

    private var createdAt: Long? = null

    private val _uiState = MutableStateFlow(
        WriteEditorUiState(
            entryId = routeEntryId,
            typeChips = editorTypeChips
        )
    )
    val uiState: StateFlow<WriteEditorUiState> = _uiState.asStateFlow()

    init {
        loadEntry()
    }

    fun onContentChange(value: String) {
        _uiState.update { it.copy(content = value) }
    }

    fun onTypeSelected(type: DiaryEntryType) {
        _uiState.update { it.copy(type = type) }
    }

    fun deleteAndFinish(onFinished: () -> Unit) {
        val entryId = _uiState.value.entryId
        if (entryId == 0L) {
            onFinished()
            return
        }
        viewModelScope.launch {
            diaryRepository.delete(entryId)
            onFinished()
        }
    }

    fun saveAndFinish(onFinished: () -> Unit) {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.isSaving) return@launch
            if (state.content.isBlank() && state.entryId == 0L) {
                onFinished()
                return@launch
            }

            _uiState.update { it.copy(isSaving = true) }
            saveEntry()
            _uiState.update { it.copy(isSaving = false) }
            onFinished()
        }
    }

    private fun loadEntry() {
        viewModelScope.launch {
            if (routeEntryId > 0L) {
                val entry = diaryRepository.getEntryById(routeEntryId)
                if (entry != null) {
                    createdAt = entry.createdAt
                    _uiState.update {
                        it.copy(
                            entryId = entry.id,
                            content = entry.content,
                            type = entry.type,
                            dateLabel = formatDateLabel(entry.createdAt),
                            isLoading = false
                        )
                    }
                    return@launch
                }
            }

            val now = System.currentTimeMillis()
            createdAt = now
            _uiState.update {
                it.copy(
                    entryId = 0L,
                    type = routeType ?: DiaryEntryType.DIARY,
                    dateLabel = formatDateLabel(now),
                    isLoading = false
                )
            }
        }
    }

    private suspend fun saveEntry() {
        val state = _uiState.value
        val now = System.currentTimeMillis()
        val entry = DiaryEntry(
            id = state.entryId,
            type = state.type,
            content = state.content.trim(),
            createdAt = createdAt ?: now,
            lastEditedAt = now
        )
        diaryRepository.upsert(entry)
    }

    private fun formatDateLabel(epochMillis: Long): String {
        val formatted = Instant.ofEpochMilli(epochMillis)
            .atZone(ZoneId.systemDefault())
            .format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault()))
        return formatted.lowercase(Locale.getDefault())
    }

    companion object {
        private val editorTypeChips = listOf(
            DiaryEntryType.DIARY,
            DiaryEntryType.MANIFEST,
            DiaryEntryType.GRATITUDE
        ).map { type ->
            val colors = type.editorColors()
            EditorTypeChipUi(
                type = type,
                label = type.editorLabel(),
                backgroundColor = colors.first,
                foregroundColor = colors.second
            )
        }
    }
}

private fun DiaryEntryType.editorLabel(): String = when (this) {
    DiaryEntryType.DIARY -> "diary"
    DiaryEntryType.MANIFEST -> "manifest"
    DiaryEntryType.GRATITUDE -> "gratitude"
}

private fun DiaryEntryType.editorColors(): Pair<Color, Color> = when (this) {
    DiaryEntryType.DIARY -> PinkBg to Pink
    DiaryEntryType.MANIFEST -> MauveBg to Mauve
    DiaryEntryType.GRATITUDE -> GoldBg to Gold
}
