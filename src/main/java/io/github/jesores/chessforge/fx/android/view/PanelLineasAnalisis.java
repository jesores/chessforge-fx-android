package io.github.jesores.chessforge.fx.android.view;

import io.github.jesores.chessforge.fx.android.domain.LineaAnalisis;
import io.github.jesores.chessforge.fx.android.viewmodel.AnalisisMotorViewModel;
import java.util.Objects;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

/**
 * Panel expandible que muestra las líneas de análisis (MultiPV) del motor UCI/OEX
 * dentro del {@code SplitPane} del tablero, aprovechando todo el alto o ancho disponible.
 */
public final class PanelLineasAnalisis extends VBox {

    public PanelLineasAnalisis(AnalisisMotorViewModel viewModel) {
        Objects.requireNonNull(viewModel, "viewModel no puede ser nulo");

        getStyleClass().add("analysis-lines-panel");
        setSpacing(4);
        setFillWidth(true);
        setMinSize(96, 72);
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        ListView<LineaAnalisis> lista = new ListView<>(viewModel.getLineas());
        lista.getStyleClass().add("analysis-lines-list");
        lista.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        lista.setPlaceholder(new Label("Inicia el motor para ver las líneas de análisis."));
        lista.setCellFactory(lv -> new ListCell<>() {
            private final Label eval = new Label();
            private final Label depth = new Label();
            private final Label pv = new Label();
            private final HBox fila = new HBox(8, eval, depth, pv);

            {
                eval.getStyleClass().add("analysis-eval");
                eval.setMinWidth(48);
                depth.getStyleClass().add("analysis-depth");
                depth.setMinWidth(34);
                pv.getStyleClass().add("analysis-pv");
                pv.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(pv, Priority.ALWAYS);
                fila.setAlignment(Pos.CENTER_LEFT);
            }

            @Override
            protected void updateItem(LineaAnalisis item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    eval.setText(item.evaluacion());
                    depth.setText("d" + item.profundidad());
                    pv.setText(item.pv());
                    setGraphic(fila);
                    setText(null);
                }
            }
        });
        VBox.setVgrow(lista, Priority.ALWAYS);

        getChildren().add(lista);
        setOrientacionHorizontal(false);
    }

    public void setOrientacionHorizontal(boolean horizontal) {
        getStyleClass().removeAll("tactic-hud-vertical", "tactic-hud-horizontal");
        getStyleClass().add(horizontal ? "tactic-hud-horizontal" : "tactic-hud-vertical");
    }
}
