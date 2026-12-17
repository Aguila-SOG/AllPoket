# Manual de usuario

AllPoket tiene tres pantallas, a las que se llega con los botones de la barra roja de arriba: **Inicio**, **Cartas** y **Mazos**. La pantalla **Mazos** tiene a su vez dos vistas: la lista de mazos y el editor.

## Barra superior

| Elemento | Qué hace |
| --- | --- |
| **Inicio** | Muestra la pantalla de bienvenida y las noticias |
| **Cartas** | Muestra todas las cartas y la ficha de la carta seleccionada |
| **Mazos** | Muestra tus mazos o, si estabas editando uno, el editor |
| Avisos (texto amarillo de la derecha) | Informa del resultado de la última operación: mazo creado, cambios guardados, una regla que no se cumple o un error. Desaparece solo a los 4 segundos |

El botón de la pantalla en la que estás aparece en negro.

## Ayuda

En todas las pantallas hay un botón circular negro con un **?** abajo a la derecha. Al pulsarlo se abre un menú con la documentación, que se muestra en tu navegador:

| Opción del menú | Qué abre |
| --- | --- |
| **Ayuda de esta pantalla (F1)** | El apartado de este manual que explica la pantalla que estás viendo |
| **Guía rápida** | La [Guía rápida](guia-rapida.md) |
| **Manual de usuario** | Este manual |
| **Preguntas frecuentes** | Las [Preguntas frecuentes](faq.md) |
| **Instalación** | La página de [Instalación](instalacion.md) |
| **Referencia API (Javadoc)** | La documentación del código, para programadores |
| **Toda la documentación** | La página de inicio de la documentación |

La tecla **F1** abre directamente la ayuda de la pantalla actual:

| Pantalla que estás viendo | F1 abre |
| --- | --- |
| Inicio | [Inicio](#inicio) |
| Cartas | [Cartas](#cartas) |
| Mazos, lista de mazos | [Mazos: lista de mazos](#mazos-lista-de-mazos) |
| Mazos, editor | [Mazos: editor](#mazos-editor) |

!!! note "Funciona sin Internet"
    La documentación va incluida dentro de la aplicación, así que la ayuda se abre aunque no tengas conexión.

!!! tip "No pierdes tu sitio"
    Al cambiar de pantalla se conservan la búsqueda, el orden y la carta seleccionada. Puedes ir de **Cartas** a **Mazos** y volver sin empezar de nuevo.

## Inicio

Es la pantalla que aparece al abrir la aplicación.

![Pantalla de Inicio](img/principal.png){ width="640" }

| Elemento | Qué muestra |
| --- | --- |
| Bienvenida (izquierda) | El logotipo y una descripción de lo que puedes hacer. El texto crece o encoge con el tamaño de la ventana |
| **Noticias** (derecha) | Eventos de Pokémon TCG Pocket con su imagen, sus fechas y una descripción. Si no caben todas, usa la barra de desplazamiento |

## Cartas

![Pantalla Cartas](img/cartas.png){ width="640" }

### Buscar y ordenar

| Elemento | Qué hace |
| --- | --- |
| **Buscar carta por nombre** | Muestra solo las cartas cuyo nombre contiene el texto. No distingue mayúsculas ni tildes: `eevee` encuentra *Eevee* |
| **Borrar** | Vacía el buscador y vuelven a verse todas las cartas |
| **Ordenar por** (desplegable rojo) | Elige el criterio de orden: **Colección**, **Pokédex**, **Rareza** o **Tipo** |
| Flecha **↑** / **↓** | Invierte el orden: ↑ de menor a mayor, ↓ de mayor a menor |

| Criterio | Cómo ordena |
| --- | --- |
| Colección | Por expansión y número de carta, como en el álbum del juego |
| Pokédex | Por número de la Pokédex nacional |
| Rareza | De un diamante a corona |
| Tipo | Planta, Fuego, Agua, Rayo, Psíquico, Lucha, Oscura, Metálica, Dragón, Incolora |

!!! note "Cartas sin ese dato"
    Las cartas que no tienen el dato por el que ordenas (por ejemplo, las cartas de entrenador al ordenar por **Tipo** o por **Pokédex**) van siempre al final, sea cual sea la flecha.

### Ficha de la carta

Haz clic en una carta de la rejilla para ver a la derecha su imagen grande y su ficha:

| Parte de la ficha | Qué muestra |
| --- | --- |
| Cabecera | Nombre, **PS** e icono del tipo de energía |
| Rareza | El símbolo de la rareza (diamantes, estrellas, brillantes o corona). Las cartas promocionales aparecen como *Sin rareza* |
| Subtítulo | Categoría y fase, por ejemplo *Pokémon · Fase 2 · Evoluciona de Vibrava* o *Entrenador · Objeto* |
| Cajas de **habilidad** | Nombre y efecto de cada habilidad |
| Cajas de ataque | Energías que cuesta, nombre, daño y efecto |
| Efecto | Solo en cartas de entrenador |
| **Retirada** | Energías incoloras que cuesta retirarse, o *Gratis* |
| Expansión e ilustrador | Al final de la ficha |

Mientras se cargan los datos aparece el texto *Cargando datos…*. Los códigos de energía dentro de los textos se muestran como iconos.

!!! note "Cartas sin imagen"
    Algunas cartas no tienen imagen en la API. Se muestran como un marco gris del mismo tamaño con su nombre, para que la rejilla no se descoloque.

## Mazos: lista de mazos

Al pulsar **Mazos** aparece una ficha por cada mazo, tres por fila. Cada ficha muestra las dos primeras cartas distintas del mazo y su nombre.

![Lista de mazos](img/mazos.png){ width="640" }

| Elemento | Qué hace |
| --- | --- |
| Ficha de un mazo | Abre el mazo en el [editor](#mazos-editor). Si pasas el ratón por encima, muestra cuántas cartas tiene, por ejemplo *(12/20)* |
| Ficha **+** | Abre el editor vacío para [crear un mazo nuevo](#mazos-editor) |
| Papelera (abajo a la derecha, junto al botón de ayuda) | Activa o desactiva el [modo borrar](#borrar-un-mazo) |

Los mazos sin cartas muestran el texto *Mazo vacío*.

### Borrar un mazo

1. Pulsa la **papelera**. Se vuelve amarilla, los mazos se marcan con un borde amarillo y la ficha **+** se desactiva.
2. Haz clic en el mazo que quieras borrar.
3. Aparece la pregunta *Se borrará el mazo nombre. ¿Continuar?*
    - **Borrar**: borra el mazo y guarda el cambio.
    - **Cancelar**: no hace nada. Es la opción por defecto, así que pulsar Intro por error no borra nada.
4. Pulsa otra vez la papelera para salir del modo borrar.

![Lista de mazos en modo borrar](img/mazos-borrar.png){ width="640" }

!!! note "Papelera desactivada"
    Si no tienes ningún mazo, la papelera está desactivada. Al borrar el último mazo, el modo borrar se desactiva solo.

!!! danger "No se puede deshacer"
    Una vez confirmado, el mazo se borra del fichero de datos.

## Mazos: editor

El mismo editor sirve para crear un mazo nuevo (ficha **+**) y para modificar uno existente (clic en su ficha).

![Editor de mazos](img/editor-mazo.png){ width="640" }

| Zona | Elemento | Qué hace |
| --- | --- | --- |
| Izquierda | **Nombre del mazo** | Nombre del mazo. Obligatorio |
| Izquierda | Contador, por ejemplo **12/20** | Cartas que lleva el mazo y máximo permitido |
| Izquierda | Cartas del mazo | Haz clic en una para **quitarla** |
| Izquierda | **Guardar** | Guarda el mazo y vuelve a la lista |
| Izquierda | **Cancelar** | Descarta los cambios y vuelve a la lista |
| Derecha | Buscador, **Borrar**, **Ordenar por** y flecha | Igual que en la pantalla [Cartas](#buscar-y-ordenar) |
| Derecha | Selector de cartas | Haz clic en una carta para **añadirla** al mazo |

Si el mazo está vacío, a la izquierda aparece el texto *Pulsa una carta del selector para añadirla al mazo.*

![Editor con un mazo nuevo](img/editor-mazo-nuevo.png){ width="640" }

### Reglas del mazo

| Regla | Qué pasa si no se cumple |
| --- | --- |
| Como máximo **20 cartas** | La carta no se añade. Aviso: *El mazo ya tiene 20 cartas.* |
| Como máximo **2 cartas con el mismo nombre** | La carta no se añade. Aviso: *Solo puedes tener 2 copias de nombre.* |
| El nombre es **obligatorio** | Al pulsar Guardar no se guarda. Aviso: *El mazo necesita un nombre.* |
| No puede haber **dos mazos con el mismo nombre** (sin distinguir mayúsculas) | Al pulsar Guardar no se guarda. Aviso: *Ya existe un mazo llamado nombre.* |

!!! note "Espacios al principio o al final"
    Se eliminan automáticamente del nombre del mazo.

!!! tip "Los cambios no se aplican hasta pulsar Guardar"
    Mientras editas trabajas sobre un borrador: el mazo original no cambia hasta que pulsas **Guardar**, y **Cancelar** descarta el borrador. Si cambias de pantalla en mitad de la edición, al volver a **Mazos** sigues en el editor con tus cambios.

## Guardado de los datos

- **Mazos**: se guardan en el fichero `mazos.json` de la carpeta `.allpoket` de tu usuario cada vez que pulsas **Guardar** o borras un mazo. Al cerrar la aplicación no se pierde nada.
- **Cartas**: se descargan todas de Internet la primera vez y se guardan en la carpeta `.allpoket/cache`. A partir de ahí se cargan desde el disco, sin conexión.
- **Imágenes**: cada imagen se descarga la primera vez que se muestra y también se guarda en la caché. Sin conexión solo se ven las imágenes que ya se han mostrado alguna vez.

Consulta [Instalación](instalacion.md#los-datos) para saber dónde está esa carpeta en tu sistema.
