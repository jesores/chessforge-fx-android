package io.github.jesores.chessforge.fx.android.domain;

import java.util.Objects;

/**
 * Parámetros para iniciar un motor UCI en modo análisis.
 */
public record ConfiguracionMotor(
        MotorOex motor,
        int hilos,
        int hashMb,
        int lineasAnalisis,
        int profundidadMaxima
) {
    public ConfiguracionMotor {
        Objects.requireNonNull(motor, "motor no puede ser nulo");
        hilos = Math.max(PreferenciasUsuario.HILOS_MIN, Math.min(PreferenciasUsuario.HILOS_MAX, hilos));
        hashMb = Math.max(PreferenciasUsuario.HASH_MIN, Math.min(PreferenciasUsuario.HASH_MAX, hashMb));
        lineasAnalisis = Math.max(
                PreferenciasUsuario.LINEAS_MIN,
                Math.min(PreferenciasUsuario.LINEAS_MAX, lineasAnalisis)
        );
        profundidadMaxima = Math.max(
                PreferenciasUsuario.PROFUNDIDAD_MIN,
                Math.min(PreferenciasUsuario.PROFUNDIDAD_MAX, profundidadMaxima)
        );
    }
}
