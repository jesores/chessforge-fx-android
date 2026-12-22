package io.github.jesores.chessforge.fx.android.viewmodel;

import io.github.jesores.chessforge.fx.android.domain.MotorOex;
import io.github.jesores.chessforge.fx.android.domain.PreferenciasUsuario;
import io.github.jesores.chessforge.fx.android.domain.ProveedorMotoresOex;
import io.github.jesores.chessforge.fx.android.domain.ProveedorOpcionesVisuales;
import io.github.jesores.chessforge.fx.android.domain.RepositorioPreferencias;
import io.github.jesores.chessforge.fx.android.domain.TamanoDivisor;
import io.github.jesores.chessforge.fx.android.domain.TemaApp;
import java.util.List;
import java.util.Objects;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.IntegerProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyDoubleProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * ViewModel de la pantalla de Ajustes. Carga y persiste automáticamente
 * las preferencias visuales y de motor UCI/OEX mediante {@link RepositorioPreferencias}.
 */
public final class AjustesViewModel {

    private static final List<Integer> VALORES_HASH = List.of(16, 32, 64, 128, 256, 512);

    private final RepositorioPreferencias repositorio;
    private final ProveedorMotoresOex proveedorMotores;

    private final ObservableList<TemaApp> temasDisponibles =
            FXCollections.unmodifiableObservableList(FXCollections.observableArrayList(TemaApp.values()));
    private final ObservableList<TamanoDivisor> tamanosDivisorDisponibles =
            FXCollections.unmodifiableObservableList(FXCollections.observableArrayList(TamanoDivisor.values()));
    private final ObservableList<String> temasTableroDisponibles;
    private final ObservableList<String> temasPiezasDisponibles;
    private final ObservableList<Integer> opcionesHashMb =
            FXCollections.unmodifiableObservableList(FXCollections.observableArrayList(VALORES_HASH));
    private final ObservableList<MotorOex> motoresDisponibles = FXCollections.observableArrayList();
    private final ObservableList<MotorOex> motoresInmodificables =
            FXCollections.unmodifiableObservableList(motoresDisponibles);

    private final ObjectProperty<TemaApp> temaApp = new SimpleObjectProperty<>();
    private final StringProperty temaTablero = new SimpleStringProperty();
    private final StringProperty temaPiezas = new SimpleStringProperty();
    private final DoubleProperty tamanoIconos = new SimpleDoubleProperty();
    private final DoubleProperty tamanoFuente = new SimpleDoubleProperty();
    private final ObjectProperty<MotorOex> motorSeleccionado = new SimpleObjectProperty<>();
    private final IntegerProperty hilosMotor = new SimpleIntegerProperty();
    private final IntegerProperty hashTableMb = new SimpleIntegerProperty();
    private final IntegerProperty lineasAnalisis = new SimpleIntegerProperty();
    private final IntegerProperty profundidadMaxima = new SimpleIntegerProperty();
    private final DoubleProperty divisorVertical =
            new SimpleDoubleProperty(PreferenciasUsuario.DIVISOR_AUTOMATICO);
    private final DoubleProperty divisorHorizontal =
            new SimpleDoubleProperty(PreferenciasUsuario.DIVISOR_AUTOMATICO);
    private final ObjectProperty<TamanoDivisor> tamanoDivisor =
            new SimpleObjectProperty<>(TamanoDivisor.NORMAL);
    private final StringProperty estadoMotores = new SimpleStringProperty("");
    private final StringProperty estadoGuardado = new SimpleStringProperty("");

    private boolean actualizandoEnBloque;
    private String motorIdPendiente = "";

