package com.example.exploracaminando.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RouteDao {

    @Insert
    suspend fun insert(route: RouteEntity): Long

    @Query("SELECT * FROM routes ORDER BY timestamp DESC")
    fun getAll(): Flow<List<RouteEntity>>

    @Query("DELETE FROM routes WHERE id = :id")
    suspend fun deleteById(id: Long)
}
