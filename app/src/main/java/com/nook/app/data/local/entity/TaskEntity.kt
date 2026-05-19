package com.nook.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nook.app.domain.model.TaskSection

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val scheduledTime: String?,
    val scheduledDate: String,
    val section: TaskSection,
    val isCompleted: Boolean
)
