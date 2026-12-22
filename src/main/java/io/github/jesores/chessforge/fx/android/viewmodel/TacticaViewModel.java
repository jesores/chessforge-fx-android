package io.github.jesores.chessforge.fx.android.viewmodel;

import io.github.jesores.chessforge.fx.android.domain.EjercicioTactica;
import io.github.jesores.chessforge.fx.android.domain.EstadoEntrenamiento;
import io.github.jesores.chessforge.fx.android.domain.ModoOrdenTactica;
import io.github.jesores.chessforge.fx.android.domain.RegistroIntentoTactica;
import io.github.jesores.chessforge.fx.android.domain.RepositorioProgresoTactica;
import io.github.jesores.chessforge.fx.android.domain.RepositorioTacticas;
import io.github.jesores.chessforge.fx.android.domain.ResumenProgresoSet;
import io.github.jesores.chessforge.fx.android.domain.ServicioTactica;
import io.github.jesores.chessforge.fx.android.domain.SesionTactica;
import io.github.jesores.chessforge.fx.android.domain.SetTactica;
import io.github.jesores.chessforge.fx.android.domain.Turno;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyIntegerProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * ViewModel para configuración, ejecución y registro de progreso de táctica.
 * Sin dependencias de controles gráficos ni librerías de ajedrez concretas.
 */
public final class TacticaViewModel {

    private final RepositorioTacticas repositorio;
    private final ServicioTactica servicioTactica;
    private final RepositorioProgresoTactica repositorioProgreso;

    private final ObservableList<SetTactica> setsDisponibles;
    private final ObservableList<ModoOrdenTactica> modosOrden =
            FXCollections.unmodifiableObservableList(FXCollections.observableArrayList(ModoOrdenTactica.values()));

    private final ObjectProperty<SetTactica> setSeleccionado = new SimpleObjectProperty<>();
    private final ObjectProperty<ModoOrdenTactica> modoOrden = new SimpleObjectProperty<>(ModoOrdenTactica.SECUENCIAL);
    private final BooleanProperty pistasHabilitadas = new SimpleBooleanProperty(true);
    private final BooleanProperty respuestaAutomatica = new SimpleBooleanProperty(true);

    private final ObjectProperty<EstadoEntrenamiento> estado = new SimpleObjectProperty<>(EstadoEntrenamiento.INACTIVO);
    private final BooleanProperty entrenamientoActivo = new SimpleBooleanProperty(false);
    private final StringProperty fenEjercicioActual = new SimpleStringProperty("");
    private final StringProperty tituloEjercicio = new SimpleStringProperty("");
    private final StringProperty subtituloEjercicio = new SimpleStringProperty("");
    private final StringProperty dificultadEjercicio = new SimpleStringProperty("");
    private final StringProperty mensajeEstado = new SimpleStringProperty("");
    private final StringProperty pistaTexto = new SimpleStringProperty("");
    private final StringProperty progresoTexto = new SimpleStringProperty("0 / 0");
    private final StringProperty tiempoTranscurridoTexto = new SimpleStringProperty("00:00");
    private final StringProperty resumenProgresoSet = new SimpleStringProperty("");
    private final StringProperty ultimoTiempoTexto = new SimpleStringProperty("");
    private final IntegerProperty aciertos = new SimpleIntegerProperty(0);
    private final IntegerProperty fallos = new SimpleIntegerProperty(0);
    private final StringProperty fenVisualizado = new SimpleStringProperty("");
    private final BooleanProperty puedeRetrocederJugada = new SimpleBooleanProperty(false);
    private final BooleanProperty puedeAvanzarJugada = new SimpleBooleanProperty(false);
    private final BooleanProperty puedeAnteriorEjercicio = new SimpleBooleanProperty(false);
    private final ObjectProperty<Optional<String>> movimientoAplicado = new SimpleObjectProperty<>(Optional.empty());
    private final ObjectProperty<Optional<String>> respuestaOponente = new SimpleObjectProperty<>(Optional.empty());

    private SetTactica setActivo;
    private List<EjercicioTactica> colaEjercicios = List.of();
    private int indiceEjercicio = -1;
    private EjercicioTactica ejercicioActual;
    private List<String> solucionUciActual = List.of();
    private List<String> posicionesFenSolucion = List.of();
    private int indiceVisualizacion;
    private int indiceJugada;
    private boolean falloEnEjercicioActual;
    private int intentosEjercicioActual;
    private int pistasEjercicioActual;
    private long tiempoBaseMs;
    private long inicioEjercicioNs;
    private boolean resultadoRegistrado;

