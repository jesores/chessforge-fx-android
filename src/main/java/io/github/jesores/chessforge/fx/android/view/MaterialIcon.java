package io.github.jesores.chessforge.fx.android.view;

import java.util.Objects;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.scene.layout.Pane;
import javafx.scene.shape.FillRule;
import javafx.scene.shape.SVGPath;
import javafx.scene.transform.Scale;
import org.kordamp.ikonli.Ikon;

/**
 * Nodo gráfico reutilizable para iconos Material Design 2 de Ikonli.
 * Renderiza el glifo como {@link SVGPath} vectorial acelerado por hardware (Prism),
 * garantizando visualización idéntica en escritorio y Android (GluonFX).
 */
public final class MaterialIcon extends Pane {

    public static final double TAMANO_POR_DEFECTO = 18.0;

    private final SVGPath svgPath = new SVGPath();
    private final Scale escala = new Scale(1.0, 1.0, 0.0, 0.0);
    private final DoubleProperty iconSize = new SimpleDoubleProperty(this, "iconSize", TAMANO_POR_DEFECTO);

    public MaterialIcon(String iconLiteral) {
        this(MaterialIconGlyphs.resolverIkon(iconLiteral), TAMANO_POR_DEFECTO);
    }

    public MaterialIcon(String iconLiteral, double initialSize) {
        this(MaterialIconGlyphs.resolverIkon(iconLiteral), initialSize);
    }

    public MaterialIcon(Ikon ikon, double initialSize) {
        Objects.requireNonNull(ikon, "ikon no puede ser nulo");

        getStyleClass().add("material-icon-box");
        setMouseTransparent(true);

        svgPath.getStyleClass().add("ikonli-font-icon");
        svgPath.setFillRule(FillRule.NON_ZERO);
        svgPath.setManaged(false);
        svgPath.setContent(MaterialIconGlyphs.obtenerSvgPath(ikon));
        svgPath.getTransforms().add(escala);

        getChildren().add(svgPath);

        iconSize.addListener((obs, ant, nuevo) -> actualizarDimensiones(nuevo.doubleValue()));
        iconSize.set(initialSize);
        actualizarDimensiones(initialSize);
    }

    private void actualizarDimensiones(double tamano) {
        double limpio = Math.max(8.0, tamano);
        double factor = limpio / MaterialIconGlyphs.UNIDADES_POR_EM;
        escala.setX(factor);
        escala.setY(factor);
        setMinSize(limpio, limpio);
        setPrefSize(limpio, limpio);
        setMaxSize(limpio, limpio);
    }

    public double getIconSize() {
        return iconSize.get();
    }

    public void setIconSize(double size) {
        iconSize.set(size);
    }

    public DoubleProperty iconSizeProperty() {
        return iconSize;
    }

    public SVGPath getSvgPath() {
        return svgPath;
    }
}
