package io.github.jesores.chessforge.fx.android.infrastructure;

import io.github.jesores.chessforge.fx.android.domain.DestinoNavegacion;
import io.github.jesores.chessforge.fx.android.domain.EstadoEntrenamiento;
import io.github.jesores.chessforge.fx.android.domain.EstadoSesionApp;
import io.github.jesores.chessforge.fx.android.domain.ModoOrdenTactica;
import io.github.jesores.chessforge.fx.android.domain.RepositorioSesionApp;
import io.github.jesores.chessforge.fx.android.domain.SesionPartida;
import io.github.jesores.chessforge.fx.android.domain.SesionTactica;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Persistencia atómica del estado de sesión en JSON plano sin dependencias externas
 * ni reflexión (compatible con escritorio y GraalVM native-image / Android).
 */
public final class JsonSesionAppRepository implements RepositorioSesionApp {

    private static final String NOMBRE_ARCHIVO = "sesion_app.json";
    private static final Pattern PATRON_ELEMENTO_STRING =
            Pattern.compile("\"((?:\\\\.|[^\"\\\\])*)\"");

    private final Path archivoJson;

    public JsonSesionAppRepository() {
        this(resolverRutaPorDefecto());
    }

    public JsonSesionAppRepository(Path archivoJson) {
        this.archivoJson = Objects.requireNonNull(archivoJson, "archivoJson no puede ser nulo");
    }

    @Override
    public EstadoSesionApp cargar() {
        if (!Files.exists(archivoJson)) {
            return EstadoSesionApp.INICIAL;
        }
        try {
            String json = Files.readString(archivoJson, StandardCharsets.UTF_8);
            return deserializar(json);
        } catch (IOException | RuntimeException ex) {
            return EstadoSesionApp.INICIAL;
        }
    }