    public TacticaViewModel(
            RepositorioTacticas repositorio,
            ServicioTactica servicioTactica,
            RepositorioProgresoTactica repositorioProgreso
    ) {
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio no puede ser nulo");
        this.servicioTactica = Objects.requireNonNull(servicioTactica, "servicioTactica no puede ser nulo");
        this.repositorioProgreso = Objects.requireNonNull(
                repositorioProgreso,
                "repositorioProgreso no puede ser nulo"
        );

        List<SetTactica> sets = this.repositorio.listarSets();
        this.setsDisponibles = FXCollections.unmodifiableObservableList(FXCollections.observableArrayList(sets));

        setSeleccionado.addListener((obs, ant, nuevo) -> actualizarResumenSet(nuevo));
        if (!sets.isEmpty()) {
            setSeleccionado.set(sets.get(0));
        }
    }

    public boolean iniciarEntrenamiento() {
        SetTactica set = setSeleccionado.get();
        if (set == null) {
            mensajeEstado.set("Selecciona un set de táctica.");
            return false;
        }
        List<EjercicioTactica> cargados = new ArrayList<>(repositorio.cargarEjercicios(set));
        if (cargados.isEmpty()) {
            mensajeEstado.set("No se encontraron ejercicios en el set seleccionado.");
            return false;
        }
        if (modoOrden.get() == ModoOrdenTactica.ALEATORIO) {
            Collections.shuffle(cargados);
        }
        setActivo = set;
        colaEjercicios = cargados;
        indiceEjercicio = -1;
        aciertos.set(0);
        fallos.set(0);
        entrenamientoActivo.set(true);
        return avanzarAlSiguienteValido();
    }

    public boolean verificarJugada(String movimientoUci) {
        if (!entrenamientoActivo.get() || ejercicioActual == null) {
            return false;
        }
        EstadoEntrenamiento estadoActual = estado.get();
        if (estadoActual == EstadoEntrenamiento.RESUELTO || estadoActual == EstadoEntrenamiento.COMPLETADO) {
            return false;
        }
        if (indiceJugada >= solucionUciActual.size()) {
            return false;
        }

        intentosEjercicioActual++;
        String jugadaNormalizada = movimientoUci == null ? "" : movimientoUci.trim().toLowerCase();
        String esperada = solucionUciActual.get(indiceJugada).toLowerCase();

        if (!jugadaNormalizada.equals(esperada)) {
            if (!falloEnEjercicioActual) {
                fallos.set(fallos.get() + 1);
                falloEnEjercicioActual = true;
            }
            estado.set(EstadoEntrenamiento.FALLO);
            mensajeEstado.set("No es la mejor jugada. Intenta de nuevo.");
            return false;
        }

        movimientoAplicado.set(Optional.empty());
        movimientoAplicado.set(Optional.of(esperada));
        indiceJugada++;
        indiceVisualizacion = Math.min(indiceJugada, Math.max(0, posicionesFenSolucion.size() - 1));
        actualizarEstadoNavegacionJugadas();
        pistaTexto.set("");

        if (indiceJugada >= solucionUciActual.size()) {
            marcarResuelto();
            return true;
        }

        if (respuestaAutomatica.get()) {
            String replica = solucionUciActual.get(indiceJugada);
            indiceJugada++;
            indiceVisualizacion = Math.min(indiceJugada, Math.max(0, posicionesFenSolucion.size() - 1));
            actualizarEstadoNavegacionJugadas();
            respuestaOponente.set(Optional.empty());
            respuestaOponente.set(Optional.of(replica));
            if (indiceJugada >= solucionUciActual.size()) {
                marcarResuelto();
                return true;
            }
        }

        estado.set(EstadoEntrenamiento.EN_CURSO);
        mensajeEstado.set("¡Bien! Continúa la secuencia.");
        return true;
    }

    public void mostrarPista() {
        if (!pistasHabilitadas.get() || ejercicioActual == null) {
            return;
        }
        if (indiceJugada < ejercicioActual.solucionSan().size()) {
            pistasEjercicioActual++;
            String san = ejercicioActual.solucionSan().get(indiceJugada);
            String uci = indiceJugada < solucionUciActual.size() ? solucionUciActual.get(indiceJugada) : "";
            String casilla = uci.length() >= 2 ? uci.substring(0, 2) : "";
            pistaTexto.set(casilla.isEmpty() ? "Pista: " + san : "Pista: mueve desde " + casilla + " (" + san + ")");
        }
    }

