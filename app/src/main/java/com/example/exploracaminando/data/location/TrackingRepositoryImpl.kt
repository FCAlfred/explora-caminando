package com.example.exploracaminando.data.location

import com.example.exploracaminando.domain.model.PointOfInterest
import com.example.exploracaminando.domain.model.TrackingPoint
import com.example.exploracaminando.domain.model.TrackingState
import com.example.exploracaminando.domain.repository.LocationTrackingRepository
import com.example.exploracaminando.domain.util.GeoUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Fuente de verdad en memoria del recorrido en curso.
 *
 * Está anotada @Singleton (scope aplicado en RepositoryModule.bindLocationTrackingRepository)
 * para que Hilt entregue exactamente la misma instancia tanto al ViewModel
 * (inyectada como la interfaz LocationTrackingRepository) como al
 * TrackingForegroundService (inyectada como este tipo concreto, para poder
 * llamar a onLocationUpdate). Así, lo que el Service acumula en segundo
 * plano se refleja automáticamente en la UI sin sincronización manual.
 */
@Singleton
class TrackingRepositoryImpl @Inject constructor() : LocationTrackingRepository {

    private val _state = MutableStateFlow(TrackingState.IDLE)
    override val state: StateFlow<TrackingState> = _state.asStateFlow()

    private val _points = MutableStateFlow<List<TrackingPoint>>(emptyList())
    override val points: StateFlow<List<TrackingPoint>> = _points.asStateFlow()

    private val _distanceMeters = MutableStateFlow(0f)
    override val distanceMeters: StateFlow<Float> = _distanceMeters.asStateFlow()

    private val _currentLocation = MutableStateFlow<TrackingPoint?>(null)
    override val currentLocation: StateFlow<TrackingPoint?> = _currentLocation.asStateFlow()

    private val _pointsOfInterest = MutableStateFlow<List<PointOfInterest>>(emptyList())
    override val pointsOfInterest: StateFlow<List<PointOfInterest>> = _pointsOfInterest.asStateFlow()

    private var lastTrackedPoint: TrackingPoint? = null

    override fun start() {
        lastTrackedPoint = null
        _state.value = TrackingState.TRACKING
    }

    override fun pause() {
        _state.value = TrackingState.PAUSED
    }

    override fun resume() {
        _state.value = TrackingState.TRACKING
    }

    override fun reset() {
        _points.value = emptyList()
        _distanceMeters.value = 0f
        lastTrackedPoint = null
        _pointsOfInterest.value = emptyList()
        _state.value = TrackingState.IDLE
    }

    override fun addPointOfInterest(name: String, latitude: Double, longitude: Double) {
        val poi = PointOfInterest(
            id = UUID.randomUUID().toString(),
            name = name,
            latitude = latitude,
            longitude = longitude
        )
        _pointsOfInterest.value = _pointsOfInterest.value + poi
    }

    override fun removePointOfInterest(id: String) {
        _pointsOfInterest.value = _pointsOfInterest.value.filter { it.id != id }
    }

    override fun preload(points: List<TrackingPoint>, pois: List<PointOfInterest>, distanceMeters: Float) {
        _points.value = points
        _pointsOfInterest.value = pois
        _distanceMeters.value = distanceMeters
    }

    /**
     * Llamado por TrackingForegroundService cada vez que llega una nueva
     * ubicación del GPS, esté la app en primer o segundo plano. Solo
     * acumula distancia y agrega el punto al trazo cuando el estado es
     * TRACKING; si está en PAUSED, solo actualiza la ubicación actual.
     */
    fun onLocationUpdate(point: TrackingPoint) {
        _currentLocation.value = point

        if (_state.value == TrackingState.TRACKING) {
            lastTrackedPoint?.let { previous ->
                _distanceMeters.value += GeoUtils.distanceBetween(previous, point)
            }
            lastTrackedPoint = point
            _points.value = _points.value + point
        }
    }
}
