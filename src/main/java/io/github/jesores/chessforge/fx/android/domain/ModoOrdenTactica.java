package io.github.jesores.chessforge.fx.android.domain;

/**
 * Orden de presentación de los ejercicios en una sesión de táctica.
 */
public enum ModoOrdenTactica {
    SECUENCIAL("En orden"),
    ALEATORIO("Aleatorio");

    private final String etiqueta;

    ModoOrdenTactica(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
