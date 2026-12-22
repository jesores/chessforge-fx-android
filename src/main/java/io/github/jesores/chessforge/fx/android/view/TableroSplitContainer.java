package io.github.jesores.chessforge.fx.android.view;

import io.github.jesores.chessboard.fx.view.ChessBoard;
import io.github.jesores.chessforge.fx.android.domain.PreferenciasUsuario;
import io.github.jesores.chessforge.fx.android.domain.TamanoDivisor;
import io.github.jesores.chessforge.fx.android.viewmodel.AjustesViewModel;
import io.github.jesores.chessforge.fx.android.viewmodel.AnalisisMotorViewModel;
import io.github.jesores.chessforge.fx.android.viewmodel.PartidaViewModel;
import io.github.jesores.chessforge.fx.android.viewmodel.TacticaViewModel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.event.EventTarget;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.TouchEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Contenedor por composición que organiza la columna del tablero y el panel secundario
 * (análisis o HUD de táctica) dentro de un {@link SplitPane} adaptable a la orientación
 * y sincronizado con las preferencias persistentes del usuario.
 */
final class TableroSplitContainer {

    private static final double LADO_MINIMO_TABLERO = 110.0;
    private static final double MIN_COLUMNA_TABLERO = 185.0;
    private static final double MIN_ANCHO_SECUNDARIO = 96.0;
    private static final double MIN_ALTO_SECUNDARIO = 86.0;
    private static final Duration DEBOUNCE_GUARDADO_DIVISOR = Duration.millis(250);

    private final AjustesViewModel ajustesViewModel;
    private final SplitPane splitPane = new SplitPane();
    private final VBox columnaTablero;
    private final BarraAnalisisSuperior barraAnalisisSuperior;
    private final HBox barraSuperiorTablero;
    private final StackPane contenedorTablero;
    private final BarraNavegacionJugadas barraNavegacionJugadas;
    private final StackPane contenedorSecundario;
    private final PanelLineasAnalisis panelLineasAnalisis;
    private final TacticaHud tacticaHud;
    private final ChessBoard chessBoard;
    private final List<MaterialIcon> iconosSuperiores = new ArrayList<>(5);
    private final PauseTransition debounceGuardado = new PauseTransition(DEBOUNCE_GUARDADO_DIVISOR);
    private final ChangeListener<Number> listenerPrefVertical;
    private final ChangeListener<Number> listenerPrefHorizontal;
    private final ChangeListener<TamanoDivisor> listenerTamanoDivisor;

    private Boolean esVertical;
    private double ultimoAncho;
    private double ultimoAlto;
    private boolean arrastrandoDivisorUsuario;
    private boolean tieneGuardadoPendiente;
    private boolean orientacionPendienteVertical;
    private double posicionPendienteGuardado;

    TableroSplitContainer(
            PartidaViewModel partidaViewModel,
            TacticaViewModel tacticaViewModel,
            AnalisisMotorViewModel analisisMotorViewModel,
            AjustesViewModel ajustesViewModel,
            Runnable alAlternarMotor
    ) {
        Objects.requireNonNull(partidaViewModel, "partidaViewModel no puede ser nulo");
        Objects.requireNonNull(tacticaViewModel, "tacticaViewModel no puede ser nulo");
        Objects.requireNonNull(analisisMotorViewModel, "analisisMotorViewModel no puede ser nulo");
        this.ajustesViewModel = Objects.requireNonNull(ajustesViewModel, "ajustesViewModel no puede ser nulo");
        Objects.requireNonNull(alAlternarMotor, "alAlternarMotor no puede ser nula");

        chessBoard = new ChessBoard();
        chessBoard.setAutoMove(false);
        chessBoard.setPosition(partidaViewModel.getFen());
        chessBoard.setFocusTraversable(true);
        chessBoard.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> chessBoard.requestFocus());

        barraSuperiorTablero = construirBarraSuperiorTactica(tacticaViewModel);
        barraAnalisisSuperior = new BarraAnalisisSuperior(analisisMotorViewModel, alAlternarMotor);
        barraAnalisisSuperior.visibleProperty().bind(tacticaViewModel.entrenamientoActivoProperty().not());
        barraAnalisisSuperior.managedProperty().bind(tacticaViewModel.entrenamientoActivoProperty().not());

        barraNavegacionJugadas = new BarraNavegacionJugadas(
                partidaViewModel,
                tacticaViewModel,
                chessBoard::flipBoard
        );