    public void anteriorEjercicio() {
        if (!entrenamientoActivo.get() || indiceEjercicio <= 0) {
            return;
        }
        registrarSiAbandonado();
        retrocederAlAnteriorValido();
    }

    public void irAPrimeraJugada() {
        cambiarIndiceVisualizacion(0);
    }

    public void irAJugadaAnterior() {
        cambiarIndiceVisualizacion(indiceVisualizacion - 1);
    }

    public void irAJugadaSiguiente() {
        cambiarIndiceVisualizacion(indiceVisualizacion + 1);
    }

    public void irAUltimaJugada() {
        cambiarIndiceVisualizacion(obtenerMaximoIndiceVisualizacion());
    }

    private void cambiarIndiceVisualizacion(int nuevoIndice) {
        if (posicionesFenSolucion.isEmpty()) {
            return;
        }
        int max = obtenerMaximoIndiceVisualizacion();
        int acotado = Math.max(0, Math.min(max, nuevoIndice));
        if (acotado != indiceVisualizacion) {
            indiceVisualizacion = acotado;
            fenVisualizado.set(posicionesFenSolucion.get(indiceVisualizacion));
            actualizarEstadoNavegacionJugadas();
        }
    }

    private int obtenerMaximoIndiceVisualizacion() {
        int limite = estado.get() == EstadoEntrenamiento.RESUELTO
                ? posicionesFenSolucion.size() - 1
                : Math.min(indiceJugada, posicionesFenSolucion.size() - 1);
        return Math.max(0, limite);
    }

    private void actualizarEstadoNavegacionJugadas() {
        int max = obtenerMaximoIndiceVisualizacion();
        puedeRetrocederJugada.set(indiceVisualizacion > 0);
        puedeAvanzarJugada.set(indiceVisualizacion < max);
        puedeAnteriorEjercicio.set(entrenamientoActivo.get() && indiceEjercicio > 0);
    }

    public void siguienteEjercicio() {
        if (!entrenamientoActivo.get()) {
            return;
        }
        registrarSiAbandonado();
        avanzarAlSiguienteValido();
    }

    public void actualizarReloj() {
        EstadoEntrenamiento estadoActual = estado.get();
        if (!entrenamientoActivo.get() || inicioEjercicioNs <= 0L) {
            return;
        }
        if (estadoActual == EstadoEntrenamiento.EN_CURSO || estadoActual == EstadoEntrenamiento.FALLO) {
            tiempoTranscurridoTexto.set(formatearTiempo(calcularTiempoTranscurridoMs()));
        }
    }

    public void detenerEntrenamiento() {
        registrarSiAbandonado();
        entrenamientoActivo.set(false);
        estado.set(EstadoEntrenamiento.INACTIVO);
        setActivo = null;
        colaEjercicios = List.of();
        ejercicioActual = null;
        solucionUciActual = List.of();
        posicionesFenSolucion = List.of();
        indiceVisualizacion = 0;
        indiceEjercicio = -1;
        indiceJugada = 0;
        pistaTexto.set("");
        mensajeEstado.set("");
        ultimoTiempoTexto.set("");
        tiempoTranscurridoTexto.set("00:00");
        fenEjercicioActual.set("");
        fenVisualizado.set("");
        actualizarEstadoNavegacionJugadas();
        tituloEjercicio.set("");
        subtituloEjercicio.set("");
        dificultadEjercicio.set("");
        progresoTexto.set("0 / 0");
        movimientoAplicado.set(Optional.empty());
        respuestaOponente.set(Optional.empty());
    }

    private void marcarResuelto() {
        long tiempoMs = calcularTiempoTranscurridoMs();
        this.tiempoBaseMs = tiempoMs;
        this.inicioEjercicioNs = 0L;
        if (!falloEnEjercicioActual) {
            aciertos.set(aciertos.get() + 1);
        }
        registrarIntentoActual(true, tiempoMs);
        estado.set(EstadoEntrenamiento.RESUELTO);
        actualizarEstadoNavegacionJugadas();
        mensajeEstado.set("¡Ejercicio resuelto!");
        tiempoTranscurridoTexto.set(formatearTiempo(tiempoMs));
        ultimoTiempoTexto.set(String.format("Tiempo: %.1f s · Intentos: %d", tiempoMs / 1000.0, intentosEjercicioActual));
    }

