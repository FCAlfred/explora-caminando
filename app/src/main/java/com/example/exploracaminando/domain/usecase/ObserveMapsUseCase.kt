package com.example.exploracaminando.domain.usecase

import com.example.exploracaminando.domain.repository.SavedMapRepository
import javax.inject.Inject

class ObserveMapsUseCase @Inject constructor(private val repository: SavedMapRepository) {
    operator fun invoke() = repository.observeMaps()
}
