package io.github.jesores.chessforge.fx.android.domain;

import java.util.Locale;
import java.util.Objects;

/**
 * Temas visuales soportados por la aplicación (AtlantaFX base).
 * Mantiene compatibilidad hacia atrás con los nombres heredados {@code OSCURO} y {@code CLARO}.
 */
public enum TemaApp {
    PRIMER_DARK("Primer Dark", "theme-dark"),
    PRIMER_LIGHT("Primer Light", "theme-light"),
    NORD_DARK("Nord Dark", "theme-dark"),
    NORD_LIGHT("Nord Light", "theme-light"),
    CUPERTINO_DARK("Cupertino Dark", "theme-dark"),
    CUPERTINO_LIGHT("Cupertino Light", "theme-light"),
    DRACULA("Dracula", "theme-dark");

    private final String etiqueta;
    private final String claseCss;

    TemaApp(String etiqueta, String claseCss) {
        this.etiqueta = Objects.requireNonNull(etiqueta, "etiqueta no puede ser nula");
        this.claseCss = Objects.requireNonNull(claseCss, "claseCss no puede ser nula");
    }

    public String etiqueta() {
        return etiqueta;
    }

    public String claseCss() {
        return claseCss;
    }

    public static TemaApp desdeNombre(String valor) {
        if (valor == null || valor.isBlank()) {
            return PRIMER_DARK;
        }
        String normalizado = valor.trim().toUpperCase(Locale.ROOT);
        if ("OSCURO".equals(normalizado)) {
            return PRIMER_DARK;
        }
        if ("CLARO".equals(normalizado)) {
            return PRIMER_LIGHT;
        }
        for (TemaApp tema : values()) {
            if (tema.name().equals(normalizado)) {
                return tema;
            }
        }
        return PRIMER_DARK;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
