package io.github.jesores.chessforge.fx.android.view;

import atlantafx.base.theme.CupertinoDark;
import atlantafx.base.theme.CupertinoLight;
import atlantafx.base.theme.Dracula;
import atlantafx.base.theme.NordDark;
import atlantafx.base.theme.NordLight;
import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import atlantafx.base.theme.Theme;
import io.github.jesores.chessboard.fx.view.ChessBoard;
import io.github.jesores.chessforge.fx.android.domain.ConfiguracionMotor;
import io.github.jesores.chessforge.fx.android.domain.DestinoNavegacion;
import io.github.jesores.chessforge.fx.android.domain.MotorOex;
import io.github.jesores.chessforge.fx.android.domain.TemaApp;
import io.github.jesores.chessforge.fx.android.viewmodel.AjustesViewModel;
import io.github.jesores.chessforge.fx.android.viewmodel.AnalisisMotorViewModel;
import io.github.jesores.chessforge.fx.android.viewmodel.NavegacionViewModel;
import io.github.jesores.chessforge.fx.android.viewmodel.PartidaViewModel;
import io.github.jesores.chessforge.fx.android.viewmodel.TacticaViewModel;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.beans.value.ChangeListener;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

/**
 * Vista principal móvil ensamblada por composición pura (sin heredar de {@link Node}).
 * Encapsula el {@link BorderPane} raíz, la barra inferior y el contenedor {@code SplitPane}
 * del tablero enlazados hacia los ViewModels.
 */
public final class MainView {

    private static final Duration RETARDO_RESPUESTA_OPONENTE = Duration.millis(500);

    private final BorderPane root = new BorderPane();
    private final StackPane contenedorContenido = new StackPane();
    private final TableroSplitContainer tableroSplit;

    private final PartidaViewModel viewModel;
    private final NavegacionViewModel navegacionViewModel;
    private final AjustesViewModel ajustesViewModel;
    private final TacticaViewModel tacticaViewModel;
    private final AnalisisMotorViewModel analisisMotorViewModel;
    private final BottomNavigationBar bottomNavigationBar;
    private final VistaFactory vistaFactory;
    private final Map<DestinoNavegacion, Node> cacheVistas = new EnumMap<>(DestinoNavegacion.class);
    private final PauseTransition pausaRespuestaOponente = new PauseTransition(RETARDO_RESPUESTA_OPONENTE);

    private final ChangeListener<DestinoNavegacion> listenerNavegacion;
    private final ChangeListener<TemaApp> listenerTema;
    private final ChangeListener<String> listenerTemaTablero;
    private final ChangeListener<String> listenerTemaPiezas;
    private final ChangeListener<Number> listenerTamanoIconos;
    private final ChangeListener<Number> listenerTamanoFuente;
    private final ChangeListener<Boolean> listenerTacticaActiva;
    private final ChangeListener<String> listenerFenTactica;
    private final ChangeListener<String> listenerFenVisualizado;
    private final ChangeListener<Number> listenerEscenaAncho;
    private final ChangeListener<Number> listenerEscenaAlto;
    private final ChangeListener<Scene> listenerEscena;
    private Scene escenaObservada;
    private TemaApp temaAplicado;

