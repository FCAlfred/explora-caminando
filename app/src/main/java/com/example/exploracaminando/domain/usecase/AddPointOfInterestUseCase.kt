package com.example.exploracaminando.domain.usecase

import com.example.exploracaminando.domain.repository.LocationTrackingRepository
import javax.inject.Inject

class AddPointOfInterestUseCase @Inject constructor(
    private val repository: LocationTrackingRepository
) {
    operator fun invoke(name: String, latitude: Double, longitude: Double) =
        repository.addPointOfInterest(name, latitude, longitude)
}
