package com.nook.app.domain.repository

import com.nook.app.domain.model.Book
import kotlinx.coroutines.flow.Flow

interface BookRepository {
    fun observeBooks(): Flow<List<Book>>
    suspend fun getBookById(id: Long): Book?
    suspend fun upsert(book: Book): Long
    suspend fun delete(id: Long)
}
