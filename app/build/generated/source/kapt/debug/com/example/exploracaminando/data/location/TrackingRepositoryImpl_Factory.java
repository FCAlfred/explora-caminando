package com.example.exploracaminando.data.location;

import dagger.internal.DaggerGenerated;
import dagger.internal.Factory;
import dagger.internal.QualifierMetadata;
import dagger.internal.ScopeMetadata;
import javax.annotation.processing.Generated;

@ScopeMetadata("javax.inject.Singleton")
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
public final class TrackingRepositoryImpl_Factory implements Factory<TrackingRepositoryImpl> {
  @Override
  public TrackingRepositoryImpl get() {
    return newInstance();
  }

  public static TrackingRepositoryImpl_Factory create() {
    return InstanceHolder.INSTANCE;
  }

  public static TrackingRepositoryImpl newInstance() {
    return new TrackingRepositoryImpl();
  }

  private static final class InstanceHolder {
    private static final TrackingRepositoryImpl_Factory INSTANCE = new TrackingRepositoryImpl_Factory();
  }
}
