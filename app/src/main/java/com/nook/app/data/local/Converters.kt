package com.nook.app.data.local

import androidx.room.TypeConverter
import com.nook.app.domain.model.DiaryEntryType
import com.nook.app.domain.model.TaskSection

class Converters {

    @TypeConverter
    fun fromDiaryEntryType(value: DiaryEntryType): String = value.name

    @TypeConverter
    fun toDiaryEntryType(value: String): DiaryEntryType = DiaryEntryType.valueOf(value)

    @TypeConverter
    fun fromTaskSection(value: TaskSection): String = value.name

    @TypeConverter
    fun toTaskSection(value: String): TaskSection = TaskSection.valueOf(value)
}
