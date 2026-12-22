package io.github.jesores.chessforge.fx.android.view;

import io.github.jesores.chessforge.fx.android.domain.MotorOex;
import io.github.jesores.chessforge.fx.android.domain.PreferenciasUsuario;
import io.github.jesores.chessforge.fx.android.domain.TamanoDivisor;
import io.github.jesores.chessforge.fx.android.domain.TemaApp;
import io.github.jesores.chessforge.fx.android.viewmodel.AjustesViewModel;
import java.util.Objects;
import javafx.beans.binding.Bindings;
import javafx.beans.property.IntegerProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

/**
 * Vista de configuración de la aplicación enlazada a {@link AjustesViewModel}.
 */
public final class AjustesView extends ScrollPane {

    public AjustesView(AjustesViewModel viewModel) {
        Objects.requireNonNull(viewModel, "viewModel no puede ser nulo");

        getStyleClass().add("settings-scroll");
        setFitToWidth(true);
        setHbarPolicy(ScrollBarPolicy.NEVER);

        VBox contenedor = new VBox(16);
        contenedor.getStyleClass().add("section-view");
        contenedor.setPadding(new Insets(16));

        Label titulo = new Label("Ajustes");
        titulo.getStyleClass().add("section-title");

        ComboBox<TemaApp> comboTema = new ComboBox<>(viewModel.getTemasDisponibles());
        comboTema.setMaxWidth(Double.MAX_VALUE);
        comboTema.valueProperty().bindBidirectional(viewModel.temaAppProperty());
        comboTema.setAccessibleText("Tema de la aplicación");

        ComboBox<String> comboTablero = new ComboBox<>(viewModel.getTemasTableroDisponibles());
        comboTablero.setMaxWidth(Double.MAX_VALUE);
        comboTablero.setConverter(crearConversorTemaTablero());
        comboTablero.valueProperty().bindBidirectional(viewModel.temaTableroProperty());
        comboTablero.setAccessibleText("Tema del tablero");

        ComboBox<String> comboPiezas = new ComboBox<>(viewModel.getTemasPiezasDisponibles());
        comboPiezas.setMaxWidth(Double.MAX_VALUE);
        comboPiezas.valueProperty().bindBidirectional(viewModel.temaPiezasProperty());
        comboPiezas.setAccessibleText("Estilo de piezas");

        ComboBox<TamanoDivisor> comboDivisor = new ComboBox<>(viewModel.getTamanosDivisorDisponibles());
        comboDivisor.setMaxWidth(Double.MAX_VALUE);
        comboDivisor.valueProperty().bindBidirectional(viewModel.tamanoDivisorProperty());
        comboDivisor.setAccessibleText("Tamaño del divisor del tablero");

        Button btnRestaurar = new Button("Restaurar valores por defecto", new MaterialIcon("mdi2r-restore"));
        btnRestaurar.setMaxWidth(Double.MAX_VALUE);
        btnRestaurar.getStyleClass().add("section-action-button");
        btnRestaurar.setOnAction(e -> viewModel.restaurarPorDefecto());

        Label estado = new Label();
        estado.getStyleClass().add("settings-status");
        estado.textProperty().bind(viewModel.estadoGuardadoProperty());

        contenedor.getChildren().addAll(
                titulo,
                crearCampo("Tema de la aplicación", comboTema),
                crearCampo("Tablero", comboTablero),
                crearCampo("Piezas", comboPiezas),
                crearSeccionTamanoIconos(viewModel),
                crearSeccionTamanoFuente(viewModel),
                crearCampo("Tamaño del divisor", comboDivisor),
                crearSeccionMotorOex(viewModel),
                btnRestaurar,
                estado
        );

        setContent(contenedor);
    }

    private static VBox crearCampo(String etiquetaTexto, Node control) {
        Label etiqueta = new Label(etiquetaTexto);
        etiqueta.getStyleClass().add("section-label");
        VBox grupo = new VBox(6, etiqueta, control);
        grupo.getStyleClass().add("settings-group");
        return grupo;
    }

