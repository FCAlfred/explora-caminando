package com.example.exploracaminando.domain.repository

import com.example.exploracaminando.domain.model.PointOfInterest
import com.example.exploracaminando.domain.model.TrackingPoint
import com.example.exploracaminando.domain.model.TrackingState
import kotlinx.coroutines.flow.StateFlow

/**
 * Fuente de verdad del recorrido que se está realizando en este momento.
 * La implementación vive en la capa data y es alimentada por el
 * TrackingForegroundService, por lo que sigue actualizándose aunque
 * la app esté en segundo plano.
 */
interface LocationTrackingRepository {
    val state: StateFlow<TrackingState>
    val points: StateFlow<List<TrackingPoint>>
    val distanceMeters: StateFlow<Float>
    val currentLocation: StateFlow<TrackingPoint?>
    val pointsOfInterest: StateFlow<List<PointOfInterest>>

    /** Inicia un nuevo recorrido (primer "Inicio"). */
    fun start()

    /** Pausa el pintado del camino ("Detener"), la ubicación en vivo sigue activa. */
    fun pause()

    /** Reanuda el pintado del camino ("Continuar"). */
    fun resume()

    /** Limpia el recorrido actual y vuelve a IDLE ("Reiniciar", tras guardarlo). */
    fun reset()

    /** Agrega un punto de interés con nombre personalizado en la ubicación indicada. */
    fun addPointOfInterest(name: String, latitude: Double, longitude: Double)

    /** Elimina un punto de interés del recorrido actual por su id. */
    fun removePointOfInterest(id: String)

    /** Precarga un recorrido guardado (puntos, POIs y distancia) en memoria. */
    fun preload(points: List<TrackingPoint>, pois: List<PointOfInterest>, distanceMeters: Float)
}