    private void registrarSiAbandonado() {
        if (ejercicioActual != null && !resultadoRegistrado && intentosEjercicioActual > 0) {
            registrarIntentoActual(false, calcularTiempoTranscurridoMs());
        }
    }

    private void registrarIntentoActual(boolean resuelto, long tiempoMs) {
        if (setActivo == null || ejercicioActual == null || resultadoRegistrado) {
            return;
        }
        resultadoRegistrado = true;
        repositorioProgreso.registrarIntento(new RegistroIntentoTactica(
                setActivo.id(),
                Math.max(0, indiceEjercicio),
                ejercicioActual.fen(),
                resuelto,
                intentosEjercicioActual,
                tiempoMs,
                pistasEjercicioActual,
                System.currentTimeMillis()
        ));
        actualizarResumenSet(setSeleccionado.get());
    }

    private static String formatearTiempo(long tiempoMs) {
        long segundosTotales = Math.max(0L, tiempoMs / 1000L);
        long minutos = segundosTotales / 60L;
        long segundos = segundosTotales % 60L;
        return String.format("%02d:%02d", minutos, segundos);
    }

    private long calcularTiempoTranscurridoMs() {
        if (inicioEjercicioNs <= 0L) {
            return Math.max(0L, tiempoBaseMs);
        }
        return Math.max(0L, tiempoBaseMs + (System.nanoTime() - inicioEjercicioNs) / 1_000_000L);
    }

    public SesionTactica capturarSesion() {
        if (!entrenamientoActivo.get() || setActivo == null || ejercicioActual == null) {
            return SesionTactica.INACTIVA;
        }
        return new SesionTactica(
                true,
                setActivo.id(),
                modoOrden.get(),
                indiceEjercicio,
                ejercicioActual.fen(),
                indiceJugada,
                aciertos.get(),
                fallos.get(),
                intentosEjercicioActual,
                pistasEjercicioActual,
                falloEnEjercicioActual,
                resultadoRegistrado,
                calcularTiempoTranscurridoMs(),
                estado.get()
        );
    }

    public boolean restaurarSesion(SesionTactica sesion) {
        if (sesion == null || !sesion.activa() || sesion.setId().isBlank()) {
            return false;
        }
        SetTactica set = buscarSetPorId(sesion.setId());
        if (set == null) {
            return false;
        }
        List<EjercicioTactica> cargados = new ArrayList<>(repositorio.cargarEjercicios(set));
        if (cargados.isEmpty()) {
            return false;
        }
        int indice = resolverIndiceEjercicio(cargados, sesion.indiceEjercicio(), sesion.fenEjercicio());
        if (indice < 0) {
            return false;
        }
        EjercicioTactica candidato = cargados.get(indice);
        List<String> uci = servicioTactica.convertirSolucionAUci(candidato.fen(), candidato.solucionSan());
        if (uci.isEmpty()) {
            return false;
        }

        this.setSeleccionado.set(set);
        this.modoOrden.set(sesion.modoOrden());
        this.setActivo = set;
        this.colaEjercicios = cargados;
        this.indiceEjercicio = indice;
        this.aciertos.set(sesion.aciertos());
        this.fallos.set(sesion.fallos());
        this.entrenamientoActivo.set(true);

        cargarEjercicio(candidato, uci);
        this.indiceJugada = Math.max(0, Math.min(uci.size(), sesion.indiceJugada()));
        this.indiceVisualizacion = Math.min(indiceJugada, Math.max(0, posicionesFenSolucion.size() - 1));
        this.falloEnEjercicioActual = sesion.falloEnEjercicio();
        this.intentosEjercicioActual = sesion.intentosEjercicio();
        this.pistasEjercicioActual = sesion.pistasEjercicio();
        this.resultadoRegistrado = sesion.resultadoRegistrado();
        this.tiempoBaseMs = sesion.tiempoTranscurridoMs();

        EstadoEntrenamiento estadoRestaurado = sesion.estado();
        if (estadoRestaurado == EstadoEntrenamiento.RESUELTO) {
            this.inicioEjercicioNs = 0L;
            this.estado.set(EstadoEntrenamiento.RESUELTO);
            this.mensajeEstado.set("¡Ejercicio resuelto!");
            this.ultimoTiempoTexto.set(String.format(
                    "Tiempo: %.1f s · Intentos: %d",
                    tiempoBaseMs / 1000.0,
                    intentosEjercicioActual
            ));
        } else if (estadoRestaurado == EstadoEntrenamiento.COMPLETADO) {
            this.inicioEjercicioNs = 0L;
            this.estado.set(EstadoEntrenamiento.COMPLETADO);
            this.mensajeEstado.set("¡Set completado! Aciertos: " + aciertos.get() + " · Fallos: " + fallos.get());
        } else {
            this.inicioEjercicioNs = System.nanoTime();
            this.estado.set(estadoRestaurado == EstadoEntrenamiento.FALLO
                    ? EstadoEntrenamiento.FALLO
                    : EstadoEntrenamiento.EN_CURSO);
            if (estadoRestaurado == EstadoEntrenamiento.FALLO) {
                this.mensajeEstado.set("No es la mejor jugada. Intenta de nuevo.");
            }
        }

        this.tiempoTranscurridoTexto.set(formatearTiempo(tiempoBaseMs));
        this.fenVisualizado.set(posicionesFenSolucion.get(this.indiceVisualizacion));
        actualizarEstadoNavegacionJugadas();
        return true;
    }

