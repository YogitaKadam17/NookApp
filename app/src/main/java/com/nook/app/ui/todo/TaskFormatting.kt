package com.nook.app.ui.todo

import android.os.Build
import androidx.annotation.RequiresApi
import com.nook.app.domain.model.TaskSection
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object TaskFormatting {
    @RequiresApi(Build.VERSION_CODES.O)
    private val isoDate = DateTimeFormatter.ISO_LOCAL_DATE
    @RequiresApi(Build.VERSION_CODES.O)
    private val storageTime = DateTimeFormatter.ofPattern("HH:mm")
    @RequiresApi(Build.VERSION_CODES.O)
    private val displayTime = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    @RequiresApi(Build.VERSION_CODES.O)
    private val displayDate = DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())
    @RequiresApi(Build.VERSION_CODES.O)
    private val dayAbbrev = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())

    @RequiresApi(Build.VERSION_CODES.O)
    fun dateKey(date: LocalDate): String = date.format(isoDate)

    @RequiresApi(Build.VERSION_CODES.O)
    fun parseDateKey(key: String): LocalDate = LocalDate.parse(key, isoDate)

    @RequiresApi(Build.VERSION_CODES.O)
    fun formatHeaderDate(date: LocalDate): String =
        date.format(displayDate).lowercase(Locale.getDefault())

    @RequiresApi(Build.VERSION_CODES.O)
    fun formatDayNumber(date: LocalDate): String = date.dayOfMonth.toString()

    @RequiresApi(Build.VERSION_CODES.O)
    fun formatDayLabel(date: LocalDate, isToday: Boolean): String =
        if (isToday) {
            "today"
        } else {
            date.format(dayAbbrev).lowercase(Locale.getDefault())
        }

    @RequiresApi(Build.VERSION_CODES.O)
    fun formatTimeForDisplay(storedTime: String?): String? {
        if (storedTime.isNullOrBlank()) return null
        return runCatching {
            LocalTime.parse(storedTime, storageTime)
                .format(displayTime)
                .lowercase(Locale.getDefault())
        }.getOrNull()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun parseTimeInput(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null

        val patterns = listOf(
            DateTimeFormatter.ofPattern("h:mm a", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("h:mma", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("H:mm"),
            storageTime
        )

        for (pattern in patterns) {
            val parsed = runCatching { LocalTime.parse(trimmed.lowercase(Locale.getDefault()), pattern) }
                .getOrNull()
            if (parsed != null) return parsed.format(storageTime)
        }
        return null
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun sectionFromTime(time: LocalTime?): TaskSection = when (time?.hour) {
        in 5..11 -> TaskSection.MORNING
        in 12..16 -> TaskSection.AFTERNOON
        in 17..23, in 0..4 -> TaskSection.EVENING
        null -> TaskSection.NONE
        else -> {}
    } as TaskSection

    fun sectionLabel(section: TaskSection): String? = when (section) {
        TaskSection.MORNING -> "morning"
        TaskSection.AFTERNOON -> "afternoon"
        TaskSection.EVENING -> "evening"
        TaskSection.NONE -> null
    }
}
