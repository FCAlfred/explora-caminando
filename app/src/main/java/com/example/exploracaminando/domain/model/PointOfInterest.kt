package com.example.exploracaminando.domain.model

/**
 * Un punto de interés (tienda, puesto, lugar) que el usuario marca manualmente
 * sobre el mapa durante un recorrido, con un nombre personalizado.
 */
data class PointOfInterest(
    val id: String,
    val name: String,
    val latitude: Double,
    val longitude: Double
)