    private static VBox crearSeccionTamanoIconos(AjustesViewModel viewModel) {
        Label etiqueta = new Label("Tamaño de iconos");
        etiqueta.getStyleClass().add("section-label");
        HBox.setHgrow(etiqueta, Priority.ALWAYS);
        etiqueta.setMaxWidth(Double.MAX_VALUE);

        Label valorLabel = new Label();
        valorLabel.getStyleClass().add("section-subtitle");
        valorLabel.textProperty().bind(Bindings.format("%.0f px", viewModel.tamanoIconosProperty()));

        HBox cabecera = new HBox(10, etiqueta, valorLabel);
        cabecera.setAlignment(Pos.CENTER_LEFT);

        Slider slider = new Slider(
                PreferenciasUsuario.ICONO_MIN,
                PreferenciasUsuario.ICONO_MAX,
                viewModel.getTamanoIconos()
        );
        slider.setMajorTickUnit(4);
        slider.setMinorTickCount(3);
        slider.setBlockIncrement(1);
        slider.setSnapToTicks(true);
        slider.setAccessibleText("Tamaño de iconos");
        slider.valueProperty().bindBidirectional(viewModel.tamanoIconosProperty());

        VBox grupo = new VBox(8, cabecera, slider);
        grupo.getStyleClass().add("settings-group");
        return grupo;
    }

    private static VBox crearSeccionTamanoFuente(AjustesViewModel viewModel) {
        Label etiqueta = new Label("Tamaño de letra");
        etiqueta.getStyleClass().add("section-label");
        HBox.setHgrow(etiqueta, Priority.ALWAYS);
        etiqueta.setMaxWidth(Double.MAX_VALUE);

        Label valorLabel = new Label();
        valorLabel.getStyleClass().add("section-subtitle");
        valorLabel.textProperty().bind(Bindings.format("%.0f px", viewModel.tamanoFuenteProperty()));

        HBox cabecera = new HBox(10, etiqueta, valorLabel);
        cabecera.setAlignment(Pos.CENTER_LEFT);

        Slider slider = new Slider(
                PreferenciasUsuario.FUENTE_MIN,
                PreferenciasUsuario.FUENTE_MAX,
                viewModel.getTamanoFuente()
        );
        slider.setMajorTickUnit(2);
        slider.setMinorTickCount(1);
        slider.setBlockIncrement(1);
        slider.setSnapToTicks(true);
        slider.setAccessibleText("Tamaño de letra global");
        slider.valueProperty().bindBidirectional(viewModel.tamanoFuenteProperty());

        VBox grupo = new VBox(8, cabecera, slider);
        grupo.getStyleClass().add("settings-group");
        return grupo;
    }