        contenedorTablero = new StackPane(chessBoard);
        contenedorTablero.setAlignment(Pos.CENTER);
        contenedorTablero.setMinSize(LADO_MINIMO_TABLERO, LADO_MINIMO_TABLERO);
        VBox.setVgrow(contenedorTablero, Priority.ALWAYS);

        columnaTablero = new VBox(
                barraAnalisisSuperior,
                barraSuperiorTablero,
                contenedorTablero,
                barraNavegacionJugadas
        );
        columnaTablero.setAlignment(Pos.CENTER);
        columnaTablero.setMinSize(MIN_COLUMNA_TABLERO, MIN_COLUMNA_TABLERO);

        panelLineasAnalisis = new PanelLineasAnalisis(analisisMotorViewModel);
        tacticaHud = new TacticaHud(tacticaViewModel);

        contenedorSecundario = new StackPane();
        contenedorSecundario.setAlignment(Pos.TOP_LEFT);
        contenedorSecundario.setMinSize(MIN_ANCHO_SECUNDARIO, MIN_ALTO_SECUNDARIO);
        contenedorSecundario.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        SplitPane.setResizableWithParent(contenedorSecundario, false);

        splitPane.getStyleClass().add("board-split-pane");
        splitPane.setOrientation(Orientation.VERTICAL);
        double inicialVertical = ajustesViewModel.getDivisorVertical();
        splitPane.setDividerPositions(PreferenciasUsuario.esDivisorPersonalizado(inicialVertical)
                ? inicialVertical : 0.66);
        splitPane.getItems().addAll(columnaTablero, contenedorSecundario);

        configurarPersistenciaDivisor();

        listenerPrefVertical = (obs, ant, nuevo) -> sincronizarCambioExternoPreferencia(true);
        listenerPrefHorizontal = (obs, ant, nuevo) -> sincronizarCambioExternoPreferencia(false);
        listenerTamanoDivisor = (obs, ant, nuevo) -> aplicarTamanoDivisor(nuevo);
        this.ajustesViewModel.divisorVerticalProperty().addListener(listenerPrefVertical);
        this.ajustesViewModel.divisorHorizontalProperty().addListener(listenerPrefHorizontal);
        this.ajustesViewModel.tamanoDivisorProperty().addListener(listenerTamanoDivisor);
        aplicarTamanoDivisor(this.ajustesViewModel.getTamanoDivisor());

        contenedorTablero.widthProperty().addListener((obs, ant, nuevo) -> ajustarLadoTablero());
        contenedorTablero.heightProperty().addListener((obs, ant, nuevo) -> ajustarLadoTablero());
        contenedorTablero.insetsProperty().addListener((obs, ant, nuevo) -> ajustarLadoTablero());