    public MainView(
            PartidaViewModel viewModel,
            NavegacionViewModel navegacionViewModel,
            AjustesViewModel ajustesViewModel,
            TacticaViewModel tacticaViewModel,
            AnalisisMotorViewModel analisisMotorViewModel,
            BottomNavigationBar bottomNavigationBar,
            VistaFactory vistaFactory
    ) {
        this.viewModel = Objects.requireNonNull(viewModel, "viewModel no puede ser nulo");
        this.navegacionViewModel = Objects.requireNonNull(navegacionViewModel, "navegacionViewModel no puede ser nulo");
        this.ajustesViewModel = Objects.requireNonNull(ajustesViewModel, "ajustesViewModel no puede ser nulo");
        this.tacticaViewModel = Objects.requireNonNull(tacticaViewModel, "tacticaViewModel no puede ser nulo");
        this.analisisMotorViewModel = Objects.requireNonNull(
                analisisMotorViewModel,
                "analisisMotorViewModel no puede ser nulo"
        );
        this.bottomNavigationBar = Objects.requireNonNull(bottomNavigationBar, "bottomNavigationBar no puede ser nulo");
        this.vistaFactory = Objects.requireNonNull(vistaFactory, "vistaFactory no puede ser nula");

        root.getStyleClass().add("main-view");
        contenedorContenido.getStyleClass().add("main-view-content");
        contenedorContenido.setAlignment(Pos.CENTER);
        root.setCenter(contenedorContenido);
        root.setBottom(this.bottomNavigationBar);

        tableroSplit = new TableroSplitContainer(
                this.viewModel,
                this.tacticaViewModel,
                this.analisisMotorViewModel,
                this.ajustesViewModel,
                this::alternarAnalisisMotor
        );
        if (this.tacticaViewModel.isEntrenamientoActivo()) {
            String fenVis = this.tacticaViewModel.fenVisualizadoProperty().get();
            if (fenVis != null && !fenVis.isBlank()) {
                getChessBoard().setPosition(fenVis);
            }
            orientarTablero(esTurnoNegras(this.tacticaViewModel.getFenEjercicioActual()));
        }
        cacheVistas.put(DestinoNavegacion.TABLERO, tableroSplit.getNode());

        listenerEscenaAncho = (obs, ant, nuevo) -> actualizarOrientacionDesdeEscena();
        listenerEscenaAlto = (obs, ant, nuevo) -> actualizarOrientacionDesdeEscena();
        listenerEscena = (obs, anterior, nueva) -> vincularEscena(nueva);
        root.sceneProperty().addListener(listenerEscena);
        vincularEscena(root.getScene());

        vincularPropiedades();

        listenerTema = (obs, ant, nuevo) -> aplicarTema(nuevo);
        listenerTemaTablero = (obs, ant, nuevo) -> aplicarTemaTablero(nuevo);
        listenerTemaPiezas = (obs, ant, nuevo) -> aplicarTemaPiezas(nuevo);
        listenerTamanoIconos = (obs, ant, nuevo) -> aplicarTamanoIconos(nuevo.doubleValue());
        listenerTamanoFuente = (obs, ant, nuevo) -> aplicarTamanoFuente(nuevo.doubleValue());
        listenerTacticaActiva = (obs, ant, activa) -> {
            pausaRespuestaOponente.stop();
            boolean enTactica = Boolean.TRUE.equals(activa);
            if (enTactica) {
                // Libera recursos del dispositivo cerrando el motor de análisis al entrar a Táctica.
                this.analisisMotorViewModel.detenerAnalisis();
            } else {
                getChessBoard().setPosition(this.viewModel.getFen());
                orientarTablero(false);
            }
            tableroSplit.actualizarModoSecundario(enTactica);
        };
        listenerFenTactica = (obs, ant, nuevoFen) -> {
            pausaRespuestaOponente.stop();
            if (this.tacticaViewModel.isEntrenamientoActivo() && nuevoFen != null && !nuevoFen.isBlank()) {
                getChessBoard().setPosition(nuevoFen);
                orientarTablero(esTurnoNegras(nuevoFen));
            }
        };
        listenerFenVisualizado = (obs, ant, nuevoFen) -> {
            pausaRespuestaOponente.stop();
            if (this.tacticaViewModel.isEntrenamientoActivo() && nuevoFen != null && !nuevoFen.isBlank()) {
                getChessBoard().setPosition(nuevoFen);
            }
        };

        this.ajustesViewModel.temaAppProperty().addListener(listenerTema);
        this.ajustesViewModel.temaTableroProperty().addListener(listenerTemaTablero);
        this.ajustesViewModel.temaPiezasProperty().addListener(listenerTemaPiezas);
        this.ajustesViewModel.tamanoIconosProperty().addListener(listenerTamanoIconos);
        this.ajustesViewModel.tamanoFuenteProperty().addListener(listenerTamanoFuente);
        this.tacticaViewModel.entrenamientoActivoProperty().addListener(listenerTacticaActiva);
        this.tacticaViewModel.fenEjercicioActualProperty().addListener(listenerFenTactica);
        this.tacticaViewModel.fenVisualizadoProperty().addListener(listenerFenVisualizado);

        aplicarTema(this.ajustesViewModel.getTemaApp());
        aplicarTemaTablero(this.ajustesViewModel.getTemaTablero());
        aplicarTemaPiezas(this.ajustesViewModel.getTemaPiezas());
        aplicarTamanoIconos(this.ajustesViewModel.getTamanoIconos());
        aplicarTamanoFuente(this.ajustesViewModel.getTamanoFuente());

        listenerNavegacion = (obs, anterior, nuevo) -> mostrarDestino(nuevo);
        this.navegacionViewModel.destinoActivoProperty().addListener(listenerNavegacion);
        mostrarDestino(this.navegacionViewModel.getDestinoActivo());
    }

    public Parent getRoot() {
        return root;
    }

    private void aplicarTema(TemaApp tema) {
        if (tema == null || tema == temaAplicado) {
            return;
        }
        temaAplicado = tema;
        Application.setUserAgentStylesheet(resolverStylesheetTema(tema));
        root.getStyleClass().removeAll("theme-dark", "theme-light");
        root.getStyleClass().add(tema.claseCss());
    }

