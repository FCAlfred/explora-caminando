package com.example.exploracaminando.di;

import com.example.exploracaminando.data.location.TrackingRepositoryImpl;
import com.example.exploracaminando.data.repository.RouteHistoryRepositoryImpl;
import com.example.exploracaminando.domain.repository.LocationTrackingRepository;
import com.example.exploracaminando.domain.repository.RouteHistoryRepository;
import dagger.Binds;
import dagger.Module;
import dagger.hilt.InstallIn;
import dagger.hilt.components.SingletonComponent;
import javax.inject.Singleton;

/**
 * Enlaza cada interfaz de repositorio (domain) con su implementación (data).
 * @Binds es la forma idiomática de Hilt para esto: no genera código extra,
 * solo le dice al grafo de dependencias "cuando alguien pida la interfaz,
 * entrega esta implementación".
 *
 * TrackingRepositoryImpl está marcado @Singleton para que sea EXACTAMENTE
 * la misma instancia la que reciben el ViewModel (vía esta interfaz) y el
 * TrackingForegroundService (vía el tipo concreto, ver TrackingRepositoryImpl),
 * lo cual es indispensable para que el rastreo en segundo plano funcione.
 */
@dagger.Module()
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\b\'\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0010\u0010\u0003\u001a\u00020\u00042\u0006\u0010\u0005\u001a\u00020\u0006H\'J\u0010\u0010\u0007\u001a\u00020\b2\u0006\u0010\u0005\u001a\u00020\tH\'\u00a8\u0006\n"}, d2 = {"Lcom/example/exploracaminando/di/RepositoryModule;", "", "()V", "bindLocationTrackingRepository", "Lcom/example/exploracaminando/domain/repository/LocationTrackingRepository;", "impl", "Lcom/example/exploracaminando/data/location/TrackingRepositoryImpl;", "bindRouteHistoryRepository", "Lcom/example/exploracaminando/domain/repository/RouteHistoryRepository;", "Lcom/example/exploracaminando/data/repository/RouteHistoryRepositoryImpl;", "app_debug"})
@dagger.hilt.InstallIn(value = {dagger.hilt.components.SingletonComponent.class})
public abstract class RepositoryModule {
    
    public RepositoryModule() {
        super();
    }
    
    @dagger.Binds()
    @javax.inject.Singleton()
    @org.jetbrains.annotations.NotNull()
    public abstract com.example.exploracaminando.domain.repository.LocationTrackingRepository bindLocationTrackingRepository(@org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.data.location.TrackingRepositoryImpl impl);
    
    @dagger.Binds()
    @org.jetbrains.annotations.NotNull()
    public abstract com.example.exploracaminando.domain.repository.RouteHistoryRepository bindRouteHistoryRepository(@org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.data.repository.RouteHistoryRepositoryImpl impl);
}