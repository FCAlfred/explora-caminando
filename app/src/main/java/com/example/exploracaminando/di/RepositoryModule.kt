package com.example.exploracaminando.di

import com.example.exploracaminando.data.location.TrackingRepositoryImpl
import com.example.exploracaminando.data.repository.RouteHistoryRepositoryImpl
import com.example.exploracaminando.data.repository.SavedMapRepositoryImpl
import com.example.exploracaminando.domain.repository.LocationTrackingRepository
import com.example.exploracaminando.domain.repository.RouteHistoryRepository
import com.example.exploracaminando.domain.repository.SavedMapRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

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
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindLocationTrackingRepository(
        impl: TrackingRepositoryImpl
    ): LocationTrackingRepository

    @Binds
    abstract fun bindRouteHistoryRepository(
        impl: RouteHistoryRepositoryImpl
    ): RouteHistoryRepository

    @Binds
    abstract fun bindSavedMapRepository(
        impl: SavedMapRepositoryImpl
    ): SavedMapRepository
}
