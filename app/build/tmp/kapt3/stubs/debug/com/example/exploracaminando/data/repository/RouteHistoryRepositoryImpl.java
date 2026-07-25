package com.example.exploracaminando.data.repository;

import com.example.exploracaminando.data.local.db.RouteDao;
import com.example.exploracaminando.data.local.db.RouteEntity;
import com.example.exploracaminando.domain.model.SavedRoute;
import com.example.exploracaminando.domain.repository.RouteHistoryRepository;
import kotlinx.coroutines.flow.Flow;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u00004\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u000f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0014\u0010\u0005\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\u00070\u0006H\u0016J\u001e\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000eH\u0096@\u00a2\u0006\u0002\u0010\u000fR\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0010"}, d2 = {"Lcom/example/exploracaminando/data/repository/RouteHistoryRepositoryImpl;", "Lcom/example/exploracaminando/domain/repository/RouteHistoryRepository;", "dao", "Lcom/example/exploracaminando/data/local/db/RouteDao;", "(Lcom/example/exploracaminando/data/local/db/RouteDao;)V", "observeRoutes", "Lkotlinx/coroutines/flow/Flow;", "", "Lcom/example/exploracaminando/domain/model/SavedRoute;", "saveRoute", "", "distanceMeters", "", "screenshotUri", "", "(FLjava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "app_debug"})
public final class RouteHistoryRepositoryImpl implements com.example.exploracaminando.domain.repository.RouteHistoryRepository {
    @org.jetbrains.annotations.NotNull()
    private final com.example.exploracaminando.data.local.db.RouteDao dao = null;
    
    @javax.inject.Inject()
    public RouteHistoryRepositoryImpl(@org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.data.local.db.RouteDao dao) {
        super();
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.Nullable()
    public java.lang.Object saveRoute(float distanceMeters, @org.jetbrains.annotations.NotNull()
    java.lang.String screenshotUri, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super java.lang.Long> $completion) {
        return null;
    }
    
    @java.lang.Override()
    @org.jetbrains.annotations.NotNull()
    public kotlinx.coroutines.flow.Flow<java.util.List<com.example.exploracaminando.domain.model.SavedRoute>> observeRoutes() {
        return null;
    }
}