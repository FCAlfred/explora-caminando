package com.example.exploracaminando.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "routes")
data class RouteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val distanceMeters: Float,
    // URI (content://) de la captura de pantalla guardada en la galería
    val screenshotUri: String
)