        actualizarModoSecundario(tacticaViewModel.isEntrenamientoActivo());
    }

    private void configurarPersistenciaDivisor() {
        debounceGuardado.setOnFinished(e -> confirmarGuardadoPendiente());

        splitPane.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (esObjetivoDivisor(e.getTarget())) {
                arrastrandoDivisorUsuario = true;
            }
        });
        splitPane.addEventFilter(TouchEvent.TOUCH_PRESSED, e -> {
            if (esObjetivoDivisor(e.getTarget())) {
                arrastrandoDivisorUsuario = true;
            }
        });
        splitPane.addEventFilter(MouseEvent.MOUSE_RELEASED, e -> finalizarArrastreDivisor());
        splitPane.addEventFilter(TouchEvent.TOUCH_RELEASED, e -> finalizarArrastreDivisor());

        SplitPane.Divider divisor = splitPane.getDividers().get(0);
        divisor.positionProperty().addListener((obs, ant, nueva) -> {
            ajustarLadoTablero();
            if (arrastrandoDivisorUsuario && esVertical != null) {
                orientacionPendienteVertical = esVertical;
                posicionPendienteGuardado = nueva.doubleValue();
                tieneGuardadoPendiente = true;
                debounceGuardado.playFromStart();
            }
        });
    }

    private void finalizarArrastreDivisor() {
        if (!arrastrandoDivisorUsuario) {
            return;
        }
        arrastrandoDivisorUsuario = false;
        if (esVertical != null && !splitPane.getDividers().isEmpty()) {
            orientacionPendienteVertical = esVertical;
            posicionPendienteGuardado = splitPane.getDividers().get(0).getPosition();
            tieneGuardadoPendiente = true;
        }
        debounceGuardado.stop();
        confirmarGuardadoPendiente();
    }

    private void confirmarGuardadoPendiente() {
        if (!tieneGuardadoPendiente) {
            return;
        }
        tieneGuardadoPendiente = false;
        ajustesViewModel.guardarPosicionDivisor(orientacionPendienteVertical, posicionPendienteGuardado);
    }

    private void sincronizarCambioExternoPreferencia(boolean cambioVertical) {
        if (arrastrandoDivisorUsuario || esVertical == null || esVertical != cambioVertical) {
            return;
        }
        double objetivo = calcularPosicionObjetivo(esVertical, ultimoAncho, ultimoAlto);
        if (!splitPane.getDividers().isEmpty()
                && Math.abs(splitPane.getDividers().get(0).getPosition() - objetivo) >= 0.005) {
            aplicarDivisorProgramatico(esVertical, objetivo);
        }
    }

    private boolean esObjetivoDivisor(EventTarget target) {
        if (!(target instanceof Node nodo)) {
            return false;
        }
        Node cursor = nodo;
        while (cursor != null && cursor != splitPane) {
            if (cursor.getStyleClass().contains("split-pane-divider")) {
                return true;
            }
            cursor = cursor.getParent();
        }
        return false;
    }

    private HBox construirBarraSuperiorTactica(TacticaViewModel tacticaViewModel) {
        MaterialIcon iconoReloj = new MaterialIcon("mdi2t-timer-outline", 16.0);
        iconoReloj.getStyleClass().add("tactic-hud-timer-icon");
        iconosSuperiores.add(iconoReloj);

        Label timerLabel = new Label();
        timerLabel.getStyleClass().add("tactic-hud-timer");
        timerLabel.textProperty().bind(tacticaViewModel.tiempoTranscurridoTextoProperty());
        timerLabel.setAccessibleText("Tiempo transcurrido");

        Label progresoLabel = new Label();
        progresoLabel.getStyleClass().add("tactic-hud-progress");
        progresoLabel.textProperty().bind(tacticaViewModel.progresoTextoProperty());

        HBox barra = new HBox(8, iconoReloj, timerLabel, progresoLabel);
        barra.getStyleClass().add("board-top-bar");
        barra.setAlignment(Pos.CENTER_LEFT);
        barra.visibleProperty().bind(tacticaViewModel.entrenamientoActivoProperty());
        barra.managedProperty().bind(tacticaViewModel.entrenamientoActivoProperty());

        Region espacioSuperior = new Region();
        HBox.setHgrow(espacioSuperior, Priority.ALWAYS);

        Button btnPista = crearBotonIconoSuperior("mdi2l-lightbulb-outline", "Pista", tacticaViewModel::mostrarPista);
        btnPista.disableProperty().bind(tacticaViewModel.pistasHabilitadasProperty().not());

        Button btnAnterior = crearBotonIconoSuperior(
                "mdi2s-skip-previous-outline", "Anterior", tacticaViewModel::anteriorEjercicio);
        btnAnterior.disableProperty().bind(tacticaViewModel.puedeAnteriorEjercicioProperty().not());

        Button btnSiguiente = crearBotonIconoSuperior(
                "mdi2s-skip-next-outline", "Siguiente", tacticaViewModel::siguienteEjercicio);
        Button btnSalir = crearBotonIconoSuperior(
                "mdi2c-close", "Salir", tacticaViewModel::detenerEntrenamiento);

        barra.getChildren().addAll(espacioSuperior, btnPista, btnAnterior, btnSiguiente, btnSalir);
        return barra;
    }

    private Button crearBotonIconoSuperior(String iconLiteral, String descripcion, Runnable accion) {
        MaterialIcon icono = new MaterialIcon(iconLiteral, 20.0);
        iconosSuperiores.add(icono);
        Button boton = new Button("", icono);
        boton.getStyleClass().add("board-top-action-button");
        boton.setAccessibleText(descripcion);
        boton.setTooltip(new Tooltip(descripcion));
        boton.setOnAction(e -> accion.run());
        return boton;
    }

    void actualizarModoSecundario(boolean entrenamientoActivo) {
        Node panel = entrenamientoActivo ? tacticaHud : panelLineasAnalisis;
        contenedorSecundario.getChildren().setAll(panel);
        ajustarLadoTablero();
    }

    void actualizarDimensionesEscena(double ancho, double alto) {
        if (ancho <= 0 || alto <= 0) {
            return;
        }
        ultimoAncho = ancho;
        ultimoAlto = alto;
        boolean nuevoEsVertical = alto >= ancho;
        if (esVertical != null && esVertical == nuevoEsVertical) {
            return;
        }
        if (arrastrandoDivisorUsuario) {
            finalizarArrastreDivisor();
        }
        esVertical = nuevoEsVertical;
        boolean horizontal = !nuevoEsVertical;
        tacticaHud.setOrientacionHorizontal(horizontal);
        panelLineasAnalisis.setOrientacionHorizontal(horizontal);
        splitPane.setOrientation(nuevoEsVertical ? Orientation.VERTICAL : Orientation.HORIZONTAL);

        double posicionObjetivo = calcularPosicionObjetivo(nuevoEsVertical, ancho, alto);
        aplicarDivisorProgramatico(nuevoEsVertical, posicionObjetivo);
    }

    private double calcularPosicionObjetivo(boolean vertical, double ancho, double alto) {
        double guardado = vertical ? ajustesViewModel.getDivisorVertical() : ajustesViewModel.getDivisorHorizontal();
        if (PreferenciasUsuario.esDivisorPersonalizado(guardado)) {
            return guardado;
        }
        if (ancho <= 0 || alto <= 0) {
            return vertical ? 0.66 : 0.70;
        }
        return vertical
                ? Math.min(0.70, Math.max(0.48, ancho / alto))
                : Math.min(0.75, Math.max(0.65, alto / ancho));
    }

    private void aplicarDivisorProgramatico(boolean orientacionEsperada, double posicion) {
        splitPane.setDividerPositions(posicion);
        Boolean referenciaOrientacion = orientacionEsperada;
        Platform.runLater(() -> {
            if (Objects.equals(esVertical, referenciaOrientacion) && !arrastrandoDivisorUsuario) {
                splitPane.setDividerPositions(posicion);
                ajustarLadoTablero();
            }
        });
    }

    void ajustarLadoTablero() {
        Insets insets = contenedorTablero.getInsets();
        double anchoDisponible = contenedorTablero.getWidth() - insets.getLeft() - insets.getRight();
        double altoDisponible = contenedorTablero.getHeight() - insets.getTop() - insets.getBottom();
        if (anchoDisponible <= 0 || altoDisponible <= 0) {
            return;
        }
        double lado = Math.max(LADO_MINIMO_TABLERO, Math.floor(Math.min(anchoDisponible, altoDisponible)));
        chessBoard.setPrefSize(lado, lado);
        chessBoard.setMaxSize(lado, lado);
    }

    void aplicarTamanoFuente(double tamanoFuente) {
        String estiloFuente = String.format(Locale.ROOT, "-fx-font-size: %.0fpx;", tamanoFuente);
        barraAnalisisSuperior.setStyle(estiloFuente);
        barraSuperiorTablero.setStyle(estiloFuente);
        barraNavegacionJugadas.setStyle(estiloFuente);
        panelLineasAnalisis.setStyle(estiloFuente);
        tacticaHud.setStyle(estiloFuente);
    }

    void aplicarTamanoIconos(double tamanoIconos) {
        barraNavegacionJugadas.setIconSize(tamanoIconos);
        double limpio = Math.round(tamanoIconos);
        for (int i = 0; i < iconosSuperiores.size(); i++) {
            iconosSuperiores.get(i).setIconSize(i == 0 ? Math.max(14.0, limpio - 4.0) : limpio);
        }
    }

    private void aplicarTamanoDivisor(TamanoDivisor tamano) {
        TamanoDivisor efectivo = tamano == null ? TamanoDivisor.NORMAL : tamano;
        for (TamanoDivisor opcion : TamanoDivisor.values()) {
            splitPane.getStyleClass().remove(opcion.claseCss());
        }
        splitPane.getStyleClass().add(efectivo.claseCss());
        ajustarLadoTablero();
    }

    SplitPane getNode() {
        return splitPane;
    }

    ChessBoard getChessBoard() {
        return chessBoard;
    }

    void dispose() {
        debounceGuardado.stop();
        confirmarGuardadoPendiente();
        ajustesViewModel.divisorVerticalProperty().removeListener(listenerPrefVertical);
        ajustesViewModel.divisorHorizontalProperty().removeListener(listenerPrefHorizontal);
        ajustesViewModel.tamanoDivisorProperty().removeListener(listenerTamanoDivisor);
        tacticaHud.dispose();
    }
}
