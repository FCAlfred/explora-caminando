package com.example.exploracaminando.domain.usecase;

import com.example.exploracaminando.domain.repository.LocationTrackingRepository;
import com.example.exploracaminando.domain.repository.RouteHistoryRepository;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata
@DaggerGenerated
@Generated(
    value = "dagger.internal.codegen.ComponentProcessor",
    comments = "https://dagger.dev"
)
@SuppressWarnings({
    "unchecked",
    "rawtypes",
    "KotlinInternal",
    "KotlinInternalInJava"
})
public final class SaveRouteUseCase_Factory implements Factory<SaveRouteUseCase> {
  private final Provider<LocationTrackingRepository> trackingRepositoryProvider;

  private final Provider<RouteHistoryRepository> historyRepositoryProvider;

  public SaveRouteUseCase_Factory(Provider<LocationTrackingRepository> trackingRepositoryProvider,
      Provider<RouteHistoryRepository> historyRepositoryProvider) {
    this.trackingRepositoryProvider = trackingRepositoryProvider;
    this.historyRepositoryProvider = historyRepositoryProvider;
  }

  @Override
  public SaveRouteUseCase get() {
    return newInstance(trackingRepositoryProvider.get(), historyRepositoryProvider.get());
  }

  public static SaveRouteUseCase_Factory create(
      Provider<LocationTrackingRepository> trackingRepositoryProvider,
      Provider<RouteHistoryRepository> historyRepositoryProvider) {
    return new SaveRouteUseCase_Factory(trackingRepositoryProvider, historyRepositoryProvider);
  }

  public static SaveRouteUseCase newInstance(LocationTrackingRepository trackingRepository,
      RouteHistoryRepository historyRepository) {
    return new SaveRouteUseCase(trackingRepository, historyRepository);
  }
}