    static String resolverStylesheetTema(TemaApp tema) {
        Theme theme = switch (tema) {
            case PRIMER_DARK -> new PrimerDark();
            case PRIMER_LIGHT -> new PrimerLight();
            case NORD_DARK -> new NordDark();
            case NORD_LIGHT -> new NordLight();
            case CUPERTINO_DARK -> new CupertinoDark();
            case CUPERTINO_LIGHT -> new CupertinoLight();
            case DRACULA -> new Dracula();
        };
        return theme.getUserAgentStylesheet();
    }

    private void aplicarTemaTablero(String temaTablero) {
        if (temaTablero != null && !temaTablero.isBlank()) {
            getChessBoard().setCurrentThemeBoard(temaTablero);
        }
    }

    private void aplicarTemaPiezas(String temaPiezas) {
        if (temaPiezas != null && !temaPiezas.isBlank()) {
            getChessBoard().setCurrentThemePieces(temaPiezas);
        }
    }

    private void aplicarTamanoIconos(double tamanoIconos) {
        bottomNavigationBar.setIconSize(tamanoIconos);
        tableroSplit.aplicarTamanoIconos(tamanoIconos);
    }

    private void aplicarTamanoFuente(double tamanoFuente) {
        String estiloFuente = String.format(Locale.ROOT, "-fx-font-size: %.0fpx;", tamanoFuente);
        // Se aplica a la UI propia sin tocar ChessBoard ni sus coordenadas.
        bottomNavigationBar.setStyle(estiloFuente);
        tableroSplit.aplicarTamanoFuente(tamanoFuente);
        for (Map.Entry<DestinoNavegacion, Node> entrada : cacheVistas.entrySet()) {
            if (entrada.getKey() != DestinoNavegacion.TABLERO) {
                entrada.getValue().setStyle(estiloFuente);
            }
        }
    }

    private void mostrarDestino(DestinoNavegacion destino) {
        if (destino == null) {
            return;
        }
        Node vista = cacheVistas.computeIfAbsent(destino, this::crearVistaBajoDemanda);
        setContenido(vista);
        if (destino == DestinoNavegacion.TABLERO) {
            tableroSplit.ajustarLadoTablero();
        }
    }

    private Node crearVistaBajoDemanda(DestinoNavegacion destino) {
        if (destino == DestinoNavegacion.TABLERO) {
            return tableroSplit.getNode();
        }
        Node vista = Objects.requireNonNull(vistaFactory.crearVista(destino), "vista nula para " + destino);
        vista.setStyle(String.format(Locale.ROOT, "-fx-font-size: %.0fpx;", ajustesViewModel.getTamanoFuente()));
        return vista;
    }

    private void vincularPropiedades() {
        ChessBoard chessBoard = getChessBoard();
        chessBoard.moveProperty().addListener((obs, anterior, nuevoMovimiento) -> {
            if (nuevoMovimiento == null || nuevoMovimiento.isBlank()) {
                return;
            }
            if (tacticaViewModel.isEntrenamientoActivo()) {
                tacticaViewModel.verificarJugada(nuevoMovimiento);
            } else {
                viewModel.intentarMovimientoUsuario(nuevoMovimiento);
            }
        });

        viewModel.ultimaJugadaAprobadaProperty().addListener((obs, anterior, jugadaOpt) -> {
            if (!tacticaViewModel.isEntrenamientoActivo()) {
                jugadaOpt.ifPresent(jugada -> chessBoard.makeMove(jugada.uci()));
            }
        });

        viewModel.fenProperty().addListener((obs, anterior, nuevoFen) -> {
            if (!tacticaViewModel.isEntrenamientoActivo() && nuevoFen != null && !nuevoFen.isBlank()) {
                if (viewModel.getUltimaJugadaAprobada().isEmpty()) {
                    chessBoard.setPosition(nuevoFen);
                }
                analisisMotorViewModel.actualizarPosicion(nuevoFen);
            }
        });

        tacticaViewModel.movimientoAplicadoProperty().addListener((obs, ant, jugadaOpt) ->
                jugadaOpt.ifPresent(chessBoard::makeMove));
        tacticaViewModel.respuestaOponenteProperty().addListener((obs, ant, jugadaOpt) ->
                jugadaOpt.ifPresent(this::programarRespuestaOponente));
    }

    private void programarRespuestaOponente(String uci) {
        pausaRespuestaOponente.stop();
        pausaRespuestaOponente.setOnFinished(e -> {
            if (tacticaViewModel.isEntrenamientoActivo()) {
                getChessBoard().makeMove(uci);
            }
        });
        pausaRespuestaOponente.playFromStart();
    }

