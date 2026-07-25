package com.example.exploracaminando.domain.usecase;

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
public final class ObserveRouteHistoryUseCase_Factory implements Factory<ObserveRouteHistoryUseCase> {
  private final Provider<RouteHistoryRepository> repositoryProvider;

  public ObserveRouteHistoryUseCase_Factory(Provider<RouteHistoryRepository> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  @Override
  public ObserveRouteHistoryUseCase get() {
    return newInstance(repositoryProvider.get());
  }

  public static ObserveRouteHistoryUseCase_Factory create(
      Provider<RouteHistoryRepository> repositoryProvider) {
    return new ObserveRouteHistoryUseCase_Factory(repositoryProvider);
  }

  public static ObserveRouteHistoryUseCase newInstance(RouteHistoryRepository repository) {
    return new ObserveRouteHistoryUseCase(repository);
  }
}
