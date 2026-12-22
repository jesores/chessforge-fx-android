package io.github.jesores.chessforge.fx.android.view;

import io.github.jesores.chessforge.fx.android.viewmodel.AnalisisMotorViewModel;
import java.util.Objects;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * Barra superior compacta del tablero en modo libre para arrancar o detener
 * el motor UCI/OEX seleccionado en Ajustes.
 */
public final class BarraAnalisisSuperior extends HBox {

    public BarraAnalisisSuperior(AnalisisMotorViewModel viewModel, Runnable alAlternarMotor) {
        Objects.requireNonNull(viewModel, "viewModel no puede ser nulo");
        Objects.requireNonNull(alAlternarMotor, "alAlternarMotor no puede ser nula");

        getStyleClass().add("analysis-top-bar");
        setAlignment(Pos.CENTER_LEFT);
        setSpacing(8);

        Label estado = new Label();
        estado.getStyleClass().add("analysis-status");
        estado.textProperty().bind(viewModel.estadoTextoProperty());
        HBox.setHgrow(estado, Priority.ALWAYS);
        estado.setMaxWidth(Double.MAX_VALUE);

        MaterialIcon iconoIniciar = new MaterialIcon("mdi2p-play-outline", 18.0);
        MaterialIcon iconoDetener = new MaterialIcon("mdi2s-stop-circle-outline", 18.0);

        Button btnAlternar = new Button("Analizar", iconoIniciar);
        btnAlternar.getStyleClass().add("analysis-toggle-button");
        btnAlternar.setTooltip(new Tooltip("Iniciar o detener análisis con motor"));
        btnAlternar.setAccessibleText("Iniciar o detener análisis con motor");
        btnAlternar.setOnAction(e -> alAlternarMotor.run());

        viewModel.ejecutandoProperty().addListener((obs, ant, activo) ->
                actualizarBoton(btnAlternar, iconoIniciar, iconoDetener, Boolean.TRUE.equals(activo))
        );
        actualizarBoton(btnAlternar, iconoIniciar, iconoDetener, viewModel.isEjecutando());

        getChildren().addAll(estado, btnAlternar);
    }

    private static void actualizarBoton(
            Button boton,
            MaterialIcon iconoIniciar,
            MaterialIcon iconoDetener,
            boolean ejecutando
    ) {
        if (ejecutando) {
            boton.setText("Detener");
            boton.setGraphic(iconoDetener);
        } else {
            boton.setText("Analizar");
            boton.setGraphic(iconoIniciar);
        }
    }
}
