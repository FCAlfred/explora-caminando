package com.example.exploracaminando.domain.usecase

import com.example.exploracaminando.domain.model.SavedRoute
import com.example.exploracaminando.domain.repository.RouteHistoryRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveRouteHistoryUseCase @Inject constructor(
    private val repository: RouteHistoryRepository
) {
    operator fun invoke(): Flow<List<SavedRoute>> = repository.observeRoutes()
}
