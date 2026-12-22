package io.github.jesores.chessforge.fx.android.domain;

/**
 * Resumen agregado del progreso guardado para un set de táctica.
 */
public record ResumenProgresoSet(
        int totalRegistros,
        int resueltos,
        int fallidos,
        long tiempoPromedioMs,
        int totalPistas
) {
    public static final ResumenProgresoSet VACIO = new ResumenProgresoSet(0, 0, 0, 0L, 0);
}
