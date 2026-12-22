package io.github.jesores.chessforge.fx.android.infrastructure;

/**
 * Consulta de propiedades del entorno de ejecución para distinguir móvil y escritorio.
 */
public final class SystemInfo {

    private SystemInfo() {
    }

    public static String javaVersion() {
        return System.getProperty("java.version", "");
    }

    public static String javafxVersion() {
        return System.getProperty("javafx.version", "");
    }

    public static String javafxPlatform() {
        return System.getProperty("javafx.platform", "desktop");
    }

    public static boolean isAndroid() {
        return "android".equalsIgnoreCase(javafxPlatform());
    }

    public static boolean isMobile() {
        String platform = javafxPlatform();
        return "android".equalsIgnoreCase(platform) || "ios".equalsIgnoreCase(platform);
    }

}
