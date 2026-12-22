package io.github.jesores.chessforge.fx.android.domain;

import java.util.Objects;

/**
 * Jerarquía cerrada con el resultado de intentar aplicar una jugada sobre la partida.
 */
public sealed interface ResultadoJugada
        permits ResultadoJugada.Aplicada, ResultadoJugada.Rechazada {

    record Aplicada(JugadaRegistrada jugada, EstadoPartida nuevoEstado) implements ResultadoJugada {
        public Aplicada {
            Objects.requireNonNull(jugada, "jugada no puede ser nula");
            Objects.requireNonNull(nuevoEstado, "nuevoEstado no puede ser nulo");
        }
    }

    record Rechazada(String motivo) implements ResultadoJugada {
        public Rechazada {
            Objects.requireNonNull(motivo, "motivo no puede ser nulo");
        }
    }

}
