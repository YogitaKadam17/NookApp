package com.nook.app.data.repository

import com.nook.app.data.local.dao.TaskDao
import com.nook.app.data.local.entity.TaskEntity
import com.nook.app.domain.model.Task
import com.nook.app.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao
) : TaskRepository {

    override fun observeTasks(): Flow<List<Task>> =
        taskDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getTaskById(id: Long): Task? =
        taskDao.getById(id)?.toDomain()

    override suspend fun upsert(task: Task): Long {
        val entity = task.toEntity()
        return if (entity.id == 0L) {
            taskDao.insert(entity)
        } else {
            taskDao.update(entity)
            entity.id
        }
    }

    override suspend fun delete(id: Long) {
        taskDao.getById(id)?.let { taskDao.delete(it) }
    }

    private fun TaskEntity.toDomain() = Task(
        id = id,
        title = title,
        scheduledTime = scheduledTime,
        scheduledDate = scheduledDate,
        section = section,
        isCompleted = isCompleted
    )

    private fun Task.toEntity() = TaskEntity(
        id = id,
        title = title,
        scheduledTime = scheduledTime,
        scheduledDate = scheduledDate,
        section = section,
        isCompleted = isCompleted
    )
}