    public AjustesViewModel(
            RepositorioPreferencias repositorio,
            ProveedorOpcionesVisuales proveedorOpciones,
            ProveedorMotoresOex proveedorMotores
    ) {
        this.repositorio = Objects.requireNonNull(repositorio, "repositorio no puede ser nulo");
        Objects.requireNonNull(proveedorOpciones, "proveedorOpciones no puede ser nulo");
        this.proveedorMotores = Objects.requireNonNull(proveedorMotores, "proveedorMotores no puede ser nulo");

        this.temasTableroDisponibles = FXCollections.unmodifiableObservableList(
                FXCollections.observableArrayList(proveedorOpciones.obtenerTemasTablero())
        );
        this.temasPiezasDisponibles = FXCollections.unmodifiableObservableList(
                FXCollections.observableArrayList(proveedorOpciones.obtenerTemasPiezas())
        );

        PreferenciasUsuario inicial = this.repositorio.cargar();
        motorIdPendiente = inicial.motorOexId();
        refrescarMotores();
        aplicarPreferencias(inicial, false);

        temaApp.addListener((obs, ant, nuevo) -> alCambiarPreferencia());
        temaTablero.addListener((obs, ant, nuevo) -> alCambiarPreferencia());
        temaPiezas.addListener((obs, ant, nuevo) -> alCambiarPreferencia());
        tamanoIconos.addListener((obs, ant, nuevo) -> alCambiarPreferencia());
        tamanoFuente.addListener((obs, ant, nuevo) -> alCambiarPreferencia());
        motorSeleccionado.addListener((obs, ant, nuevo) -> {
            motorIdPendiente = nuevo == null ? "" : nuevo.id();
            alCambiarPreferencia();
        });
        hilosMotor.addListener((obs, ant, nuevo) -> alCambiarPreferencia());
        hashTableMb.addListener((obs, ant, nuevo) -> alCambiarPreferencia());
        lineasAnalisis.addListener((obs, ant, nuevo) -> alCambiarPreferencia());
        profundidadMaxima.addListener((obs, ant, nuevo) -> alCambiarPreferencia());
        divisorVertical.addListener((obs, ant, nuevo) -> alCambiarPreferencia());
        divisorHorizontal.addListener((obs, ant, nuevo) -> alCambiarPreferencia());
        tamanoDivisor.addListener((obs, ant, nuevo) -> alCambiarPreferencia());
    }

    public void refrescarMotores() {
        boolean previo = actualizandoEnBloque;
        actualizandoEnBloque = true;
        try {
            List<MotorOex> descubiertos = proveedorMotores.descubrirMotores();
            motoresDisponibles.setAll(descubiertos);
            MotorOex coincidencia = buscarMotorPorId(motorIdPendiente);
            motorSeleccionado.set(coincidencia);
            if (descubiertos.isEmpty()) {
                estadoMotores.set("No se encontraron motores OEX instalados.");
            } else if (descubiertos.size() == 1) {
                estadoMotores.set("1 motor detectado.");
            } else {
                estadoMotores.set(descubiertos.size() + " motores detectados.");
            }
        } finally {
            actualizandoEnBloque = previo;
        }
    }

    public void restaurarPorDefecto() {
        aplicarPreferencias(PreferenciasUsuario.POR_DEFECTO, true);
    }

    public void guardarPosicionDivisor(boolean vertical, double posicion) {
        double normalizado = Math.round(PreferenciasUsuario.normalizarDivisor(posicion) * 10000.0) / 10000.0;
        DoubleProperty destino = vertical ? divisorVertical : divisorHorizontal;
        if (Math.abs(destino.get() - normalizado) >= 0.002) {
            destino.set(normalizado);
        }
    }

    public PreferenciasUsuario obtenerPreferenciasActuales() {
        MotorOex motor = motorSeleccionado.get();
        return new PreferenciasUsuario(
                temaApp.get(),
                temaTablero.get(),
                temaPiezas.get(),
                Math.round(tamanoIconos.get()),
                Math.round(tamanoFuente.get()),
                motor == null ? "" : motor.id(),
                hilosMotor.get(),
                hashTableMb.get(),
                lineasAnalisis.get(),
                profundidadMaxima.get(),
                divisorVertical.get(),
                divisorHorizontal.get(),
                tamanoDivisor.get()
        );
    }

    private void aplicarPreferencias(PreferenciasUsuario prefs, boolean guardar) {
        actualizandoEnBloque = true;
        try {
            temaApp.set(prefs.temaApp());
            temaTablero.set(seleccionarValido(prefs.temaTablero(), temasTableroDisponibles,
                    PreferenciasUsuario.POR_DEFECTO.temaTablero()));
            temaPiezas.set(seleccionarValido(prefs.temaPiezas(), temasPiezasDisponibles,
                    PreferenciasUsuario.POR_DEFECTO.temaPiezas()));
            tamanoIconos.set(prefs.tamanoIconos());
            tamanoFuente.set(prefs.tamanoFuente());
            motorIdPendiente = prefs.motorOexId();
            motorSeleccionado.set(buscarMotorPorId(motorIdPendiente));
            hilosMotor.set(prefs.hilosMotor());
            hashTableMb.set(ajustarHashDisponible(prefs.hashTableMb()));
            lineasAnalisis.set(prefs.lineasAnalisis());
            profundidadMaxima.set(prefs.profundidadMaxima());
            divisorVertical.set(prefs.divisorVertical());
            divisorHorizontal.set(prefs.divisorHorizontal());
            tamanoDivisor.set(prefs.tamanoDivisor());
        } finally {
            actualizandoEnBloque = false;
        }
        if (guardar) {
            persistir();
        }
    }

