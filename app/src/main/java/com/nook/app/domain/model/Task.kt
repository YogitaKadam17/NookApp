package com.nook.app.domain.model

data class Task(
    val id: Long = 0,
    val title: String,
    val scheduledTime: String? = null,
    val scheduledDate: String,
    val section: TaskSection,
    val isCompleted: Boolean = false
)
