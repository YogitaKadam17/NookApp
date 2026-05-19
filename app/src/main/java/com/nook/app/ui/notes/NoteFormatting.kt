package com.nook.app.ui.notes

import android.os.Build
import androidx.annotation.RequiresApi
import com.nook.app.domain.model.Note
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object NoteFormatting {
    private const val COMPACT_WORD_LIMIT = 20

    @RequiresApi(Build.VERSION_CODES.O)
    private val displayDate = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())

    fun wordCount(note: Note): Int {
        val text = listOfNotNull(note.title, note.content)
            .joinToString(" ")
            .trim()
        if (text.isEmpty()) return 0
        return text.split(Regex("\\s+")).count { it.isNotBlank() }
    }

    fun isCompact(note: Note): Boolean = wordCount(note) < COMPACT_WORD_LIMIT

    fun displayTitle(note: Note): String {
        val explicit = note.title?.trim().orEmpty()
        if (explicit.isNotEmpty()) return explicit
        return note.content.lineSequence()
            .firstOrNull { it.isNotBlank() }
            ?.trim()
            ?.take(48)
            .orEmpty()
            .ifEmpty { "untitled" }
    }

    fun displayBody(note: Note): String {
        val explicitTitle = note.title?.trim().orEmpty()
        val content = note.content.trim()
        if (explicitTitle.isNotEmpty()) return content
        return content.lineSequence()
            .drop(1)
            .joinToString("\n")
            .trim()
    }

    fun useItalicBody(note: Note): Boolean {
        val body = displayBody(note).ifBlank { note.content.trim() }
        return body.startsWith("\"") || body.startsWith("'") || body.startsWith("*")
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun formatDateLabel(epochMillis: Long): String {
        val date = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        val today = LocalDate.now()
        return when (date) {
            today -> "today"
            else -> date.format(displayDate).lowercase(Locale.getDefault())
        }
    }

    fun buildLayoutItems(notes: List<NoteCardUi>): List<NoteLayoutItem> {
        val items = mutableListOf<NoteLayoutItem>()
        val pendingCompact = mutableListOf<NoteCardUi>()

        fun flushCompact() {
            while (pendingCompact.isNotEmpty()) {
                val left = pendingCompact.removeAt(0)
                val right = pendingCompact.removeFirstOrNull()
                items.add(NoteLayoutItem.GridRow(left, right))
            }
        }

        notes.forEach { note ->
            if (note.isCompact) {
                pendingCompact.add(note)
                if (pendingCompact.size == 2) {
                    items.add(
                        NoteLayoutItem.GridRow(
                            left = pendingCompact.removeAt(0),
                            right = pendingCompact.removeAt(0)
                        )
                    )
                }
            } else {
                flushCompact()
                items.add(NoteLayoutItem.Wide(note))
            }
        }
        flushCompact()
        return items
    }
}

sealed class NoteLayoutItem {
    data class Wide(val note: NoteCardUi) : NoteLayoutItem()
    data class GridRow(val left: NoteCardUi, val right: NoteCardUi?) : NoteLayoutItem()
}

data class NoteCardUi(
    val id: Long,
    val title: String,
    val body: String,
    val dateLabel: String,
    val isCompact: Boolean,
    val useItalicBody: Boolean,
    val colors: NoteColorStyle
)
