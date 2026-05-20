package com.nook.app.data.repository

import com.nook.app.data.local.dao.KeepDao
import com.nook.app.data.local.entity.KeepEntity
import com.nook.app.domain.model.Keep
import com.nook.app.domain.model.KeepKind
import com.nook.app.domain.repository.KeepRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KeepRepositoryImpl @Inject constructor(
    private val keepDao: KeepDao
) : KeepRepository {

    override fun observeKeeps(): Flow<List<Keep>> =
        keepDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getKeepById(id: Long): Keep? =
        keepDao.getById(id)?.toDomain()

    override suspend fun upsert(keep: Keep): Long {
        val entity = keep.toEntity()
        return if (entity.id == 0L) {
            keepDao.insert(entity)
        } else {
            keepDao.update(entity)
            entity.id
        }
    }

    override suspend fun delete(id: Long) {
        keepDao.getById(id)?.let { keepDao.delete(it) }
    }

    private fun KeepEntity.toDomain() = Keep(
        id = id,
        kind = runCatching { KeepKind.valueOf(kind) }.getOrDefault(KeepKind.LINK),
        url = url,
        title = title,
        note = note,
        colorIndex = colorIndex,
        isRead = isRead,
        createdAt = createdAt,
        lastOpenedAt = lastOpenedAt
    )

    private fun Keep.toEntity() = KeepEntity(
        id = id,
        kind = kind.name,
        url = url,
        title = title,
        note = note,
        colorIndex = colorIndex,
        isRead = isRead,
        createdAt = createdAt,
        lastOpenedAt = lastOpenedAt
    )
}
