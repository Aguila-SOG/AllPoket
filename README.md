# All Poket (versión con scroll infinito y selector de cartas en Mazos)

Abrir la carpeta como proyecto Maven en IntelliJ (JDK 21) y ejecutar la clase `Launcher`
(o `mvn javafx:run`). Hace falta internet para descargar las cartas de https://api.tcgdex.net

Los mazos se guardan en `~/.allpoket/mazos.json`.

## Caché

La primera vez se descargan todas las cartas completas de golpe (unos segundos) y se guardan en `~/.allpoket/cache`
(`cartas-v3.json`, `detalle-v3/` e `imagenes/`). A partir de ahí todo se carga desde disco, sin llamar a la API.
Para volver a descargarlo (p. ej. cuando salga un set nuevo), borra la carpeta `~/.allpoket/cache`.

## Ordenar

El desplegable ordena por Colección, Pokédex, Rareza o Tipo. La flecha de al lado (↑ / ↓) invierte el orden.
Las cartas sin ese dato (p. ej. entrenadores al ordenar por Tipo o Pokédex) van siempre al final.
