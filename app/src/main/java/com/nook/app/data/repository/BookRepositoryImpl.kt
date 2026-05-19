package com.nook.app.data.repository

import com.nook.app.data.local.dao.BookDao
import com.nook.app.data.local.entity.BookEntity
import com.nook.app.domain.model.Book
import com.nook.app.domain.repository.BookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepositoryImpl @Inject constructor(
    private val bookDao: BookDao
) : BookRepository {

    override fun observeBooks(): Flow<List<Book>> =
        bookDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getBookById(id: Long): Book? =
        bookDao.getById(id)?.toDomain()

    override suspend fun upsert(book: Book): Long {
        val entity = book.toEntity()
        return if (entity.id == 0L) {
            bookDao.insert(entity)
        } else {
            bookDao.update(entity)
            entity.id
        }
    }

    override suspend fun delete(id: Long) {
        bookDao.getById(id)?.let { bookDao.delete(it) }
    }

    private fun BookEntity.toDomain() = Book(
        id = id,
        title = title,
        author = author,
        coverUrl = coverUrl,
        downloadUrl = downloadUrl,
        isDownloaded = isDownloaded,
        localPath = localPath,
        readingProgress = readingProgress,
        lastReadAt = lastReadAt
    )

    private fun Book.toEntity() = BookEntity(
        id = id,
        title = title,
        author = author,
        coverUrl = coverUrl,
        downloadUrl = downloadUrl,
        isDownloaded = isDownloaded,
        localPath = localPath,
        readingProgress = readingProgress,
        lastReadAt = lastReadAt
    )
}
