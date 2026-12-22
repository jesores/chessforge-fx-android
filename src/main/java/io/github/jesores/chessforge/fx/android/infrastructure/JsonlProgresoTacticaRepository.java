package io.github.jesores.chessforge.fx.android.infrastructure;

import io.github.jesores.chessforge.fx.android.domain.RegistroIntentoTactica;
import io.github.jesores.chessforge.fx.android.domain.RepositorioProgresoTactica;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Persistencia append-only en formato JSONL (una línea JSON por intento).
 * Cero dependencias externas y cero reflexión: compatible con escritorio y GluonFX Android.
 */
public final class JsonlProgresoTacticaRepository implements RepositorioProgresoTactica {

    private static final String NOMBRE_ARCHIVO = "progreso_tactica.jsonl";
    private static final Pattern PATRON_STRING =
            Pattern.compile("\"%s\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
    private static final Pattern PATRON_BOOLEAN =
            Pattern.compile("\"%s\"\\s*:\\s*(true|false)");
    private static final Pattern PATRON_LONG =
            Pattern.compile("\"%s\"\\s*:\\s*(-?\\d+)");

    private final Path archivoJsonl;

    public JsonlProgresoTacticaRepository() {
        this(resolverRutaPorDefecto());
    }

    public JsonlProgresoTacticaRepository(Path archivoJsonl) {
        this.archivoJsonl = Objects.requireNonNull(archivoJsonl, "archivoJsonl no puede ser nulo");
    }

    public Path getArchivoJsonl() {
        return archivoJsonl;
    }

    @Override
    public void registrarIntento(RegistroIntentoTactica intento) {
        Objects.requireNonNull(intento, "intento no puede ser nulo");
        String linea = serializar(intento) + "\n";
        try {
            Path directorio = archivoJsonl.getParent();
            if (directorio != null && !Files.exists(directorio)) {
                Files.createDirectories(directorio);
            }
            Files.writeString(
                    archivoJsonl,
                    linea,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException ignorada) {
            // No interrumpe el entrenamiento si el almacenamiento no está disponible.
        }
    }

    @Override
    public List<RegistroIntentoTactica> obtenerPorSet(String setId) {
        Objects.requireNonNull(setId, "setId no puede ser nulo");
        if (!Files.exists(archivoJsonl)) {
            return List.of();
        }
        List<RegistroIntentoTactica> resultados = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(archivoJsonl, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                deserializar(linea)
                        .filter(r -> setId.equals(r.setId()))
                        .ifPresent(resultados::add);
            }
        } catch (IOException ex) {
            return List.of();
        }
        return List.copyOf(resultados);
    }

    static String serializar(RegistroIntentoTactica r) {
        return "{\"setId\":\"" + escapar(r.setId())
                + "\",\"indiceEjercicio\":" + r.indiceEjercicio()
                + ",\"fen\":\"" + escapar(r.fen())
                + "\",\"resuelto\":" + r.resuelto()
                + ",\"intentos\":" + r.intentos()
                + ",\"tiempoMs\":" + r.tiempoMs()
                + ",\"pistasUsadas\":" + r.pistasUsadas()
                + ",\"timestampEpochMs\":" + r.timestampEpochMs()
                + "}";
    }

    static Optional<RegistroIntentoTactica> deserializar(String linea) {
        if (linea == null || linea.isBlank()) {
            return Optional.empty();
        }
        Optional<String> setId = leerString(linea, "setId");
        Optional<String> fen = leerString(linea, "fen");
        Optional<Boolean> resuelto = leerBoolean(linea, "resuelto");
        if (setId.isEmpty() || fen.isEmpty() || resuelto.isEmpty()) {
            return Optional.empty();
        }
        int indice = leerLong(linea, "indiceEjercicio").map(Long::intValue).orElse(0);
        int intentos = leerLong(linea, "intentos").map(Long::intValue).orElse(0);
        long tiempoMs = leerLong(linea, "tiempoMs").orElse(0L);
        int pistas = leerLong(linea, "pistasUsadas").map(Long::intValue).orElse(0);
        long timestamp = leerLong(linea, "timestampEpochMs").orElse(0L);

        return Optional.of(new RegistroIntentoTactica(
                setId.get(),
                indice,
                fen.get(),
                resuelto.get(),
                intentos,
                tiempoMs,
                pistas,
                timestamp
        ));
    }

    private static Optional<String> leerString(String json, String clave) {
        Pattern p = Pattern.compile(PATRON_STRING.pattern().formatted(Pattern.quote(clave)));
        Matcher m = p.matcher(json);
        return m.find() ? Optional.of(desescapar(m.group(1))) : Optional.empty();
    }

    private static Optional<Boolean> leerBoolean(String json, String clave) {
        Pattern p = Pattern.compile(PATRON_BOOLEAN.pattern().formatted(Pattern.quote(clave)));
        Matcher m = p.matcher(json);
        return m.find() ? Optional.of(Boolean.parseBoolean(m.group(1))) : Optional.empty();
    }

    private static Optional<Long> leerLong(String json, String clave) {
        Pattern p = Pattern.compile(PATRON_LONG.pattern().formatted(Pattern.quote(clave)));
        Matcher m = p.matcher(json);
        if (!m.find()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Long.parseLong(m.group(1)));
        } catch (NumberFormatException ex) {
            return Optional.empty();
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
