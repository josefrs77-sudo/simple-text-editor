# Simple Text Editor

Un editor de texto para Android pensado primero para personas ciegas, y que
también funciona bien para quien ve.

La idea es simple: pegas o escribes un texto completo, lo divides en líneas (o en
oraciones, o en párrafos) y trabajas cada parte por separado, sin tener que
recorrer todo el texto a oído para llegar a un pedazo.

## Qué trae esta versión (0.10.0)

**Pantalla del texto completo**

- Un cuadro de edición con todo el texto, que ocupa casi toda la pantalla. Para
  pegar se usa el pegado de Android o el del lector de pantalla: no hay botón
  Pegar.
- **Dividir**: un solo botón, ancho completo. La app decide sola dónde cortar.
- Abajo, **Deshacer** (aparece cuando hay algo que deshacer) y **Más opciones**.
- **Más opciones** abre el menú con, en este orden: **Copiar todo**,
  **Compartir**, **Guardar como** y **Abrir archivo**. Cada uno hace lo suyo:
  - Copiar todo manda el texto al portapapeles y lo confirma en una ventana.
  - Compartir manda el texto a otra app.
  - Guardar como guarda en texto (.txt), en Word (.docx) o en PDF (.pdf),
    eligiendo carpeta.
  - Abrir archivo abre un archivo de texto del teléfono o un documento de Word
    (.docx). El .doc viejo no se puede abrir: la app lo dice y pide convertirlo.
- Al abrir un archivo se detecta la codificación (UTF-8, UTF-16 o Windows), para
  que los acentos se lean bien y no salgan como signos raros.
- Contadores en vivo de palabras, caracteres y líneas.
- El cuadro de edición llega a **50,000 caracteres**. Si un texto es más grande
  (pegado, abierto de un archivo o compartido desde otra app), no entra al
  cuadro: la app lo divide sola, lo lleva a la lista de líneas y avisa cuántos
  caracteres eran, en cuántas líneas y en cuántas páginas quedó. El cuadro se
  queda con el principio como muestra, sin editarlo, y aparece **Ver las
  líneas**. Arriba de la muestra están los contadores de todo el texto.
- Tope duro de **2 millones de caracteres**: arriba de eso no se carga nada y se
  avisa, sin que la app se cuelgue.
- Recibe texto compartido desde otra app: al compartirle un .txt desde el
  administrador de archivos, se abre en Simple Text Editor.
- **Vibración** distinta en cada momento, con pulsos de 150 ms y amplitud alta
  para que sí se sienta: un pulso al dividir, dos al abrir una línea para
  editarla, tres al salir el menú de la pulsación prolongada (que es cuando uno
  se queda sin saber dónde está), y un pulso de medio segundo cuando algo falla.

  Va por el camino del sistema (`View.performHapticFeedback`), el mismo de la
  pulsación prolongada que ya se siente: el sistema reproduce el efecto afinado
  del teléfono y no descarta la vibración cuando el lector de pantalla está
  vibrando con la categoría de accesibilidad, que tiene más importancia. El
  camino viejo (`Vibrator.vibrate`) se quedó solo como comparación en la
  pantalla de prueba.

**Pantalla de probar la vibración**

En **Más opciones** hay una entrada, **Probar vibración**, con opciones numeradas
que se tocan para sentir cada una. Todas van por el camino del sistema
(`performHapticFeedback`): la pulsación prolongada, el clic de tecla, el clic de
contexto, el tic de reloj, el toque de teclado y, en Android 11 o más, la
confirmación y el final de un gesto; en Android 14 o más, el interruptor que se
enciende. La última opción es el camino viejo (`Vibrator.vibrate`), para
comparar. Las constantes que la versión de Android del teléfono no tiene no
aparecen, así que la lista cambia de largo según el equipo. La pantalla también
dice si hay un lector con exploración táctil activa y qué versión de Android es,
como diagnóstico.

**Pantalla de la lista de líneas**

- El contador arriba, y cada línea es un deslizamiento.
- Si hay más de 100 líneas, la lista se pagina: "Página X de Y" con Anterior y
  Siguiente. El texto sigue completo; las páginas son solo para recorrerlo.
- Tocar una línea la abre para editarla.
- Mantener presionada una línea abre sus opciones: seleccionar, mover arriba,
  mover abajo, al principio, al final o borrar.
- **Seleccionar** entra al modo de selección: se toca cada línea para marcarla,
  y abajo aparecen **Copiar** y **Terminar selección**.
- **Agregar línea** y **Deshacer**.
- **Aceptar** guarda y vuelve al texto. **Cancelar** pregunta antes de descartar
  los cambios; si no hubo cambios, vuelve directo.

**Pantalla de editar una línea**

- Solo esa línea, con **Aceptar** y **Cancelar** abajo, uno al lado del otro.
- El teclado no se abre solo: se abre cuando tocas el cuadro de texto.
- **Enter** dentro de la línea agrega un salto de línea; no cierra la ventana.
- **Cancelar** no toca nada: la línea queda exactamente como estaba.
- Si la línea se creó con **Agregar línea** y todavía no se aceptó, Cancelar la
  quita de la lista, para no dejar líneas vacías.
