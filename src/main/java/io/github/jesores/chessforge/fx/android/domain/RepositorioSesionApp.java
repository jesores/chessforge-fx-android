package io.github.jesores.chessforge.fx.android.domain;

/**
 * Puerto de persistencia para el estado de sesión de la aplicación.
 */
public interface RepositorioSesionApp {

    EstadoSesionApp cargar();

    void guardar(EstadoSesionApp sesion);
}
