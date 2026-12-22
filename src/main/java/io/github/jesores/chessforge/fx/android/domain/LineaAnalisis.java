package io.github.jesores.chessforge.fx.android.domain;

import java.util.Objects;

/**
 * Representa una línea de análisis UCI (MultiPV) devuelta por el motor.
 */
public record LineaAnalisis(
        int multipv,
        int profundidad,
        String evaluacion,
        String pv
) {
    public LineaAnalisis {
        if (multipv < 1) {
            multipv = 1;
        }
        if (profundidad < 0) {
            profundidad = 0;
        }
        evaluacion = Objects.requireNonNullElse(evaluacion, "0.00");
        pv = Objects.requireNonNullElse(pv, "");
    }
}
