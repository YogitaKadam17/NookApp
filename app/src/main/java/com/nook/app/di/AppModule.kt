package com.nook.app.di

import android.content.Context
import androidx.room.Room
import com.nook.app.data.local.NookDatabase
import com.nook.app.data.local.dao.BookDao
import com.nook.app.data.local.dao.DiaryEntryDao
import com.nook.app.data.local.dao.NoteDao
import com.nook.app.data.local.dao.TaskDao
import com.nook.app.data.remote.api.GutendexApi
import com.nook.app.data.remote.api.OpenLibraryApi
import com.nook.app.data.repository.BookRepositoryImpl
import com.nook.app.data.repository.DiaryRepositoryImpl
import com.nook.app.data.repository.NoteRepositoryImpl
import com.nook.app.data.repository.TaskRepositoryImpl
import com.nook.app.domain.repository.BookRepository
import com.nook.app.domain.repository.DiaryRepository
import com.nook.app.domain.repository.NoteRepository
import com.nook.app.domain.repository.TaskRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    private const val GUTENDEX_BASE_URL = "https://gutendex.com/"
    private const val OPEN_LIBRARY_BASE_URL = "https://covers.openlibrary.org/"

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BASIC
                }
            )
            .build()

    @Provides
    @Singleton
    @Named("gutendex")
    fun provideGutendexRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(GUTENDEX_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    @Named("openLibrary")
    fun provideOpenLibraryRetrofit(okHttpClient: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(OPEN_LIBRARY_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    @Provides
    @Singleton
    fun provideGutendexApi(@Named("gutendex") retrofit: Retrofit): GutendexApi =
        retrofit.create(GutendexApi::class.java)

    @Provides
    @Singleton
    fun provideOpenLibraryApi(@Named("openLibrary") retrofit: Retrofit): OpenLibraryApi =
        retrofit.create(OpenLibraryApi::class.java)

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NookDatabase =
        Room.databaseBuilder(
            context,
            NookDatabase::class.java,
            NookDatabase.DATABASE_NAME
        ).build()

    @Provides
    fun provideDiaryEntryDao(database: NookDatabase): DiaryEntryDao = database.diaryEntryDao()

    @Provides
    fun provideTaskDao(database: NookDatabase): TaskDao = database.taskDao()

    @Provides
    fun provideNoteDao(database: NookDatabase): NoteDao = database.noteDao()

    @Provides
    fun provideBookDao(database: NookDatabase): BookDao = database.bookDao()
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
    abstract fun bindBookRepository(impl: BookRepositoryImpl): BookRepository
}
