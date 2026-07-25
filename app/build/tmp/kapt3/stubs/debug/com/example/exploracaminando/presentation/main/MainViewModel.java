package com.example.exploracaminando.presentation.main;

import android.content.Context;
import android.content.Intent;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModel;
import com.example.exploracaminando.domain.model.PointOfInterest;
import com.example.exploracaminando.domain.model.TrackingPoint;
import com.example.exploracaminando.domain.model.TrackingState;
import com.example.exploracaminando.domain.repository.LocationTrackingRepository;
import com.example.exploracaminando.domain.usecase.AddPointOfInterestUseCase;
import com.example.exploracaminando.domain.usecase.PauseTrackingUseCase;
import com.example.exploracaminando.domain.usecase.ResumeTrackingUseCase;
import com.example.exploracaminando.domain.usecase.SaveRouteUseCase;
import com.example.exploracaminando.domain.usecase.StartTrackingUseCase;
import com.example.exploracaminando.service.TrackingForegroundService;
import dagger.hilt.android.lifecycle.HiltViewModel;
import dagger.hilt.android.qualifiers.ApplicationContext;
import kotlinx.coroutines.flow.StateFlow;
import javax.inject.Inject;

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
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000x\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0003\n\u0002\u0010\u0006\n\u0002\b\u0006\b\u0007\u0018\u00002\u00020\u0001BA\b\u0007\u0012\b\b\u0001\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u0012\u0006\u0010\u0006\u001a\u00020\u0007\u0012\u0006\u0010\b\u001a\u00020\t\u0012\u0006\u0010\n\u001a\u00020\u000b\u0012\u0006\u0010\f\u001a\u00020\r\u0012\u0006\u0010\u000e\u001a\u00020\u000f\u00a2\u0006\u0002\u0010\u0010J\u000e\u0010\"\u001a\u00020#2\u0006\u0010$\u001a\u00020%J\u001e\u0010&\u001a\u00020#2\u0006\u0010\'\u001a\u00020%2\u0006\u0010(\u001a\u00020)2\u0006\u0010*\u001a\u00020)J\u0006\u0010+\u001a\u00020#J\u0006\u0010,\u001a\u00020#J\b\u0010-\u001a\u00020#H\u0002J\b\u0010.\u001a\u00020#H\u0002R\u000e\u0010\f\u001a\u00020\rX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0019\u0010\u0011\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00130\u0012\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0014\u0010\u0015R\u0017\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00170\u0012\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0015R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001d\u0010\u0019\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00130\u001a0\u0012\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001b\u0010\u0015R\u001d\u0010\u001c\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u001d0\u001a0\u0012\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001e\u0010\u0015R\u000e\u0010\b\u001a\u00020\tX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0017\u0010\u001f\u001a\b\u0012\u0004\u0012\u00020 0\u0012\u00a2\u0006\b\n\u0000\u001a\u0004\b!\u0010\u0015\u00a8\u0006/"}, d2 = {"Lcom/example/exploracaminando/presentation/main/MainViewModel;", "Landroidx/lifecycle/ViewModel;", "appContext", "Landroid/content/Context;", "startTracking", "Lcom/example/exploracaminando/domain/usecase/StartTrackingUseCase;", "pauseTracking", "Lcom/example/exploracaminando/domain/usecase/PauseTrackingUseCase;", "resumeTracking", "Lcom/example/exploracaminando/domain/usecase/ResumeTrackingUseCase;", "saveRoute", "Lcom/example/exploracaminando/domain/usecase/SaveRouteUseCase;", "addPointOfInterest", "Lcom/example/exploracaminando/domain/usecase/AddPointOfInterestUseCase;", "trackingRepository", "Lcom/example/exploracaminando/domain/repository/LocationTrackingRepository;", "(Landroid/content/Context;Lcom/example/exploracaminando/domain/usecase/StartTrackingUseCase;Lcom/example/exploracaminando/domain/usecase/PauseTrackingUseCase;Lcom/example/exploracaminando/domain/usecase/ResumeTrackingUseCase;Lcom/example/exploracaminando/domain/usecase/SaveRouteUseCase;Lcom/example/exploracaminando/domain/usecase/AddPointOfInterestUseCase;Lcom/example/exploracaminando/domain/repository/LocationTrackingRepository;)V", "currentLocation", "Lkotlinx/coroutines/flow/StateFlow;", "Lcom/example/exploracaminando/domain/model/TrackingPoint;", "getCurrentLocation", "()Lkotlinx/coroutines/flow/StateFlow;", "distanceMeters", "", "getDistanceMeters", "points", "", "getPoints", "pointsOfInterest", "Lcom/example/exploracaminando/domain/model/PointOfInterest;", "getPointsOfInterest", "state", "Lcom/example/exploracaminando/domain/model/TrackingState;", "getState", "finishRoute", "", "screenshotUri", "", "onAddPointOfInterest", "name", "latitude", "", "longitude", "onPauseClicked", "onStartClicked", "startForegroundService", "stopForegroundService", "app_debug"})
@dagger.hilt.android.lifecycle.HiltViewModel()
public final class MainViewModel extends androidx.lifecycle.ViewModel {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context appContext = null;
    @org.jetbrains.annotations.NotNull()
    private final com.example.exploracaminando.domain.usecase.StartTrackingUseCase startTracking = null;
    @org.jetbrains.annotations.NotNull()
    private final com.example.exploracaminando.domain.usecase.PauseTrackingUseCase pauseTracking = null;
    @org.jetbrains.annotations.NotNull()
    private final com.example.exploracaminando.domain.usecase.ResumeTrackingUseCase resumeTracking = null;
    @org.jetbrains.annotations.NotNull()
    private final com.example.exploracaminando.domain.usecase.SaveRouteUseCase saveRoute = null;
    @org.jetbrains.annotations.NotNull()
    private final com.example.exploracaminando.domain.usecase.AddPointOfInterestUseCase addPointOfInterest = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.example.exploracaminando.domain.model.TrackingState> state = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.exploracaminando.domain.model.TrackingPoint>> points = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Float> distanceMeters = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.example.exploracaminando.domain.model.TrackingPoint> currentLocation = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.exploracaminando.domain.model.PointOfInterest>> pointsOfInterest = null;
    
