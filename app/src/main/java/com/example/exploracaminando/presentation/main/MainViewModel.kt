package com.example.exploracaminando.presentation.main

import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.exploracaminando.domain.model.PointOfInterest
import com.example.exploracaminando.domain.model.TrackingPoint
import com.example.exploracaminando.domain.model.TrackingState
import com.example.exploracaminando.domain.repository.LocationTrackingRepository
import com.example.exploracaminando.domain.usecase.AddPointOfInterestUseCase
import com.example.exploracaminando.domain.usecase.GetMapByIdUseCase
import com.example.exploracaminando.domain.usecase.PauseTrackingUseCase
import com.example.exploracaminando.domain.usecase.RemovePointOfInterestUseCase
import com.example.exploracaminando.domain.usecase.ResumeTrackingUseCase
import com.example.exploracaminando.domain.usecase.SaveMapUseCase
import com.example.exploracaminando.domain.usecase.SaveRouteUseCase
import com.example.exploracaminando.domain.usecase.StartTrackingUseCase
import com.example.exploracaminando.service.TrackingForegroundService
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel de la pantalla principal (MVVM).
 *
 * No conoce nada de GoogleMap, permisos ni vistas: solo expone estado
 * observable (StateFlow) derivado del repositorio de rastreo, y traduce
 * las acciones del usuario en llamadas a casos de uso. También es
 * responsable de arrancar/detener el TrackingForegroundService, que es lo
 * que garantiza que el trazo siga aunque la app pase a segundo plano.
 *
 * @HiltViewModel + @Inject constructor: Hilt genera automáticamente la
 * Factory necesaria para `by viewModels()` en MainActivity, ya no hace
 * falta MainViewModelFactory.
 */
@HiltViewModel
class MainViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val startTracking: StartTrackingUseCase,
    private val pauseTracking: PauseTrackingUseCase,
    private val resumeTracking: ResumeTrackingUseCase,
    private val saveRoute: SaveRouteUseCase,
    private val saveMap: SaveMapUseCase,
    private val getMapById: GetMapByIdUseCase,
    private val addPointOfInterest: AddPointOfInterestUseCase,
    private val removePointOfInterest: RemovePointOfInterestUseCase,
    private val trackingRepository: LocationTrackingRepository
) : ViewModel() {

    val state: StateFlow<TrackingState> = trackingRepository.state
    val points: StateFlow<List<TrackingPoint>> = trackingRepository.points
    val distanceMeters: StateFlow<Float> = trackingRepository.distanceMeters
    val currentLocation: StateFlow<TrackingPoint?> = trackingRepository.currentLocation
    val pointsOfInterest: StateFlow<List<PointOfInterest>> = trackingRepository.pointsOfInterest

    var loadedMapId: Long? = null
        private set
    var loadedMapName: String? = null
        private set

    /** Botón "Inicio" / "Continuar". */
    fun onStartClicked() {
        when (state.value) {
            TrackingState.IDLE -> {
                startTracking()
                startForegroundService()
            }
            TrackingState.PAUSED -> resumeTracking()
            TrackingState.TRACKING -> Unit
        }
    }

    /** Botón "Detener" (solo la pausa; el "Reiniciar" con captura lo maneja la Activity). */
    fun onPauseClicked() {
        if (state.value == TrackingState.TRACKING) pauseTracking()
    }

    /**
     * Llamado por la Activity tras tomar la captura del mapa (paso que
     * necesariamente vive en la View, ya que requiere el GoogleMap).
     */
    fun finishRoute(screenshotUri: String, mapName: String) {
        val capturedMapId = loadedMapId
        val capturedPoints = points.value
        val capturedPois = pointsOfInterest.value
        val capturedDistance = distanceMeters.value
        loadedMapId = null
        loadedMapName = null
        viewModelScope.launch {
            saveRoute(capturedDistance, screenshotUri)
            saveMap(mapName, capturedPoints, capturedPois, capturedDistance, capturedMapId)
            stopForegroundService()
        }
    }

    /** Precarga un mapa guardado en el repositorio de rastreo para continuarlo. */
    fun preloadMap(mapId: Long) {
        viewModelScope.launch {
            val savedMap = getMapById(mapId) ?: return@launch
            loadedMapId = mapId
            loadedMapName = savedMap.name
            trackingRepository.preload(savedMap.routePoints, savedMap.pointsOfInterest, savedMap.distanceMeters)
        }
    }

    /** Guarda un nuevo punto de interés con nombre personalizado. */
    fun onAddPointOfInterest(name: String, latitude: Double, longitude: Double) {
        addPointOfInterest(name, latitude, longitude)
    }

    /** Elimina un punto de interés del recorrido actual. */
    fun onRemovePointOfInterest(id: String) {
        removePointOfInterest(id)
    }

    private fun startForegroundService() {
        val intent = Intent(appContext, TrackingForegroundService::class.java)
            .setAction(TrackingForegroundService.ACTION_START)
        ContextCompat.startForegroundService(appContext, intent)
    }

    private fun stopForegroundService() {
        val intent = Intent(appContext, TrackingForegroundService::class.java)
            .setAction(TrackingForegroundService.ACTION_STOP)
        appContext.startService(intent)
    }
}
