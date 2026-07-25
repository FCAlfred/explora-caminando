package com.example.exploracaminando.domain.usecase;

import com.example.exploracaminando.domain.repository.LocationTrackingRepository;
import com.example.exploracaminando.domain.repository.RouteHistoryRepository;
import javax.inject.Inject;

/**
 * Se ejecuta al presionar "Reiniciar": guarda el recorrido (distancia + captura)
 * en el historial y luego limpia el estado de rastreo actual (mapa, distancia, etc.)
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000,\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u0017\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005\u00a2\u0006\u0002\u0010\u0006J\u001e\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fH\u0086B\u00a2\u0006\u0002\u0010\rR\u000e\u0010\u0004\u001a\u00020\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000e"}, d2 = {"Lcom/example/exploracaminando/domain/usecase/SaveRouteUseCase;", "", "trackingRepository", "Lcom/example/exploracaminando/domain/repository/LocationTrackingRepository;", "historyRepository", "Lcom/example/exploracaminando/domain/repository/RouteHistoryRepository;", "(Lcom/example/exploracaminando/domain/repository/LocationTrackingRepository;Lcom/example/exploracaminando/domain/repository/RouteHistoryRepository;)V", "invoke", "", "distanceMeters", "", "screenshotUri", "", "(FLjava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public final class SaveRouteUseCase {
    @org.jetbrains.annotations.NotNull()
    private final com.example.exploracaminando.domain.repository.LocationTrackingRepository trackingRepository = null;
    @org.jetbrains.annotations.NotNull()
    private final com.example.exploracaminando.domain.repository.RouteHistoryRepository historyRepository = null;
    
    @javax.inject.Inject()
    public SaveRouteUseCase(@org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.domain.repository.LocationTrackingRepository trackingRepository, @org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.domain.repository.RouteHistoryRepository historyRepository) {
        super();
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object invoke(float distanceMeters, @org.jetbrains.annotations.NotNull()
    java.lang.String screenshotUri, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
}