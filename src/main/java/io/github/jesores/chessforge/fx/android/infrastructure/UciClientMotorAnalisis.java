package io.github.jesores.chessforge.fx.android.infrastructure;

import com.github.bhlangonijr.chesslib.Board;
import com.github.bhlangonijr.chesslib.Side;
import com.github.bhlangonijr.chesslib.move.Move;
import com.github.bhlangonijr.chesslib.move.MoveList;
import io.github.jesores.chessforge.fx.android.domain.ConfiguracionMotor;
import io.github.jesores.chessforge.fx.android.domain.LineaAnalisis;
import io.github.jesores.chessforge.fx.android.domain.MotorAnalisis;
import io.github.jesores.uci.api.AsyncUciClient;
import io.github.jesores.uci.model.Info;
import io.github.jesores.uci.model.Limit;
import io.github.jesores.uci.model.Position;
import io.github.jesores.uci.model.Score;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Consumer;

/**
 * Adaptador de {@link MotorAnalisis} basado en {@code com.github.jesores:uci-client}.
 * Convierte las variantes principales (PV) de UCI a notación SAN legible mediante {@code chesslib}.
 */
public final class UciClientMotorAnalisis implements MotorAnalisis {

    private final AtomicBoolean activo = new AtomicBoolean(false);
    private final AtomicLong generacionAnalisis = new AtomicLong(0);
    private AsyncUciClient cliente;
    private CompletableFuture<Void> busquedaEnCurso = CompletableFuture.completedFuture(null);
    private int profundidadMaxima = 18;
    private Consumer<LineaAnalisis> ultimoReceptorLineas;

    @Override
    public synchronized void iniciar(
            ConfiguracionMotor configuracion,
            Consumer<LineaAnalisis> alRecibirLinea,
            Consumer<String> alCambiarEstado
    ) {
        Objects.requireNonNull(configuracion, "configuracion no puede ser nula");
        Objects.requireNonNull(alRecibirLinea, "alRecibirLinea no puede ser nulo");
        Objects.requireNonNull(alCambiarEstado, "alCambiarEstado no puede ser nulo");

        detener();

        try {
            Path ejecutable = Path.of(configuracion.motor().rutaEjecutable());
            AsyncUciClient nuevoCliente = AsyncUciClient.open(ejecutable).join();
            nuevoCliente.setOption("Threads", Integer.toString(configuracion.hilos())).join();
            nuevoCliente.setOption("Hash", Integer.toString(configuracion.hashMb())).join();
            nuevoCliente.setOption("MultiPV", Integer.toString(configuracion.lineasAnalisis())).join();
            nuevoCliente.newGame().join();
            nuevoCliente.ping().join();

            this.cliente = nuevoCliente;
            this.profundidadMaxima = configuracion.profundidadMaxima();
            this.busquedaEnCurso = CompletableFuture.completedFuture(null);
            this.activo.set(true);
            alCambiarEstado.accept("Analizando · " + configuracion.motor().nombre());
            this.ultimoReceptorLineas = alRecibirLinea;
        } catch (RuntimeException ex) {
            this.activo.set(false);
            detener();
            alCambiarEstado.accept("No se pudo iniciar el motor: " + ex.getMessage());
        }
    }

    @Override
    public synchronized void analizarPosicion(String fen) {
        if (!estaActivo() || fen == null || fen.isBlank() || ultimoReceptorLineas == null) {
            return;
        }
        String fenLimpio = fen.trim();
        long gen = generacionAnalisis.incrementAndGet();
        Consumer<LineaAnalisis> receptor = this.ultimoReceptorLineas;
        AsyncUciClient c = this.cliente;
        int depthMax = this.profundidadMaxima;

        // Encadena stop() -> play() para evitar búsquedas solapadas o líneas alternadas.
        CompletableFuture<Void> previo = this.busquedaEnCurso;
        this.busquedaEnCurso = c.stop()
                .exceptionally(ex -> null)
                .thenCompose(ignored -> previo.exceptionally(ex -> null))
                .thenCompose(ignored -> {
                    if (!activo.get() || generacionAnalisis.get() != gen || !c.isOpen()) {
                        return CompletableFuture.completedFuture(null);
                    }
                    Limit limite = Limit.depth(depthMax);
                    return c.play(Position.fen(fenLimpio), limite, info -> {
                        if (!activo.get() || generacionAnalisis.get() != gen) {
                            return;
                        }
                        LineaAnalisis linea = mapearInfo(fenLimpio, info);
                        if (linea != null) {
                            receptor.accept(linea);
                        }
                    }).thenApply(r -> (Void) null).exceptionally(ex -> null);
                });
    }

