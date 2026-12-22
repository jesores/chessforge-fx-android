package io.github.jesores.chessforge.fx.android.domain;

import java.util.List;

/**
 * Contrato para convertir y validar soluciones tácticas desde SAN hacia UCI.
 */
public interface ServicioTactica {
    List<String> convertirSolucionAUci(String fen, List<String> solucionSan);

    List<String> generarPosicionesFen(String fenInicial, List<String> jugadasUci);
}
