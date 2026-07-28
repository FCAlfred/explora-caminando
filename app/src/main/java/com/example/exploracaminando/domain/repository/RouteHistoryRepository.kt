package com.example.exploracaminando.domain.repository

import com.example.exploracaminando.domain.model.SavedRoute
import kotlinx.coroutines.flow.Flow

/**
 * Persistencia del historial de recorridos finalizados.
 */
interface RouteHistoryRepository {

    suspend fun saveRoute(distanceMeters: Float, screenshotUri: String): Long

    suspend fun deleteRoute(id: Long)

    fun observeRoutes(): Flow<List<SavedRoute>>
}