    @Override
    public void guardar(EstadoSesionApp sesion) {
        Objects.requireNonNull(sesion, "sesion no puede ser nulo");
        String json = serializar(sesion);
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
            try {
                Files.writeString(archivoJson, json, StandardCharsets.UTF_8);
            } catch (IOException ignorada) {
                // Evita interrumpir la UI si el almacenamiento no está disponible.
            }
        }
    }

    static String serializar(EstadoSesionApp sesion) {
        SesionPartida partida = sesion.partida();
        SesionTactica tactica = sesion.tactica();
        StringBuilder sb = new StringBuilder(512);
        sb.append("{\n");
        sb.append("  \"destinoActivo\": \"").append(escapar(sesion.destinoActivo().name())).append("\",\n");
        sb.append("  \"movimientosUci\": [");
        List<String> movimientos = partida.movimientosUci();
        for (int i = 0; i < movimientos.size(); i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append('"').append(escapar(movimientos.get(i))).append('"');
        }
        sb.append("],\n");
        sb.append("  \"indiceActual\": ").append(partida.indiceActual()).append(",\n");
        sb.append("  \"motorAnalisisActivo\": ").append(partida.motorAnalisisActivo()).append(",\n");
        sb.append("  \"tacticaActiva\": ").append(tactica.activa()).append(",\n");
        sb.append("  \"tacticaSetId\": \"").append(escapar(tactica.setId())).append("\",\n");
        sb.append("  \"tacticaModoOrden\": \"").append(escapar(tactica.modoOrden().name())).append("\",\n");
        sb.append("  \"tacticaIndiceEjercicio\": ").append(tactica.indiceEjercicio()).append(",\n");
        sb.append("  \"tacticaFenEjercicio\": \"").append(escapar(tactica.fenEjercicio())).append("\",\n");
        sb.append("  \"tacticaIndiceJugada\": ").append(tactica.indiceJugada()).append(",\n");
        sb.append("  \"tacticaAciertos\": ").append(tactica.aciertos()).append(",\n");
        sb.append("  \"tacticaFallos\": ").append(tactica.fallos()).append(",\n");
        sb.append("  \"tacticaIntentosEjercicio\": ").append(tactica.intentosEjercicio()).append(",\n");
        sb.append("  \"tacticaPistasEjercicio\": ").append(tactica.pistasEjercicio()).append(",\n");
        sb.append("  \"tacticaFalloEnEjercicio\": ").append(tactica.falloEnEjercicio()).append(",\n");
        sb.append("  \"tacticaResultadoRegistrado\": ").append(tactica.resultadoRegistrado()).append(",\n");
        sb.append("  \"tacticaTiempoMs\": ").append(tactica.tiempoTranscurridoMs()).append(",\n");
        sb.append("  \"tacticaEstado\": \"").append(escapar(tactica.estado().name())).append("\"\n");
        sb.append("}\n");
        return sb.toString();
    }

    static EstadoSesionApp deserializar(String json) {
        if (json == null || json.isBlank()) {
            return EstadoSesionApp.INICIAL;
        }
        DestinoNavegacion destino = leerEnum(json, "destinoActivo", DestinoNavegacion.class, DestinoNavegacion.TABLERO);
        List<String> movimientos = leerListaStrings(json, "movimientosUci");
        int indiceActual = leerLong(json, "indiceActual").map(Long::intValue).orElse(movimientos.size());
        boolean motorActivo = leerBoolean(json, "motorAnalisisActivo").orElse(false);

        SesionPartida partida = new SesionPartida(movimientos, indiceActual, motorActivo);

        boolean tacticaActiva = leerBoolean(json, "tacticaActiva").orElse(false);
        String setId = leerString(json, "tacticaSetId").orElse("");
        ModoOrdenTactica modoOrden = leerEnum(json, "tacticaModoOrden", ModoOrdenTactica.class, ModoOrdenTactica.SECUENCIAL);
        int indiceEjercicio = leerLong(json, "tacticaIndiceEjercicio").map(Long::intValue).orElse(-1);
        String fenEjercicio = leerString(json, "tacticaFenEjercicio").orElse("");
        int indiceJugada = leerLong(json, "tacticaIndiceJugada").map(Long::intValue).orElse(0);
        int aciertos = leerLong(json, "tacticaAciertos").map(Long::intValue).orElse(0);
        int fallos = leerLong(json, "tacticaFallos").map(Long::intValue).orElse(0);
        int intentos = leerLong(json, "tacticaIntentosEjercicio").map(Long::intValue).orElse(0);
        int pistas = leerLong(json, "tacticaPistasEjercicio").map(Long::intValue).orElse(0);
        boolean falloEnEjercicio = leerBoolean(json, "tacticaFalloEnEjercicio").orElse(false);
        boolean resultadoRegistrado = leerBoolean(json, "tacticaResultadoRegistrado").orElse(false);
        long tiempoMs = leerLong(json, "tacticaTiempoMs").orElse(0L);
        EstadoEntrenamiento estado = leerEnum(json, "tacticaEstado", EstadoEntrenamiento.class, EstadoEntrenamiento.INACTIVO);

        SesionTactica tactica = tacticaActiva
                ? new SesionTactica(
                        true, setId, modoOrden, indiceEjercicio, fenEjercicio,
                        indiceJugada, aciertos, fallos, intentos, pistas,
                        falloEnEjercicio, resultadoRegistrado, tiempoMs, estado
                )
                : SesionTactica.INACTIVA;

        return new EstadoSesionApp(destino, partida, tactica);
    }

    private static <E extends Enum<E>> E leerEnum(String json, String clave, Class<E> tipo, E porDefecto) {
        return leerString(json, clave).map(nombre -> {
            try {
                return Enum.valueOf(tipo, nombre);
            } catch (IllegalArgumentException ex) {
                return porDefecto;
            }
        }).orElse(porDefecto);
    }

    private static Optional<String> leerString(String json, String clave) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(clave) + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
        Matcher m = p.matcher(json);
        return m.find() ? Optional.of(desescapar(m.group(1))) : Optional.empty();
    }

    private static Optional<Long> leerLong(String json, String clave) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(clave) + "\"\\s*:\\s*(-?\\d+)");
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

    private static Optional<Boolean> leerBoolean(String json, String clave) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(clave) + "\"\\s*:\\s*(true|false)");
        Matcher m = p.matcher(json);
        return m.find() ? Optional.of(Boolean.parseBoolean(m.group(1))) : Optional.empty();
    }

    private static List<String> leerListaStrings(String json, String clave) {
        Pattern p = Pattern.compile("\"" + Pattern.quote(clave) + "\"\\s*:\\s*\\[(.*?)\\]", Pattern.DOTALL);
        Matcher m = p.matcher(json);
        if (!m.find()) {
            return List.of();
        }
        String contenido = m.group(1);
        List<String> resultado = new ArrayList<>();
        Matcher item = PATRON_ELEMENTO_STRING.matcher(contenido);
        while (item.find()) {
            resultado.add(desescapar(item.group(1)));
        }
        return resultado;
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
