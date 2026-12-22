package io.github.jesores.chessforge.fx.android.domain;

import java.util.Objects;

/**
 * Snapshot inmutable del estado persistente del entrenamiento de táctica,
 * incluyendo el ejercicio en curso y el tiempo transcurrido del temporizador.
 */
public record SesionTactica(
        boolean activa,
        String setId,
        ModoOrdenTactica modoOrden,
        int indiceEjercicio,
        String fenEjercicio,
        int indiceJugada,
        int aciertos,
        int fallos,
        int intentosEjercicio,
        int pistasEjercicio,
        boolean falloEnEjercicio,
        boolean resultadoRegistrado,
        long tiempoTranscurridoMs,
        EstadoEntrenamiento estado
) {
    public static final SesionTactica INACTIVA = new SesionTactica(
            false,
            "",
            ModoOrdenTactica.SECUENCIAL,
            -1,
            "",
            0,
            0,
            0,
            0,
            0,
            false,
            false,
            0L,
            EstadoEntrenamiento.INACTIVO
    );

    public SesionTactica {
        setId = setId == null ? "" : setId;
        modoOrden = Objects.requireNonNullElse(modoOrden, ModoOrdenTactica.SECUENCIAL);
        fenEjercicio = fenEjercicio == null ? "" : fenEjercicio;
        indiceJugada = Math.max(0, indiceJugada);
        aciertos = Math.max(0, aciertos);
        fallos = Math.max(0, fallos);
        intentosEjercicio = Math.max(0, intentosEjercicio);
        pistasEjercicio = Math.max(0, pistasEjercicio);
        tiempoTranscurridoMs = Math.max(0L, tiempoTranscurridoMs);
        estado = Objects.requireNonNullElse(estado, EstadoEntrenamiento.INACTIVO);
    }
}
