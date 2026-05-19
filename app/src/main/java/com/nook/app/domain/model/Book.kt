package com.nook.app.domain.model

data class Book(
    val id: Long = 0,
    val title: String,
    val author: String,
    val coverUrl: String,
    val downloadUrl: String,
    val isDownloaded: Boolean = false,
    val localPath: String? = null,
    val readingProgress: Float = 0f,
    val lastReadAt: Long? = null
)
