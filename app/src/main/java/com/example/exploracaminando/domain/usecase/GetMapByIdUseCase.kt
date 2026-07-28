package com.example.exploracaminando.domain.usecase

import com.example.exploracaminando.domain.repository.SavedMapRepository
import javax.inject.Inject

class GetMapByIdUseCase @Inject constructor(private val repository: SavedMapRepository) {
    suspend operator fun invoke(id: Long) = repository.getMapById(id)
}
