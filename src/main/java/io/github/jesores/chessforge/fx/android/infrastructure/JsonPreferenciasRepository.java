package io.github.jesores.chessforge.fx.android.infrastructure;

import io.github.jesores.chessforge.fx.android.domain.PreferenciasUsuario;
import io.github.jesores.chessforge.fx.android.domain.RepositorioPreferencias;
import io.github.jesores.chessforge.fx.android.domain.TamanoDivisor;
import io.github.jesores.chessforge.fx.android.domain.TemaApp;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Persistencia de preferencias en un archivo JSON plano sin dependencias externas
 * ni reflexión (compatible con escritorio y GraalVM native-image / Android).
 */
public final class JsonPreferenciasRepository implements RepositorioPreferencias {

    private static final String NOMBRE_ARCHIVO = "preferencias.json";
    private static final Pattern PATRON_CAMPO_STRING =
            Pattern.compile("\"%s\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
    private static final Pattern PATRON_CAMPO_NUMERO =
            Pattern.compile("\"%s\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)");

    private final Path archivoJson;

    public JsonPreferenciasRepository() {
        this(resolverRutaPorDefecto());
    }

    public JsonPreferenciasRepository(Path archivoJson) {
        this.archivoJson = Objects.requireNonNull(archivoJson, "archivoJson no puede ser nulo");
    }

    public Path getArchivoJson() {
        return archivoJson;
    }

    @Override
    public PreferenciasUsuario cargar() {
        if (!Files.exists(archivoJson)) {
            return PreferenciasUsuario.POR_DEFECTO;
        }
        try {
            String json = Files.readString(archivoJson, StandardCharsets.UTF_8);
            return deserializar(json);
        } catch (IOException | RuntimeException ex) {
            return PreferenciasUsuario.POR_DEFECTO;
        }
    }

    @Override
    public void guardar(PreferenciasUsuario preferencias) {
        Objects.requireNonNull(preferencias, "preferencias no puede ser nulo");
        String json = serializar(preferencias);
        try {
            Path directorio = archivoJson.getParent();
            if (directorio != null && !Files.exists(directorio)) {
                Files.createDirectories(directorio);
            }
            Path temporal = archivoJson.resolveSibling(archivoJson.getFileName() + ".tmp");
            Files.writeString(temporal, json, StandardCharsets.UTF_8);
            try {
                Files.move(temporal, archivoJson,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException ex) {
                Files.move(temporal, archivoJson, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException ex) {
            // Si el directorio no permite escritura atómica temporal, intenta escritura directa.
            try {
                Files.writeString(archivoJson, json, StandardCharsets.UTF_8);
            } catch (IOException ignorada) {
                // Evita romper la interfaz si el almacenamiento no está disponible.
            }
        }
    }

    static String serializar(PreferenciasUsuario preferencias) {
        return "{\n"
                + "  \"temaApp\": \"" + escapar(preferencias.temaApp().name()) + "\",\n"
                + "  \"temaTablero\": \"" + escapar(preferencias.temaTablero()) + "\",\n"
                + "  \"temaPiezas\": \"" + escapar(preferencias.temaPiezas()) + "\",\n"
                + "  \"tamanoIconos\": " + preferencias.tamanoIconos() + ",\n"
                + "  \"tamanoFuente\": " + preferencias.tamanoFuente() + ",\n"
                + "  \"motorOexId\": \"" + escapar(preferencias.motorOexId()) + "\",\n"
                + "  \"hilosMotor\": " + preferencias.hilosMotor() + ",\n"
                + "  \"hashTableMb\": " + preferencias.hashTableMb() + ",\n"
                + "  \"lineasAnalisis\": " + preferencias.lineasAnalisis() + ",\n"
                + "  \"profundidadMaxima\": " + preferencias.profundidadMaxima() + ",\n"
                + "  \"divisorVertical\": " + preferencias.divisorVertical() + ",\n"
                + "  \"divisorHorizontal\": " + preferencias.divisorHorizontal() + ",\n"
                + "  \"tamanoDivisor\": \"" + escapar(preferencias.tamanoDivisor().name()) + "\"\n"
                + "}\n";
    }

    static PreferenciasUsuario deserializar(String json) {
        if (json == null || json.isBlank()) {
            return PreferenciasUsuario.POR_DEFECTO;
        }
        PreferenciasUsuario base = PreferenciasUsuario.POR_DEFECTO;
        TemaApp temaApp = leerString(json, "temaApp")
                .map(TemaApp::desdeNombre)
                .orElse(base.temaApp());
        String temaTablero = leerString(json, "temaTablero")
                .orElse(base.temaTablero());
        String temaPiezas = leerString(json, "temaPiezas")
                .orElse(base.temaPiezas());
        double tamanoIconos = leerNumero(json, "tamanoIconos")
                .orElse(base.tamanoIconos());
        double tamanoFuente = leerNumero(json, "tamanoFuente")
                .orElse(base.tamanoFuente());
        String motorOexId = leerString(json, "motorOexId")
                .orElse(base.motorOexId());
        int hilosMotor = leerNumero(json, "hilosMotor")
                .map(Double::intValue)
                .orElse(base.hilosMotor());
        int hashTableMb = leerNumero(json, "hashTableMb")
                .map(Double::intValue)
                .orElse(base.hashTableMb());
        int lineasAnalisis = leerNumero(json, "lineasAnalisis")
                .map(Double::intValue)
                .orElse(base.lineasAnalisis());
        int profundidadMaxima = leerNumero(json, "profundidadMaxima")
                .map(Double::intValue)
                .orElse(base.profundidadMaxima());
        double divisorVertical = leerNumero(json, "divisorVertical")
                .orElse(base.divisorVertical());
        double divisorHorizontal = leerNumero(json, "divisorHorizontal")
                .orElse(base.divisorHorizontal());
        TamanoDivisor tamanoDivisor = leerString(json, "tamanoDivisor")
                .map(TamanoDivisor::desdeNombre)
                .orElse(base.tamanoDivisor());

        return new PreferenciasUsuario(
                temaApp,
                temaTablero,
                temaPiezas,
                tamanoIconos,
                tamanoFuente,
                motorOexId,
                hilosMotor,
                hashTableMb,
                lineasAnalisis,
                profundidadMaxima,
                divisorVertical,
                divisorHorizontal,
                tamanoDivisor
        );
    }

    private static java.util.Optional<String> leerString(String json, String clave) {
        Pattern patron = Pattern.compile(PATRON_CAMPO_STRING.pattern().formatted(Pattern.quote(clave)));
        Matcher matcher = patron.matcher(json);
        if (!matcher.find()) {
            return java.util.Optional.empty();
        }
        return java.util.Optional.of(desescapar(matcher.group(1)));
    }

    private static java.util.Optional<Double> leerNumero(String json, String clave) {
        Pattern patron = Pattern.compile(PATRON_CAMPO_NUMERO.pattern().formatted(Pattern.quote(clave)));
        Matcher matcher = patron.matcher(json);
        if (!matcher.find()) {
            return java.util.Optional.empty();
        }
        try {
            return java.util.Optional.of(Double.parseDouble(matcher.group(1)));
        } catch (NumberFormatException ex) {
            return java.util.Optional.empty();
        }
    }

    private static String escapar(String valor) {
        return valor.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t");
    }

    private static String desescapar(String valor) {
        StringBuilder sb = new StringBuilder(valor.length());
        for (int i = 0; i < valor.length(); i++) {
            char c = valor.charAt(i);
            if (c == '\\' && i + 1 < valor.length()) {
                char siguiente = valor.charAt(++i);
                switch (siguiente) {
                    case '"' -> sb.append('"');
                    case '\\' -> sb.append('\\');
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    default -> sb.append(siguiente);
                }
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    private static Path resolverRutaPorDefecto() {
        String userHome = System.getProperty("user.home");
        if (userHome != null && !userHome.isBlank()) {
            return Path.of(userHome, ".chessforge-fx", NOMBRE_ARCHIVO);
        }
        String tmpDir = System.getProperty("java.io.tmpdir", ".");
        return Path.of(tmpDir, "chessforge-fx", NOMBRE_ARCHIVO);
    }
}
