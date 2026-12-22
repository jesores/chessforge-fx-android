package io.github.jesores.chessforge.fx.android.infrastructure;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import io.github.jesores.chessforge.fx.android.domain.ServicioTactica;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Implementación de {@link ServicioTactica} basada en {@code chesslib}.
 */
public final class ChesslibServicioTactica implements ServicioTactica {

    @Override
    public List<String> convertirSolucionAUci(String fen, List<String> solucionSan) {
        Objects.requireNonNull(fen, "fen no puede ser nulo");
        Objects.requireNonNull(solucionSan, "solucionSan no puede ser nulo");
        if (fen.isBlank() || solucionSan.isEmpty()) {
            return List.of();
        }
        try {
            MoveList moveList = new MoveList(fen);
            moveList.loadFromSan(String.join(" ", solucionSan));
            List<String> uci = new ArrayList<>(moveList.size());
            Board board = new Board();
            board.loadFromFen(fen);
            for (Move move : moveList) {
                if (!board.doMove(move, true)) {
                    break;
                }
                uci.add(move.toString().toLowerCase());
            }
            return List.copyOf(uci);
        } catch (RuntimeException ex) {
            return List.of();
        }
    }

    @Override
    public List<String> generarPosicionesFen(String fenInicial, List<String> jugadasUci) {
        Objects.requireNonNull(fenInicial, "fenInicial no puede ser nulo");
        Objects.requireNonNull(jugadasUci, "jugadasUci no puede ser nulo");
        List<String> posiciones = new ArrayList<>(jugadasUci.size() + 1);
        posiciones.add(fenInicial);
        if (fenInicial.isBlank() || jugadasUci.isEmpty()) {
            return List.copyOf(posiciones);
        }
        try {
            Board board = new Board();
            board.loadFromFen(fenInicial);
            for (String uci : jugadasUci) {
                Move move = new Move(uci, board.getSideToMove());
                if (!board.doMove(move, true)) {
                    break;
                }
                posiciones.add(board.getFen());
            }
        } catch (RuntimeException ignorada) {
            // Mantiene las posiciones válidas generadas hasta el momento.
        }
        return List.copyOf(posiciones);
    }
}
