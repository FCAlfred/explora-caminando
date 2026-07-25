package com.example.exploracaminando.domain.usecase;

import com.example.exploracaminando.domain.model.SavedRoute;
import com.example.exploracaminando.domain.repository.RouteHistoryRepository;
import kotlinx.coroutines.flow.Flow;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0000\u0018\u00002\u00020\u0001B\u000f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J\u0015\u0010\u0005\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\b0\u00070\u0006H\u0086\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\t"}, d2 = {"Lcom/example/exploracaminando/domain/usecase/ObserveRouteHistoryUseCase;", "", "repository", "Lcom/example/exploracaminando/domain/repository/RouteHistoryRepository;", "(Lcom/example/exploracaminando/domain/repository/RouteHistoryRepository;)V", "invoke", "Lkotlinx/coroutines/flow/Flow;", "", "Lcom/example/exploracaminando/domain/model/SavedRoute;", "app_debug"})
public final class ObserveRouteHistoryUseCase {
    @org.jetbrains.annotations.NotNull()
    private final com.example.exploracaminando.domain.repository.RouteHistoryRepository repository = null;
    
    @javax.inject.Inject()
    public ObserveRouteHistoryUseCase(@org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.domain.repository.RouteHistoryRepository repository) {
        super();
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.example.exploracaminando.domain.model.SavedRoute>> invoke() {
        return null;
    }
}