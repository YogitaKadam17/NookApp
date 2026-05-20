package com.nook.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "keeps")
data class KeepEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val kind: String,
    val url: String?,
    val title: String?,
    val note: String?,
    val colorIndex: Int,
    val isRead: Boolean,
    val createdAt: Long,
    val lastOpenedAt: Long?
)
