package com.nook.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nook.app.domain.model.DiaryEntryType

@Entity(tableName = "diary_entries")
data class DiaryEntryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: DiaryEntryType,
    val content: String,
    val createdAt: Long,
    val lastEditedAt: Long
)
