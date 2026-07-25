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
public final class StartTrackingUseCase_Factory implements Factory<StartTrackingUseCase> {
  private final Provider<LocationTrackingRepository> repositoryProvider;

  public StartTrackingUseCase_Factory(Provider<LocationTrackingRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public StartTrackingUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static StartTrackingUseCase_Factory create(
      Provider<LocationTrackingRepository> repositoryProvider) {
    return new StartTrackingUseCase_Factory(repositoryProvider);
  }

  public static StartTrackingUseCase newInstance(LocationTrackingRepository repository) {
    return new StartTrackingUseCase(repository);
  }
}
