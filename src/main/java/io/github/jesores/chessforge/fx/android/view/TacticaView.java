package io.github.jesores.chessforge.fx.android.view;

import io.github.jesores.chessforge.fx.android.domain.ModoOrdenTactica;
import io.github.jesores.chessforge.fx.android.domain.SetTactica;
import io.github.jesores.chessforge.fx.android.viewmodel.TacticaViewModel;
import java.util.Objects;
import javafx.beans.binding.Bindings;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.VBox;

/**
 * Vista de configuración del entrenamiento táctico.
 * Permite elegir el set .fns, orden y opciones antes de pasar al tablero.
 */
public final class TacticaView extends ScrollPane {

    public TacticaView(
            TacticaViewModel viewModel,
            Runnable irATablero
    ) {
        Objects.requireNonNull(viewModel, "viewModel no puede ser nulo");
        Objects.requireNonNull(irATablero, "irATablero no puede ser nula");

        getStyleClass().add("settings-scroll");
        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);

        VBox contenedor = new VBox(14);
        contenedor.getStyleClass().add("section-view");
        contenedor.setPadding(new Insets(16));

        Label titulo = new Label("Entrenamiento de táctica");
        titulo.getStyleClass().add("section-title");

        Label descripcion = new Label("Selecciona un set de ejercicios para iniciar la práctica en el tablero.");
        descripcion.setWrapText(true);
        descripcion.getStyleClass().add("section-subtitle");

        ComboBox<SetTactica> comboSet = new ComboBox<>(viewModel.getSetsDisponibles());
        comboSet.setMaxWidth(Double.MAX_VALUE);
        comboSet.valueProperty().bindBidirectional(viewModel.setSeleccionadoProperty());
        comboSet.setAccessibleText("Set de táctica");

        ComboBox<ModoOrdenTactica> comboOrden = new ComboBox<>(viewModel.getModosOrden());
        comboOrden.setMaxWidth(Double.MAX_VALUE);
        comboOrden.valueProperty().bindBidirectional(viewModel.modoOrdenProperty());
        comboOrden.setAccessibleText("Orden de ejercicios");

        CheckBox chkPistas = new CheckBox("Habilitar pistas");
        chkPistas.selectedProperty().bindBidirectional(viewModel.pistasHabilitadasProperty());

        CheckBox chkAutoRespuesta = new CheckBox("Respuesta automática del oponente");
        chkAutoRespuesta.selectedProperty().bindBidirectional(viewModel.respuestaAutomaticaProperty());

        Label resumenGuardado = new Label();
        resumenGuardado.getStyleClass().add("section-subtitle");
        resumenGuardado.setWrapText(true);
        resumenGuardado.textProperty().bind(viewModel.resumenProgresoSetProperty());
        VBox grupoProgreso = crearCampo("Progreso guardado", resumenGuardado);

        VBox grupoOpciones = new VBox(10, chkPistas, chkAutoRespuesta);
        grupoOpciones.getStyleClass().add("settings-group");

        Button btnIniciar = new Button("Iniciar entrenamiento", new MaterialIcon("mdi2p-play-outline"));
        btnIniciar.setMaxWidth(Double.MAX_VALUE);
        btnIniciar.getStyleClass().addAll("section-action-button", "tactic-start-button");
        btnIniciar.setOnAction(e -> {
            if (viewModel.iniciarEntrenamiento()) {
                irATablero.run();
            }
        });

        Label resumenActivo = new Label();
        resumenActivo.getStyleClass().add("section-subtitle");
        resumenActivo.setWrapText(true);
        resumenActivo.visibleProperty().bind(viewModel.entrenamientoActivoProperty());
        resumenActivo.managedProperty().bind(viewModel.entrenamientoActivoProperty());
        resumenActivo.textProperty().bind(Bindings.createStringBinding(
                () -> "Sesión activa · " + viewModel.progresoTextoProperty().get()
                        + " · Aciertos: " + viewModel.aciertosProperty().get()
                        + " · Fallos: " + viewModel.fallosProperty().get(),
                viewModel.progresoTextoProperty(),
                viewModel.aciertosProperty(),
                viewModel.fallosProperty()
        ));

        Button btnVolver = new Button("Volver al tablero", new MaterialIcon("mdi2c-checkerboard"));
        btnVolver.setMaxWidth(Double.MAX_VALUE);
        btnVolver.getStyleClass().add("section-action-button");
        btnVolver.visibleProperty().bind(viewModel.entrenamientoActivoProperty());
        btnVolver.managedProperty().bind(viewModel.entrenamientoActivoProperty());
        btnVolver.setOnAction(e -> irATablero.run());

        Button btnDetener = new Button("Detener sesión", new MaterialIcon("mdi2s-stop-circle-outline"));
        btnDetener.setMaxWidth(Double.MAX_VALUE);
        btnDetener.getStyleClass().add("section-action-button");
        btnDetener.visibleProperty().bind(viewModel.entrenamientoActivoProperty());
        btnDetener.managedProperty().bind(viewModel.entrenamientoActivoProperty());
        btnDetener.setOnAction(e -> viewModel.detenerEntrenamiento());

        Label mensaje = new Label();
        mensaje.getStyleClass().add("settings-status");
        mensaje.setWrapText(true);
        mensaje.textProperty().bind(viewModel.mensajeEstadoProperty());

        contenedor.getChildren().addAll(
                titulo,
                descripcion,
                crearCampo("Set de ejercicios", comboSet),
                crearCampo("Orden", comboOrden),
                grupoProgreso,
                grupoOpciones,
                btnIniciar,
                resumenActivo,
                btnVolver,
                btnDetener,
                mensaje
        );

        setContent(contenedor);
    }

    private static VBox crearCampo(String texto, javafx.scene.Node control) {
        Label etiqueta = new Label(texto);
        etiqueta.getStyleClass().add("section-label");
        VBox grupo = new VBox(6, etiqueta, control);
        grupo.getStyleClass().add("settings-group");
        return grupo;
    }
}
