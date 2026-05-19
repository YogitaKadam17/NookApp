package com.nook.app.data.repository

import com.nook.app.data.local.dao.DiaryEntryDao
import com.nook.app.data.local.entity.DiaryEntryEntity
import com.nook.app.domain.model.DiaryEntry
import com.nook.app.domain.repository.DiaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiaryRepositoryImpl @Inject constructor(
    private val diaryEntryDao: DiaryEntryDao
) : DiaryRepository {

    override fun observeEntries(): Flow<List<DiaryEntry>> =
        diaryEntryDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getEntryById(id: Long): DiaryEntry? =
        diaryEntryDao.getById(id)?.toDomain()

    override suspend fun upsert(entry: DiaryEntry): Long {
        val entity = entry.toEntity()
        return if (entity.id == 0L) {
            diaryEntryDao.insert(entity)
        } else {
            diaryEntryDao.update(entity)
            entity.id
        }
    }

    override suspend fun delete(id: Long) {
        diaryEntryDao.getById(id)?.let { diaryEntryDao.delete(it) }
    }

    private fun DiaryEntryEntity.toDomain() = DiaryEntry(
        id = id,
        type = type,
        content = content,
        createdAt = createdAt,
        lastEditedAt = lastEditedAt
    )

    private fun DiaryEntry.toEntity() = DiaryEntryEntity(
        id = id,
        type = type,
        content = content,
        createdAt = createdAt,
        lastEditedAt = lastEditedAt
    )
}
