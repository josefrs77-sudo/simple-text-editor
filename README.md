# Simple Text Editor

Un editor de texto para Android pensado primero para personas ciegas, y que
también funciona bien para quien ve.

La idea es simple: pegas o escribes un texto completo, lo divides en líneas (o en
oraciones, o en párrafos) y trabajas cada parte por separado, sin tener que
recorrer todo el texto a oído para llegar a un pedazo.

## Qué trae esta versión (0.2.0)

**Pantalla del texto completo**

- Un cuadro de edición con todo el texto.
- **Pegar**: trae lo que tengas en el portapapeles y lo agrega al final.
- **Dividir por**: eliges Automático, Líneas, Oraciones o Párrafos y el texto
  se divide de inmediato. No hay botón aparte de dividir.
- **Copiar todo**: manda el texto al portapapeles y lo confirma en una ventana.
- **Deshacer**: aparece cuando hay algo que deshacer.
- Contadores en vivo de palabras, caracteres y líneas.

**Pantalla de la lista de líneas**

- El contador arriba, y cada línea es un deslizamiento.
- Tocar una línea la abre para editarla.
- Mantener presionada una línea abre sus opciones: seleccionar, mover arriba,
  mover abajo, al principio, al final o borrar.
- **Seleccionar** entra al modo de selección: se toca cada línea para marcarla y
  aparece **Copiar** para mandar las líneas marcadas al portapapeles.
- **Agregar línea** y **Deshacer**.
- **Aceptar** guarda y vuelve al texto. **Cancelar** pregunta antes de descartar
  los cambios; si no hubo cambios, vuelve directo.

**Pantalla de editar una línea**

- Solo esa línea, con **Aceptar** y **Cancelar** abajo, uno al lado del otro.
- El teclado no se abre solo: se abre cuando tocas el cuadro de texto.
- Si dejas la línea vacía y aceptas, la línea se borra.
- Si al editar la línea le agregas saltos de línea, oraciones o párrafos, la
  línea se parte ahí mismo en la lista, sin salir de la ventana.

**Deshacer** cubre pegar, editar una línea, mover, borrar y agregar.

## Cómo divide el texto

- **Automático**: si el texto trae saltos de línea divide por líneas; si no trae
  ninguno, divide por oraciones.
- **Líneas**: cada salto de línea es una línea.
- **Oraciones**: cada punto, signo de exclamación, de interrogación o puntos
  suspensivos termina una oración, respetando abreviaturas (Dr., Sr., etc.,
  núm.), iniciales y decimales.
- **Párrafos**: las líneas en blanco separan un párrafo de otro.

Al editar una línea, el mismo modo decide si se parte: en Líneas solo parte con
saltos de línea, en Oraciones parte con puntos, signos o puntos suspensivos, y
en Párrafos parte con líneas en blanco.

Al volver al texto completo, las líneas se juntan otra vez con el separador del
modo que se usó: salto de línea, espacio o línea en blanco.

## Accesibilidad

No es una opción, es requisito para que algo se considere terminado:

- Todos los controles tienen nombre y se leen una sola vez.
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
