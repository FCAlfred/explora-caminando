package com.example.exploracaminando.domain.model;

/**
 * Estados posibles de un recorrido.
 *
 * IDLE     -> Sin recorrido activo. Botones: "Inicio" / "Detener" (deshabilitado).
 * TRACKING -> Pintando el camino en morado. Botones: "Inicio" (deshabilitado) / "Detener".
 * PAUSED   -> Pintado en pausa, ubicación en vivo sigue activa. Botones: "Continuar" / "Reiniciar".
 */
@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000\f\n\u0002\u0018\u0002\n\u0002\u0010\u0010\n\u0002\b\u0005\b\u0086\u0081\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00000\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002j\u0002\b\u0003j\u0002\b\u0004j\u0002\b\u0005\u00a8\u0006\u0006"}, d2 = {"Lcom/example/exploracaminando/domain/model/TrackingState;", "", "(Ljava/lang/String;I)V", "IDLE", "TRACKING", "PAUSED", "app_debug"})
public enum TrackingState {
    /*public static final*/ IDLE /* = new IDLE() */,
    /*public static final*/ TRACKING /* = new TRACKING() */,
    /*public static final*/ PAUSED /* = new PAUSED() */;
    
    TrackingState() {
    }
    
    @org.jetbrains.annotations.NotNull()
    public static kotlin.enums.EnumEntries<com.example.exploracaminando.domain.model.TrackingState> getEntries() {
        return null;
    }
}