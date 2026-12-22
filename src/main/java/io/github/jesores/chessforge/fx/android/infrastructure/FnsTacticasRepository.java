package io.github.jesores.chessforge.fx.android.infrastructure;

import io.github.jesores.chessforge.fx.android.domain.EjercicioTactica;
import io.github.jesores.chessforge.fx.android.domain.RepositorioTacticas;
import io.github.jesores.chessforge.fx.android.domain.SetTactica;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Repositorio de ejercicios tácticos en formato .fns.
 * Carga únicamente el set seleccionado bajo demanda desde el classpath
 * (con respaldo en ./data/tactics para desarrollo local).
 */
public final class FnsTacticasRepository implements RepositorioTacticas {

    private static final Pattern PATRON_COMENTARIOS = Pattern.compile("\\{[^}]*}");
    private static final Pattern PATRON_VARIANTES = Pattern.compile("\\([^)]*\\)");
    private static final Pattern PATRON_NUMERO_JUGADA = Pattern.compile("^\\d+\\.+$");
    private static final Pattern PATRON_NAG = Pattern.compile("^\\$\\d+$");

    private static final List<SetTactica> CATALOGO = List.of(
            new SetTactica("uwe-pin", "Uwe Auerswald", "Pin", "tactics/UweAuerswald/Pin.fns", 182),
            new SetTactica("uwe-decoy", "Uwe Auerswald", "Decoy", "tactics/UweAuerswald/Decoy.fns", 419),
            new SetTactica("uwe-deflection", "Uwe Auerswald", "Deflection", "tactics/UweAuerswald/Deflection.fns", 772),
            new SetTactica("uwe-removal", "Uwe Auerswald", "Removal", "tactics/UweAuerswald/Removal.fns", 320),
            new SetTactica("uwe-removal-def", "Uwe Auerswald", "Removal of Defence", "tactics/UweAuerswald/RemovalDefence.fns", 875),
            new SetTactica("uwe-interference", "Uwe Auerswald", "Interference", "tactics/UweAuerswald/Interference.fns", 119),
            new SetTactica("uwe-promotion", "Uwe Auerswald", "Pawn Promotion", "tactics/UweAuerswald/PawnPromotion.fns", 243),
            new SetTactica("uwe-drawing", "Uwe Auerswald", "Drawing Combinations", "tactics/UweAuerswald/DrawingCombinations.fns", 113),
            new SetTactica("uwe-different", "Uwe Auerswald", "Different Themes", "tactics/UweAuerswald/DifferentThemes.fns", 475),
            new SetTactica("wp-1", "Woodpecker", "Woodpecker 1", "tactics/Woodpecker/woodpecker1.fns", 1127),
            new SetTactica("wp-2", "Woodpecker", "Woodpecker 2", "tactics/Woodpecker/woodpecker2.fns", 1000)
    );

    @Override
    public List<SetTactica> listarSets() {
        return CATALOGO;
    }

    @Override
    public List<EjercicioTactica> cargarEjercicios(SetTactica set) {
        Objects.requireNonNull(set, "set no puede ser nulo");
        List<EjercicioTactica> ejercicios = new ArrayList<>();
        try (BufferedReader reader = abrirLector(set.recursoClasspath())) {
            if (reader == null) {
                return List.of();
            }
            String linea;
            while ((linea = reader.readLine()) != null) {
                parsearLinea(linea).ifPresent(ejercicios::add);
            }
        } catch (IOException ex) {
            return List.of();
        }
        return List.copyOf(ejercicios);
    }

    private static BufferedReader abrirLector(String recursoClasspath) throws IOException {
        InputStream stream = FnsTacticasRepository.class.getClassLoader().getResourceAsStream(recursoClasspath);
        if (stream != null) {
            return new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8));
        }
        Path archivoLocal = Path.of("data").resolve(recursoClasspath);
        if (Files.exists(archivoLocal)) {
            return Files.newBufferedReader(archivoLocal, StandardCharsets.UTF_8);
        }
        return null;
    }

    static java.util.Optional<EjercicioTactica> parsearLinea(String linea) {
        if (linea == null) {
            return java.util.Optional.empty();
        }
        String limpia = linea.trim();
        if (limpia.isEmpty() || limpia.startsWith("#")) {
            return java.util.Optional.empty();
        }
        String[] partes = limpia.split("\\|", -1);
        if (partes.length < 3) {
            return java.util.Optional.empty();
        }
        String fen = partes[0].trim();
        if (fen.isEmpty()) {
            return java.util.Optional.empty();
        }

        List<String> solucionSan = extraerJugadasSan(partes[2]);
        if (solucionSan.isEmpty()) {
            return java.util.Optional.empty();
        }

        String[] meta = partes[1].split("<br\\s*/?>");
        String titulo = meta.length > 1 ? meta[1].trim() : (meta.length > 0 ? meta[0].trim() : "");
        String subtitulo = meta.length > 0 ? meta[0].trim() : "";
        String dificultad = "";
        for (String fragmento : meta) {
            String texto = fragmento.trim();
            if (texto.toLowerCase().startsWith("difficulty")) {
                dificultad = texto;
            } else if (meta.length > 3 && texto.contains("·")) {
                subtitulo = texto;
            }
        }

        return java.util.Optional.of(new EjercicioTactica(fen, titulo, subtitulo, dificultad, solucionSan));
    }

    static List<String> extraerJugadasSan(String textoSolucion) {
        if (textoSolucion == null || textoSolucion.isBlank()) {
            return List.of();
        }
        String sinComentarios = PATRON_COMENTARIOS.matcher(textoSolucion).replaceAll(" ");
        // Elimina variantes anidadas simples iterando brevemente.
        String sinVariantes = sinComentarios;
        String anterior;
        do {
            anterior = sinVariantes;
            sinVariantes = PATRON_VARIANTES.matcher(sinVariantes).replaceAll(" ");
        } while (!sinVariantes.equals(anterior));

        List<String> jugadas = new ArrayList<>();
        for (String tokenRaw : sinVariantes.trim().split("\\s+")) {
            String token = tokenRaw.trim();
            if (token.isEmpty()) {
                continue;
            }
            if (esResultado(token) || PATRON_NAG.matcher(token).matches()
                    || PATRON_NUMERO_JUGADA.matcher(token).matches()) {
                continue;
            }
            // Maneja casos pegados como "1.Bxe5" o "30...Rxh2+"
            int idxPunto = token.lastIndexOf('.');
            if (idxPunto >= 0 && token.substring(0, idxPunto).chars().allMatch(Character::isDigit)) {
                token = token.substring(idxPunto + 1).trim();
            }
            if (token.isEmpty() || esResultado(token)) {
                continue;
            }
            // Quita sufijos de anotación ! / ?
            token = token.replaceAll("[!?]+$", "");
            if (!token.isEmpty()) {
                jugadas.add(token);
            }
        }
        return jugadas;
    }

    private static boolean esResultado(String token) {
        return "1-0".equals(token) || "0-1".equals(token)
                || "1/2-1/2".equals(token) || "*".equals(token);
    }
}
