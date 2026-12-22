package io.github.jesores.chessforge.fx.android.infrastructure;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import io.github.jesores.chessforge.fx.android.domain.EstadoPartida;
import io.github.jesores.chessforge.fx.android.domain.JugadaRegistrada;
import io.github.jesores.chessforge.fx.android.domain.ResultadoJugada;
import io.github.jesores.chessforge.fx.android.domain.ServicioPartida;
import io.github.jesores.chessforge.fx.android.domain.Turno;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Implementación de {@link ServicioPartida} respaldada por {@code chesslib}.
 * Mantiene la línea de posiciones FEN para permitir navegación {@code << < > >>}
 * y truncado limpio al jugar desde una posición intermedia.
 */
public final class ChesslibServicioPartida implements ServicioPartida {

    public static final String FEN_INICIAL =
            "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";

    private final Board logicBoard = new Board();
    private final List<JugadaRegistrada> historial = new ArrayList<>();
    private final List<EstadoPartida> lineaEstados = new ArrayList<>();
    private int indiceActual;

    public ChesslibServicioPartida() {
        reiniciar();
    }

    @Override
    public EstadoPartida reiniciar() {
        logicBoard.loadFromFen(FEN_INICIAL);
        historial.clear();
        lineaEstados.clear();
        EstadoPartida inicial = construirEstadoActual();
        lineaEstados.add(inicial);
        indiceActual = 0;
        return inicial;
    }

    @Override
    public EstadoPartida obtenerEstadoActual() {
        return lineaEstados.get(indiceActual);
    }

    @Override
    public ResultadoJugada intentarJugada(String movimientoUci) {
        if (movimientoUci == null || movimientoUci.isBlank()) {
            return new ResultadoJugada.Rechazada("Movimiento vacío");
        }

        String uci = movimientoUci.trim();
        try {
            Side ladoActual = logicBoard.getSideToMove();
            Move move = new Move(uci, ladoActual);
            if (!logicBoard.legalMoves().contains(move)) {
                return new ResultadoJugada.Rechazada("Movimiento ilegal: " + uci);
            }
            if (!logicBoard.doMove(move)) {
                return new ResultadoJugada.Rechazada("No se pudo aplicar el movimiento: " + uci);
            }

            // Si el usuario estaba en una posición intermedia, trunca las jugadas futuras.
            if (indiceActual < historial.size()) {
                historial.subList(indiceActual, historial.size()).clear();
                lineaEstados.subList(indiceActual + 1, lineaEstados.size()).clear();
            }

            JugadaRegistrada jugada = new JugadaRegistrada(
                    historial.size() + 1,
                    uci,
                    traducirTurno(ladoActual)
            );
            EstadoPartida nuevoEstado = construirEstadoActual();
            historial.add(jugada);
            lineaEstados.add(nuevoEstado);
            indiceActual = lineaEstados.size() - 1;
            return new ResultadoJugada.Aplicada(jugada, nuevoEstado);
        } catch (RuntimeException ex) {
            return new ResultadoJugada.Rechazada("Formato UCI inválido: " + uci);
        }
    }

    @Override
    public Optional<EstadoPartida> deshacerUltimaJugada() {
        if (indiceActual <= 0) {
            return Optional.empty();
        }
        historial.subList(indiceActual - 1, historial.size()).clear();
        lineaEstados.subList(indiceActual, lineaEstados.size()).clear();
        indiceActual = lineaEstados.size() - 1;
        EstadoPartida estadoAnterior = lineaEstados.get(indiceActual);
        logicBoard.loadFromFen(estadoAnterior.fen());
        return Optional.of(estadoAnterior);
    }

    @Override
    public Optional<EstadoPartida> irAPrimeraPosicion() {
        return moverIndice(0);
    }

    @Override
    public Optional<EstadoPartida> irAPosicionAnterior() {
        return moverIndice(indiceActual - 1);
    }

    @Override
    public Optional<EstadoPartida> irAPosicionSiguiente() {
        return moverIndice(indiceActual + 1);
    }

    @Override
    public Optional<EstadoPartida> irAUltimaPosicion() {
        return moverIndice(lineaEstados.size() - 1);
    }

    @Override
    public boolean puedeRetrocederPosicion() {
        return indiceActual > 0;
    }

    @Override
    public boolean puedeAvanzarPosicion() {
        return indiceActual < lineaEstados.size() - 1;
    }

    @Override
    public List<JugadaRegistrada> obtenerHistorial() {
        return List.copyOf(historial);
    }

    @Override
    public int obtenerIndiceActual() {
        return indiceActual;
    }

    @Override
    public void restaurar(List<String> movimientosUci, int indiceDestino) {
        reiniciar();
        if (movimientosUci == null || movimientosUci.isEmpty()) {
            return;
        }
        for (String uci : movimientosUci) {
            ResultadoJugada resultado = intentarJugada(uci);
            if (resultado instanceof ResultadoJugada.Rechazada) {
                break;
            }
        }
        moverIndice(indiceDestino);
    }

    private Optional<EstadoPartida> moverIndice(int destino) {
        if (lineaEstados.isEmpty()) {
            return Optional.empty();
        }
        int acotado = Math.max(0, Math.min(lineaEstados.size() - 1, destino));
        if (acotado == indiceActual) {
            return Optional.empty();
        }
        indiceActual = acotado;
        EstadoPartida seleccionado = lineaEstados.get(indiceActual);
        logicBoard.loadFromFen(seleccionado.fen());
        return Optional.of(seleccionado);
    }

    private EstadoPartida construirEstadoActual() {
        return new EstadoPartida(
                logicBoard.getFen(),
                traducirTurno(logicBoard.getSideToMove()),
                logicBoard.isKingAttacked(),
                logicBoard.isMated(),
                logicBoard.isDraw()
        );
    }

    private static Turno traducirTurno(Side side) {
        return side == Side.WHITE ? Turno.BLANCAS : Turno.NEGRAS;
    }

}
