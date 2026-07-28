package com.example.exploracaminando.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedMapDao {

    @Insert
    suspend fun insert(map: SavedMapEntity): Long

    @Update
    suspend fun update(map: SavedMapEntity)

    @Query("SELECT * FROM saved_maps ORDER BY timestamp DESC")
    fun getAll(): Flow<List<SavedMapEntity>>

    @Query("SELECT * FROM saved_maps WHERE id = :id")
    suspend fun getById(id: Long): SavedMapEntity?

    @Query("DELETE FROM saved_maps WHERE id = :id")
    suspend fun deleteById(id: Long)
}
