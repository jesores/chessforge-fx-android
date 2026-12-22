package io.github.jesores.chessforge.fx.android.viewmodel;

import io.github.jesores.chessforge.fx.android.domain.DestinoNavegacion;
import io.github.jesores.chessforge.fx.android.domain.EstadoSesionApp;
import io.github.jesores.chessforge.fx.android.domain.RepositorioSesionApp;
import io.github.jesores.chessforge.fx.android.domain.SesionPartida;
import io.github.jesores.chessforge.fx.android.domain.SesionTactica;
import java.util.Objects;

/**
 * Coordina la persistencia y restauración del estado de sesión de la aplicación
 * (partida/historial, motor de análisis activo y sesión/temporizador de táctica).
 * No depende de controles gráficos ni de clases concretas de infraestructura.
 */
public final class CoordinadorPersistenciaSesion {

    private final RepositorioSesionApp repositorio;
    private final PartidaViewModel partidaViewModel;
    private final TacticaViewModel tacticaViewModel;
    private final AnalisisMotorViewModel analisisMotorViewModel;
    private final NavegacionViewModel navegacionViewModel;

    private boolean restaurando;
    private boolean motorAnalisisDeseado;
    private boolean observando;
    private boolean finalizado;

    public CoordinadorPersistenciaSesion(
            RepositorioSesionApp repositorio,
            PartidaViewModel partidaViewModel,
            TacticaViewModel tacticaViewModel,
            AnalisisMotorViewModel analisisMotorViewModel,
            NavegacionViewModel navegacionViewModel
    ) {
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio no puede ser nulo");
        this.partidaViewModel = Objects.requireNonNull(partidaViewModel, "partidaViewModel no puede ser nulo");
        this.tacticaViewModel = Objects.requireNonNull(tacticaViewModel, "tacticaViewModel no puede ser nulo");
        this.analisisMotorViewModel = Objects.requireNonNull(
                analisisMotorViewModel,
                "analisisMotorViewModel no puede ser nulo"
        );
        this.navegacionViewModel = Objects.requireNonNull(
                navegacionViewModel,
                "navegacionViewModel no puede ser nulo"
        );
    }

    /**
     * Restaura la sesión guardada en disco sobre los ViewModels.
     *
     * @return {@code true} si se debe reactivar el motor de análisis al mostrar la UI.
     */
    public boolean restaurar() {
        EstadoSesionApp sesion = repositorio.cargar();
        restaurando = true;
        try {
            partidaViewModel.restaurarPartida(
                    sesion.partida().movimientosUci(),
                    sesion.partida().indiceActual()
            );
            boolean tacticaRestaurada = sesion.tactica().activa()
                    && tacticaViewModel.restaurarSesion(sesion.tactica());
            if (tacticaRestaurada) {
                navegacionViewModel.navegarA(DestinoNavegacion.TABLERO);
            } else {
                navegacionViewModel.navegarA(sesion.destinoActivo());
            }
            motorAnalisisDeseado = !tacticaRestaurada && sesion.partida().motorAnalisisActivo();
            return motorAnalisisDeseado;
        } finally {
            restaurando = false;
        }
    }

    public void iniciarObservacion() {
        if (observando) {
            return;
        }
        observando = true;
        partidaViewModel.fenProperty().addListener((obs, ant, nuevo) -> guardarAhora());
        navegacionViewModel.destinoActivoProperty().addListener((obs, ant, nuevo) -> guardarAhora());
        tacticaViewModel.entrenamientoActivoProperty().addListener((obs, ant, nuevo) -> {
            if (Boolean.TRUE.equals(nuevo)) {
                motorAnalisisDeseado = false;
            }
            guardarAhora();
        });
        tacticaViewModel.estadoProperty().addListener((obs, ant, nuevo) -> guardarAhora());
        tacticaViewModel.fenEjercicioActualProperty().addListener((obs, ant, nuevo) -> guardarAhora());
        tacticaViewModel.movimientoAplicadoProperty().addListener((obs, ant, nuevo) -> guardarAhora());
        tacticaViewModel.respuestaOponenteProperty().addListener((obs, ant, nuevo) -> guardarAhora());
        tacticaViewModel.tiempoTranscurridoTextoProperty().addListener((obs, ant, nuevo) -> guardarAhora());
        analisisMotorViewModel.ejecutandoProperty().addListener((obs, ant, activo) -> {
            motorAnalisisDeseado = Boolean.TRUE.equals(activo);
            guardarAhora();
        });
    }

    public void finalizar() {
        guardarAhora();
        finalizado = true;
    }

    public void guardarAhora() {
        if (restaurando || finalizado) {
            return;
        }
        boolean motorActivo = motorAnalisisDeseado && !tacticaViewModel.isEntrenamientoActivo();
        SesionPartida partida = SesionPartida.desde(
                partidaViewModel.obtenerMovimientosUci(),
                partidaViewModel.obtenerIndiceActual(),
                motorActivo
        );
        SesionTactica tactica = tacticaViewModel.capturarSesion();
        EstadoSesionApp snapshot = new EstadoSesionApp(
                navegacionViewModel.getDestinoActivo(),
                partida,
                tactica
        );
        repositorio.guardar(snapshot);
    }
}
