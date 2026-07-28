package com.example.exploracaminando.domain.usecase

import com.example.exploracaminando.domain.repository.LocationTrackingRepository
import javax.inject.Inject

class RemovePointOfInterestUseCase @Inject constructor(
    private val repository: LocationTrackingRepository
) {
    operator fun invoke(id: String) = repository.removePointOfInterest(id)
}
