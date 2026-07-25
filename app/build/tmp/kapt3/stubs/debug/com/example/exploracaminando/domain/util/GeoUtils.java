package com.example.exploracaminando.domain.util;

import com.example.exploracaminando.domain.model.TrackingPoint;

/**
 * Cálculo de distancia geográfica sin depender de android.location.Location,
 * para que el dominio se mantenga independiente del framework de Android.
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\u0007\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u00c6\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002J\u0016\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\b2\u0006\u0010\t\u001a\u00020\bR\u000e\u0010\u0003\u001a\u00020\u0004X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\n"}, d2 = {"Lcom/example/exploracaminando/domain/util/GeoUtils;", "", "()V", "EARTH_RADIUS_METERS", "", "distanceBetween", "", "a", "Lcom/example/exploracaminando/domain/model/TrackingPoint;", "b", "app_debug"})
public final class GeoUtils {
    private static final double EARTH_RADIUS_METERS = 6371000.0;
    @org.jetbrains.annotations.NotNull()
    public static final com.example.exploracaminando.domain.util.GeoUtils INSTANCE = null;
    
    private GeoUtils() {
        super();
    }
    
    /**
     * Distancia en metros entre dos puntos, usando la fórmula de Haversine.
     */
    public final float distanceBetween(@org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.domain.model.TrackingPoint a, @org.jetbrains.annotations.NotNull()
    com.example.exploracaminando.domain.model.TrackingPoint b) {
        return 0.0F;
    }
}