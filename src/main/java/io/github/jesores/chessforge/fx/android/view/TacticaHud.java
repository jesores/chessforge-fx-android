package io.github.jesores.chessforge.fx.android.view;

import io.github.jesores.chessforge.fx.android.domain.EstadoEntrenamiento;
import io.github.jesores.chessforge.fx.android.viewmodel.TacticaViewModel;
import java.util.Objects;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.beans.binding.Bindings;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.util.Duration;

/**
 * Panel compacto basado en {@link GridPane} que aparece durante el entrenamiento de táctica.
 * Mantiene todas las etiquetas alineadas a la izquierda y con dimensiones estables
 * para evitar saltos visuales al cambiar el estado del ejercicio.
 */
public final class TacticaHud extends GridPane {

    private final Timeline reloj;
    private final Label titulo;
    private final Label mensaje;
    private final Label tiempo;
    private final Label pista;

    public TacticaHud(TacticaViewModel viewModel) {
        Objects.requireNonNull(viewModel, "viewModel no puede ser nulo");

        getStyleClass().add("tactic-hud");
        setHgap(10);
        setVgap(6);

        titulo = new Label();
        titulo.getStyleClass().add("tactic-hud-title");
        titulo.setWrapText(true);
        titulo.setAlignment(Pos.CENTER_LEFT);
        titulo.textProperty().bind(Bindings.createStringBinding(() -> {
            String t = viewModel.tituloEjercicioProperty().get();
            String dif = viewModel.dificultadEjercicioProperty().get();
            if (t.isBlank()) {
                return "Táctica";
            }
            return dif.isBlank() ? t : t + " · " + dif;
        }, viewModel.tituloEjercicioProperty(), viewModel.dificultadEjercicioProperty()));

        mensaje = new Label();
        mensaje.getStyleClass().add("tactic-hud-message");
        mensaje.setWrapText(true);
        mensaje.setAlignment(Pos.CENTER_LEFT);
        mensaje.textProperty().bind(viewModel.mensajeEstadoProperty());

        reloj = new Timeline(new KeyFrame(Duration.millis(250), e -> viewModel.actualizarReloj()));
        reloj.setCycleCount(Animation.INDEFINITE);

        viewModel.estadoProperty().addListener((obs, ant, nuevo) -> {
            actualizarEstiloEstado(mensaje, nuevo);
            sincronizarReloj(viewModel.isEntrenamientoActivo(), nuevo);
        });
        viewModel.entrenamientoActivoProperty().addListener((obs, ant, activa) ->
                sincronizarReloj(Boolean.TRUE.equals(activa), viewModel.getEstado())
        );

        actualizarEstiloEstado(mensaje, viewModel.getEstado());
        sincronizarReloj(viewModel.isEntrenamientoActivo(), viewModel.getEstado());

        pista = new Label();
        pista.getStyleClass().add("tactic-hud-hint");
        pista.setWrapText(true);
        pista.setAlignment(Pos.CENTER_LEFT);
        pista.textProperty().bind(viewModel.pistaTextoProperty());
        pista.visibleProperty().bind(viewModel.pistaTextoProperty().isNotEmpty());

        tiempo = new Label();
        tiempo.getStyleClass().add("tactic-hud-progress");
        tiempo.setAlignment(Pos.CENTER_LEFT);
        tiempo.textProperty().bind(viewModel.ultimoTiempoTextoProperty());
        tiempo.visibleProperty().bind(viewModel.ultimoTiempoTextoProperty().isNotEmpty());

        getChildren().addAll(titulo, mensaje, tiempo, pista);
        setOrientacionHorizontal(false);
    }

    public void setOrientacionHorizontal(boolean horizontal) {
        getStyleClass().removeAll("tactic-hud-vertical", "tactic-hud-horizontal");
        getColumnConstraints().clear();
        setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);

        if (horizontal) {
            getStyleClass().add("tactic-hud-horizontal");
            setMinWidth(160);
            setPrefWidth(USE_COMPUTED_SIZE);
            setMinHeight(72);
            setPrefHeight(USE_COMPUTED_SIZE);

            ColumnConstraints colUnica = new ColumnConstraints();
            colUnica.setPercentWidth(100);
            colUnica.setFillWidth(true);
            getColumnConstraints().add(colUnica);

            mensaje.setMinHeight(36);
            pista.setMinHeight(32);
            tiempo.setMinHeight(18);

            ubicar(titulo, 0, 0, 1);
            ubicar(mensaje, 0, 1, 1);
            ubicar(tiempo, 0, 2, 1);
            ubicar(pista, 0, 3, 1);
        } else {
            getStyleClass().add("tactic-hud-vertical");
            setMinWidth(96);
            setPrefWidth(USE_COMPUTED_SIZE);
            setMinHeight(86);
            setPrefHeight(USE_COMPUTED_SIZE);

            ColumnConstraints colUnica = new ColumnConstraints();
            colUnica.setPercentWidth(100);
            colUnica.setFillWidth(true);
            colUnica.setHalignment(HPos.LEFT);
            getColumnConstraints().add(colUnica);

            mensaje.setMinHeight(24);
            tiempo.setMinHeight(18);
            pista.setMinHeight(20);

            ubicar(titulo, 0, 0, 1);
            ubicar(mensaje, 0, 1, 1);
            ubicar(tiempo, 0, 2, 1);
            ubicar(pista, 0, 3, 1);
        }
    }

    private static void ubicar(javafx.scene.Node nodo, int columna, int fila, int colSpan) {
        GridPane.setConstraints(nodo, columna, fila, colSpan, 1);
        GridPane.setHalignment(nodo, HPos.LEFT);
        GridPane.setValignment(nodo, VPos.CENTER);
    }

    private void sincronizarReloj(boolean activo, EstadoEntrenamiento estado) {
        boolean debeCorrer = activo
                && (estado == EstadoEntrenamiento.EN_CURSO || estado == EstadoEntrenamiento.FALLO);
        if (debeCorrer) {
            if (reloj.getStatus() != Animation.Status.RUNNING) {
                reloj.play();
            }
        } else {
            reloj.stop();
        }
    }

    public void dispose() {
        reloj.stop();
    }

    private static void actualizarEstiloEstado(Label label, EstadoEntrenamiento estado) {
        label.getStyleClass().removeAll("tactic-ok", "tactic-error");
        if (estado == EstadoEntrenamiento.RESUELTO || estado == EstadoEntrenamiento.COMPLETADO) {
            label.getStyleClass().add("tactic-ok");
        } else if (estado == EstadoEntrenamiento.FALLO) {
            label.getStyleClass().add("tactic-error");
        }
    }
}
