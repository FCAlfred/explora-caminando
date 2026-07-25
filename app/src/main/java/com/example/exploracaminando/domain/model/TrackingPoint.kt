package com.example.exploracaminando.domain.model

/**
 * Punto geográfico capturado durante un recorrido.
 * Modelo puro de dominio: no depende de ninguna clase de Android
 * (ni de Location, ni de LatLng de Google Maps).
 */
data class TrackingPoint(
    val latitude: Double,
    val longitude: Double,
    val timestampMillis: Long
)
