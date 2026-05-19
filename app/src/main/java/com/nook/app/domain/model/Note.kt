package com.nook.app.domain.model

data class Note(
    val id: Long = 0,
    val title: String? = null,
    val content: String,
    val colorIndex: Int,
    val createdAt: Long,
    val lastEditedAt: Long
)
