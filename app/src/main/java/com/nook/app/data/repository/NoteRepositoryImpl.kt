package com.nook.app.data.repository

import com.nook.app.data.local.dao.NoteDao
import com.nook.app.data.local.entity.NoteEntity
import com.nook.app.domain.model.Note
import com.nook.app.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteRepositoryImpl @Inject constructor(
    private val noteDao: NoteDao
) : NoteRepository {

    override fun observeNotes(): Flow<List<Note>> =
        noteDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getNoteById(id: Long): Note? =
        noteDao.getById(id)?.toDomain()

    override suspend fun upsert(note: Note): Long {
        val entity = note.toEntity()
        return if (entity.id == 0L) {
            noteDao.insert(entity)
        } else {
            noteDao.update(entity)
            entity.id
        }
    }

    override suspend fun delete(id: Long) {
        noteDao.getById(id)?.let { noteDao.delete(it) }
    }

    private fun NoteEntity.toDomain() = Note(
        id = id,
        title = title,
        content = content,
        colorIndex = colorIndex,
        createdAt = createdAt,
        lastEditedAt = lastEditedAt
    )

    private fun Note.toEntity() = NoteEntity(
        id = id,
        title = title,
        content = content,
        colorIndex = colorIndex,
        createdAt = createdAt,
        lastEditedAt = lastEditedAt
    )
}
