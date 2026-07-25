package com.example.exploracaminando.domain.usecase

import com.example.exploracaminando.domain.repository.LocationTrackingRepository
import javax.inject.Inject

class ResumeTrackingUseCase @Inject constructor(
    private val repository: LocationTrackingRepository
) {
    operator fun invoke() = repository.resume()
}
