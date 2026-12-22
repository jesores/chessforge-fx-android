package io.github.jesores.chessforge.fx.android.domain;

import java.util.function.Consumer;

/**
 * Contrato para controlar un motor de ajedrez UCI en modo análisis.
 */
public interface MotorAnalisis {
    void iniciar(
            ConfiguracionMotor configuracion,
            Consumer<LineaAnalisis> alRecibirLinea,
            Consumer<String> alCambiarEstado
    );

    void analizarPosicion(String fen);

    void detener();

    boolean estaActivo();
}
