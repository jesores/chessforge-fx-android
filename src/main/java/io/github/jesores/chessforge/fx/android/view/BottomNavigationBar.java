package io.github.jesores.chessforge.fx.android.view;

import io.github.jesores.chessforge.fx.android.domain.DestinoNavegacion;
import io.github.jesores.chessforge.fx.android.viewmodel.NavegacionViewModel;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Pos;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Toggle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

/**
 * Barra de navegación inferior reutilizable estilo Material 3 construida con JavaFX estándar.
 * No depende de Gluon Glisten ni de vistas concretas.
 */
public final class BottomNavigationBar extends HBox {

    private static final double ALTURA_TACTIL = 60.0;
    private static final String CLASE_BARRA = "bottom-nav-bar";
    private static final String CLASE_ITEM = "bottom-nav-item";
    private static final String CLASE_INDICADOR = "bottom-nav-indicator";

    private final NavegacionViewModel viewModel;
    private final ToggleGroup toggleGroup = new ToggleGroup();
    private final Map<DestinoNavegacion, ToggleButton> botonesPorDestino =
            new EnumMap<>(DestinoNavegacion.class);
    private final List<MaterialIcon> iconos = new ArrayList<>();

    private final ChangeListener<Toggle> listenerToggle;
    private final ChangeListener<DestinoNavegacion> listenerDestino;
    private boolean sincronizando;

    public BottomNavigationBar(NavegacionViewModel viewModel) {
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel no puede ser nulo");

        getStyleClass().add(CLASE_BARRA);
        setAlignment(Pos.CENTER);
        setMinHeight(ALTURA_TACTIL);
        setPrefHeight(ALTURA_TACTIL);
        setFillHeight(true);
        setAccessibleText("Navegación principal");

        construirBotones();

        listenerToggle = (obs, anterior, nuevo) -> alCambiarToggle(anterior, nuevo);
        listenerDestino = (obs, anterior, nuevo) -> seleccionarEnBarra(nuevo);

        toggleGroup.selectedToggleProperty().addListener(listenerToggle);
        this.viewModel.destinoActivoProperty().addListener(listenerDestino);

        seleccionarEnBarra(this.viewModel.getDestinoActivo());
    }

    private void construirBotones() {
        for (DestinoNavegacion destino : viewModel.getDestinos()) {
            ToggleButton boton = crearBoton(destino);
            botonesPorDestino.put(destino, boton);
            getChildren().add(boton);
        }
    }

    private ToggleButton crearBoton(DestinoNavegacion destino) {
        MaterialIcon icono = new MaterialIcon(destino.iconLiteral(), 20.0);
        icono.getStyleClass().add("bottom-nav-icon");
        iconos.add(icono);

        StackPane indicador = new StackPane(icono);
        indicador.getStyleClass().add(CLASE_INDICADOR);
        indicador.setMouseTransparent(true);

        ToggleButton boton = new ToggleButton(destino.etiqueta(), indicador);
        boton.setUserData(destino);
        boton.setToggleGroup(toggleGroup);
        boton.setContentDisplay(ContentDisplay.TOP);
        boton.setAlignment(Pos.CENTER);
        boton.setMinHeight(ALTURA_TACTIL);
        boton.setPrefHeight(ALTURA_TACTIL);
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setFocusTraversable(true);
        boton.setAccessibleText(destino.descripcionAccesible());
        boton.setTooltip(new Tooltip(destino.descripcionAccesible()));
        boton.getStyleClass().add(CLASE_ITEM);

        HBox.setHgrow(boton, Priority.ALWAYS);
        return boton;
    }

    private void alCambiarToggle(Toggle anterior, Toggle nuevo) {
        if (sincronizando) {
            return;
        }
        if (nuevo == null) {
            // Impide dejar el ToggleGroup sin selección al pulsar de nuevo el botón activo.
            sincronizando = true;
            try {
                if (anterior != null) {
                    toggleGroup.selectToggle(anterior);
                } else {
                    seleccionarToggle(viewModel.getDestinoActivo());
                }
            } finally {
                sincronizando = false;
            }
            return;
        }
        if (nuevo.getUserData() instanceof DestinoNavegacion destino) {
            viewModel.navegarA(destino);
        }
    }

    private void seleccionarEnBarra(DestinoNavegacion destino) {
        if (destino == null || sincronizando) {
            return;
        }
        sincronizando = true;
        try {
            seleccionarToggle(destino);
        } finally {
            sincronizando = false;
        }
    }

    private void seleccionarToggle(DestinoNavegacion destino) {
        ToggleButton boton = botonesPorDestino.get(destino);
        if (boton != null && toggleGroup.getSelectedToggle() != boton) {
            toggleGroup.selectToggle(boton);
        }
    }

    public void setIconSize(double size) {
        double tamano = Math.round(size);
        for (MaterialIcon icono : iconos) {
            icono.setIconSize(tamano);
        }
    }

    /**
     * Libera los listeners registrados sobre el ViewModel y el ToggleGroup.
     */
    public void dispose() {
        toggleGroup.selectedToggleProperty().removeListener(listenerToggle);
        viewModel.destinoActivoProperty().removeListener(listenerDestino);
    }
}
