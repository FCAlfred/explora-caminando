package com.example.exploracaminando.domain.repository

import com.example.exploracaminando.domain.model.PointOfInterest
import com.example.exploracaminando.domain.model.SavedMap
import com.example.exploracaminando.domain.model.TrackingPoint
import kotlinx.coroutines.flow.Flow

interface SavedMapRepository {
    suspend fun saveMap(
        name: String,
        points: List<TrackingPoint>,
        pois: List<PointOfInterest>,
        distanceMeters: Float
    ): Long

    suspend fun updateMap(
        id: Long,
        name: String,
        points: List<TrackingPoint>,
        pois: List<PointOfInterest>,
        distanceMeters: Float
    )

    suspend fun deleteMap(id: Long)

    fun observeMaps(): Flow<List<SavedMap>>

    suspend fun getMapById(id: Long): SavedMap?
}
