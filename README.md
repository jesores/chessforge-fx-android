# ChessForge FX

Aplicación de ajedrez para **Android** y escritorio (JavaFX) pensada para analizar posiciones con motores **UCI / OEX** y practicar **táctica**.

La app recuerda automáticamente tu estado aunque la minimices o el sistema la cierre por falta de memoria: al volver, retoma la partida, el historial, el motor de análisis (si estaba activo) o el ejercicio de táctica con su temporizador.

---

## Navegación principal

La barra inferior tiene tres secciones:

1. **Tablero** — Jugar/mover piezas libremente, navegar por las jugadas y analizar con motor (o resolver táctica cuando hay una sesión activa).
2. **Táctica** — Elegir un set de ejercicios, configurar opciones y consultar tu progreso guardado.
3. **Ajustes** — Personalizar la apariencia, el tamaño de la interfaz y configurar el motor UCI/OEX.

---

## 1. Modo Tablero y análisis con motor

* **Mover piezas:** Arrastra o pulsa origen y destino en el tablero. Solo se aceptan jugadas legales. Si juegas desde una posición intermedia del historial, las jugadas posteriores se reemplazan por la nueva línea.
* **Navegar por el historial** (barra inferior del tablero):
  * `«` Primera jugada
  * `‹` Jugada anterior
  * `↻` Girar tablero
  * `›` Jugada siguiente
  * `»` Última jugada
* **Analizar con motor:**
  1. Asegúrate de tener un motor seleccionado en **Ajustes → Motor de análisis (OEX)** (la app incluye **Stockfish 11** integrado y también detecta otros motores OEX instalados en Android).
  2. Pulsa **Analizar** en la barra superior del tablero.
  3. Las líneas de evaluación se muestran en el panel secundario. Pulsa **Detener** cuando quieras pausar el motor.
* **Panel adaptable:** Puedes arrastrar el divisor entre el tablero y el panel de análisis (o el HUD de táctica). La posición del divisor se guarda de forma independiente para orientación vertical y horizontal.

---

## 2. Entrenamiento de táctica

1. Ve a la pestaña **Táctica**.
2. Configura la sesión:
   * **Set de ejercicios:** Elige una colección `.fns` incluida (ej. *UweAuerswald*: `Pin`, `Removal`, `Decoy`, `Deflection`, `Interference`, `PawnPromotion`, `DrawingCombinations`, `RemovalDefence`, `DifferentThemes`; *Woodpecker*: `woodpecker1`, `woodpecker2`).
   * **Orden:** *En orden* (secuencial) o *Aleatorio*.
   * **Habilitar pistas:** Muestra/permite usar el botón de pista durante el ejercicio.
   * **Respuesta automática del oponente:** Reproduce automáticamente la respuesta del rival tras cada jugada correcta.
3. Pulsa **Iniciar entrenamiento** para abrir el ejercicio en el tablero.

Durante la sesión, el tablero se orienta automáticamente según el turno y aparece una barra superior con:

* **Temporizador** y **progreso** (`ejercicio actual / total`).
* **Pista** (bombilla): indica la casilla de origen y la jugada en notación SAN.
* **Anterior / Siguiente**: cambia de ejercicio.
* **Salir** (`×`): detiene la sesión y vuelve al modo tablero libre.

Si cambias a otra pestaña con una sesión en curso, en **Táctica** verás un resumen de la sesión activa con los botones **Volver al tablero** y **Detener sesión**.

---

## 3. Ajustes

* **Apariencia:**
  * Tema de la aplicación (`Primer`, `Nord`, `Cupertino`, `Dracula`).
  * Tema del tablero y estilo de piezas.
  * Tamaño de iconos y tamaño de letra global.
  * Tamaño del divisor del tablero.
* **Motor de análisis (OEX):**
  * Selector de motor y botón de **refrescar** para volver a detectar motores OEX instalados.
  * Número de hilos.
  * Hashtable (MB): `16`, `32`, `64`, `128`, `256` o `512`.
  * Líneas de análisis (MultiPV).
  * Profundidad máxima.
* **Restaurar valores por defecto:** Devuelve todas las preferencias a su configuración inicial.

---

## Guardado automático de datos

Todos los datos se guardan localmente en la carpeta privada `~/.chessforge-fx/` (en Android, almacenamiento interno de la app):

| Archivo | Contenido |
| --- | --- |
| `preferencias.json` | Tema, tablero, piezas, tamaños, divisor y configuración del motor. |
| `sesion_app.json` | Última pestaña, historial/posición de la partida, si el motor estaba analizando y el ejercicio/temporizador de táctica en curso. |
| Progreso de táctica (`.jsonl`) | Historial de intentos, aciertos, tiempos y pistas por set. |

---

## Compilación y ejecución (uso rápido)

Requisitos en este proyecto: Java 21 / GraalVM 23 y Maven (y para Android, Android SDK + NDK con `gluonfx-maven-plugin`).

* **Ejecutar en escritorio:**
  ```bash
  mvn javafx:run
  ```
* **Compilar y empaquetar para Android:**
  ```bash
  mvn -Pandroid gluonfx:build
  mvn -Pandroid gluonfx:package
  ```