    private static VBox crearSeccionMotorOex(AjustesViewModel viewModel) {
        Label tituloSeccion = new Label("Motor de análisis (OEX)");
        tituloSeccion.getStyleClass().add("section-label");

        ComboBox<MotorOex> comboMotor = new ComboBox<>(viewModel.getMotoresDisponibles());
        comboMotor.setMaxWidth(Double.MAX_VALUE);
        comboMotor.setPromptText("Ningún motor seleccionado");
        comboMotor.setAccessibleText("Motor OEX");
        comboMotor.valueProperty().bindBidirectional(viewModel.motorSeleccionadoProperty());
        HBox.setHgrow(comboMotor, Priority.ALWAYS);

        Button btnRefrescar = new Button("", new MaterialIcon("mdi2r-refresh", 18.0));
        btnRefrescar.getStyleClass().add("section-action-button");
        btnRefrescar.setAccessibleText("Buscar motores OEX");
        btnRefrescar.setTooltip(new Tooltip("Buscar motores OEX"));
        btnRefrescar.setOnAction(e -> viewModel.refrescarMotores());

        HBox filaMotor = new HBox(8, comboMotor, btnRefrescar);
        filaMotor.setAlignment(Pos.CENTER_LEFT);

        Label estadoMotores = new Label();
        estadoMotores.getStyleClass().add("section-subtitle");
        estadoMotores.setWrapText(true);
        estadoMotores.textProperty().bind(viewModel.estadoMotoresProperty());

        VBox hilos = crearSliderEntero(
                "Número de hilos",
                PreferenciasUsuario.HILOS_MIN,
                PreferenciasUsuario.HILOS_MAX,
                viewModel.hilosMotorProperty()
        );

        Label hashLabel = new Label("Hashtable (MB)");
        hashLabel.getStyleClass().add("section-label");
        ComboBox<Integer> comboHash = new ComboBox<>(viewModel.getOpcionesHashMb());
        comboHash.setMaxWidth(Double.MAX_VALUE);
        comboHash.setAccessibleText("Hashtable en megabytes");
        comboHash.valueProperty().bindBidirectional(viewModel.hashTableMbProperty().asObject());
        VBox hash = new VBox(4, hashLabel, comboHash);

        VBox lineas = crearSliderEntero(
                "Líneas de análisis (MultiPV)",
                PreferenciasUsuario.LINEAS_MIN,
                PreferenciasUsuario.LINEAS_MAX,
                viewModel.lineasAnalisisProperty()
        );

        VBox profundidad = crearSliderEntero(
                "Profundidad máxima",
                PreferenciasUsuario.PROFUNDIDAD_MIN,
                PreferenciasUsuario.PROFUNDIDAD_MAX,
                viewModel.profundidadMaximaProperty()
        );

        VBox grupo = new VBox(10, tituloSeccion, filaMotor, estadoMotores, hilos, hash, lineas, profundidad);
        grupo.getStyleClass().add("settings-group");
        return grupo;
    }

    private static VBox crearSliderEntero(
            String etiquetaTexto,
            int min,
            int max,
            IntegerProperty propiedad
    ) {
        Label etiqueta = new Label(etiquetaTexto);
        etiqueta.getStyleClass().add("section-label");
        HBox.setHgrow(etiqueta, Priority.ALWAYS);
        etiqueta.setMaxWidth(Double.MAX_VALUE);

        Label valorLabel = new Label();
        valorLabel.getStyleClass().add("section-subtitle");
        valorLabel.textProperty().bind(Bindings.format("%d", propiedad));

        HBox cabecera = new HBox(10, etiqueta, valorLabel);
        cabecera.setAlignment(Pos.CENTER_LEFT);

        Slider slider = new Slider(min, max, propiedad.get());
        slider.setMajorTickUnit(1);
        slider.setMinorTickCount(0);
        slider.setBlockIncrement(1);
        slider.setSnapToTicks(true);
        slider.setAccessibleText(etiquetaTexto);
        slider.valueProperty().addListener((obs, ant, nuevo) -> {
            int entero = (int) Math.round(nuevo.doubleValue());
            if (propiedad.get() != entero) {
                propiedad.set(entero);
            }
        });
        propiedad.addListener((obs, ant, nuevo) -> {
            double valor = nuevo.doubleValue();
            if (Math.abs(slider.getValue() - valor) > 0.01) {
                slider.setValue(valor);
            }
        });

        return new VBox(4, cabecera, slider);
    }

    private static StringConverter<String> crearConversorTemaTablero() {
        return new StringConverter<>() {
            @Override
            public String toString(String valor) {
                if (valor == null || valor.isBlank()) {
                    return "";
                }
                String limpio = valor.endsWith(".css") ? valor.substring(0, valor.length() - 4) : valor;
                limpio = limpio.replace('_', ' ');
                return Character.toUpperCase(limpio.charAt(0)) + limpio.substring(1);
            }

            @Override
            public String fromString(String texto) {
                return texto;
            }
        };
    }
}
