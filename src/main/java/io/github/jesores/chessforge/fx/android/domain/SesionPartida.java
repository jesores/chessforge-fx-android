package io.github.jesores.chessforge.fx.android.domain;

import java.util.List;
import java.util.Objects;

/**
 * Snapshot inmutable del estado persistente de la partida en el modo Tablero.
 */
public record SesionPartida(
        List<String> movimientosUci,
        int indiceActual,
        boolean motorAnalisisActivo
) {
    public static final SesionPartida INICIAL = new SesionPartida(List.of(), 0, false);

    public SesionPartida {
        movimientosUci = movimientosUci == null ? List.of() : List.copyOf(movimientosUci);
        int maxIndice = movimientosUci.size();
        indiceActual = Math.max(0, Math.min(maxIndice, indiceActual));
    }

    public static SesionPartida desde(List<String> movimientosUci, int indiceActual, boolean motorAnalisisActivo) {
        return new SesionPartida(
                Objects.requireNonNullElse(movimientosUci, List.of()),
                indiceActual,
                motorAnalisisActivo
        );
    }
}
