package com.example.exploracaminando.domain.usecase

import com.example.exploracaminando.domain.repository.LocationTrackingRepository
import com.example.exploracaminando.domain.repository.RouteHistoryRepository
import javax.inject.Inject

/**
 * Se ejecuta al presionar "Reiniciar": guarda el recorrido (distancia + captura)
 * en el historial y luego limpia el estado de rastreo actual (mapa, distancia, etc.)
 */
class SaveRouteUseCase @Inject constructor(
    private val trackingRepository: LocationTrackingRepository,
    private val historyRepository: RouteHistoryRepository
) {
    suspend operator fun invoke(distanceMeters: Float, screenshotUri: String) {
        historyRepository.saveRoute(distanceMeters, screenshotUri)
        trackingRepository.reset()
    }
}
