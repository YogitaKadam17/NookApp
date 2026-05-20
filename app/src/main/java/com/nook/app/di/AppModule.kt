package com.nook.app.di

import android.content.Context
import androidx.room.Room
import com.nook.app.data.local.NookDatabase
import com.nook.app.data.local.NookMigrations
import com.nook.app.data.local.dao.DiaryEntryDao
import com.nook.app.data.local.dao.KeepDao
import com.nook.app.data.local.dao.NoteDao
import com.nook.app.data.local.dao.TaskDao
import com.nook.app.data.repository.DiaryRepositoryImpl
import com.nook.app.data.repository.KeepRepositoryImpl
import com.nook.app.data.repository.NoteRepositoryImpl
import com.nook.app.data.repository.TaskRepositoryImpl
import com.nook.app.domain.repository.DiaryRepository
import com.nook.app.domain.repository.KeepRepository
import com.nook.app.domain.repository.NoteRepository
import com.nook.app.domain.repository.TaskRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NookDatabase =
        Room.databaseBuilder(
            context,
            NookDatabase::class.java,
            NookDatabase.DATABASE_NAME
        )
            .addMigrations(*NookMigrations.ALL)
            .build()

    @Provides
    fun provideDiaryEntryDao(database: NookDatabase): DiaryEntryDao = database.diaryEntryDao()

    @Provides
    fun provideTaskDao(database: NookDatabase): TaskDao = database.taskDao()

    @Provides
    fun provideNoteDao(database: NookDatabase): NoteDao = database.noteDao()

    @Provides
    fun provideKeepDao(database: NookDatabase): KeepDao = database.keepDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindDiaryRepository(impl: DiaryRepositoryImpl): DiaryRepository

    @Binds
    @Singleton
    abstract fun bindTaskRepository(impl: TaskRepositoryImpl): TaskRepository

    @Binds
    @Singleton
    abstract fun bindNoteRepository(impl: NoteRepositoryImpl): NoteRepository

    @Binds
    @Singleton
    abstract fun bindKeepRepository(impl: KeepRepositoryImpl): KeepRepository
}
