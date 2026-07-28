package com.example.exploracaminando.domain.usecase

import com.example.exploracaminando.domain.repository.RouteHistoryRepository
import javax.inject.Inject

class DeleteRouteUseCase @Inject constructor(
    private val repository: RouteHistoryRepository
) {
    suspend operator fun invoke(id: Long) = repository.deleteRoute(id)
}
