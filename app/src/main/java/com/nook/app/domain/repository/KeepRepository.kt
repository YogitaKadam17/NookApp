package com.nook.app.domain.repository

import com.nook.app.domain.model.Keep
import kotlinx.coroutines.flow.Flow

interface KeepRepository {
    fun observeKeeps(): Flow<List<Keep>>
    suspend fun getKeepById(id: Long): Keep?
    suspend fun upsert(keep: Keep): Long
    suspend fun delete(id: Long)
}
