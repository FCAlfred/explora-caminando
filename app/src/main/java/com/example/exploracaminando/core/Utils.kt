package com.example.exploracaminando.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Utils {

    /**
     * Formatea una distancia en metros como "123 m" si es menor a 1 km,
     * o como "1.23 km" si es mayor o igual a 1 km.
     */
    fun formatDistance(meters: Float): String {
        return if (meters < 1000f) {
            "${meters.toInt()} m"
        } else {
            String.format(Locale.getDefault(), "%.2f km", meters / 1000f)
        }
    }

    fun formatDate(timestampMillis: Long): String {
        val sdf = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault())
        return sdf.format(Date(timestampMillis))
    }
}
