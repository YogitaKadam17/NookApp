package com.nook.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.nook.app.data.local.dao.DiaryEntryDao
import com.nook.app.data.local.dao.KeepDao
import com.nook.app.data.local.dao.NoteDao
import com.nook.app.data.local.dao.TaskDao
import com.nook.app.data.local.entity.DiaryEntryEntity
import com.nook.app.data.local.entity.KeepEntity
import com.nook.app.data.local.entity.NoteEntity
import com.nook.app.data.local.entity.TaskEntity

@Database(
    entities = [
        DiaryEntryEntity::class,
        TaskEntity::class,
        NoteEntity::class,
        KeepEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class NookDatabase : RoomDatabase() {

    abstract fun diaryEntryDao(): DiaryEntryDao
    abstract fun taskDao(): TaskDao
    abstract fun noteDao(): NoteDao
    abstract fun keepDao(): KeepDao

    companion object {
        const val DATABASE_NAME = "nook.db"
    }
}
