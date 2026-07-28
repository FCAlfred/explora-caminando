package com.example.exploracaminando.domain.model

data class SavedMap(
    val id: Long,
    val name: String,
    val timestampMillis: Long,
    val distanceMeters: Float,
    val routePoints: List<TrackingPoint>,
    val pointsOfInterest: List<PointOfInterest>
)
