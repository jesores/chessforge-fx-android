package io.github.jesores.chessforge.fx.android.viewmodel;

import io.github.jesores.chessforge.fx.android.domain.EstadoPartida;
import io.github.jesores.chessforge.fx.android.domain.JugadaRegistrada;
import io.github.jesores.chessforge.fx.android.domain.ResultadoJugada;
import io.github.jesores.chessforge.fx.android.domain.ServicioPartida;
import io.github.jesores.chessforge.fx.android.domain.Turno;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * ViewModel de la pantalla de partida. Traduce el dominio a propiedades observables de JavaFX
 * sin depender de controles gráficos ni de clases concretas de infraestructura.
 */
public final class PartidaViewModel {

    private final ServicioPartida servicioPartida;

    private final ObjectProperty<Optional<JugadaRegistrada>> ultimaJugadaAprobada =
            new SimpleObjectProperty<>(Optional.empty());
    private final StringProperty fen = new SimpleStringProperty("");
    private final ObjectProperty<Turno> turno = new SimpleObjectProperty<>(Turno.BLANCAS);
    private final BooleanProperty enJaque = new SimpleBooleanProperty(false);
    private final BooleanProperty jaqueMate = new SimpleBooleanProperty(false);
    private final BooleanProperty tablas = new SimpleBooleanProperty(false);
    private final BooleanProperty puedeRetrocederJugada = new SimpleBooleanProperty(false);
    private final BooleanProperty puedeAvanzarJugada = new SimpleBooleanProperty(false);
    private final ObservableList<JugadaRegistrada> historialJugadas =
            FXCollections.observableArrayList();
    private final ObservableList<JugadaRegistrada> historialInmodificable =
            FXCollections.unmodifiableObservableList(historialJugadas);

    public PartidaViewModel(ServicioPartida servicioPartida) {
        this.servicioPartida = Objects.requireNonNull(servicioPartida, "servicioPartida no puede ser nulo");
        historialJugadas.setAll(this.servicioPartida.obtenerHistorial());
        aplicarEstado(this.servicioPartida.obtenerEstadoActual());
    }

    public void reiniciarPartida() {
        EstadoPartida estadoInicial = servicioPartida.reiniciar();
        historialJugadas.clear();
        ultimaJugadaAprobada.set(Optional.empty());
        aplicarEstado(estadoInicial);
    }

    public boolean intentarMovimientoUsuario(String movimientoUci) {
        ResultadoJugada resultado = servicioPartida.intentarJugada(movimientoUci);
        return switch (resultado) {
            case ResultadoJugada.Aplicada(JugadaRegistrada jugada, EstadoPartida nuevoEstado) -> {
                historialJugadas.setAll(servicioPartida.obtenerHistorial());
                ultimaJugadaAprobada.set(Optional.empty());
                ultimaJugadaAprobada.set(Optional.of(jugada));
                aplicarEstado(nuevoEstado);
                yield true;
            }
            case ResultadoJugada.Rechazada rechazada -> false;
        };
    }

    public boolean deshacerUltimaJugada() {
        Optional<EstadoPartida> estadoAnterior = servicioPartida.deshacerUltimaJugada();
        if (estadoAnterior.isEmpty()) {
            return false;
        }
        historialJugadas.setAll(servicioPartida.obtenerHistorial());
        ultimaJugadaAprobada.set(Optional.empty());
        aplicarEstado(estadoAnterior.get());
        return true;
    }

    public void irAPrimeraJugada() {
        aplicarNavegacion(servicioPartida.irAPrimeraPosicion());
    }

    public void irAJugadaAnterior() {
        aplicarNavegacion(servicioPartida.irAPosicionAnterior());
    }

    public void irAJugadaSiguiente() {
        aplicarNavegacion(servicioPartida.irAPosicionSiguiente());
    }

    public void irAUltimaJugada() {
        aplicarNavegacion(servicioPartida.irAUltimaPosicion());
    }

    public void restaurarPartida(List<String> movimientosUci, int indiceActual) {
        servicioPartida.restaurar(movimientosUci, indiceActual);
        historialJugadas.setAll(servicioPartida.obtenerHistorial());
        ultimaJugadaAprobada.set(Optional.empty());
        aplicarEstado(servicioPartida.obtenerEstadoActual());
    }

    public List<String> obtenerMovimientosUci() {
        return historialJugadas.stream().map(JugadaRegistrada::uci).toList();
    }

    public int obtenerIndiceActual() {
        return servicioPartida.obtenerIndiceActual();
    }

    private void aplicarNavegacion(Optional<EstadoPartida> destino) {
        if (destino.isEmpty()) {
            return;
        }
        ultimaJugadaAprobada.set(Optional.empty());
        aplicarEstado(destino.get());
    }

    private void aplicarEstado(EstadoPartida estado) {
        fen.set(estado.fen());
        turno.set(estado.turnoActual());
        enJaque.set(estado.enJaque());
        jaqueMate.set(estado.jaqueMate());
        tablas.set(estado.tablas());
        puedeRetrocederJugada.set(servicioPartida.puedeRetrocederPosicion());
        puedeAvanzarJugada.set(servicioPartida.puedeAvanzarPosicion());
    }

    public Optional<JugadaRegistrada> getUltimaJugadaAprobada() {
        return ultimaJugadaAprobada.get();
    }

    public ReadOnlyObjectProperty<Optional<JugadaRegistrada>> ultimaJugadaAprobadaProperty() {
        return ultimaJugadaAprobada;
    }

    public String getFen() {
        return fen.get();
    }

    public ReadOnlyStringProperty fenProperty() {
        return fen;
    }

    public Turno getTurno() {
        return turno.get();
    }

    public ReadOnlyObjectProperty<Turno> turnoProperty() {
        return turno;
    }

    public boolean isEnJaque() {
        return enJaque.get();
    }

    public ReadOnlyBooleanProperty enJaqueProperty() {
        return enJaque;
    }

    public boolean isJaqueMate() {
        return jaqueMate.get();
    }

    public ReadOnlyBooleanProperty jaqueMateProperty() {
        return jaqueMate;
    }

    public boolean isTablas() {
        return tablas.get();
    }

    public ReadOnlyBooleanProperty tablasProperty() {
        return tablas;
    }

    public ReadOnlyBooleanProperty puedeRetrocederJugadaProperty() {
        return puedeRetrocederJugada;
    }

    public ReadOnlyBooleanProperty puedeAvanzarJugadaProperty() {
        return puedeAvanzarJugada;
    }

    public ObservableList<JugadaRegistrada> getHistorialJugadas() {
        return historialInmodificable;
    }

}
