package com.example.exploracaminando.data.repository

import com.example.exploracaminando.data.local.db.RouteDao
import com.example.exploracaminando.data.local.db.RouteEntity
import com.example.exploracaminando.data.local.mapper.toDomain
import com.example.exploracaminando.domain.model.SavedRoute
import com.example.exploracaminando.domain.repository.RouteHistoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class RouteHistoryRepositoryImpl @Inject constructor(
    private val dao: RouteDao
) : RouteHistoryRepository {

    override suspend fun saveRoute(distanceMeters: Float, screenshotUri: String): Long {
        return dao.insert(
            RouteEntity(
                timestamp = System.currentTimeMillis(),
                distanceMeters = distanceMeters,
                screenshotUri = screenshotUri
            )
        )
    }

    override suspend fun deleteRoute(id: Long) = dao.deleteById(id)

    override fun observeRoutes(): Flow<List<SavedRoute>> =
        dao.getAll().map { entities -> entities.map { it.toDomain() } }
}
