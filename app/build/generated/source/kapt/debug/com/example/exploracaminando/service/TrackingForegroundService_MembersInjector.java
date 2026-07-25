package com.example.exploracaminando.service;

import com.example.exploracaminando.data.location.TrackingRepositoryImpl;
import dagger.MembersInjector;
import dagger.internal.DaggerGenerated;
import dagger.internal.InjectedFieldSignature;
import dagger.internal.QualifierMetadata;
import javax.annotation.processing.Generated;
import javax.inject.Provider;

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
public final class TrackingForegroundService_MembersInjector implements MembersInjector<TrackingForegroundService> {
  private final Provider<TrackingRepositoryImpl> repositoryProvider;

  public TrackingForegroundService_MembersInjector(
      Provider<TrackingRepositoryImpl> repositoryProvider) {
    this.repositoryProvider = repositoryProvider;
  }

  public static MembersInjector<TrackingForegroundService> create(
      Provider<TrackingRepositoryImpl> repositoryProvider) {
    return new TrackingForegroundService_MembersInjector(repositoryProvider);
  }

  @Override
  public void injectMembers(TrackingForegroundService instance) {
    injectRepository(instance, repositoryProvider.get());
  }

  @InjectedFieldSignature("com.example.exploracaminando.service.TrackingForegroundService.repository")
  public static void injectRepository(TrackingForegroundService instance,
      TrackingRepositoryImpl repository) {
    instance.repository = repository;
  }
}
