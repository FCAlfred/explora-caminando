package com.example.exploracaminando.domain.util

import com.example.exploracaminando.domain.model.TrackingPoint
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Cálculo de distancia geográfica sin depender de android.location.Location,
 * para que el dominio se mantenga independiente del framework de Android.
 */
object GeoUtils {

    private const val EARTH_RADIUS_METERS = 6_371_000.0

    /** Distancia en metros entre dos puntos, usando la fórmula de Haversine. */
    fun distanceBetween(a: TrackingPoint, b: TrackingPoint): Float {
        val lat1 = Math.toRadians(a.latitude)
        val lat2 = Math.toRadians(b.latitude)
        val deltaLat = Math.toRadians(b.latitude - a.latitude)
        val deltaLng = Math.toRadians(b.longitude - a.longitude)

        val h = sin(deltaLat / 2).let { it * it } +
            cos(lat1) * cos(lat2) * sin(deltaLng / 2).let { it * it }
        val c = 2 * atan2(sqrt(h), sqrt(1 - h))

        return (EARTH_RADIUS_METERS * c).toFloat()
    }
}
