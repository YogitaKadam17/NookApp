package com.nook.app.domain.repository

import com.nook.app.domain.model.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    fun observeNotes(): Flow<List<Note>>
    suspend fun getNoteById(id: Long): Note?
    suspend fun upsert(note: Note): Long
    suspend fun delete(id: Long)
}
