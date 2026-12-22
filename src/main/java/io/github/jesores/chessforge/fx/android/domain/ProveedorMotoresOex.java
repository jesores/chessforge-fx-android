package io.github.jesores.chessforge.fx.android.domain;

import java.util.List;

/**
 * Contrato para descubrir motores UCI compatibles con Open Exchange (OEX).
 */
@FunctionalInterface
public interface ProveedorMotoresOex {
    List<MotorOex> descubrirMotores();
}
