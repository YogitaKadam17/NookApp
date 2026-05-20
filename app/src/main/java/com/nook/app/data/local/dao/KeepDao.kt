package com.nook.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nook.app.data.local.entity.KeepEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KeepDao {

    @Query("SELECT * FROM keeps ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<KeepEntity>>

    @Query("SELECT * FROM keeps WHERE id = :id")
    suspend fun getById(id: Long): KeepEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: KeepEntity): Long

    @Update
    suspend fun update(entity: KeepEntity)

    @Delete
    suspend fun delete(entity: KeepEntity)
}
