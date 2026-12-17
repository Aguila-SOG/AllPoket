# All Poket (versión con scroll infinito y selector de cartas en Mazos)

Aplicación JavaFX para consultar las cartas de Pokémon TCG Pocket y crear mazos.

## Documentación

| Para | Dónde |
| --- | --- |
| Usuarios | [Guía rápida](docs/guia-rapida.md), [Manual de usuario](docs/manual-usuario.md) y [Preguntas frecuentes](docs/faq.md) |
| Instalación | [Instalación](docs/instalacion.md) |
| Programadores | [Arquitectura](docs/arquitectura.md) y Referencia API (Javadoc) en `docs/apidocs/index.html` |

Todo junto forma un sitio web con buscador, que ya está generado en la carpeta `site/`
(abre `site/index.html`). Ese mismo sitio es la ayuda de la aplicación: botón **?** abajo
a la derecha, o **F1** para la ayuda de la pantalla actual.

Para regenerarlo:

```bash
pip install mkdocs-material   # o: pip install zensical
mkdocs serve                  # o: zensical serve  -> http://127.0.0.1:8000
mkdocs build                  # o: zensical build  -> carpeta site/
mvn javadoc:javadoc           # Javadoc -> target/reports/apidocs (copiar a docs/apidocs)
```

## Ejecutar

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
