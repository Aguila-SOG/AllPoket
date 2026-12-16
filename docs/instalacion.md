# Instalación

Esta página explica qué necesita el ordenador y cómo poner en marcha AllPoket.

## Requisitos

| Requisito | Versión mínima | Cómo comprobarlo |
| --- | --- | --- |
| JDK (Java) | 21 | `java -version` |
| Maven | 3.8 | `mvn -version`, o usar el Maven de IntelliJ |
| Sistema operativo | Windows 10, Linux o macOS | — |
| Pantalla | 900 × 600 píxeles | Es el tamaño mínimo de la ventana |
| Conexión a Internet | La primera vez, y para ver imágenes nuevas | Para descargar JavaFX, Gson, las cartas y sus imágenes de `api.tcgdex.net` |

No hace falta instalar JavaFX aparte: Maven lo descarga automáticamente.

## Instalar y ejecutar

1. Descarga o clona el proyecto en una carpeta. Comprueba que dentro están `pom.xml` y `src`.
2. Abre una terminal en esa carpeta.
3. Ejecuta la aplicación:

    ```bash
    mvn javafx:run
    ```

    La primera vez tarda más porque Maven descarga las librerías, y después la aplicación descarga todas las cartas.

=== "Desde IntelliJ"

    1. *File › Open…* y elige la carpeta del proyecto (la que tiene el `pom.xml`).
    2. Espera a que termine de importar el proyecto Maven. Comprueba en *File › Project Structure* que el SDK es Java 21 o superior.
    3. Abre `src/main/java/es/vereda/allpoket/Launcher.java` y pulsa el triángulo verde junto a `main`.

    También puedes usar el panel *Maven* de la derecha: *Plugins › javafx › javafx:run* (doble clic).

=== "Desde la terminal"

    ```bash
    git clone -b master https://github.com/aguila-sog/allpoket.git
    cd allpoket
    mvn javafx:run
    ```

!!! warning "Ejecuta Launcher, no App"
    Desde IntelliJ hay que ejecutar la clase `Launcher`. Si ejecutas `App` directamente, Java muestra un error que dice que faltan los componentes de JavaFX, porque el proyecto no tiene `module-info.java`.

## Los datos

AllPoket guarda todo en la carpeta `.allpoket` de tu usuario, así que da igual desde qué carpeta la ejecutes:

| Sistema | Carpeta |
| --- | --- |
| Windows | `C:\Users\<usuario>\.allpoket` |
| Linux | `/home/<usuario>/.allpoket` |
| macOS | `/Users/<usuario>/.allpoket` |

| Fichero o carpeta | Qué contiene | ¿Se puede borrar? |
| --- | --- | --- |
| `mazos.json` | Tus mazos | Sí, pero perderás los mazos |
| `cache/cartas-v3.json` | Todas las cartas descargadas | Sí: se vuelven a descargar al abrir la aplicación |
| `cache/detalle-v3/` | Detalle de cartas sueltas | Sí |
| `cache/imagenes/` | Imágenes de las cartas | Sí: se vuelven a descargar al mostrarlas |

Si `mazos.json` no existe, la aplicación arranca sin mazos y lo crea al guardar el primero.

Para hacer una **copia de seguridad**, basta con copiar `mazos.json`. Para **restaurarla**, cierra la aplicación y sustituye el fichero por la copia.

!!! tip "Actualizar las cartas"
    Cuando salga una expansión nueva, cierra la aplicación y borra la carpeta `.allpoket/cache`. Al abrirla otra vez se descargarán todas las cartas de nuevo.

## Actualizar

Sustituye la carpeta `src` y el `pom.xml` por los de la versión nueva (o haz `git pull`). Tus mazos no se pierden porque están en la carpeta `.allpoket` de tu usuario, no en la del proyecto.

## Desinstalar

1. Borra la carpeta del proyecto.
2. Si no quieres conservar tus mazos ni la caché, borra también la carpeta `.allpoket` de tu usuario. Si quieres conservar los mazos, copia antes `mazos.json`.