    private SetTactica buscarSetPorId(String id) {
        for (SetTactica set : setsDisponibles) {
            if (set.id().equals(id)) {
                return set;
            }
        }
        return null;
    }

    private static int resolverIndiceEjercicio(
            List<EjercicioTactica> ejercicios,
            int indiceGuardado,
            String fenGuardado
    ) {
        if (indiceGuardado >= 0 && indiceGuardado < ejercicios.size()) {
            if (fenGuardado.isBlank() || ejercicios.get(indiceGuardado).fen().equals(fenGuardado)) {
                return indiceGuardado;
            }
        }
        if (!fenGuardado.isBlank()) {
            for (int i = 0; i < ejercicios.size(); i++) {
                if (ejercicios.get(i).fen().equals(fenGuardado)) {
                    return i;
                }
            }
        }
        return -1;
    }

    private void actualizarResumenSet(SetTactica set) {
        if (set == null) {
            resumenProgresoSet.set("");
            return;
        }
        ResumenProgresoSet resumen = repositorioProgreso.obtenerResumen(set.id());
        if (resumen.totalRegistros() == 0) {
            resumenProgresoSet.set("Sin progreso guardado todavía para este set.");
            return;
        }
        resumenProgresoSet.set(String.format(
                "Resueltos: %d · No resueltos: %d · Promedio: %.1f s · Pistas: %d",
                resumen.resueltos(),
                resumen.fallidos(),
                resumen.tiempoPromedioMs() / 1000.0,
                resumen.totalPistas()
        ));
    }

    private boolean avanzarAlSiguienteValido() {
        while (indiceEjercicio + 1 < colaEjercicios.size()) {
            indiceEjercicio++;
            EjercicioTactica candidato = colaEjercicios.get(indiceEjercicio);
            List<String> uci = servicioTactica.convertirSolucionAUci(candidato.fen(), candidato.solucionSan());
            if (!uci.isEmpty()) {
                cargarEjercicio(candidato, uci);
                return true;
            }
        }
        estado.set(EstadoEntrenamiento.COMPLETADO);
        mensajeEstado.set("¡Set completado! Aciertos: " + aciertos.get() + " · Fallos: " + fallos.get());
        pistaTexto.set("");
        return false;
    }

    private boolean retrocederAlAnteriorValido() {
        while (indiceEjercicio - 1 >= 0) {
            indiceEjercicio--;
            EjercicioTactica candidato = colaEjercicios.get(indiceEjercicio);
            List<String> uci = servicioTactica.convertirSolucionAUci(candidato.fen(), candidato.solucionSan());
            if (!uci.isEmpty()) {
                cargarEjercicio(candidato, uci);
                return true;
            }
        }
        actualizarEstadoNavegacionJugadas();
        return false;
    }

