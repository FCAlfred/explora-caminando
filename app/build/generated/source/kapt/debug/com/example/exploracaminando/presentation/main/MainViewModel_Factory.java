package com.example.exploracaminando.presentation.main;

import android.content.Context;
import com.example.exploracaminando.domain.repository.LocationTrackingRepository;
import com.example.exploracaminando.domain.usecase.AddPointOfInterestUseCase;
import com.example.exploracaminando.domain.usecase.PauseTrackingUseCase;
import com.example.exploracaminando.domain.usecase.ResumeTrackingUseCase;
import com.example.exploracaminando.domain.usecase.SaveRouteUseCase;
import com.example.exploracaminando.domain.usecase.StartTrackingUseCase;
import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

@ScopeMetadata
@QualifierMetadata("dagger.hilt.android.qualifiers.ApplicationContext")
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
public final class MainViewModel_Factory implements Factory<MainViewModel> {
  private final Provider<Context> appContextProvider;

  private final Provider<StartTrackingUseCase> startTrackingProvider;

  private final Provider<PauseTrackingUseCase> pauseTrackingProvider;

  private final Provider<ResumeTrackingUseCase> resumeTrackingProvider;

  private final Provider<SaveRouteUseCase> saveRouteProvider;

  private final Provider<AddPointOfInterestUseCase> addPointOfInterestProvider;

  private final Provider<LocationTrackingRepository> trackingRepositoryProvider;

  public MainViewModel_Factory(Provider<Context> appContextProvider,
      Provider<StartTrackingUseCase> startTrackingProvider,
      Provider<PauseTrackingUseCase> pauseTrackingProvider,
      Provider<ResumeTrackingUseCase> resumeTrackingProvider,
      Provider<SaveRouteUseCase> saveRouteProvider,
      Provider<AddPointOfInterestUseCase> addPointOfInterestProvider,
      Provider<LocationTrackingRepository> trackingRepositoryProvider) {
    this.appContextProvider = appContextProvider;
    this.startTrackingProvider = startTrackingProvider;
    this.pauseTrackingProvider = pauseTrackingProvider;
    this.resumeTrackingProvider = resumeTrackingProvider;
    this.saveRouteProvider = saveRouteProvider;
    this.addPointOfInterestProvider = addPointOfInterestProvider;
    this.trackingRepositoryProvider = trackingRepositoryProvider;
  }

  @Override
  public MainViewModel get() {
    return newInstance(appContextProvider.get(), startTrackingProvider.get(), pauseTrackingProvider.get(), resumeTrackingProvider.get(), saveRouteProvider.get(), addPointOfInterestProvider.get(), trackingRepositoryProvider.get());
  }

  public static MainViewModel_Factory create(Provider<Context> appContextProvider,
      Provider<StartTrackingUseCase> startTrackingProvider,
      Provider<PauseTrackingUseCase> pauseTrackingProvider,
      Provider<ResumeTrackingUseCase> resumeTrackingProvider,
      Provider<SaveRouteUseCase> saveRouteProvider,
      Provider<AddPointOfInterestUseCase> addPointOfInterestProvider,
      Provider<LocationTrackingRepository> trackingRepositoryProvider) {
    return new MainViewModel_Factory(appContextProvider, startTrackingProvider, pauseTrackingProvider, resumeTrackingProvider, saveRouteProvider, addPointOfInterestProvider, trackingRepositoryProvider);
  }

  public static MainViewModel newInstance(Context appContext, StartTrackingUseCase startTracking,
      PauseTrackingUseCase pauseTracking, ResumeTrackingUseCase resumeTracking,
      SaveRouteUseCase saveRoute, AddPointOfInterestUseCase addPointOfInterest,
      LocationTrackingRepository trackingRepository) {
    return new MainViewModel(appContext, startTracking, pauseTracking, resumeTracking, saveRoute, addPointOfInterest, trackingRepository);
  }
}
