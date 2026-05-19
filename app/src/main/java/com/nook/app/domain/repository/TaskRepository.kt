package com.nook.app.domain.repository

import com.nook.app.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeTasks(): Flow<List<Task>>
    suspend fun getTaskById(id: Long): Task?
    suspend fun upsert(task: Task): Long
    suspend fun delete(id: Long)
}