    private void cargarEjercicio(EjercicioTactica ejercicio, List<String> uci) {
        this.ejercicioActual = ejercicio;
        this.solucionUciActual = uci;
        this.posicionesFenSolucion = servicioTactica.generarPosicionesFen(ejercicio.fen(), uci);
        this.indiceJugada = 0;
        this.indiceVisualizacion = 0;
        this.falloEnEjercicioActual = false;
        this.intentosEjercicioActual = 0;
        this.pistasEjercicioActual = 0;
        this.resultadoRegistrado = false;
        this.tiempoBaseMs = 0L;
        this.inicioEjercicioNs = System.nanoTime();

        movimientoAplicado.set(Optional.empty());
        respuestaOponente.set(Optional.empty());
        pistaTexto.set("");
        ultimoTiempoTexto.set("");
        tiempoTranscurridoTexto.set("00:00");
        fenEjercicioActual.set(ejercicio.fen());
        fenVisualizado.set(ejercicio.fen());
        tituloEjercicio.set(ejercicio.titulo());
        subtituloEjercicio.set(ejercicio.subtitulo());
        dificultadEjercicio.set(ejercicio.dificultad());
        progresoTexto.set((indiceEjercicio + 1) + " / " + colaEjercicios.size());

        String turnoTexto = ejercicio.turnoInicial() == Turno.BLANCAS ? "Juegan blancas" : "Juegan negras";
        estado.set(EstadoEntrenamiento.EN_CURSO);
        mensajeEstado.set(turnoTexto + " — encuentra la mejor jugada.");
        actualizarEstadoNavegacionJugadas();
    }

    public ObservableList<SetTactica> getSetsDisponibles() { return setsDisponibles; }
    public ObservableList<ModoOrdenTactica> getModosOrden() { return modosOrden; }
    public SetTactica getSetSeleccionado() { return setSeleccionado.get(); }
    public ObjectProperty<SetTactica> setSeleccionadoProperty() { return setSeleccionado; }
    public ObjectProperty<ModoOrdenTactica> modoOrdenProperty() { return modoOrden; }
    public BooleanProperty pistasHabilitadasProperty() { return pistasHabilitadas; }
    public BooleanProperty respuestaAutomaticaProperty() { return respuestaAutomatica; }
    public EstadoEntrenamiento getEstado() { return estado.get(); }
    public ReadOnlyObjectProperty<EstadoEntrenamiento> estadoProperty() { return estado; }
    public boolean isEntrenamientoActivo() { return entrenamientoActivo.get(); }
    public ReadOnlyBooleanProperty entrenamientoActivoProperty() { return entrenamientoActivo; }
    public String getFenEjercicioActual() { return fenEjercicioActual.get(); }
    public ReadOnlyStringProperty fenEjercicioActualProperty() { return fenEjercicioActual; }
    public ReadOnlyStringProperty fenVisualizadoProperty() { return fenVisualizado; }
    public ReadOnlyBooleanProperty puedeRetrocederJugadaProperty() { return puedeRetrocederJugada; }
    public ReadOnlyBooleanProperty puedeAvanzarJugadaProperty() { return puedeAvanzarJugada; }
    public ReadOnlyBooleanProperty puedeAnteriorEjercicioProperty() { return puedeAnteriorEjercicio; }
    public ReadOnlyStringProperty tituloEjercicioProperty() { return tituloEjercicio; }
    public ReadOnlyStringProperty subtituloEjercicioProperty() { return subtituloEjercicio; }
    public ReadOnlyStringProperty dificultadEjercicioProperty() { return dificultadEjercicio; }
    public ReadOnlyStringProperty mensajeEstadoProperty() { return mensajeEstado; }
    public ReadOnlyStringProperty pistaTextoProperty() { return pistaTexto; }
    public ReadOnlyStringProperty progresoTextoProperty() { return progresoTexto; }
    public ReadOnlyStringProperty tiempoTranscurridoTextoProperty() { return tiempoTranscurridoTexto; }
    public ReadOnlyStringProperty resumenProgresoSetProperty() { return resumenProgresoSet; }
    public ReadOnlyStringProperty ultimoTiempoTextoProperty() { return ultimoTiempoTexto; }
    public ReadOnlyIntegerProperty aciertosProperty() { return aciertos; }
    public ReadOnlyIntegerProperty fallosProperty() { return fallos; }
    public ReadOnlyObjectProperty<Optional<String>> movimientoAplicadoProperty() { return movimientoAplicado; }
    public ReadOnlyObjectProperty<Optional<String>> respuestaOponenteProperty() { return respuestaOponente; }
}
