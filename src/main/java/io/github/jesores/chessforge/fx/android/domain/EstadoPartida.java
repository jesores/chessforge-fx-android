package io.github.jesores.chessforge.fx.android.domain;

import java.util.Objects;

/**
 * Instantánea inmutable del estado lógico de la partida.
 *
 * @param fen         posición actual en formato FEN completo
 * @param turnoActual bando al que le corresponde mover
 * @param enJaque     indica si el rey del turno actual está en jaque
 * @param jaqueMate   indica si la partida terminó por jaque mate
 * @param tablas      indica si la partida se encuentra en situación de tablas
 */
public record EstadoPartida(
        String fen,
        Turno turnoActual,
        boolean enJaque,
        boolean jaqueMate,
        boolean tablas
) {

    public EstadoPartida {
        Objects.requireNonNull(fen, "fen no puede ser nulo");
        if (fen.isBlank()) {
            throw new IllegalArgumentException("fen no puede estar vacío");
        }
        Objects.requireNonNull(turnoActual, "turnoActual no puede ser nulo");
    }

}
