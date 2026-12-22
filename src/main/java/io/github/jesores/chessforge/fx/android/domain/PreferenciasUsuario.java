package io.github.jesores.chessforge.fx.android.domain;

import java.util.Objects;

/**
 * Preferencias persistentes del usuario.
 */
public record PreferenciasUsuario(
        TemaApp temaApp,
        String temaTablero,
        String temaPiezas,
        double tamanoIconos,
        double tamanoFuente,
        String motorOexId,
        int hilosMotor,
        int hashTableMb,
        int lineasAnalisis,
        int profundidadMaxima,
        double divisorVertical,
        double divisorHorizontal,
        TamanoDivisor tamanoDivisor
) {
    public static final double ICONO_MIN = 16.0;
    public static final double ICONO_MAX = 32.0;
    public static final double FUENTE_MIN = 11.0;
    public static final double FUENTE_MAX = 22.0;
    public static final int HILOS_MIN = 1;
    public static final int HILOS_MAX = 8;
    public static final int HASH_MIN = 16;
    public static final int HASH_MAX = 512;
    public static final int LINEAS_MIN = 1;
    public static final int LINEAS_MAX = 5;
    public static final int PROFUNDIDAD_MIN = 5;
    public static final int PROFUNDIDAD_MAX = 30;
    public static final double DIVISOR_AUTOMATICO = -1.0;
    public static final double DIVISOR_MIN = 0.15;
    public static final double DIVISOR_MAX = 0.88;

    public static final PreferenciasUsuario POR_DEFECTO = new PreferenciasUsuario(
            TemaApp.PRIMER_DARK,
            "soft_blue.css",
            "Forge",
            20.0,
            14.0,
            "",
            1,
            64,
            1,
            18,
            DIVISOR_AUTOMATICO,
            DIVISOR_AUTOMATICO,
            TamanoDivisor.NORMAL
    );

    public PreferenciasUsuario {
        temaApp = Objects.requireNonNullElse(temaApp, TemaApp.PRIMER_DARK);
        if (temaTablero == null || temaTablero.isBlank()) {
            temaTablero = "soft_blue.css";
        }
        if (temaPiezas == null || temaPiezas.isBlank()) {
            temaPiezas = "Forge";
        }
        tamanoIconos = ajustarRango(tamanoIconos, ICONO_MIN, ICONO_MAX, 20.0);
        tamanoFuente = ajustarRango(tamanoFuente, FUENTE_MIN, FUENTE_MAX, 14.0);
        motorOexId = motorOexId == null ? "" : motorOexId;
        hilosMotor = Math.max(HILOS_MIN, Math.min(HILOS_MAX, hilosMotor));
        hashTableMb = Math.max(HASH_MIN, Math.min(HASH_MAX, hashTableMb));
        lineasAnalisis = Math.max(LINEAS_MIN, Math.min(LINEAS_MAX, lineasAnalisis));
        profundidadMaxima = Math.max(PROFUNDIDAD_MIN, Math.min(PROFUNDIDAD_MAX, profundidadMaxima));
        divisorVertical = normalizarDivisor(divisorVertical);
        divisorHorizontal = normalizarDivisor(divisorHorizontal);
        tamanoDivisor = Objects.requireNonNullElse(tamanoDivisor, TamanoDivisor.NORMAL);
    }

    public static boolean esDivisorPersonalizado(double valor) {
        return !Double.isNaN(valor) && !Double.isInfinite(valor)
                && valor >= DIVISOR_MIN && valor <= DIVISOR_MAX;
    }

    public static double normalizarDivisor(double valor) {
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor < 0.0) {
            return DIVISOR_AUTOMATICO;
        }
        return Math.max(DIVISOR_MIN, Math.min(DIVISOR_MAX, valor));
    }

    private static double ajustarRango(double valor, double min, double max, double defecto) {
        if (Double.isNaN(valor) || Double.isInfinite(valor)) {
            return defecto;
        }
        return Math.max(min, Math.min(max, valor));
    }
}
