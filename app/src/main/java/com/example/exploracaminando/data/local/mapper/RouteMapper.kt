package com.example.exploracaminando.data.local.mapper

import com.example.exploracaminando.data.local.db.RouteEntity
import com.example.exploracaminando.domain.model.SavedRoute

fun RouteEntity.toDomain(): SavedRoute = SavedRoute(
    id = id,
    timestampMillis = timestamp,
    distanceMeters = distanceMeters,
    screenshotUri = screenshotUri
)
