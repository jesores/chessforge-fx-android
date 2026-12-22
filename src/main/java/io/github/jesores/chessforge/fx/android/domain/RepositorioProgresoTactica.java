package io.github.jesores.chessforge.fx.android.domain;

import java.util.List;

/**
 * Contrato para registrar y consultar el progreso de ejercicios tácticos.
 */
public interface RepositorioProgresoTactica {

    void registrarIntento(RegistroIntentoTactica intento);

    List<RegistroIntentoTactica> obtenerPorSet(String setId);

    default ResumenProgresoSet obtenerResumen(String setId) {
        List<RegistroIntentoTactica> registros = obtenerPorSet(setId);
        if (registros.isEmpty()) {
            return ResumenProgresoSet.VACIO;
        }
        int resueltos = 0;
        int fallidos = 0;
        int totalPistas = 0;
        long sumaTiempoMs = 0L;
        for (RegistroIntentoTactica r : registros) {
            if (r.resuelto()) {
                resueltos++;
            } else {
                fallidos++;
            }
            totalPistas += r.pistasUsadas();
            sumaTiempoMs += r.tiempoMs();
        }
        long promedio = sumaTiempoMs / registros.size();
        return new ResumenProgresoSet(registros.size(), resueltos, fallidos, promedio, totalPistas);
    }
}