    private MotorOex buscarMotorPorId(String id) {
        if (id == null || id.isBlank()) {
            return null;
        }
        for (MotorOex motor : motoresDisponibles) {
            if (motor.id().equals(id)) {
                return motor;
            }
        }
        return null;
    }

    private int ajustarHashDisponible(int valor) {
        if (VALORES_HASH.contains(valor)) {
            return valor;
        }
        int masCercano = VALORES_HASH.get(0);
        int mejorDiff = Math.abs(valor - masCercano);
        for (int candidato : VALORES_HASH) {
            int diff = Math.abs(valor - candidato);
            if (diff < mejorDiff) {
                mejorDiff = diff;
                masCercano = candidato;
            }
        }
        return masCercano;
    }

    private void alCambiarPreferencia() {
        if (actualizandoEnBloque) {
            return;
        }
        persistir();
    }

    private void persistir() {
        repositorio.guardar(obtenerPreferenciasActuales());
        estadoGuardado.set("Preferencias guardadas");
    }

    private static String seleccionarValido(String valor, List<String> opciones, String respaldo) {
        if (opciones.contains(valor)) {
            return valor;
        }
        if (opciones.contains(respaldo)) {
            return respaldo;
        }
        return opciones.isEmpty() ? respaldo : opciones.get(0);
    }

    public ObservableList<TemaApp> getTemasDisponibles() { return temasDisponibles; }
    public ObservableList<TamanoDivisor> getTamanosDivisorDisponibles() { return tamanosDivisorDisponibles; }
    public ObservableList<String> getTemasTableroDisponibles() { return temasTableroDisponibles; }
    public ObservableList<String> getTemasPiezasDisponibles() { return temasPiezasDisponibles; }
    public ObservableList<MotorOex> getMotoresDisponibles() { return motoresInmodificables; }
    public ObservableList<Integer> getOpcionesHashMb() { return opcionesHashMb; }

    public TemaApp getTemaApp() { return temaApp.get(); }
    public ObjectProperty<TemaApp> temaAppProperty() { return temaApp; }
    public String getTemaTablero() { return temaTablero.get(); }
    public StringProperty temaTableroProperty() { return temaTablero; }
    public String getTemaPiezas() { return temaPiezas.get(); }
    public StringProperty temaPiezasProperty() { return temaPiezas; }
    public double getTamanoIconos() { return tamanoIconos.get(); }
    public DoubleProperty tamanoIconosProperty() { return tamanoIconos; }
    public double getTamanoFuente() { return tamanoFuente.get(); }
    public DoubleProperty tamanoFuenteProperty() { return tamanoFuente; }
    public MotorOex getMotorSeleccionado() { return motorSeleccionado.get(); }
    public ObjectProperty<MotorOex> motorSeleccionadoProperty() { return motorSeleccionado; }
    public int getHilosMotor() { return hilosMotor.get(); }
    public IntegerProperty hilosMotorProperty() { return hilosMotor; }
    public int getHashTableMb() { return hashTableMb.get(); }
    public IntegerProperty hashTableMbProperty() { return hashTableMb; }
    public int getLineasAnalisis() { return lineasAnalisis.get(); }
    public IntegerProperty lineasAnalisisProperty() { return lineasAnalisis; }
    public int getProfundidadMaxima() { return profundidadMaxima.get(); }
    public IntegerProperty profundidadMaximaProperty() { return profundidadMaxima; }
    public double getDivisorVertical() { return divisorVertical.get(); }
    public ReadOnlyDoubleProperty divisorVerticalProperty() { return divisorVertical; }
    public double getDivisorHorizontal() { return divisorHorizontal.get(); }
    public ReadOnlyDoubleProperty divisorHorizontalProperty() { return divisorHorizontal; }
    public TamanoDivisor getTamanoDivisor() { return tamanoDivisor.get(); }
    public ObjectProperty<TamanoDivisor> tamanoDivisorProperty() { return tamanoDivisor; }
    public ReadOnlyStringProperty estadoMotoresProperty() { return estadoMotores; }
    public ReadOnlyStringProperty estadoGuardadoProperty() { return estadoGuardado; }
}
