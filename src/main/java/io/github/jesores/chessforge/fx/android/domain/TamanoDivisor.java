package io.github.jesores.chessforge.fx.android.domain;

import java.util.Objects;

/**
 * Niveles configurables para el grosor táctil y visual del divisor del tablero.
 */
public enum TamanoDivisor {
    COMPACTO("Compacto", "split-divider-compact"),
    NORMAL("Normal", "split-divider-normal"),
    GRANDE("Grande", "split-divider-large");

    private final String etiqueta;
    private final String claseCss;

    TamanoDivisor(String etiqueta, String claseCss) {
        this.etiqueta = Objects.requireNonNull(etiqueta, "etiqueta no puede ser nula");
        this.claseCss = Objects.requireNonNull(claseCss, "claseCss no puede ser nula");
    }

    public String etiqueta() {
        return etiqueta;
    }

    public String claseCss() {
        return claseCss;
    }

    public static TamanoDivisor desdeNombre(String valor) {
        if (valor == null || valor.isBlank()) {
            return NORMAL;
        }
        for (TamanoDivisor tamano : values()) {
            if (tamano.name().equalsIgnoreCase(valor.trim())) {
                return tamano;
            }
        }
        return NORMAL;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
