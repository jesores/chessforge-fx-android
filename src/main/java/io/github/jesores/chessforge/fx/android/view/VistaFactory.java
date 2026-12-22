package io.github.jesores.chessforge.fx.android.view;

import io.github.jesores.chessforge.fx.android.domain.DestinoNavegacion;
import javafx.scene.Node;

/**
 * Fábrica de vistas bajo demanda para desacoplar {@link MainView} de las vistas hijas.
 */
@FunctionalInterface
public interface VistaFactory {
    Node crearVista(DestinoNavegacion destino);
}
