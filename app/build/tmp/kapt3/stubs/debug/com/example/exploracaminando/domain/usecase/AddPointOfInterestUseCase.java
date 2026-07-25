package com.example.exploracaminando.domain.usecase;

import com.example.exploracaminando.domain.repository.LocationTrackingRepository;
import javax.inject.Inject;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0002\u0018\u00002\u00020\u0001B\u000f\b\u0007\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J!\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\nH\u0086\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\f"}, d2 = {"Lcom/example/exploracaminando/domain/usecase/AddPointOfInterestUseCase;", "", "repository", "Lcom/example/exploracaminando/domain/repository/LocationTrackingRepository;", "(Lcom/example/exploracaminando/domain/repository/LocationTrackingRepository;)V", "invoke", "", "name", "", "latitude", "", "longitude", "app_debug"})
public final class AddPointOfInterestUseCase {
    @org.jetbrains.annotations.NotNull()
    private final com.example.exploracaminando.domain.repository.LocationTrackingRepository repository = null;
    
    @javax.inject.Inject()
    public AddPointOfInterestUseCase(@org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.domain.repository.LocationTrackingRepository repository) {
        super();
    }
    
    public final void invoke(@org.jetbrains.annotations.NotNull()
    java.lang.String name, double latitude, double longitude) {
    }
}