package com.nook.app.ui.keeps

import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nook.app.domain.model.Keep
import com.nook.app.domain.model.KeepKind
import com.nook.app.domain.repository.KeepRepository
import com.nook.app.ui.components.PendingDelete
import com.nook.app.ui.notes.NoteColors
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class KeepFilter {
    ALL,
    UNREAD
}

data class ClipboardClip(
    val text: String,
    val isUrl: Boolean
)

data class KeepCardUi(
    val id: Long,
    val title: String,
    val sourceLabel: String,
    val preview: String?,
    val dateLabel: String,
    val cardInitial: String,
    val isUnread: Boolean,
    val colors: com.nook.app.ui.notes.NoteColorStyle
)

data class KeepsUiState(
    val timeLabel: String = "",
    val dateLabel: String = "",
    val searchQuery: String = "",
    val filter: KeepFilter = KeepFilter.ALL,
    val keeps: List<KeepCardUi> = emptyList(),
    val clipboardClip: ClipboardClip? = null,
    val isEmpty: Boolean = true,
    val pendingDelete: PendingDelete? = null
)

@HiltViewModel
class KeepsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val keepRepository: KeepRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val filter = MutableStateFlow(KeepFilter.ALL)
    private val clipboardClip = MutableStateFlow<ClipboardClip?>(null)
    private val pendingDelete = MutableStateFlow<PendingDelete?>(null)

    val uiState: StateFlow<KeepsUiState> = combine(
        combine(
            keepRepository.observeKeeps(),
            searchQuery,
            filter,
            clipboardClip
        ) { keeps, query, activeFilter, clip ->
            KeepsInputs(keeps, query, activeFilter, clip)
        },
        pendingDelete
    ) { inputs, deletePrompt ->
        buildUiState(inputs, deletePrompt)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = buildUiState(
            KeepsInputs(emptyList(), "", KeepFilter.ALL, null),
            null
        )
    )

    init {
        refreshClipboard()
    }

    fun refreshClipboard() {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        val clip = manager?.primaryClip
        if (clip == null || clip.itemCount == 0) {
            clipboardClip.value = null
            return
        }
        val text = clip.getItemAt(0).text?.toString()?.trim().orEmpty()
        if (text.isEmpty()) {
            clipboardClip.value = null
            return
        }
        clipboardClip.value = ClipboardClip(
            text = text,
            isUrl = KeepFormatting.isValidUrl(text)
        )
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onFilterSelected(selected: KeepFilter) {
        filter.value = selected
    }

    fun saveFromClipboard() {
        val clip = clipboardClip.value ?: return
        if (clip.isUrl) {
            addKeep(title = "", body = "", url = clip.text)
        } else {
            addKeep(title = "", body = clip.text, url = "")
        }
        clipboardClip.value = null
        clearClipboard()
    }

    fun addKeep(title: String, body: String, url: String) {
        val kind = KeepFormatting.resolveKind(title, body, url) ?: return
        val normalizedUrl = url.trim()
            .takeIf { it.isNotEmpty() }
            ?.let { KeepFormatting.normalizeUrl(it) }
        if (url.trim().isNotEmpty() && normalizedUrl == null) return

        viewModelScope.launch {
            val existing = keepRepository.observeKeeps().first()
            val colorIndex = NoteColors.nextColorIndex(
                existingColorIndices = existing
                    .sortedByDescending { it.createdAt }
                    .map { it.colorIndex }
            )
            val now = System.currentTimeMillis()
            keepRepository.upsert(
                Keep(
                    kind = kind,
                    url = normalizedUrl,
                    title = title.trim().ifBlank { null },
                    note = body.trim().ifBlank { null },
                    colorIndex = colorIndex,
                    isRead = false,
                    createdAt = now,
                    lastOpenedAt = null
                )
            )
            refreshClipboard()
        }
    }

    fun requestDelete(id: Long, label: String) {
        pendingDelete.value = PendingDelete(id = id, label = label)
    }

    fun confirmDelete() {
        val target = pendingDelete.value ?: return
        viewModelScope.launch {
            keepRepository.delete(target.id)
            pendingDelete.value = null
        }
    }

    fun dismissDelete() {
        pendingDelete.value = null
    }

    private fun clearClipboard() {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        if (manager != null && manager.hasPrimaryClip()) {
            manager.clearPrimaryClip()
        }
    }

    private fun buildUiState(
        inputs: KeepsInputs,
        deletePrompt: PendingDelete?
    ): KeepsUiState {
        val keeps = inputs.keeps
        val query = inputs.query
        val activeFilter = inputs.activeFilter
        val clip = inputs.clipboardClip
        val now = LocalTime.now()
        val today = LocalDate.now()

        val filtered = keeps
            .filter { keep -> matchesSearch(keep, query) }
            .filter { keep -> activeFilter != KeepFilter.UNREAD || !keep.isRead }
            .sortedByDescending { it.createdAt }
            .map { it.toCardUi() }

        return KeepsUiState(
            timeLabel = now.format(DateTimeFormatter.ofPattern("h:mm", Locale.getDefault())),
            dateLabel = today.format(DateTimeFormatter.ofPattern("EEE, MMM d", Locale.getDefault()))
                .lowercase(Locale.getDefault()),
            searchQuery = query,
            filter = activeFilter,
            keeps = filtered,
            clipboardClip = clip,
            isEmpty = filtered.isEmpty(),
            pendingDelete = deletePrompt
        )
    }

    private fun matchesSearch(keep: Keep, query: String): Boolean {
        if (query.isBlank()) return true
        val haystack = buildString {
            append(keep.title.orEmpty())
            append(' ')
            append(keep.note.orEmpty())
            append(' ')
            append(keep.url.orEmpty())
            append(' ')
            append(KeepFormatting.extractDomain(keep.url))
        }.lowercase()
        return haystack.contains(query.trim().lowercase())
    }

    private data class KeepsInputs(
        val keeps: List<Keep>,
        val query: String,
        val activeFilter: KeepFilter,
        val clipboardClip: ClipboardClip?
    )

    private fun Keep.toCardUi(): KeepCardUi {
        val bodyPreview = note?.trim()?.takeIf { it.isNotEmpty() }
        val preview = when {
            kind == KeepKind.TEXT -> bodyPreview
            bodyPreview != null -> bodyPreview
            url != null -> url
            else -> null
        }
        return KeepCardUi(
            id = id,
            title = KeepFormatting.displayTitle(this),
            sourceLabel = KeepFormatting.sourceLabel(this),
            preview = preview,
            dateLabel = KeepFormatting.formatDateLabel(createdAt),
            cardInitial = KeepFormatting.cardInitial(this),
            isUnread = !isRead,
            colors = NoteColors.styleFor(colorIndex)
        )
    }
}
