package io.github.jesores.chessforge.fx.android.infrastructure;

import io.github.jesores.chessboard.fx.view.ResourceScanner;
import io.github.jesores.chessforge.fx.android.domain.ProveedorOpcionesVisuales;
import java.util.List;

/**
 * Obtiene los temas de tablero y conjuntos de piezas desde {@code chessboard-fx-view},
 * con respaldo estático para entornos empaquetados (Android / native-image).
 */
public final class ChessboardOpcionesVisuales implements ProveedorOpcionesVisuales {

    private static final List<String> TABLEROS_RESPALDO = List.of(
            "aquamarine.css",
            "coral.css",
            "emeraldmarble.css",
            "gray.css",
            "green.css",
            "metal.css",
            "purple.css",
            "soft_blue.css",
            "teal.css",
            "wood.css"
    );

    private static final List<String> PIEZAS_RESPALDO = List.of(
            "Cburnett",
            "Forge",
            "Merida",
            "Montreal",
            "Staunty",
            "cm5000",
            "kosal",
            "light"
    );

    @Override
    public List<String> obtenerTemasTablero() {
        try {
            List<String> detectados = ResourceScanner.getBoardThemes();
            if (detectados != null && !detectados.isEmpty()) {
                return List.copyOf(detectados);
            }
        } catch (RuntimeException ignorada) {
            // Usa la lista conocida incluida en chessboard-fx-view.
        }
        return TABLEROS_RESPALDO;
    }

    @Override
    public List<String> obtenerTemasPiezas() {
        try {
            List<String> detectados = ResourceScanner.getPieceSets();
            if (detectados != null && !detectados.isEmpty()) {
                return List.copyOf(detectados);
            }
        } catch (RuntimeException ignorada) {
            // Usa la lista conocida incluida en chessboard-fx-view.
        }
        return PIEZAS_RESPALDO;
    }
}
