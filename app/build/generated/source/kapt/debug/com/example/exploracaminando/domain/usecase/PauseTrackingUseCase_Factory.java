package com.example.exploracaminando.domain.usecase;

import com.example.exploracaminando.domain.repository.LocationTrackingRepository;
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
public final class PauseTrackingUseCase_Factory implements Factory<PauseTrackingUseCase> {
  private final Provider<LocationTrackingRepository> repositoryProvider;

  public PauseTrackingUseCase_Factory(Provider<LocationTrackingRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public PauseTrackingUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static PauseTrackingUseCase_Factory create(
      Provider<LocationTrackingRepository> repositoryProvider) {
    return new PauseTrackingUseCase_Factory(repositoryProvider);
  }

  public static PauseTrackingUseCase newInstance(LocationTrackingRepository repository) {
    return new PauseTrackingUseCase(repository);
  }
}
