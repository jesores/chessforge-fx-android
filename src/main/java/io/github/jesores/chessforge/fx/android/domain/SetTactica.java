package io.github.jesores.chessforge.fx.android.domain;

import java.util.Objects;

/**
 * Describe un conjunto (archivo .fns) de ejercicios de táctica.
 */
public record SetTactica(
        String id,
        String categoria,
        String nombre,
        String recursoClasspath,
        int cantidadAproximada
) {
    public SetTactica {
        Objects.requireNonNull(id, "id no puede ser nulo");
        Objects.requireNonNull(categoria, "categoria no puede ser nula");
        Objects.requireNonNull(nombre, "nombre no puede ser nulo");
        Objects.requireNonNull(recursoClasspath, "recursoClasspath no puede ser nulo");
        if (cantidadAproximada < 0) {
            throw new IllegalArgumentException("cantidadAproximada no puede ser negativa");
        }
    }

    @Override
    public String toString() {
        return categoria + " · " + nombre + " (" + cantidadAproximada + ")";
    }
}
