package com.nook.app.domain.model

data class DiaryEntry(
    val id: Long = 0,
    val type: DiaryEntryType,
    val content: String,
    val createdAt: Long,
    val lastEditedAt: Long
)
