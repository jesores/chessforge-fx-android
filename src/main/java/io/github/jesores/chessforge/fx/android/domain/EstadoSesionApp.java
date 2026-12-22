package io.github.jesores.chessforge.fx.android.domain;

import java.util.Objects;

/**
 * Snapshot raíz de la sesión completa de la aplicación para sobrevivir
 * cierres abruptos del proceso en Android (process death).
 */
public record EstadoSesionApp(
        DestinoNavegacion destinoActivo,
        SesionPartida partida,
        SesionTactica tactica
) {
    public static final EstadoSesionApp INICIAL = new EstadoSesionApp(
            DestinoNavegacion.TABLERO,
            SesionPartida.INICIAL,
            SesionTactica.INACTIVA
    );

    public EstadoSesionApp {
        destinoActivo = Objects.requireNonNullElse(destinoActivo, DestinoNavegacion.TABLERO);
        partida = Objects.requireNonNullElse(partida, SesionPartida.INICIAL);
        tactica = Objects.requireNonNullElse(tactica, SesionTactica.INACTIVA);
    }
}
