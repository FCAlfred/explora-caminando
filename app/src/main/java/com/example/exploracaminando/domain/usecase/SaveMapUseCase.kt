package com.example.exploracaminando.domain.usecase

import com.example.exploracaminando.domain.model.PointOfInterest
import com.example.exploracaminando.domain.model.TrackingPoint
import com.example.exploracaminando.domain.repository.SavedMapRepository
import javax.inject.Inject

class SaveMapUseCase @Inject constructor(
    private val repository: SavedMapRepository
) {
    suspend operator fun invoke(
        name: String,
        points: List<TrackingPoint>,
        pois: List<PointOfInterest>,
        distanceMeters: Float,
        existingId: Long?
    ) {
        if (existingId != null) {
            repository.updateMap(existingId, name, points, pois, distanceMeters)
        } else {
            repository.saveMap(name, points, pois, distanceMeters)
        }
    }
}
