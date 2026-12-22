package io.github.jesores.chessforge.fx.android.view;

import java.io.IOException;
import java.io.InputStream;
import java.lang.ref.SoftReference;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.materialdesign2.MaterialDesignA;
import org.kordamp.ikonli.materialdesign2.MaterialDesignB;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;
import org.kordamp.ikonli.materialdesign2.MaterialDesignD;
import org.kordamp.ikonli.materialdesign2.MaterialDesignE;
import org.kordamp.ikonli.materialdesign2.MaterialDesignF;
import org.kordamp.ikonli.materialdesign2.MaterialDesignG;
import org.kordamp.ikonli.materialdesign2.MaterialDesignH;
import org.kordamp.ikonli.materialdesign2.MaterialDesignI;
import org.kordamp.ikonli.materialdesign2.MaterialDesignJ;
import org.kordamp.ikonli.materialdesign2.MaterialDesignK;
import org.kordamp.ikonli.materialdesign2.MaterialDesignL;
import org.kordamp.ikonli.materialdesign2.MaterialDesignM;
import org.kordamp.ikonli.materialdesign2.MaterialDesignN;
import org.kordamp.ikonli.materialdesign2.MaterialDesignO;
import org.kordamp.ikonli.materialdesign2.MaterialDesignP;
import org.kordamp.ikonli.materialdesign2.MaterialDesignQ;
import org.kordamp.ikonli.materialdesign2.MaterialDesignR;
import org.kordamp.ikonli.materialdesign2.MaterialDesignS;
import org.kordamp.ikonli.materialdesign2.MaterialDesignT;
import org.kordamp.ikonli.materialdesign2.MaterialDesignU;
import org.kordamp.ikonli.materialdesign2.MaterialDesignV;
import org.kordamp.ikonli.materialdesign2.MaterialDesignW;
import org.kordamp.ikonli.materialdesign2.MaterialDesignX;
import org.kordamp.ikonli.materialdesign2.MaterialDesignY;
import org.kordamp.ikonli.materialdesign2.MaterialDesignZ;

/**
 * Extrae bajo demanda los contornos vectoriales SVG directamente desde la fuente TrueType
 * de {@code ikonli-materialdesign2-pack}, evitando depender de FreeType, archivos temporales
 * o {@code ServiceLoader} en Android (GluonFX / GraalVM native-image).
 */
final class MaterialIconGlyphs {

    static final double UNIDADES_POR_EM = 512.0;

    private static final String RUTA_TTF_RELATIVA =
            "META-INF/resources/materialdesignicons2/5.8.55/fonts/materialdesignicons-webfont.ttf";
    private static final Map<Integer, String> CACHE_SVG = new ConcurrentHashMap<>();
    private static volatile SoftReference<DatosFuente> referenciaFuente = new SoftReference<>(null);

    private MaterialIconGlyphs() {
    }

    static Ikon resolverIkon(String literal) {
        if (literal == null || literal.length() < 6 || !literal.startsWith("mdi2")) {
            throw new IllegalArgumentException("Literal de icono Material Design 2 inválido: " + literal);
        }
        String codigo = literal.split(":", 2)[0];
        return switch (Character.toLowerCase(codigo.charAt(4))) {
            case 'a' -> MaterialDesignA.findByDescription(codigo);
            case 'b' -> MaterialDesignB.findByDescription(codigo);
            case 'c' -> MaterialDesignC.findByDescription(codigo);
            case 'd' -> MaterialDesignD.findByDescription(codigo);
            case 'e' -> MaterialDesignE.findByDescription(codigo);
            case 'f' -> MaterialDesignF.findByDescription(codigo);
            case 'g' -> MaterialDesignG.findByDescription(codigo);
            case 'h' -> MaterialDesignH.findByDescription(codigo);
            case 'i' -> MaterialDesignI.findByDescription(codigo);
            case 'j' -> MaterialDesignJ.findByDescription(codigo);
            case 'k' -> MaterialDesignK.findByDescription(codigo);
            case 'l' -> MaterialDesignL.findByDescription(codigo);
            case 'm' -> MaterialDesignM.findByDescription(codigo);
            case 'n' -> MaterialDesignN.findByDescription(codigo);
            case 'o' -> MaterialDesignO.findByDescription(codigo);
            case 'p' -> MaterialDesignP.findByDescription(codigo);
            case 'q' -> MaterialDesignQ.findByDescription(codigo);
            case 'r' -> MaterialDesignR.findByDescription(codigo);
            case 's' -> MaterialDesignS.findByDescription(codigo);
            case 't' -> MaterialDesignT.findByDescription(codigo);
            case 'u' -> MaterialDesignU.findByDescription(codigo);
            case 'v' -> MaterialDesignV.findByDescription(codigo);
            case 'w' -> MaterialDesignW.findByDescription(codigo);
            case 'x' -> MaterialDesignX.findByDescription(codigo);
            case 'y' -> MaterialDesignY.findByDescription(codigo);
            case 'z' -> MaterialDesignZ.findByDescription(codigo);
            default -> throw new IllegalArgumentException("Prefijo Material Design 2 no soportado: " + codigo);
        };
    }