    @Override
    public synchronized void detener() {
        activo.set(false);
        generacionAnalisis.incrementAndGet();
        ultimoReceptorLineas = null;
        if (cliente != null) {
            AsyncUciClient cerrar = cliente;
            cliente = null;
            try {
                cerrar.stop().exceptionally(ex -> null);
            } finally {
                try {
                    cerrar.close();
                } catch (RuntimeException ignorada) {
                    // Cierre seguro si el motor ya había terminado.
                }
            }
        }
        busquedaEnCurso = CompletableFuture.completedFuture(null);
    }

    @Override
    public boolean estaActivo() {
        return activo.get() && cliente != null && cliente.isOpen();
    }

    static LineaAnalisis mapearInfo(String fen, Info info) {
        if (info == null || info.pv().isEmpty()) {
            return null;
        }
        int multipv = info.multipv().orElse(1);
        int profundidad = info.depth().orElse(0);
        boolean turnoNegras = esTurnoNegras(fen);
        String eval = info.score()
                .map(score -> formatearEvaluacion(score, turnoNegras))
                .orElse("0.00");
        String pvSan = convertirPvASan(fen, info.pv());
        if (pvSan.isBlank()) {
            return null;
        }
        return new LineaAnalisis(multipv, profundidad, eval, pvSan);
    }

    static boolean esTurnoNegras(String fen) {
        if (fen == null || fen.isBlank()) {
            return false;
        }
        String[] partes = fen.trim().split("\\s+");
        return partes.length > 1 && "b".equalsIgnoreCase(partes[1]);
    }

    static String formatearEvaluacion(Score score, boolean turnoNegras) {
        if (score instanceof Score.Cp cp) {
            long centipeones = turnoNegras ? -(long) cp.value() : cp.value();
            if (centipeones == 0L) {
                return "0.00";
            }
            return String.format(Locale.ROOT, "%+.2f", centipeones / 100.0);
        }
        if (score instanceof Score.Mate mate) {
            long jugadasMate = turnoNegras ? -(long) mate.moves() : mate.moves();
            if (jugadasMate == 0L) {
                return turnoNegras ? "+M0" : "-M0";
            }
            return (jugadasMate > 0L ? "+M" : "-M") + Math.abs(jugadasMate);
        }
        return "0.00";
    }

    static String convertirPvASan(String fen, List<String> jugadasUci) {
        if (fen == null || fen.isBlank() || jugadasUci == null || jugadasUci.isEmpty()) {
            return "";
        }
        try {
            Board board = new Board();
            board.loadFromFen(fen);
            boolean empiezaNegras = board.getSideToMove() == Side.BLACK;
            int numeroInicial = board.getMoveCounter();

            MoveList moveList = new MoveList(fen);
            for (String uci : jugadasUci) {
                Move move = new Move(uci, board.getSideToMove());
                if (!board.doMove(move, true)) {
                    break;
                }
                moveList.add(move);
            }
            if (moveList.isEmpty()) {
                return String.join(" ", jugadasUci);
            }
            String[] sans = moveList.toSanArray();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < sans.length; i++) {
                if (i > 0) {
                    sb.append(' ');
                }
                boolean esBlancas = empiezaNegras ? (i % 2 == 1) : (i % 2 == 0);
                int numeroTurno = numeroInicial + (empiezaNegras ? (i + 1) / 2 : i / 2);
                if (esBlancas) {
                    sb.append(numeroTurno).append(". ").append(sans[i]);
                } else if (i == 0) {
                    sb.append(numeroTurno).append("... ").append(sans[i]);
                } else {
                    sb.append(sans[i]);
                }
            }
            return sb.toString();
        } catch (RuntimeException ex) {
            return String.join(" ", jugadasUci);
        }
    }
}
