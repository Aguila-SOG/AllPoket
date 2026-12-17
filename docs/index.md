# AllPoket

**AllPoket** es una aplicación de escritorio para consultar todas las cartas de **Pokémon TCG Pocket** y crear tus propios mazos. Permite buscar y ordenar las cartas, ver la ficha completa de cada una (PS, ataques, habilidades, rareza...) y montar mazos que cumplen las reglas del juego.

![Ventana principal de AllPoket](img/principal.png){ width="640" }

## Qué puedes hacer

- Ver todas las cartas de Pokémon TCG Pocket en una rejilla, con su imagen.
- Buscar una carta por su nombre, sin preocuparte de mayúsculas ni tildes.
- Ordenar las cartas por colección, número de Pokédex, rareza o tipo, de menor a mayor o al revés.
- Consultar la ficha de una carta: PS, tipo, rareza, habilidades, ataques con su coste en energías, retirada, expansión e ilustrador.
- Crear, editar y borrar mazos de hasta 20 cartas.
- Abrir esta documentación desde la propia aplicación con el botón **?** o la tecla **F1**.

Los mazos se guardan automáticamente al pulsar **Guardar**: no tienes que hacer nada más para conservarlos al cerrar la aplicación.

## Por dónde empezar

| Si eres… | Lee primero |
| --- | --- |
| Usuario nuevo | [Guía rápida](guia-rapida.md) |
| Usuario que busca algo concreto | [Manual de usuario](manual-usuario.md) o [Preguntas frecuentes](faq.md) |
| Quien instala la aplicación | [Instalación](instalacion.md) |
| Programador | [Arquitectura](arquitectura.md) y [Referencia API](apidocs/index.html) |

## Datos de la aplicación

| | |
| --- | --- |
| Versión | 1.0 |
| Tecnología | Java 21, JavaFX 21, patrón MVVM |
| Origen de las cartas | API pública de [TCGdex](https://tcgdex.dev) |
| Almacenamiento | Mazos en `~/.allpoket/mazos.json`; caché de cartas e imágenes en `~/.allpoket/cache` |
| Autor | Sergi – IES La Vereda |

!!! note "Aplicación no oficial"
    AllPoket es un proyecto educativo. No está relacionado con The Pokémon Company ni con los creadores del juego. Las imágenes y los datos de las cartas proceden de TCGdex.