    static String obtenerSvgPath(Ikon ikon) {
        return CACHE_SVG.computeIfAbsent(ikon.getCode(), MaterialIconGlyphs::decodificarCodepoint);
    }

    private static String decodificarCodepoint(int codepoint) {
        DatosFuente fuente = obtenerDatosFuente();
        if (fuente == null) {
            return "";
        }
        int glyphId = fuente.buscarGlyphId(codepoint);
        return glyphId <= 0 ? "" : fuente.extraerContornoSvg(glyphId);
    }

    private static DatosFuente obtenerDatosFuente() {
        DatosFuente actual = referenciaFuente.get();
        if (actual != null) {
            return actual;
        }
        synchronized (MaterialIconGlyphs.class) {
            actual = referenciaFuente.get();
            if (actual != null) {
                return actual;
            }
            byte[] bytes = leerBytesFuente();
            if (bytes.length == 0) {
                return null;
            }
            actual = DatosFuente.analizar(bytes);
            referenciaFuente = new SoftReference<>(actual);
            return actual;
        }
    }

    private static byte[] leerBytesFuente() {
        ClassLoader cl = MaterialIconGlyphs.class.getClassLoader();
        if (cl != null) {
            try (InputStream in = cl.getResourceAsStream(RUTA_TTF_RELATIVA)) {
                if (in != null) {
                    return in.readAllBytes();
                }
            } catch (IOException ignorada) {
                // Intenta con ruta absoluta desde la clase del pack.
            }
        }
        try (InputStream in = MaterialDesignC.class.getResourceAsStream("/" + RUTA_TTF_RELATIVA)) {
            if (in != null) {
                return in.readAllBytes();
            }
        } catch (IOException ignorada) {
            // Devuelve arreglo vacío si el recurso no está accesible.
        }
        return new byte[0];
    }

    private record DatosFuente(
            byte[] bytes,
            int ascent,
            int formatoLoca,
            int offsetLoca,
            int offsetGlyf,
            int offsetCmap12,
            int numGruposCmap
    ) {
        static DatosFuente analizar(byte[] bytes) {
            ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN);
            int numTablas = Short.toUnsignedInt(buf.getShort(4));
            int offHead = -1;
            int offHhea = -1;
            int offLoca = -1;
            int offGlyf = -1;
            int offCmap = -1;
            for (int i = 0; i < numTablas; i++) {
                int base = 12 + i * 16;
                String tag = new String(bytes, base, 4, StandardCharsets.US_ASCII);
                int offset = buf.getInt(base + 8);
                switch (tag) {
                    case "head" -> offHead = offset;
                    case "hhea" -> offHhea = offset;
                    case "loca" -> offLoca = offset;
                    case "glyf" -> offGlyf = offset;
                    case "cmap" -> offCmap = offset;
                    default -> { }
                }
            }
            int ascent = buf.getShort(offHhea + 4);
            int formatoLoca = buf.getShort(offHead + 50);
            int numSub = Short.toUnsignedInt(buf.getShort(offCmap + 2));
            int offCmap12 = -1;
            for (int i = 0; i < numSub; i++) {
                int subOff = offCmap + buf.getInt(offCmap + 8 + i * 8);
                if (Short.toUnsignedInt(buf.getShort(subOff)) == 12) {
                    offCmap12 = subOff;
                    break;
                }
            }
            int numGrupos = offCmap12 >= 0 ? buf.getInt(offCmap12 + 12) : 0;
            return new DatosFuente(bytes, ascent, formatoLoca, offLoca, offGlyf, offCmap12, numGrupos);
        }

