package com.example.exploracaminando.presentation.history;

import com.example.exploracaminando.domain.usecase.ObserveRouteHistoryUseCase;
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
public final class HistoryViewModel_Factory implements Factory<HistoryViewModel> {
  private final Provider<ObserveRouteHistoryUseCase> observeRouteHistoryProvider;

  public HistoryViewModel_Factory(
      Provider<ObserveRouteHistoryUseCase> observeRouteHistoryProvider) {
    this.observeRouteHistoryProvider = observeRouteHistoryProvider;
  }

  @Override
  public HistoryViewModel get() {
    return newInstance(observeRouteHistoryProvider.get());
  }

  public static HistoryViewModel_Factory create(
      Provider<ObserveRouteHistoryUseCase> observeRouteHistoryProvider) {
    return new HistoryViewModel_Factory(observeRouteHistoryProvider);
  }

  public static HistoryViewModel newInstance(ObserveRouteHistoryUseCase observeRouteHistory) {
    return new HistoryViewModel(observeRouteHistory);
  }
}
