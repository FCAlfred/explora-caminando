package com.example.exploracaminando.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_maps")
data class SavedMapEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val timestamp: Long,
    val distanceMeters: Float,
    val routePointsJson: String,
    val poisJson: String
)
