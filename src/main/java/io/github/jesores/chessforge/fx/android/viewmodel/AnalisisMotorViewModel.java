package io.github.jesores.chessforge.fx.android.viewmodel;

import io.github.jesores.chessforge.fx.android.domain.ConfiguracionMotor;
import io.github.jesores.chessforge.fx.android.domain.LineaAnalisis;
import io.github.jesores.chessforge.fx.android.domain.MotorAnalisis;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;
import javafx.application.Platform;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyStringProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * ViewModel para el modo de análisis con motor UCI/OEX en la vista Tablero.
 */
public final class AnalisisMotorViewModel {

    private final MotorAnalisis motorAnalisis;
    private final AtomicLong generacionUi = new AtomicLong(0);

    private final BooleanProperty ejecutando = new SimpleBooleanProperty(false);
    private final StringProperty estadoTexto = new SimpleStringProperty("Motor detenido");
    private final ObservableList<LineaAnalisis> lineasInternas = FXCollections.observableArrayList();
    private final ObservableList<LineaAnalisis> lineasInmodificables =
            FXCollections.unmodifiableObservableList(lineasInternas);

    private int maxLineas = 1;

    public AnalisisMotorViewModel(MotorAnalisis motorAnalisis) {
        this.motorAnalisis = Objects.requireNonNull(motorAnalisis, "motorAnalisis no puede ser nulo");
    }

    public void alternarAnalisis(ConfiguracionMotor configuracion, String fenActual) {
        if (ejecutando.get()) {
            detenerAnalisis();
        } else {
            iniciarAnalisis(configuracion, fenActual);
        }
    }

    public void iniciarAnalisis(ConfiguracionMotor configuracion, String fenActual) {
        if (configuracion == null) {
            estadoTexto.set("Selecciona un motor OEX en Ajustes.");
            return;
        }
        maxLineas = configuracion.lineasAnalisis();
        generacionUi.incrementAndGet();
        lineasInternas.clear();
        motorAnalisis.iniciar(
                configuracion,
                this::alRecibirLinea,
                this::alCambiarEstado
        );
        boolean activo = motorAnalisis.estaActivo();
        ejecutando.set(activo);
        if (activo && fenActual != null && !fenActual.isBlank()) {
            motorAnalisis.analizarPosicion(fenActual);
        }
    }

    public void actualizarPosicion(String fen) {
        if (ejecutando.get() && motorAnalisis.estaActivo() && fen != null && !fen.isBlank()) {
            generacionUi.incrementAndGet();
            lineasInternas.clear();
            motorAnalisis.analizarPosicion(fen);
        }
    }

    public void detenerAnalisis() {
        generacionUi.incrementAndGet();
        motorAnalisis.detener();
        ejecutando.set(false);
        lineasInternas.clear();
        estadoTexto.set("Motor detenido");
    }

    private void alRecibirLinea(LineaAnalisis linea) {
        if (linea.multipv() > maxLineas) {
            return;
        }
        long gen = generacionUi.get();
        Platform.runLater(() -> {
            if (!ejecutando.get() || generacionUi.get() != gen) {
                return;
            }
            int indice = -1;
            for (int i = 0; i < lineasInternas.size(); i++) {
                if (lineasInternas.get(i).multipv() == linea.multipv()) {
                    indice = i;
                    break;
                }
            }
            if (indice >= 0) {
                lineasInternas.set(indice, linea);
            } else {
                int posInsercion = 0;
                while (posInsercion < lineasInternas.size()
                        && lineasInternas.get(posInsercion).multipv() < linea.multipv()) {
                    posInsercion++;
                }
                lineasInternas.add(posInsercion, linea);
            }
        });
    }

    private void alCambiarEstado(String mensaje) {
        Platform.runLater(() -> {
            estadoTexto.set(mensaje);
            ejecutando.set(motorAnalisis.estaActivo());
        });
    }

    public boolean isEjecutando() {
        return ejecutando.get();
    }

    public ReadOnlyBooleanProperty ejecutandoProperty() {
        return ejecutando;
    }

    public ReadOnlyStringProperty estadoTextoProperty() {
        return estadoTexto;
    }

    public ObservableList<LineaAnalisis> getLineas() {
        return lineasInmodificables;
    }
}