        int buscarGlyphId(int codepoint) {
            if (offsetCmap12 < 0) {
                return 0;
            }
            ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN);
            int izq = 0;
            int der = numGruposCmap - 1;
            while (izq <= der) {
                int med = (izq + der) >>> 1;
                int pos = offsetCmap12 + 16 + med * 12;
                int inicio = buf.getInt(pos);
                int fin = buf.getInt(pos + 4);
                if (codepoint < inicio) {
                    der = med - 1;
                } else if (codepoint > fin) {
                    izq = med + 1;
                } else {
                    return buf.getInt(pos + 8) + (codepoint - inicio);
                }
            }
            return 0;
        }

        String extraerContornoSvg(int glyphId) {
            ByteBuffer buf = ByteBuffer.wrap(bytes).order(ByteOrder.BIG_ENDIAN);
            int g1 = formatoLoca == 0
                    ? Short.toUnsignedInt(buf.getShort(offsetLoca + glyphId * 2)) * 2
                    : buf.getInt(offsetLoca + glyphId * 4);
            int g2 = formatoLoca == 0
                    ? Short.toUnsignedInt(buf.getShort(offsetLoca + (glyphId + 1) * 2)) * 2
                    : buf.getInt(offsetLoca + (glyphId + 1) * 4);
            if (g2 <= g1) {
                return "";
            }
            int p = offsetGlyf + g1;
            int numContornos = buf.getShort(p);
            if (numContornos <= 0) {
                return "";
            }
            p += 10;
            int[] fines = new int[numContornos];
            for (int i = 0; i < numContornos; i++) {
                fines[i] = Short.toUnsignedInt(buf.getShort(p));
                p += 2;
            }
            int lenInstrucciones = Short.toUnsignedInt(buf.getShort(p));
            p += 2 + lenInstrucciones;

            int totalPuntos = fines[numContornos - 1] + 1;
            byte[] flags = new byte[totalPuntos];
            for (int i = 0; i < totalPuntos; i++) {
                byte f = bytes[p++];
                flags[i] = f;
                if ((f & 8) != 0) {
                    int rep = Byte.toUnsignedInt(bytes[p++]);
                    for (int r = 0; r < rep && i + 1 < totalPuntos; r++) {
                        flags[++i] = f;
                    }
                }
            }
            double[] xs = new double[totalPuntos];
            int x = 0;
            for (int i = 0; i < totalPuntos; i++) {
                int f = Byte.toUnsignedInt(flags[i]);
                if ((f & 2) != 0) {
                    int dx = Byte.toUnsignedInt(bytes[p++]);
                    x += (f & 16) != 0 ? dx : -dx;
                } else if ((f & 16) == 0) {
                    x += buf.getShort(p);
                    p += 2;
                }
                xs[i] = x;
            }
            double[] ys = new double[totalPuntos];
            int y = 0;
            for (int i = 0; i < totalPuntos; i++) {
                int f = Byte.toUnsignedInt(flags[i]);
                if ((f & 4) != 0) {
                    int dy = Byte.toUnsignedInt(bytes[p++]);
                    y += (f & 32) != 0 ? dy : -dy;
                } else if ((f & 32) == 0) {
                    y += buf.getShort(p);
                    p += 2;
                }
                ys[i] = ascent - y;
            }
            return construirPathSvg(fines, flags, xs, ys);
        }

        private static String construirPathSvg(int[] fines, byte[] flags, double[] xs, double[] ys) {
            StringBuilder sb = new StringBuilder(256);
            int inicio = 0;
            for (int fin : fines) {
                agregarContorno(sb, inicio, fin, flags, xs, ys);
                inicio = fin + 1;
            }
            return sb.toString().trim();
        }

        private static void agregarContorno(
                StringBuilder sb, int desde, int hasta, byte[] flags, double[] xs, double[] ys
        ) {
            int n = hasta - desde + 1;
            if (n <= 0) {
                return;
            }
            boolean primeroEnCurva = (flags[desde] & 1) != 0;
            boolean ultimoEnCurva = (flags[hasta] & 1) != 0;
            double sx;
            double sy;
            int idxInicio;
            int idxLimite;
            if (primeroEnCurva) {
                sx = xs[desde];
                sy = ys[desde];
                idxInicio = desde + 1;
                idxLimite = hasta;
            } else if (ultimoEnCurva) {
                sx = xs[hasta];
                sy = ys[hasta];
                idxInicio = desde;
                idxLimite = hasta - 1;
            } else {
                sx = (xs[desde] + xs[hasta]) * 0.5;
                sy = (ys[desde] + ys[hasta]) * 0.5;
                idxInicio = desde;
                idxLimite = hasta;
            }
            cmd(sb, 'M', sx, sy);
            int i = idxInicio;
            while (i <= idxLimite) {
                if ((flags[i] & 1) != 0) {
                    cmd(sb, 'L', xs[i], ys[i]);
                    i++;
                } else {
                    double cx = xs[i];
                    double cy = ys[i];
                    if (i + 1 <= idxLimite) {
                        if ((flags[i + 1] & 1) != 0) {
                            cmdQ(sb, cx, cy, xs[i + 1], ys[i + 1]);
                            i += 2;
                        } else {
                            cmdQ(sb, cx, cy, (cx + xs[i + 1]) * 0.5, (cy + ys[i + 1]) * 0.5);
                            i++;
                        }
                    } else {
                        cmdQ(sb, cx, cy, sx, sy);
                        i++;
                    }
                }
            }
            sb.append("Z ");
        }

        private static void cmd(StringBuilder sb, char c, double x, double y) {
            sb.append(c).append(fmt(x)).append(' ').append(fmt(y)).append(' ');
        }

        private static void cmdQ(StringBuilder sb, double cx, double cy, double x, double y) {
            sb.append('Q').append(fmt(cx)).append(' ').append(fmt(cy))
                    .append(' ').append(fmt(x)).append(' ').append(fmt(y)).append(' ');
        }

        private static String fmt(double v) {
            return v == Math.rint(v)
                    ? Integer.toString((int) v)
                    : String.format(Locale.ROOT, "%.1f", v);
        }
    }
}
