package com.example.exploracaminando.data.repository;

import com.example.exploracaminando.data.local.db.RouteDao;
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
public final class RouteHistoryRepositoryImpl_Factory implements Factory<RouteHistoryRepositoryImpl> {
  private final Provider<RouteDao> daoProvider;

  public RouteHistoryRepositoryImpl_Factory(Provider<RouteDao> daoProvider) {
    this.daoProvider = daoProvider;
  }

  @Override
  public RouteHistoryRepositoryImpl get() {
    return newInstance(daoProvider.get());
  }

  public static RouteHistoryRepositoryImpl_Factory create(Provider<RouteDao> daoProvider) {
    return new RouteHistoryRepositoryImpl_Factory(daoProvider);
  }

  public static RouteHistoryRepositoryImpl newInstance(RouteDao dao) {
    return new RouteHistoryRepositoryImpl(dao);
  }
}
