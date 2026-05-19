package com.nook.app.domain.repository

import com.nook.app.domain.model.DiaryEntry
import kotlinx.coroutines.flow.Flow

interface DiaryRepository {
    fun observeEntries(): Flow<List<DiaryEntry>>
    suspend fun getEntryById(id: Long): DiaryEntry?
    suspend fun upsert(entry: DiaryEntry): Long
    suspend fun delete(id: Long)
}
