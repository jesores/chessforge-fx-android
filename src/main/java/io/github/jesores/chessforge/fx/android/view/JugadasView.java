package io.github.jesores.chessforge.fx.android.view;

import io.github.jesores.chessforge.fx.android.domain.JugadaRegistrada;
import io.github.jesores.chessforge.fx.android.viewmodel.PartidaViewModel;
import java.util.Objects;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Vista ligera del historial de jugadas enlazada a {@link PartidaViewModel}.
 */
public final class JugadasView extends VBox {

    public JugadasView(PartidaViewModel viewModel) {
        Objects.requireNonNull(viewModel, "viewModel no puede ser nulo");

        getStyleClass().add("section-view");
        setSpacing(12);
        setPadding(new Insets(16));

        Label titulo = new Label("Historial de jugadas");
        titulo.getStyleClass().add("section-title");

        ListView<JugadaRegistrada> lista = new ListView<>(viewModel.getHistorialJugadas());
        lista.getStyleClass().add("moves-list");
        lista.setPlaceholder(new Label("Aún no hay jugadas registradas."));
        lista.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(JugadaRegistrada item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(formatearJugada(item));
                }
            }
        });
        VBox.setVgrow(lista, Priority.ALWAYS);

        getChildren().addAll(titulo, lista);
    }

    private static String formatearJugada(JugadaRegistrada jugada) {
        int numeroTurno = (jugada.numeroPly() + 1) / 2;
        String prefijo = jugada.autor().name().equals("BLANCAS")
                ? numeroTurno + ". "
                : numeroTurno + "... ";
        return prefijo + jugada.uci();
    }
}
