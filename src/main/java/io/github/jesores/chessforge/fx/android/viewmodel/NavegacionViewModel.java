package io.github.jesores.chessforge.fx.android.viewmodel;

import io.github.jesores.chessforge.fx.android.domain.DestinoNavegacion;
import java.util.List;
import java.util.Objects;
import javafx.beans.property.ObjectProperty;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * ViewModel encargado del estado de navegación principal.
 * No importa controles gráficos ni depende de vistas concretas.
 */
public final class NavegacionViewModel {

    private final ObservableList<DestinoNavegacion> destinosInmodificables;
    private final ObjectProperty<DestinoNavegacion> destinoActivo;

    public NavegacionViewModel() {
        this(List.of(DestinoNavegacion.values()), DestinoNavegacion.TABLERO);
    }

    public NavegacionViewModel(List<DestinoNavegacion> destinos, DestinoNavegacion destinoInicial) {
        Objects.requireNonNull(destinos, "destinos no puede ser nulo");
        Objects.requireNonNull(destinoInicial, "destinoInicial no puede ser nulo");
        if (destinos.size() < 3 || destinos.size() > 5) {
            throw new IllegalArgumentException("La navegación inferior admite entre 3 y 5 destinos");
        }
        if (!destinos.contains(destinoInicial)) {
            throw new IllegalArgumentException("El destino inicial debe estar incluido en destinos");
        }
        this.destinosInmodificables = FXCollections.unmodifiableObservableList(
                FXCollections.observableArrayList(destinos)
        );
        this.destinoActivo = new SimpleObjectProperty<>(destinoInicial);
    }

    public void navegarA(DestinoNavegacion destino) {
        Objects.requireNonNull(destino, "destino no puede ser nulo");
        if (!destinosInmodificables.contains(destino)) {
            throw new IllegalArgumentException("Destino no registrado: " + destino);
        }
        if (destinoActivo.get() != destino) {
            destinoActivo.set(destino);
        }
    }

    public DestinoNavegacion getDestinoActivo() {
        return destinoActivo.get();
    }

    public ReadOnlyObjectProperty<DestinoNavegacion> destinoActivoProperty() {
        return destinoActivo;
    }

    public ObservableList<DestinoNavegacion> getDestinos() {
        return destinosInmodificables;
    }
}
