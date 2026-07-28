package com.example.exploracaminando.data.repository

import com.example.exploracaminando.data.local.db.Converters
import com.example.exploracaminando.data.local.db.SavedMapDao
import com.example.exploracaminando.data.local.db.SavedMapEntity
import com.example.exploracaminando.domain.model.PointOfInterest
import com.example.exploracaminando.domain.model.SavedMap
import com.example.exploracaminando.domain.model.TrackingPoint
import com.example.exploracaminando.domain.repository.SavedMapRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class SavedMapRepositoryImpl @Inject constructor(
    private val dao: SavedMapDao
) : SavedMapRepository {

    private val converters = Converters()

    override suspend fun saveMap(
        name: String,
        points: List<TrackingPoint>,
        pois: List<PointOfInterest>,
        distanceMeters: Float
    ): Long = dao.insert(
        SavedMapEntity(
            name = name,
            timestamp = System.currentTimeMillis(),
            distanceMeters = distanceMeters,
            routePointsJson = converters.fromTrackingPoints(points),
            poisJson = converters.fromPointsOfInterest(pois)
        )
    )

    override suspend fun updateMap(
        id: Long,
        name: String,
        points: List<TrackingPoint>,
        pois: List<PointOfInterest>,
        distanceMeters: Float
    ) = dao.update(
        SavedMapEntity(
            id = id,
            name = name,
            timestamp = System.currentTimeMillis(),
            distanceMeters = distanceMeters,
            routePointsJson = converters.fromTrackingPoints(points),
            poisJson = converters.fromPointsOfInterest(pois)
        )
    )

    override suspend fun deleteMap(id: Long) = dao.deleteById(id)

    override fun observeMaps(): Flow<List<SavedMap>> =
        dao.getAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getMapById(id: Long): SavedMap? = dao.getById(id)?.toDomain()

    private fun SavedMapEntity.toDomain() = SavedMap(
        id = id,
        name = name,
        timestampMillis = timestamp,
        distanceMeters = distanceMeters,
        routePoints = converters.toTrackingPoints(routePointsJson),
        pointsOfInterest = converters.toPointsOfInterest(poisJson)
    )
}
