package io.github.jesores.chessforge.fx.android.domain;

import java.util.Objects;

/**
 * Registro inmutable de un intento de ejercicio táctico.
 */
public record RegistroIntentoTactica(
        String setId,
        int indiceEjercicio,
        String fen,
        boolean resuelto,
        int intentos,
        long tiempoMs,
        int pistasUsadas,
        long timestampEpochMs
) {
    public RegistroIntentoTactica {
        Objects.requireNonNull(setId, "setId no puede ser nulo");
        Objects.requireNonNull(fen, "fen no puede ser nulo");
        if (indiceEjercicio < 0) {
            indiceEjercicio = 0;
        }
        if (intentos < 0) {
            intentos = 0;
        }
        if (tiempoMs < 0) {
            tiempoMs = 0;
        }
        if (pistasUsadas < 0) {
            pistasUsadas = 0;
        }
    }
}
