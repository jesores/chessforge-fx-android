package io.github.jesores.chessforge.fx.android.domain;

import java.util.List;
import java.util.Optional;

/**
 * Contrato de dominio para gestionar las reglas y el progreso secuencial de una partida de ajedrez.
 */
public interface ServicioPartida {

    EstadoPartida reiniciar();

    EstadoPartida obtenerEstadoActual();

    ResultadoJugada intentarJugada(String movimientoUci);

    Optional<EstadoPartida> deshacerUltimaJugada();

    Optional<EstadoPartida> irAPrimeraPosicion();

    Optional<EstadoPartida> irAPosicionAnterior();

    Optional<EstadoPartida> irAPosicionSiguiente();

    Optional<EstadoPartida> irAUltimaPosicion();

    boolean puedeRetrocederPosicion();

    boolean puedeAvanzarPosicion();

    List<JugadaRegistrada> obtenerHistorial();

    int obtenerIndiceActual();

    void restaurar(List<String> movimientosUci, int indiceActual);

}
