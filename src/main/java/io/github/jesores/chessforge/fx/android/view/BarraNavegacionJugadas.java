package io.github.jesores.chessforge.fx.android.view;

import io.github.jesores.chessforge.fx.android.viewmodel.PartidaViewModel;
import io.github.jesores.chessforge.fx.android.viewmodel.TacticaViewModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.value.ObservableBooleanValue;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;

/**
 * Barra compacta con botones {@code << < [girar] > >>} para recorrer las jugadas
 * y girar el tablero tanto en modo análisis libre ({@link PartidaViewModel}) como en
 * entrenamiento de táctica ({@link TacticaViewModel}).
 */
public final class BarraNavegacionJugadas extends HBox {

    private final List<MaterialIcon> iconos = new ArrayList<>(5);

    public BarraNavegacionJugadas(TacticaViewModel tacticaViewModel) {
        this(tacticaViewModel, () -> { });
    }

    public BarraNavegacionJugadas(TacticaViewModel tacticaViewModel, Runnable accionGirarTablero) {
        Objects.requireNonNull(tacticaViewModel, "tacticaViewModel no puede ser nulo");
        Objects.requireNonNull(accionGirarTablero, "accionGirarTablero no puede ser nula");
        inicializar(
                tacticaViewModel.puedeRetrocederJugadaProperty(),
                tacticaViewModel.puedeAvanzarJugadaProperty(),
                tacticaViewModel::irAPrimeraJugada,
                tacticaViewModel::irAJugadaAnterior,
                accionGirarTablero,
                tacticaViewModel::irAJugadaSiguiente,
                tacticaViewModel::irAUltimaJugada
        );
    }

    public BarraNavegacionJugadas(PartidaViewModel partidaViewModel, TacticaViewModel tacticaViewModel) {
        this(partidaViewModel, tacticaViewModel, () -> { });
    }

    public BarraNavegacionJugadas(
            PartidaViewModel partidaViewModel,
            TacticaViewModel tacticaViewModel,
            Runnable accionGirarTablero
    ) {
        Objects.requireNonNull(partidaViewModel, "partidaViewModel no puede ser nulo");
        Objects.requireNonNull(tacticaViewModel, "tacticaViewModel no puede ser nulo");
        Objects.requireNonNull(accionGirarTablero, "accionGirarTablero no puede ser nula");

        BooleanBinding puedeRetroceder = Bindings.when(tacticaViewModel.entrenamientoActivoProperty())
                .then(tacticaViewModel.puedeRetrocederJugadaProperty())
                .otherwise(partidaViewModel.puedeRetrocederJugadaProperty());

        BooleanBinding puedeAvanzar = Bindings.when(tacticaViewModel.entrenamientoActivoProperty())
                .then(tacticaViewModel.puedeAvanzarJugadaProperty())
                .otherwise(partidaViewModel.puedeAvanzarJugadaProperty());

        inicializar(
                puedeRetroceder,
                puedeAvanzar,
                () -> {
                    if (tacticaViewModel.isEntrenamientoActivo()) {
                        tacticaViewModel.irAPrimeraJugada();
                    } else {
                        partidaViewModel.irAPrimeraJugada();
                    }
                },
                () -> {
                    if (tacticaViewModel.isEntrenamientoActivo()) {
                        tacticaViewModel.irAJugadaAnterior();
                    } else {
                        partidaViewModel.irAJugadaAnterior();
                    }
                },
                accionGirarTablero,
                () -> {
                    if (tacticaViewModel.isEntrenamientoActivo()) {
                        tacticaViewModel.irAJugadaSiguiente();
                    } else {
                        partidaViewModel.irAJugadaSiguiente();
                    }
                },
                () -> {
                    if (tacticaViewModel.isEntrenamientoActivo()) {
                        tacticaViewModel.irAUltimaJugada();
                    } else {
                        partidaViewModel.irAUltimaJugada();
                    }
                }
        );
    }

    private void inicializar(
            ObservableBooleanValue puedeRetroceder,
            ObservableBooleanValue puedeAvanzar,
            Runnable irInicio,
            Runnable irAnterior,
            Runnable girarTablero,
            Runnable irSiguiente,
            Runnable irFinal
    ) {
        getStyleClass().add("move-nav-bar");
        setAlignment(Pos.CENTER);
        setSpacing(6);

        Button btnInicio = crearBoton("mdi2c-chevron-double-left", "Primera jugada", irInicio);
        Button btnAnterior = crearBoton("mdi2c-chevron-left", "Jugada anterior", irAnterior);
        Button btnGirar = crearBoton("mdi2r-rotate-3d-variant", "Girar tablero", girarTablero);
        Button btnSiguiente = crearBoton("mdi2c-chevron-right", "Jugada siguiente", irSiguiente);
        Button btnFinal = crearBoton("mdi2c-chevron-double-right", "Última jugada", irFinal);

        btnInicio.disableProperty().bind(Bindings.not(puedeRetroceder));
        btnAnterior.disableProperty().bind(Bindings.not(puedeRetroceder));
        btnSiguiente.disableProperty().bind(Bindings.not(puedeAvanzar));
        btnFinal.disableProperty().bind(Bindings.not(puedeAvanzar));

        getChildren().addAll(btnInicio, btnAnterior, btnGirar, btnSiguiente, btnFinal);
    }

    private Button crearBoton(String iconLiteral, String descripcion, Runnable accion) {
        MaterialIcon icono = new MaterialIcon(iconLiteral, 20.0);
        iconos.add(icono);
        Button boton = new Button("", icono);
        boton.getStyleClass().add("move-nav-button");
        boton.setAccessibleText(descripcion);
        boton.setTooltip(new Tooltip(descripcion));
        boton.setMaxWidth(Double.MAX_VALUE);
        boton.setOnAction(e -> accion.run());
        HBox.setHgrow(boton, Priority.ALWAYS);
        return boton;
    }

    public void setIconSize(double size) {
        double tamano = Math.round(size);
        for (MaterialIcon icono : iconos) {
            icono.setIconSize(tamano);
        }
    }
}