    private void vincularEscena(Scene nuevaEscena) {
        if (escenaObservada != null) {
            escenaObservada.widthProperty().removeListener(listenerEscenaAncho);
            escenaObservada.heightProperty().removeListener(listenerEscenaAlto);
        }
        escenaObservada = nuevaEscena;
        if (escenaObservada != null) {
            escenaObservada.widthProperty().addListener(listenerEscenaAncho);
            escenaObservada.heightProperty().addListener(listenerEscenaAlto);
            actualizarOrientacionDesdeEscena();
        }
    }

    private void actualizarOrientacionDesdeEscena() {
        if (escenaObservada != null) {
            tableroSplit.actualizarDimensionesEscena(escenaObservada.getWidth(), escenaObservada.getHeight());
        }
    }

    public void iniciarAnalisisMotorSiConfigurado() {
        if (tacticaViewModel.isEntrenamientoActivo() || analisisMotorViewModel.isEjecutando()) {
            return;
        }
        MotorOex motor = ajustesViewModel.getMotorSeleccionado();
        if (motor == null) {
            return;
        }
        ConfiguracionMotor config = new ConfiguracionMotor(
                motor,
                ajustesViewModel.getHilosMotor(),
                ajustesViewModel.getHashTableMb(),
                ajustesViewModel.getLineasAnalisis(),
                ajustesViewModel.getProfundidadMaxima()
        );
        analisisMotorViewModel.iniciarAnalisis(config, viewModel.getFen());
    }

    private void alternarAnalisisMotor() {
        MotorOex motor = ajustesViewModel.getMotorSeleccionado();
        if (motor == null) {
            analisisMotorViewModel.iniciarAnalisis(null, viewModel.getFen());
            return;
        }
        ConfiguracionMotor config = new ConfiguracionMotor(
                motor,
                ajustesViewModel.getHilosMotor(),
                ajustesViewModel.getHashTableMb(),
                ajustesViewModel.getLineasAnalisis(),
                ajustesViewModel.getProfundidadMaxima()
        );
        analisisMotorViewModel.alternarAnalisis(config, viewModel.getFen());
    }

    private void orientarTablero(boolean negrasAbajo) {
        // En chessboard-fx-view, flipBoard(flag) asigna flip=flag y luego invierte (!flip).
        getChessBoard().flipBoard(!negrasAbajo);
    }

    private static boolean esTurnoNegras(String fen) {
        if (fen == null) {
            return false;
        }
        String[] partes = fen.trim().split("\\s+");
        return partes.length > 1 && "b".equalsIgnoreCase(partes[1]);
    }

    public void girarTablero() {
        getChessBoard().flipBoard();
    }

    public ChessBoard getChessBoard() {
        return tableroSplit.getChessBoard();
    }

    public Node getPanelTablero() {
        return tableroSplit.getNode();
    }

    public PartidaViewModel getViewModel() {
        return viewModel;
    }

    public NavegacionViewModel getNavegacionViewModel() {
        return navegacionViewModel;
    }

    public AjustesViewModel getAjustesViewModel() {
        return ajustesViewModel;
    }

    public TacticaViewModel getTacticaViewModel() {
        return tacticaViewModel;
    }

    public BottomNavigationBar getBottomNavigationBar() {
        return bottomNavigationBar;
    }

    public StackPane getContenedorContenido() {
        return contenedorContenido;
    }

    public void setContenido(Node nodo) {
        Objects.requireNonNull(nodo, "nodo no puede ser nulo");
        contenedorContenido.getChildren().setAll(nodo);
    }

    public void limpiarContenido() {
        contenedorContenido.getChildren().clear();
    }

    public void dispose() {
        root.sceneProperty().removeListener(listenerEscena);
        vincularEscena(null);
        navegacionViewModel.destinoActivoProperty().removeListener(listenerNavegacion);
        ajustesViewModel.temaAppProperty().removeListener(listenerTema);
        ajustesViewModel.temaTableroProperty().removeListener(listenerTemaTablero);
        ajustesViewModel.temaPiezasProperty().removeListener(listenerTemaPiezas);
        ajustesViewModel.tamanoIconosProperty().removeListener(listenerTamanoIconos);
        ajustesViewModel.tamanoFuenteProperty().removeListener(listenerTamanoFuente);
        tacticaViewModel.entrenamientoActivoProperty().removeListener(listenerTacticaActiva);
        tacticaViewModel.fenEjercicioActualProperty().removeListener(listenerFenTactica);
        tacticaViewModel.fenVisualizadoProperty().removeListener(listenerFenVisualizado);
        pausaRespuestaOponente.stop();
        analisisMotorViewModel.detenerAnalisis();
        tableroSplit.dispose();
        bottomNavigationBar.dispose();
        cacheVistas.clear();
    }

}
