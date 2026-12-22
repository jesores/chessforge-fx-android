package io.github.jesores.chessforge.fx.android.domain;

/**
 * Contrato para cargar y persistir las preferencias del usuario.
 */
public interface RepositorioPreferencias {
    PreferenciasUsuario cargar();

    void guardar(PreferenciasUsuario preferencias);
}