    @javax.inject.Inject()
    public MainViewModel(@dagger.hilt.android.qualifiers.ApplicationContext()
    @org.jetbrains.annotations.NotNull()
    android.content.Context appContext, @org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.domain.usecase.StartTrackingUseCase startTracking, @org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.domain.usecase.PauseTrackingUseCase pauseTracking, @org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.domain.usecase.ResumeTrackingUseCase resumeTracking, @org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.domain.usecase.SaveRouteUseCase saveRoute, @org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.domain.usecase.AddPointOfInterestUseCase addPointOfInterest, @org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.domain.repository.LocationTrackingRepository trackingRepository) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.example.exploracaminando.domain.model.TrackingState> getState() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.exploracaminando.domain.model.TrackingPoint>> getPoints() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.lang.Float> getDistanceMeters() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<com.example.exploracaminando.domain.model.TrackingPoint> getCurrentLocation() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.exploracaminando.domain.model.PointOfInterest>> getPointsOfInterest() {
        return null;
    }
    
    /**
     * Botón "Inicio" / "Continuar".
     */
    public final void onStartClicked() {
    }
    
    /**
     * Botón "Detener" (solo la pausa; el "Reiniciar" con captura lo maneja la Activity).
     */
    public final void onPauseClicked() {
    }
    
    /**
     * Llamado por la Activity tras tomar la captura del mapa (paso que
     * necesariamente vive en la View, ya que requiere el GoogleMap).
     */
    public final void finishRoute(@org.jetbrains.annotations.NotNull()
    java.lang.String screenshotUri) {
    }
    
    /**
     * Guarda un nuevo punto de interés con nombre personalizado.
     */
    public final void onAddPointOfInterest(@org.jetbrains.annotations.NotNull()
    java.lang.String name, double latitude, double longitude) {
    }
    
    private final void startForegroundService() {
    }
    
    private final void stopForegroundService() {
    }
}