- Si dejas la línea vacía y aceptas, la línea se borra.
- Al aceptar, la línea se parte en cada salto de línea y también por oración,
  sin importar cómo se dividió el texto, y la lista se actualiza ahí mismo.

**El botón Atrás** nunca sale a la app que estaba detrás: en el modo de
selección termina la selección, editando una línea vuelve a la lista, y en la
lista hace lo mismo que Cancelar. Solo en la primera pantalla sale de la app.

**Deshacer** cubre pegar, abrir un archivo, editar una línea, mover, borrar y
agregar.

## Cómo divide el texto

- **Automático** (lo único que hace el botón Dividir): párrafos si hay líneas en
  blanco, líneas si hay saltos de línea, oraciones si el texto viene en un bloque.
- **Líneas**: cada salto de línea es una línea.
- **Oraciones**: cada punto, signo de exclamación, de interrogación o puntos
  suspensivos termina una oración, respetando abreviaturas (Dr., Sr., etc.,
  núm.), iniciales y decimales.
- **Párrafos**: las líneas en blanco separan un párrafo de otro.

El modo lo elige la app: si el texto trae bloques separados por línea en blanco,
divide por párrafo; si trae saltos de línea, por línea; si viene en un solo
bloque, por oración.

Al editar una línea, lo que escribes manda: se parte en cada salto de línea y,
dentro de cada pedazo, también por oración. Ya no depende del modo con el que se
dividió el texto, así que un salto de línea o un punto agregado dentro de una
línea siempre se ve al aceptar.

El punto entre números no divide nunca: "555.1234" y "3.5" quedan enteros, y
"1. Primero" también se respeta como número de lista.

Al volver al texto completo, las líneas se juntan otra vez con el separador del
modo que se usó: salto de línea, espacio o línea en blanco.

## Los archivos de Word

Los .docx se abren con lo que ya trae Android: un .docx es un ZIP con XML
adentro, y de ahí se saca el texto de `word/document.xml`. Cada párrafo queda
como una línea, las tabulaciones y los saltos de adentro se respetan, y los
acentos llegan bien. Se lee solo el cuerpo del documento: encabezados, pies y
comentarios quedan fuera. Lo que se descomprime tiene un tope de 8 MB para no
caer en un archivo tramposo, y el texto que sale pasa por la misma regla de los
50,000 caracteres.

El .doc viejo de Word es un formato binario distinto: no se abre. Si se elige
uno, la app lo dice y pide abrirlo en Word o en Drive y guardarlo como .docx o
como texto.

## El PDF

Se arma a mano, sin librerías: hoja A4, letra de ancho fijo de 10 puntos, 80
caracteres por renglón y 60 renglones por página. El texto queda como texto de
verdad: se puede buscar y el lector de pantalla lo lee. Los acentos van en
Windows-1252, que cubre el español completo (á é í ó ú ñ ü ¿ ¡ « »). Lo que no
existe en esa codificación (por ejemplo letras chinas) sale como signo de
interrogación.

## Accesibilidad

No es una opción, es requisito para que algo se considere terminado:

- Todos los controles tienen nombre y se leen una sola vez.
- La vibración avisa sin depender del oído: cada momento tiene su patrón.
- Zona táctil de al menos 48 dp en cada control.
- Contraste de 4.5 a 1 en el texto y de 3 a 1 en los bordes.
- El color nunca es el único aviso de nada.
- Aguanta el tamaño de letra grande del sistema.
- Orden de foco de arriba abajo.
- Nada de botones muertos: cada botón hace algo.

Cada compilación corre pruebas automáticas de accesibilidad, de que ningún
control quede sin etiqueta o chico, y de que cada botón haga lo suyo. Si una
prueba falla, el APK no se publica.

Las pruebas de pantalla corren con Robolectric, que simula Android dentro de la
propia máquina de compilación, sin necesidad de un emulador: revisan que todo
control tenga etiqueta y mida al menos 48 dp, que las ventanas también, que la
app aguante el doble de tamaño de letra, y el recorrido completo de pegar,
dividir, editar, mover, borrar y copiar.

## Instalar

Descarga el APK desde la última versión publicada y ábrelo en el teléfono. Hay
que permitir instalar aplicaciones de origen desconocido.

## Compilar

```bash
./gradlew assembleRelease     # APK de release
./gradlew testDebugUnitTest   # pruebas de lógica y de pantalla (Robolectric)
./gradlew lint                # análisis de Android
```

Las compilaciones automáticas corren en GitHub Actions: primero las pruebas y el
análisis, después el APK, y solo si todo pasa se publica la versión.

## Ideas para después

- Arrastrar una línea para reordenarla. El movimiento de líneas ya pasa todo
  por una sola función (`LineOps.move`), para poder agregarlo o quitarlo sin
  dejar rastro.

## Licencia

Apache 2.0. Ver [LICENSE](LICENSE).
