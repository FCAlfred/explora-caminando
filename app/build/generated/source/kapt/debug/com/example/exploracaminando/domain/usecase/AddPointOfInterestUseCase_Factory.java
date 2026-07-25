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
public final class AddPointOfInterestUseCase_Factory implements Factory<AddPointOfInterestUseCase> {
  private final Provider<LocationTrackingRepository> repositoryProvider;

  public AddPointOfInterestUseCase_Factory(
      Provider<LocationTrackingRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public AddPointOfInterestUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static AddPointOfInterestUseCase_Factory create(
      Provider<LocationTrackingRepository> repositoryProvider) {
    return new AddPointOfInterestUseCase_Factory(repositoryProvider);
  }

  public static AddPointOfInterestUseCase newInstance(LocationTrackingRepository repository) {
    return new AddPointOfInterestUseCase(repository);
  }
}
