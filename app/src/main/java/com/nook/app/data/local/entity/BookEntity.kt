package com.nook.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val author: String,
    val coverUrl: String,
    val downloadUrl: String,
    val isDownloaded: Boolean,
    val localPath: String?,
    val readingProgress: Float,
    val lastReadAt: Long?
)
