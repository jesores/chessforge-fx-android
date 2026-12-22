package io.github.jesores.chessforge.fx.android.domain;

import java.util.Objects;

/**
 * Representa un motor UCI descubierto (paquete OEX en Android o binario local en escritorio).
 */
public record MotorOex(
        String id,
        String nombre,
        String paquete,
        String rutaEjecutable
) {
    public MotorOex {
        Objects.requireNonNull(id, "id no puede ser nulo");
        Objects.requireNonNull(nombre, "nombre no puede ser nulo");
        paquete = paquete == null ? "" : paquete;
        Objects.requireNonNull(rutaEjecutable, "rutaEjecutable no puede ser nula");
    }

    @Override
    public String toString() {
        return paquete.isBlank() ? nombre : nombre + " (" + paquete + ")";
    }
}
