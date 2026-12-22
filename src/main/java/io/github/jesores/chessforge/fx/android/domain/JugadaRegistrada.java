package io.github.jesores.chessforge.fx.android.domain;

import java.util.Objects;

/**
 * Representa una jugada legal aplicada dentro del historial secuencial de la partida.
 *
 * @param numeroPly índice secuencial de media jugada (comenzando en 1)
 * @param uci       notación UCI de la jugada (ej. "e2e4", "e7e8q")
 * @param autor     bando que ejecutó la jugada
 */
public record JugadaRegistrada(int numeroPly, String uci, Turno autor) {

    public JugadaRegistrada {
        if (numeroPly < 1) {
            throw new IllegalArgumentException("numeroPly debe ser mayor o igual a 1");
        }
        Objects.requireNonNull(uci, "uci no puede ser nulo");
        if (uci.isBlank()) {
            throw new IllegalArgumentException("uci no puede estar vacío");
        }
        Objects.requireNonNull(autor, "autor no puede ser nulo");
    }

}
