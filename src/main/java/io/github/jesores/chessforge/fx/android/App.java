package io.github.jesores.chessforge.fx.android;

import io.github.jesores.chessforge.fx.android.domain.DestinoNavegacion;
import io.github.jesores.chessforge.fx.android.domain.MotorAnalisis;
import io.github.jesores.chessforge.fx.android.domain.ProveedorMotoresOex;
import io.github.jesores.chessforge.fx.android.domain.ProveedorOpcionesVisuales;
import io.github.jesores.chessforge.fx.android.domain.RepositorioPreferencias;
import io.github.jesores.chessforge.fx.android.domain.RepositorioProgresoTactica;
import io.github.jesores.chessforge.fx.android.domain.RepositorioSesionApp;
import io.github.jesores.chessforge.fx.android.domain.RepositorioTacticas;
import io.github.jesores.chessforge.fx.android.domain.ServicioPartida;
import io.github.jesores.chessforge.fx.android.domain.ServicioTactica;
import io.github.jesores.chessforge.fx.android.infrastructure.ChessboardOpcionesVisuales;
import io.github.jesores.chessforge.fx.android.infrastructure.ChesslibServicioPartida;
import io.github.jesores.chessforge.fx.android.infrastructure.ChesslibServicioTactica;
import io.github.jesores.chessforge.fx.android.infrastructure.FnsTacticasRepository;
import io.github.jesores.chessforge.fx.android.infrastructure.JsonPreferenciasRepository;
import io.github.jesores.chessforge.fx.android.infrastructure.JsonSesionAppRepository;
import io.github.jesores.chessforge.fx.android.infrastructure.JsonlProgresoTacticaRepository;
import io.github.jesores.chessforge.fx.android.infrastructure.OexEngineDiscovery;
import io.github.jesores.chessforge.fx.android.infrastructure.SystemInfo;
import io.github.jesores.chessforge.fx.android.infrastructure.UciClientMotorAnalisis;
import io.github.jesores.chessforge.fx.android.view.AjustesView;
import io.github.jesores.chessforge.fx.android.view.BottomNavigationBar;
import io.github.jesores.chessforge.fx.android.view.MainView;
import io.github.jesores.chessforge.fx.android.view.TacticaView;
import io.github.jesores.chessforge.fx.android.view.VistaFactory;
import io.github.jesores.chessforge.fx.android.viewmodel.AjustesViewModel;
import io.github.jesores.chessforge.fx.android.viewmodel.AnalisisMotorViewModel;
import io.github.jesores.chessforge.fx.android.viewmodel.CoordinadorPersistenciaSesion;
import io.github.jesores.chessforge.fx.android.viewmodel.NavegacionViewModel;
import io.github.jesores.chessforge.fx.android.viewmodel.PartidaViewModel;
import io.github.jesores.chessforge.fx.android.viewmodel.TacticaViewModel;
import java.net.URL;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Screen;
import javafx.stage.Stage;

/**
 * Punto de entrada y Composition Root de la aplicación móvil ChessForge FX.
 */
public class App extends Application {

    private static final double ANCHO_MOVIL_ESCRITORIO = 390.0;
    private static final double ALTO_MOVIL_ESCRITORIO = 780.0;
    private AnalisisMotorViewModel analisisMotorViewModel;
    private CoordinadorPersistenciaSesion coordinadorSesion;

