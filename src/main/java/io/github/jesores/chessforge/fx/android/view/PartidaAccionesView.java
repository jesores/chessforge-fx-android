package io.github.jesores.chessforge.fx.android.view;

import io.github.jesores.chessforge.fx.android.domain.Turno;
import io.github.jesores.chessforge.fx.android.viewmodel.PartidaViewModel;
import java.util.Objects;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/**
 * Vista ligera de controles y estado de la partida actual.
 */
public final class PartidaAccionesView extends VBox {

    public PartidaAccionesView(PartidaViewModel viewModel, Runnable accionGirarTablero) {
        Objects.requireNonNull(viewModel, "viewModel no puede ser nulo");
        Objects.requireNonNull(accionGirarTablero, "accionGirarTablero no puede ser nula");

        getStyleClass().add("section-view");
        setSpacing(12);
        setPadding(new Insets(16));

        Label titulo = new Label("Partida");
        titulo.getStyleClass().add("section-title");

        Label estadoLabel = new Label();
        estadoLabel.getStyleClass().add("section-subtitle");
        estadoLabel.textProperty().bind(Bindings.createStringBinding(() -> {
            if (viewModel.isJaqueMate()) {
                return "Estado: Jaque mate";
            }
            if (viewModel.isTablas()) {
                return "Estado: Tablas";
            }
            String turnoTexto = viewModel.getTurno() == Turno.BLANCAS ? "Blancas" : "Negras";
            return viewModel.isEnJaque()
                    ? "Turno: " + turnoTexto + " (en jaque)"
                    : "Turno: " + turnoTexto;
        }, viewModel.turnoProperty(), viewModel.enJaqueProperty(),
                viewModel.jaqueMateProperty(), viewModel.tablasProperty()));

        Label fenTitulo = new Label("FEN actual");
        fenTitulo.getStyleClass().add("section-label");

        TextField fenField = new TextField();
        fenField.setEditable(false);
        fenField.textProperty().bind(viewModel.fenProperty());

        Button btnGirar = crearBoton("Girar tablero", "mdi2r-rotate-3d-variant", accionGirarTablero);
        Button btnDeshacer = crearBoton("Deshacer jugada", "mdi2u-undo-variant", viewModel::deshacerUltimaJugada);
        Button btnReiniciar = crearBoton("Reiniciar partida", "mdi2r-restart", viewModel::reiniciarPartida);

        getChildren().addAll(titulo, estadoLabel, fenTitulo, fenField, btnGirar, btnDeshacer, btnReiniciar);
    }

    private static Button crearBoton(String texto, String iconLiteral, Runnable accion) {
        MaterialIcon icono = new MaterialIcon(iconLiteral);
        Button boton = new Button(texto, icono);
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.getStyleClass().add("section-action-button");
        boton.setOnAction(e -> accion.run());
        return boton;
    }
}
