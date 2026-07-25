package com.example.exploracaminando.domain.model

/**
 * Estados posibles de un recorrido.
 *
 * IDLE     -> Sin recorrido activo. Botones: "Inicio" / "Detener" (deshabilitado).
 * TRACKING -> Pintando el camino en morado. Botones: "Inicio" (deshabilitado) / "Detener".
 * PAUSED   -> Pintado en pausa, ubicación en vivo sigue activa. Botones: "Continuar" / "Reiniciar".
 */
enum class TrackingState {
    IDLE,
    TRACKING,
    PAUSED
}
