package io.github.jesores.chessforge.fx.android.domain;

import java.util.List;

/**
 * Contrato para listar conjuntos tácticos y cargar sus ejercicios bajo demanda.
 */
public interface RepositorioTacticas {
    List<SetTactica> listarSets();

    List<EjercicioTactica> cargarEjercicios(SetTactica set);
}
