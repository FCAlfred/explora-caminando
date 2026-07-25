package com.example.exploracaminando.data.location;

import com.example.exploracaminando.domain.model.PointOfInterest;
import com.example.exploracaminando.domain.model.TrackingPoint;
import com.example.exploracaminando.domain.model.TrackingState;
import com.example.exploracaminando.domain.repository.LocationTrackingRepository;
import com.example.exploracaminando.domain.util.GeoUtils;
import kotlinx.coroutines.flow.StateFlow;
import java.util.UUID;
import javax.inject.Inject;
import javax.inject.Singleton;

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
@javax.inject.Singleton()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010 \n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0006\n\u0002\b\b\b\u0007\u0018\u00002\u00020\u0001B\u0007\b\u0007\u00a2\u0006\u0002\u0010\u0002J \u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020 H\u0016J\u000e\u0010\"\u001a\u00020\u001c2\u0006\u0010#\u001a\u00020\u0005J\b\u0010$\u001a\u00020\u001cH\u0016J\b\u0010%\u001a\u00020\u001cH\u0016J\b\u0010&\u001a\u00020\u001cH\u0016J\b\u0010\'\u001a\u00020\u001cH\u0016R\u0016\u0010\u0003\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00050\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00070\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\b\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00050\t0\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001a\u0010\n\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000b0\t0\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\f\u001a\b\u0012\u0004\u0012\u00020\r0\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001c\u0010\u000e\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00050\u000fX\u0096\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0010\u0010\u0011R\u001a\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00070\u000fX\u0096\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u0011R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0005X\u0082\u000e\u00a2\u0006\u0002\n\u0000R \u0010\u0015\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00050\t0\u000fX\u0096\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0016\u0010\u0011R \u0010\u0017\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000b0\t0\u000fX\u0096\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u0018\u0010\u0011R\u001a\u0010\u0019\u001a\b\u0012\u0004\u0012\u00020\r0\u000fX\u0096\u0004\u00a2\u0006\b\n\u0000\u001a\u0004\b\u001a\u0010\u0011\u00a8\u0006("}, d2 = {"Lcom/example/exploracaminando/data/location/TrackingRepositoryImpl;", "Lcom/example/exploracaminando/domain/repository/LocationTrackingRepository;", "()V", "_currentLocation", "Lkotlinx/coroutines/flow/MutableStateFlow;", "Lcom/example/exploracaminando/domain/model/TrackingPoint;", "_distanceMeters", "", "_points", "", "_pointsOfInterest", "Lcom/example/exploracaminando/domain/model/PointOfInterest;", "_state", "Lcom/example/exploracaminando/domain/model/TrackingState;", "currentLocation", "Lkotlinx/coroutines/flow/StateFlow;", "getCurrentLocation", "()Lkotlinx/coroutines/flow/StateFlow;", "distanceMeters", "getDistanceMeters", "lastTrackedPoint", "points", "getPoints", "pointsOfInterest", "getPointsOfInterest", "state", "getState", "addPointOfInterest", "", "name", "", "latitude", "", "longitude", "onLocationUpdate", "point", "pause", "reset", "resume", "start", "app_debug"})
public final class TrackingRepositoryImpl implements com.example.exploracaminando.domain.repository.LocationTrackingRepository {
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.example.exploracaminando.domain.model.TrackingState> _state = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.example.exploracaminando.domain.model.TrackingState> state = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<com.example.exploracaminando.domain.model.TrackingPoint>> _points = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.exploracaminando.domain.model.TrackingPoint>> points = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.lang.Float> _distanceMeters = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.lang.Float> distanceMeters = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<com.example.exploracaminando.domain.model.TrackingPoint> _currentLocation = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<com.example.exploracaminando.domain.model.TrackingPoint> currentLocation = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.MutableStateFlow<java.util.List<com.example.exploracaminando.domain.model.PointOfInterest>> _pointsOfInterest = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.exploracaminando.domain.model.PointOfInterest>> pointsOfInterest = null;
    @org.jetbrains.annotations.Nullable()
    private com.example.exploracaminando.domain.model.TrackingPoint lastTrackedPoint;
    
    @javax.inject.Inject()
    public TrackingRepositoryImpl() {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public kotlinx.coroutines.flow.StateFlow<com.example.exploracaminando.domain.model.TrackingState> getState() {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.exploracaminando.domain.model.TrackingPoint>> getPoints() {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public kotlinx.coroutines.flow.StateFlow<java.lang.Float> getDistanceMeters() {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public kotlinx.coroutines.flow.StateFlow<com.example.exploracaminando.domain.model.TrackingPoint> getCurrentLocation() {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.exploracaminando.domain.model.PointOfInterest>> getPointsOfInterest() {
        return null;
    }
    
    @java.lang.Override()
    public void start() {
    }
    
    @java.lang.Override()
    public void pause() {
    }
    
    @java.lang.Override()
    public void resume() {
    }
    
    @java.lang.Override()
    public void reset() {
    }
    
    @java.lang.Override()
    public void addPointOfInterest(@org.jetbrains.annotations.NotNull()
    java.lang.String name, double latitude, double longitude) {
    }
    
    /**
     * Llamado por TrackingForegroundService cada vez que llega una nueva
     * ubicación del GPS, esté la app en primer o segundo plano. Solo
     * acumula distancia y agrega el punto al trazo cuando el estado es
     * TRACKING; si está en PAUSED, solo actualiza la ubicación actual.
     */
    public final void onLocationUpdate(@org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.domain.model.TrackingPoint point) {
    }
}