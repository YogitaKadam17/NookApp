package com.nook.app.ui.keeps

import android.os.Build
import androidx.annotation.RequiresApi
import com.nook.app.domain.model.Keep
import com.nook.app.domain.model.KeepKind
import java.net.URI
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object KeepFormatting {

    private val displayDate = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())

    fun normalizeUrl(input: String): String? {
        val trimmed = input.trim()
        if (trimmed.isEmpty()) return null
        return if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            trimmed
        } else {
            "https://$trimmed"
        }
    }

    fun isValidUrl(input: String): Boolean =
        runCatching { URI(normalizeUrl(input) ?: return false).host?.isNotBlank() == true }
            .getOrDefault(false)

    fun extractDomain(url: String?): String =
        runCatching {
            URI(normalizeUrl(url.orEmpty())).host
                ?.removePrefix("www.")
                .orEmpty()
        }.getOrDefault(url.orEmpty())

    fun sourceLabel(keep: Keep): String = when (keep.kind) {
        KeepKind.LINK -> {
            val domain = extractDomain(keep.url)
            val kind = when {
                domain.contains("youtube") || domain.contains("youtu.be") -> "video"
                domain.contains("spotify") -> "audio"
                domain.contains("notion") -> "doc"
                else -> "link"
            }
            "$domain · $kind"
        }
        KeepKind.TEXT -> if (keep.url != null) "note · with link" else "note"
    }

    fun displayTitle(keep: Keep): String {
        val explicit = keep.title?.trim().orEmpty()
        if (explicit.isNotEmpty()) return explicit
        return when (keep.kind) {
            KeepKind.LINK -> {
                val domain = extractDomain(keep.url)
                domain.replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                }.ifBlank { "saved link" }
            }
            KeepKind.TEXT -> firstLine(keep.note).ifBlank { "untitled keep" }
        }
    }

    fun cardInitial(keep: Keep): String {
        return when (keep.kind) {
            KeepKind.LINK -> domainInitial(keep.url)
            KeepKind.TEXT -> {
                val fromTitle = keep.title?.trim()?.firstOrNull()
                if (fromTitle != null) return fromTitle.uppercaseChar().toString()
                val fromBody = keep.note?.trim()?.firstOrNull()
                fromBody?.uppercaseChar()?.toString() ?: "·"
            }
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun formatDateLabel(epochMillis: Long): String {
        val date = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        return when (date) {
            LocalDate.now() -> "today"
            else -> date.format(displayDate).lowercase(Locale.getDefault())
        }
    }

    fun domainInitial(url: String?): String {
        val domain = extractDomain(url)
        return domain.firstOrNull()?.uppercaseChar()?.toString() ?: "K"
    }

    fun canSave(title: String, body: String, url: String): Boolean {
        val trimmedUrl = url.trim()
        val hasUrl = trimmedUrl.isNotEmpty()
        if (hasUrl && !isValidUrl(trimmedUrl)) return false
        return hasUrl || title.trim().isNotEmpty() || body.trim().isNotEmpty()
    }

    fun resolveKind(title: String, body: String, url: String): KeepKind? {
        val trimmedUrl = url.trim()
        val hasValidUrl = trimmedUrl.isNotEmpty() && isValidUrl(trimmedUrl)
        val hasText = title.trim().isNotEmpty() || body.trim().isNotEmpty()
        return when {
            hasValidUrl -> KeepKind.LINK
            hasText -> KeepKind.TEXT
            else -> null
        }
    }

    private fun firstLine(text: String?): String =
        text?.lineSequence()?.firstOrNull()?.trim().orEmpty()
}
