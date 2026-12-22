package io.github.jesores.chessforge.fx.android.domain;

import java.util.Objects;

/**
 * Destinos principales de la barra de navegación inferior.
 * Mantiene el dominio desacoplado de JavaFX e Ikonli usando el literal de icono.
 */
public enum DestinoNavegacion {
    TABLERO("Tablero", "mdi2c-checkerboard", "Ver tablero de ajedrez"),
    TACTICA("Táctica", "mdi2p-puzzle-outline", "Configurar entrenamiento de táctica"),
    AJUSTES("Ajustes", "mdi2c-cog-outline", "Configuración de la aplicación");

    private final String etiqueta;
    private final String iconLiteral;
    private final String descripcionAccesible;

    DestinoNavegacion(String etiqueta, String iconLiteral, String descripcionAccesible) {
        this.etiqueta = Objects.requireNonNull(etiqueta, "etiqueta no puede ser nula");
        this.iconLiteral = Objects.requireNonNull(iconLiteral, "iconLiteral no puede ser nulo");
        this.descripcionAccesible = Objects.requireNonNull(
                descripcionAccesible,
                "descripcionAccesible no puede ser nula"
        );
    }

    public String etiqueta() {
        return etiqueta;
    }

    public String iconLiteral() {
        return iconLiteral;
    }

    public String descripcionAccesible() {
        return descripcionAccesible;
    }
}
