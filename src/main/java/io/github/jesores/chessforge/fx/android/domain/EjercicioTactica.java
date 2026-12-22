package io.github.jesores.chessforge.fx.android.domain;

import java.util.List;
import java.util.Objects;

/**
 * Representa un ejercicio táctico individual leído desde un archivo .fns.
 */
public record EjercicioTactica(
        String fen,
        String titulo,
        String subtitulo,
        String dificultad,
        List<String> solucionSan
) {
    public EjercicioTactica {
        Objects.requireNonNull(fen, "fen no puede ser nulo");
        if (fen.isBlank()) {
            throw new IllegalArgumentException("fen no puede estar vacío");
        }
        titulo = titulo == null ? "" : titulo;
        subtitulo = subtitulo == null ? "" : subtitulo;
        dificultad = dificultad == null ? "" : dificultad;
        solucionSan = List.copyOf(Objects.requireNonNull(solucionSan, "solucionSan no puede ser nulo"));
    }

    public Turno turnoInicial() {
        String[] partes = fen.trim().split("\\s+");
        if (partes.length > 1 && "b".equalsIgnoreCase(partes[1])) {
            return Turno.NEGRAS;
        }
        return Turno.BLANCAS;
    }
}
