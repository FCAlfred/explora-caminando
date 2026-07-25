package com.example.exploracaminando.domain.model

/**
 * Recorrido finalizado y guardado en el historial local.
 */
data class SavedRoute(
    val id: Long,
    val timestampMillis: Long,
    val distanceMeters: Float,
    val screenshotUri: String
)
