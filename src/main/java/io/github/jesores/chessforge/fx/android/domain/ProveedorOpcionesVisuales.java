package io.github.jesores.chessforge.fx.android.domain;

import java.util.List;

/**
 * Proveedor de opciones visuales disponibles para el tablero y las piezas.
 */
public interface ProveedorOpcionesVisuales {
    List<String> obtenerTemasTablero();

    List<String> obtenerTemasPiezas();
}
