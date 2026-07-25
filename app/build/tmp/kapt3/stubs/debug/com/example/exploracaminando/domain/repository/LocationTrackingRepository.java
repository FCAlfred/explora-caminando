package com.example.exploracaminando.domain.repository;

import com.example.exploracaminando.domain.model.PointOfInterest;
import com.example.exploracaminando.domain.model.TrackingPoint;
import com.example.exploracaminando.domain.model.TrackingState;
import kotlinx.coroutines.flow.StateFlow;

/**
 * Fuente de verdad del recorrido que se está realizando en este momento.
 * La implementación vive en la capa data y es alimentada por el
 * TrackingForegroundService, por lo que sigue actualizándose aunque
 * la app esté en segundo plano.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0006\bf\u0018\u00002\u00020\u0001J \u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00162\u0006\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u0018H&J\b\u0010\u001a\u001a\u00020\u0014H&J\b\u0010\u001b\u001a\u00020\u0014H&J\b\u0010\u001c\u001a\u00020\u0014H&J\b\u0010\u001d\u001a\u00020\u0014H&R\u001a\u0010\u0002\u001a\n\u0012\u0006\u0012\u0004\u0018\u00010\u00040\u0003X\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\u0005\u0010\u0006R\u0018\u0010\u0007\u001a\b\u0012\u0004\u0012\u00020\b0\u0003X\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\t\u0010\u0006R\u001e\u0010\n\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00040\u000b0\u0003X\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\f\u0010\u0006R\u001e\u0010\r\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u000e0\u000b0\u0003X\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\u000f\u0010\u0006R\u0018\u0010\u0010\u001a\b\u0012\u0004\u0012\u00020\u00110\u0003X\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\u0012\u0010\u0006\u00a8\u0006\u001e"}, d2 = {"Lcom/example/exploracaminando/domain/repository/LocationTrackingRepository;", "", "currentLocation", "Lkotlinx/coroutines/flow/StateFlow;", "Lcom/example/exploracaminando/domain/model/TrackingPoint;", "getCurrentLocation", "()Lkotlinx/coroutines/flow/StateFlow;", "distanceMeters", "", "getDistanceMeters", "points", "", "getPoints", "pointsOfInterest", "Lcom/example/exploracaminando/domain/model/PointOfInterest;", "getPointsOfInterest", "state", "Lcom/example/exploracaminando/domain/model/TrackingState;", "getState", "addPointOfInterest", "", "name", "", "latitude", "", "longitude", "pause", "reset", "resume", "start", "app_debug"})
public abstract interface LocationTrackingRepository {
    
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.StateFlow<com.example.exploracaminando.domain.model.TrackingState> getState();
    
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.exploracaminando.domain.model.TrackingPoint>> getPoints();
    
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.StateFlow<java.lang.Float> getDistanceMeters();
    
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.StateFlow<com.example.exploracaminando.domain.model.TrackingPoint> getCurrentLocation();
    
    @org.jetbrains.annotations.NotNull()
    public abstract kotlinx.coroutines.flow.StateFlow<java.util.List<com.example.exploracaminando.domain.model.PointOfInterest>> getPointsOfInterest();
    
    /**
     * Inicia un nuevo recorrido (primer "Inicio").
     */
    public abstract void start();
    
    /**
     * Pausa el pintado del camino ("Detener"), la ubicación en vivo sigue activa.
     */
    public abstract void pause();
    
    /**
     * Reanuda el pintado del camino ("Continuar").
     */
    public abstract void resume();
    
    /**
     * Limpia el recorrido actual y vuelve a IDLE ("Reiniciar", tras guardarlo).
     */
    public abstract void reset();
    
    /**
     * Agrega un punto de interés con nombre personalizado en la ubicación indicada.
     */
    public abstract void addPointOfInterest(@org.jetbrains.annotations.NotNull()
    java.lang.String name, double latitude, double longitude);
}