    @Override
    public void start(Stage stage) {
        ServicioPartida servicioPartida = new ChesslibServicioPartida();
        RepositorioPreferencias repositorioPreferencias = new JsonPreferenciasRepository();
        ProveedorOpcionesVisuales opcionesVisuales = new ChessboardOpcionesVisuales();
        ProveedorMotoresOex proveedorMotores = new OexEngineDiscovery();
        RepositorioTacticas repositorioTacticas = new FnsTacticasRepository();
        ServicioTactica servicioTactica = new ChesslibServicioTactica();
        RepositorioProgresoTactica repositorioProgreso = new JsonlProgresoTacticaRepository();
        RepositorioSesionApp repositorioSesion = new JsonSesionAppRepository();
        MotorAnalisis motorAnalisis = new UciClientMotorAnalisis();

        PartidaViewModel partidaViewModel = new PartidaViewModel(servicioPartida);
        NavegacionViewModel navegacionViewModel = new NavegacionViewModel();
        AjustesViewModel ajustesViewModel = new AjustesViewModel(
                repositorioPreferencias,
                opcionesVisuales,
                proveedorMotores
        );
        TacticaViewModel tacticaViewModel = new TacticaViewModel(
                repositorioTacticas,
                servicioTactica,
                repositorioProgreso
        );
        analisisMotorViewModel = new AnalisisMotorViewModel(motorAnalisis);
        coordinadorSesion = new CoordinadorPersistenciaSesion(
                repositorioSesion,
                partidaViewModel,
                tacticaViewModel,
                analisisMotorViewModel,
                navegacionViewModel
        );
        boolean reactivarMotor = coordinadorSesion.restaurar();
        BottomNavigationBar bottomNavigationBar = new BottomNavigationBar(navegacionViewModel);

        AtomicReference<MainView> mainViewRef = new AtomicReference<>();
        VistaFactory vistaFactory = destino -> switch (destino) {
            case TABLERO -> mainViewRef.get().getPanelTablero();
            case TACTICA -> new TacticaView(tacticaViewModel, () -> navegacionViewModel.navegarA(DestinoNavegacion.TABLERO));
            case AJUSTES -> new AjustesView(ajustesViewModel);
        };

        MainView mainView = new MainView(
                partidaViewModel,
                navegacionViewModel,
                ajustesViewModel,
                tacticaViewModel,
                analisisMotorViewModel,
                bottomNavigationBar,
                vistaFactory
        );
        mainViewRef.set(mainView);

        Scene scene = crearEscena(stage, mainView.getRoot());
        aplicarHojaEstilos(scene);
        aplicarIconosVentana(stage);

        stage.setScene(scene);
        stage.show();

        coordinadorSesion.iniciarObservacion();
        if (reactivarMotor) {
            Platform.runLater(mainView::iniciarAnalisisMotorSiConfigurado);
        }
    }

    private static Scene crearEscena(Stage stage, Parent root) {
        if (SystemInfo.isMobile()) {
            Rectangle2D visualBounds = Screen.getPrimary().getVisualBounds();
            return new Scene(root, visualBounds.getWidth(), visualBounds.getHeight());
        }
        stage.setTitle("ChessForge FX");
        return new Scene(root, ANCHO_MOVIL_ESCRITORIO, ALTO_MOVIL_ESCRITORIO);
    }

    private static void aplicarHojaEstilos(Scene scene) {
        URL stylesheet = App.class.getResource("styles.css");
        if (stylesheet != null) {
            String url = stylesheet.toExternalForm();
            if (!scene.getStylesheets().contains(url)) {
                scene.getStylesheets().add(url);
            }
        }
    }

    private static void aplicarIconosVentana(Stage stage) {
        if (SystemInfo.isMobile()) {
            return;
        }
        List<String> rutas = List.of(
                "/icons/chessforge-white-icon-16.png",
                "/icons/chessforge-white-icon-24.png",
                "/icons/chessforge-white-icon-32.png",
                "/icons/chessforge-white-icon-48.png",
                "/icons/chessforge-white-icon-64.png",
                "/icons/chessforge-white-icon-128.png",
                "/icons/chessforge-white-icon-256.png"
        );
        for (String ruta : rutas) {
            URL recurso = App.class.getResource(ruta);
            if (recurso != null) {
                stage.getIcons().add(new Image(recurso.toExternalForm()));
            }
        }
    }

    @Override
    public void stop() {
        if (coordinadorSesion != null) {
            coordinadorSesion.finalizar();
        }
        if (analisisMotorViewModel != null) {
            analisisMotorViewModel.detenerAnalisis();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }

}
