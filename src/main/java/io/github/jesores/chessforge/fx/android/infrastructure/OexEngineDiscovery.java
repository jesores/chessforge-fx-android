package io.github.jesores.chessforge.fx.android.infrastructure;

import io.github.jesores.chessforge.fx.android.domain.MotorOex;
import io.github.jesores.chessforge.fx.android.domain.ProveedorMotoresOex;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * Descubre motores UCI compatibles con Open Exchange (OEX).
 * <ul>
 *   <li>En Android lee el índice generado por {@code OexBridge} en
 *       {@code <dataDir>/.chessforge-fx/oex_engines.txt} (sin JNI ni reflexión extra).</li>
 *   <li>En escritorio también inspecciona {@code ~/.chessforge-fx/engines/} y motores conocidos en {@code PATH}.</li>
 * </ul>
 */
public final class OexEngineDiscovery implements ProveedorMotoresOex {

    private static final String NOMBRE_INDICE_OEX = "oex_engines.txt";
    private static final List<String> MOTORES_CONOCIDOS = List.of(
            "stockfish",
            "reckless",
            "berserk",
            "ethereal",
            "lc0",
            "komodo"
    );

    @Override
    public List<MotorOex> descubrirMotores() {
        Map<String, MotorOex> encontrados = new LinkedHashMap<>();

        leerIndiceOex(resolverRutaIndice(), encontrados);
        if (!SystemInfo.isMobile()) {
            escanearCarpetaLocal(resolverCarpetaMotoresLocales(), encontrados);
            escanearPath(encontrados);
        }

        return List.copyOf(encontrados.values());
    }

    private static void leerIndiceOex(Path archivo, Map<String, MotorOex> destino) {
        if (!Files.exists(archivo)) {
            return;
        }
        try {
            List<String> lineas = Files.readAllLines(archivo, StandardCharsets.UTF_8);
            for (String linea : lineas) {
                String limpia = linea.trim();
                if (limpia.isEmpty() || limpia.startsWith("#")) {
                    continue;
                }
                String[] partes = limpia.split("\\|", 4);
                if (partes.length == 4 && !partes[0].isBlank() && !partes[3].isBlank()) {
                    MotorOex motor = new MotorOex(
                            partes[0].trim(),
                            partes[1].trim(),
                            partes[2].trim(),
                            partes[3].trim()
                    );
                    destino.putIfAbsent(motor.id(), motor);
                }
            }
        } catch (IOException ignorada) {
            // Si el archivo aún no existe o no se puede leer, continúa sin bloquear la UI.
        }
    }

    private static void escanearCarpetaLocal(Path carpeta, Map<String, MotorOex> destino) {
        if (!Files.isDirectory(carpeta)) {
            return;
        }
        try (Stream<Path> stream = Files.list(carpeta)) {
            List<Path> archivos = stream
                    .filter(Files::isRegularFile)
                    .filter(Files::isExecutable)
                    .toList();
            for (Path archivo : archivos) {
                String ruta = archivo.toAbsolutePath().toString();
                String nombre = archivo.getFileName().toString();
                MotorOex motor = new MotorOex("local:" + ruta, nombre, "Local", ruta);
                destino.putIfAbsent(motor.id(), motor);
            }
        } catch (IOException ignorada) {
            // Ignora errores de lectura de la carpeta local opcional.
        }
    }

    private static void escanearPath(Map<String, MotorOex> destino) {
        String pathEnv = System.getenv("PATH");
        if (pathEnv == null || pathEnv.isBlank()) {
            return;
        }
        String separador = System.getProperty("path.separator", ":");
        String[] directorios = pathEnv.split(java.util.regex.Pattern.quote(separador));
        for (String nombreMotor : MOTORES_CONOCIDOS) {
            for (String dir : directorios) {
                if (dir == null || dir.isBlank()) {
                    continue;
                }
                Path candidato = Path.of(dir, nombreMotor);
                if (Files.isRegularFile(candidato) && Files.isExecutable(candidato)) {
                    String ruta = candidato.toAbsolutePath().toString();
                    String nombreVisible = Character.toUpperCase(nombreMotor.charAt(0))
                            + nombreMotor.substring(1);
                    MotorOex motor = new MotorOex("path:" + ruta, nombreVisible, "Sistema", ruta);
                    destino.putIfAbsent(motor.id(), motor);
                    break;
                }
            }
        }
    }

    private static Path resolverRutaIndice() {
        String userHome = System.getProperty("user.home");
        if (userHome != null && !userHome.isBlank()) {
            return Path.of(userHome, ".chessforge-fx", NOMBRE_INDICE_OEX);
        }
        String tmpDir = System.getProperty("java.io.tmpdir", ".");
        return Path.of(tmpDir, "chessforge-fx", NOMBRE_INDICE_OEX);
    }

    private static Path resolverCarpetaMotoresLocales() {
        String userHome = System.getProperty("user.home", ".");
        return Path.of(userHome, ".chessforge-fx", "engines");
    }
}
